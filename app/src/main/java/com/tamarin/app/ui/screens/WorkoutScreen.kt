package com.tamarin.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tamarin.app.R
import com.tamarin.app.ui.theme.TamarinTheme
import com.tamarin.app.workout.WorkoutPhase
import com.tamarin.app.workout.WorkoutState
import com.tamarin.app.workout.formatSeconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    state: WorkoutState,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onCompleteReps: () -> Unit,
    onStop: () -> Unit,
    onFinish: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = state.programName.ifEmpty { stringResource(R.string.workout_title) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_content)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding).fillMaxSize()
        when {
            !state.hasSession -> Box(
                modifier = contentModifier,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.workout_no_session),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.phase == WorkoutPhase.FINISHED -> FinishedContent(
                modifier = contentModifier,
                onFinish = onFinish
            )
            else -> ActiveContent(
                state = state,
                modifier = contentModifier,
                onTogglePause = onTogglePause,
                onCompleteReps = onCompleteReps,
                onStop = onStop
            )
        }
    }
}

@Composable
private fun ActiveContent(
    state: WorkoutState,
    modifier: Modifier,
    onTogglePause: () -> Unit,
    onCompleteReps: () -> Unit,
    onStop: () -> Unit
) {
    val isRest = state.phase == WorkoutPhase.REST
    val ringColor = if (isRest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progress = state.progress.coerceIn(0f, 1f)

    Column(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isRest) {
                    stringResource(R.string.workout_resting)
                } else {
                    stringResource(R.string.workout_round_format, state.round, state.totalRounds)
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ringColor
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = stringResource(R.string.workout_exercise_number, state.exerciseNumber, state.exerciseCount),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(260.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.isRepsStep) {
                    Text(
                        text = state.repsDone.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.workout_reps_progress, state.reps),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = formatSeconds(state.remainingSeconds),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.exerciseName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            if (state.isRepsStep) {
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.workout_reps_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            state.nextExerciseName?.let { next ->
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "${stringResource(R.string.workout_next)}: $next",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isRepsStep) {
                Button(
                    onClick = onCompleteReps,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.workout_done))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePause,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (state.isPaused) {
                            stringResource(R.string.workout_resume)
                        } else {
                            stringResource(R.string.workout_pause)
                        }
                    )
                }
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.workout_stop),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun FinishedContent(
    modifier: Modifier,
    onFinish: () -> Unit
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.workout_finished_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = stringResource(R.string.workout_finished_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.size(24.dp))
        Button(onClick = onFinish) {
            Text(stringResource(R.string.workout_finish))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A1628)
@Composable
private fun WorkoutScreenPreview() {
    TamarinTheme {
        WorkoutScreen(
            state = WorkoutState(
                hasSession = true,
                programName = "برنامج الصدر",
                phase = WorkoutPhase.WORK,
                exerciseNumber = 1,
                exerciseCount = 3,
                exerciseName = "ضغطات الصدر",
                round = 2,
                totalRounds = 4,
                isRepsStep = true,
                reps = 12,
                repsDone = 5,
                remainingSeconds = 30,
                progress = 0.6f,
                nextExerciseName = "تمرين القرفصاء"
            ),
            onBack = {},
            onTogglePause = {},
            onCompleteReps = {},
            onStop = {},
            onFinish = {}
        )
    }
}
