package it.androcalcio.engine

import kotlin.math.hypot

/**
 * Modulo automatico come Football Manager (Marco 07/12): quando trascini un giocatore in un'altra zona del campo,
 * il modulo si ricalcola da dove stanno i 10 giocatori di movimento (es. un centrocampista portato dietro la punta
 * trasforma il 4-4-2 in 4-4-1-1 / 4-2-3-1). Coordinate come Formation.coords(): profondità 0,18..0,46, larghezza 0..1.
 */
object ModuloAuto {
    /** Costo di accoppiamento tra i giocatori e i posti di un modulo (la profondità conta più della larghezza). */
    fun costo(gioc: List<Pair<Float, Float>>, f: Formation): Float {
        val posti = f.coords().drop(1).toMutableList()
        val coppie = ArrayList<Triple<Int, Int, Float>>()
        gioc.forEachIndexed { i, g -> posti.forEachIndexed { j, p -> coppie += Triple(i, j, hypot((g.first - p.first) * 3f, g.second - p.second)) } }
        coppie.sortBy { it.third }
        val usatiG = HashSet<Int>(); val usatiP = HashSet<Int>()
        var tot = 0f
        for ((i, j, d) in coppie) if (i !in usatiG && j !in usatiP) { usatiG += i; usatiP += j; tot += d }
        // Quanti giocatori stanno su ogni linea del modulo (la linea più vicina in profondità): ogni differenza pesa molto
        val n = f.lines.size
        val prof = List(n) { li -> 0.18f + 0.28f * (if (n == 1) 0f else li.toFloat() / (n - 1)) }
        val conta = IntArray(n)
        gioc.forEach { g -> conta[prof.indices.minByOrNull { kotlin.math.abs(prof[it] - g.first) } ?: 0]++ }
        val diff = f.lines.indices.sumOf { kotlin.math.abs(conta[it] - f.lines[it]) }
        return diff * 1f + tot * 0.5f
    }

    /** Il modulo che rispecchia meglio le posizioni; resta quello attuale se il nuovo non è chiaramente migliore. */
    fun riconosci(gioc: List<Pair<Float, Float>>, attuale: Formation): Formation {
        val migliore = Formation.values().minByOrNull { costo(gioc, it) } ?: return attuale
        return if (migliore != attuale && costo(gioc, migliore) < costo(gioc, attuale) * 0.85f) migliore else attuale
    }

    /** Dalla posizione sul campo della tattica (yf: 0 in alto = attacco) alla profondità del modulo. */
    fun profondita(yf: Float): Float = 0.05f + (0.88f - yf) / 0.74f * 0.41f
}
