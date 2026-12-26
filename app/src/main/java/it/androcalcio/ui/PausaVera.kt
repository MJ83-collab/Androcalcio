package it.androcalcio.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Pausa vera della partita (26/12, Marco: "se metto pausa i giocatori si muovono lo stesso"): giocatori, palla, pubblico e telecamere fermi.
 * Prima si fermava solo l'orologio. Da fermi non si disegna niente: la batteria riposa.
 * La accende solo [LiveMatchScreen]; replay, esultanze e scene prima della partita non la usano.
 */
object PausaVera {
    var ferma by mutableStateOf(false)

    /** Aspetta che la partita riparta; se non è in pausa torna subito. */
    suspend fun attendi() { if (ferma) snapshotFlow { ferma }.first { !it } }

    /** Attesa che non conta il tempo passato in pausa. */
    suspend fun aspetta(ms: Long) { var resta = ms; while (resta > 0) { attendi(); val q = minOf(resta, 50L); delay(q); resta -= q } }

    /** Aspetta [quando], al massimo [ms] millisecondi di gioco (la pausa non conta). Vero se è successo. */
    suspend fun finche(ms: Long, quando: () -> Boolean): Boolean {
        var resta = ms
        while (!quando()) { if (resta <= 0) return false; attendi(); delay(16); resta -= 16 }
        return true
    }
}

/** Fotogrammi utili: sugli schermi a 120 Hz se ne salta uno su due (26/12). Il movimento segue il tempo vero, quindi non cambia. */
internal const val PASSO_NS = 10_500_000L

internal fun Context.attivitaVera(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

/** Durante la partita lo schermo lavora a 60 Hz: immagini regolari e meno batteria. Uscendo torna come prima. */
@Composable
internal fun Schermo60() {
    val att = LocalContext.current.attivitaVera()
    DisposableEffect(att) {
        val prima = att?.window?.attributes?.preferredRefreshRate ?: 0f
        att?.window?.let { w -> w.attributes = w.attributes.apply { preferredRefreshRate = 60f } }
        onDispose { att?.window?.let { w -> w.attributes = w.attributes.apply { preferredRefreshRate = prima } } }
    }
}
