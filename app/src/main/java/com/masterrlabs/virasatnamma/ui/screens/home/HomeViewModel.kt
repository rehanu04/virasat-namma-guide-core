package com.masterrlabs.virasatnamma.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// FIXED: Corrected import from data.model to data.local
import com.masterrlabs.virasatnamma.data.local.PassportStamp
import com.masterrlabs.virasatnamma.data.repository.VirasatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val stamps: List<PassportStamp> = emptyList(),
    val error: String? = null,
    val userName: String = "",
    val userEmail: String = "",
    val aiInsight: String? = null,
    val isAiLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: VirasatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun initialize(userName: String, userEmail: String) {
        _uiState.value = _uiState.value.copy(userName = userName, userEmail = userEmail)
        loadStamps(userEmail)
        fetchDailyInsight()
    }

    fun loadStamps(userEmail: String) {
        // Mocking local data load or wiring to PassportDao flow in future
        _uiState.value = _uiState.value.copy(isLoading = false)
    }

    fun fetchDailyInsight() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAiLoading = true)
            // FIXED: Using explicit result type handling for generic Result class
            when (val result = repository.getAiInsight("Bangalore Palace")) {
                is VirasatRepository.Result.Success<String> -> {
                    _uiState.value = _uiState.value.copy(
                        isAiLoading = false,
                        aiInsight = result.data
                    )
                }
                is VirasatRepository.Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isAiLoading = false,
                        aiInsight = "Explore Bangalore's rich history today!"
                    )
                }
                else -> { /* Handle other states if any */ }
            }
        }
    }
}
