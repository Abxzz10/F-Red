package com.fixmerah.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.AuthenticationFailedException
import javax.mail.Message
import javax.mail.MessagingException
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

/**
 * Pengiriman email lewat SMTP Gmail, dijalankan langsung dari HP (tidak
 * memerlukan server/backend terpisah). Semua pemanggilan di sini melakukan
 * I/O jaringan, jadi WAJIB dipanggil dari luar main thread (lihat
 * [Dispatchers.IO] di bawah).
 */
object SmtpSender {

    private const val SMTP_HOST = "smtp.gmail.com"
    private const val SMTP_PORT = 587
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 30_000

    private fun buildSession(): Session {
        val props = Properties().apply {
            put("mail.smtp.host", SMTP_HOST)
            put("mail.smtp.port", SMTP_PORT.toString())
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.ssl.trust", SMTP_HOST)
            put("mail.smtp.connectiontimeout", CONNECT_TIMEOUT_MS.toString())
            put("mail.smtp.timeout", READ_TIMEOUT_MS.toString())
        }
        return Session.getInstance(props)
    }

    /**
     * Kirim satu email. Melempar [Exception] dengan pesan ramah-baca bila gagal
     * (auth salah, jaringan putus, dsb) supaya bisa ditampilkan ke pengguna.
     */
    suspend fun sendEmail(
        senderUser: String,
        senderPass: String,
        toEmail: String,
        subject: String,
        body: String
    ) = withContext(Dispatchers.IO) {
        try {
            val session = buildSession()
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderUser))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail))
                this.subject = subject
                setText(body, "UTF-8")
            }
            val transport = session.getTransport("smtp")
            transport.connect(SMTP_HOST, SMTP_PORT, senderUser, senderPass)
            try {
                transport.sendMessage(message, message.allRecipients)
            } finally {
                transport.close()
            }
        } catch (e: AuthenticationFailedException) {
            throw Exception("Autentikasi Gmail gagal. Cek email atau App Password.")
        } catch (e: MessagingException) {
            throw Exception("SMTP error: ${e.message}")
        }
    }

    /**
     * Uji login SMTP tanpa mengirim email — dipakai saat akun Gmail ditambahkan,
     * agar pengguna langsung tahu App Password-nya valid atau tidak.
     */
    suspend fun testConnection(senderUser: String, senderPass: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val session = buildSession()
                val transport = session.getTransport("smtp")
                transport.connect(SMTP_HOST, SMTP_PORT, senderUser, senderPass)
                transport.close()
                true to "Gmail berhasil terhubung ke SMTP."
            } catch (e: AuthenticationFailedException) {
                false to "Gmail tidak bisa terhubung: autentikasi gagal. Pastikan App Password benar."
            } catch (e: Exception) {
                false to "Gmail tidak bisa terhubung: ${e.message}"
            }
        }
}
