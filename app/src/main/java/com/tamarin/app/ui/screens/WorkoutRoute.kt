package com.tamarin.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tamarin.app.audio.AudioSettings
import com.tamarin.app.service.WorkoutService
import com.tamarin.app.ui.viewmodel.ProgramsViewModel
import com.tamarin.app.workout.WorkoutEngine

/**
 * شاشة التدريب الفعلية. تبدأ جلسة جديدة إن لم تكن هناك جلسة نشطة لهذا البرنامج،
 * وتعيد الاتصال بالجلسة الجارية إن كانت موجودة.
 */
@Composable
fun WorkoutRoute(
    programId: Long,
    onExit: () -> Unit,
    programsViewModel: ProgramsViewModel = viewModel()
) {
    val context = LocalContext.current
    val view = LocalView.current
    val programs by programsViewModel.programs.collectAsState()
    val program = programs.firstOrNull { it.id == programId }
    val state by WorkoutEngine.state.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(programId, program?.id) {
        val target = program ?: return@LaunchedEffect
        if (WorkoutEngine.hasActiveSessionFor(programId)) return@LaunchedEffect

        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        WorkoutEngine.start(target, AudioSettings.repTempoSeconds)
        WorkoutService.start(context)
    }

    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    WorkoutScreen(
        state = state,
        onBack = onExit,
        onTogglePause = { WorkoutEngine.togglePause() },
        onCompleteReps = { WorkoutEngine.completeReps() },
        onStop = {
            WorkoutEngine.stop()
            onExit()
        },
        onFinish = {
            WorkoutEngine.stop()
            onExit()
        }
    )
}
