package com.siqyin.furitranslate.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.BuildConfig
import com.siqyin.furitranslate.R
import com.siqyin.furitranslate.core.Language
import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.prefs.UserPreferences
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.ui.components.BubbleSegmentedControl
import com.siqyin.furitranslate.ui.components.LanguagePickerSheet
import com.siqyin.furitranslate.ui.components.SectionCard
import com.siqyin.furitranslate.ui.components.SegmentOption
import com.siqyin.furitranslate.ui.components.pressScale

@Composable
internal fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    action: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val backInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(44.dp)
                .pressScale(backInteraction)
                .clip(CircleShape)
                .clickable(interactionSource = backInteraction, indication = LocalIndication.current, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (action != null) action()
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailingText: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(4.dp))
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ThinDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
    )
}

@Composable
private fun appLanguageLabel(tag: String): String {
    if (tag == "system") return stringResource(R.string.follow_system)
    return when (tag) {
        "en" -> "English"
        "zh-CN" -> "简体中文"
        "zh-TW" -> "繁體中文"
        "ja" -> "日本語"
        "fr" -> "Français"
        "de" -> "Deutsch"
        else -> tag
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOpenEngine: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenRepo: () -> Unit,
) {
    var showLanguageSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTopBar(title = stringResource(R.string.settings), onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {

            SectionLabel(stringResource(R.string.section_appearance))
            SectionCard {
                Column(modifier = Modifier.padding(12.dp)) {
                    BubbleSegmentedControl(
                        options = listOf(
                            SegmentOption(ThemeMode.SYSTEM, stringResource(R.string.theme_system), Icons.Rounded.BrightnessAuto),
                            SegmentOption(ThemeMode.LIGHT, stringResource(R.string.theme_light), Icons.Rounded.LightMode),
                            SegmentOption(ThemeMode.DARK, stringResource(R.string.theme_dark), Icons.Rounded.DarkMode),
                        ),
                        selected = prefs.themeMode,
                        onSelect = onThemeChange,
                    )
                }
                ThinDivider()
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = stringResource(R.string.ui_language),
                    subtitle = appLanguageLabel(prefs.appLanguage),
                    onClick = { showLanguageSheet = true },
                )
            }

            SectionLabel(stringResource(R.string.section_translation))
            SectionCard {
                SettingsRow(
                    icon = if (prefs.engineMode == EngineMode.INDEX) Icons.Rounded.AutoAwesome else Icons.Rounded.Tune,
                    title = stringResource(R.string.translation_engine),
                    subtitle = if (prefs.engineMode == EngineMode.INDEX) {
                        "Index Translate · ${TranslationEngine.INDEX_FORMAL_MODEL}"
                    } else {
                        stringResource(R.string.custom_model_short) + " · " +
                            prefs.customModel.ifBlank { TranslationEngine.INDEX_FORMAL_MODEL }
                    },
                    onClick = onOpenEngine,
                )
            }

            SectionLabel(stringResource(R.string.section_about))
            SectionCard {
                SettingsRow(
                    icon = Icons.Rounded.Lock,
                    title = stringResource(R.string.version),
                    subtitle = stringResource(R.string.version_subtitle),
                    trailingText = BuildConfig.VERSION_NAME,
                    onClick = onCheckUpdate,
                )
                ThinDivider()
                SettingsRow(
                    icon = Icons.Rounded.SystemUpdate,
                    title = stringResource(R.string.check_update),
                    subtitle = stringResource(R.string.check_update_subtitle),
                    onClick = onCheckUpdate,
                )
                ThinDivider()
                SettingsRow(
                    icon = Icons.Rounded.OpenInNew,
                    title = stringResource(R.string.github_repo),
                    subtitle = TranslationEngine.REPO_URL.removePrefix("https://"),
                    onClick = onOpenRepo,
                )
            }

            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_footer, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.navigationBarsPadding())
        }
    }

    if (showLanguageSheet) {
        val options = listOf(
            Language("system", stringResource(R.string.follow_system), ""),
            Language("en", "English", ""),
            Language("zh-CN", "简体中文", ""),
            Language("zh-TW", "繁體中文", ""),
            Language("ja", "日本語", ""),
            Language("fr", "Français", ""),
            Language("de", "Deutsch", ""),
        )
        LanguagePickerSheet(
            title = stringResource(R.string.ui_language),
            selectedCode = prefs.appLanguage,
            includeAuto = false,
            autoLabel = "",
            onSelect = onLanguageChange,
            onDismiss = { showLanguageSheet = false },
            languagesOverride = options,
        )
    }
}
