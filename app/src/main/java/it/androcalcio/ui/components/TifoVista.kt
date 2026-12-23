package it.androcalcio.ui.components

import androidx.compose.ui.graphics.Color
import it.androcalcio.engine.Tifo

/**
 * Pubblico vivo (motore, pezzo 3, 08/12): cosa fanno adesso la curva di casa e il settore ospiti.
 * La schermata della partita lo costruisce da engine/Tifo; il campo 2D e il 3D lo disegnano.
 * [inizioNs] = System.nanoTime() all'inizio del momento (stesso orologio dei fotogrammi).
 */
data class TifoVista(
    val casa: Tifo.Gesto, val ospiti: Tifo.Gesto,
    val inizioNs: Long, val durata: Float,
    /** Quota di tifosi di casa ancora sugli spalti (1 = stadio pieno). */
    val presenza: Float,
    val coloriCasa: Pair<Color, Color>, val coloriOspiti: Pair<Color, Color>,
    /** Fumogeni, bandieroni, coreografie e megaschermi (22/12); null = solo i tifosi. */
    val spettacolo: SpettacoloVista? = null
) {
    fun t(ns: Long): Float = ((ns - inizioNs) / 1_000_000_000f).coerceAtLeast(0f)

    fun gesto(ospite: Boolean): Tifo.Gesto = if (ospite) ospiti else casa

    /** Salto del tifoso (0..1) al posto [posto] (0..1 lungo lo stadio), con [seme] del posto. */
    fun salto(ospite: Boolean, posto: Float, seme: Int, ns: Long): Float {
        val g = gesto(ospite); val t = t(ns)
        if (g == Tifo.Gesto.OLA) return Tifo.onda(posto, t) * Tifo.intensita(t, durata) * 1.1f + Tifo.salto(Tifo.Gesto.NORMALE, t, durata, seme)
        return Tifo.salto(g, t, durata, seme)
    }

    /** Braccia alzate: per l'ola solo dove passa l'onda. */
    fun braccia(ospite: Boolean, posto: Float, ns: Long): Boolean {
        val g = gesto(ospite); val t = t(ns)
        if (Tifo.intensita(t, durata) <= 0f) return false
        return if (g == Tifo.Gesto.OLA) Tifo.onda(posto, t) > 0.4f else Tifo.braccia(g)
    }

    fun luce(ospite: Boolean, ns: Long): Float = Tifo.luce(gesto(ospite), t(ns), durata)

    /** Posto vuoto (gente che se ne va nel finale perso): [h] = numero fisso del posto. */
    fun vuoto(ospite: Boolean, h: Int): Boolean = !ospite && presenza < 1f && (h % 100) / 100f >= presenza

    /** Flash delle macchine fotografiche in questo fotogramma. */
    fun flash(ospite: Boolean, h: Int, fase: Int, ns: Long): Boolean {
        val g = gesto(ospite)
        val ogni = if (Tifo.intensita(t(ns), durata) > 0f) Tifo.flash(g) else 97
        return (h + fase) % ogni == 0
    }

    /** Colore della maglia/sciarpa: in curva i colori della squadra, mescolati a qualche colore neutro. */
    fun colore(ospite: Boolean, h: Int, neutri: List<Color>): Color {
        val (a, b) = if (ospite) coloriOspiti else coloriCasa
        return when (h % 5) { 0, 1 -> a; 2 -> b; else -> neutri[h % neutri.size] }
    }

    companion object {
        /** Settore ospiti in 2D e 3D: la parte dello stadio oltre questa x (metri dal centro, lato destro). */
        const val OSPITI_DA_METRI = 40f
        /** Settore ospiti nel 2D: gli ultimi posti a destra della tribuna in alto (quota della larghezza). */
        const val OSPITI_DA_2D = 0.84f
    }
}

private fun Color.scurisci(k: Float) = Color(red * k, green * k, blue * k, alpha)

/** Colore con la luce del settore (zitti o tesi = più scuro). */
internal fun Color.conLuce(k: Float): Color = if (k >= 0.999f) this else scurisci(k)
