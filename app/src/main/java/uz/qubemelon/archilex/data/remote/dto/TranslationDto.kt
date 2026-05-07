package uz.qubemelon.archilex.data.remote.dto

data class TranslationDto(
    val lang: String? = null,
    val word: String? = null,
    val definition: String? = null,
    val example: String? = null
)
