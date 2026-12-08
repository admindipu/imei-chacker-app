package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.IdentifierType
import com.example.model.IdentifierValidation
import com.example.model.ImeiValidator
import com.example.model.OfficialPortal
import com.example.model.PhoneBrand
import com.example.model.PhoneCatalog
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "MobiWorldViewModel"
private const val PRIMARY_TIMEOUT_MS = 45_000L
private const val FALLBACK_TIMEOUT_MS = 15_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class AppScreen {
    WIZARD,
    CAMERA_SCANNER,
    OFFICIAL_PORTAL,
    AI_ADVISOR
}

enum class WizardStep(val stepIndex: Int) {
    BRAND(0),
    MODEL(1),
    IDENTIFIER(2)
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class MobiWorldUiState(
    val currentScreen: AppScreen = AppScreen.WIZARD,
    val wizardStep: WizardStep = WizardStep.BRAND,
    val brandQuery: String = "",
    val modelQuery: String = "",
    val customModelInput: String = "",
    val selectedBrand: PhoneBrand? = null,
    val selectedModel: String? = null,
    val identifierType: IdentifierType = IdentifierType.IMEI,
    val identifierInput: String = "",
    val validation: IdentifierValidation = ImeiValidator.validate("", IdentifierType.IMEI, false),
    val selectedPortal: OfficialPortal? = null,
    val isPhotoScanning: Boolean = false,
    val photoScanFeedback: String? = null,
    val aiQueryInput: String = "",
    val aiState: AiUiState = AiUiState.Idle
)

class MobiWorldViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(MobiWorldUiState())
    val uiState: StateFlow<MobiWorldUiState> = _uiState.asStateFlow()

    private val systemPrompt = content {
        text(
            """
            You are the Senior Technical & Warranty Specialist for "Mobi World" (Plassey Branch, Nadia, West Bengal).
            Help shop staff and customers verify smartphone warranty eligibility, interpret official brand portal results,
            check iPhone Serial vs IMEI coverage nuances, spot refurbished/demo/global-unit warranty restrictions,
            explain Luhn/TAC IMEI mismatches, and give clear pre-service checklists (data backup, Find My / FRP removal,
            original GST invoice requirements in India).
            Be concise, practical, accurate, and organized with clear headings and bullet points.
            If the user writes in Bengali or Banglish, reply cleanly in easy-to-read English with friendly clarity (or mix helpful terms clearly).
            Never fabricate live warranty expiration dates—always clarify that live activation/expiry dates come strictly from the official brand portal.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryHighThinkingModel by lazy {
        // Required high-thinking model for complex warranty & diagnostic queries (no maxOutputTokens).
        createModel(modelName = "gemini-4-carbon", level = ThinkingLevel.HIGH)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    fun selectBrand(brand: PhoneBrand) {
        val defaultIdType = if (brand.supportsSerialPrimary) {
            IdentifierType.SERIAL_NUMBER
        } else {
            IdentifierType.IMEI
        }
        val cleanId = ImeiValidator.cleanInput(_uiState.value.identifierInput, defaultIdType)
        val isApple = brand.id == "apple"
        _uiState.update { state ->
            state.copy(
                selectedBrand = brand,
                selectedModel = if (brand.id == "other") null else state.selectedModel.takeIf { it in brand.models },
                modelQuery = "",
                customModelInput = "",
                wizardStep = WizardStep.MODEL,
                identifierType = defaultIdType,
                identifierInput = cleanId,
                validation = ImeiValidator.validate(cleanId, defaultIdType, isApple),
                selectedPortal = brand.portals.firstOrNull(),
                photoScanFeedback = null
            )
        }
    }

    fun updateBrandQuery(query: String) {
        _uiState.update { it.copy(brandQuery = query) }
    }

    fun updateModelQuery(query: String) {
        _uiState.update { it.copy(modelQuery = query) }
    }

    fun updateCustomModelInput(modelName: String) {
        _uiState.update { it.copy(customModelInput = modelName) }
    }

    fun selectModel(modelName: String) {
        val trimmed = modelName.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                selectedModel = trimmed,
                wizardStep = WizardStep.IDENTIFIER,
                photoScanFeedback = null
            )
        }
    }

    fun goToStep(step: WizardStep) {
        _uiState.update { state ->
            when (step) {
                WizardStep.BRAND -> state.copy(wizardStep = WizardStep.BRAND, currentScreen = AppScreen.WIZARD)
                WizardStep.MODEL -> if (state.selectedBrand != null) {
                    state.copy(wizardStep = WizardStep.MODEL, currentScreen = AppScreen.WIZARD)
                } else state
                WizardStep.IDENTIFIER -> if (state.selectedBrand != null && state.selectedModel != null) {
                    state.copy(wizardStep = WizardStep.IDENTIFIER, currentScreen = AppScreen.WIZARD)
                } else state
            }
        }
    }

    fun setIdentifierType(type: IdentifierType) {
        val current = _uiState.value
        val isApple = current.selectedBrand?.id == "apple"
        val cleaned = ImeiValidator.cleanInput(current.identifierInput, type)
        _uiState.update {
            it.copy(
                identifierType = type,
                identifierInput = cleaned,
                validation = ImeiValidator.validate(cleaned, type, isApple),
                photoScanFeedback = null
            )
        }
    }

    fun updateIdentifierInput(raw: String) {
        val current = _uiState.value
        val isApple = current.selectedBrand?.id == "apple"
        val cleaned = ImeiValidator.cleanInput(raw, current.identifierType)
        _uiState.update {
            it.copy(
                identifierInput = cleaned,
                validation = ImeiValidator.validate(cleaned, current.identifierType, isApple),
                photoScanFeedback = null
            )
        }
    }

    fun applyScannedCandidate(value: String, type: IdentifierType) {
        val isApple = _uiState.value.selectedBrand?.id == "apple"
        val cleaned = ImeiValidator.cleanInput(value, type)
        _uiState.update {
            it.copy(
                identifierType = type,
                identifierInput = cleaned,
                validation = ImeiValidator.validate(cleaned, type, isApple),
                currentScreen = AppScreen.WIZARD,
                wizardStep = WizardStep.IDENTIFIER,
                photoScanFeedback = "Captured ${type.shortLabel}: $cleaned"
            )
        }
    }

    fun openCameraScanner() {
        _uiState.update { it.copy(currentScreen = AppScreen.CAMERA_SCANNER) }
    }

    fun openOfficialPortal(portal: OfficialPortal? = null) {
        _uiState.update { state ->
            val brand = state.selectedBrand ?: PhoneCatalog.brands.last()
            val targetPortal = portal ?: state.selectedPortal ?: brand.portals.firstOrNull()
            state.copy(
                selectedPortal = targetPortal,
                currentScreen = AppScreen.OFFICIAL_PORTAL
            )
        }
    }

    fun selectPortal(portal: OfficialPortal) {
        _uiState.update { it.copy(selectedPortal = portal) }
    }

    fun openAiAdvisor(prefillPrompt: String? = null) {
        _uiState.update { state ->
            state.copy(
                currentScreen = AppScreen.AI_ADVISOR,
                aiQueryInput = prefillPrompt ?: state.aiQueryInput
            )
        }
    }

    fun returnToWizard() {
        _uiState.update { it.copy(currentScreen = AppScreen.WIZARD) }
    }

    fun scanFromPickedImage(uri: Uri) {
        val context = getApplication<Application>()
        _uiState.update { it.copy(isPhotoScanning = true, photoScanFeedback = "Scanning image for IMEI / Serial...") }

        try {
            val image = InputImage.fromFilePath(context, uri)
            val barcodeScanner = BarcodeScanning.getClient()
            val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            barcodeScanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val barcodeCandidates = barcodes.mapNotNull { it.rawValue }
                        .flatMap { ImeiValidator.extractCandidatesFromText(it) }

                    if (barcodeCandidates.isNotEmpty()) {
                        val preferred = pickPreferredCandidate(barcodeCandidates)
                        applyScannedCandidate(preferred.first, preferred.second)
                        _uiState.update { it.copy(isPhotoScanning = false) }
                    } else {
                        textRecognizer.process(image)
                            .addOnSuccessListener { visionText ->
                                val ocrCandidates = ImeiValidator.extractCandidatesFromText(visionText.text)
                                if (ocrCandidates.isNotEmpty()) {
                                    val preferred = pickPreferredCandidate(ocrCandidates)
                                    applyScannedCandidate(preferred.first, preferred.second)
                                    _uiState.update { it.copy(isPhotoScanning = false) }
                                } else {
                                    _uiState.update {
                                        it.copy(
                                            isPhotoScanning = false,
                                            photoScanFeedback = "No valid IMEI or Serial found in that photo. Try a sharper angle or live camera scan."
                                        )
                                    }
                                }
                            }
                            .addOnFailureListener { err ->
                                Log.e(TAG, "OCR failed on picked image", err)
                                _uiState.update {
                                    it.copy(
                                        isPhotoScanning = false,
                                        photoScanFeedback = "Could not read text from image: ${err.localizedMessage ?: "Unknown error"}"
                                    )
                                }
                            }
                    }
                }
                .addOnFailureListener { err ->
                    Log.e(TAG, "Barcode scan failed on picked image", err)
                    _uiState.update {
                        it.copy(
                            isPhotoScanning = false,
                            photoScanFeedback = "Could not scan image: ${err.localizedMessage ?: "Unknown error"}"
                        )
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open picked image", e)
            _uiState.update {
                it.copy(
                    isPhotoScanning = false,
                    photoScanFeedback = "Failed to open photo: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    private fun pickPreferredCandidate(candidates: List<Pair<String, IdentifierType>>): Pair<String, IdentifierType> {
        val currentType = _uiState.value.identifierType
        return candidates.firstOrNull { it.second == currentType } ?: candidates.first()
    }

    fun updateAiQueryInput(query: String) {
        _uiState.update { it.copy(aiQueryInput = query) }
    }

    fun askAiAdvisor(customQuestion: String? = null) {
        val state = _uiState.value
        val question = (customQuestion ?: state.aiQueryInput).trim()
        if (question.isEmpty()) return

        val brandName = state.selectedBrand?.name ?: "Smartphone"
        val modelName = state.selectedModel ?: "Selected Model"
        val idInfo = if (state.validation.cleanedValue.isNotBlank()) {
            "${state.identifierType.label}: ${state.validation.cleanedValue} (${state.validation.statusMessage})"
        } else {
            "No IMEI/Serial entered yet"
        }

        val fullPrompt = """
            Shop Counter Context — Mobi World (Plassey Branch)
            Brand: $brandName
            Model: $modelName
            Identifier Info: $idInfo
            Official Portal: ${state.selectedPortal?.url ?: state.selectedBrand?.officialDomainLabel ?: "Universal IMEI"}

            Customer / Staff Query:
            $question
        """.trimIndent()

        viewModelScope.launch {
            _uiState.update { it.copy(aiQueryInput = question, aiState = AiUiState.Loading) }
            try {
                val fullText = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(fullPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.update { it.copy(aiState = AiUiState.Streaming(buffer.toString())) }
                        }
                    }
                    buffer.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.update { it.copy(aiState = AiUiState.Success(fullText)) }
                } else {
                    _uiState.update {
                        it.copy(aiState = AiUiState.Error("The AI model returned an empty response. Please try again."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "High-thinking AI request timed out after fallback", e)
                _uiState.update {
                    it.copy(aiState = AiUiState.Error("Analysis timed out. Please check your connection and try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI request failed", e)
                _uiState.update {
                    it.copy(aiState = AiUiState.Error(e.localizedMessage ?: "AI analysis failed."))
                }
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryHighThinkingModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary gemini-4-carbon timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary gemini-4-carbon hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
