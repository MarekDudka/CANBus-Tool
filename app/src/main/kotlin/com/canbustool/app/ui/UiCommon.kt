package com.canbustool.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Small glowing status light. */
@Composable
internal fun StatusDot(color: Color, glowing: Boolean = true) {
    Box(
        Modifier.size(8.dp).let { if (glowing) it.glow(color, 6.dp, CircleShape) else it }
            .background(color, CircleShape),
    )
}

/** Panel title with a colour-coded light: TX uses the accent, RX the secondary (green) colour. */
@Composable
internal fun SectionLabel(text: String) {
    val colors = MaterialTheme.colorScheme
    val light = when (text) {
        "TX" -> colors.primary
        "RX" -> colors.secondary
        else -> colors.onSurfaceVariant
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        StatusDot(light)
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
    }
}

/** A bordered card on the background, the building block of the Overview columns. */
@Composable
internal fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

@Composable
internal fun TableHeader(content: @Composable RowScope.() -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
internal fun HeaderText(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
        modifier = modifier,
    )
}

/** Alternating row tint, so long tables stay readable without heavy gridlines. */
@Composable
internal fun Modifier.zebra(index: Int): Modifier =
    if (index % 2 == 1) background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)) else this

/** Parses space-separated hex byte pairs (e.g. "01 02 FF") into bytes; empty input yields an empty array. */
internal fun parseHexBytes(text: String): ByteArray? {
    val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return ByteArray(0)
    val bytes = mutableListOf<Byte>()
    for (token in tokens) {
        val value = token.toIntOrNull(16) ?: return null
        if (value !in 0..255) return null
        bytes.add(value.toByte())
    }
    return bytes.toByteArray()
}

internal fun ByteArray.toSpacedHex(): String = joinToString(" ") { b -> (b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0') }
