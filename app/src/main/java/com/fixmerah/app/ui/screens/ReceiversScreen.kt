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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.Receiver
import com.fixmerah.app.data.Store

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val ID_REGEX = Regex("^[A-Za-z0-9_-]+$")

/** Kelola daftar alamat email penerima pesan "fix". */
@Composable
fun ReceiversScreen(store: Store) {
    val receivers = remember { mutableStateListOf<Receiver>().apply { addAll(store.getReceivers()) } }
    var showAddDialog by remember { mutableStateOf(false) }

    fun reload() {
        receivers.clear()
        receivers.addAll(store.getReceivers())
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (receivers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada penerima.\nTekan \"Tambah Penerima\" untuk menambahkan.",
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
                items(receivers, key = { it.id }) { r ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.email, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "ID: ${r.id}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                store.deleteReceiver(r.id)
                                reload()
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Tambah Penerima") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        )
    }

    if (showAddDialog) {
        AddReceiverDialog(
            existingIds = receivers.map { it.id },
            existingEmails = receivers.map { it.email },
            onDismiss = { showAddDialog = false },
            onConfirm = { id, email ->
                store.addReceiver(Receiver(id = id, email = email))
                reload()
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddReceiverDialog(
    existingIds: List<String>,
    existingEmails: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (id: String, email: String) -> Unit
) {
    var id by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Penerima") },
        text = {
            Column {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it; errorText = null },
                    label = { Text("ID (huruf/angka/_/-)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorText = null },
                    label = { Text("Alamat email") },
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
            TextButton(onClick = {
                val trimmedId = id.trim()
                val trimmedEmail = email.trim()
                when {
                    trimmedId.isEmpty() || trimmedEmail.isEmpty() ->
                        errorText = "ID dan email wajib diisi."
                    !ID_REGEX.matches(trimmedId) ->
                        errorText = "ID hanya boleh huruf, angka, underscore, dan strip."
                    !EMAIL_REGEX.matches(trimmedEmail) ->
                        errorText = "Format email tidak valid."
                    existingIds.any { it.equals(trimmedId, ignoreCase = true) } ->
                        errorText = "ID ini sudah dipakai."
                    existingEmails.any { it.equals(trimmedEmail, ignoreCase = true) } ->
                        errorText = "Email ini sudah terdaftar."
                    else -> onConfirm(trimmedId, trimmedEmail)
                }
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
