package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dental_services")
data class DentalService(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val durationMinutes: Int,
    val iconName: String // e.g. "cleaning", "whitening", "extraction", "ortho", "implant"
)
