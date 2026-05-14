package com.mindmatrix.jalsanchaytracker

import androidx.compose.runtime.mutableStateOf

object AppState {
    val todayRainfall = mutableStateOf(0f)
    val todayWaterCollected = mutableStateOf(0f)
}