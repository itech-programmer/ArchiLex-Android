package uz.qubemelon.archilex.data.remote.dto

data class MeaningDto(
    val translations: List<TranslationDto>? = null,
    val partOfSpeech: String? = null,
    val synonyms: List<String>? = null
)