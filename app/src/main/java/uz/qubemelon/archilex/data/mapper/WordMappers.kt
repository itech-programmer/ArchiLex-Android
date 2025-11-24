package uz.qubemelon.archilex.data.mapper

import uz.qubemelon.archilex.data.remote.dto.DefinitionDto
import uz.qubemelon.archilex.data.remote.dto.MeaningDto
import uz.qubemelon.archilex.data.remote.dto.WordItemDto
import uz.qubemelon.archilex.domain.model.Definition
import uz.qubemelon.archilex.domain.model.Meaning
import uz.qubemelon.archilex.domain.model.WordItem

fun WordItemDto.toWordItem(): WordItem = WordItem(
    meanings = meanings?.map { it.toMeaning() } ?: emptyList(),
    phonetic = phonetic ?: "",
    sourceUrls = sourceUrls?.map { it } ?: emptyList(),
    word = word ?: ""
)

private fun MeaningDto.toMeaning() = Meaning(
    definitions = definitions?.map { it.toDefinition() } ?: emptyList(),
    partOfSpeech = partOfSpeech ?: "",
    synonyms = synonyms?.map { it } ?: emptyList()
)

private fun DefinitionDto.toDefinition() = Definition(
    definition = definition ?: "",
    example = example ?: ""
)