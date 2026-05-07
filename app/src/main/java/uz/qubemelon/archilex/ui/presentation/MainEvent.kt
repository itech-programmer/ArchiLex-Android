package uz.qubemelon.archilex.ui.presentation

import uz.qubemelon.archilex.domain.model.DictionaryLanguage

sealed class MainEvent {
    data object OnSearchClick : MainEvent()
    data class OnInputWordChange(val inputWord: String) : MainEvent()
    data class OnLanguageSelect(val language: DictionaryLanguage) : MainEvent()
    data class OnSendFeedback(val message: String, val email: String?) : MainEvent()
}