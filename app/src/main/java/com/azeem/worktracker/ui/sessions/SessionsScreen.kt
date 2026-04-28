package com.azeem.worktracker.ui.sessions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.azeem.worktracker.data.WorkSession
import com.azeem.worktracker.util.TimeUtils

/**
 * Scrollable list of past work sessions with swipe-to-delete and tap-to-edit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    sessions: List<WorkSession>,
    hourlyRate: Double,
    onDelete: (WorkSession) -> Unit,
    onEdit: (WorkSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text     = "Sessions",
            style    = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )

        if (sessions.isEmpty()) {
            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text      = "No sessions yet.\nTap the button to clock in!",
                    style     = MaterialTheme.typography.bodyLarge,
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier            = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding      = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp,
                    vertical   = 8.dp,
                ),
            ) {
                items(
                    items = sessions,
                    key   = { it.id },
                ) { session ->
                    SwipeToDeleteSession(
                        session    = session,
                        hourlyRate = hourlyRate,
                        onDelete   = { onDelete(session) },
                        onEdit     = { onEdit(session) },
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------- Swipeable session item

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteSession(
    session: WorkSession,
    hourlyRate: Double,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.4f },
    )

    SwipeToDismissBox(
        state           = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = { DeleteBackground() },
        content = {
            SessionCard(
                session    = session,
                hourlyRate = hourlyRate,
                onClick    = onEdit,
            )
        },
    )
}

@Composable
private fun DeleteBackground() {
    Box(
        modifier         = Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(end = 20.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            imageVector        = Icons.Default.Delete,
            contentDescription = "Delete session",
            tint               = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

// -------------------------------------------------------------------------- Session card

@Composable
private fun SessionCard(
    session: WorkSession,
    hourlyRate: Double,
    onClick: () -> Unit,
) {
    val rate     = if (session.hourlyRate > 0) session.hourlyRate else hourlyRate
    val earnings = if (rate > 0) session.computedDurationSeconds / 3600.0 * rate else 0.0

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape     = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Icon
            Icon(
                imageVector        = Icons.Default.Schedule,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.primary,
                modifier           = Modifier.size(24.dp),
            )

            Spacer(Modifier.width(12.dp))

            // Date/time info
            Column(modifier = Modifier.weight(1f)) {
                val startDate = session.startTime.toDate()
                Text(
                    text  = TimeUtils.formatDate(startDate),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                )
                Spacer(Modifier.height(2.dp))
                val endStr = session.endTime?.let { TimeUtils.formatTime(it.toDate()) } ?: "ongoing"
                Text(
                    text  = "${TimeUtils.formatTime(startDate)} → $endStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (session.note.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text     = session.note,
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Duration + earnings
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text  = TimeUtils.formatDuration(session.computedDurationSeconds),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
                if (earnings > 0) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text  = TimeUtils.formatEarnings(earnings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            // Edit hint icon
            Icon(
                imageVector        = Icons.Default.Edit,
                contentDescription = "Edit",
                tint               = MaterialTheme.colorScheme.outline,
                modifier           = Modifier.size(16.dp),
            )
        }
    }
}
