package com.example.moodtracker.data

import java.util.UUID

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val mood: String,
    val timestamp: String,
    val timestampMillis: Long = System.currentTimeMillis(), // Storing raw time for calculations
    val note: String = "" 
)
