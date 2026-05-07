package uz.qubemelon.archilex.domain.model

data class Meaning(
    val translations: List<Translation>,
    val partOfSpeech: String,
    val synonyms: List<String>
)
