package com.canbustool.socketcan

import java.util.concurrent.TimeUnit

/**
 * Loads the SocketCAN driver for PEAK adapters and brings a CAN interface up, via `pkexec` so the
 * desktop's own polkit dialog asks for the password — this process never sees it.
 *
 * Both inputs are validated and then passed to the script as positional arguments (`$1`, `$2`),
 * never spliced into the script text, because the script runs as root.
 */
object CanInterfaceSetup {
    private val NAME = Regex("[a-z][a-z0-9]{0,14}")
    const val MIN_BITRATE = 10_000
    const val MAX_BITRATE = 1_000_000

    /** `modprobe` by name works even if `peak_usb` is blacklisted for automatic loading. */
    private const val SCRIPT = """
modprobe peak_usb || exit 1
for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20; do
  [ -e "/sys/class/net/${'$'}1" ] && break
  sleep 0.25
done
[ -e "/sys/class/net/${'$'}1" ] || { echo "Interface ${'$'}1 did not appear; is the adapter plugged in?" >&2; exit 2; }
ip link set "${'$'}1" down 2>/dev/null
ip link set "${'$'}1" up type can bitrate "${'$'}2"
"""

    sealed interface Result {
        data object Success : Result
        data object Cancelled : Result
        data class Failure(val message: String) : Result
    }

    fun isValidInterfaceName(name: String): Boolean = NAME.matches(name)

    fun isValidBitrate(bitrate: Int): Boolean = bitrate in MIN_BITRATE..MAX_BITRATE

    /** The full argv, exposed for testing and so the UI can show exactly what will run. */
    fun command(interfaceName: String, bitrate: Int): List<String> {
        require(isValidInterfaceName(interfaceName)) { "Invalid interface name: $interfaceName" }
        require(isValidBitrate(bitrate)) { "Bitrate must be between $MIN_BITRATE and $MAX_BITRATE" }
        return listOf("pkexec", "/bin/sh", "-c", SCRIPT.trim(), "canbus-setup", interfaceName, bitrate.toString())
    }

    fun run(interfaceName: String, bitrate: Int): Result {
        val process = try {
            ProcessBuilder(command(interfaceName, bitrate)).redirectErrorStream(true).start()
        } catch (e: java.io.IOException) {
            return Result.Failure("Cannot run pkexec (is polkit installed?): ${e.message}")
        }
        val output = process.inputStream.bufferedReader().readText().trim()
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            return Result.Failure("Timed out")
        }
        return when (process.exitValue()) {
            0 -> Result.Success
            // pkexec: 126 = dialog dismissed, 127 = not authorized / no agent
            126, 127 -> Result.Cancelled
            else -> Result.Failure(output.ifEmpty { "Setup failed (exit ${process.exitValue()})" })
        }
    }
}
