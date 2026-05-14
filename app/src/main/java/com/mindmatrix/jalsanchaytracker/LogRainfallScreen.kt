package com.mindmatrix.jalsanchaytracker

import com.mindmatrix.jalsanchaytracker.data.RainfallEntry
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mindmatrix.jalsanchaytracker.data.AppDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogRainfallScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("jalsanchay", Context.MODE_PRIVATE)

    val roofArea = prefs.getFloat("roofArea", 70f)
    val runoffCoefficient = prefs.getFloat("runoffCoefficient", 0.85f)
    val tankCapacity = prefs.getFloat("tankCapacity", 5000f)
    val waterBillRate = prefs.getFloat("waterBillRate", 0.05f)

    var rainfallInput by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    val rainfall = rainfallInput.toFloatOrNull() ?: 0f
    val rawWater = rainfall * roofArea * runoffCoefficient
    val waterCollected = rawWater.coerceAtMost(tankCapacity)
    val moneySaved = waterCollected * waterBillRate

    val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F9F5))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF2E7D32))
            }
            Text("Log Rainfall", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("🌧️", style = MaterialTheme.typography.displayLarge)
            }

            Text("Enter Rainfall (mm)", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = rainfallInput,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                        rainfallInput = it
                        saved = false
                    }
                },
                placeholder = { Text("e.g. 25.6") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32))
            )

            if (rainfall > 0f) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estimated Harvest", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
                        Text(
                            "${waterCollected.toInt()} L",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            "Money saved: ₹${"%.2f".format(moneySaved)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF558B2F)
                        )
                        Text(
                            "Based on ₹0.05 per litre (BWSSB rate)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        if (rawWater > tankCapacity) {
                            Text(
                                "⚠️ Overflow! Tank capacity is ${tankCapacity.toInt()} L",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Rainfall on $today", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("$rainfall mm", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                }
            }

            Button(
                onClick = {
                    if (rainfall > 0f) {
                        scope.launch {
                            db.rainfallDao().insert(
                                RainfallEntry(
                                    date = today,
                                    rainfallMm = rainfall,
                                    litresCollected = waterCollected
                                )
                            )
                            val newTotal = AppState.todayWaterCollected.value + waterCollected
                            AppState.todayRainfall.value = rainfall
                            AppState.todayWaterCollected.value = newTotal
                            prefs.edit().putFloat("tankLevel", newTotal).apply()
                            saved = true
                            navController.popBackStack()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp),
                enabled = rainfall > 0f
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    }
}