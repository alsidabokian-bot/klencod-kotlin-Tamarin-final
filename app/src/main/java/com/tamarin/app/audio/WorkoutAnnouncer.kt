package com.tamarin.app.audio

import android.content.Context
import com.tamarin.app.R
import com.tamarin.app.workout.WorkoutEvent

/** يترجم أحداث التدريب إلى أصوات ونطق حسب الإعدادات. */
class WorkoutAnnouncer(private val context: Context) {

    fun handle(event: WorkoutEvent) {
        when (event) {
            is WorkoutEvent.WorkStarted -> {
                if (AudioSettings.alertSoundsEnabled) AudioPlayer.playStart()
                if (AudioSettings.voiceEnabled) {
                    AudioPlayer.speak(
                        context.getString(R.string.announce_work, event.exerciseName, event.round)
                    )
                }
            }
            is WorkoutEvent.RestStarted -> {
                if (AudioSettings.alertSoundsEnabled) AudioPlayer.playRest()
                if (AudioSettings.voiceEnabled) {
                    AudioPlayer.speak(context.getString(R.string.announce_rest))
                }
            }
            is WorkoutEvent.RepCounted -> {
                if (AudioSettings.voiceEnabled) AudioPlayer.speak(event.count.toString())
            }
            is WorkoutEvent.Countdown -> {
                if (AudioSettings.voiceEnabled) AudioPlayer.speak(event.seconds.toString())
            }
            is WorkoutEvent.Finished -> {
                if (AudioSettings.alertSoundsEnabled) AudioPlayer.playFinish()
                if (AudioSettings.voiceEnabled) {
                    AudioPlayer.speak(context.getString(R.string.announce_finished))
                }
            }
        }
    }
}
