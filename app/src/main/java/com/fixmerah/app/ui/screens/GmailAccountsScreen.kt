package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.GmailAccount
import com.fixmerah.app.data.SmtpSender
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.components.StatusChip
import kotlinx.coroutines.launch

/** Kelola akun Gmail pengirim: tambah (dengan uji koneksi SMTP), lihat, hapus. */
@Composable
fun GmailAccountsScreen(store: Store) {
    val accounts = remember { mutableStateListOf<GmailAccount>().apply { addAll(store.getGmailAccounts()) } }
    var showAddDialog by remember { mutableStateOf(false) }

    fun reload() {
        accounts.clear()
        accounts.addAll(store.getGmailAccounts())
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (accounts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada akun Gmail.\nTekan \"Tambah Akun\" untuk menambahkan sender.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(accounts, key = { it.id }) { acc ->
                    GmailAccountRow(
                        account = acc,
                        onDelete = {
                            store.deleteGmailAccount(acc.id)
                            reload()
                        }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Tambah Akun") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        )
    }

    if (showAddDialog) {
        AddGmailAccountDialog(
            onDismiss = { showAddDialog = false },
            onAdded = {
                reload()
                showAddDialog = false
            },
            store = store
        )
    }
}

@Composable
private fun GmailAccountRow(account: GmailAccount, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(account.user, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Dipakai ${account.usedCount}x · ${account.connectionInfo.ifBlank { "Belum diuji" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(
                text = if (account.connected) "Aktif" else "Gagal",
                color = if (account.connected) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AddGmailAccountDialog(onDismiss: () -> Unit, onAdded: () -> Unit, store: Store) {
    var email by remember { mutableStateOf("") }
    var appPassword by remember { mutableStateOf("") }
    var isTesting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!isTesting) onDismiss() },
        title = { Text("Tambah Akun Gmail") },
        text = {
            Column {
                Text(
                    "Gunakan App Password 16 digit dari akun Google (bukan password biasa).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorText = null },
                    label = { Text("Email Gmail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = appPassword,
                    onValueChange = { appPassword = it.replace(" ", ""); errorText = null },
                    label = { Text("App Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isTesting,
                onClick = {
                    if (email.isBlank() || appPassword.isBlank()) {
                        errorText = "Email dan App Password wajib diisi."
                        return@TextButton
                    }
                    if (store.getGmailAccounts().any { it.user.equals(email.trim(), ignoreCase = true) }) {
                        errorText = "Akun Gmail ini sudah terdaftar."
                        return@TextButton
                    }
                    isTesting = true
                    scope.launch {
                        val (connected, info) = SmtpSender.testConnection(email.trim(), appPassword.trim())
                        store.addGmailAccount(
                            GmailAccount(
                                id = store.nextGmailId(),
                                user = email.trim(),
                                pass = appPassword.trim(),
                                active = true,
                                connected = connected,
                                connectionInfo = info
                            )
                        )
                        isTesting = false
                        onAdded()
                    }
                }
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.height(18.dp))
                } else {
                    Text("Uji & Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isTesting) { Text("Batal") }
        }
    )
}
