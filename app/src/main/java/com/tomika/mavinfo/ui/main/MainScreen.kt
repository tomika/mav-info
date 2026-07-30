package com.tomika.mavinfo.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.tomika.mavinfo.R
import com.tomika.mavinfo.domain.model.TrainDeparture

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val startName by viewModel.startStationName.collectAsState()
    val endName by viewModel.endStationName.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background)
    ) {
        when (val state = uiState) {
            is MainUiState.Loading -> LoadingContent()
            is MainUiState.NotConfigured -> NotConfiguredContent(onSettingsClick)
            is MainUiState.Error -> ErrorContent(
                message = state.message,
                onRetry = { viewModel.loadDepartures() },
                onSettingsClick = onSettingsClick
            )
            is MainUiState.Success -> SuccessContent(
                startName = startName,
                endName = endName,
                departures = state.departures,
                onRefresh = { viewModel.loadDepartures() },
                onSettingsClick = onSettingsClick
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text(
                text = stringResource(R.string.loading),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.body2
            )
        }
    }
}

@Composable
private fun NotConfiguredContent(onSettingsClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.not_configured),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.body2,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(
                onClick = onSettingsClick,
                modifier = Modifier.size(ButtonDefaults.SmallButtonSize)
            ) {
                Text(text = "⚙", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.body2,
                color = MaterialTheme.colors.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.size(ButtonDefaults.SmallButtonSize)
                ) {
                    Text(text = "↺", fontSize = 16.sp)
                }
                Button(
                    onClick = onSettingsClick,
                    modifier = Modifier.size(ButtonDefaults.SmallButtonSize)
                ) {
                    Text(text = "⚙", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun SuccessContent(
    startName: String,
    endName: String,
    departures: List<TrainDeparture>,
    onRefresh: () -> Unit,
    onSettingsClick: () -> Unit
) {
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = startName,
                    style = MaterialTheme.typography.caption1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.caption1
                )
                Text(
                    text = endName,
                    style = MaterialTheme.typography.caption1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        items(departures) { departure ->
            DepartureRow(departure = departure)
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Button(
                    onClick = onRefresh,
                    modifier = Modifier.size(ButtonDefaults.SmallButtonSize)
                ) {
                    Text(text = "↺", fontSize = 16.sp)
                }
                Button(
                    onClick = onSettingsClick,
                    modifier = Modifier.size(ButtonDefaults.SmallButtonSize)
                ) {
                    Text(text = "⚙", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun DepartureRow(departure: TrainDeparture) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = departure.scheduledDeparture,
                    style = MaterialTheme.typography.body1,
                    fontWeight = FontWeight.Bold
                )
                if (departure.isDelayed) {
                    Text(
                        text = " +${departure.delayMinutes}",
                        style = MaterialTheme.typography.caption2,
                        color = Color(0xFFFF6B35),
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }
            Text(
                text = departure.trainLabel,
                style = MaterialTheme.typography.caption2,
                color = MaterialTheme.colors.primaryVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${departure.durationMinutes}'",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary
        )
    }
}
