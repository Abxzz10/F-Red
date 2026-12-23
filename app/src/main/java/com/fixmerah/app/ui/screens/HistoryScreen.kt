package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.HistoryEntry
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.components.StatusChip
import com.fixmerah.app.ui.components.cardGroupMargin
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

/** Riwayat setiap pengiriman "fix" (sukses maupun gagal), terbaru di atas. */
@Composable
fun HistoryScreen(store: Store) {
    val history = remember { mutableStateListOf<HistoryEntry>().apply { addAll(store.getHistory()) } }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Riwayat Pengiriman",
                style = COUITheme.textStyles.headlineS,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = {
                store.clearHistory()
                history.clear()
            }) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = "Hapus semua riwayat")
            }
        }

        if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada riwayat pengiriman.",
                    style = COUITheme.textStyles.bodyM,
                    color = COUITheme.colorScheme.labelSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(history, key = { it.id }) { h ->
                    Card(modifier = Modifier.cardGroupMargin()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Nomor: ${h.number}",
                                    style = COUITheme.textStyles.headlineXS,
                                    modifier = Modifier.weight(1f),
                                )
                                StatusChip(
                                    text = if (h.success) "Sukses" else "Gagal",
                                    color = if (h.success) Color(0xFF2E7D32) else Color(0xFFC62828),
                                )
                            }
                            Text(
                                h.timestamp,
                                style = COUITheme.textStyles.bodyM,
                                color = COUITheme.colorScheme.labelSecondary,
                            )
                            Text(
                                "Sender: ${h.senderUsed}",
                                style = COUITheme.textStyles.bodyM,
                                color = COUITheme.colorScheme.labelSecondary,
                            )
                            Text(h.detail, style = COUITheme.textStyles.bodyM)
                        }
                    }
                }
            }
        }
    }
}
