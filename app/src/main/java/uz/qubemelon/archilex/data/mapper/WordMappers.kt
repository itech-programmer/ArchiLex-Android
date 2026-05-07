package uz.qubemelon.archilex.data.mapper

import uz.qubemelon.archilex.data.remote.dto.MeaningDto
import uz.qubemelon.archilex.data.remote.dto.TranslationDto
import uz.qubemelon.archilex.data.remote.dto.WordItemDto
import uz.qubemelon.archilex.domain.model.Meaning
import uz.qubemelon.archilex.domain.model.Translation
import uz.qubemelon.archilex.domain.model.WordItem

fun WordItemDto.toWordItem(): WordItem = WordItem(
    source = source ?: "sheet",
    meanings = meanings?.map { it.toMeaning() } ?: emptyList(),
    phonetic = phonetic ?: "",
    sourceUrls = sourceUrls?.map { it } ?: emptyList(),
    word = word ?: ""
)

private fun MeaningDto.toMeaning() = Meaning(
    translations = translations?.map { it.toTranslation() } ?: emptyList(),
    partOfSpeech = partOfSpeech ?: "",
    synonyms = synonyms?.map { it } ?: emptyList()
)

private fun TranslationDto.toTranslation() = Translation(
    lang = lang ?: "",
    word = word ?: "",
    definition = definition ?: "",
    example = example
)
