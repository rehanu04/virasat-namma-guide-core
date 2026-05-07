package com.masterrlabs.virasatnamma.ui.screens.audio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterrlabs.virasatnamma.data.model.HeritageSite
import com.masterrlabs.virasatnamma.data.repository.VirasatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VoiceGuideUiState(
    val sites: List<HeritageSite> = emptyList(),
    val activeSite: HeritageSite? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class VoiceGuideViewModel @Inject constructor(
    private val repository: VirasatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceGuideUiState())
    val uiState: StateFlow<VoiceGuideUiState> = _uiState.asStateFlow()

    init {
        fetchSites()
    }

    fun fetchSites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = repository.getHeritageSites()) {
                is VirasatRepository.Result.Success -> {
                    _uiState.value = _uiState.value.copy(sites = result.data, isLoading = false)
                }
                is VirasatRepository.Result.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message, isLoading = false)
                }
            }
        }
    }

    fun selectSite(site: HeritageSite) {
        _uiState.value = _uiState.value.copy(activeSite = site)
    }

    fun startPlayback() {
        _uiState.value = _uiState.value.copy(isPlaying = true)
    }

    fun stopPlayback() {
        _uiState.value = _uiState.value.copy(isPlaying = false)
    }
}
