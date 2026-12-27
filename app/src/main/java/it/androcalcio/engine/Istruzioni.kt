package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Istruzioni in più per i giocatori (lavoro 9, passo 5, decisione 118): marcatura a uomo e posizione libera.
 * Le istruzioni base (tira di più, sortite, pressing...) sono già nel [PianoTattico] (`IstrGiocatore`).
 * Dati in `stato`, una chiave per squadra `istruzioni_<id>`, nessun database. Testo: `M:marcatore>marcato,...|L:id=dy/dx,...`.
 * Effetti in partita: piccoli, al massimo [MAX_EFFETTO] (5%) in totale.
 */
object Istruzioni {
    const val MAX_EFFETTO = 0.05
    const val MAX_MARCATORI = 2
    const val DY_MAX = 8     // passi avanti (+) o indietro (-): da 0,08 di campo l'uno, quindi in qualunque punto (Marco 09/12)
    const val DX_MAX = 6     // passi a destra (+) o sinistra (-): da 0,12 di campo l'uno
    /** Passi mostrati nella griglia di scelta rapida della scheda del giocatore (il trascinamento sul campo va oltre). */
    const val DY_GRIGLIA = 2
    const val DX_GRIGLIA = 1

    /** [marca]: id del tuo giocatore → id dell'avversario che segue. [libera]: id → (dy, dx) rispetto alla posizione del modulo. */
    /** [posti]: id → posto del modulo (0..10) scelto da te con scambi e sostituzioni. */
    data class Dati(val marca: Map<Long, Long> = emptyMap(), val libera: Map<Long, Pair<Int, Int>> = emptyMap(),
                    val posti: Map<Long, Int> = emptyMap()) {
        val vuoto get() = marca.isEmpty() && libera.isEmpty()
        fun haIstruzioni(id: Long) = id in marca || id in libera
    }

    fun chiave(teamId: Long) = "istruzioni_$teamId"

    /** Riduzione massima dell'attacco avversario per ogni marcatore (marcatore e marcato al massimo). */
    const val MARCA_MAX = 0.02
    /** Attacco che perde chi marca (per marcatore). */
    const val MARCA_COSTO = 0.006
    /** Attacco guadagnato e difesa persa per ogni passo in avanti (al contrario indietro). */
    const val PASSO = 0.01

    /** Moltiplicatori in partita: [attacco] e [difesa] della squadra, [attaccoAvversario] tolto dalla marcatura. */
    data class Effetto(val attacco: Double = 1.0, val difesa: Double = 1.0, val attaccoAvversario: Double = 1.0)

    /**
     * Effetto delle istruzioni con gli undici in campo ([mio], [avv]): conta solo chi gioca (marcatore e marcato in campo).
     * La marcatura è più forte se il marcatore ha entrate (en) e aggressività (ag) alte e se il marcato è forte.
     * Ogni valore resta entro ±[MAX_EFFETTO].
     */
    fun effetto(d: Dati, mio: List<Player>, avv: List<Player>): Effetto {
        if (d.vuoto) return Effetto()
        val miei = mio.associateBy { it.id }; val loro = avv.associateBy { it.id }
        var atk = 0.0; var def = 0.0; var contro = 0.0
        d.marca.forEach { (m, x) ->
            val pm = miei[m] ?: return@forEach; val px = loro[x] ?: return@forEach
            val forza = (0.4 + 0.3 * Scala.piena(pm.en) / 99.0 + 0.15 * Scala.piena(pm.ag) / 99.0 + 0.15 * Scala.piena(px.overall) / 99.0).coerceIn(0.0, 1.0)
            contro -= MARCA_MAX * forza; atk -= MARCA_COSTO
        }
        d.libera.forEach { (id, pos) ->
            val p = miei[id] ?: return@forEach
            if (p.role == "P") return@forEach
            atk += PASSO * pos.first; def -= PASSO * pos.first
        }
        return Effetto(tetto(atk), tetto(def), tetto(contro))
    }

    /** Attacco finale di una squadra: il suo effetto per la marcatura dell'altra, sempre entro ±[MAX_EFFETTO]. */
    fun attacco(mio: Effetto, suo: Effetto): Double = (mio.attacco * suo.attaccoAvversario).coerceIn(1 - MAX_EFFETTO, 1 + MAX_EFFETTO)

    private fun tetto(v: Double) = 1.0 + v.coerceIn(-MAX_EFFETTO, MAX_EFFETTO)

    /** Marcatore su un avversario (null = toglie). Al massimo [MAX_MARCATORI] marcatori: oltre, la richiesta non ha effetto. */
    fun conMarcatura(d: Dati, marcatore: Long, avversario: Long?): Dati {
        if (avversario == null) return d.copy(marca = d.marca - marcatore)
        if (marcatore !in d.marca && d.marca.size >= MAX_MARCATORI) return d
        return d.copy(marca = d.marca + (marcatore to avversario))
    }

    /** Posizione libera: (0,0) toglie lo spostamento; i valori restano nei limiti. */
    fun conLibera(d: Dati, id: Long, dy: Int, dx: Int): Dati {
        val y = dy.coerceIn(-DY_MAX, DY_MAX); val x = dx.coerceIn(-DX_MAX, DX_MAX)
        return d.copy(libera = if (y == 0 && x == 0) d.libera - id else d.libera + (id to (y to x)))
    }

    /** Toglie le istruzioni di chi non è più in rosa. */
    fun pulisci(d: Dati, rosa: Set<Long>): Dati =
        d.copy(marca = d.marca.filterKeys { it in rosa }, libera = d.libera.filterKeys { it in rosa }, posti = d.posti.filterKeys { it in rosa })

    private fun <V> Map<Long, V>.scambiate(a: Long, b: Long): Map<Long, V> =
        entries.associate { (k, v) -> (if (k == a) b else if (k == b) a else k) to v }

    /**
     * Fissa i posti nell'ordine [undici] e scambia [a] con [b]: marcatura, posizione libera e posto seguono il posto in campo,
     * non il giocatore. Vale sia per uno scambio tra titolari sia per un cambio dalla panchina ([b] fuori dagli undici).
     */
    fun scambia(d: Dati, undici: List<Long>, a: Long, b: Long): Dati {
        val posti = undici.withIndex().associate { it.value to it.index }
        return Dati(d.marca.scambiate(a, b), d.libera.scambiate(a, b), posti.scambiate(a, b))
    }

    fun codifica(d: Dati): String =
        "M:" + d.marca.entries.joinToString(",") { "${it.key}>${it.value}" } +
            "|L:" + d.libera.entries.joinToString(",") { "${it.key}=${it.value.first}/${it.value.second}" } +
            "|P:" + d.posti.entries.joinToString(",") { "${it.key}=${it.value}" }

    fun decodifica(t: String?): Dati {
        if (t.isNullOrBlank()) return Dati()
        var marca = emptyMap<Long, Long>(); var libera = emptyMap<Long, Pair<Int, Int>>()
        var posti = emptyMap<Long, Int>()
        t.split('|').forEach { parte ->
            when {
                parte.startsWith("P:") -> posti = parte.drop(2).split(',').mapNotNull { v ->
                    val c = v.split('='); val id = c.getOrNull(0)?.toLongOrNull(); val i = c.getOrNull(1)?.toIntOrNull()
                    if (id != null && i != null) id to i else null
                }.toMap()
                parte.startsWith("M:") -> marca = parte.drop(2).split(',').mapNotNull { v ->
                    val c = v.split('>'); val a = c.getOrNull(0)?.toLongOrNull(); val b = c.getOrNull(1)?.toLongOrNull()
                    if (a != null && b != null) a to b else null
                }.take(MAX_MARCATORI).toMap()
                parte.startsWith("L:") -> libera = parte.drop(2).split(',').mapNotNull { v ->
                    val c = v.split('=', '/'); val id = c.getOrNull(0)?.toLongOrNull()
                    val y = c.getOrNull(1)?.toIntOrNull(); val x = c.getOrNull(2)?.toIntOrNull()
                    if (id != null && y != null && x != null) id to (y.coerceIn(-DY_MAX, DY_MAX) to x.coerceIn(-DX_MAX, DX_MAX)) else null
                }.toMap()
            }
        }
        return Dati(marca, libera, posti)
    }
}
