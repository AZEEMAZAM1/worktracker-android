package com.azeem.worktracker.ui.tracker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azeem.worktracker.data.WorkSession
import com.azeem.worktracker.ui.sessions.EditSessionDialog
import com.azeem.worktracker.ui.sessions.SessionsScreen
import com.azeem.worktracker.ui.theme.ClockInGreen
import com.azeem.worktracker.ui.theme.ClockOutRed
import com.azeem.worktracker.util.TimeUtils

/**
 * Main tracker screen — contains the clock-in/out button, live timer,
 * daily/weekly totals, and the sessions list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: TrackerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sessionToEdit by rememberSaveable { mutableStateOf<WorkSession?>(null) }

    // Show errors as snackbars
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "WorkTracker",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .systemBarsPadding(),
        ) {
            // ---- Daily / weekly totals header ----
            TotalsRow(
                todaySeconds = uiState.todaySeconds,
                weekSeconds  = uiState.weekSeconds,
                modifier     = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(16.dp))

            // ---- Clock-in / out button + live timer ----
            ClockInSection(
                isClockedIn    = uiState.isClockedIn,
                elapsedSeconds = uiState.elapsedSeconds,
                onToggle       = viewModel::toggleClockInOut,
                modifier       = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))

            // ---- Sessions list ----
            SessionsScreen(
                sessions    = uiState.sessions,
                hourlyRate  = uiState.hourlyRate,
                onDelete    = { viewModel.deleteSession(it.id) },
                onEdit      = { sessionToEdit = it },
                modifier    = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }

    // Edit session dialog
    sessionToEdit?.let { session ->
        EditSessionDialog(
            session   = session,
            onDismiss = { sessionToEdit = null },
            onSave    = { updated ->
                viewModel.updateSession(updated)
                sessionToEdit = null
            },
        )
    }
}

// -------------------------------------------------------------------------- Totals row

@Composable
private fun TotalsRow(
    todaySeconds: Long,
    weekSeconds: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier            = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TotalCard(
            label   = "Today",
            value   = TimeUtils.formatTotalHours(todaySeconds),
            modifier = Modifier.weight(1f),
        )
        TotalCard(
            label   = "This Week",
            value   = TimeUtils.formatTotalHours(weekSeconds),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TotalCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier  = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        shape     = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text  = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// -------------------------------------------------------------------------- Clock in/out section

@Composable
private fun ClockInSection(
    isClockedIn: Boolean,
    elapsedSeconds: Long,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val buttonColor by animateColorAsState(
        targetValue = if (isClockedIn) ClockOutRed else ClockInGreen,
        label       = "buttonColor",
    )
    val scale by animateFloatAsState(
        targetValue = if (isClockedIn) 1.05f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label       = "buttonScale",
    )

    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Live elapsed timer (hidden when not clocked in)
        if (isClockedIn) {
            Text(
                text  = TimeUtils.formatElapsed(elapsedSeconds),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Light,
                ),
                color     = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = "Currently tracking",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text  = "Not tracking",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))

        // Big circular clock-in/out button
        Surface(
            onClick      = onToggle,
            modifier     = Modifier
                .size(160.dp)
                .scale(scale),
            shape        = CircleShape,
            color        = buttonColor,
            tonalElevation = 8.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text  = if (isClockedIn) "Clock\nOut" else "Clock\nIn",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color      = Color.White,
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
