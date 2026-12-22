package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.AppSettings
import com.fixmerah.app.data.Store

/** Pengaturan aplikasi: jumlah akun Gmail yang dipakai setiap kali mengirim. */
@Composable
fun SettingsScreen(store: Store) {
    var limit by remember { mutableIntStateOf(store.getSettings().gmailSenderLimit) }
    val activeSenderCount = remember { store.getActiveSenders().size }

    fun persist(newValue: Int) {
        limit = newValue
        store.saveSettings(AppSettings(gmailSenderLimit = newValue))
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineMedium)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Jumlah sender per pengiriman", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Berapa akun Gmail yang dipakai bergantian setiap kali tombol \"Kirim Sekarang\" ditekan. " +
                        "Akun aktif saat ini: $activeSenderCount.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledIconButton(onClick = { if (limit > 1) persist(limit - 1) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Kurangi")
                    }
                    Text(
                        text = limit.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    FilledIconButton(onClick = {
                        if (activeSenderCount == 0 || limit < activeSenderCount) persist(limit + 1)
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah")
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Tentang", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Fix Merah mengirim email langsung dari HP ini lewat SMTP Gmail, " +
                        "tanpa server tambahan. Semua data (akun Gmail, penerima, template, riwayat) " +
                        "disimpan hanya secara lokal di perangkat ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
