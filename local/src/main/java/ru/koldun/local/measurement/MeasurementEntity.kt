package ru.koldun.local.measurement

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity
data class MeasurementEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo("name") val name: String
)
