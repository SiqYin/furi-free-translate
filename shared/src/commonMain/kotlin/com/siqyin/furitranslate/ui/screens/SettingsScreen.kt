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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.Language
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.data.prefs.EngineMode
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.prefs.UserPreferences
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.platform.platformNavigationBarsPadding
import com.siqyin.furitranslate.platform.platformStatusBarsPadding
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
    val strings = LocalStrings.current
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
                contentDescription = strings.back,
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
    val strings = LocalStrings.current
    if (tag == "system") return strings.followSystem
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
    appVersion: String,
    platformName: String,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOpenEngine: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenRepo: () -> Unit,
) {
    val strings = LocalStrings.current
    var showLanguageSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .platformStatusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            ScreenTopBar(title = strings.settings, onBack = onBack)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                SectionLabel(strings.sectionAppearance)
                SectionCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        BubbleSegmentedControl(
                            options = listOf(
                                SegmentOption(ThemeMode.SYSTEM, strings.themeSystem, Icons.Rounded.BrightnessAuto),
                                SegmentOption(ThemeMode.LIGHT, strings.themeLight, Icons.Rounded.LightMode),
                                SegmentOption(ThemeMode.DARK, strings.themeDark, Icons.Rounded.DarkMode),
                            ),
                            selected = prefs.themeMode,
                            onSelect = onThemeChange,
                        )
                    }
                    ThinDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Language,
                        title = strings.uiLanguage,
                        subtitle = appLanguageLabel(prefs.appLanguage),
                        onClick = { showLanguageSheet = true },
                    )
                }

                SectionLabel(strings.sectionTranslation)
                SectionCard {
                    SettingsRow(
                        icon = if (prefs.engineMode == EngineMode.INDEX) Icons.Rounded.AutoAwesome else Icons.Rounded.Tune,
                        title = strings.translationEngine,
                        subtitle = if (prefs.engineMode == EngineMode.INDEX) {
                            "Index Translate · ${TranslationEngine.INDEX_FORMAL_MODEL}"
                        } else {
                            strings.customModelShort + " · " +
                                prefs.customModel.ifBlank { TranslationEngine.INDEX_FORMAL_MODEL }
                        },
                        onClick = onOpenEngine,
                    )
                }

                SectionLabel(strings.sectionAbout)
                SectionCard {
                    SettingsRow(
                        icon = Icons.Rounded.Lock,
                        title = strings.version,
                        subtitle = strings.versionSubtitle(platformName),
                        trailingText = appVersion,
                        onClick = onCheckUpdate,
                    )
                    ThinDivider()
                    SettingsRow(
                        icon = Icons.Rounded.SystemUpdate,
                        title = strings.checkUpdate,
                        subtitle = strings.checkUpdateSubtitle,
                        onClick = onCheckUpdate,
                    )
                    ThinDivider()
                    SettingsRow(
                        icon = Icons.Rounded.OpenInNew,
                        title = strings.githubRepo,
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
                        text = strings.appName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.settingsFooter(appVersion),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.platformNavigationBarsPadding())
            }
        }
    }

    if (showLanguageSheet) {
        val options = listOf(
            Language("system", strings.followSystem, "Follow system", strings.followSystem, ""),
            Language("en", "English", "English", "英语", ""),
            Language("zh-CN", "简体中文", "Simplified Chinese", "简体中文", ""),
            Language("zh-TW", "繁體中文", "Traditional Chinese", "繁体中文", ""),
            Language("ja", "日本語", "Japanese", "日语", ""),
            Language("fr", "Français", "French", "法语", ""),
            Language("de", "Deutsch", "German", "德语", ""),
        )
        LanguagePickerSheet(
            title = strings.uiLanguage,
            selectedCode = prefs.appLanguage,
            includeAuto = false,
            autoLabel = "",
            onSelect = onLanguageChange,
            onDismiss = { showLanguageSheet = false },
            languagesOverride = options,
        )
    }
}
