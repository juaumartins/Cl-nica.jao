package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicDao {
    // Dental Services
    @Query("SELECT * FROM dental_services ORDER BY name ASC")
    fun getAllServices(): Flow<List<DentalService>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: DentalService)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<DentalService>)

    @Query("SELECT COUNT(*) FROM dental_services")
    suspend fun getServicesCount(): Int

    // Dentists
    @Query("SELECT * FROM dentists ORDER BY name ASC")
    fun getAllDentists(): Flow<List<Dentist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDentist(dentist: Dentist)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDentists(dentists: List<Dentist>)

    @Query("SELECT COUNT(*) FROM dentists")
    suspend fun getDentistsCount(): Int

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY date ASC, time ASC")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    @Query("DELETE FROM appointments WHERE id = :appointmentId")
    suspend fun deleteAppointmentById(appointmentId: Int)
}
