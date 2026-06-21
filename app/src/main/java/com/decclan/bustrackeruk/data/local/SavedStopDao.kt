package com.decclan.bustrackeruk.data.local

import androidx.room.*
import com.decclan.bustrackeruk.data.model.BusStop
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedStopDao {
    @Query("SELECT * FROM saved_stops ORDER BY commonName ASC")
    fun getAllSavedStops(): Flow<List<BusStop>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_stops WHERE atcoCode = :atcoCode)")
    suspend fun isSaved(atcoCode: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStop(stop: BusStop)

    @Delete
    suspend fun deleteStop(stop: BusStop)
}