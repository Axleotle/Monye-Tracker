package com.apuri.moneytracker

import android.app.Application
import com.apuri.moneytracker.data.MoneyDatabase
import com.apuri.moneytracker.data.MoneyRepository

class MoneyTrackerApp : Application() {
    val database by lazy { MoneyDatabase.getInstance(this) }
    val repository by lazy { MoneyRepository(database.moneyDao()) }
}
