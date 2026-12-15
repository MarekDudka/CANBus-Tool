package com.canbustool.socketcan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CanInterfaceSetupTest {
    @Test
    fun acceptsTypicalInterfaceNames() {
        listOf("can0", "vcan0", "can12").forEach { assertTrue(CanInterfaceSetup.isValidInterfaceName(it), it) }
    }

    @Test
    fun rejectsNamesThatCouldInjectShellOrPaths() {
        listOf("", "0can", "can0; reboot", "../etc", "can 0", "CAN0", "a".repeat(16), "can0\n").forEach {
            assertFalse(CanInterfaceSetup.isValidInterfaceName(it), "'$it'")
        }
    }

    @Test
    fun bitrateRange() {
        assertTrue(CanInterfaceSetup.isValidBitrate(500_000))
        assertFalse(CanInterfaceSetup.isValidBitrate(9_999))
        assertFalse(CanInterfaceSetup.isValidBitrate(1_000_001))
    }

    @Test
    fun valuesArePassedAsArgumentsNotScriptText() {
        val command = CanInterfaceSetup.command("can0", 250_000)
        assertEquals("pkexec", command.first())
        assertEquals(listOf("can0", "250000"), command.takeLast(2))
        assertFalse(command[3].contains("can0 up"), "interface name must not be spliced into the script")
    }

    @Test
    fun commandRejectsInvalidInput() {
        assertFailsWith<IllegalArgumentException> { CanInterfaceSetup.command("can0; id", 500_000) }
        assertFailsWith<IllegalArgumentException> { CanInterfaceSetup.command("can0", 5) }
    }

    @Test
    fun scriptIsValidShell() {
        val script = CanInterfaceSetup.command("can0", 500_000)[3]
        val process = ProcessBuilder("sh", "-n", "-c", script).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        assertEquals(0, process.waitFor(), output)
    }
}
