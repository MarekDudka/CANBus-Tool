package com.canbustool.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.canbustool.app.state.PeriodicMessageEntry
import com.canbustool.core.MessageStat

/** One row per distinct CAN id: sent (TX) stats on the left, received (RX) stats on the right. */
@Composable
fun OverviewView(
    rxStats: List<MessageStat>,
    txStats: List<MessageStat>,
    periodicMessages: List<PeriodicMessageEntry>,
    onSendOnce: (id: Long, extended: Boolean, remote: Boolean, data: ByteArray) -> Unit,
    onAddPeriodic: (id: Long, extended: Boolean, remote: Boolean, data: ByteArray, intervalMillis: Long) -> Unit,
    onTogglePeriodic: (PeriodicMessageEntry, Boolean) -> Unit,
    onRemovePeriodic: (PeriodicMessageEntry) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Panel(modifier = Modifier.weight(1f).fillMaxHeight()) {
            SendMessageArea(
                periodicMessages = periodicMessages,
                onSendOnce = onSendOnce,
                onAddPeriodic = onAddPeriodic,
                onTogglePeriodic = onTogglePeriodic,
                onRemovePeriodic = onRemovePeriodic,
                modifier = Modifier.fillMaxSize(),
                label = "TX",
            ) {
                StatsTable(txStats, modifier = Modifier.fillMaxSize())
            }
        }
        Panel(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SectionLabel("RX")
                StatsTable(rxStats, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun StatsTable(stats: List<MessageStat>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TableHeader {
            HeaderText("Type", Modifier.width(64.dp))
            HeaderText("ID (hex)", Modifier.width(84.dp))
            HeaderText("DLC", Modifier.width(36.dp))
            HeaderText("Data (hex)", Modifier.weight(1f).widthIn(min = 120.dp))
            HeaderText("Count", Modifier.width(64.dp))
            HeaderText("Cycle (ms)", Modifier.width(88.dp))
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(stats, key = { _, stat -> stat.key }) { index, stat -> StatRow(index, stat) }
        }
    }
}

@Composable
private fun StatRow(index: Int, stat: MessageStat) {
    val message = stat.latest
    Row(
        modifier = Modifier.fillMaxWidth().zebra(index).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Cell(frameType(stat), Modifier.width(64.dp))
        Cell(message.idHex(), Modifier.width(84.dp))
        Cell(message.dlc.toString(), Modifier.width(36.dp))
        Cell(if (message.remote) "" else message.dataHex(), Modifier.weight(1f).widthIn(min = 120.dp))
        Cell(stat.count.toString(), Modifier.width(64.dp))
        Cell(stat.cycleTimeMicros?.let { formatMillis(it) } ?: "-", Modifier.width(88.dp))
    }
}

@Composable
private fun Cell(text: String, modifier: Modifier) {
    Text(text, fontFamily = FontFamily.Monospace, maxLines = 1, softWrap = false, modifier = modifier)
}

private fun frameType(stat: MessageStat): String = when {
    stat.latest.extended && stat.latest.remote -> "EXT/RTR"
    stat.latest.extended -> "EXT"
    stat.latest.remote -> "STD/RTR"
    else -> "STD"
}

private fun formatMillis(micros: Long): String {
    val whole = micros / 1000
    val fraction = micros % 1000
    return "$whole.${fraction.toString().padStart(3, '0')}"
}
