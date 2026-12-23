package com.fixmerah.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * The standard outer margin for a settings [io.github.suqi8.coui.kmp.basic.Card] on a page —
 * COUI's Card has no built-in outer margin (see pitfalls.md), so every screen applies this the
 * same way to keep spacing consistent.
 */
fun Modifier.cardGroupMargin(): Modifier = this
    .fillMaxWidth()
    .padding(horizontal = 16.dp)
    .padding(bottom = 16.dp)

/** Small colored status pill (hijau = siap/berhasil, merah = belum siap/gagal, abu = netral). */
@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.15f),
    ) {
        Text(
            text = text,
            color = color,
            style = COUITheme.textStyles.buttonS,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}
