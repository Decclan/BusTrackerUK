package com.decclan.bustrackeruk.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.decclan.bustrackeruk.data.model.BusStop

@Database(entities = [BusStop::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedStopDao(): SavedStopDao
}
