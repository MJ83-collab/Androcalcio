package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Assetto delle due squadre (26/12 sera, segnalato da Marco con le foto): ultimo controllo sui posti dei 22, dopo [Cervello],
 * [Interpretazione] e [Comportamenti]. Prima le correzioni di linea bassa, marcatura, fuga all'indietro e difensore distratto
 * si sommavano: la difesa finiva sulla linea di fondo, il modulo non si riconosceva piu' e il fuorigioco non aveva senso.
 *
 * - La linea difensiva sta a una distanza vera dalla propria porta, che dipende da dov'e' la palla: circa 16-20 metri con la palla
 *   sulla propria trequarti, 30-35 con la palla a centrocampo. Scende nell'area piccola solo se la palla e' li'.
 * - Chi non e' nell'azione tiene il posto del suo modulo: reparti staccati e giocatori larghi quanto serve.
 * - Gli attaccanti di chi ha la palla restano in linea con la difesa vera, non oltre.
 *
 * Solo movimento: i risultati non cambiano. Indici e coordinate come in [Cervello].
 */
object Assetto {
    /** Distanza (0..1) della linea difensiva dalla propria porta. [palla] = distanza della palla dalla propria porta. */
    fun linea(palla: Float, attacca: Boolean, t: Cervello.Tattica = Cervello.Tattica.NORMALE): Float {
        val b = palla.coerceIn(0f, 1f)
        val tattica = 0.032f * t.linea + 0.012f * t.pressing + 0.008f * t.mentalita
        return if (attacca) (0.13f + 0.45f * b + tattica).coerceIn(0.13f, 0.54f)
        else (0.055f + 0.50f * b + tattica * (b / 0.2f).coerceAtMost(1f)).coerceIn(0.065f, 0.46f)
    }

    /** Profondità del blocco, dalla difesa all'attacco. */
    private const val BLOCCO_DIFESA = 0.30f

    fun applica(x: FloatArray, y: FloatArray, reparto: IntArray, casa: List<Pair<Float, Float>>, ospiti: List<Pair<Float, Float>>,
                pallaX: Float, pallaY: Float, spinta: Float, tatCasa: Cervello.Tattica = Cervello.Tattica.NORMALE,
                tatOspiti: Cervello.Tattica = Cervello.Tattica.NORMALE, ricevente: Int = -1) {
        if (x.size < 22 || y.size < 22 || reparto.size < 22 || casa.size < 11 || ospiti.size < 11) return
        for (c in booleanArrayOf(true, false)) {
            val da = if (c) 0 else 11; val t = if (c) tatCasa else tatOspiti; val posti = if (c) casa else ospiti
            fun prof(v: Float) = if (c) v else 1f - v
            val b = prof(pallaX)
            val mia = (if (c) 1f else -1f) * spinta
            val k = ((mia + 1f) / 2f).coerceIn(0f, 1f)                                  // 0 = difende, 1 = attacca
            val l = linea(b, false, t) * (1f - k) + linea(b, true, t) * k
            // chi va sulla palla: il piu' vicino e' libero, il secondo quasi
            val vicini = (1..10).map { da + it }.sortedBy { hypot((x[it] - pallaX) * 1.5f, y[it] - pallaY) }
            val forza = 1f - k
            for (i in 1..10) {
                val j = da + i; val (fx, fy) = posti[i]
                val d = prof(x[j])
                val libero = when (j) { vicini[0] -> 0f; vicini[1] -> 0.45f; else -> 1f }
                val vicinanza = (hypot((x[j] - pallaX) * 1.5f, y[j] - pallaY) / 0.16f).coerceIn(0.35f, 1f)
                val peso = libero * vicinanza
                if (forza > 0.05f) {
                    val riga = ((fx - 0.18f) / 0.28f).coerceIn(0f, 1f)
                    val ix = l + BLOCCO_DIFESA * riga * (0.75f + 0.25f * min(1f, b / 0.4f))
                    val largo = 0.80f + 0.10f * t.ampiezza
                    val iy = 0.5f + (fy - 0.5f) * largo * 1.12f + (pallaY - 0.5f) * 0.26f
                    val kx = when (reparto[j]) { Cervello.DIF -> 0.85f; Cervello.CEN -> 0.70f; else -> 0.50f } * peso * forza
                    var nd = d + (ix - d) * kx
                    y[j] += (iy - y[j]) * 0.70f * peso * forza
                    if (reparto[j] == Cervello.DIF && libero == 1f) nd = nd.coerceIn(l - 0.028f, l + 0.045f)
                    x[j] = prof(nd)
                }
                // mai schiacciati sulla linea di fondo, neanche chi rincorre: solo se la palla e' davvero li'
                val minimo = if (j == vicini[0]) min(b - 0.004f, l - 0.03f) else l - (if (reparto[j] == Cervello.DIF) 0.05f else 0.02f)
                if (prof(x[j]) < minimo) x[j] = prof(max(minimo, 0.045f))
                y[j] = y[j].coerceIn(0.04f, 0.96f)
            }
        }
        // attaccanti di chi ha la palla: in linea con la difesa di adesso (se il passaggio e' partito possono scattare)
        for (c in booleanArrayOf(true, false)) {
            if ((if (c) 1f else -1f) * spinta < 0.3f) continue
            val da = if (c) 0 else 11
            if (ricevente in da..da + 10) continue
            val lim = Arbitri.linea((if (c) 11..21 else 0..10).map { x[it] }, pallaX, c)
            for (i in 1..10) { val j = da + i; if (reparto[j] != Cervello.DIF) x[j] = if (c) min(x[j], lim - 0.006f) else max(x[j], lim + 0.006f) }
        }
        separa(x, y)
    }

    /** I compagni non si coprono: a meno di 5 metri si scostano di lato, cosi' la linea resta dritta. */
    private fun separa(x: FloatArray, y: FloatArray) {
        repeat(3) {
            for (da in intArrayOf(0, 11)) for (a in da + 1..da + 10) for (b in a + 1..da + 10) {
                if (abs(x[a] - x[b]) > 0.045f) continue
                val dy = y[b] - y[a]; val manca = 0.075f - abs(dy)
                if (manca > 0f) { val s = manca / 2f * (if (dy >= 0f) 1f else -1f); y[a] = (y[a] - s).coerceIn(0.04f, 0.96f); y[b] = (y[b] + s).coerceIn(0.04f, 0.96f) }
            }
        }
    }

    /**
     * Chi e' in fuorigioco adesso fra gli attaccanti [x] (il portiere e' il primo e non conta): oltre la palla, oltre il penultimo
     * avversario e nella meta' campo avversaria. [destra] = attaccano verso destra.
     */
    fun inFuorigioco(x: List<Float>, linea: Float, destra: Boolean): List<Int> =
        x.indices.drop(1).filter { if (destra) x[it] > linea + TOLLERANZA && x[it] > 0.5f else x[it] < linea - TOLLERANZA && x[it] < 0.5f }

    /** Mezzo metro: sotto, sul disegno, sono in linea. */
    const val TOLLERANZA = 0.005f
}
