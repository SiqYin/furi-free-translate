package com.siqyin.furitranslate.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun platformColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme

expect fun formatTimestamp(millis: Long): String

expect fun currentTimeMillis(): Long

expect fun randomUuid(): String

expect fun defaultSystemLanguageTag(): String

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

expect fun Modifier.platformStatusBarsPadding(): Modifier

expect fun Modifier.platformNavigationBarsPadding(): Modifier

expect fun Modifier.platformImePadding(): Modifier
