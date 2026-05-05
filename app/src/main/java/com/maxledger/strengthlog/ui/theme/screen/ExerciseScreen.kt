package com.maxledger.strengthlog.ui.theme.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout
import com.maxledger.strengthlog.domain.model.formatWeight
import com.maxledger.strengthlog.domain.model.toUnit
import com.maxledger.strengthlog.ui.theme.components.AddWorkoutDialog
import com.maxledger.strengthlog.ui.theme.components.AppBackground
import com.maxledger.strengthlog.viewmodel.ExerciseViewModel
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.Line
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    type: ExerciseType,
    onBackClick: () -> Unit,
    viewModel: ExerciseViewModel = koinViewModel()
) {
    LaunchedEffect(type) {
        viewModel.bind(type)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<Workout?>(null) }
    var deletingWorkout by remember { mutableStateOf<Workout?>(null) }

    if (showAddDialog) {
        AddWorkoutDialog(
            exerciseType = state.type,
            onDismiss = { showAddDialog = false },
            onSave = { weight, note, date ->
                viewModel.addWorkout(weight, note, date)
                showAddDialog = false
            }
        )
    }

    editingWorkout?.let { workout ->
        AddWorkoutDialog(
            exerciseType = state.type,
            initialWeight = workout.weight,
            initialNote = workout.note,
            initialDate = workout.date,
            isEditing = true,
            onDismiss = { editingWorkout = null },
            onSave = { weight, note, date ->
                viewModel.updateWorkout(workout, weight, note, date)
                editingWorkout = null
            }
        )
    }

    deletingWorkout?.let { workout ->
        AlertDialog(
            onDismissRequest = { deletingWorkout = null },
            containerColor = Color(0xFF1E1E1E),
            title = { Text("Delete workout?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Are you sure you want to delete ${workout.weight.formatWeight(state.unit)} from ${workout.date.toReadableDate()}?",
                    color = Color(0xFFE0E0E0)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteWorkout(workout)
                        deletingWorkout = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF7A00),
                        contentColor = Color(0xFF111111)
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWorkout = null }) {
                    Text("Cancel", color = Color(0xFFFFB46B))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Max Weight: ${state.maxWeight.formatWeight(state.unit)}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                val values = state.workouts.map { it.weight.toUnit(state.unit).toDouble() }
                    .ifEmpty { listOf(0.0) }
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
                                label = "${state.title} Progress",
                                values = values,
                                color = SolidColor(MaterialTheme.colorScheme.primary),
                                firstGradientFillColor = MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.35f
                                ),
                                secondGradientFillColor = Color.Transparent
                            )
                        )
                    )
                }
            }

            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF7A00),
                        contentColor = Color(0xFF111111)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add Workout", fontWeight = FontWeight.Bold)
                }
            }

            items(state.workouts.sortedByDescending { it.date }) { workout ->
                WorkoutRow(
                    workout = workout,
                    unitText = workout.weight.formatWeight(state.unit),
                    onEdit = { editingWorkout = workout },
                    onDelete = { deletingWorkout = workout }
                )
            }
        }
    }
}

@Composable
private fun WorkoutRow(
    workout: Workout,
    unitText: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFFF7A00), RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF242424))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = unitText,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = workout.date.toReadableDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCACACA)
                )
                workout.note?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = Color(0xFFFF7A00))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFFF7A00))
            }
        }
    }
}