package com.wave.app

import android.app.Application
import com.wave.app.data.SettingsStore
import com.wave.app.data.WaveDatabase
import com.wave.app.data.WaveRepository
import com.wave.app.notify.PaymentReminder
import com.wave.app.util.MoneySettings

class WaveApp : Application() {
    lateinit var repository: WaveRepository
        private set
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WaveRepository(WaveDatabase.create(this))
        settings = SettingsStore(this)
        MoneySettings.currency = settings.state.value.currency
        PaymentReminder.createChannel(this)
        PaymentReminder.scheduleDailyCheck(this)
    }
}
