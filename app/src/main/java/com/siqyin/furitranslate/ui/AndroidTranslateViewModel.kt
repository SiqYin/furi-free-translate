package com.siqyin.furitranslate.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.siqyin.furitranslate.BuildConfig
import com.siqyin.furitranslate.FuriApplication

class AndroidTranslateViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FuriApplication

    val controller = TranslateController(
        scope = viewModelScope,
        prefsRepo = app.preferencesRepository,
        engine = app.translationEngine,
        updateChecker = app.updateChecker,
        appVersion = BuildConfig.VERSION_NAME,
    )
}
