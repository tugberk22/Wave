package com.wave.app

import android.app.Application
import com.wave.app.data.ProfileManager
import com.wave.app.notify.PaymentReminder

class WaveApp : Application() {
    lateinit var profiles: ProfileManager
        private set

    override fun onCreate() {
        super.onCreate()
        profiles = ProfileManager(this)
        PaymentReminder.createChannel(this)
        PaymentReminder.scheduleDailyCheck(this)
    }
}
