package com.siqyin.furitranslate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.siqyin.furitranslate.camera.CameraTranslateScreen
import com.siqyin.furitranslate.ui.AndroidTranslateViewModel
import com.siqyin.furitranslate.ui.FuriApp

class MainActivity : AppCompatActivity() {

    private val viewModel: AndroidTranslateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            FuriApp(
                controller = viewModel.controller,
                appVersion = BuildConfig.VERSION_NAME,
                platformName = "Android",
                isDesktop = false,
                onDarkThemeChanged = { dark ->
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                },
                onOpenUrl = { url -> openUrl(this, url) },
                onAppLanguageChanged = ::applyAppLocale,
                cameraScreen = { state, onBack ->
                    CameraTranslateScreen(
                        state = state,
                        controller = viewModel.controller,
                        onBack = onBack,
                    )
                },
            )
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
