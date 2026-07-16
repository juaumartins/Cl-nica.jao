package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Appointment
import com.example.data.DentalService
import com.example.data.Dentist
import com.example.data.ClinicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class Screen {
    HOME,
    BOOK_APPOINTMENT,
    MY_APPOINTMENTS,
    ABOUT
}

class ClinicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClinicRepository
    
    val services: StateFlow<List<DentalService>>
    val dentists: StateFlow<List<Dentist>>
    val appointments: StateFlow<List<Appointment>>

    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Booking form state
    var selectedService by mutableStateOf<DentalService?>(null)
        private set
    var selectedDentist by mutableStateOf<Dentist?>(null)
        private set
    var selectedDate by mutableStateOf("")
        private set
    var selectedTime by mutableStateOf("")
        private set
    var patientName by mutableStateOf("")
        private set
    var patientPhone by mutableStateOf("")
        private set
    var bookingNotes by mutableStateOf("")
        private set
    var bookingStep by mutableStateOf(1)
        private set

    init {
        val clinicDao = AppDatabase.getDatabase(application).clinicDao()
        repository = ClinicRepository(clinicDao)

        // Prepopulate data asynchronously
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }

        services = repository.allServices.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        dentists = repository.allDentists.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        appointments = repository.allAppointments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen == Screen.BOOK_APPOINTMENT) {
            resetBookingForm()
        }
    }

    // Booking Form Actions
    fun selectService(service: DentalService) {
        selectedService = service
        bookingStep = 2
    }

    fun selectDentist(dentist: Dentist) {
        selectedDentist = dentist
        bookingStep = 3
    }

    fun selectDate(date: String) {
        selectedDate = date
        selectedTime = "" // Reset time when date changes
    }

    fun selectTime(time: String) {
        selectedTime = time
    }

    fun updatePatientInfo(name: String, phone: String, notes: String) {
        patientName = name
        patientPhone = phone
        bookingNotes = notes
    }

    fun nextStep() {
        if (bookingStep < 4) {
            bookingStep++
        }
    }

    fun prevStep() {
        if (bookingStep > 1) {
            bookingStep--
        }
    }

    fun resetBookingForm() {
        selectedService = null
        selectedDentist = null
        selectedDate = ""
        selectedTime = ""
        patientName = ""
        patientPhone = ""
        bookingNotes = ""
        bookingStep = 1
    }

    fun confirmBooking(onSuccess: () -> Unit) {
        val service = selectedService ?: return
        val dentist = selectedDentist ?: return
        if (selectedDate.isEmpty() || selectedTime.isEmpty() || patientName.isEmpty() || patientPhone.isEmpty()) {
            return
        }

        viewModelScope.launch {
            val appointment = Appointment(
                patientName = patientName,
                patientPhone = patientPhone,
                dentistId = dentist.id,
                dentistName = dentist.name,
                serviceId = service.id,
                serviceName = service.name,
                date = selectedDate,
                time = selectedTime,
                notes = bookingNotes,
                status = "Confirmado"
            )
            repository.insertAppointment(appointment)
            resetBookingForm()
            _currentScreen.value = Screen.MY_APPOINTMENTS
            onSuccess()
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        viewModelScope.launch {
            val updated = appointment.copy(status = "Cancelado")
            repository.updateAppointment(updated)
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    // Generate upcoming dates (next 14 days, excluding Sundays)
    fun getAvailableDates(): List<String> {
        val dates = mutableListOf<String>()
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
        val dayOfWeekFormat = SimpleDateFormat("EEE", Locale("pt", "BR"))
        val calendar = Calendar.getInstance()

        // Generate next 14 days starting from tomorrow
        for (i in 1..14) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek != Calendar.SUNDAY) {
                val formattedDate = sdf.format(calendar.time)
                val dayOfWeekStr = dayOfWeekFormat.format(calendar.time).replace(".", "").uppercase(Locale.getDefault())
                dates.add("$formattedDate ($dayOfWeekStr)")
            }
        }
        // Restore calendar
        calendar.add(Calendar.DAY_OF_YEAR, -14)
        return dates
    }

    // Standard business hours
    fun getAllTimeSlots(): List<String> {
        return listOf(
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00"
        )
    }

    // Get time slots and mark if they are already taken
    fun getTimeSlotsStatus(): List<Pair<String, Boolean>> {
        val allSlots = getAllTimeSlots()
        val bookedAppointments = appointments.value
        val dentist = selectedDentist ?: return allSlots.map { it to true }
        val date = selectedDate.split(" ").firstOrNull() ?: return allSlots.map { it to true }

        return allSlots.map { slot ->
            val isAvailable = !bookedAppointments.any {
                it.dentistId == dentist.id &&
                it.date.split(" ").firstOrNull() == date &&
                it.time == slot &&
                it.status == "Confirmado"
            }
            slot to isAvailable
        }
    }
}
