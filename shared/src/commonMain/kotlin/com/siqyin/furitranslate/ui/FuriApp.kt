package com.siqyin.furitranslate.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.AppStrings
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.platform.PlatformBackHandler
import com.siqyin.furitranslate.platform.defaultSystemLanguageTag
import com.siqyin.furitranslate.platform.platformImePadding
import com.siqyin.furitranslate.platform.platformNavigationBarsPadding
import com.siqyin.furitranslate.ui.components.BubbleToastHost
import com.siqyin.furitranslate.ui.components.UpdateDialog
import com.siqyin.furitranslate.ui.screens.EngineScreen
import com.siqyin.furitranslate.ui.screens.FavoritesScreen
import com.siqyin.furitranslate.ui.screens.HistoryScreen
import com.siqyin.furitranslate.ui.screens.SettingsScreen
import com.siqyin.furitranslate.ui.screens.TranslateScreen
import com.siqyin.furitranslate.ui.theme.FuriTheme

enum class FuriScreen { TRANSLATE, FAVORITES, HISTORY, SETTINGS, ENGINE, CAMERA }

@Composable
fun FuriApp(
    controller: TranslateController,
    appVersion: String,
    platformName: String,
    isDesktop: Boolean,
    systemDarkOverride: Boolean? = null,
    onDarkThemeChanged: (Boolean) -> Unit = {},
    onOpenUrl: (String) -> Unit,
    onAppLanguageChanged: (String) -> Unit = {},
    cameraScreen: @Composable (state: TranslateUiState, onBack: () -> Unit) -> Unit,
) {
    val state by controller.state.collectAsState()
    val darkTheme = when (state.prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDarkOverride ?: isSystemInDarkTheme()
    }
    LaunchedEffect(darkTheme) { onDarkThemeChanged(darkTheme) }

    val resolvedTag = if (state.prefs.appLanguage == "system") {
        defaultSystemLanguageTag()
    } else {
        state.prefs.appLanguage
    }
    val strings = AppStrings.forTag(resolvedTag)

    var screen by rememberSaveable { mutableStateOf(FuriScreen.TRANSLATE) }

    // Exposed via back handler for Android
    PlatformBackHandler(enabled = screen != FuriScreen.TRANSLATE) {
        screen = if (screen == FuriScreen.ENGINE) FuriScreen.SETTINGS else FuriScreen.TRANSLATE
    }

    LaunchedEffect(Unit) { controller.checkUpdateOnLaunch() }

    CompositionLocalProvider(LocalStrings provides strings) {
        FuriTheme(darkTheme = darkTheme, dynamicColor = !isDesktop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        val direction = if (forward) 1 else -1
                        (slideInHorizontally(
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f),
                            initialOffsetX = { width -> direction * width / 5 },
                        ) + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(200),
                                targetOffsetX = { width -> -direction * width / 6 },
                            ) + fadeOut(tween(160)))
                    },
                    label = "screenTransition",
                ) { target ->
                    when (target) {
                        FuriScreen.TRANSLATE -> TranslateScreen(
                            state = state,
                            controller = controller,
                            onOpenFavorites = { screen = FuriScreen.FAVORITES },
                            onOpenHistory = { screen = FuriScreen.HISTORY },
                            onOpenSettings = { screen = FuriScreen.SETTINGS },
                            onOpenCamera = { screen = FuriScreen.CAMERA },
                        )

                        FuriScreen.FAVORITES -> FavoritesScreen(
                            favorites = state.prefs.favorites,
                            onBack = { screen = FuriScreen.TRANSLATE },
                            onRestore = { record ->
                                controller.restoreRecord(record)
                                screen = FuriScreen.TRANSLATE
                            },
                            onRemove = controller::removeFavorite,
                        )

                        FuriScreen.HISTORY -> HistoryScreen(
                            history = state.prefs.history,
                            onBack = { screen = FuriScreen.TRANSLATE },
                            onRestore = { record ->
                                controller.restoreRecord(record)
                                screen = FuriScreen.TRANSLATE
                            },
                            onRemove = controller::removeHistory,
                            onClear = controller::clearHistory,
                        )

                        FuriScreen.SETTINGS -> SettingsScreen(
                            prefs = state.prefs,
                            appVersion = appVersion,
                            platformName = platformName,
                            onBack = { screen = FuriScreen.TRANSLATE },
                            onThemeChange = controller::setThemeMode,
                            onLanguageChange = { tag ->
                                controller.setAppLanguage(tag)
                                onAppLanguageChanged(tag)
                            },
                            onOpenEngine = { screen = FuriScreen.ENGINE },
                            onCheckUpdate = controller::checkUpdateManual,
                            onOpenRepo = { onOpenUrl(TranslationEngine.REPO_URL) },
                        )

                        FuriScreen.ENGINE -> EngineScreen(
                            prefs = state.prefs,
                            isDesktop = isDesktop,
                            onBack = { screen = FuriScreen.SETTINGS },
                            onSelectMode = controller::setEngineMode,
                            onSaveCustom = controller::saveCustomEngine,
                            onToast = controller::showToast,
                        )

                        FuriScreen.CAMERA -> cameraScreen(state) {
                            screen = FuriScreen.TRANSLATE
                        }
                    }
                }

                BubbleToastHost(
                    toast = state.toast,
                    onDismiss = controller::clearToast,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .platformImePadding()
                        .platformNavigationBarsPadding()
                        .padding(bottom = 26.dp),
                )

                state.updateDialog?.let { info ->
                    UpdateDialog(
                        info = info,
                        currentVersion = appVersion,
                        onUpdate = {
                            onOpenUrl(info.htmlUrl)
                            controller.dismissUpdateDialog()
                        },
                        onLater = { controller.skipUpdate(info) },
                    )
                }
            }
        }
    }
}
