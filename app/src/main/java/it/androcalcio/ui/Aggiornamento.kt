package it.androcalcio.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import it.androcalcio.engine.Aggiornamento
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.theme.AC
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Rete e installazione dell'aggiornamento (le regole stanno in `engine/Aggiornamento.kt`). */
object Aggiorna {
    fun versioneAttuale(c: Context): String =
        try { c.packageManager.getPackageInfo(c.packageName, 0).versionName.orEmpty() } catch (_: Exception) { "" }

    private fun apri(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000; conn.readTimeout = 15000; conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "Androcalcio")
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        return conn
    }

    /** Ultima release pubblicata; null se non c'è rete o la risposta non è valida. */
    suspend fun ultima(): Aggiornamento.Release? = withContext(Dispatchers.IO) {
        try {
            val conn = apri(Aggiornamento.API)
            if (conn.responseCode != 200) null else Aggiornamento.daJson(conn.inputStream.bufferedReader().use { it.readText() })
        } catch (_: Exception) { null }
    }

    /** Scarica l'APK nella cache (togliendo i vecchi); [progresso] riceve 0..100. Null se qualcosa va storto. */
    suspend fun scarica(c: Context, r: Aggiornamento.Release, progresso: (Int) -> Unit): File? = withContext(Dispatchers.IO) {
        try {
            val dir = File(c.cacheDir, "aggiornamenti").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val f = File(dir, "Androcalcio-${r.versione}.apk")
            val conn = apri(r.url)
            if (conn.responseCode != 200) return@withContext null
            val tot = conn.contentLengthLong
            conn.inputStream.use { ins ->
                f.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024); var letti = 0L; var ultimo = -1
                    while (true) {
                        val n = ins.read(buf); if (n < 0) break
                        out.write(buf, 0, n); letti += n
                        if (tot > 0) { val p = (letti * 100 / tot).toInt(); if (p != ultimo) { ultimo = p; progresso(p) } }
                    }
                }
            }
            if (f.length() > 0) f else null
        } catch (_: Exception) { null }
    }

    /** Apre l'installazione di Android. Falso se serve prima il permesso "installa app sconosciute" (si apre la sua pagina). */
    fun installa(c: Context, f: File): Boolean {
        if (!c.packageManager.canRequestPackageInstalls()) {
            c.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${c.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return false
        }
        val uri = FileProvider.getUriForFile(c, "${c.packageName}.files", f)
        c.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }
}

private sealed interface Fase {
    object Inattivo : Fase
    object Controllo : Fase
    object Aggiornata : Fase
    data class Nuova(val r: Aggiornamento.Release) : Fase
    data class Scarico(val r: Aggiornamento.Release, val pct: Int) : Fase
    data class Pronto(val r: Aggiornamento.Release, val file: File) : Fase
    data class Errore(val msg: String) : Fase
}

/** Controllo e aggiornamento con un clic: "Aggiorna" scarica l'APK e apre l'installazione di Android. */
private class Agg(val c: Context) {
    var fase: Fase by mutableStateOf(Fase.Inattivo)
    val attuale = Aggiorna.versioneAttuale(c)

    suspend fun controlla(silenzioso: Boolean) {
        fase = Fase.Controllo
        val r = Aggiorna.ultima()
        fase = when {
            r == null -> if (silenzioso) Fase.Inattivo else Fase.Errore("Controllo non riuscito: manca la connessione o non c'è ancora nessuna versione pubblicata.")
            Aggiornamento.piuNuova(r.versione, attuale) -> Fase.Nuova(r)
            else -> if (silenzioso) Fase.Inattivo else Fase.Aggiornata
        }
    }

    suspend fun aggiorna(r: Aggiornamento.Release) {
        fase = Fase.Scarico(r, 0)
        val f = Aggiorna.scarica(c, r) { p -> fase = Fase.Scarico(r, p) }
        fase = if (f == null) Fase.Errore("Download non riuscito. Riprova più tardi.") else Fase.Pronto(r, f)
        if (f != null) Aggiorna.installa(c, f)
    }
}

/** Sezione di Opzioni: numero di versione, controllo manuale e pulsante Aggiorna. */
@Composable
fun AggiornamentoSezione() {
    val c = LocalContext.current
    val agg = remember { Agg(c) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Versione ${agg.attuale}", color = AC.Text, fontSize = 14.sp)
        when (val f = agg.fase) {
            is Fase.Inattivo, is Fase.Aggiornata, is Fase.Errore ->
                PcAction(onClick = {
                    scope.launch {
                        agg.controlla(false)
                        (agg.fase as? Fase.Nuova)?.let { n -> agg.aggiorna(n.r) }   // c'è una versione nuova: scarica e apre l'installazione
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("⬇ Scarica l'ultima versione di Androcalcio", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
            is Fase.Controllo -> Text("Controllo in corso…", color = AC.TextDim, fontSize = 12.sp)
            is Fase.Nuova -> {
                Text("Nuova versione ${f.r.versione} disponibile.", color = AC.Text, fontSize = 13.sp)
                if (f.r.note.isNotBlank()) Text(f.r.note.take(500), color = AC.TextDim, fontSize = 11.sp)
                PcChip(true, { scope.launch { agg.aggiorna(f.r) } }, { Text("Aggiorna ora") })
            }
            is Fase.Scarico -> Text("Scarico la versione ${f.r.versione}… ${f.pct}%", color = AC.TextDim, fontSize = 12.sp)
            is Fase.Pronto -> {
                Text("Versione ${f.r.versione} scaricata.", color = AC.Text, fontSize = 13.sp)
                PcChip(true, { Aggiorna.installa(c, f.file) }, { Text("Installa") })
            }
        }
        when (val f = agg.fase) {
            is Fase.Aggiornata -> Text("Hai già l'ultima versione.", color = AC.TextDim, fontSize = 12.sp)
            is Fase.Errore -> Text(f.msg, color = AC.TextDim, fontSize = 12.sp)
            else -> Unit
        }
    }
}

/** Controllo all'avvio (al massimo ogni 12 ore, senza rumore se non c'è rete): se c'è una versione nuova compare una finestra con Aggiorna. */
@Composable
fun AggiornamentoAvvio() {
    val c = LocalContext.current
    val agg = remember { Agg(c) }
    val scope = rememberCoroutineScope()
    var nascosta by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val prefs = c.getSharedPreferences("aggiornamento", Context.MODE_PRIVATE)
        val ora = System.currentTimeMillis()
        if (ora - prefs.getLong("ultimo", 0L) < 12 * 3600_000L) return@LaunchedEffect
        prefs.edit().putLong("ultimo", ora).apply()
        agg.controlla(true)
    }
    val f = agg.fase
    if (nascosta || f !is Fase.Nuova && f !is Fase.Scarico && f !is Fase.Pronto) return
    AlertDialog(
        onDismissRequest = { if (f !is Fase.Scarico) nascosta = true },
        title = { Text("Aggiornamento disponibile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (f) {
                    is Fase.Nuova -> { Text("Versione ${f.r.versione} (hai la ${agg.attuale})."); if (f.r.note.isNotBlank()) Text(f.r.note.take(400), fontSize = 12.sp) }
                    is Fase.Scarico -> Text("Scarico la versione ${f.r.versione}… ${f.pct}%")
                    is Fase.Pronto -> Text("Versione ${f.r.versione} scaricata. Tocca Installa.")
                    else -> Unit
                }
            }
        },
        confirmButton = {
            when (f) {
                is Fase.Nuova -> TextButton(onClick = { scope.launch { agg.aggiorna(f.r) } }) { Text("Aggiorna ora") }
                is Fase.Pronto -> TextButton(onClick = { Aggiorna.installa(c, f.file) }) { Text("Installa") }
                else -> Unit
            }
        },
        dismissButton = { if (f !is Fase.Scarico) TextButton(onClick = { nascosta = true }) { Text("Dopo") } }
    )
}
