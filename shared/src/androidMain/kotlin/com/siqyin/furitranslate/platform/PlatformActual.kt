package com.siqyin.furitranslate.platform

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.siqyin.furitranslate.ui.theme.FuriDarkColors
import com.siqyin.furitranslate.ui.theme.FuriLightColors
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
actual fun platformColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val ctx = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
    }
    darkTheme -> FuriDarkColors
    else -> FuriLightColors
}

actual fun formatTimestamp(millis: Long): String = runCatching {
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(Date(millis))
}.getOrDefault("")

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun randomUuid(): String = UUID.randomUUID().toString()

actual fun defaultSystemLanguageTag(): String {
    val locale = Locale.getDefault()
    val lang = locale.language.lowercase()
    val country = locale.country.uppercase()
    val script = locale.script.lowercase()
    return when {
        lang == "zh" && (script == "hant" || country in setOf("TW", "HK", "MO")) -> "zh-TW"
        lang == "zh" -> "zh-CN"
        lang == "ja" -> "ja"
        lang == "fr" -> "fr"
        lang == "de" -> "de"
        else -> "en"
    }
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

actual fun Modifier.platformStatusBarsPadding(): Modifier = this.statusBarsPadding()

actual fun Modifier.platformNavigationBarsPadding(): Modifier = this.navigationBarsPadding()

actual fun Modifier.platformImePadding(): Modifier = this.imePadding()
