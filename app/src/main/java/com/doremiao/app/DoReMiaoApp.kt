package com.doremiao.app

import android.app.Application
import com.doremiao.app.audio.InstrumentSoundEngine
import com.doremiao.app.audio.UiSoundEffects
import com.doremiao.app.data.local.DoReMiaoDatabase
import com.doremiao.app.data.preferences.UserSettingsRepository
import com.doremiao.app.data.repository.ProgressRepository

class DoReMiaoApp : Application() {

    lateinit var database: DoReMiaoDatabase
        private set
    lateinit var progressRepository: ProgressRepository
        private set
    lateinit var settingsRepository: UserSettingsRepository
        private set
    lateinit var soundEngine: InstrumentSoundEngine
        private set
    lateinit var uiSoundEffects: UiSoundEffects
        private set

    override fun onCreate() {
        super.onCreate()
        database = DoReMiaoDatabase.getInstance(this)
        progressRepository = ProgressRepository(database.dao())
        settingsRepository = UserSettingsRepository(this)
        soundEngine = InstrumentSoundEngine(this).also { it.preloadAll() }
        uiSoundEffects = UiSoundEffects()
    }
}
