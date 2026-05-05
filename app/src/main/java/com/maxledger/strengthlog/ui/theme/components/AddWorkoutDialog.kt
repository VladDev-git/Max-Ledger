package com.maxledger.strengthlog.ui.theme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maxledger.strengthlog.domain.model.ExerciseType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutDialog(
    exerciseType: ExerciseType,
    initialWeight: Float? = null,
    initialNote: String? = null,
    initialDate: Long? = null,
    isEditing: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (weight: Float, note: String?, date: Long) -> Unit
) {
    var weightText by remember(initialWeight) {
        mutableStateOf(
            initialWeight?.toString().orEmpty()
        )
    }
    var noteText by remember(initialNote) { mutableStateOf(initialNote.orEmpty()) }
    var weightError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val today = System.currentTimeMillis()
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate ?: today) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        selectedDate = datePickerState.selectedDateMillis ?: selectedDate
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E1E),
        title = {
            val action = if (isEditing) "Edit" else "New"
            Text(
                text = "$action ${
                    exerciseType.name.lowercase().replaceFirstChar { it.uppercase() }
                } Workout",
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it
                        weightError = null
                    },
                    label = { Text("Weight") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = weightError != null,
                    supportingText = {
                        if (weightError != null) {
                            Text(weightError!!, color = Color(0xFFFFB38A))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF7A00),
                        unfocusedBorderColor = Color(0xFF707070),
                        focusedLabelColor = Color(0xFFFF7A00),
                        unfocusedLabelColor = Color(0xFFBFBFBF)
                    )
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF7A00),
                        unfocusedBorderColor = Color(0xFF707070),
                        focusedLabelColor = Color(0xFFFF7A00),
                        unfocusedLabelColor = Color(0xFFBFBFBF)
                    )
                )
                Text("Date: ${selectedDate.toReadableDate()}", color = Color.White)
                OutlinedTextField(
                    value = selectedDate.toReadableDate(),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Selected date") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color(0xFFECECEC),
                        disabledBorderColor = Color(0xFF707070),
                        disabledLabelColor = Color(0xFFBFBFBF)
                    )
                )
                Button(
                    onClick = { showDatePicker = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF7A00),
                        contentColor = Color(0xFF111111)
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text("Select date")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weight = weightText.toFloatOrNull()
                    if (weight == null || weight <= 0f) {
                        weightError = "Weight must be > 0"
                        return@Button
                    }

                    onSave(weight, noteText.ifBlank { null }, selectedDate)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF7A00),
                    contentColor = Color(0xFF111111)
                )
            ) {
                Text(if (isEditing) "Update" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFFFFB46B))
            }
        }
    )
}

private fun Long.toReadableDate(): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return formatter.format(Date(this))
}