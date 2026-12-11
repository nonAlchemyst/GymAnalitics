package ru.koldun.local.exercise

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ExerciseEntity(
    @PrimaryKey @ColumnInfo("id") val uuid: String,
    @ColumnInfo(name = "date") val date: Long,
    @ColumnInfo(name = "update_at") val updateAt: Long
)