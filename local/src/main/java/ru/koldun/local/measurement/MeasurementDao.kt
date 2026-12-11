package ru.koldun.local.measurement

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM MeasurementEntity")
    suspend fun getAllMeasurements(): List<MeasurementEntity>

    @Query("SELECT * FROM MeasurementEntity WHERE id = :id")
    suspend fun getMeasurementBy(id: String): MeasurementEntity?

    @Insert(entity = MeasurementEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurementEntity: MeasurementEntity)
}