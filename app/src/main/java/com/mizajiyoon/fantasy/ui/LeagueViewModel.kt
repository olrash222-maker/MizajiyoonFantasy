package com.mizajiyoon.fantasy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mizajiyoon.fantasy.data.FixtureDisplayItem
import com.mizajiyoon.fantasy.data.FplEvent
import com.mizajiyoon.fantasy.data.FplRepository
import com.mizajiyoon.fantasy.data.GameweekHistory
import com.mizajiyoon.fantasy.data.LeagueAward
import com.mizajiyoon.fantasy.data.LeagueConfig
import com.mizajiyoon.fantasy.data.ManagerSquadDetails
import com.mizajiyoon.fantasy.data.ScoutPlayer
import com.mizajiyoon.fantasy.data.SmartLineup
import com.mizajiyoon.fantasy.data.StandingEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LeagueUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOfflineCache: Boolean = false,
    val isDarkMode: Boolean = false,
    val lastUpdatedMillis: Long = 0L,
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
    val secondManager: StandingEntry? = null,
    val selectedManagerForDetails: StandingEntry? = null,
    val selectedManagerHistory: List<GameweekHistory> = emptyList(),
    val isLoadingManagerHistory: Boolean = false,
    val managerHistoryError: String? = null,
    val selectedSquadManager: StandingEntry? = null,
    val selectedSquadDetails: ManagerSquadDetails? = null,
    val isLoadingSquad: Boolean = false,
    val squadError: String? = null,
    val fixtures: List<FixtureDisplayItem> = emptyList(),
    val isLoadingFixtures: Boolean = false,
    val hasLiveMatch: Boolean = false
)

class LeagueViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: FplRepository = FplRepository(context = application)

    private val _uiState = MutableStateFlow(
        LeagueUiState(isDarkMode = repository.isDarkModeSaved())
    )
    val uiState: StateFlow<LeagueUiState> = _uiState.asStateFlow()

    @Volatile
    private var isAutoRefreshEnabled = true

    init {
        refresh()
        startAutoRefresh()
    }

    fun setAutoRefreshEnabled(enabled: Boolean) {
        isAutoRefreshEnabled = enabled
    }

    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (isActive) {
                val interval = if (_uiState.value.hasLiveMatch) {
                    LIVE_REFRESH_INTERVAL_MS
                } else {
                    IDLE_REFRESH_INTERVAL_MS
                }
                delay(interval)
                if (isAutoRefreshEnabled) {
                    refresh()
                }
            }
        }
    }

    fun loadFixtures() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFixtures = true) }
            try {
                val items = repository.loadFixtures()
                val liveNow = items.any { it.started && !it.finished && !it.finishedProvisional }
                _uiState.update {
                    it.copy(
                        fixtures = items,
                        hasLiveMatch = liveNow,
                        isLoadingFixtures = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingFixtures = false) }
            }
        }
    }

    fun refresh(forceRefreshBootstrap: Boolean = false) {
        viewModelScope.launch {
            val hasData = _uiState.value.standings.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = !hasData,
                    isRefreshing = hasData,
                    error = null
                )
            }
            try {
                val data = repository.loadDashboard(forceRefreshBootstrap = forceRefreshBootstrap)
                _uiState.update { current ->
                    val first = current.firstManager?.let { prev ->
                        data.standings.find { it.entry == prev.entry }
                    } ?: data.standings.getOrNull(0)
                    val second = current.secondManager?.let { prev ->
                        data.standings.find { it.entry == prev.entry }
                    } ?: data.standings.getOrNull(1)
                    val squadMgr = current.selectedSquadManager?.let { prev ->
                        data.standings.find { it.entry == prev.entry }
                    } ?: data.standings.getOrNull(0)

                    current.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isOfflineCache = false,
                        lastUpdatedMillis = System.currentTimeMillis(),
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
                        secondManager = second,
                        selectedSquadManager = squadMgr
                    )
                }
                loadFixtures()
                val activeMgr = _uiState.value.selectedSquadManager
                val activeEventId = _uiState.value.currentEvent?.id
                if (activeMgr != null && activeEventId != null) {
                    try {
                        val updatedSquad = repository.loadManagerSquadDetails(activeMgr.entry, activeEventId)
                        _uiState.update { it.copy(selectedSquadDetails = updatedSquad) }
                    } catch (_: Exception) {
                        // Keep previous squad details on transient error
                    }
                }
            } catch (_: Exception) {
                val cached = repository.getCachedDashboard()
                if (cached != null) {
                    _uiState.update { current ->
                        val first = current.firstManager?.let { prev ->
                            cached.standings.find { it.entry == prev.entry }
                        } ?: cached.standings.getOrNull(0)
                        val second = current.secondManager?.let { prev ->
                            cached.standings.find { it.entry == prev.entry }
                        } ?: cached.standings.getOrNull(1)
                        val squadMgr = current.selectedSquadManager?.let { prev ->
                            cached.standings.find { it.entry == prev.entry }
                        } ?: cached.standings.getOrNull(0)

                        current.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isOfflineCache = true,
                            error = null,
                            leagueName = cached.leagueName,
                            standings = cached.standings,
                            currentEvent = cached.currentEvent,
                            nextEvent = cached.nextEvent,
                            awards = cached.awards,
                            scoutPlayers = cached.scoutPlayers,
                            smartLineup = cached.smartLineup,
                            config = cached.config,
                            firstManager = first,
                            secondManager = second,
                            selectedSquadManager = squadMgr
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = "تعذر تحميل بيانات الدوري. تأكد من الاتصال بالإنترنت."
                        )
                    }
                }
            }
        }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        repository.saveDarkMode(next)
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun selectSquadManager(entry: StandingEntry) {
        val eventId = _uiState.value.currentEvent?.id ?: _uiState.value.nextEvent?.id ?: return
        _uiState.update {
            it.copy(
                selectedSquadManager = entry,
                selectedSquadDetails = null,
                isLoadingSquad = true,
                squadError = null
            )
        }
        viewModelScope.launch {
            try {
                val details = repository.loadManagerSquadDetails(entry.entry, eventId)
                _uiState.update {
                    it.copy(
                        selectedSquadDetails = details,
                        isLoadingSquad = false,
                        squadError = null
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingSquad = false,
                        squadError = "تعذر تحميل تشكيلة المدرب. تأكد من الاتصال بالإنترنت."
                    )
                }
            }
        }
    }

    fun openManagerDetails(entry: StandingEntry) {
        _uiState.update {
            it.copy(
                selectedManagerForDetails = entry,
                selectedManagerHistory = emptyList(),
                isLoadingManagerHistory = true,
                managerHistoryError = null
            )
        }
        viewModelScope.launch {
            try {
                val response = repository.loadEntryHistory(entry.entry)
                _uiState.update {
                    it.copy(
                        selectedManagerHistory = response.current,
                        isLoadingManagerHistory = false,
                        managerHistoryError = null
                    )
                }
            } catch (_: Exception) {
                val cached = repository.getCachedEntryHistory(entry.entry)
                _uiState.update {
                    it.copy(
                        selectedManagerHistory = cached?.current.orEmpty(),
                        isLoadingManagerHistory = false,
                        managerHistoryError = if (cached != null) {
                            "يتم عرض آخر نسخة محفوظة (بدون إنترنت)."
                        } else {
                            "تعذر تحميل سجل المدرب. تأكد من الاتصال بالإنترنت."
                        }
                    )
                }
            }
        }
    }

    fun dismissManagerDetails() {
        _uiState.update {
            it.copy(
                selectedManagerForDetails = null,
                selectedManagerHistory = emptyList(),
                isLoadingManagerHistory = false,
                managerHistoryError = null
            )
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

    fun publishAdminConfig(
        announcement: String,
        captainNote: String,
        whatsappInvite: String,
        adminPin: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    config = it.config.copy(
                        announcement = announcement,
                        adminCaptainNote = captainNote,
                        whatsappInvite = whatsappInvite,
                        adminPin = adminPin
                    )
                )
            }
            val ok = repository.publishConfigToFirestore(
                announcement = announcement,
                captainNote = captainNote,
                whatsappInvite = whatsappInvite,
                adminPin = adminPin
            )
            onResult(ok)
        }
    }

    companion object {
        private const val LIVE_REFRESH_INTERVAL_MS = 60_000L
        private const val IDLE_REFRESH_INTERVAL_MS = 5 * 60_000L
    }
}
