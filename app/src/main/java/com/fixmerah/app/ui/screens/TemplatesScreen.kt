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
import com.fixmerah.app.data.MessageTemplate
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

/** Kelola template pesan (subjek + isi). Isi WAJIB mengandung placeholder {nomor}. */
@Composable
fun TemplatesScreen(store: Store) {
    val templates = remember { mutableStateListOf<MessageTemplate>().apply { addAll(store.getTemplates()) } }
    var showAddDialog by remember { mutableStateOf(false) }

    fun reload() {
        templates.clear()
        templates.addAll(store.getTemplates())
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (templates.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada template.\nTekan tombol + untuk menambahkan.",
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
                            templates.forEach { t ->
                                item(key = t.id) {
                                    ArrowPreference(
                                        title = "#${t.id} — ${t.subject}",
                                        summary = t.body,
                                        onClick = null,
                                        endActions = {
                                            IconButton(onClick = {
                                                store.deleteTemplate(t.id)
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
            Icon(Icons.Filled.Add, contentDescription = "Tambah Template")
        }
    }

    if (showAddDialog) {
        AddTemplateDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { subject, body ->
                store.addTemplate(MessageTemplate(id = store.nextTemplateId(), subject = subject, body = body))
                reload()
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun AddTemplateDialog(onDismiss: () -> Unit, onConfirm: (subject: String, body: String) -> Unit) {
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val trimmedSubject = subject.trim()
        val trimmedBody = body.trim()
        when {
            trimmedSubject.isEmpty() || trimmedBody.isEmpty() ->
                errorText = "Subjek dan isi pesan wajib diisi."
            !trimmedBody.contains("{nomor}") ->
                errorText = "Isi pesan wajib mengandung {nomor}."
            else -> onConfirm(trimmedSubject, trimmedBody)
        }
    }

    OverlayDialog(
        show = true,
        title = "Tambah Template",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            TextField(
                value = subject,
                onValueChange = { subject = it; errorText = null },
                label = "Subjek email",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = body,
                onValueChange = { body = it; errorText = null },
                label = "Isi pesan (wajib mengandung {nomor})",
                minLines = 4,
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
