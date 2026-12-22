package com.fixmerah.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Hasil akhir dari satu eksekusi "Kirim Fix", siap ditampilkan ke pengguna. */
data class FixOutcome(
    val success: Boolean,
    val title: String,
    val message: String
)

/**
 * Logika inti pengiriman "fix": menormalkan nomor, memilih template & sender
 * secara acak (prioritas sender yang paling jarang dipakai), mengirim email ke
 * semua penerima lewat tiap sender terpilih, lalu mencatat riwayatnya.
 *
 * Ini adalah port langsung dari fungsi do_fix()/get_random_mt()/get_random_senders()
 * pada bot Telegram aslinya, dikurangi semua bagian yang khusus Telegram
 * (verifikasi join grup/channel, limit referral, dsb) karena di aplikasi ini
 * tidak ada banyak pengguna lain untuk dibatasi — ini murni alat pribadi.
 */
class FixEngine(private val store: Store) {

    /** Normalisasi nomor ke format internasional (62xxxxxxxxxx), atau null bila tidak valid. */
    fun normalizeNumber(raw: String): String? {
        var number = raw.filter { it.isDigit() || it == '+' }
        number = when {
            number.startsWith("+") -> number.substring(1)
            number.startsWith("08") -> "62" + number.substring(1)
            number.startsWith("8") && number.length >= 10 -> "62$number"
            else -> number
        }
        if (number.length < 7 || number.length > 15) return null
        return number
    }

    /**
     * Pilih [limit] sender aktif, memprioritaskan yang usedCount-nya paling
     * kecil (paling jarang dipakai), lalu acak di antara yang usedCount-nya sama.
     * Mengembalikan list kosong bila sender aktif kurang dari [limit].
     */
    private fun pickRandomSenders(limit: Int): List<GmailAccount> {
        val senders = store.getActiveSenders()
        if (senders.isEmpty() || limit > senders.size) return emptyList()

        val grouped = senders.groupBy { it.usedCount }.toSortedMap()
        val selected = mutableListOf<GmailAccount>()
        for ((_, bucket) in grouped) {
            val shuffled = bucket.shuffled()
            for (acc in shuffled) {
                selected.add(acc)
                if (selected.size >= limit) return selected
            }
        }
        return selected
    }

    private fun timestampNow(): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy, HH:mm:ss", Locale("id", "ID"))
        return sdf.format(Date())
    }

    /**
     * Jalankan pengiriman "fix" untuk [rawNumber]. Dipanggil dari dalam
     * coroutine (fungsi ini sendiri suspend lewat pemanggilan SmtpSender).
     */
    suspend fun sendFix(rawNumber: String): FixOutcome {
        val number = normalizeNumber(rawNumber)
            ?: return FixOutcome(false, "Format nomor tidak valid", "Nomor harus 7-15 digit. Contoh: 62812xxxxxxx")

        val templates = store.getTemplates()
        if (templates.isEmpty()) {
            return FixOutcome(
                false, "Belum ada template",
                "Tambahkan minimal satu template pesan dulu di menu Template Pesan."
            )
        }
        val template = templates.random()

        val settings = store.getSettings()
        val senderAccounts = pickRandomSenders(settings.gmailSenderLimit)
        if (senderAccounts.isEmpty()) {
            val activeCount = store.getActiveSenders().size
            return FixOutcome(
                false, "Sender Gmail tidak mencukupi",
                "Butuh $activeCount dari ${settings.gmailSenderLimit} sender aktif. " +
                    "Tambahkan akun Gmail baru atau kecilkan \"Jumlah sender\" di Pengaturan."
            )
        }

        val receivers = store.getReceivers()
        if (receivers.isEmpty()) {
            return FixOutcome(
                false, "Belum ada penerima",
                "Tambahkan minimal satu alamat email penerima dulu di menu Penerima."
            )
        }

        val body = template.body.replace("{nomor}", number)
        val results = mutableListOf<SendResult>()

        for (acc in senderAccounts) {
            var sentTotal = 0
            val errors = mutableListOf<String>()
            for (receiver in receivers) {
                try {
                    SmtpSender.sendEmail(
                        senderUser = acc.user,
                        senderPass = acc.pass,
                        toEmail = receiver.email,
                        subject = template.subject,
                        body = body
                    )
                    sentTotal++
                } catch (e: Exception) {
                    errors.add("${receiver.email}: ${e.message}")
                }
            }
            val ok = sentTotal > 0
            results.add(
                SendResult(
                    accountId = acc.id,
                    accountUser = acc.user,
                    ok = ok,
                    message = if (ok) "Berhasil kirim ke $sentTotal/${receivers.size} penerima"
                              else errors.take(3).joinToString("; "),
                    sentTotal = sentTotal
                )
            )
        }

        val success = results.filter { it.ok }
        val failed = results.filterNot { it.ok }

        if (success.isNotEmpty()) {
            store.incrementSenderUsage(success.map { it.accountId }.toSet(), System.currentTimeMillis())
        }

        val timestamp = timestampNow()
        val senderList = results.joinToString(", ") { it.accountUser }
        val totalSent = results.sumOf { it.sentTotal }

        if (success.isEmpty()) {
            val detail = "Semua sender gagal. Contoh: ${failed.firstOrNull()?.message ?: "Unknown"}"
            store.appendHistory(
                HistoryEntry(
                    id = store.nextHistoryId(), timestamp = timestamp, number = number,
                    senderUsed = senderList, success = false, detail = detail
                )
            )
            return FixOutcome(false, "Pengiriman gagal", detail)
        }

        val detail = "Sukses: ${success.size}/${results.size} sender. Gagal: ${failed.size}. " +
            "Template ID ${template.id}. Penerima: ${receivers.size}. Total email terkirim: $totalSent."
        store.appendHistory(
            HistoryEntry(
                id = store.nextHistoryId(), timestamp = timestamp, number = number,
                senderUsed = senderList, success = true, detail = detail
            )
        )

        val failPreview = if (failed.isNotEmpty()) {
            "\n\nSender gagal: " + failed.take(3).joinToString(" | ") { "${it.accountUser}: ${it.message}" }
        } else ""

        return FixOutcome(
            true, "Pesan berhasil dikirim",
            "Target: $number\nSender OK: ${success.joinToString(", ") { it.accountUser }}\n" +
                "Subjek: ${template.subject}\nSukses: ${success.size}/${results.size} sender, " +
                "$totalSent email terkirim.$failPreview"
        )
    }
}
