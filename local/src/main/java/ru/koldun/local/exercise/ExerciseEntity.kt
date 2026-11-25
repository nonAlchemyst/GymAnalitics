package ru.koldun.local.exercise

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity
data class ExerciseEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo(name = "date") val date: Long
)

@Entity
data class MeasurementEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo("name") val name: String
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MeasurementEntity::class,
            parentColumns = ["id"],
            childColumns = ["measurement_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("exercise_id"),
        Index("measurement_id")
    ]
)
data class GymnasticEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo("exercise_id") val exerciseId: String,
    @ColumnInfo("name") val name: String,
    @ColumnInfo("count") val count: Int,
    @ColumnInfo("measurement_id") val measurementId: String,
    @ColumnInfo("measurement_count") val measurementCount: Int
)