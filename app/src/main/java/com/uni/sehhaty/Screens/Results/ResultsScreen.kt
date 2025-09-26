package com.uni.sehhaty.Screens.Results

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uni.sehhaty.Screens.Login.UiState
import com.uni.sehhaty.MyViewModel
import com.uni.sehhaty.Utilitie.Doctor
import com.uni.sehhaty.Utilitie.Hospital
import androidx.navigation.NavController
import com.uni.sehhaty.Screens.Screens.*

@Composable
fun ResultsScreen(
    navController: NavController,
    viewModel: MyViewModel,
    //toDetailsPage: () -> Unit,
    onBack: () -> Unit
) {

    //val viewModel: SearchViewModel = SearchViewModel()
    val searchResults by viewModel.searchResults.collectAsState()
    Log.d("SearchViewModel", "DINgaaaaa")
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Search Results",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (val state = searchResults) {
                is UiState.Loading -> {
                    Log.d("ResultsScreen", "Loading state")
                    CircularProgressIndicator()
                }
                is UiState.Success -> {
                    Log.d("ResultsScreen", "Success state with ${state.data.size} items: ${state.data}")
                    if (state.data.isEmpty()) {
                        Text(
                            text = "No results to display",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LazyColumn {
                            items(state.data) { item ->
                                Log.d("ResultsScreen", "Processing item: $item")
                                when (item) {
                                    is Doctor -> {
                                        DoctorCard(doctor = item, onClick = {
                                            Log.d("ResultsScreen@@@", "Doctor id : ${item.id} ${item.id}")

                                            navController.navigate(DoctorDetailsPage(item.id))
                                        },
                                            distance = viewModel.distance(),
                                            address = viewModel.address()
                                        )
                                    }
                                    is Hospital -> {
                                        Log.d("ResultsScreen", "Rendering Hospital: ${item.name}")
                                        HospitalCard(hospital = item, onClick = {
                                            navController.navigate(HospitalDetailsPage(hospitalId = item.id))
                                        })
                                    }
                                    else -> {
                                        Log.e("ResultsScreen", "Unknown item type: $item")
                                        Text(
                                            text = "Unknown item: $item",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Log.d("ResultsScreen", "Error state: ${state.message}")
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                is UiState.Idle -> {
                    Log.d("ResultsScreen", "Idle state")
                    Text(
                        text = "No search performed",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }


            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack) {
                Text("Back")
            }
        }
    }
}

@Composable
fun DoctorCard(
    doctor: Doctor,
    distance: String,
    onClick: () -> Unit,
    address: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Doctor Icon
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Doctor Icon",
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Doctor Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${doctor.firstName} ${doctor.lastName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = doctor.specialty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = doctor.clinicName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text =  address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "($distance)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Optional: Specialty Badge or Action
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = doctor.specialty.take(3).uppercase(), // e.g., "CAR" for Cardiology
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun HospitalCard(hospital: Hospital, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = hospital.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = hospital.address, style = MaterialTheme.typography.bodyMedium)
            Text(text = hospital.city, style = MaterialTheme.typography.bodySmall)
        }
    }
}