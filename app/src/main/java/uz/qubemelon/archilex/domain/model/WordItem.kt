package uz.qubemelon.archilex.domain.model

data class WordItem(
    val source: String,
    val meanings: List<Meaning>,
    val phonetic: String,
    val sourceUrls: List<String>,
    val word: String
)
