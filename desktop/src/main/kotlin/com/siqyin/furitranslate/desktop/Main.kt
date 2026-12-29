package com.siqyin.furitranslate.desktop

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.siqyin.furitranslate.core.AppStrings
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.data.update.AppUpdateChecker
import com.siqyin.furitranslate.platform.defaultSystemLanguageTag
import com.siqyin.furitranslate.ui.FuriApp
import com.siqyin.furitranslate.ui.TranslateController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.awt.Dimension
import javax.imageio.ImageIO

const val DESKTOP_APP_VERSION = "0.3.0"

fun main() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val prefsRepo = FilePreferencesRepository()
    val engine = TranslationEngine(appVersion = DESKTOP_APP_VERSION)
    val updateChecker = AppUpdateChecker()
    val controller = TranslateController(
        scope = appScope,
        prefsRepo = prefsRepo,
        engine = engine,
        updateChecker = updateChecker,
        appVersion = DESKTOP_APP_VERSION,
    )
    val systemDark = DesktopPlatform.detectSystemDarkTheme()

    val iconPainter = runCatching {
        object {}.javaClass.getResourceAsStream("/icon.png")?.use { stream ->
            ImageIO.read(stream)?.let { BitmapPainter(it.toComposeImageBitmap()) }
        }
    }.getOrNull()

    application {
        val state by controller.state.collectAsState()
        val resolvedTag = if (state.prefs.appLanguage == "system") {
            defaultSystemLanguageTag()
        } else {
            state.prefs.appLanguage
        }
        val windowTitle = AppStrings.forTag(resolvedTag).appName
        var windowVisible by remember { mutableStateOf(true) }
        val windowState = rememberWindowState(
            width = 560.dp,
            height = 820.dp,
            position = WindowPosition.Aligned(Alignment.Center),
        )

        Window(
            onCloseRequest = {
                appScope.cancel()
                exitApplication()
            },
            visible = windowVisible,
            title = windowTitle,
            icon = iconPainter,
            state = windowState,
        ) {
            window.minimumSize = Dimension(420, 620)
            FuriApp(
                controller = controller,
                appVersion = DESKTOP_APP_VERSION,
                platformName = DesktopPlatform.platformDisplayName,
                isDesktop = true,
                systemDarkOverride = systemDark,
                onOpenUrl = DesktopPlatform::openUrl,
                cameraScreen = { uiState, onBack ->
                    DesktopImageTranslateScreen(
                        state = uiState,
                        controller = controller,
                        onHideWindow = { hide -> windowVisible = !hide },
                        onBack = onBack,
                    )
                },
            )
        }
    }
}
