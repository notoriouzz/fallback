package io.github.notoriouzz.fallback

import android.app.Application
import io.github.notoriouzz.fallback.content.ContentRepository
import io.github.notoriouzz.fallback.data.ChecklistRepository
import io.github.notoriouzz.fallback.data.PersonalRepository
import io.github.notoriouzz.fallback.data.SettingsRepository

class FallbackApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency container (no Hilt). */
class AppContainer(application: Application) {
    val contentRepository = ContentRepository(application)
    val checklistRepository = ChecklistRepository(application)
    val settingsRepository = SettingsRepository(application)
    val personalRepository = PersonalRepository(application)
}
