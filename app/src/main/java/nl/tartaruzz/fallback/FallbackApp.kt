package nl.tartaruzz.fallback

import android.app.Application
import nl.tartaruzz.fallback.content.ContentRepository
import nl.tartaruzz.fallback.data.ChecklistRepository
import nl.tartaruzz.fallback.data.SettingsRepository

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
}
