package com.canbustool.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.canbustool.socketcan.CanInterfaceSetup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEFAULT_BITRATE = "500000"

/**
 * Brings a CAN interface up: either with one click through the desktop's own password dialog
 * (`pkexec`), or by copying the equivalent terminal command.
 *
 * @param onSetupDone called after a successful setup, so the caller can refresh its interface list.
 */
@Composable
fun CanSetupDialog(initialInterface: String, onSetupDone: () -> Unit, onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var interfaceName by remember { mutableStateOf(initialInterface) }
    var bitrateText by remember { mutableStateOf(DEFAULT_BITRATE) }
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // message, isError

    val bitrate = bitrateText.toIntOrNull()
    val inputValid = CanInterfaceSetup.isValidInterfaceName(interfaceName) &&
        bitrate != null && CanInterfaceSetup.isValidBitrate(bitrate)
    val terminalCommand = "sudo modprobe peak_usb && sudo ip link set $interfaceName up type can bitrate " +
        "${bitrate ?: DEFAULT_BITRATE} && ip -br link show $interfaceName"

    Dialog(onDismissRequest = { if (!running) onDismiss() }) {
        Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 4.dp) {
            Column(modifier = Modifier.padding(24.dp).widthIn(min = 520.dp)) {
                Text("Set up a CAN interface", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(
                    "CANBus-Tool talks to Linux SocketCAN, so the adapter must show up as a CAN interface " +
                        "that is up. For a PEAK PCAN-USB (or any adapter with a mainline kernel driver) " +
                        "this loads the driver and starts the interface. Your desktop will ask for " +
                        "your password; CANBus-Tool never sees it.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = interfaceName,
                        onValueChange = { interfaceName = it.trim() },
                        label = { Text("Interface") },
                        singleLine = true,
                        isError = !CanInterfaceSetup.isValidInterfaceName(interfaceName),
                        enabled = !running,
                        modifier = Modifier.width(160.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = bitrateText,
                        onValueChange = { bitrateText = it.trim() },
                        label = { Text("Bitrate (bit/s)") },
                        singleLine = true,
                        isError = bitrate == null || !CanInterfaceSetup.isValidBitrate(bitrate),
                        enabled = !running,
                        modifier = Modifier.width(180.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Or run this in a terminal:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                    SelectionContainer {
                        Text(
                            terminalCommand,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                status?.let { (message, isError) ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        message,
                        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { clipboard.setText(AnnotatedString(terminalCommand)) }, enabled = inputValid) {
                        Text("Copy command")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = onDismiss, enabled = !running) { Text("Close") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = inputValid && !running,
                        onClick = {
                            running = true
                            status = "Waiting for authorization…" to false
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    CanInterfaceSetup.run(interfaceName, bitrate!!)
                                }
                                running = false
                                status = when (result) {
                                    is CanInterfaceSetup.Result.Success -> {
                                        onSetupDone()
                                        "$interfaceName is up at $bitrate bit/s. Select it and press Connect." to false
                                    }
                                    is CanInterfaceSetup.Result.Cancelled -> "Cancelled." to true
                                    is CanInterfaceSetup.Result.Failure -> result.message to true
                                }
                            }
                        },
                    ) { Text(if (running) "Working…" else "Run setup") }
                }
            }
        }
    }
}
