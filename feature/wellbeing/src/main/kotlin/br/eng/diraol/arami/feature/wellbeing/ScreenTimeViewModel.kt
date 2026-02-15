package br.eng.diraol.arami.feature.wellbeing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.model.DailyUsageSummary
import br.eng.diraol.arami.core.domain.repository.UsageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ScreenTimeUiState(
    val hasPermission: Boolean = false,
    val todaySummary: DailyUsageSummary? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class ScreenTimeViewModel @Inject constructor(
    private val usageRepository: UsageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScreenTimeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val hasPermission = usageRepository.hasUsageStatsPermission()
            if (!hasPermission) {
                _uiState.value = ScreenTimeUiState(hasPermission = false, isLoading = false)
                return@launch
            }

            val summary = usageRepository.getDailyUsage(LocalDate.now())
            _uiState.value = ScreenTimeUiState(
                hasPermission = true,
                todaySummary = summary,
                isLoading = false,
            )
        }
    }
}
