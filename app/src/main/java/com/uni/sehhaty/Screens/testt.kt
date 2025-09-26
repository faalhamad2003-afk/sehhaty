package com.uni.sehhaty.Screens
import com.uni.sehhaty.R
import android.R.attr.maxLines
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uni.sehhaty.Utilitie.Doctor
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Popup
import androidx.navigation.NavController
import com.uni.sehhaty.MyViewModel
import com.uni.sehhaty.Utilitie.Hospital
import com.uni.sehhaty.Utilitie.PaymentMethod
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale





@Preview
@Composable
fun tt(){
    Image(
        painter = painterResource(id = R.drawable.apple_pay_logo),
        contentDescription = "Apple Pay Logo"
    )
}

@Composable
fun PaymentAlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    isConfirmEnabled: Boolean = true,
    //content: @Composable () -> Unit = {}
) {
    AlertDialog(
        modifier = Modifier.fillMaxWidth(),
        icon = {
            Icon(Icons.Default.Info, contentDescription = "Example Icon")
        },
        title = {
            Text(text = "Payment Method", maxLines= 1,overflow = TextOverflow.Ellipsis)
        },
        text = {
            Column {
                Spacer(modifier = Modifier.height(8.dp))

                val paymentMethods = listOf(
                    PaymentMethod("Apple Pay", R.drawable.apple_pay_logo),
                    PaymentMethod("Mada", R.drawable.visa),  // Assuming you meant Mada with Visa icon here
                    PaymentMethod("Cash", R.drawable.cash2),  // You’ll need an icon drawable
                    PaymentMethod("Taby", R.drawable.taby)   // Same here
                )
                 var selectedMethod by remember { mutableStateOf(paymentMethods.first()) }

                paymentMethods.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethod = method }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (selectedMethod == method),
                            onClick = { selectedMethod = method }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = method.name)
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(id = method.iconRes),
                            contentDescription = "Apple Pay Logo",
                            Modifier.size(50.dp)
                        )
                    }
                }
            }
        }
        ,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = onConfirmation,
                enabled = isConfirmEnabled
            ) {
                Text("Confirm")
            }
        },
        dismissButton = null
    )
}


//@Preview
@Composable
fun HospitalDetailsScreen1_Centered(
    selectedHospitalId: String? = "S" // make nullable if you really want to check null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .wrapContentWidth(Alignment.CenterHorizontally)
                .clickable {
                    Log.d("AppointmentsScreen", "Selected: All Hospitals")
                },
            colors = CardDefaults.cardColors(
                containerColor = if (selectedHospitalId == null) Color.LightGray else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Text(
                text = "All Hospitals",
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}


//@Preview
@Composable
private fun DetailRow1(
    label: String = "Label",
    value: String = "Label",
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Person
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f)
        )
    }
}