package com.markouzelac.privacyhardening

import android.app.Application
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.L
import com.markouzelac.privacyhardening.core.Notifier
import com.markouzelac.privacyhardening.work.Schedules

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        L.init(this)
        EventLog.init(this)
        Notifier.createChannels(this)
        Schedules.ensure(this)
    }
}
