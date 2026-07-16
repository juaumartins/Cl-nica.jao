package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ClinicRepository(private val clinicDao: ClinicDao) {

    val allServices: Flow<List<DentalService>> = clinicDao.getAllServices()
    val allDentists: Flow<List<Dentist>> = clinicDao.getAllDentists()
    val allAppointments: Flow<List<Appointment>> = clinicDao.getAllAppointments()

    suspend fun insertAppointment(appointment: Appointment) {
        clinicDao.insertAppointment(appointment)
    }

    suspend fun updateAppointment(appointment: Appointment) {
        clinicDao.updateAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        clinicDao.deleteAppointment(appointment)
    }

    suspend fun deleteAppointmentById(appointmentId: Int) {
        clinicDao.deleteAppointmentById(appointmentId)
    }

    suspend fun prepopulateIfEmpty() {
        if (clinicDao.getServicesCount() == 0) {
            val services = listOf(
                DentalService(
                    name = "Limpeza Completa & Profilaxia",
                    description = "Remoção de tártaro, placa bacteriana e polimento dos dentes para prevenção de cáries.",
                    price = 150.0,
                    durationMinutes = 40,
                    iconName = "cleaning"
                ),
                DentalService(
                    name = "Clareamento Dental Premium",
                    description = "Tratamento estético para clarear os dentes utilizando técnicas a laser modernas e seguras.",
                    price = 450.0,
                    durationMinutes = 60,
                    iconName = "whitening"
                ),
                DentalService(
                    name = "Tratamento de Canal (Endodontia)",
                    description = "Procedimento para remover a polpa danificada ou infectada do dente, aliviando dores profundas.",
                    price = 800.0,
                    durationMinutes = 90,
                    iconName = "canal"
                ),
                DentalService(
                    name = "Aparelho Ortodôntico (Manutenção/Avaliação)",
                    description = "Instalação, ajustes e manutenção mensal de aparelhos fixos e alinhadores invisíveis.",
                    price = 120.0,
                    durationMinutes = 30,
                    iconName = "ortho"
                ),
                DentalService(
                    name = "Implante Dentário & Prótese",
                    description = "Substituição de dentes ausentes com pinos de titânio e coroas de porcelana de alta durabilidade.",
                    price = 1500.0,
                    durationMinutes = 120,
                    iconName = "implant"
                ),
                DentalService(
                    name = "Restauração Estética em Resina",
                    description = "Reparo de cáries ou fraturas dentárias utilizando resinas compostas da cor exata do dente.",
                    price = 200.0,
                    durationMinutes = 45,
                    iconName = "restoration"
                )
            )
            clinicDao.insertServices(services)
        }

        if (clinicDao.getDentistsCount() == 0) {
            val dentists = listOf(
                Dentist(
                    name = "Dr. Ricardo Silva",
                    specialty = "Clínico Geral & Estética",
                    rating = 4.8f,
                    experienceYears = 12,
                    availabilityDays = "Seg, Ter, Qui"
                ),
                Dentist(
                    name = "Dra. Beatriz Santos",
                    specialty = "Ortodontista",
                    rating = 4.9f,
                    experienceYears = 8,
                    availabilityDays = "Seg, Qua, Sex"
                ),
                Dentist(
                    name = "Dra. Mariana Oliveira",
                    specialty = "Endodontista (Canal)",
                    rating = 4.9f,
                    experienceYears = 6,
                    availabilityDays = "Ter, Qui, Sex"
                ),
                Dentist(
                    name = "Dr. Thiago Costa",
                    specialty = "Implantodontista & Cirurgião",
                    rating = 5.0f,
                    experienceYears = 15,
                    availabilityDays = "Seg, Qua, Sex"
                ),
                Dentist(
                    name = "Dra. Cláudia Lima",
                    specialty = "Odontopediatra",
                    rating = 4.9f,
                    experienceYears = 10,
                    availabilityDays = "Qua, Qui"
                )
            )
            clinicDao.insertDentists(dentists)
        }
    }
}
