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
     * Rifinisce i bersagli di 22 giocatori ([x], [y], modificati sul posto).
     * [pallaX], [pallaY]: palla. [spinta]: +1 la casa attacca, -1 attaccano gli ospiti, 0 gioco fermo.
     * [reparto]: reparto di ognuno (0 portiere, 1 difesa, 2 centrocampo, 3 attacco).
     * [pressione]: 0..1, intensità del pressing (0,5 = normale).
     */
    fun applica(x: FloatArray, y: FloatArray, reparto: IntArray, pallaX: Float, pallaY: Float,
                spinta: Float, pressione: Float = 0.5f) {
        if (x.size < 22 || y.size < 22 || reparto.size < 22) return
        val base = x.copyOf() to y.copyOf()
        for (casa in booleanArrayOf(true, false)) {
            val da = if (casa) 0 else 11
            val avv = if (casa) 11 else 0
            val segno = if (casa) 1f else -1f
            val att = max(segno * spinta, 0f)
            val dif = max(-segno * spinta, 0f)
            // fuorigioco: gli attaccanti non vanno oltre l'ultimo difensore avversario (portiere escluso)
            var ultimo = if (casa) 0f else 1f
            for (k in 1..10) { val j = avv + k; ultimo = if (casa) max(ultimo, base.first[j]) else min(ultimo, base.first[j]) }
            // chi ha la palla tra i miei
            var portatore = -1; var dMin = 9f
            for (k in 1..10) { val j = da + k; val d = hypot(x[j] - pallaX, (y[j] - pallaY) * 0.7f); if (d < dMin) { dMin = d; portatore = j } }

            if (att >= 0.3f) {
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
                ordine.take(1).forEach { j -> x[j] += (pallaX - x[j]) * 0.85f; y[j] += (pallaY - y[j]) * 0.85f }
                val coprono = if (pressione >= 0.45f) 2 else 1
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
                    val media = dd.map { x[it] }.average().toFloat()
                    dd.forEach { x[it] += (media - x[it]) * 0.75f }
                }
            }

            // portiere: tra la palla e il centro della porta, esce a coprire lo spazio se la palla è lontana
            val g = da
            val golX = if (casa) 0f else 1f
            val distPorta = abs(pallaX - golX)
            val avanza = if (distPorta > 0.55f) 0.11f else if (distPorta > 0.30f) 0.07f else 0.045f
            x[g] = lim(golX + (if (casa) 1f else -1f) * avanza + (pallaX - golX) * 0.04f)
            y[g] = (0.5f + (pallaY - 0.5f) * (if (distPorta < 0.22f) 0.38f else 0.22f)).coerceIn(0.36f, 0.64f)
        }
        // nessuno sopra un altro: i giocatori troppo vicini si scostano un poco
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
