package com.tamarin.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.tamarin.app.MainActivity
import com.tamarin.app.R
import com.tamarin.app.workout.WorkoutEngine
import com.tamarin.app.workout.WorkoutPhase
import com.tamarin.app.workout.WorkoutState
import com.tamarin.app.workout.formatSeconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * خدمة في المقدمة تُبقي المؤقت يعمل عندما يكون التطبيق في الخلفية أو الشاشة مطفأة.
 * تعرض إشعاراً دائماً فيه أزرار الإيقاف المؤقت والإيقاف.
 */
class WorkoutService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observing = false
    private var lastNotificationKey = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(WorkoutEngine.state.value),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )

        when (intent?.action) {
            ACTION_TOGGLE -> WorkoutEngine.togglePause()
            ACTION_STOP -> WorkoutEngine.stop()
        }

        if (!observing) {
            observing = true
            scope.launch {
                WorkoutEngine.state.collect { state -> onStateChanged(state) }
            }
        }
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun onStateChanged(state: WorkoutState) {
        if (!state.hasSession || state.phase == WorkoutPhase.FINISHED) {
            stopServiceNow()
            return
        }
        val key = listOf(
            state.phase, state.isPaused, state.remainingSeconds,
            state.exerciseName, state.repsDone, state.reps, state.programName
        ).joinToString("|")
        if (key == lastNotificationKey) return
        lastNotificationKey = key
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun stopServiceNow() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(state: WorkoutState): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val finished = state.phase == WorkoutPhase.FINISHED
        val text = when {
            finished -> getString(R.string.notification_finished)
            state.phase == WorkoutPhase.REST ->
                getString(R.string.notification_rest, formatSeconds(state.remainingSeconds))
            state.isRepsStep ->
                getString(R.string.notification_reps, state.exerciseName, state.repsDone, state.reps)
            else ->
                getString(R.string.notification_time, state.exerciseName, formatSeconds(state.remainingSeconds))
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(state.programName.ifEmpty { getString(R.string.app_name) })
            .setContentText(text)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

        if (!finished) {
            val toggleLabel = if (state.isPaused) R.string.workout_resume else R.string.workout_pause
            builder.addAction(0, getString(toggleLabel), servicePendingIntent(ACTION_TOGGLE, 1))
            builder.addAction(0, getString(R.string.workout_stop), servicePendingIntent(ACTION_STOP, 2))
        }
        return builder.build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, WorkoutService::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    companion object {
        const val CHANNEL_ID = "workout_timer"
        const val NOTIFICATION_ID = 1001

        private const val ACTION_START = "com.tamarin.app.action.START"
        private const val ACTION_TOGGLE = "com.tamarin.app.action.TOGGLE"
        private const val ACTION_STOP = "com.tamarin.app.action.STOP"

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, WorkoutService::class.java).setAction(ACTION_START)
            )
        }
    }
}
