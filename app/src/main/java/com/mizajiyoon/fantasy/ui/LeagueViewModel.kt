package com.mizajiyoon.fantasy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizajiyoon.fantasy.data.FplEvent
import com.mizajiyoon.fantasy.data.FplRepository
import com.mizajiyoon.fantasy.data.LeagueAward
import com.mizajiyoon.fantasy.data.LeagueConfig
import com.mizajiyoon.fantasy.data.ScoutPlayer
import com.mizajiyoon.fantasy.data.SmartLineup
import com.mizajiyoon.fantasy.data.StandingEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LeagueUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val leagueName: String = "دوري فانتازي المزاجيين",
    val standings: List<StandingEntry> = emptyList(),
    val currentEvent: FplEvent? = null,
    val nextEvent: FplEvent? = null,
    val awards: List<LeagueAward> = emptyList(),
    val scoutPlayers: List<ScoutPlayer> = emptyList(),
    val smartLineup: SmartLineup? = null,
    val config: LeagueConfig = LeagueConfig(),
    val firstManager: StandingEntry? = null,
    val secondManager: StandingEntry? = null
)

class LeagueViewModel(
    private val repository: FplRepository = FplRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeagueUiState())
    val uiState: StateFlow<LeagueUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val data = repository.loadDashboard()
                _uiState.update { current ->
                    val first = current.firstManager?.let { prev ->
                        data.standings.find { it.entry == prev.entry }
                    } ?: data.standings.getOrNull(0)
                    val second = current.secondManager?.let { prev ->
                        data.standings.find { it.entry == prev.entry }
                    } ?: data.standings.getOrNull(1)

                    current.copy(
                        isLoading = false,
                        error = null,
                        leagueName = data.leagueName,
                        standings = data.standings,
                        currentEvent = data.currentEvent,
                        nextEvent = data.nextEvent,
                        awards = data.awards,
                        scoutPlayers = data.scoutPlayers,
                        smartLineup = data.smartLineup,
                        config = data.config,
                        firstManager = first,
                        secondManager = second
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "تعذر تحميل بيانات الدوري. تأكد من الاتصال بالإنترنت."
                    )
                }
            }
        }
    }

    fun selectFirstManager(entry: StandingEntry) {
        _uiState.update { it.copy(firstManager = entry) }
    }

    fun selectSecondManager(entry: StandingEntry) {
        _uiState.update { it.copy(secondManager = entry) }
    }

    fun updateLocalConfig(announcement: String, captainNote: String) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    announcement = announcement,
                    adminCaptainNote = captainNote
                )
            )
        }
    }
}
