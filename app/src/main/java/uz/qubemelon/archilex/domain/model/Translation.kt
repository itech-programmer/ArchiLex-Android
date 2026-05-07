package uz.qubemelon.archilex.domain.model

data class Translation(
    val lang: String,
    val word: String,
    val definition: String,
    val example: String?
)
