package com.canbustool.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.canbustool.app.state.AppViewModel

private enum class ViewTab(val label: String) { TRACE("Trace"), OVERVIEW("Overview") }

@Composable
fun AppScreen(viewModel: AppViewModel, darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    var tab by remember { mutableStateOf(ViewTab.OVERVIEW) }

    Column(modifier = Modifier.fillMaxSize()) {
        ConnectionBar(
            connectionState = viewModel.connectionState,
            socketCanInterfaces = viewModel.availableSocketCanInterfaces,
            selectedSocketCanInterface = viewModel.selectedSocketCanInterface,
            onSocketCanInterfaceSelected = { viewModel.selectedSocketCanInterface = it },
            onConnect = viewModel::connect,
            onDisconnect = viewModel::disconnect,
            darkTheme = darkTheme,
            onDarkThemeChange = onDarkThemeChange,
        )
        viewModel.lastSendError?.let { error ->
            Text(
                "Send failed: $error",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        if (tab == ViewTab.TRACE) {
            HorizontalDivider()
            FilterPanel(filter = viewModel.filter, onFilterChanged = { viewModel.filter = it })
            HorizontalDivider()
            RecordingBar(
                isRecording = viewModel.isRecording,
                recordedCount = viewModel.recordedCount,
                exportError = viewModel.lastExportError,
                onStart = viewModel::startRecording,
                onStop = viewModel::stopRecording,
                onClear = viewModel::clearRecording,
                onExport = viewModel::exportRecordingToCsv,
            )
        }
        HorizontalDivider()
        TabRow(selectedTabIndex = tab.ordinal) {
            ViewTab.entries.forEach { entry ->
                Tab(selected = tab == entry, onClick = { tab = entry }, text = { Text(entry.label) })
            }
        }
        when (tab) {
            ViewTab.TRACE -> TraceView(
                messages = viewModel.traceMessages,
                periodicMessages = viewModel.periodicMessages,
                onSendOnce = viewModel::sendMessage,
                onAddPeriodic = viewModel::addPeriodicMessage,
                onTogglePeriodic = viewModel::setPeriodicEnabled,
                onRemovePeriodic = viewModel::removePeriodicMessage,
            )
            ViewTab.OVERVIEW -> OverviewView(
                rxStats = viewModel.rxStats.values.sortedBy { it.latest.id },
                txStats = viewModel.txStats.values.sortedBy { it.latest.id },
                periodicMessages = viewModel.periodicMessages,
                onSendOnce = viewModel::sendMessage,
                onAddPeriodic = viewModel::addPeriodicMessage,
                onTogglePeriodic = viewModel::setPeriodicEnabled,
                onRemovePeriodic = viewModel::removePeriodicMessage,
            )
        }
    }
}
