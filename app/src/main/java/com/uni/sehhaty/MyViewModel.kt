package com.uni.sehhaty

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uni.sehhaty.Screens.Login.UiState
import com.uni.sehhaty.Utilitie.Appointment
import com.uni.sehhaty.Utilitie.Doctor
import com.uni.sehhaty.Utilitie.Hospital
import com.uni.sehhaty.Utilitie.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random
class MyViewModel : ViewModel() {
    var searchByDoctor by mutableStateOf(false)
    var searchByClinic by mutableStateOf(false)

    private val firebaseRepository = FirebaseRepository()

    private val _searchState = MutableStateFlow<UiState>(UiState.Idle)
    val searchResults: StateFlow<UiState> = _searchState.asStateFlow()

    private val _appointmentState = MutableStateFlow<AppointmentState>(AppointmentState.Idle)
    val appointmentState: StateFlow<AppointmentState> = _appointmentState.asStateFlow()

    private val _appointmentsState = MutableStateFlow<AppointmentsState>(AppointmentsState.Idle)
    val appointmentsState: StateFlow<AppointmentsState> = _appointmentsState.asStateFlow()

    private val _hospitalsState = MutableStateFlow<HospitalsState>(HospitalsState.Idle)
    val hospitalsState: StateFlow<HospitalsState> = _hospitalsState.asStateFlow()

    private val _doctors = MutableStateFlow<Map<String, Doctor>>(emptyMap())
    val doctors: StateFlow<Map<String, Doctor>> = _doctors.asStateFlow()

    private val _profile= MutableStateFlow<UserState>(UserState.Idle)
    val profile: StateFlow<UserState> = _profile.asStateFlow()

    var showPaymentDialog by mutableStateOf(false)

    fun getUserProfile() {
        viewModelScope.launch {
            _profile.value = UserState.Loading
            try {
                val userProfile = firebaseRepository.getUserProfile()
                _profile.value = if (userProfile != null) {
                    UserState.Success(userProfile)
                } else {
                    UserState.Error("No profile data found")
                }
            } catch (e: Exception) {
                Log.e("MyViewModel", "Failed to load profile: ${e.message}")
                _profile.value = UserState.Error(e.message ?: "Failed to load profile")
            }
        }
    }


    suspend fun updateUserProfile(firstName: String, lastName: String, phone: String): Boolean {
        return try {
            val success = firebaseRepository.saveUserProfile(firstName, lastName, phone)
            if (success) {
                Log.d("MyViewModel", "Profile updated successfully")
            } else {
                Log.e("MyViewModel", "Failed to update profile")
            }
            success
        } catch (e: Exception) {
            Log.e("MyViewModel", "Profile update failed: ${e.message}")
            false
        }
    }
    suspend fun getDoctorById(doctorId: String): Doctor? {
        return try {
            firebaseRepository.getDoctorById(doctorId)
        } catch (e: Exception) {
            Log.e("SearchViewModel", "Failed to fetch doctor by ID: $doctorId, error: ${e.message}")
            null
        }
    }

    suspend fun getHospitalById(hospitalId: String): Hospital? {

        return try {
            firebaseRepository.getHospitalById(hospitalId)
        } catch (e: Exception) {
            Log.e("SearchViewModel", "Failed to fetch hospital by ID: $hospitalId, error: ${e.message}")
            null
        }
    }

    fun loadHospitals() {
        viewModelScope.launch {
            _hospitalsState.value = HospitalsState.Loading
            try {
                val hospitals = firebaseRepository.getAllHospitals()
                Log.d("MyViewModel", "Fetched ${hospitals.size} hospitals")
                _hospitalsState.value = HospitalsState.Success(hospitals)
            } catch (e: Exception) {
                Log.e("MyViewModel", "Failed to load hospitals: ${e.message}")
                _hospitalsState.value = HospitalsState.Error(e.message ?: "Failed to load hospitals")
            }
        }
    }

    fun loadAppointments() {
        viewModelScope.launch {
            _appointmentsState.value = AppointmentsState.Loading
            try {
                val appointments = firebaseRepository.getUserAppointments()
                val doctorIds = appointments.map { it.doctorId }.distinct()
                val doctorsList = doctorIds.mapNotNull { firebaseRepository.getDoctorById(it) }
                Log.d("MyViewModel", "Fetched ${doctorsList.size} doctors for ${doctorIds.size} doctorIds")

                _doctors.value = doctorsList.associateBy { it.id }
                _appointmentsState.value = AppointmentsState.Success(appointments)
                for (i in appointments){
                    Log.d("MyViewModel", "Fetched ${i}")

                }
            } catch (e: Exception) {
                Log.e("MyViewModel", "Failed to load appointments: ${e.message}")
                _appointmentsState.value = AppointmentsState.Error(e.message ?: "Failed to load appointments")
            }
        }
    }

    fun search() {
        viewModelScope.launch {
            _searchState.value = UiState.Loading
            Log.d("SearchViewModel", "Search started, loading state")
            try {
                val clinicResults = mutableListOf<Hospital>()
                val doctorsResults = mutableListOf<Doctor>()

                if (searchByDoctor) {
                    val doctors = firebaseRepository.searchDoctors()
                    Log.d("SearchViewModel", "Doctors fetched: $doctors")
                    doctorsResults.addAll(doctors)
                }

                if (searchByClinic) {
                    val hospitals = firebaseRepository.searchHospitals()
                    Log.d("SearchViewModel", "Hospitals fetched: $hospitals")
                    clinicResults.addAll(hospitals)
                }

                _searchState.value = if (doctorsResults.isEmpty() && clinicResults.isEmpty()) {
                    Log.d("SearchViewModel", "No results found")
                    UiState.Error("No results found")
                } else {
                    Log.d("SearchViewModel", "Results found: ${doctorsResults.size} doctors, ${clinicResults.size} hospitals")
                    UiState.Success(doctorsResults + clinicResults)
                }
            } catch (e: Exception) {
                Log.e("SearchViewModel", "Search failed: ${e.message}")
                _searchState.value = UiState.Error(e.message ?: "Search failed")
            }
        }
    }

    fun bookAppointment(doctorName: String,doctorId: String, hospitalId: String, dateMillis: Long?, clinicName: String) {
        viewModelScope.launch {
            _appointmentState.value = AppointmentState.Loading
            try {
                if (dateMillis == null) {
                    _appointmentState.value = AppointmentState.Error("Please select a date")
                    return@launch
                }
                val dateStr = convertMillisToDate(dateMillis)
                Log.d("T!@#","D name: $doctorName")

                val appointmentId = firebaseRepository.createAppointment(
                    doctorId = doctorId,
                    hospitalId = hospitalId,
                    date = dateStr,
                    time = "10:00 AM", // Default time, enhance later if needed
                    clinickName = clinicName,
                    doctorName = doctorName

                )
                _appointmentState.value = if (appointmentId != null) {
                    Log.d("MyViewModel", "Appointment booked with ID: $appointmentId")
                    AppointmentState.Success("Appointment booked successfully!")
                } else {
                    Log.e("MyViewModel", "Failed to book appointment")
                    AppointmentState.Error("Failed to book appointment")
                }
            } catch (e: Exception) {
                Log.e("MyViewModel", "Booking failed: ${e.message}")
                _appointmentState.value = AppointmentState.Error(e.message ?: "Booking failed")
            }
        }
    }
    private fun convertMillisToDate(millis: Long): String {
        val formatter = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        return formatter.format(Date(millis))
    }
    fun Double.format(digits: Int) = "%.${digits}f".format(this)
    fun distance(): String {
        val minDistance = 3.5
        val maxDistance = 18.0
        val distance = (Random.nextDouble(minDistance, maxDistance)).format(1)
        return "$distance Km"
    }
    fun address(): String {
        val listOfAddress = listOf(
            "123 Maple Street, Springfield",
            "456 Oak Avenue, Rivertown",
            "789 Pine Road, Hillview",
            "101 Elm Lane, Lakeside",
            "202 Cedar Boulevard, Sunnyvale"
        )
        val randomAddress = listOfAddress[Random.nextInt(listOfAddress.size)]
        return randomAddress
    }
}

sealed class AppointmentState {
    object Idle : AppointmentState()
    object Loading : AppointmentState()
    data class Success(val message: String) : AppointmentState()
    data class Error(val message: String) : AppointmentState()
}

sealed class AppointmentsState {
    object Idle : AppointmentsState()
    object Loading : AppointmentsState()
    data class Success(val appointments: List<Appointment>) : AppointmentsState()
    data class Error(val message: String) : AppointmentsState()
}

sealed class HospitalsState {
    object Idle : HospitalsState()
    object Loading : HospitalsState()
    data class Success(val hospitals: List<Hospital>) : HospitalsState()
    data class Error(val message: String) : HospitalsState()
}
sealed class UserState {
    object Idle : UserState()
    object Loading : UserState()
    data class Success(val user: UserProfile?) : UserState()
    data class Error(val message: String) : UserState()
}