package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import com.fixmerah.app.ui.components.cardGroupMargin
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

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
                    "Belum ada penerima.\nTekan tombol + untuk menambahkan.",
                    style = COUITheme.textStyles.bodyM,
                    color = COUITheme.colorScheme.labelSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                item {
                    Card(modifier = Modifier.cardGroupMargin()) {
                        CardListGroup {
                            receivers.forEach { r ->
                                item(key = r.id) {
                                    ArrowPreference(
                                        title = r.email,
                                        summary = "ID: ${r.id}",
                                        onClick = null,
                                        endActions = {
                                            IconButton(onClick = {
                                                store.deleteReceiver(r.id)
                                                reload()
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = COUITheme.colorScheme.error)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah Penerima")
        }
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
            },
        )
    }
}

@Composable
private fun AddReceiverDialog(
    existingIds: List<String>,
    existingEmails: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (id: String, email: String) -> Unit,
) {
    var id by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun submit() {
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
    }

    OverlayDialog(
        show = true,
        title = "Tambah Penerima",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            TextField(
                value = id,
                onValueChange = { id = it; errorText = null },
                label = "ID (huruf/angka/_/-)",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = email,
                onValueChange = { email = it; errorText = null },
                label = "Alamat email",
                modifier = Modifier.fillMaxWidth(),
            )
            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorText ?: "", color = COUITheme.colorScheme.error, style = COUITheme.textStyles.bodyM)
            }
            Spacer(modifier = Modifier.height(12.dp))
            DialogButtonBar(
                negative = DialogButtonBarAction(text = "Batal", onClick = onDismiss),
                positive = DialogButtonBarAction(text = "Simpan", recommended = true, onClick = ::submit),
            )
        }
    }
}
