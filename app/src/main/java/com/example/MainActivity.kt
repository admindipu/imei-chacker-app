package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.PhoneCatalog
import com.example.ui.AppScreen
import com.example.ui.MobiWorldViewModel
import com.example.ui.screens.AiAdvisorScreen
import com.example.ui.screens.CameraScannerScreen
import com.example.ui.screens.OfficialPortalScreen
import com.example.ui.screens.WizardHomeScreen
import com.example.ui.theme.MobiWorldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MobiWorldTheme {
                val viewModel: MobiWorldViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = uiState.currentScreen,
                    label = "screen_crossfade"
                ) { screen ->
                    when (screen) {
                        AppScreen.WIZARD -> WizardHomeScreen(
                            uiState = uiState,
                            onSelectBrand = viewModel::selectBrand,
                            onBrandQueryChange = viewModel::updateBrandQuery,
                            onModelQueryChange = viewModel::updateModelQuery,
                            onCustomModelInputChange = viewModel::updateCustomModelInput,
                            onSelectModel = viewModel::selectModel,
                            onGoToStep = viewModel::goToStep,
                            onIdentifierTypeChange = viewModel::setIdentifierType,
                            onIdentifierInputChange = viewModel::updateIdentifierInput,
                            onOpenCameraScanner = viewModel::openCameraScanner,
                            onPickPhotoUri = viewModel::scanFromPickedImage,
                            onOpenOfficialPortal = viewModel::openOfficialPortal,
                            onOpenAiAdvisor = { viewModel.openAiAdvisor() }
                        )

                        AppScreen.CAMERA_SCANNER -> CameraScannerScreen(
                            expectedType = uiState.identifierType,
                            onCandidateSelected = viewModel::applyScannedCandidate,
                            onBack = viewModel::returnToWizard
                        )

                        AppScreen.OFFICIAL_PORTAL -> {
                            val brand = uiState.selectedBrand ?: PhoneCatalog.brands.last()
                            val portal = uiState.selectedPortal ?: brand.portals.first()
                            OfficialPortalScreen(
                                brand = brand,
                                modelName = uiState.selectedModel ?: "Device",
                                identifierValue = uiState.validation.cleanedValue,
                                identifierType = uiState.identifierType,
                                selectedPortal = portal,
                                onSelectPortal = viewModel::selectPortal,
                                onOpenAiAdvisor = { viewModel.openAiAdvisor() },
                                onBack = viewModel::returnToWizard
                            )
                        }

                        AppScreen.AI_ADVISOR -> AiAdvisorScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::updateAiQueryInput,
                            onAskAi = viewModel::askAiAdvisor,
                            onBack = viewModel::returnToWizard
                        )
                    }
                }
            }
        }
    }
}
