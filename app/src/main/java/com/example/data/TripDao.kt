package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Query("SELECT * FROM trip_summaries ORDER BY startTime DESC")
    fun getAllTrips(): Flow<List<TripSummaryEntity>>

    @Query("SELECT * FROM trip_summaries WHERE isDemo = 0 ORDER BY startTime DESC")
    fun getRealTrips(): Flow<List<TripSummaryEntity>>

    @Query("SELECT * FROM trip_summaries WHERE id = :id LIMIT 1")
    suspend fun getTripById(id: Long): TripSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripSummaryEntity): Long

    @Query("DELETE FROM trip_summaries WHERE id = :id")
    suspend fun deleteTripById(id: Long)

    @Query("DELETE FROM trip_summaries")
    suspend fun deleteAllTrips()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveProgress(progress: ActiveTripProgressEntity)

    @Query("SELECT * FROM active_trip_progress WHERE id = 1 LIMIT 1")
    suspend fun getActiveProgress(): ActiveTripProgressEntity?

    @Query("DELETE FROM active_trip_progress")
    suspend fun clearActiveProgress()
}
