package it.androcalcio.engine

import kotlin.random.Random

/**
 * Esultanze dopo un gol: dove corrono i compagni del marcatore. Solo posizioni (coordinate 0..1 del campo, la squadra di
 * casa attacca verso destra): il campo 2D e il falso 3D le usano allo stesso modo. Il portiere non partecipa.
 */
object Esultanza {
    /** Punto del campo (0..1). */
    data class Pt(val x: Float, val y: Float)

    enum class Tipo(val nome: String) {
        ABBRACCIO("Abbraccio di gruppo"),
        BANDIERINA("Corsa alla bandierina"),
        PANCHINA("Tutti verso la panchina"),
        SCIVOLATA("Scivolata sul prato"),
        TRENINO("Trenino a centrocampo"),
        CURVA("Sotto la curva")
    }

    const val DURATA_MS = 4500

    /** Esultanza in corso: [id] cambia a ogni gol, così il campo la riparte da capo. */
    data class Attiva(val id: Int, val tipo: Tipo, val casa: Boolean, val marcatoreId: Long)

    fun scegli(rng: Random): Tipo = Tipo.values()[rng.nextInt(Tipo.values().size)]

    private fun dentro(o: Pt) = Pt(o.x.coerceIn(0.03f, 0.97f), o.y.coerceIn(0.05f, 0.95f))

    /**
     * Bersagli per i giocatori di movimento di una squadra. [pos]: indice del giocatore (come nel campo) → posizione attuale,
     * portiere escluso. [marcatore]: indice del marcatore (deve stare in [pos]; altrimenti il più avanzato).
     */
    fun bersagli(tipo: Tipo, casa: Boolean, marcatore: Int, pos: Map<Int, Pt>): Map<Int, Pt> {
        if (pos.isEmpty()) return emptyMap()
        val m = if (marcatore in pos) marcatore else pos.entries.maxByOrNull { if (casa) it.value.x else -it.value.x }!!.key
        val pm = pos.getValue(m)
        val altri = pos.keys.filter { it != m }.sorted()
        val lato = if (pm.y < 0.5f) -1f else 1f           // lato del campo più vicino al marcatore
        val avanti = if (casa) 1f else -1f
        val r = HashMap<Int, Pt>()
        when (tipo) {
            Tipo.ABBRACCIO -> {
                r[m] = pm
                altri.forEachIndexed { k, i ->
                    val a = 2 * Math.PI * k / altri.size
                    r[i] = dentro(Pt(pm.x + (0.045f * Math.cos(a)).toFloat(), pm.y + (0.07f * Math.sin(a)).toFloat()))
                }
            }
            Tipo.BANDIERINA -> {
                val angolo = Pt(if (casa) 0.96f else 0.04f, if (lato < 0) 0.07f else 0.93f)
                r[m] = angolo
                altri.forEachIndexed { k, i ->
                    val t = (k + 1) / (altri.size + 1f)
                    r[i] = dentro(Pt(angolo.x - avanti * 0.05f * (1 + k % 3) , angolo.y - lato * 0.06f * (1 + k / 3) + 0.0f * t))
                }
            }
            Tipo.PANCHINA -> {
                r[m] = dentro(Pt(0.5f, 0.93f))
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(0.5f + (k - altri.size / 2f) * 0.06f, 0.86f - 0.03f * (k % 2))) }
            }
            Tipo.SCIVOLATA -> {
                r[m] = dentro(Pt(pm.x - avanti * 0.04f, if (lato < 0) 0.07f else 0.93f))
                altri.forEachIndexed { k, i ->
                    val p = pos.getValue(i)
                    r[i] = dentro(Pt(pm.x - avanti * (0.10f + 0.03f * (k % 4)), p.y + (0.5f - p.y) * 0.1f))
                }
            }
            Tipo.TRENINO -> {
                r[m] = Pt(0.5f, 0.5f)
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(0.5f - avanti * 0.035f * (k + 1), 0.5f + 0.02f * (if (k % 2 == 0) 1 else -1))) }
            }
            Tipo.CURVA -> {
                val fondo = if (casa) 0.94f else 0.06f
                r[m] = dentro(Pt(fondo, 0.5f))
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(fondo - avanti * 0.04f * (k % 2), 0.5f + (k - altri.size / 2f) * 0.055f)) }
            }
        }
        return r
    }
}
