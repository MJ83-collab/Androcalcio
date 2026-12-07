package it.androcalcio.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Registro dell'ultimo errore: se l'app si chiude per un errore, la causa viene scritta in un file;
 * alla riapertura compare una finestra con il testo e il pulsante "Copia", da mandare a chi sviluppa.
 */
object UltimoErrore {
    private const val FILE = "ultimo_errore.txt"

    private fun file(ctx: Context) = File(ctx.filesDir, FILE)

    fun salva(ctx: Context, e: Throwable) {
        try {
            val testo = buildString {
                append(java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.ITALY).format(java.util.Date()))
                append('\n')
                append(e.stackTraceToString().take(6000))
            }
            file(ctx).writeText(testo)
        } catch (_: Throwable) { }
    }

    /** Da chiamare all'avvio: registra gli errori che chiudono l'app, poi li lascia gestire come prima. */
    fun installa(ctx: Context) {
        val app = ctx.applicationContext
        val prima = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            salva(app, e)
            prima?.uncaughtException(t, e)
        }
    }

    fun leggi(ctx: Context): String? = file(ctx).takeIf { it.exists() }?.readText()

    fun cancella(ctx: Context) { file(ctx).delete() }
}

@Composable
fun UltimoErroreDialog() {
    val ctx = LocalContext.current
    var testo by remember { mutableStateOf(UltimoErrore.leggi(ctx)) }
    val t = testo ?: return
    AlertDialog(
        onDismissRequest = {},
        title = { Text("L'app si è chiusa per un errore") },
        text = {
            Text(
                "Tocca \"Copia\" e incolla il testo nella chat con Claude.\n\n$t",
                fontSize = 11.sp,
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Errore Androcalcio", t))
            }) { Text("Copia") }
        },
        dismissButton = {
            TextButton(onClick = { UltimoErrore.cancella(ctx); testo = null }) { Text("Chiudi") }
        }
    )
}
