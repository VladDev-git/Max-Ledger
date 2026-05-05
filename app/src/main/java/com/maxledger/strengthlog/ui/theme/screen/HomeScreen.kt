package com.maxledger.strengthlog.ui.theme.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxledger.strengthlog.R
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.WeightUnit
import com.maxledger.strengthlog.domain.model.Workout
import com.maxledger.strengthlog.domain.model.formatWeight
import com.maxledger.strengthlog.domain.model.toUnit
import com.maxledger.strengthlog.ui.theme.components.AppBackground
import com.maxledger.strengthlog.ui.theme.state.ExerciseCardState
import com.maxledger.strengthlog.viewmodel.HomeViewModel
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.PieChart
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.Pie
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onExerciseClick: (ExerciseType) -> Unit,
    onSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Max Ledger", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
    ) { padding ->

        AppBackground()

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = state.currentDate,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
            }
            item {
                AnalyticsSection(workouts = state.workouts, unit = state.unit)
            }
            items(state.cards) { card ->
                ExerciseCard(
                    state = card,
                    unit = state.unit,
                    onClick = { onExerciseClick(card.type) }
                )
            }
        }
    }
}


@Composable
private fun AnalyticsSection(workouts: List<Workout>, unit: WeightUnit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Analytics",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )

        val allWeights = workouts.map { it.weight.toUnit(unit).toDouble() }.ifEmpty { listOf(0.0) }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.border(
                1.dp,
                MaterialTheme.colorScheme.outline,
                RoundedCornerShape(12.dp)
            )
        ) {
            LineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(12.dp),
                data = listOf(
                    Line(
                        label = "Progress",
                        values = allWeights,
                        color = SolidColor(MaterialTheme.colorScheme.primary),
                        firstGradientFillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        secondGradientFillColor = Color.Transparent
                    )
                )
            )
        }

        val bench = workouts.count { it.type == ExerciseType.BENCH }.toDouble()
        val squat = workouts.count { it.type == ExerciseType.SQUAT }.toDouble()
        val deadlift = workouts.count { it.type == ExerciseType.DEADLIFT }.toDouble()

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.border(
                1.dp,
                MaterialTheme.colorScheme.outline,
                RoundedCornerShape(12.dp)
            )
        ) {
            PieChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(12.dp),
                data = listOf(
                    Pie(
                        "Bench",
                        if (bench == 0.0) 1.0 else bench,
                        Color(0xFFFF7A00),
                        Color(0xFFFFA14A)
                    ),
                    Pie(
                        "Squat",
                        if (squat == 0.0) 1.0 else squat,
                        Color(0xFF262626),
                        Color(0xFF4A4A4A)
                    ),
                    Pie(
                        "Deadlift",
                        if (deadlift == 0.0) 1.0 else deadlift,
                        Color(0xFFE8E8E8),
                        Color(0xFFFFFFFF)
                    )
                )
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    state: ExerciseCardState,
    unit: WeightUnit,
    onClick: () -> Unit
) {
    val cardColor = Color(0xFF242424)
    val imageResId = when (state.type) {
        ExerciseType.BENCH -> R.drawable.zim2
        ExerciseType.SQUAT -> R.drawable.squat
        ExerciseType.DEADLIFT -> R.drawable.dead_lift
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, Color(0xFFFF7A00), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .border(1.dp, Color(0xFFFF7A00), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(modifier = Modifier.clip(RoundedCornerShape(16.dp))) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .drawWithContent {
                            drawContent()
                            drawRect(Color.Black.copy(alpha = 0.32f))
                        },
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            state.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = state.latestWeight?.let { it.formatWeight(unit) }
                                ?: "No results yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE4E4E4)
                        )
                    }
                    Icon(
                        Icons.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFFFF7A00)
                    )
                }
            }
        }
    }
}

fun Long.toReadableDate(): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return formatter.format(Date(this))
}