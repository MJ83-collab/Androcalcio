package it.androcalcio.data

import android.content.Context
import androidx.sqlite.db.SimpleSQLiteQuery
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Informazioni mostrate per uno slot; null nei campi se lo slot è vuoto. */
data class SlotInfo(
    val n: Int,
    val teamName: String? = null,
    val season: String? = null,
    val date: String? = null
) {
    val empty get() = teamName == null
}

/**
 * Salvataggi completi: ogni slot è una copia dell'intero database
 * (squadre, rose, calendario, risultati, marcatori, staff, vivaio, scouting, infortuni)
 * più un file con stagione e squadra scelta.
 */
object SaveSlots {
    const val COUNT = 3
    /** Autosalvataggio: uno slot in più, riscritto dall'app ogni poche partite. */
    const val AUTO = 4
    /** Copia fatta una volta sola prima di portare le abilita' sulla scala nuova (27/12). */
    const val PRIMA = 5
    const val DB_NAME = "androcalcio.db"

    // Scelte della carriera che vivono nelle preferenze del telefono, non nel database: viaggiano con lo slot.
    private val PREF_INT = listOf("modulo", "mentalita", "pressing", "linea", "ampiezza", "fasce", "schema_piazzati",
        "allen_focus", "allen_int", "cambio_pronto", "cambio_cond", "assicurazione")
    private val PREF_LONG = listOf("ins_pending")
    private val PREF_BOOL = listOf("trappola", "rivendita_on", "rate_mercato")
    private val PREF_TESTO = listOf("coach_nome", "coach_cognome", "piano_tattico", "stile_preferito", "piazzati_personali", "posizioni_fase")

    private fun leggiScelte(ctx: Context): JSONObject {
        val p = ctx.getSharedPreferences("androcalcio", 0)
        val j = JSONObject()
        PREF_INT.forEach { if (p.contains(it)) j.put(it, p.getInt(it, 0)) }
        PREF_LONG.forEach { if (p.contains(it)) j.put(it, p.getLong(it, 0L)) }
        PREF_BOOL.forEach { if (p.contains(it)) j.put(it, p.getBoolean(it, false)) }
        PREF_TESTO.forEach { k -> p.getString(k, null)?.let { j.put(k, it) } }
        return j
    }

    private fun dir(ctx: Context) = File(ctx.filesDir, "salvataggi").apply { mkdirs() }
    private fun dbFile(ctx: Context, n: Int) = File(dir(ctx), "slot$n.db")
    private fun metaFile(ctx: Context, n: Int) = File(dir(ctx), "slot$n.json")

    fun list(ctx: Context): List<SlotInfo> = ((1..AUTO) + (if (dbFile(ctx, PRIMA).exists()) listOf(PRIMA) else emptyList())).map { n ->
        val m = metaFile(ctx, n)
        if (!m.exists() || !dbFile(ctx, n).exists()) SlotInfo(n) else try {
            val j = JSONObject(m.readText())
            SlotInfo(n, j.getString("team"), j.getString("season"), j.getString("date"))
        } catch (e: Exception) { SlotInfo(n) }
    }

    /** Copia il database nello slot (prima svuota il WAL, così il file è completo). */
    fun save(ctx: Context, db: AndrocalcioDatabase, n: Int, teamId: Long, teamName: String, year: Int, season: String) {
        db.query(SimpleSQLiteQuery("PRAGMA wal_checkpoint(TRUNCATE)")).use { it.moveToFirst() }
        val tmp = File(dir(ctx), "slot$n.tmp")
        ctx.getDatabasePath(DB_NAME).copyTo(tmp, overwrite = true)
        tmp.renameTo(dbFile(ctx, n).also { it.delete() })
        metaFile(ctx, n).writeText(
            JSONObject().put("teamId", teamId).put("team", teamName)
                .put("year", year).put("season", season)
                .put("scelte", leggiScelte(ctx))
                .put("date", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY).format(Date()))
                .toString()
        )
    }

    /** Scrive lo slot in un file zip (database + dati). Restituisce false se lo slot è vuoto. */
    fun esporta(ctx: Context, n: Int, out: java.io.OutputStream): Boolean {
        val db = dbFile(ctx, n); val meta = metaFile(ctx, n)
        if (!db.exists() || !meta.exists()) return false
        java.util.zip.ZipOutputStream(out.buffered()).use { z ->
            z.putNextEntry(java.util.zip.ZipEntry("slot.db")); db.inputStream().use { it.copyTo(z) }; z.closeEntry()
            z.putNextEntry(java.util.zip.ZipEntry("slot.json")); z.write(meta.readBytes()); z.closeEntry()
        }
        return true
    }

    /** Legge un file zip esportato e lo mette nello slot indicato. Restituisce false se il file non è valido. */
    fun importa(ctx: Context, n: Int, input: java.io.InputStream, versioneDb: Int): Boolean {
        var db: ByteArray? = null; var meta: ByteArray? = null
        java.util.zip.ZipInputStream(input.buffered()).use { z ->
            var e = z.nextEntry
            while (e != null) {
                when (e.name) { "slot.db" -> db = z.readBytes(); "slot.json" -> meta = z.readBytes() }
                e = z.nextEntry
            }
        }
        val d = db ?: return false; val m = meta ?: return false
        // Controlli minimi: intestazione SQLite e meta con i campi attesi
        if (d.size < 16 || String(d, 0, 15, Charsets.US_ASCII) != "SQLite format 3") return false
        // La versione dello schema (user_version, byte 60-63) deve essere quella dell'app: altrimenti il database non si apre
        if (d.size < 64 || java.nio.ByteBuffer.wrap(d, 60, 4).int != versioneDb) return false
        try { JSONObject(String(m)).also { it.getString("team"); it.getString("season"); it.getInt("year"); it.getLong("teamId") } } catch (e: Exception) { return false }
        dbFile(ctx, n).writeBytes(d)
        metaFile(ctx, n).writeBytes(m)
        return true
    }

    fun delete(ctx: Context, n: Int) {
        dbFile(ctx, n).delete()
        metaFile(ctx, n).delete()
    }

    /**
     * Carica lo slot: sostituisce il file del database e ripristina stagione e squadra.
     * Dopo questa chiamata l'app va riavviata. Restituisce false se lo slot è vuoto.
     */
    fun load(ctx: Context, n: Int): Boolean {
        val src = dbFile(ctx, n)
        val meta = metaFile(ctx, n)
        if (!src.exists() || !meta.exists()) return false
        val j = JSONObject(meta.readText())
        // Copia accanto e poi rinomina: il database aperto non viene toccato fino al riavvio
        val target = ctx.getDatabasePath(DB_NAME)
        val tmp = File(target.path + ".load")
        src.copyTo(tmp, overwrite = true)
        File(target.path + "-wal").delete()
        File(target.path + "-shm").delete()
        if (!tmp.renameTo(target)) return false
        val e = ctx.getSharedPreferences("androcalcio", 0).edit()
            .putInt("season_year", j.getInt("year"))
            .putLong("team_id", j.getLong("teamId"))
            .putBoolean("partita_iniziata", true)
        // Gli slot salvati con versioni vecchie non hanno le scelte: restano quelle del telefono
        j.optJSONObject("scelte")?.let { s ->
            (PREF_INT + PREF_LONG + PREF_BOOL + PREF_TESTO).forEach { e.remove(it) }
            PREF_INT.forEach { if (s.has(it)) e.putInt(it, s.getInt(it)) }
            PREF_LONG.forEach { if (s.has(it)) e.putLong(it, s.getLong(it)) }
            PREF_BOOL.forEach { if (s.has(it)) e.putBoolean(it, s.getBoolean(it)) }
            PREF_TESTO.forEach { if (s.has(it)) e.putString(it, s.getString(it)) }
        }
        e.commit()
        return true
    }
}
