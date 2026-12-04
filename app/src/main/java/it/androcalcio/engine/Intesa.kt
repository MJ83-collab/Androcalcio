package it.androcalcio.engine

/**
 * Intesa di coppia (stile FM27 "Partnership lines").
 * - Cresce di [PASSO] a ogni partita giocata insieme da due compagni vicini (stesso reparto o reparti confinanti).
 * - Cala di 1 ogni [GIORNI_CALO] giorni senza giocare insieme (calcolo "pigro": dalla data dell'ultima partita insieme).
 * - Valori 0..[MAX]; la coppia sparisce se uno dei due lascia la squadra o se l'intesa torna a 0.
 * Dati di una squadra in testo: `id1-id2=valore@giorno;...` (id1 < id2, giorno = epochDay dell'ultima partita insieme).
 */
object Intesa {
    const val PASSO = 5
    const val MAX = 100
    const val GIORNI_CALO = 30
    private val REPARTI = listOf("P", "D", "C", "A")

    data class Voce(val valore: Int, val giorno: Long)

    /** Chiave di `stato` con l'intesa di una squadra (una chiave per squadra: dati piccoli da leggere). */
    fun chiave(teamId: Long) = "intesa_$teamId"

    /** Import: nuovi id dei giocatori; le coppie con un id sconosciuto spariscono. */
    fun rimappa(m: Map<Pair<Long, Long>, Voce>, ids: Map<Long, Long>): Map<Pair<Long, Long>, Voce> {
        val out = LinkedHashMap<Pair<Long, Long>, Voce>()
        m.forEach { (k, v) ->
            val a = ids[k.first] ?: return@forEach; val b = ids[k.second] ?: return@forEach
            if (a != b) out[coppia(a, b)] = v
        }
        return out
    }

    /** Bonus massimo in partita (tutte le coppie di vicini a 100). */
    const val BONUS_MAX = 0.03

    /** Intesa di oggi di tutte le coppie salvate di una squadra. */
    fun valori(m: Map<Pair<Long, Long>, Voce>, oggi: Long): Map<Pair<Long, Long>, Int> = m.mapValues { valore(it.value, oggi) }

    /**
     * Moltiplicatore di squadra in partita: 1 + [BONUS_MAX] × media dell'intesa (0..100) delle coppie di vicini
     * dell'undici in campo [xi] = (id, reparto). Coppie senza dati = 0. Nessuna coppia di vicini = 1.0.
     */
    fun bonus(xi: List<Pair<Long, String>>, valori: Map<Pair<Long, Long>, Int>): Double {
        if (valori.isEmpty()) return 1.0
        val g = xi.distinctBy { it.first }
        var somma = 0; var n = 0
        for (i in g.indices) for (j in i + 1 until g.size) {
            if (!vicini(g[i].second, g[j].second)) continue
            somma += (valori[coppia(g[i].first, g[j].first)] ?: 0).coerceIn(0, MAX); n++
        }
        return if (n == 0) 1.0 else 1.0 + BONUS_MAX * somma / (n * MAX.toDouble())
    }

    /** Soglia sotto la quale non si disegna la linea. */
    const val SOGLIA_LINEA = 30

    /**
     * Linee da disegnare in Tattiche: ogni giocatore si collega ai [quanti] compagni vicini (di reparto) più prossimi
     * sul campo; restano le coppie con intesa almeno [SOGLIA_LINEA]. [punti] = (id, reparto, x, y).
     * Risultato: (id1, id2, intesa), id1 < id2, senza doppioni.
     */
    fun linee(punti: List<Punto>, valori: Map<Pair<Long, Long>, Int>, quanti: Int = 3): List<Triple<Long, Long, Int>> {
        val scelte = LinkedHashSet<Pair<Long, Long>>()
        punti.forEach { a ->
            punti.filter { b -> b.id != a.id && vicini(a.reparto, b.reparto) }
                .sortedBy { b -> (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) }
                .take(quanti).forEach { b -> scelte += coppia(a.id, b.id) }
        }
        return scelte.mapNotNull { k -> valori[k]?.takeIf { it >= SOGLIA_LINEA }?.let { Triple(k.first, k.second, it) } }
    }

    /** Come [linee], ma restano anche le coppie sotto soglia (valore 0 se mai giocato insieme): in Tattiche si vede dove manca l'intesa. */
    fun collegamenti(punti: List<Punto>, valori: Map<Pair<Long, Long>, Int>, quanti: Int = 3): List<Triple<Long, Long, Int>> {
        val scelte = LinkedHashSet<Pair<Long, Long>>()
        punti.forEach { a ->
            punti.filter { b -> b.id != a.id && vicini(a.reparto, b.reparto) }
                .sortedBy { b -> (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) }
                .take(quanti).forEach { b -> scelte += coppia(a.id, b.id) }
        }
        return scelte.map { k -> Triple(k.first, k.second, valori[k] ?: 0) }
    }

    data class Punto(val id: Long, val reparto: String, val x: Float, val y: Float)

    fun coppia(a: Long, b: Long): Pair<Long, Long> = if (a < b) a to b else b to a

    /** Vicini = stesso reparto o reparti confinanti (P-D, D-C, C-A). Reparto sconosciuto = mai vicino. */
    fun vicini(r1: String, r2: String): Boolean {
        val i = REPARTI.indexOf(r1); val j = REPARTI.indexOf(r2)
        return i >= 0 && j >= 0 && kotlin.math.abs(i - j) <= 1
    }

    /** Intesa di oggi: il valore salvato meno 1 per ogni [GIORNI_CALO] giorni passati dall'ultima partita insieme. */
    fun valore(v: Voce, oggi: Long): Int =
        (v.valore - ((oggi - v.giorno).coerceAtLeast(0) / GIORNI_CALO).toInt()).coerceIn(0, MAX)

    fun di(m: Map<Pair<Long, Long>, Voce>, a: Long, b: Long, oggi: Long): Int = m[coppia(a, b)]?.let { valore(it, oggi) } ?: 0

    /**
     * Dopo una partita: [giocatori] = (id, reparto) di chi è sceso in campo per una squadra.
     * Ogni coppia di vicini riparte dall'intesa di oggi, prende +[PASSO] e la data di oggi.
     */
    fun dopoPartita(m: Map<Pair<Long, Long>, Voce>, giocatori: List<Pair<Long, String>>, oggi: Long): Map<Pair<Long, Long>, Voce> {
        val out = LinkedHashMap(m)
        val g = giocatori.distinctBy { it.first }
        for (i in g.indices) for (j in i + 1 until g.size) {
            if (!vicini(g[i].second, g[j].second)) continue
            val k = coppia(g[i].first, g[j].first)
            val prima = out[k]?.let { valore(it, oggi) } ?: 0
            out[k] = Voce((prima + PASSO).coerceAtMost(MAX), oggi)
        }
        return out
    }

    /** Giorni minimi tra due allenamenti di intesa. */
    const val GIORNI_ALLENAMENTO = 7
    /** Punti dati da un allenamento di intesa a ogni coppia di vicini dell'undici. */
    const val PASSO_ALLENAMENTO = 3

    /** Allenamento di intesa: come [dopoPartita] ma con [PASSO_ALLENAMENTO] punti invece di [PASSO]. */
    fun allenamento(m: Map<Pair<Long, Long>, Voce>, giocatori: List<Pair<Long, String>>, oggi: Long): Map<Pair<Long, Long>, Voce> {
        val out = LinkedHashMap(m)
        val g = giocatori.distinctBy { it.first }
        for (i in g.indices) for (j in i + 1 until g.size) {
            if (!vicini(g[i].second, g[j].second)) continue
            val k = coppia(g[i].first, g[j].first)
            val prima = out[k]?.let { valore(it, oggi) } ?: 0
            out[k] = Voce((prima + PASSO_ALLENAMENTO).coerceAtMost(MAX), oggi)
        }
        return out
    }

    /** Toglie le coppie con un giocatore fuori rosa (ceduto: intesa azzerata) e quelle tornate a 0. */
    fun pulisci(m: Map<Pair<Long, Long>, Voce>, rosa: Set<Long>, oggi: Long): Map<Pair<Long, Long>, Voce> =
        m.filter { (k, v) -> k.first in rosa && k.second in rosa && valore(v, oggi) > 0 }

    fun decode(s: String?): Map<Pair<Long, Long>, Voce> {
        val out = LinkedHashMap<Pair<Long, Long>, Voce>()
        s.orEmpty().split(";").forEach { voce ->
            val kv = voce.split("=")
            if (kv.size != 2) return@forEach
            val ids = kv[0].split("-")
            val vg = kv[1].split("@")
            val a = ids.getOrNull(0)?.toLongOrNull() ?: return@forEach
            val b = ids.getOrNull(1)?.toLongOrNull() ?: return@forEach
            val v = vg.getOrNull(0)?.toIntOrNull() ?: return@forEach
            val g = vg.getOrNull(1)?.toLongOrNull() ?: return@forEach
            if (a == b) return@forEach
            out[coppia(a, b)] = Voce(v.coerceIn(0, MAX), g)
        }
        return out
    }

    fun encode(m: Map<Pair<Long, Long>, Voce>): String =
        m.entries.joinToString(";") { (k, v) -> "${k.first}-${k.second}=${v.valore.coerceIn(0, MAX)}@${v.giorno}" }
}
