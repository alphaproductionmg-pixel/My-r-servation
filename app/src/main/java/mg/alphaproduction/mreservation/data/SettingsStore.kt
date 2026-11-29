package mg.alphaproduction.mreservation.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Préférences locales légères (langue de l'interface).
 * Les données métier vivent dans Room, pas ici.
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("myreservation_settings", Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(prefs.getString(KEY_LANG, "fr") ?: "fr")
    val language: StateFlow<String> = _language

    fun setLanguage(code: String) {
        prefs.edit().putString(KEY_LANG, code).apply()
        _language.value = code
    }

    companion object {
        private const val KEY_LANG = "language"
    }
}
