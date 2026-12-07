package it.androcalcio.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Lingua dell'app (07/12, richiesta di Marco): italiano (predefinita) e inglese.
 * La scelta si fa al primo avvio, resta salvata e si cambia sempre in Opzioni.
 * I testi passano da ui/components/Tr.kt (wrapper di Text) e da Traduzioni.
 */
object Lingua {
    var inglese by mutableStateOf(false); private set
    /** false finché l'utente non ha scelto la lingua la prima volta. */
    var scelta by mutableStateOf(true); private set

    fun carica(ctx: Context) {
        val p = ctx.getSharedPreferences("androcalcio", 0)
        inglese = p.getString("lingua", "it") == "en"
        scelta = p.getBoolean("lingua_scelta", false)
    }

    fun imposta(ctx: Context, en: Boolean) {
        ctx.getSharedPreferences("androcalcio", 0).edit().putString("lingua", if (en) "en" else "it").putBoolean("lingua_scelta", true).apply()
        inglese = en; scelta = true
    }
}
