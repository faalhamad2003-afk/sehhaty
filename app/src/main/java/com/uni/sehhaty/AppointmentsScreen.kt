package com.uni.sehhaty

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.uni.sehhaty.Utilitie.Appointment
import com.uni.sehhaty.Utilitie.Doctor
import com.uni.sehhaty.Utilitie.Hospital

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    navController: NavController,
    viewModel: MyViewModel
) {
    val hospitalsState by viewModel.hospitalsState.collectAsState()
    val appointmentsState by viewModel.appointmentsState.collectAsState()
    val doctors by viewModel.doctors.collectAsState()

    var selectedHospitalId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHospitals()
        viewModel.loadAppointments()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appointments") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Hospital Filters
            when (val hState = hospitalsState) {
                is HospitalsState.Loading -> CircularProgressIndicator()
                is HospitalsState.Error -> Text("Error: ${hState.message}")
                is HospitalsState.Success -> {
                    Log.d("AppointmentsScreen", "Success, hospitals from state: ${hState.hospitals}")
                    // All Hospitals Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.weight(1f))
                            Card(
                                modifier = Modifier
                                    //.wrapContentWidth(Alignment.CenterHorizontally)
                                    .clickable {
                                        selectedHospitalId = null
                                        Log.d("AppointmentsScreen", "Selected: All Hospitals")
                                    }
                                ,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedHospitalId == null) Color.LightGray else Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                //shape = RoundedCornerShape(50.dp),
                            ) {
                                Text(
                                    text = "All Hospitals",
                                    modifier = Modifier
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }


                    // Horizontal Scrollable Hospital Buttons
                    LazyRow(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        //style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        //horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hState.hospitals) { hospital ->
                            Card(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        selectedHospitalId = hospital.id
                                        Log.d(
                                            "AppointmentsScreen",
                                            "Selected hospital: ${hospital.name}, ID: ${hospital.id}"
                                        )
                                    }
                                    .background(if (selectedHospitalId == hospital.id) Color.LightGray else Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = hospital.name.take(2), // Show first two letters (e.g., "Ci" for City General)
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Appointments List
                    when (val aState = appointmentsState) {
                        is AppointmentsState.Success -> {
                            val filteredAppointments = if (selectedHospitalId != null) {
                                aState.appointments.filter { it.hospitalId == selectedHospitalId }
                            } else {
                                aState.appointments
                            }
                            if (filteredAppointments.isEmpty()) {
                                Text("No appointments found")
                            } else {
                                LazyColumn {
                                    items(filteredAppointments) { appointment ->
                                        AppointmentCard(
                                            appointment = appointment,
                                            doctors = doctors,
                                            hospitals = hState.hospitals
                                        )
                                    }
                                }
                            }
                        }
                        is AppointmentsState.Loading -> CircularProgressIndicator()
                        is AppointmentsState.Error -> Text("Error: ${aState.message}")
                        else -> Text("No appointments available")
                    }
                }
                else -> Text("Loading hospitals...")
            }
        }
    }
}

@Composable
fun AppointmentCard(
    appointment: Appointment,
    doctors: Map<String, Doctor>,
    hospitals: List<Hospital>
) {
    val doctor = doctors[appointment.doctorId]
    val hospital = hospitals.find { it.id == appointment.hospitalId }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Doctor: ${appointment.doctorName}")
            Text("Hospital: ${appointment.clinicName ?: "Unknown"}")
            Text("Date: ${appointment.date}")
            Text("Time: ${appointment.time}")
            Text("Status: ${appointment.status}")
        }
    }
}