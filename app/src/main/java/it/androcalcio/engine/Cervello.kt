package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Il "cervello" dei giocatori in campo: parte dai posti del modulo e decide cosa fa ognuno.
 * Solo movimento (2D, 3D e replay): i risultati delle partite li decide sempre il motore.
 *
 * Indici: 0..10 = squadra di casa (porta a x = 0, attacca verso destra), 11..21 = ospiti (porta a x = 1).
 * Ogni squadra ha il portiere al primo posto. Coordinate 0..1 come nel campo disegnato.
 *
 * Con la palla: lo smarcamento degli attaccanti (spazi liberi, scatti dietro la difesa senza andare in fuorigioco),
 * terzini che si sovrappongono, centrocampisti che offrono l'appoggio al portatore.
 * Senza palla: il più vicino pressa, un altro lo copre, gli altri marcano l'avversario più vicino stando tra lui
 * e la propria porta; i difensori tengono la linea; il portiere si mette tra la palla e la porta.
 */
object Cervello {
    const val POR = 0; const val DIF = 1; const val CEN = 2; const val ATT = 3

    /** Reparto di ogni posto di una squadra dal modulo: [righe] = giocatori per linea, dalla difesa all'attacco. */
    fun reparti(righe: List<Int>): IntArray {
        val out = IntArray(11)
        var i = 1
        righe.forEachIndexed { li, n ->
            val rep = when {
                li == 0 -> DIF
                li == righe.size - 1 && righe.size > 1 -> ATT
                else -> CEN
            }
            repeat(n) { if (i < 11) out[i++] = rep }
        }
        return out
    }

    private fun lim(v: Float) = v.coerceIn(0.03f, 0.97f)

    /**
     * Indicazioni tattiche di una squadra, tutte da -1 a +1 (0 = normale):
     * [pressing] (basso/alto), [linea] difensiva (bassa/alta), [ampiezza] (stretta/larga), [mentalita] (difensiva/offensiva).
     */
    data class Tattica(val pressing: Float = 0f, val linea: Float = 0f, val ampiezza: Float = 0f, val mentalita: Float = 0f) {
        companion object {
            val NORMALE = Tattica()
            fun di(p: Pressing, l: DefLine, a: Ampiezza, m: Mentality) = Tattica(
                when (p) { Pressing.BASSO -> -1f; Pressing.MEDIO -> 0f; Pressing.ALTO -> 1f },
                when (l) { DefLine.BASSA -> -1f; DefLine.MEDIA -> 0f; DefLine.ALTA -> 1f },
                when (a) { Ampiezza.STRETTA -> -1f; Ampiezza.NORMALE -> 0f; Ampiezza.LARGA -> 1f },
                when (m) { Mentality.DIFENSIVA -> -1f; Mentality.EQUILIBRATA -> 0f; else -> 1f })
        }
    }

    /**
     * Rifinisce i bersagli di 22 giocatori ([x], [y], modificati sul posto).
     * [pallaX], [pallaY]: palla. [spinta]: +1 la casa attacca, -1 attaccano gli ospiti, 0 gioco fermo.
     * [reparto]: reparto di ognuno (0 portiere, 1 difesa, 2 centrocampo, 3 attacco).
     * [pressione]: 0..1, intensità del pressing (0,5 = normale).
     */
    fun applica(x: FloatArray, y: FloatArray, reparto: IntArray, pallaX: Float, pallaY: Float,
                spinta: Float, pressione: Float = 0.5f,
                tatCasa: Tattica = Tattica.NORMALE, tatOspiti: Tattica = Tattica.NORMALE) {
        if (x.size < 22 || y.size < 22 || reparto.size < 22) return
        val base = x.copyOf() to y.copyOf()
        for (casa in booleanArrayOf(true, false)) {
            val da = if (casa) 0 else 11
            val avv = if (casa) 11 else 0
            val segno = if (casa) 1f else -1f
            val att = max(segno * spinta, 0f)
            val dif = max(-segno * spinta, 0f)
            val tat = if (casa) tatCasa else tatOspiti
            val pres = (pressione + 0.4f * tat.pressing).coerceIn(0f, 1f)
            // fuorigioco: gli attaccanti non vanno oltre l'ultimo difensore avversario (portiere escluso)
            var ultimo = if (casa) 0f else 1f
            for (k in 1..10) { val j = avv + k; ultimo = if (casa) max(ultimo, base.first[j]) else min(ultimo, base.first[j]) }
            // chi ha la palla tra i miei
            var portatore = -1; var dMin = 9f
            for (k in 1..10) { val j = da + k; val d = hypot(x[j] - pallaX, (y[j] - pallaY) * 0.7f); if (d < dMin) { dMin = d; portatore = j } }

            if (att >= 0.3f) {
                for (k in 1..10) {
                    val j = da + k
                    // ampiezza: larga = esterni sulle fasce, stretta = gioco centrale
                    if (reparto[j] != POR) y[j] = lim(0.5f + (y[j] - 0.5f) * (1f + 0.22f * tat.ampiezza * att))
                    // la squadra accompagna l'azione: difensori centrali fino a metà campo, centrocampo più su se offensivi
                    if (reparto[j] == DIF && abs(y[j] - 0.5f) <= 0.28f) x[j] = lim(x[j] + segno * (0.05f + 0.03f * tat.linea) * att)
                    if (reparto[j] == CEN) x[j] = lim(x[j] + segno * 0.035f * (1f + tat.mentalita) * att)
                }
                for (k in 1..10) {
                    val j = da + k
                    if (j == portatore) continue
                    when (reparto[j]) {
                        ATT -> {
                            // spazio libero: ci si allontana dal difensore avversario più vicino
                            var dd = 9f; var yd = 0.5f
                            for (m in 1..10) { val o = avv + m; if (reparto[o] != DIF) continue
                                val d = hypot(base.first[o] - x[j], base.second[o] - y[j]); if (d < dd) { dd = d; yd = base.second[o] } }
                            if (dd < 0.18f) y[j] = lim(y[j] + (if (y[j] >= yd) 1f else -1f) * 0.05f * att)
                            // scatto in profondità, fermandosi sulla linea del fuorigioco
                            val nx = x[j] + segno * 0.05f * att
                            x[j] = if (casa) min(nx, ultimo - 0.006f) else max(nx, ultimo + 0.006f)
                        }
                        DIF -> {
                            // il terzino (largo) si sovrappone: sale lungo la fascia
                            if (abs(y[j] - 0.5f) > 0.28f) x[j] = lim(x[j] + segno * 0.07f * att)
                        }
                        CEN -> {
                            // offre l'appoggio al portatore: si avvicina a lui, un po' di lato
                            val lato = if (y[j] >= pallaY) 1f else -1f
                            val tx = pallaX + segno * 0.04f; val ty = lim(pallaY + lato * 0.11f)
                            x[j] += (tx - x[j]) * 0.30f * att; y[j] += (ty - y[j]) * 0.30f * att
                        }
                        else -> {}
                    }
                }
            }

            if (dif >= 0.3f) {
                // pressing: il più vicino alla palla va sul portatore, il secondo lo copre
                val ordine = (1..10).map { da + it }.sortedBy { hypot(x[it] - pallaX, (y[it] - pallaY) * 0.7f) }
                val corsa = 0.55f + 0.4f * pres   // pressing alto: si va dritti sul portatore; basso: si accorcia soltanto
                ordine.take(1).forEach { j -> x[j] += (pallaX - x[j]) * corsa; y[j] += (pallaY - y[j]) * corsa }
                val coprono = if (pres >= 0.45f) 2 else 1
                if (coprono == 2) ordine.drop(1).take(1).forEach { j -> x[j] += (pallaX - x[j]) * 0.40f; y[j] += (pallaY - y[j]) * 0.40f }
                val usati = ordine.take(coprono).toMutableSet()
                // marcatura: ognuno prende l'attaccante avversario libero più vicino e si mette tra lui e la porta
                val scelti = HashSet<Int>()
                for (j in (1..10).map { da + it }.filter { it !in usati && reparto[it] != ATT }
                    .sortedBy { reparto[it] }) {
                    var best = -1; var bd = if (reparto[j] == DIF) 0.20f else 0.17f
                    for (m in 1..10) { val o = avv + m; if (o in scelti) continue
                        val d = hypot(base.first[o] - x[j], (base.second[o] - y[j]) * 0.8f)
                        if (d < bd) { bd = d; best = o } }
                    if (best >= 0) {
                        scelti.add(best)
                        val tx = base.first[best] - segno * 0.035f       // dal lato della propria porta
                        val ty = base.second[best]
                        x[j] += (tx - x[j]) * 0.55f * (0.5f + dif / 2); y[j] += (ty - y[j]) * 0.55f * (0.5f + dif / 2)
                    }
                }
                // la linea difensiva si allinea (fuorigioco) e gli attaccanti si fermano a metà campo
                val dd = (1..10).map { da + it }.filter { reparto[it] == DIF }
                if (dd.size >= 2) {
                    // linea alta: la difesa sale (più fuorigioco, più spazio dietro); bassa: resta vicino all'area
                    val media = dd.map { x[it] }.average().toFloat() + segno * 0.045f * tat.linea * dif
                    dd.forEach { x[it] = lim(x[it] + (media - x[it]) * 0.75f) }
                }
                // tutto il blocco sale col pressing alto e si abbassa col pressing basso o la mentalità difensiva
                val blocco = segno * 0.03f * (tat.pressing + 0.5f * tat.mentalita) * dif
                for (k in 1..10) x[da + k] = lim(x[da + k] + blocco)
                // senza palla la squadra si stringe in larghezza (meno con l'ampiezza larga)
                val stringi = (0.18f - 0.06f * tat.ampiezza) * dif
                for (k in 1..10) { val j = da + k; if (reparto[j] != ATT) y[j] += (0.5f + (pallaY - 0.5f) * 0.4f - y[j]) * stringi }
                // gli attaccanti restano alti, pronti al contropiede
                for (k in 1..10) { val j = da + k
                    if (reparto[j] == ATT) x[j] += ((0.5f - segno * 0.04f) - x[j]) * 0.35f * dif }
            }

            // portiere: tra la palla e il centro della porta, esce a coprire lo spazio se la palla è lontana
            val g = da
            val golX = if (casa) 0f else 1f
            val distPorta = abs(pallaX - golX)
            val avanza = if (distPorta > 0.55f) 0.11f else if (distPorta > 0.30f) 0.07f else 0.045f
            x[g] = lim(golX + (if (casa) 1f else -1f) * avanza + (pallaX - golX) * 0.04f)
            // 25/12 sera: sulla linea fra palla e centro della porta, mai fuori dallo specchio (prima si allontanava fino a 9 metri e poi volava da un palo all'altro)
            val fuori = abs(x[g] - golX)
            y[g] = (0.5f + (pallaY - 0.5f) * (fuori / distPorta.coerceAtLeast(fuori + 0.02f))).coerceIn(0.462f, 0.538f)
        }
        scosta(x, y)
    }

    /** Nessuno sopra un altro: i giocatori troppo vicini si scostano un poco (anche dopo Comportamenti). */
    fun scosta(x: FloatArray, y: FloatArray) {
        if (x.size < 22 || y.size < 22) return
        repeat(2) {
            for (a in 0 until 22) for (b in a + 1 until 22) {
                val dx = x[b] - x[a]; val dy = y[b] - y[a]
                val d = hypot(dx, dy * 0.7f)
                if (d < 0.022f) {
                    val s = (0.022f - d) / 2f
                    val ux = if (d < 1e-4f) 1f else dx / d; val uy = if (d < 1e-4f) 0f else dy / d
                    x[a] -= ux * s; x[b] += ux * s; y[a] -= uy * s * 0.7f; y[b] += uy * s * 0.7f
                }
            }
        }
        for (i in 0 until 22) { x[i] = lim(x[i]); y[i] = lim(y[i]) }
    }
}
