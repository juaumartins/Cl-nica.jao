package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dentists")
data class Dentist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String,
    val rating: Float,
    val experienceYears: Int,
    val availabilityDays: String // e.g. "Seg, Ter, Qua, Qui, Sex"
)
