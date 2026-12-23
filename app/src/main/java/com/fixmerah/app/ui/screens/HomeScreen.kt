package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.Routes
import com.fixmerah.app.ui.components.StatusChip
import com.fixmerah.app.ui.components.cardGroupMargin
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * Layar utama: ringkasan status + dua langkah persiapan + daftar pengaturan, disusun sebagai
 * kartu-kartu COUI (CardListGroup + ArrowPreference), meniru layar beranda ColorOS/COUI.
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
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("F-Red", style = COUITheme.textStyles.headlineM)
                Text(
                    "Kirim pesan banding lewat email, langsung dari HP ini.",
                    style = COUITheme.textStyles.bodyM,
                    color = COUITheme.colorScheme.labelSecondary,
                )
            }
        }

        item {
            Card(modifier = Modifier.cardGroupMargin()) {
                CardListGroup {
                    item {
                        ArrowPreference(
                            title = "Status Pengiriman",
                            summary = "$gmailCount/$totalGmail akun Gmail aktif · $receiverCount penerima · $templateCount template",
                            onClick = { onNavigate(Routes.SEND) },
                            endActions = {
                                StatusChip(
                                    text = if (isReady) "Siap" else "Belum siap",
                                    color = if (isReady) Color(0xFF2E7D32) else Color(0xFFC62828),
                                )
                            },
                        )
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.cardGroupMargin()) {
                CardListGroup {
                    item {
                        ArrowPreference(
                            title = "1. Atur Akun Gmail",
                            summary = "Tambahkan email pengirim + App Password Gmail",
                            onClick = { onNavigate(Routes.GMAIL) },
                            endActions = { StepBadge("Atur") },
                        )
                    }
                    item {
                        ArrowPreference(
                            title = "2. Atur Penerima & Template",
                            summary = "Email tujuan dan teks pesan yang akan dikirim",
                            onClick = { onNavigate(Routes.RECEIVERS) },
                            endActions = { StepBadge("Atur") },
                        )
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.cardGroupMargin()) {
                CardListGroup {
                    item {
                        ArrowPreference(
                            title = "Akun Gmail (Sender)",
                            summary = "$totalGmail akun terdaftar",
                            onClick = { onNavigate(Routes.GMAIL) },
                        )
                    }
                    item {
                        ArrowPreference(
                            title = "Penerima Email",
                            summary = "$receiverCount alamat tujuan",
                            onClick = { onNavigate(Routes.RECEIVERS) },
                        )
                    }
                    item {
                        ArrowPreference(
                            title = "Template Pesan",
                            summary = "$templateCount template tersimpan",
                            onClick = { onNavigate(Routes.TEMPLATES) },
                        )
                    }
                    item {
                        ArrowPreference(
                            title = "Riwayat Pengiriman",
                            summary = "Lihat log pengiriman sebelumnya",
                            onClick = { onNavigate(Routes.HISTORY) },
                        )
                    }
                    item {
                        ArrowPreference(
                            title = "Pengaturan",
                            summary = "Jumlah sender per pengiriman",
                            onClick = { onNavigate(Routes.SETTINGS) },
                        )
                    }
                }
            }
        }
    }
}

/** Small filled pill used as the trailing action badge on the two "step" rows above. */
@Composable
private fun StepBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = COUITheme.colorScheme.primary,
    ) {
        Text(
            text = text,
            color = COUITheme.colorScheme.onPrimary,
            style = COUITheme.textStyles.buttonS,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
