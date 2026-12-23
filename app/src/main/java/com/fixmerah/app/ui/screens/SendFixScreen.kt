package com.fixmerah.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fixmerah.app.data.FixEngine
import com.fixmerah.app.data.Store
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.launch

/** Layar untuk memasukkan nomor dan mengirim pesan "fix" lewat email. */
@Composable
fun SendFixScreen(store: Store, fixEngine: FixEngine) {
    var number by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var resultTitle by remember { mutableStateOf<String?>(null) }
    var resultMessage by remember { mutableStateOf("") }
    var resultSuccess by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Kirim Fix", style = COUITheme.textStyles.headlineM)
        Text(
            "Masukkan nomor, sistem akan memilih template & akun Gmail secara otomatis.",
            style = COUITheme.textStyles.bodyM,
            color = COUITheme.colorScheme.labelSecondary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = number,
            onValueChange = { number = it },
            label = "Nomor (7-15 digit)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (number.isBlank()) {
                    resultSuccess = false
                    resultTitle = "Nomor kosong"
                    resultMessage = "Masukkan nomor terlebih dahulu."
                    return@Button
                }
                isSending = true
                resultTitle = null
                scope.launch {
                    val outcome = fixEngine.sendFix(number)
                    resultSuccess = outcome.success
                    resultTitle = outcome.title
                    resultMessage = outcome.message
                    isSending = false
                    if (outcome.success) number = ""
                }
            },
            enabled = !isSending,
            colors = ButtonDefaults.buttonColorsPrimary(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isSending) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text("Kirim Sekarang", style = COUITheme.textStyles.buttonL, color = COUITheme.colorScheme.onPrimary)
            }
        }

        if (resultTitle != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = resultTitle ?: "",
                        style = COUITheme.textStyles.headlineXS,
                        color = if (resultSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = resultMessage, style = COUITheme.textStyles.bodyM)
                }
            }
        }
    }
}
