package com.fixmerah.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Penyimpanan lokal berbasis file JSON di penyimpanan privat aplikasi
 * (context.filesDir -> database -> file *.json) — setara dengan folder `database/` pada
 * bot Telegram aslinya, tapi semuanya tinggal di HP, tidak perlu server.
 *
 * Semua operasi baca/tulis disinkronkan sederhana lewat [lock] karena volume
 * data sangat kecil dan akses hanya dari satu proses (aplikasi itu sendiri).
 */
class Store(context: Context) {

    private val dbDir: File = File(context.filesDir, "database").apply { mkdirs() }
    private val lock = Any()

    private fun fileFor(name: String) = File(dbDir, name)

    private fun readText(name: String): String? = synchronized(lock) {
        val f = fileFor(name)
        if (!f.exists()) return null
        return try {
            f.readText()
        } catch (e: Exception) {
            null
        }
    }

    private fun writeText(name: String, content: String) = synchronized(lock) {
        try {
            fileFor(name).writeText(content)
        } catch (e: Exception) {
            // Penyimpanan gagal (mis. kartu memori penuh); diabaikan dengan aman,
            // pemanggil akan melihat datanya tidak berubah saat dibaca ulang.
        }
    }

    // ===================== GMAIL ACCOUNTS =====================

    fun getGmailAccounts(): List<GmailAccount> {
        val text = readText(FILE_GMAIL) ?: return emptyList()
        return try {
            val arr = JSONArray(text)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GmailAccount(
                    id = o.optInt("id"),
                    user = o.optString("user"),
                    pass = o.optString("pass"),
                    active = o.optBoolean("active", true),
                    usedCount = o.optInt("usedCount", 0),
                    lastUsedAt = if (o.isNull("lastUsedAt")) null else o.optLong("lastUsedAt"),
                    connected = o.optBoolean("connected", true),
                    connectionInfo = o.optString("connectionInfo", "")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveGmailAccounts(accounts: List<GmailAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            val o = JSONObject()
            o.put("id", acc.id)
            o.put("user", acc.user)
            o.put("pass", acc.pass)
            o.put("active", acc.active)
            o.put("usedCount", acc.usedCount)
            o.put("lastUsedAt", acc.lastUsedAt ?: JSONObject.NULL)
            o.put("connected", acc.connected)
            o.put("connectionInfo", acc.connectionInfo)
            arr.put(o)
        }
        writeText(FILE_GMAIL, arr.toString(2))
    }

    fun addGmailAccount(account: GmailAccount) {
        val list = getGmailAccounts().toMutableList()
        list.add(account)
        saveGmailAccounts(list)
    }

    fun deleteGmailAccount(id: Int) {
        saveGmailAccounts(getGmailAccounts().filterNot { it.id == id })
    }

    fun nextGmailId(): Int = (getGmailAccounts().maxOfOrNull { it.id } ?: 0) + 1

    /** Sender yang aktif & terhubung (dipakai saat memilih pengirim acak). */
    fun getActiveSenders(): List<GmailAccount> =
        getGmailAccounts().filter { it.active && it.connected }

    /** Tambah statistik pemakaian untuk sender yang berhasil mengirim. */
    fun incrementSenderUsage(usedIds: Set<Int>, timestamp: Long) {
        if (usedIds.isEmpty()) return
        val updated = getGmailAccounts().map { acc ->
            if (acc.id in usedIds) {
                acc.copy(usedCount = acc.usedCount + 1, lastUsedAt = timestamp)
            } else acc
        }
        saveGmailAccounts(updated)
    }

    // ===================== RECEIVERS =====================

    fun getReceivers(): List<Receiver> {
        val text = readText(FILE_RECEIVERS) ?: return emptyList()
        return try {
            val arr = JSONArray(text)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val email = o.optString("email").trim()
                if (email.isEmpty()) null else Receiver(id = o.optString("id"), email = email)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveReceivers(receivers: List<Receiver>) {
        val arr = JSONArray()
        receivers.forEach { r ->
            val o = JSONObject()
            o.put("id", r.id)
            o.put("email", r.email)
            arr.put(o)
        }
        writeText(FILE_RECEIVERS, arr.toString(2))
    }

    fun addReceiver(receiver: Receiver) {
        val list = getReceivers().toMutableList()
        list.add(receiver)
        saveReceivers(list)
    }

    fun deleteReceiver(id: String) {
        saveReceivers(getReceivers().filterNot { it.id.equals(id, ignoreCase = true) })
    }

    // ===================== MESSAGE TEMPLATES (MT) =====================

    fun getTemplates(): List<MessageTemplate> {
        val text = readText(FILE_TEMPLATES) ?: return emptyList()
        return try {
            val arr = JSONArray(text)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val subject = o.optString("subject").trim()
                val body = o.optString("body").trim()
                if (subject.isEmpty() || body.isEmpty()) null
                else MessageTemplate(id = o.optInt("id"), subject = subject, body = body)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveTemplates(templates: List<MessageTemplate>) {
        val arr = JSONArray()
        templates.forEach { t ->
            val o = JSONObject()
            o.put("id", t.id)
            o.put("subject", t.subject)
            o.put("body", t.body)
            arr.put(o)
        }
        writeText(FILE_TEMPLATES, arr.toString(2))
    }

    fun addTemplate(template: MessageTemplate) {
        val list = getTemplates().toMutableList()
        list.add(template)
        saveTemplates(list)
    }

    fun deleteTemplate(id: Int) {
        saveTemplates(getTemplates().filterNot { it.id == id })
    }

    fun nextTemplateId(): Int = (getTemplates().maxOfOrNull { it.id } ?: 0) + 1

    // ===================== HISTORY =====================

    fun getHistory(): List<HistoryEntry> {
        val text = readText(FILE_HISTORY) ?: return emptyList()
        return try {
            val arr = JSONArray(text)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                HistoryEntry(
                    id = o.optInt("id"),
                    timestamp = o.optString("timestamp"),
                    number = o.optString("number"),
                    senderUsed = o.optString("senderUsed"),
                    success = o.optBoolean("success"),
                    detail = o.optString("detail")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun appendHistory(entry: HistoryEntry) {
        val list = getHistory().toMutableList()
        list.add(0, entry) // terbaru di atas
        // Simpan maksimal 200 entri terakhir agar file tidak membengkak.
        val trimmed = if (list.size > 200) list.subList(0, 200) else list
        val arr = JSONArray()
        trimmed.forEach { h ->
            val o = JSONObject()
            o.put("id", h.id)
            o.put("timestamp", h.timestamp)
            o.put("number", h.number)
            o.put("senderUsed", h.senderUsed)
            o.put("success", h.success)
            o.put("detail", h.detail)
            arr.put(o)
        }
        writeText(FILE_HISTORY, arr.toString(2))
    }

    fun nextHistoryId(): Int = (getHistory().maxOfOrNull { it.id } ?: 0) + 1

    fun clearHistory() = writeText(FILE_HISTORY, JSONArray().toString())

    // ===================== SETTINGS =====================

    fun getSettings(): AppSettings {
        val text = readText(FILE_SETTINGS) ?: return AppSettings()
        return try {
            val o = JSONObject(text)
            AppSettings(gmailSenderLimit = o.optInt("gmailSenderLimit", 1).coerceAtLeast(1))
        } catch (e: Exception) {
            AppSettings()
        }
    }

    fun saveSettings(settings: AppSettings) {
        val o = JSONObject()
        o.put("gmailSenderLimit", settings.gmailSenderLimit)
        writeText(FILE_SETTINGS, o.toString(2))
    }

    companion object {
        private const val FILE_GMAIL = "gmail_accounts.json"
        private const val FILE_RECEIVERS = "receivers.json"
        private const val FILE_TEMPLATES = "mt_texts.json"
        private const val FILE_HISTORY = "history.json"
        private const val FILE_SETTINGS = "settings.json"
    }
}
