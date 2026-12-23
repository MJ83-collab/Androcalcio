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
    enum class Gesto { NESSUNO, FISCHIO, GIALLO, ROSSO, VAR, PUNIZIONE, VANTAGGIO, CALMA }

    /** Corsa massima (m/s) secondo il fiato 1..3. */
    fun corsa(fiato: Int, contropiede: Boolean): Float = (if (contropiede) 8f else 7f) + (fiato - 2) * 1.1f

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

    /**
     * Arbitro in diagonale (pezzo 1, 08/12). I guardalinee stanno a y ≈ 1 nella metà destra e a y ≈ 0 nella sinistra,
     * quindi l'arbitro corre sulla diagonale da (0,15; 0,78) a (0,85; 0,22): l'azione resta tra lui e il guardalinee.
     * Sta a 15-20 m dalla palla, un po' dietro l'azione, e si sposta se è sulla linea di passaggio verso un
     * [compagni] del portatore. In [contropiede] resta quasi alla pari con la palla, verso l'area.
     */
    fun miraDiagonale(bx: Float, by: Float, casaAttacca: Boolean?, compagni: List<Pair<Float, Float>> = emptyList(),
                      contropiede: Boolean = false, fiato: Int = 2): Pair<Float, Float> {
        val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
        val dir = when (casaAttacca) { true -> 1f; false -> -1f; null -> 0f }
        val rx = (bx - dir * (if (contropiede) 0.04f else 0.10f)).coerceIn(0.12f, 0.88f)
        val diag = 0.78f - (rx - 0.15f) / 0.70f * 0.56f
        var px = rx; var py = diag + (by - diag) * 0.25f
        // distanza dalla palla tra 15 e 20 m
        var dx = (px - bx) * L; var dy = (py - by) * W
        var d = kotlin.math.hypot(dx, dy)
        if (d < 0.5f) { dx = -(if (dir == 0f) 1f else dir); dy = if (by > 0.5f) -1f else 1f; d = kotlin.math.hypot(dx, dy) }
        val voluta = d.coerceIn(15f, 20f) + (2 - fiato) * 3.5f      // chi ha poco fiato resta lontano dall'azione
        px = bx + dx / d * voluta / L; py = by + dy / d * voluta / W
        // fuori dalle linee di passaggio: almeno 4 m dal segmento palla-compagno
        for ((cx, cy) in compagni) {
            val ax = (cx - bx) * L; val ay = (cy - by) * W
            val qx = (px - bx) * L; val qy = (py - by) * W
            val l2 = ax * ax + ay * ay
            if (l2 < 1f) continue
            val t = ((qx * ax + qy * ay) / l2).coerceIn(0f, 1f)
            val ex = qx - ax * t; val ey = qy - ay * t
            val e = kotlin.math.hypot(ex, ey)
            if (e < 4f) {
                val (ux, uy) = if (e > 0.01f) (ex / e) to (ey / e) else (-ay / kotlin.math.sqrt(l2)) to (ax / kotlin.math.sqrt(l2))
                px += ux * (4f - e) / L; py += uy * (4f - e) / W
            }
        }
        return px.coerceIn(0.04f, 0.96f) to py.coerceIn(0.05f, 0.95f)
    }

    /** Il guardalinee corre di lato lungo la linea verso [linea] (x), al massimo a [vmax] m/s; [dt] in secondi. */
    fun corsaGuardalinee(da: Float, linea: Float, dt: Float, vmax: Float = 6.5f): Float {
        val d = (linea - da) * Falso3D.LUNGHEZZA
        val ad = abs(d)
        if (ad < 0.05f) return da
        val passo = minOf(ad, vmax * dt.coerceIn(0f, 0.1f) * (if (ad > 3f) 1f else 0.4f + ad / 5f))
        return da + (if (d > 0f) 1f else -1f) * passo / Falso3D.LUNGHEZZA
    }

    /** Un passo verso il punto [mira]: corre fino a [vmax] m/s, di solito ~7 ([dt] in secondi, campo 105 m × 68 m). */
    fun segui(da: Pair<Float, Float>, mira: Pair<Float, Float>, dt: Float, vmax: Float = 7f): Pair<Float, Float> {
        val mx = (mira.first - da.first) * Falso3D.LUNGHEZZA; val my = (mira.second - da.second) * Falso3D.LARGHEZZA
        val d = kotlin.math.hypot(mx, my)
        if (d < 0.05f) return da
        val passo = minOf(d, vmax * dt.coerceIn(0f, 0.1f) * (if (d > 6f) 1f else 0.5f + d / 12f))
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
