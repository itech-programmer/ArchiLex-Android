package uz.qubemelon.archilex.domain.model

/**
 * Категории словаря. Совпадают с API: general, architecture, construction.
 */
enum class DictionaryCategory(val apiValue: String) {
    General("general"),
    Architecture("architecture"),
    Construction("construction")
}
