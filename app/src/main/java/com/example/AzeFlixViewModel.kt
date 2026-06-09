package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AzeFlixUiState {
    object Loading : AzeFlixUiState
    data class Success(val items: List<MediaItemData>) : AzeFlixUiState
    data class Error(val message: String) : AzeFlixUiState
}

class AzeFlixViewModel : ViewModel() {

    private val _rawState = MutableStateFlow<AzeFlixUiState>(AzeFlixUiState.Loading)
    val rawState: StateFlow<AzeFlixUiState> = _rawState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val streamUrl = "https://raw.githubusercontent.com/faridisgame77-svg/ServerFilmApp82.194.0.345/main/81.124.0.244StreamServerProxy"

    init {
        loadStreams()
    }

    fun loadStreams() {
        viewModelScope.launch {
            _rawState.value = AzeFlixUiState.Loading
            try {
                val parsed = StreamParser.fetchAndParseStreams(streamUrl)
                _rawState.value = AzeFlixUiState.Success(parsed)
            } catch (e: Exception) {
                _rawState.value = AzeFlixUiState.Error(e.message ?: "Məlumat yüklənərkən xəta baş verdi.")
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}
