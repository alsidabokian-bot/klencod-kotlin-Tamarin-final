package com.tamarin.app.data

import android.content.Context
import com.tamarin.app.data.db.ProgramDao
import com.tamarin.app.data.db.ProgramEntity
import com.tamarin.app.data.db.TamarinDatabase
import com.tamarin.app.data.db.toDomain
import com.tamarin.app.data.db.toEntity
import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.Program
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * مستودع البرامج والتمارين المحفوظة في Room.
 * الواجهة مرتبطة بقاعدة البيانات مباشرة، وأي تغيير ينعكس تلقائياً على الشاشات.
 */
object ProgramRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var dao: ProgramDao? = null

    private val _programs = MutableStateFlow<List<Program>>(emptyList())
    val programs: StateFlow<List<Program>> = _programs.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    /** true بعد أول قراءة من قاعدة البيانات. */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    fun init(context: Context) {
        if (dao != null) return
        val programDao = TamarinDatabase.get(context).programDao()
        dao = programDao
        scope.launch {
            programDao.observeAll()
                .map { rows -> rows.map { it.toDomain() } }
                .collect {
                    _programs.value = it
                    _loaded.value = true
                }
        }
    }

    private fun requireDao(): ProgramDao =
        checkNotNull(dao) { "ProgramRepository.init must be called before use" }

    fun addProgram(name: String) {
        scope.launch {
            requireDao().insertProgram(ProgramEntity(name = name.trim()))
        }
    }

    fun renameProgram(programId: Long, name: String) {
        scope.launch {
            requireDao().renameProgram(programId, name.trim())
        }
    }

    fun deleteProgram(programId: Long) {
        scope.launch {
            requireDao().deleteProgram(programId)
        }
    }

    /** يضيف التمرين إذا كان معرّفه 0، وإلا يحدّث التمرين الموجود مع الحفاظ على ترتيبه. */
    fun saveExercise(programId: Long, exercise: Exercise) {
        scope.launch {
            val db = requireDao()
            if (exercise.id == 0L) {
                val position = db.countExercises(programId)
                db.insertExercise(exercise.toEntity(programId, position))
            } else {
                val existing = db.getExercise(exercise.id) ?: return@launch
                db.updateExercise(exercise.toEntity(programId, existing.position))
            }
        }
    }

    fun deleteExercise(programId: Long, exerciseId: Long) {
        scope.launch {
            requireDao().deleteExercise(exerciseId)
        }
    }
}
