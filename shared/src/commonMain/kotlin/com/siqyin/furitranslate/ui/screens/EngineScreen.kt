package com.siqyin.furitranslate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.core.ToastKey
import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.UserPreferences
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.platform.platformImePadding
import com.siqyin.furitranslate.platform.platformNavigationBarsPadding
import com.siqyin.furitranslate.platform.platformStatusBarsPadding
import com.siqyin.furitranslate.ui.components.SectionCard
import com.siqyin.furitranslate.ui.components.pressScale

@Composable
fun EngineScreen(
    prefs: UserPreferences,
    isDesktop: Boolean,
    onBack: () -> Unit,
    onSelectMode: (EngineMode) -> Unit,
    onSaveCustom: (baseUrl: String, apiKey: String, model: String, lightModel: String) -> Unit,
    onToast: (ToastKey) -> Unit,
) {
    val strings = LocalStrings.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .platformStatusBarsPadding()
                .platformImePadding()
                .verticalScroll(rememberScrollState())
        ) {
            ScreenTopBar(title = strings.translationEngine, onBack = onBack)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.engineIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
                Spacer(Modifier.height(12.dp))

                EngineOptionCard(
                    selected = prefs.engineMode == EngineMode.INDEX,
                    icon = Icons.Rounded.AutoAwesome,
                    title = strings.engineIndexTitle,
                    subtitle = strings.engineIndexSubtitle,
                    onClick = { onSelectMode(EngineMode.INDEX) },
                )
                Spacer(Modifier.height(10.dp))
                EngineOptionCard(
                    selected = prefs.engineMode == EngineMode.CUSTOM,
                    icon = Icons.Rounded.Tune,
                    title = strings.engineCustomTitle,
                    subtitle = strings.engineCustomSubtitle,
                    onClick = { onSelectMode(EngineMode.CUSTOM) },
                )
                Spacer(Modifier.height(16.dp))

                Crossfade(
                    targetState = prefs.engineMode,
                    animationSpec = tween(240),
                    label = "engineModeContent",
                ) { mode ->
                    if (mode == EngineMode.INDEX) {
                        IndexEngineInfo()
                    } else {
                        CustomEngineForm(
                            prefs = prefs,
                            isDesktop = isDesktop,
                            onSaveCustom = onSaveCustom,
                            onToast = onToast,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                Spacer(Modifier.platformNavigationBarsPadding())
            }
        }
    }
}

@Composable
private fun EngineOptionCard(
    selected: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "engineCardBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        label = "engineCardContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        label = "engineCardBorder",
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.98f),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) contentColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .then(
                        if (selected) Modifier else Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = 500f), initialScale = 0.4f) + fadeIn(tween(120)),
                    exit = scaleOut(targetScale = 0.4f) + fadeOut(tween(100)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun IndexEngineInfo() {
    val strings = LocalStrings.current
    SectionCard {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            InfoRow(
                label = strings.engineBaseUrl,
                value = TranslationEngine.INDEX_BASE_URL,
            )
            InfoDivider()
            InfoRow(
                label = strings.engineFormalModel,
                value = TranslationEngine.INDEX_FORMAL_MODEL,
                hint = strings.engineFormalModelHint,
            )
            InfoDivider()
            InfoRow(
                label = strings.engineLightModel,
                value = TranslationEngine.INDEX_LIGHT_MODEL,
                hint = strings.engineLightModelHint,
            )
            InfoDivider()
            Text(
                text = strings.engineIndexNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, hint: String? = null) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )
        if (hint != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 18.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
    )
}

@Composable
private fun CustomEngineForm(
    prefs: UserPreferences,
    isDesktop: Boolean,
    onSaveCustom: (String, String, String, String) -> Unit,
    onToast: (ToastKey) -> Unit,
) {
    val strings = LocalStrings.current
    var baseUrl by rememberSaveable { mutableStateOf(prefs.customBaseUrl.ifBlank { TranslationEngine.INDEX_BASE_URL }) }
    var apiKey by rememberSaveable { mutableStateOf(prefs.customApiKey) }
    var model by rememberSaveable { mutableStateOf(prefs.customModel.ifBlank { TranslationEngine.INDEX_FORMAL_MODEL }) }
    var lightModel by rememberSaveable { mutableStateOf(prefs.customLightModel.ifBlank { TranslationEngine.INDEX_LIGHT_MODEL }) }
    var showKey by rememberSaveable { mutableStateOf(false) }

    SectionCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.engineBaseUrl) },
                placeholder = { Text(TranslationEngine.INDEX_BASE_URL) },
                supportingText = { Text(strings.engineBaseUrlHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.engineApiKey) },
                placeholder = { Text(strings.engineApiKeyPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = strings.engineToggleKey,
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.engineFormalModel) },
                placeholder = { Text(TranslationEngine.INDEX_FORMAL_MODEL) },
                supportingText = { Text(strings.engineFormalModelHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
            OutlinedTextField(
                value = lightModel,
                onValueChange = { lightModel = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.engineLightModelOptional) },
                placeholder = { Text(TranslationEngine.INDEX_LIGHT_MODEL) },
                supportingText = { Text(strings.engineLightModelOptionalHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
            Button(
                onClick = {
                    val url = baseUrl.trim()
                    val trimmedModel = model.trim()
                    val validUrl = url.startsWith("http://") || url.startsWith("https://")
                    if (!validUrl || trimmedModel.isEmpty()) {
                        onToast(ToastKey.ENGINE_INVALID)
                    } else {
                        onSaveCustom(url, apiKey, trimmedModel, lightModel)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
            ) {
                Text(strings.save, style = MaterialTheme.typography.titleSmall)
            }
            Text(
                text = if (isDesktop) strings.engineCustomNoteDesktop else strings.engineCustomNoteAndroid,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
