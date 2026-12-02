package it.androcalcio.engine

/**
 * Istruzioni in più per i giocatori (lavoro 9, passo 5, decisione 118): marcatura a uomo e posizione libera.
 * Le istruzioni base (tira di più, sortite, pressing...) sono già nel [PianoTattico] (`IstrGiocatore`).
 * Dati in `stato`, una chiave per squadra `istruzioni_<id>`, nessun database. Testo: `M:marcatore>marcato,...|L:id=dy/dx,...`.
 * Effetti in partita: piccoli, al massimo [MAX_EFFETTO] (5%) in totale.
 */
object Istruzioni {
    const val MAX_EFFETTO = 0.05
    const val MAX_MARCATORI = 2
    const val DY_MAX = 2     // passi avanti (+) o indietro (-)
    const val DX_MAX = 1     // passi a destra (+) o sinistra (-)

    /** [marca]: id del tuo giocatore → id dell'avversario che segue. [libera]: id → (dy, dx) rispetto alla posizione del modulo. */
    data class Dati(val marca: Map<Long, Long> = emptyMap(), val libera: Map<Long, Pair<Int, Int>> = emptyMap()) {
        val vuoto get() = marca.isEmpty() && libera.isEmpty()
        fun haIstruzioni(id: Long) = id in marca || id in libera
    }

    fun chiave(teamId: Long) = "istruzioni_$teamId"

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
        d.copy(marca = d.marca.filterKeys { it in rosa }, libera = d.libera.filterKeys { it in rosa })

    fun codifica(d: Dati): String =
        "M:" + d.marca.entries.joinToString(",") { "${it.key}>${it.value}" } +
            "|L:" + d.libera.entries.joinToString(",") { "${it.key}=${it.value.first}/${it.value.second}" }

    fun decodifica(t: String?): Dati {
        if (t.isNullOrBlank()) return Dati()
        var marca = emptyMap<Long, Long>(); var libera = emptyMap<Long, Pair<Int, Int>>()
        t.split('|').forEach { parte ->
            when {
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
        return Dati(marca, libera)
    }
}
