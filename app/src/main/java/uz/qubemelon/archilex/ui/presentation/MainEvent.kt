package uz.qubemelon.archilex.ui.presentation

sealed class MainEvent {
    data object OnSearchClick : MainEvent()
    data class OnInputWordChange(val inputWord: String) : MainEvent()
}