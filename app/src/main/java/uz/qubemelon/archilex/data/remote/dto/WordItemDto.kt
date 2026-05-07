package uz.qubemelon.archilex.data.remote.dto

data class WordItemDto(
    val source: String? = null,
    val meanings: List<MeaningDto>? = null,
    val phonetic: String? = null,
    val sourceUrls: List<String>? = null,
    val word: String? = null
)