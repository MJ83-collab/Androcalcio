package it.androcalcio.engine

import kotlin.math.abs

/**
 * Arbitro e guardalinee (07/12, Marco: "vedo poco arbitro e guardalinee"). Sistema diagonale come nella realtà:
 * l'arbitro sta dietro e di lato all'azione, a 8-12 metri dalla palla, sempre dentro l'inquadratura vicina di ISS;
 * ogni guardalinee copre una metà campo sulla sua linea laterale e resta in linea con il penultimo difensore
 * (o con la palla, se è più avanti). Solo posizioni e gesti: nessun effetto sui risultati.
 * Coordinate del campo 0..1 (x verso la porta di destra, y dall'alto in basso).
 */
object Arbitri {
    /** Gesto dell'arbitro: fischio col braccio alzato, cartellino giallo o rosso alzato, al monitor del VAR. */
    enum class Gesto { NESSUNO, FISCHIO, GIALLO, ROSSO, VAR, PUNIZIONE }

    /** Dal testo del gioco fermo (sim.fermo) al gesto dell'arbitro. */
    fun gesto(fermo: String?): Gesto = when {
        fermo == null -> Gesto.NESSUNO
        fermo.startsWith("VAR") -> Gesto.VAR
        fermo.contains("ROSSO") -> Gesto.ROSSO
        fermo.contains("GIALLO") -> Gesto.GIALLO
        fermo == "FUORIGIOCO" || fermo == "PUNIZIONE" -> Gesto.PUNIZIONE
        else -> Gesto.FISCHIO
    }

    /**
     * Dove vuole stare l'arbitro: dietro la palla rispetto a chi attacca ([casaAttacca], null = nessuno) e spostato
     * verso il centro del campo, così vede l'azione di fianco senza stare in mezzo.
     */
    fun mira(bx: Float, by: Float, casaAttacca: Boolean?): Pair<Float, Float> {
        val dietro = when (casaAttacca) { true -> -0.075f; false -> 0.075f; null -> -0.04f }
        val lato = if (by > 0.5f) -0.085f else 0.085f
        return (bx + dietro).coerceIn(0.06f, 0.94f) to (by + lato).coerceIn(0.1f, 0.9f)
    }

    /** Un passo verso il punto [mira]: corre fino a ~7 m/s ([dt] in secondi, campo 105 m × 68 m). */
    fun segui(da: Pair<Float, Float>, mira: Pair<Float, Float>, dt: Float): Pair<Float, Float> {
        val mx = (mira.first - da.first) * Falso3D.LUNGHEZZA; val my = (mira.second - da.second) * Falso3D.LARGHEZZA
        val d = kotlin.math.hypot(mx, my)
        if (d < 0.05f) return da
        val passo = minOf(d, 7f * dt.coerceIn(0f, 0.1f) * (if (d > 6f) 1f else 0.5f + d / 12f))
        return (da.first + mx / d * passo / Falso3D.LUNGHEZZA) to (da.second + my / d * passo / Falso3D.LARGHEZZA)
    }

    /**
     * Linea del fuorigioco di una metà campo: x del penultimo difensore della squadra che difende quella porta,
     * o la palla se è più vicina alla porta. [destra] = metà di destra (la difende la squadra ospite).
     */
    fun linea(difensori: List<Float>, bx: Float, destra: Boolean): Float {
        val ord = if (destra) difensori.sortedDescending() else difensori.sorted()
        val penultimo = ord.getOrNull(1) ?: ord.firstOrNull() ?: if (destra) 0.75f else 0.25f
        val x = if (destra) maxOf(penultimo, bx) else minOf(penultimo, bx)
        return if (destra) x.coerceIn(0.5f, 0.99f) else x.coerceIn(0.01f, 0.5f)
    }

    /** Il guardalinee sta correndo (per la bandierina che oscilla) se la linea si è spostata di più di mezzo metro. */
    fun corre(prima: Float, ora: Float) = abs(ora - prima) * Falso3D.LUNGHEZZA > 0.5f
}
