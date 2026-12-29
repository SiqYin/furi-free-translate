package com.siqyin.furitranslate

import android.app.Application
import com.siqyin.furitranslate.data.prefs.AndroidPreferencesRepository
import com.siqyin.furitranslate.data.prefs.PreferencesRepository
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.data.update.AppUpdateChecker

class FuriApplication : Application() {

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var translationEngine: TranslationEngine
        private set

    lateinit var updateChecker: AppUpdateChecker
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = AndroidPreferencesRepository(this)
        translationEngine = TranslationEngine(appVersion = BuildConfig.VERSION_NAME)
        updateChecker = AppUpdateChecker()
    }
}
