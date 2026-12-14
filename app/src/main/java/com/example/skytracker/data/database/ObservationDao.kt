package com.example.skytracker.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class ObservationWithReceipt(
    @Embedded val observation: ObservationEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "observation_id"
    )
    val receipt: ReceiptEntity?
)

@Dao
interface ObservationDao {

    @Transaction
    @Query("SELECT * FROM observations ORDER BY timestamp DESC")
    fun getAllObservationsWithReceipts(): Flow<List<ObservationWithReceipt>>

    @Transaction
    @Query("SELECT * FROM observations WHERE object_type = :type ORDER BY timestamp DESC")
    fun getObservationsByType(type: String): Flow<List<ObservationWithReceipt>>

    @Transaction
    @Query("SELECT * FROM observations WHERE id = :id")
    suspend fun getObservationById(id: String): ObservationWithReceipt?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObservation(observation: ObservationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceipt(receipt: ReceiptEntity)

    @Transaction
    suspend fun insertObservationWithReceipt(observation: ObservationEntity, receipt: ReceiptEntity) {
        insertObservation(observation)
        insertReceipt(receipt)
    }

    @Query("UPDATE observations SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: String, notes: String)

    @Query("DELETE FROM observations WHERE id = :id")
    suspend fun deleteObservation(id: String)

    @Query("DELETE FROM observations")
    suspend fun deleteAllObservations()
}
