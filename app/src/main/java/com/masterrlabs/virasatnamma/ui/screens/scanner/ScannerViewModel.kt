package com.masterrlabs.virasatnamma.ui.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterrlabs.virasatnamma.data.remote.VirasatApiService
import com.masterrlabs.virasatnamma.data.repository.VirasatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val isProcessing: Boolean = false,
    val successMessage: String? = null,
    val hiddenFact: String? = null,
    val error: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val repository: VirasatRepository,
    private val api: VirasatApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var lastProcessedCode: String? = null

    fun processScan(rawCode: String, userEmail: String) {
        if (rawCode == lastProcessedCode || _uiState.value.isProcessing) return
        lastProcessedCode = rawCode

        val siteId = when (rawCode.trim()) {
            "BNG_PALACE_001" -> "site_001"
            "BNG_SOUDHA_002" -> "site_002"
            "BNG_TIPU_003"   -> "site_003"
            "HMP_RUINS_004"   -> "site_004"
            "BLR_CHEN_005"   -> "site_005"
            "MYS_PAL_006"    -> "site_006"
            "HLB_TEM_007"    -> "site_007"
            "PAT_TEM_008"    -> "site_008"
            "BIJ_GOL_009"    -> "site_009"
            "SHR_BAH_010"    -> "site_010"
            else -> null
        }

        if (siteId == null) {
            _uiState.value = _uiState.value.copy(error = "Invalid Virasat QR Code")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null, hiddenFact = null)
            
            // 1. Fetch the hidden fact from Gemini (Backend)
            val factResponse = try {
                val res = api.getScanFact(siteId)
                if (res.isSuccessful) res.body()?.get("hidden_fact") else null
            } catch (e: Exception) { null }

            // 2. Unlock the site in local/remote DB
            when (val result = repository.unlockSite(userEmail, siteId)) {
                is VirasatRepository.Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        successMessage = result.data,
                        hiddenFact = factResponse
                    )
                }
                is VirasatRepository.Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = result.message
                    )
                }
            }
        }
    }
    
    fun dismissSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null, hiddenFact = null)
        lastProcessedCode = null
    }
}