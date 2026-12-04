package com.cedarpath.ui.trips

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.cedarpath.ui.theme.EasyGreen
import com.cedarpath.ui.theme.HardRed
import com.cedarpath.ui.theme.MediumOrange

// The color of each difficulty, so the hiker sees it at a glance.
fun difficultyColor(difficulty: String): Color = when (difficulty) {
    "Easy" -> EasyGreen
    "Medium" -> MediumOrange
    "Hard" -> HardRed
    else -> Color.Gray
}

// The difficulty written in its color, with a dot in front: "● Hard".
@Composable
fun DifficultyLabel(difficulty: String) {
    Text(
        "● $difficulty",
        color = difficultyColor(difficulty),
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.bodyMedium
    )
}
