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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import com.fixmerah.app.ui.components.cardGroupMargin
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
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
                    "Belum ada akun Gmail.\nTekan tombol + untuk menambahkan sender.",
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
                            accounts.forEach { acc ->
                                item(key = acc.id) {
                                    GmailAccountRow(
                                        account = acc,
                                        onDelete = {
                                            store.deleteGmailAccount(acc.id)
                                            reload()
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
            Icon(Icons.Filled.Add, contentDescription = "Tambah Akun")
        }
    }

    // Lives outside the LazyColumn's items per the "Overlay must not live inside lazy items"
    // pitfall, and this screen itself is inside the app's root Scaffold so its popup host works.
    if (showAddDialog) {
        AddGmailAccountDialog(
            onDismiss = { showAddDialog = false },
            onAdded = {
                reload()
                showAddDialog = false
            },
            store = store,
        )
    }
}

@Composable
private fun GmailAccountRow(account: GmailAccount, onDelete: () -> Unit) {
    ArrowPreference(
        title = account.user,
        summary = "Dipakai ${account.usedCount}x · ${account.connectionInfo.ifBlank { "Belum diuji" }}",
        onClick = null,
        endActions = {
            StatusChip(
                text = if (account.connected) "Aktif" else "Gagal",
                color = if (account.connected) Color(0xFF2E7D32) else Color(0xFFC62828),
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = COUITheme.colorScheme.error)
            }
        },
    )
}

@Composable
private fun AddGmailAccountDialog(onDismiss: () -> Unit, onAdded: () -> Unit, store: Store) {
    var email by remember { mutableStateOf("") }
    var appPassword by remember { mutableStateOf("") }
    var isTesting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (email.isBlank() || appPassword.isBlank()) {
            errorText = "Email dan App Password wajib diisi."
            return
        }
        if (store.getGmailAccounts().any { it.user.equals(email.trim(), ignoreCase = true) }) {
            errorText = "Akun Gmail ini sudah terdaftar."
            return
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
                    connectionInfo = info,
                ),
            )
            isTesting = false
            onAdded()
        }
    }

    OverlayDialog(
        show = true,
        title = "Tambah Akun Gmail",
        onDismissRequest = { if (!isTesting) onDismiss() },
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                "Gunakan App Password 16 digit dari akun Google (bukan password biasa).",
                style = COUITheme.textStyles.bodyM,
                color = COUITheme.colorScheme.labelSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = email,
                onValueChange = { email = it; errorText = null },
                label = "Email Gmail",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = appPassword,
                onValueChange = { appPassword = it.replace(" ", ""); errorText = null },
                label = "App Password",
                showPasswordToggle = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorText ?: "", color = COUITheme.colorScheme.error, style = COUITheme.textStyles.bodyM)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (isTesting) {
                CircularProgressIndicator(modifier = Modifier.height(20.dp))
                Spacer(modifier = Modifier.height(12.dp))
            }
            DialogButtonBar(
                negative = DialogButtonBarAction(text = "Batal", enabled = !isTesting, onClick = onDismiss),
                positive = DialogButtonBarAction(text = "Uji & Simpan", enabled = !isTesting, recommended = true, onClick = ::submit),
            )
        }
    }
}
