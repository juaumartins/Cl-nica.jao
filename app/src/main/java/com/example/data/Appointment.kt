package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val patientPhone: String,
    val dentistId: Int,
    val dentistName: String,
    val serviceId: Int,
    val serviceName: String,
    val date: String, // e.g. "17/07/2026"
    val time: String, // e.g. "09:30"
    val notes: String = "",
    val status: String = "Confirmado" // "Confirmado" or "Cancelado"
)
