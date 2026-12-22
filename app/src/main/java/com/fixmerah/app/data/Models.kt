package com.fixmerah.app.data

/**
 * Akun Gmail pengirim (SMTP). [pass] adalah App Password 16 digit dari akun Google
 * (bukan password login biasa) dan disimpan hanya secara lokal di HP ini.
 */
data class GmailAccount(
    val id: Int,
    val user: String,
    val pass: String,
    val active: Boolean = true,
    val usedCount: Int = 0,
    val lastUsedAt: Long? = null,
    val connected: Boolean = true,
    val connectionInfo: String = ""
)

/** Alamat email tujuan pengiriman pesan "fix". */
data class Receiver(
    val id: String,
    val email: String
)

/**
 * Template pesan. [body] WAJIB mengandung placeholder "{nomor}" yang akan
 * digantikan dengan nomor yang diinput pengguna saat mengirim.
 */
data class MessageTemplate(
    val id: Int,
    val subject: String,
    val body: String
)

/** Satu baris riwayat pengiriman. */
data class HistoryEntry(
    val id: Int,
    val timestamp: String,
    val number: String,
    val senderUsed: String,
    val success: Boolean,
    val detail: String
)

/** Pengaturan aplikasi. */
data class AppSettings(
    val gmailSenderLimit: Int = 1
)

/** Hasil kirim per sender, dipakai untuk menyusun ringkasan & riwayat. */
data class SendResult(
    val accountId: Int,
    val accountUser: String,
    val ok: Boolean,
    val message: String,
    val sentTotal: Int
)
