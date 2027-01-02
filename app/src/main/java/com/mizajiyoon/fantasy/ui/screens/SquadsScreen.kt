package com.mizajiyoon.fantasy.ui.screens

import androidx.compose.runtime.Composable
import com.mizajiyoon.fantasy.data.ManagerSquadDetails
import com.mizajiyoon.fantasy.data.StandingEntry
import com.mizajiyoon.fantasy.ui.ManagerSquadsTab

@Composable
fun SquadsScreen(
    standings: List<StandingEntry>,
    selectedManager: StandingEntry?,
    squadDetails: ManagerSquadDetails?,
    isLoading: Boolean,
    error: String?,
    onSelectManager: (StandingEntry) -> Unit,
    myEntryId: Int = -1
) {
    ManagerSquadsTab(
        standings = standings,
        selectedManager = selectedManager,
        squadDetails = squadDetails,
        isLoading = isLoading,
        error = error,
        onSelectManager = onSelectManager,
        myEntryId = myEntryId
    )
}
