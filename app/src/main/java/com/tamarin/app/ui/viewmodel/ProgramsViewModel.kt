package com.tamarin.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.tamarin.app.data.ProgramRepository
import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.Program
import kotlinx.coroutines.flow.StateFlow

class ProgramsViewModel : ViewModel() {

    val programs: StateFlow<List<Program>> = ProgramRepository.programs

    val loaded: StateFlow<Boolean> = ProgramRepository.loaded

    fun addProgram(name: String) = ProgramRepository.addProgram(name)

    fun renameProgram(programId: Long, name: String) =
        ProgramRepository.renameProgram(programId, name)

    fun deleteProgram(programId: Long) = ProgramRepository.deleteProgram(programId)

    fun saveExercise(programId: Long, exercise: Exercise) =
        ProgramRepository.saveExercise(programId, exercise)

    fun deleteExercise(programId: Long, exerciseId: Long) =
        ProgramRepository.deleteExercise(programId, exerciseId)
}
