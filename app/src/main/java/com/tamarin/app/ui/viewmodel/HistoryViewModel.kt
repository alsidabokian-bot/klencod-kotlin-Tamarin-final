package com.tamarin.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.tamarin.app.data.HistoryRepository
import com.tamarin.app.domain.WorkoutSession
import kotlinx.coroutines.flow.StateFlow

class HistoryViewModel : ViewModel() {
    val sessions: StateFlow<List<WorkoutSession>> = HistoryRepository.sessions
}
