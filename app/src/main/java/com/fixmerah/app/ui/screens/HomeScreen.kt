package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.Routes
import com.fixmerah.app.ui.components.SettingRowCard
import com.fixmerah.app.ui.components.StatusChip
import com.fixmerah.app.ui.components.StepCard

/**
 * Layar utama: ringkasan status + dua langkah persiapan + daftar pengaturan,
 * disusun meniru tampilan referensi (ZekuBoard): judul besar, kartu status,
 * kartu-kartu langkah bernomor, lalu baris-baris pengaturan dengan chevron.
 */
@Composable
fun HomeScreen(store: Store, onNavigate: (String) -> Unit) {
    // Setiap kali layar ini kembali terlihat, Compose Navigation menyusun ulang
    // composable ini dari awal, jadi pembacaan langsung di sini selalu segar
    // (mis. setelah menambah akun Gmail di layar lain lalu kembali ke Beranda).
    val gmailCount = store.getActiveSenders().size
    val totalGmail = store.getGmailAccounts().size
    val receiverCount = store.getReceivers().size
    val templateCount = store.getTemplates().size
    val isReady = gmailCount > 0 && receiverCount > 0 && templateCount > 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Fix Merah", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Kirim pesan banding lewat email, langsung dari HP ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingRowCard(
                title = "Status Pengiriman",
                subtitle = "$gmailCount/$totalGmail akun Gmail aktif · $receiverCount penerima · $templateCount template",
                onClick = { onNavigate(Routes.SEND) },
                trailingBadge = {
                    StatusChip(
                        text = if (isReady) "Siap" else "Belum siap",
                        color = if (isReady) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            )
        }

        item {
            StepCard(
                stepNumber = 1,
                title = "Atur Akun Gmail",
                subtitle = "Tambahkan email pengirim + App Password Gmail",
                actionLabel = "Atur",
                onAction = { onNavigate(Routes.GMAIL) }
            )
        }

        item {
            StepCard(
                stepNumber = 2,
                title = "Atur Penerima & Template",
                subtitle = "Email tujuan dan teks pesan yang akan dikirim",
                actionLabel = "Atur",
                onAction = { onNavigate(Routes.RECEIVERS) }
            )
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        }

        item {
            SettingRowCard(
                title = "Akun Gmail (Sender)",
                subtitle = "$totalGmail akun terdaftar",
                onClick = { onNavigate(Routes.GMAIL) }
            )
        }
        item {
            SettingRowCard(
                title = "Penerima Email",
                subtitle = "$receiverCount alamat tujuan",
                onClick = { onNavigate(Routes.RECEIVERS) }
            )
        }
        item {
            SettingRowCard(
                title = "Template Pesan",
                subtitle = "$templateCount template tersimpan",
                onClick = { onNavigate(Routes.TEMPLATES) }
            )
        }
        item {
            SettingRowCard(
                title = "Riwayat Pengiriman",
                subtitle = "Lihat log pengiriman sebelumnya",
                onClick = { onNavigate(Routes.HISTORY) }
            )
        }
        item {
            SettingRowCard(
                title = "Pengaturan",
                subtitle = "Jumlah sender per pengiriman",
                onClick = { onNavigate(Routes.SETTINGS) }
            )
        }
    }
}
