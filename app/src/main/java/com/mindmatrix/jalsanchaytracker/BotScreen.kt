package com.mindmatrix.jalsanchaytracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.google.ai.client.generativeai.GenerativeModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotScreen(navController: NavController) {
    val apiKey = "AIzaSyAt0uc8PJ4JohpVw_IYXd5R-W9t-VrPNR0"
    val model = remember {
        GenerativeModel(modelName = "gemini-2.0-flash", apiKey = apiKey)
    }

    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf(
        Message("Hi! I'm JalBot 💧\nAsk me anything about rainwater harvesting.", false)
    )) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F9F5))
    ) {
        // Top bar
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
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", fontSize = 20.sp)
            }
            Column {
                Text("Ask JalBot", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Powered by Gemini AI", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        // Messages
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
                ) {
                    if (!message.isUser) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (message.isUser) Color(0xFF2E7D32) else Color.White,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                            .widthIn(max = 280.dp)
                    ) {
                        Text(
                            message.text,
                            color = if (message.isUser) Color.White else Color(0xFF1C1C1C),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (isLoading) {
                item {
                    Row {
                        Box(
                            modifier = Modifier
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("Thinking...", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type your question...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32))
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank() && !isLoading) {
                        val userMessage = input
                        input = ""
                        messages = messages + Message(userMessage, true)
                        isLoading = true
                        scope.launch {
                            try {
                                val response = model.generateContent(
                                    "You are JalBot, a helpful assistant for rainwater harvesting. Answer concisely. User asks: $userMessage"
                                )
                                messages = messages + Message(response.text ?: "Sorry, I couldn't respond.", false)
                            } catch (e: Exception) {
                                messages = messages + Message("Error: ${e.message}", false)
                            }
                            isLoading = false
                            listState.animateScrollToItem(messages.size - 1)
                        }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFF2E7D32), RoundedCornerShape(24.dp))
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}