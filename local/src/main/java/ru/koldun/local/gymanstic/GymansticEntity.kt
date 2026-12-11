package ru.koldun.local.gymanstic

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import ru.koldun.local.exercise.ExerciseEntity
import ru.koldun.local.measurement.MeasurementEntity

@Entity
data class GymnasticEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo(name = "name") val name: String
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GymnasticEntity::class,
            parentColumns = ["id"],
            childColumns = ["gymnastic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("exercise_id"),
        Index("gymnastic_id")
    ]
)
data class ExerciseGymnasticEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo("exercise_id") val exerciseId: String,
    @ColumnInfo("gymnastic_id") val gymnasticId: String,
    @ColumnInfo(name = "date") val date: Long,
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = ExerciseGymnasticEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_gymnastic_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MeasurementEntity::class,
            parentColumns = ["id"],
            childColumns = ["measurement_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("exercise_gymnastic_id"),
        Index("measurement_id")
    ]
)
data class ExerciseGymnasticRepEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo("exercise_gymnastic_id") val exerciseGymnasticId: String,
    @ColumnInfo("count") val count: Int,
    @ColumnInfo("measurement_id") val measurementId: String,
    @ColumnInfo("measurementCount") val measurementCount: Float
)

data class GymnasticWithReps(
    @Embedded val exerciseGymnastic: ExerciseGymnasticEntity,
    @Relation(
        parentColumn = "gymnastic_id",
        entityColumn = "id"
    )
    val gymnastic: GymnasticEntity,
    @Relation(
        entity = ExerciseGymnasticRepEntity::class,
        parentColumn = "id",
        entityColumn = "exercise_gymnastic_id"
    )
    val reps: List<RepWithMeasurement>
)

data class ExerciseWithGymnasticsAndReps(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        entity = ExerciseGymnasticEntity::class,
        parentColumn = "id",
        entityColumn = "exercise_id"
    )
    val gymnastics: List<GymnasticWithReps>
)

data class RepWithMeasurement(
    @Embedded val rep: ExerciseGymnasticRepEntity,
    @Relation(
        parentColumn = "measurement_id",
        entityColumn = "id"
    )
    val measurement: MeasurementEntity
)