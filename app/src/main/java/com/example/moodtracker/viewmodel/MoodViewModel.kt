package com.example.moodtracker.viewmodel

import androidx.lifecycle.ViewModel
import com.example.moodtracker.data.MoodEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodViewModel : ViewModel() {

    // List of available moods - Reduced to 6 to fit 2 rows of 3 columns
    val availableMoods = listOf(
        "Happy 😊", "Sad 😟", "Angry 😠", 
        "Anxious 😬", "Neutral 😐", "Excited 🤩"
    )

    // Map mood string to a numeric value for graphing (1..5)
    private fun getMoodValue(mood: String): Float {
        return when {
            mood.contains("Happy") -> 1.0f
            mood.contains("Excited") -> 0.9f
            mood.contains("Calm") -> 0.8f
            mood.contains("Neutral") -> 0.6f
            mood.contains("Tired") -> 0.5f
            mood.contains("Sad") -> 0.4f
            mood.contains("Anxious") -> 0.3f
            mood.contains("Angry") -> 0.2f
            else -> 0.5f
        }
    }

    // Internal mutable state
    private val _moodHistory = MutableStateFlow<List<MoodEntry>>(emptyList())

    // Public immutable state exposed to UI
    val moodHistory: StateFlow<List<MoodEntry>> = _moodHistory.asStateFlow()

    // Function to add a new entry
    fun addMoodEntry(mood: String, note: String = ""): String {
        val now = System.currentTimeMillis()
        val currentTimestamp = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(now))

        val newEntry = MoodEntry(
            mood = mood,
            timestamp = currentTimestamp,
            timestampMillis = now,
            note = note
        )

        // Add the new entry to the beginning of the list
        _moodHistory.value = listOf(newEntry) + _moodHistory.value
        return newEntry.id
    }

    // Function to delete an entry
    fun deleteMoodEntry(id: String) {
        _moodHistory.value = _moodHistory.value.filter { it.id != id }
    }

    // Function to update the note of an entry
    fun updateMoodNote(id: String, newNote: String) {
        _moodHistory.value = _moodHistory.value.map {
            if (it.id == id) it.copy(note = newNote) else it
        }
    }

    fun getMoodEntry(id: String): MoodEntry? {
        return _moodHistory.value.find { it.id == id }
    }

    // Get moods for the current week (Mon to Sun)
    fun getCurrentWeekMoods(): List<List<String>> {
        val calendar = Calendar.getInstance()
        // Reset to start of today to avoid time issues
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        // Set to Monday of the current week
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        
        val weekStart = calendar.timeInMillis
        val dayMillis = 24 * 60 * 60 * 1000L
        
        val result = MutableList<List<String>>(7) { emptyList() }
        
        for (i in 0..6) {
            val targetDayStart = weekStart + (i * dayMillis)
            val targetDayEnd = targetDayStart + dayMillis
            
            val moodsForDay = _moodHistory.value.filter { 
                it.timestampMillis >= targetDayStart && it.timestampMillis < targetDayEnd 
            }
            result[i] = moodsForDay.map { it.mood }
        }
        
        return result
    }

    // Get moods aggregated by month for the current year
    fun getMonthlyMoods(): List<List<String>> {
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)

        val result = MutableList<List<String>>(12) { emptyList() }

        // Iterate 0 to 11 (Jan to Dec)
        for (month in 0..11) {
            calendar.set(currentYear, month, 1, 0, 0, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val monthStart = calendar.timeInMillis

            // Set to end of month
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val monthEnd = calendar.timeInMillis

            val moodsForMonth = _moodHistory.value.filter {
                it.timestampMillis in monthStart..monthEnd
            }
            result[month] = moodsForMonth.map { it.mood }
        }
        return result
    }

    fun getMonthLabels(): List<String> {
        return listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }

    // Keeping this for compatibility if needed
    fun getLast7DaysSingleMood(): List<List<String>> {
        return getCurrentWeekMoods()
    }

    fun getLast7DaysMoodCounts(): List<Map<String, Int>> {
         val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val todayStart = calendar.timeInMillis
        val dayMillis = 24 * 60 * 60 * 1000L
        
        val result = MutableList(7) { mapOf<String, Int>() }
        
        for (i in 0..6) {
            val targetDayStart = todayStart - ((6 - i) * dayMillis)
            val targetDayEnd = targetDayStart + dayMillis
            
            val moodsForDay = _moodHistory.value.filter { 
                it.timestampMillis >= targetDayStart && it.timestampMillis < targetDayEnd 
            }
            
            val moodCounts = moodsForDay.groupingBy { it.mood }.eachCount()
            result[i] = moodCounts
        }
        return result
    }

    fun getLast7DaysLabels(): List<String> {
        return listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
}
