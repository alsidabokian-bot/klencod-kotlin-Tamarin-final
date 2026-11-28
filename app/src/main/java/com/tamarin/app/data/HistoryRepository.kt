package com.tamarin.app.data

import android.content.Context
import com.tamarin.app.data.db.SessionDao
import com.tamarin.app.data.db.TamarinDatabase
import com.tamarin.app.data.db.toDomain
import com.tamarin.app.data.db.toEntity
import com.tamarin.app.domain.WorkoutSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** سجل الجلسات المحفوظة في Room، وهو مصدر الإحصائيات. */
object HistoryRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var dao: SessionDao? = null

    private val _sessions = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val sessions: StateFlow<List<WorkoutSession>> = _sessions.asStateFlow()

    fun init(context: Context) {
        if (dao != null) return
        val sessionDao = TamarinDatabase.get(context).sessionDao()
        dao = sessionDao
        scope.launch {
            sessionDao.observeAll()
                .map { rows -> rows.map { it.toDomain() } }
                .collect { _sessions.value = it }
        }
    }

    fun record(session: WorkoutSession) {
        scope.launch {
            dao?.insert(session.toEntity())
        }
    }
}
