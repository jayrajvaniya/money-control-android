package com.moneycontrol.app

import android.app.Application
import com.moneycontrol.app.data.AppDatabase
import com.moneycontrol.app.notification.NotificationHelper
import com.moneycontrol.app.repository.MoneyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MoneyControlApp : Application() {

    lateinit var repository: MoneyRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        repository = MoneyRepository(db)
        NotificationHelper.createChannels(this)

        // Seed default categories once, on first launch
        CoroutineScope(Dispatchers.IO).launch {
            repository.seedDefaultCategoriesIfEmpty()
        }
    }
}
