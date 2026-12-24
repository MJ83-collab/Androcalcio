package it.androcalcio.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Vista della partita dal vivo (lavoro 7): 2D o falso 3D. Si può cambiare anche durante la partita e si ricorda. */
object Vista3D {
    var attiva by mutableStateOf(false)
        private set

    fun carica(ctx: Context) { attiva = ctx.getSharedPreferences("androcalcio", 0).getBoolean("vista_3d", false) }

    fun imposta(ctx: Context, v: Boolean) {
        attiva = v
        ctx.getSharedPreferences("androcalcio", 0).edit().putBoolean("vista_3d", v).apply()
    }
}

/** Qualità grafica del 3D (0 bassa, 1 media, 2 alta): sul telefono lento si toglie il superfluo. Si ricorda. */
object Grafica {
    var livello by mutableStateOf(2)
        private set
    fun carica(ctx: Context) { livello = ctx.getSharedPreferences("androcalcio", 0).getInt("grafica", 2).coerceIn(0, 2) }
    fun imposta(ctx: Context, v: Int) {
        livello = v.coerceIn(0, 2)
        ctx.getSharedPreferences("androcalcio", 0).edit().putInt("grafica", livello).apply()
    }
}

/**
 * Telecamere della partita 3D (miglioria 11, 07/12): ISS (di lato, vicina, come SNES), TV (di lato, larga, come in
 * televisione), Alta (dall'alto, si vede mezzo campo), Dietro (alle spalle di chi attacca), Vicina (primo piano).
 * Rigori e punizioni usano sempre la telecamera bassa dei piazzati. Si cambia col tasto 🎥 e si ricorda.
 */
object Telecamera {
    enum class Tipo(val nome: String) { ISS("ISS"), TV("TV"), ALTA("Alta"), DIETRO("Dietro"), VICINA("Vicina") }
    var tipo by mutableStateOf(Tipo.ISS)
        private set
    fun carica(ctx: Context) {
        tipo = Tipo.values().getOrNull(ctx.getSharedPreferences("androcalcio", 0).getInt("telecamera", 0)) ?: Tipo.ISS
    }
    fun prossima(ctx: Context) {
        tipo = Tipo.values()[(tipo.ordinal + 1) % Tipo.values().size]
        ctx.getSharedPreferences("androcalcio", 0).edit().putInt("telecamera", tipo.ordinal).apply()
    }
}

/**
 * Stile grafico della partita 3D (Marco, 23/12): retroHD (pixel) oppure 83Kfake (3D moderno). Si ricorda.
 * [guasto] = perché il motore moderno non va su questo telefono: finché l'app resta aperta si gioca in retroHD.
 */
object StilePartita {
    var moderno by mutableStateOf(true)      // 24/12: 83Kfake è lo stile di partenza; chi ha scelto in Opzioni tiene la sua scelta
        private set
    var guasto by mutableStateOf<String?>(null)
    /** Ultima velocità misurata in partita: immagini al secondo e righe dell'immagine. */
    var misura by mutableStateOf("")
        private set
    val in83K get() = moderno && guasto == null
    /** Campi 83Kfake a schermo che stanno ancora caricando: finché ce n'è uno, la partita dal vivo aspetta. */
    var inPreparazione by mutableStateOf(0)
    /** Scene a tutto schermo sopra la partita (ingresso, foto): il campo sotto aspetta e lascia a loro il motore. */
    var scenaSopra by mutableStateOf(0)
    val prepara get() = inPreparazione > 0

    fun carica(ctx: Context) {
        val p = ctx.getSharedPreferences("androcalcio", 0)
        moderno = p.getBoolean("stile_83k", true); misura = p.getString("k83_misura", "").orEmpty()
    }
    fun imposta(ctx: Context, v: Boolean) {
        moderno = v; guasto = null
        ctx.getSharedPreferences("androcalcio", 0).edit().putBoolean("stile_83k", v).apply()
    }
    fun segna(ctx: Context, fps: Int, righe: Int) {
        val m = "$fps fps, ${righe}p"
        if (m != misura) { misura = m; ctx.getSharedPreferences("androcalcio", 0).edit().putString("k83_misura", m).apply() }
    }
}

/**
 * Effetti speciali della partita 3D e Modalità Testoni (Marco, 24/12): solo da vedere, il risultato non cambia mai. Si ricordano.
 * I Testoni accendono anche gli effetti: senza, metà delle stranezze non si vedrebbe.
 */
object EffettiScelti {
    var attivi by mutableStateOf(true)
        private set
    var testoni by mutableStateOf(false)
        private set
    fun carica(ctx: Context) { val p = ctx.getSharedPreferences("androcalcio", 0); attivi = p.getBoolean("effetti_speciali", true); testoni = p.getBoolean("testoni", false) }
    fun impostaEffetti(ctx: Context, v: Boolean) { attivi = v; if (!v) testoni = false; salva(ctx) }
    fun impostaTestoni(ctx: Context, v: Boolean) { testoni = v; if (v) attivi = true; salva(ctx) }
    private fun salva(ctx: Context) = ctx.getSharedPreferences("androcalcio", 0).edit().putBoolean("effetti_speciali", attivi).putBoolean("testoni", testoni).apply()
}

/** Disegno vero delle maglie in campo (editor e divisa della tua squadra), per squadra: lo usano i due stili 3D. */
object MaglieInCampo {
    var kit: Map<Long, it.androcalcio.engine.Maglie.Kit> = emptyMap()
}
