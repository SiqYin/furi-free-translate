package com.siqyin.furitranslate

import android.app.Application
import com.siqyin.furitranslate.data.prefs.UserPreferencesRepository
import com.siqyin.furitranslate.data.translate.TranslationEngine
import com.siqyin.furitranslate.data.update.AppUpdateChecker

class FuriApplication : Application() {
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val translationEngine: TranslationEngine by lazy { TranslationEngine() }
    val updateChecker: AppUpdateChecker by lazy { AppUpdateChecker() }
}
