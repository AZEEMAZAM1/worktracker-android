package com.azeem.worktracker.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.azeem.worktracker.data.WorkSession
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Date-time format used for the edit fields. */
private val editFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

/**
 * Dialog to edit an existing [WorkSession]: allows changing start time, end time, and note.
 *
 * Times are entered as free-form text in "yyyy-MM-dd HH:mm" format for simplicity.
 * A DateTimePicker could replace this in a future iteration.
 */
@Composable
fun EditSessionDialog(
    session: WorkSession,
    onDismiss: () -> Unit,
    onSave: (WorkSession) -> Unit,
) {
    var startText by rememberSaveable {
        mutableStateOf(editFormat.format(session.startTime.toDate()))
    }
    var endText by rememberSaveable {
        mutableStateOf(session.endTime?.let { editFormat.format(it.toDate()) } ?: "")
    }
    var note by rememberSaveable { mutableStateOf(session.note) }
    var startError by remember { mutableStateOf<String?>(null) }
    var endError   by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text  = "Edit Session",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text  = "Format: yyyy-MM-dd HH:mm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Start time
                OutlinedTextField(
                    value         = startText,
                    onValueChange = {
                        startText  = it
                        startError = null
                    },
                    label         = { Text("Start Time") },
                    isError       = startError != null,
                    supportingText = startError?.let { { Text(it) } },
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction    = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // End time
                OutlinedTextField(
                    value         = endText,
                    onValueChange = {
                        endText  = it
                        endError = null
                    },
                    label         = { Text("End Time") },
                    isError       = endError != null,
                    supportingText = endError?.let { { Text(it) } },
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction    = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Note
                OutlinedTextField(
                    value         = note,
                    onValueChange = { note = it },
                    label         = { Text("Note (optional)") },
                    singleLine    = false,
                    maxLines      = 3,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction      = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Validate and parse
                    val startDate: Date? = runCatching { editFormat.parse(startText.trim()) }.getOrNull()
                    val endDate: Date?   = if (endText.isBlank()) null
                                          else runCatching { editFormat.parse(endText.trim()) }.getOrNull()

                    if (startDate == null) {
                        startError = "Invalid format. Use yyyy-MM-dd HH:mm"
                        return@TextButton
                    }
                    if (endText.isNotBlank() && endDate == null) {
                        endError = "Invalid format. Use yyyy-MM-dd HH:mm"
                        return@TextButton
                    }
                    if (endDate != null && endDate.before(startDate)) {
                        endError = "End time must be after start time"
                        return@TextButton
                    }

                    val newDurationSec = if (endDate != null) {
                        (endDate.time - startDate.time) / 1000L
                    } else {
                        session.durationSeconds
                    }

                    onSave(
                        session.copy(
                            startTime       = Timestamp(startDate),
                            endTime         = endDate?.let { Timestamp(it) },
                            durationSeconds = newDurationSec,
                            note            = note.trim(),
                        )
                    )
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
