package com.siqyin.furitranslate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.siqyin.furitranslate.data.prefs.ThemeMode
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.ui.TranslateViewModel
import com.siqyin.furitranslate.ui.components.BubbleToastHost
import com.siqyin.furitranslate.ui.components.UpdateDialog
import com.siqyin.furitranslate.ui.screens.EngineScreen
import com.siqyin.furitranslate.ui.screens.FavoritesScreen
import com.siqyin.furitranslate.ui.screens.HistoryScreen
import com.siqyin.furitranslate.ui.screens.SettingsScreen
import com.siqyin.furitranslate.ui.screens.TranslateScreen
import com.siqyin.furitranslate.ui.theme.FuriTheme

private enum class Screen { TRANSLATE, FAVORITES, HISTORY, SETTINGS, ENGINE }

class MainActivity : AppCompatActivity() {

    private val viewModel: TranslateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val darkTheme = when (state.prefs.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            FuriTheme(darkTheme = darkTheme) {
                val context = LocalContext.current
                var screen by rememberSaveable { mutableStateOf(Screen.TRANSLATE) }

                BackHandler(enabled = screen != Screen.TRANSLATE) {
                    screen = if (screen == Screen.ENGINE) Screen.SETTINGS else Screen.TRANSLATE
                }

                LaunchedEffect(Unit) { viewModel.checkUpdateOnLaunch() }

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
                            Screen.TRANSLATE -> TranslateScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenFavorites = { screen = Screen.FAVORITES },
                                onOpenHistory = { screen = Screen.HISTORY },
                                onOpenSettings = { screen = Screen.SETTINGS },
                            )

                            Screen.FAVORITES -> FavoritesScreen(
                                favorites = state.prefs.favorites,
                                onBack = { screen = Screen.TRANSLATE },
                                onRestore = { record ->
                                    viewModel.restoreRecord(record)
                                    screen = Screen.TRANSLATE
                                },
                                onRemove = viewModel::removeFavorite,
                            )

                            Screen.HISTORY -> HistoryScreen(
                                history = state.prefs.history,
                                onBack = { screen = Screen.TRANSLATE },
                                onRestore = { record ->
                                    viewModel.restoreRecord(record)
                                    screen = Screen.TRANSLATE
                                },
                                onRemove = viewModel::removeHistory,
                                onClear = viewModel::clearHistory,
                            )

                            Screen.SETTINGS -> SettingsScreen(
                                prefs = state.prefs,
                                onBack = { screen = Screen.TRANSLATE },
                                onThemeChange = viewModel::setThemeMode,
                                onLanguageChange = { tag ->
                                    viewModel.setAppLanguage(tag)
                                    applyAppLocale(tag)
                                },
                                onOpenEngine = { screen = Screen.ENGINE },
                                onCheckUpdate = viewModel::checkUpdateManual,
                                onOpenRepo = { openUrl(context, TranslationEngine.REPO_URL) },
                            )

                            Screen.ENGINE -> EngineScreen(
                                prefs = state.prefs,
                                onBack = { screen = Screen.SETTINGS },
                                onSelectMode = viewModel::setEngineMode,
                                onSaveCustom = viewModel::saveCustomEngine,
                                onToast = viewModel::showToast,
                            )
                        }
                    }

                    BubbleToastHost(
                        toast = state.toast,
                        onDismiss = viewModel::clearToast,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(bottom = 26.dp),
                    )

                    state.updateDialog?.let { info ->
                        UpdateDialog(
                            info = info,
                            onUpdate = {
                                openUrl(context, info.htmlUrl)
                                viewModel.dismissUpdateDialog()
                            },
                            onLater = { viewModel.skipUpdate(info) },
                        )
                    }
                }
            }
        }
    }

    private fun applyAppLocale(tag: String) {
        val locales = if (tag == "system") {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    private fun openUrl(context: Context, url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
