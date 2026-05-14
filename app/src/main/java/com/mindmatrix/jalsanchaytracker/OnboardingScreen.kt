package com.mindmatrix.jalsanchaytracker

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(navController: NavController) {
    val context = LocalContext.current
    val roofTypes = listOf("Concrete/RCC", "Terracotta Tiles", "Mangalore Tiles", "Asbestos Sheet", "Metal Sheet")
    val runoffCoefficients = mapOf(
        "Concrete/RCC" to 0.85f,
        "Terracotta Tiles" to 0.75f,
        "Mangalore Tiles" to 0.70f,
        "Asbestos Sheet" to 0.80f,
        "Metal Sheet" to 0.90f
    )

    var selectedRoofType by remember { mutableStateOf(roofTypes[0]) }
    var expanded by remember { mutableStateOf(false) }
    var roofArea by remember { mutableStateOf("") }
    var unusableArea by remember { mutableStateOf("") }
    var tankCapacity by remember { mutableStateOf("") }
    var waterBillRate by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text("Setup Your Home", style = MaterialTheme.typography.headlineMedium)
        Text("Only needed once. We'll remember everything.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(8.dp))

        Text("Roof Type", style = MaterialTheme.typography.labelLarge)
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selectedRoofType,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                roofTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = { selectedRoofType = type; expanded = false }
                    )
                }
            }
        }

        Text(
            "Runoff Coefficient: ${runoffCoefficients[selectedRoofType]}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Total Roof/Terrace Area (m²)", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = roofArea,
            onValueChange = { roofArea = it },
            placeholder = { Text("e.g. 80") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Unusable Area (m²)", style = MaterialTheme.typography.labelLarge)
        Text("Sitting area, tanks, obstacles etc.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = unusableArea,
            onValueChange = { unusableArea = it },
            placeholder = { Text("e.g. 10") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Tank Capacity (Litres)", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = tankCapacity,
            onValueChange = { tankCapacity = it },
            placeholder = { Text("e.g. 5000") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Water Bill Rate (₹ per litre)", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = waterBillRate,
            onValueChange = { waterBillRate = it },
            placeholder = { Text("e.g. 0.05") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val prefs = context.getSharedPreferences("jalsanchay", Context.MODE_PRIVATE)
                val effectiveArea = (roofArea.toFloatOrNull() ?: 0f) - (unusableArea.toFloatOrNull() ?: 0f)
                prefs.edit()
                    .putString("roofType", selectedRoofType)
                    .putFloat("roofArea", effectiveArea)
                    .putFloat("runoffCoefficient", runoffCoefficients[selectedRoofType] ?: 0.85f)
                    .putFloat("tankCapacity", tankCapacity.toFloatOrNull() ?: 5000f)
                    .putFloat("waterBillRate", waterBillRate.toFloatOrNull() ?: 0.05f)
                    .putBoolean("onboardingDone", true)
                    .apply()
                navController.navigate("dashboard") {
                    popUpTo("onboarding") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = roofArea.isNotEmpty() && tankCapacity.isNotEmpty() && waterBillRate.isNotEmpty()
        ) {
            Text("Continue")
        }
    }
}