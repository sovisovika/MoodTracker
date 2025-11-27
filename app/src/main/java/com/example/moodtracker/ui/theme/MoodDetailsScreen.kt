package com.example.moodtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodtracker.viewmodel.MoodViewModel

@Composable
fun MoodDetailsScreen(
    navController: NavController,
    moodViewModel: MoodViewModel,
    entryId: String
) {
    val moodEntry = moodViewModel.getMoodEntry(entryId)
    val focusManager = LocalFocusManager.current
    val moodHistoryState = moodViewModel.moodHistory.collectAsState()
    val textMeasurer = rememberTextMeasurer()

    if (moodEntry == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Entry not found")
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back")
            }
        }
        return
    }

    // State for the note input
    var noteText by remember { mutableStateOf(TextFieldValue(moodEntry.note)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Back Button & Title ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Mood Details",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // --- Mood History Graph (Bar Chart) ---
        Text(
            text = "Mood History (Current Week)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )

        val weekMoods = remember(moodHistoryState.value) { moodViewModel.getCurrentWeekMoods() }
        val chartLabels = remember { moodViewModel.getLast7DaysLabels() }// Colors for moods
        val moodColors = mapOf(
            "Happy" to Color(0xFF4CAF50),   // Green
            "Calm" to Color(0xFF03A9F4),    // Blue
            "Neutral" to Color(0xFFFFC107), // Amber/Yellow
            "Sad" to Color(0xFFFF5722),     // Deep Orange
            "Anxious" to Color(0xFFF44336), // Red
            "Excited" to Color(0xFFE91E63), // Pink
            "Angry" to Color(0xFFB71C1C),   // Dark Red
            "Tired" to Color(0xFF607D8B)    // Blue Grey
        )

        // Heights
        val moodHeights = mapOf(
            "Happy" to 1.0f,
            "Excited" to 0.9f,
            "Calm" to 0.8f,
            "Neutral" to 0.6f,
            "Tired" to 0.5f,
            "Sad" to 0.4f,
            "Anxious" to 0.3f,
            "Angry" to 0.2f
        )// Box for the chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(Color.White)
                .padding(top = 24.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barWidth = canvasWidth / 9
                val spacing = barWidth / 4

                // Draw Y-Axis Labels (0% - 100%)
                val steps = 5
                val stepHeight = canvasHeight / steps
                for (i in 0..steps) {
                    val y = i * stepHeight
                    val value = 100 - (i * 20)

                    // Draw Grid Line
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
// Draw Label
                    val textResult = textMeasurer.measure(
                        text = "$value%",
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    )

                    drawText(
                        textLayoutResult = textResult,
                        topLeft = Offset(0f, y - textResult.size.height)
                    )
                }// Draw Bars
                weekMoods.forEachIndexed { index, moodsList ->
                    val x = (index * (barWidth + spacing)) + spacing

                    // Find unique moods
                    val uniqueMoods = moodsList.mapNotNull { moodString ->
                        moodColors.keys.find { moodString.contains(it) }
                    }.distinct()

                    // Sort by height descending
                    val sortedMoods = uniqueMoods.sortedByDescending { moodHeights[it] ?: 0f }

                    sortedMoods.forEach { mood ->
                        val heightFraction = moodHeights[mood] ?: 0.1f
                        val barHeight = canvasHeight * heightFraction
                        val barTop = canvasHeight - barHeight
                        val colorKey = moodColors.keys.find { mood.contains(it) }
                        val color = moodColors[colorKey] ?: Color.Gray

                        // 3D Side Effect
                        val depth = 15f
                        val sideColor = color.copy(
                            alpha = 0.7f,
                            red = (color.red * 0.8f),
                            green = (color.green * 0.8f),
                            blue = (color.blue * 0.8f)
                        )
                        val topColor = color.copy(
                            alpha = 0.9f,
                            red = (color.red * 1.2f).coerceAtMost(1f),
                            green = (color.green * 1.2f).coerceAtMost(1f),
                            blue = (color.blue * 1.2f).coerceAtMost(1f)
                        )
                        // Side
                        val sidePath = Path().apply {
                            moveTo(x + barWidth, barTop)
                            lineTo(x + barWidth + depth, barTop - depth)
                            lineTo(x + barWidth + depth, canvasHeight - depth)
                            lineTo(x + barWidth, canvasHeight)
                            close()
                        }
                        drawPath(sidePath, sideColor)

                        // Top
                        val topPath = Path().apply {
                            moveTo(x, barTop)
                            lineTo(x + depth, barTop - depth)
                            lineTo(x + barWidth + depth, barTop - depth)
                            lineTo(x + barWidth, barTop)
                            close()
                        }
                        drawPath(topPath, topColor)

                        // Front
                        drawRect(
                            color = color,
                            topLeft = Offset(x, barTop),
                            size = Size(barWidth, barHeight)
                        )
                    }
                }
            }

            // Draw Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .offset(y = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                chartLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // --- Legend ---
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            items(moodColors.keys.toList()) { mood ->
                val color = moodColors[mood] ?: Color.Gray
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(12.dp).background(color)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = mood, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // --- Selected Mood Display ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF87CEEB) // Sky Blue
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = moodEntry.mood,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = moodEntry.timestamp,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                // Delete Button
                IconButton(onClick = {
                    moodViewModel.deleteMoodEntry(entryId)
                    navController.popBackStack()
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red
                    )
                }
            }
        }

        // Spacer to push the typing box to the center
        Spacer(modifier = Modifier.weight(1f))

        // --- Typing Box ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Add a Note:",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    moodViewModel.updateMoodNote(entryId, it.text)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                placeholder = { Text("How are you feeling? Write your thoughts here...") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
