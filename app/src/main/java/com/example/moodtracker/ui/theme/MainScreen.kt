package com.example.moodtracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moodtracker.viewmodel.MoodViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(navController: NavController, moodViewModel: MoodViewModel) {
    val moods = moodViewModel.availableMoods

    // Selected mood state (default to first)
    var selectedMood by remember { mutableStateOf(moods.first()) }

    // Parse mood string "Happy 😊" -> Name: "Happy", Icon: "😊"
    val parts = selectedMood.split(" ")
    val currentIcon = parts.lastOrNull() ?: ""
    val currentMoodName = parts.dropLast(1).joinToString(" ")

    val currentDate = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    // Theme Colors (Purple)
    val primaryColor = Color(0xFF9C27B0)
    val backgroundColor = Color(0xFFF3E5F5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Header ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* Handle back if needed */ }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.weight(1f))

        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Title & Date ---
        Text(
            text = "How do you feel?",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.Black
        )
        Text(
            text = "Today $currentDate",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- Mood Display (Large Icon) ---
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, Color.White, CircleShape)
        ) {
            Text(
                text = currentIcon,
                fontSize = 72.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Mood Name ---
        Text(
            text = currentMoodName,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- Mood Selection Grid ---
        // Replacing slider and descriptors with a grid of all emojis
        Text(
            text = "Select your mood:",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 60.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(moods) { moodString ->
                val isSelected = selectedMood == moodString
                val mParts = moodString.split(" ")
                val mIcon = mParts.lastOrNull() ?: ""

                val chipBg = if (isSelected) primaryColor else Color.White

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedMood = moodString }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(chipBg)
                    ) {
                        Text(text = mIcon, fontSize = 28.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Sext Button ---
        Button(
            onClick = {
                val id = moodViewModel.addMoodEntry(selectedMood)
                navController.navigate("details/$id")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor
            ),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(
                text = "Submit",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}
