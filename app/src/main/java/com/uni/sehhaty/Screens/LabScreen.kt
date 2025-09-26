package com.uni.sehhaty.Screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LabResult(
    val testName: String,
    val value: String,
    val unit: String,
    val referenceRange: String,
    val status: String
)

@Composable
@Preview
fun LabScreen() {
    // Static data for lab results
    val labResults = listOf(
        LabResult("Hemoglobin", "13.5", "g/dL", "12.0 - 15.5", "Normal"),
        LabResult("White Blood Cells", "6.2", "x10^3/µL", "4.0 - 11.0", "Normal"),
        LabResult("Glucose", "95", "mg/dL", "70 - 100", "Normal"),
        LabResult("Cholesterol", "210", "mg/dL", "<200", "High"),
        LabResult("Platelets", "250", "x10^3/µL", "150 - 450", "Normal")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Lab Results",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(labResults) { result ->
                LabResultCard(result)
            }
        }
    }
}

@Composable
fun LabResultCard(result: LabResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = result.testName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Value: ${result.value} ${result.unit}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp
                )
                Text(
                    text = "Reference: ${result.referenceRange}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp
                )
            }
            Text(
                text = result.status,
                style = MaterialTheme.typography.bodyMedium,
                color = if (result.status == "Normal") MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}