package com.tamarin.app

import android.app.Application
import com.tamarin.app.audio.AudioPlayer
import com.tamarin.app.data.HistoryRepository
import com.tamarin.app.data.ProgramRepository
import com.tamarin.app.data.settings.AppSettingsStore
import com.tamarin.app.audio.WorkoutAnnouncer
import com.tamarin.app.workout.WorkoutEngine

class TamarinApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ProgramRepository.init(this)
        HistoryRepository.init(this)
        AppSettingsStore.init(this)
        AudioPlayer.init(this)
        val announcer = WorkoutAnnouncer(this)
        WorkoutEngine.eventSink = { event -> announcer.handle(event) }
        WorkoutEngine.sessionSink = { session -> HistoryRepository.record(session) }
    }
}
