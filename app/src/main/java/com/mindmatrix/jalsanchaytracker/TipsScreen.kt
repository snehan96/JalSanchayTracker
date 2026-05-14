package com.mindmatrix.jalsanchaytracker

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Tip(val icon: String, val title: String, val description: String)

@Composable
fun TipsScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("jalsanchay", Context.MODE_PRIVATE)

    val roofArea = prefs.getFloat("roofArea", 70f)
    val tankCapacity = prefs.getFloat("tankCapacity", 5000f)
    val runoffCoefficient = prefs.getFloat("runoffCoefficient", 0.85f)

    // Personalised tips based on user's setup
    val roofTip = when {
        roofArea < 50f -> "Your roof area is ${roofArea.toInt()} m² — on the smaller side. Even small roofs can collect 30–40L per mm of rain. Every drop counts!"
        roofArea < 100f -> "Your roof area is ${roofArea.toInt()} m² — a good mid-size setup. You can collect around ${(roofArea * runoffCoefficient).toInt()}L per mm of rainfall."
        else -> "Your roof area is ${roofArea.toInt()} m² — that's a large collection surface! You have excellent harvesting potential of ${(roofArea * runoffCoefficient).toInt()}L per mm of rain."
    }

    val tankTip = when {
        tankCapacity < 2000f -> "Your tank holds ${tankCapacity.toInt()}L. Consider upgrading to at least 5000L to avoid overflow during heavy Bangalore monsoons."
        tankCapacity < 5000f -> "Your ${tankCapacity.toInt()}L tank is decent. During heavy rain (50mm+), it may overflow — keep an eye on the overflow warning when logging."
        else -> "Your ${tankCapacity.toInt()}L tank is well-sized for Bangalore's monsoon season. You're set up to handle most rainfall events without overflow."
    }

    val tips = listOf(
        Tip("🏠", "Your Roof Collection Potential", roofTip),
        Tip("🫙", "Your Tank Capacity Advice", tankTip),
        Tip("💧", "What is Rainwater Harvesting?", "Collecting and storing rainwater from rooftops for later use. It reduces dependency on municipal water supply and helps recharge groundwater."),
        Tip("🔧", "Maintain Your System", "Keep your filters and pipes clean for better results. Regular maintenance ensures maximum water collection and prevents contamination. Clean your gutters before monsoon season every year."),
        Tip("💡", "Use Water Wisely", "Use harvested water for gardening, washing vehicles, flushing toilets, and mopping floors. This alone can cut your BWSSB bill by 20–30%."),
        Tip("🌱", "Choose the Right Roof", "Concrete and metal roofs have higher runoff coefficients, meaning more water collected. Avoid painted or asbestos surfaces that may contaminate the water."),
        Tip("🌧️", "Bangalore Monsoon Pattern", "Bangalore receives about 970mm of rainfall annually, mostly between June–September. Plan your tank usage to be ready before the southwest monsoon arrives."),
        Tip("📊", "Track Consistently", "Logging rainfall even on light rain days helps you see patterns over time. Even 5mm of rain on a 70m² roof gives you about 297L of water!")
    )

    var selectedTip by remember { mutableStateOf<Tip?>(null) }

    if (selectedTip != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F9F5))
                .padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            IconButton(onClick = { selectedTip = null }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF2E7D32))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(selectedTip!!.icon, fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                selectedTip!!.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                selectedTip!!.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF1C1C1C),
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Every drop saved is a step\ntoward a water-secure future! 💧",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F9F5))
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF2E7D32))
            }
            Text("Tips & Insights", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Personalised for your setup", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))

            // Personalised section label
            Text(
                "📍 Your Setup",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )

            tips.take(2).forEach { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTip = tip },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFC8E6C9), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tip.icon, fontSize = 24.sp)
                        }
                        Column {
                            Text(tip.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(tip.description.take(60) + "...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // General section label
            Text(
                "📚 General Tips",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )

            tips.drop(2).forEach { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTip = tip },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tip.icon, fontSize = 24.sp)
                        }
                        Column {
                            Text(tip.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(tip.description.take(60) + "...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}