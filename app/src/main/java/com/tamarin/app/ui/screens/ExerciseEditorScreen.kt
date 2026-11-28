package com.tamarin.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tamarin.app.R
import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.ExerciseForm
import com.tamarin.app.domain.ExerciseMode
import com.tamarin.app.ui.components.EmptyState
import com.tamarin.app.ui.viewmodel.ProgramsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseEditorScreen(
    programId: Long,
    exerciseId: Long?,
    onDone: () -> Unit,
    viewModel: ProgramsViewModel = viewModel()
) {
    val programs by viewModel.programs.collectAsState()
    val loaded by viewModel.loaded.collectAsState()
    val programExists = programs.any { it.id == programId }
    val existing: Exercise? = programs
        .firstOrNull { it.id == programId }
        ?.exercises
        ?.firstOrNull { it.id == exerciseId }
    val isEditing = exerciseId != null

    var form by remember(exerciseId, loaded) {
        mutableStateOf(existing?.let { ExerciseForm.from(it) } ?: ExerciseForm())
    }
    val errors = form.errors()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        stringResource(
                            if (isEditing) R.string.exercise_edit_title else R.string.exercise_new_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_content)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (!loaded) {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (!programExists || (isEditing && existing == null)) {
            EmptyState(
                icon = Icons.Filled.FitnessCenter,
                title = stringResource(R.string.program_not_found),
                message = stringResource(R.string.program_not_found_message),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = { form = form.copy(name = it) },
                    label = { Text(stringResource(R.string.exercise_name_label)) },
                    isError = errors.name,
                    supportingText = {
                        if (errors.name) Text(stringResource(R.string.error_required))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                NumberField(
                    value = form.rounds,
                    onValueChange = { form = form.copy(rounds = it) },
                    label = stringResource(R.string.exercise_rounds_label),
                    isError = errors.rounds,
                    errorText = stringResource(R.string.error_rounds)
                )

                Text(
                    text = stringResource(R.string.exercise_mode_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = form.mode == ExerciseMode.REPS,
                        onClick = { form = form.copy(mode = ExerciseMode.REPS) },
                        label = { Text(stringResource(R.string.mode_reps)) }
                    )
                    FilterChip(
                        selected = form.mode == ExerciseMode.DURATION,
                        onClick = { form = form.copy(mode = ExerciseMode.DURATION) },
                        label = { Text(stringResource(R.string.mode_duration)) }
                    )
                }

                if (form.mode == ExerciseMode.REPS) {
                    NumberField(
                        value = form.reps,
                        onValueChange = { form = form.copy(reps = it) },
                        label = stringResource(R.string.exercise_reps_label),
                        isError = errors.reps,
                        errorText = stringResource(R.string.error_reps)
                    )
                } else {
                    NumberField(
                        value = form.durationSeconds,
                        onValueChange = { form = form.copy(durationSeconds = it) },
                        label = stringResource(R.string.exercise_duration_label),
                        isError = errors.seconds,
                        errorText = stringResource(R.string.error_seconds)
                    )
                }

                NumberField(
                    value = form.restSeconds,
                    onValueChange = { form = form.copy(restSeconds = it) },
                    label = stringResource(R.string.exercise_rest_label),
                    isError = errors.rest,
                    errorText = stringResource(R.string.error_rest)
                )

                Button(
                    onClick = {
                        form.toExercise(exerciseId ?: 0L)?.let { exercise ->
                            viewModel.saveExercise(programId, exercise)
                            onDone()
                        }
                    },
                    enabled = !errors.hasAny,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    errorText: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        isError = isError,
        supportingText = { if (isError) Text(errorText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}
