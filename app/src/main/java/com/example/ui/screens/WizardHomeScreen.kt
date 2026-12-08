package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IdentifierType
import com.example.model.OfficialPortal
import com.example.model.PhoneBrand
import com.example.model.PhoneCatalog
import com.example.ui.MobiWorldUiState
import com.example.ui.WizardStep
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun WizardHomeScreen(
    uiState: MobiWorldUiState,
    onSelectBrand: (PhoneBrand) -> Unit,
    onBrandQueryChange: (String) -> Unit,
    onModelQueryChange: (String) -> Unit,
    onCustomModelInputChange: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onGoToStep: (WizardStep) -> Unit,
    onIdentifierTypeChange: (IdentifierType) -> Unit,
    onIdentifierInputChange: (String) -> Unit,
    onOpenCameraScanner: () -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
    onOpenOfficialPortal: (OfficialPortal?) -> Unit,
    onOpenAiAdvisor: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = if (isWideScreen) 24.dp else 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                MobiWorldHeroHeader(
                    onOpenAiAdvisor = onOpenAiAdvisor
                )

                Spacer(modifier = Modifier.height(12.dp))

                StepProgressStrip(
                    currentStep = uiState.wizardStep,
                    hasBrand = uiState.selectedBrand != null,
                    hasModel = uiState.selectedModel != null,
                    onGoToStep = onGoToStep
                )

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = uiState.wizardStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "wizard_step_transition",
                    modifier = Modifier.weight(1f)
                ) { step ->
                    when (step) {
                        WizardStep.BRAND -> BrandSelectionStep(
                            query = uiState.brandQuery,
                            selectedBrand = uiState.selectedBrand,
                            isWideScreen = isWideScreen,
                            onQueryChange = onBrandQueryChange,
                            onSelectBrand = onSelectBrand
                        )

                        WizardStep.MODEL -> ModelSelectionStep(
                            brand = uiState.selectedBrand ?: PhoneCatalog.brands.first(),
                            query = uiState.modelQuery,
                            customModelInput = uiState.customModelInput,
                            selectedModel = uiState.selectedModel,
                            isWideScreen = isWideScreen,
                            onBackToBrand = { onGoToStep(WizardStep.BRAND) },
                            onQueryChange = onModelQueryChange,
                            onCustomModelInputChange = onCustomModelInputChange,
                            onSelectModel = onSelectModel
                        )

                        WizardStep.IDENTIFIER -> IdentifierCheckStep(
                            uiState = uiState,
                            onBackToModel = { onGoToStep(WizardStep.MODEL) },
                            onBackToBrand = { onGoToStep(WizardStep.BRAND) },
                            onIdentifierTypeChange = onIdentifierTypeChange,
                            onIdentifierInputChange = onIdentifierInputChange,
                            onOpenCameraScanner = onOpenCameraScanner,
                            onPickPhotoUri = onPickPhotoUri,
                            onOpenOfficialPortal = { portal ->
                                val idValue = uiState.validation.cleanedValue
                                if (idValue.isNotBlank()) {
                                    copyToClipboard(context, idValue)
                                    Toast.makeText(
                                        context,
                                        "Copied ${uiState.identifierType.shortLabel}: $idValue",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                onOpenOfficialPortal(portal)
                            },
                            onOpenAiAdvisor = onOpenAiAdvisor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MobiWorldHeroHeader(
    onOpenAiAdvisor: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mobi_world_banner_1796734680199),
                contentDescription = "Mobi World Plassey service counter banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xF0070D19),
                                Color(0xCC0B1426),
                                Color(0x700B1426)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Mobi World verified shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MOBI WORLD",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Branch location",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "PLASSEY BRANCH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Warranty & IMEI Desk",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onOpenAiAdvisor,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai_advisor_top_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Open Mobi World Deep Tech AI",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tech AI",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepProgressStrip(
    currentStep: WizardStep,
    hasBrand: Boolean,
    hasModel: Boolean,
    onGoToStep: (WizardStep) -> Unit
) {
    val steps = listOf(
        Triple(WizardStep.BRAND, "1. Brand", true),
        Triple(WizardStep.MODEL, "2. Model", hasBrand),
        Triple(WizardStep.IDENTIFIER, "3. IMEI / SN", hasBrand && hasModel)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { (step, label, enabled) ->
            val isActive = currentStep == step
            val isCompleted = step.stepIndex < currentStep.stepIndex
            val containerColor = when {
                isActive -> MaterialTheme.colorScheme.primaryContainer
                isCompleted -> EmeraldContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val borderColor = when {
                isActive -> MaterialTheme.colorScheme.primary
                isCompleted -> EmeraldVerified.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.outline
            }
            val textColor = when {
                isActive -> MaterialTheme.colorScheme.primary
                isCompleted -> EmeraldVerified
                enabled -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(enabled = enabled) { onGoToStep(step) }
                    .testTag("step_tab_${step.name.lowercase()}"),
                color = containerColor,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Step completed",
                            tint = EmeraldVerified,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandSelectionStep(
    query: String,
    selectedBrand: PhoneBrand?,
    isWideScreen: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectBrand: (PhoneBrand) -> Unit
) {
    val filteredBrands = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) PhoneCatalog.brands
        else PhoneCatalog.brands.filter {
            it.name.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.models.any { model -> model.lowercase().contains(q) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Select Phone Company",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Choose any brand to unlock its models and real official warranty website.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("brand_search_input"),
            singleLine = true,
            placeholder = { Text("Search brand or model (e.g. Apple, Samsung, Vivo...)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search brands"
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear brand search")
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isWideScreen) 3 else 2),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredBrands, key = { it.id }) { brand ->
                val isSelected = selectedBrand?.id == brand.id
                BrandGridCard(
                    brand = brand,
                    isSelected = isSelected,
                    onClick = { onSelectBrand(brand) }
                )
            }
        }
    }
}

@Composable
private fun BrandGridCard(
    brand: PhoneBrand,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .testTag("brand_card_${brand.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(brand.accentColor.copy(alpha = 0.2f))
                        .border(1.dp, brand.accentColor.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = brand.name.take(2).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        color = brand.accentColor
                    )
                }

                if (brand.supportsSerialPrimary) {
                    Surface(
                        color = AmberContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "SN / IMEI",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberNotice,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = brand.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = brand.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = brand.officialDomainLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ModelSelectionStep(
    brand: PhoneBrand,
    query: String,
    customModelInput: String,
    selectedModel: String?,
    isWideScreen: Boolean,
    onBackToBrand: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCustomModelInputChange: (String) -> Unit,
    onSelectModel: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val filteredModels = remember(brand, query) {
        val q = query.trim().lowercase()
        val list = brand.models.filterNot { it.startsWith("Custom Model") }
        if (q.isEmpty()) list else list.filter { it.lowercase().contains(q) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackToBrand,
                    modifier = Modifier.testTag("back_to_brand_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Brand Selection"
                    )
                }
                Column {
                    Text(
                        text = "${brand.name} Models",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Official Portal: ${brand.officialDomainLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("model_search_input"),
            singleLine = true,
            placeholder = { Text("Search ${brand.name} model...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search models")
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear model search")
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Custom / Other model entry always available at top so any variant works
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customModelInput,
                    onValueChange = onCustomModelInputChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_model_input"),
                    singleLine = true,
                    placeholder = { Text("Or type any model name manually...") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (customModelInput.isNotBlank()) {
                                focusManager.clearFocus()
                                onSelectModel(customModelInput)
                            }
                        }
                    ),
                    shape = MaterialTheme.shapes.small
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onSelectModel(customModelInput)
                    },
                    enabled = customModelInput.isNotBlank(),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("custom_model_submit")
                ) {
                    Text("Use")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            val chunkSize = if (isWideScreen) 2 else 1
            val rows = filteredModels.chunked(chunkSize)
            items(rows.size) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rows[rowIndex].forEach { modelName ->
                        val isSelected = selectedModel == modelName
                        Card(
                            onClick = { onSelectModel(modelName) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("model_item_${modelName.lowercase().replace(" ", "_")}"),
                            shape = MaterialTheme.shapes.small,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = modelName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Select $modelName",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (rows[rowIndex].size < chunkSize) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdentifierCheckStep(
    uiState: MobiWorldUiState,
    onBackToModel: () -> Unit,
    onBackToBrand: () -> Unit,
    onIdentifierTypeChange: (IdentifierType) -> Unit,
    onIdentifierInputChange: (String) -> Unit,
    onOpenCameraScanner: () -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
    onOpenOfficialPortal: (OfficialPortal?) -> Unit,
    onOpenAiAdvisor: () -> Unit
) {
    val context = LocalContext.current
    val brand = uiState.selectedBrand ?: PhoneCatalog.brands.first()
    val modelName = uiState.selectedModel ?: "Device"
    val isApple = brand.id == "apple"

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhotoUri(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Selected device summary bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = brand.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = modelName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Direct Portal: ${brand.officialDomainLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    TextButton(
                        onClick = onBackToBrand,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Brand")
                    }
                    TextButton(
                        onClick = onBackToModel,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change model",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Model")
                    }
                }
            }
        }

        // Apple Serial recommendation or IMEI/SN mode selector
        if (brand.supportsSerialPrimary || brand.supportsSerialOption) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isApple) AmberContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (isApple) AmberNotice.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isApple) {
                            "iPhone Check Mode (Serial Number Recommended)"
                        } else {
                            "Select Identifier Type"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isApple) AmberNotice else MaterialTheme.colorScheme.onSurface
                    )
                    if (isApple) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Apple Check Coverage uses Serial Number directly (Settings → General → About → Serial Number). You can also switch to IMEI for carrier/specs check.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IdentifierType.entries.forEach { type ->
                            val selected = uiState.identifierType == type
                            FilterChip(
                                selected = selected,
                                onClick = { onIdentifierTypeChange(type) },
                                label = {
                                    Text(
                                        text = if (isApple && type == IdentifierType.SERIAL_NUMBER) {
                                            "Serial Number (Best)"
                                        } else {
                                            type.label
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("id_mode_${type.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // IMEI / Serial Input + Quick Actions
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enter or Scan ${uiState.identifierType.shortLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%2306%23"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dialpad,
                                contentDescription = "Dial *#06#",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*#06#",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.identifierInput,
                    onValueChange = onIdentifierInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("imei_input"),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    placeholder = {
                        Text(
                            text = if (uiState.identifierType == IdentifierType.IMEI) {
                                "356789101234567"
                            } else {
                                "C02ZN123MD6R"
                            },
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (uiState.identifierType == IdentifierType.IMEI) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Ascii
                        },
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    trailingIcon = {
                        Row {
                            IconButton(
                                onClick = {
                                    val pasted = readClipboardText(context)
                                    if (!pasted.isNullOrBlank()) {
                                        onIdentifierInputChange(pasted)
                                    } else {
                                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.testTag("paste_imei_button")
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = "Paste IMEI or Serial")
                            }
                            if (uiState.identifierInput.isNotEmpty()) {
                                IconButton(
                                    onClick = { onIdentifierInputChange("") },
                                    modifier = Modifier.testTag("clear_imei_button")
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear input")
                                }
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Scan via Camera OR Pick Box Photo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenCameraScanner,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("scan_camera_button"),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan barcode or text with camera",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera Scan")
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("pick_photo_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Pick box photo from gallery",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Box Photo")
                    }
                }

                if (uiState.isPhotoScanning) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                uiState.photoScanFeedback?.let { feedback ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Real-time structural validation & TAC readout
        val validation = uiState.validation
        val statusBg = when {
            validation.cleanedValue.isEmpty() -> MaterialTheme.colorScheme.surfaceVariant
            validation.isValidFormat -> EmeraldContainer
            else -> AmberContainer
        }
        val statusBorder = when {
            validation.cleanedValue.isEmpty() -> MaterialTheme.colorScheme.outline
            validation.isValidFormat -> EmeraldVerified.copy(alpha = 0.65f)
            else -> AmberNotice.copy(alpha = 0.65f)
        }
        val statusTint = when {
            validation.cleanedValue.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant
            validation.isValidFormat -> EmeraldVerified
            else -> AmberNotice
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = statusBg),
            border = BorderStroke(1.dp, statusBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (validation.isValidFormat) {
                            Icons.Default.Verified
                        } else {
                            Icons.Default.WarningAmber
                        },
                        contentDescription = "Validation status",
                        tint = statusTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = validation.statusMessage,
                        style = MaterialTheme.typography.titleSmall,
                        color = statusTint
                    )
                }

                if (validation.tacCode != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = statusBorder.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "TAC CODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = validation.tacCode,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (validation.serialSegment != null) {
                            Column {
                                Text(
                                    text = "DEVICE SNR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = validation.serialSegment,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (validation.checkDigit != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "LUHN DIGIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = validation.checkDigit,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = statusTint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Action: Open Real Official Website Portal
        Button(
            onClick = { onOpenOfficialPortal(brand.portals.firstOrNull()) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("check_service_status_button"),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Open official warranty website",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Check Service Status Instantly",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // All Official Portals & Checks for this brand
        Text(
            text = "All Official ${brand.name} Checks",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            brand.portals.forEachIndexed { idx, portal ->
                Surface(
                    onClick = { onOpenOfficialPortal(portal) },
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quick_portal_$idx")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = portal.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = portal.category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Deep Thinking AI Advisor CTA
        OutlinedButton(
            onClick = onOpenAiAdvisor,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("ai_advisor_button"),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Open Deep Thinking AI Advisor",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Deep Thinking AI: Warranty, Lock & Repair Advice",
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun copyToClipboard(context: Context, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Device Identifier", value))
}

private fun readClipboardText(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
