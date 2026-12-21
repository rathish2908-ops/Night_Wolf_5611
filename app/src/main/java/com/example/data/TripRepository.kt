package com.example.data

import com.example.model.TripSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepository(private val tripDao: TripDao) {

    val allTrips: Flow<List<TripSummary>> = tripDao.getAllTrips().map { entities ->
        entities.map { it.toDomainModel() }
    }

    val realTrips: Flow<List<TripSummary>> = tripDao.getRealTrips().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun insertTrip(summary: TripSummary): Long {
        val entity = TripSummaryEntity.fromDomainModel(summary)
        return tripDao.insertTrip(entity)
    }

    suspend fun deleteTripById(id: Long) {
        tripDao.deleteTripById(id)
    }

    suspend fun deleteAllTrips() {
        tripDao.deleteAllTrips()
    }

    suspend fun saveActiveProgress(progress: ActiveTripProgressEntity) {
        tripDao.saveActiveProgress(progress)
    }

    suspend fun getActiveProgress(): ActiveTripProgressEntity? {
        return tripDao.getActiveProgress()
    }

    suspend fun clearActiveProgress() {
        tripDao.clearActiveProgress()
    }

    suspend fun recoverInterruptedTrip(): TripSummary? {
        val active = tripDao.getActiveProgress() ?: return null
        val summary = active.toTripSummary()
        insertTrip(summary)
        tripDao.clearActiveProgress()
        return summary
    }
}
