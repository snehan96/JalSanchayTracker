package com.mindmatrix.jalsanchaytracker

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mindmatrix.jalsanchaytracker.data.AppDatabase

@Composable
fun DashboardScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("jalsanchay", Context.MODE_PRIVATE)

    val roofArea = prefs.getFloat("roofArea", 70f)
    val tankCapacity = prefs.getFloat("tankCapacity", 5000f)
    val waterBillRate = prefs.getFloat("waterBillRate", 0.05f)

    val db = remember { AppDatabase.getDatabase(context) }
    val entries by db.rainfallDao().getAllEntries().collectAsState(initial = emptyList())

    val totalWaterSaved = entries.sumOf { it.litresCollected.toDouble() }.toFloat()
    val moneySaved = totalWaterSaved * waterBillRate
    val householdDays = (totalWaterSaved / 830f).toInt()

    LaunchedEffect(Unit) {
        AppState.todayWaterCollected.value = prefs.getFloat("tankLevel", 0f)
    }
    val waterToday by AppState.todayWaterCollected
    val fillFraction = (waterToday / tankCapacity).coerceIn(0f, 1f)

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("history") },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "History") },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("report") },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Report") },
                    label = { Text("Report") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("tips") },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Tips") },
                    label = { Text("Tips") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("bot") },
                    icon = { Icon(Icons.Default.Face, contentDescription = "Bot") },
                    label = { Text("Bot") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F9F5))
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val userName = prefs.getString("userName", "") ?: ""
                    val greeting = if (userName.isNotEmpty()) "Hello, $userName! 🌿" else "Dashboard 🌿"
                    Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Here's your water saving overview", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF2E7D32))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Litres Saved Today", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("${waterToday.toInt()} L", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Text("💧", fontSize = 36.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Water Saved", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("${totalWaterSaved.toInt()} L", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Text("🫙", fontSize = 36.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF558B2F)),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Impact Score", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE8F5E9))
                        Text("Equivalent to", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("$householdDays Household", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Water Days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text("🏠", fontSize = 48.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Water Tank Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(180.dp)
                                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp, topStart = 8.dp, topEnd = 8.dp))
                                .background(Color(0xFFE3F2FD))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(fillFraction)
                                    .align(Alignment.BottomCenter)
                                    .background(Color(0xFF1565C0))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .height(12.dp)
                                .align(Alignment.TopCenter)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF90A4AE))
                        )
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(20.dp)
                                .align(Alignment.TopCenter)
                                .offset(y = (-10).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF78909C))
                        )
                        Text(
                            "${waterToday.toInt()} L",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tank Capacity", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text("${tankCapacity.toInt()} L", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Filled", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text("${(fillFraction * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE8F5E9))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fillFraction)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2E7D32))
                        )
                    }

                    Text(
                        "Keep going! You're saving water\nfor a better tomorrow. 🌱",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2E7D32),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { navController.navigate("log") },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Today's Rainfall", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    AppState.todayWaterCollected.value = 0f
                    prefs.edit().putFloat("tankLevel", 0f).apply()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Reset Tank (Tank Emptied)", fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Money Saved", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("₹${"%.2f".format(moneySaved)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Text("💰", fontSize = 36.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}