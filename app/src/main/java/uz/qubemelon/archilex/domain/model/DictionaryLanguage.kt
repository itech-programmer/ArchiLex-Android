package uz.qubemelon.archilex.domain.model

/**
 * Язык словаря. Совпадает с API: en, uz, ru.
 */
enum class DictionaryLanguage(val apiValue: String) {
    En("en"),
    Uz("uz"),
    Ru("ru")
}
