package uz.qubemelon.archilex.ui.presentation

import uz.qubemelon.archilex.domain.model.DictionaryLanguage
import uz.qubemelon.archilex.domain.model.WordItem

data class MainState(
    val inputWord: String = "",
    val selectedLanguage: DictionaryLanguage = DictionaryLanguage.En,
    val isLoading: Boolean = false,
    val wordItem: WordItem? = null
)