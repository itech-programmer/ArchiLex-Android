package uz.qubemelon.archilex.ui.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.qubemelon.archilex.core.common.Result
import uz.qubemelon.archilex.core.common.showToast
import uz.qubemelon.archilex.domain.repository.DictionaryRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: DictionaryRepository
) : ViewModel() {

    private val _mainState = MutableStateFlow(MainState())
    val mainState = _mainState.asStateFlow()

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object FeedbackSent : UiEvent()
    }

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var searchJob: Job? = null

    fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.OnSearchClick -> {
                val word = mainState.value.inputWord.trim()
                if (word.isEmpty()) {
                    viewModelScope.launch {
                        _uiEvent.emit(UiEvent.ShowToast("Please enter a word"))
                    }
                    return
                }

                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    loadWordResult(
                        word = word,
                        lang = mainState.value.selectedLanguage.apiValue
                    )
                }
            }

            is MainEvent.OnInputWordChange -> {
                _mainState.update {
                    it.copy(inputWord = event.inputWord)
                }
            }

            is MainEvent.OnLanguageSelect -> {
                _mainState.update {
                    it.copy(selectedLanguage = event.language)
                }
            }

            is MainEvent.OnSendFeedback -> {
                viewModelScope.launch {
                    when (val result = repository.sendFeedback(event.message, event.email)) {
                        is Result.Success -> {
                            _uiEvent.emit(UiEvent.ShowToast("Feedback sent"))
                            _uiEvent.emit(UiEvent.FeedbackSent)
                        }
                        is Result.Error -> {
                            _uiEvent.emit(UiEvent.ShowToast(result.message ?: "Error"))
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private suspend fun loadWordResult(word: String, lang: String) {
        repository.getWordResult(word = word, lang = lang)
            .flowOn(Dispatchers.IO)
            .collect { wordItemResult ->
                when (wordItemResult) {
                    is Result.Error -> {
                        _mainState.update {
                            it.copy(isLoading = false)
                        }
                        _uiEvent.emit(
                            UiEvent.ShowToast(wordItemResult.message ?: "Error!")
                        )
                    }

                    is Result.Loading -> {
                        _mainState.update {
                            it.copy(isLoading = true)
                        }
                    }

                    is Result.Success -> {
                        _mainState.update {
                            it.copy(
                                isLoading = false,
                                wordItem = wordItemResult.data
                            )
                        }
                    }
                }
            }
    }
}