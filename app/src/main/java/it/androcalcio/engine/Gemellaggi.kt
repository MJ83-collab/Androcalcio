package it.androcalcio.engine

import kotlin.random.Random

/**
 * Gemellaggi fra tifoserie e società (26/12, richiesta di Marco). Quelli storici sono fissi (la Valce con Potenza e Venezia);
 * il mister può proporne altri dalla schermata Tifoserie, uno per volta, e sciogliere quelli che non vuole più.
 *
 * Che cosa cambia con una squadra gemellata:
 * - in partita le due curve cantano insieme: più morale, nessuna contestazione, la rivalità non cresce;
 * - se perdi, la tua curva se la prende di meno;
 * - l'amichevole è sempre accettata, è la «festa del gemellaggio»: più incasso e un po' di tifosi in più;
 * - sul mercato il club chiede il 5% in meno.
 */
object Gemellaggi {
    const val KEY = "gemellaggi"
    /** Proposte già fatte: "nome squadra=giorno" (epoch), per non riprovare subito dopo un no. */
    const val KEY_NO = "gemellaggi_no"
    /** Quante curve amiche può avere una squadra. */
    const val MAX = 4
    /** Giorni prima di poter richiedere a chi ha detto no. */
    const val ATTESA = 90
    /** Umore della curva dopo una nuova amicizia / dopo averne rotta una. */
    const val UMORE_NUOVO = 5
    const val UMORE_ROTTO = -8
    /** Incasso in più per la festa del gemellaggio (amichevole in casa), in percentuale. */
    const val FESTA_INCASSO = 25
    const val FESTA_TIFOSI = 1
    /** Quanto chiede in meno un club gemellato per un suo giocatore, in percentuale. */
    const val SCONTO_MERCATO = 5
    /** Morale di tutta la rosa quando la curva canta con gli amici. */
    const val MORALE = 1

    /** Nomi come in squadre.json. */
    private val STORICI = listOf(
        "Valce" to "Potenza", "Valce" to "Venezia AN",
        "Inter NA" to "Lazio BC", "Genova BL" to "Parma CR", "Firenze VI" to "Torino GT", "Firenze VI" to "Verona GB")

    /** Modifiche del mister: gemellaggi [nuovi] e gemellaggi [sciolti]. */
    data class Stato(val nuovi: Set<Set<String>> = emptySet(), val sciolti: Set<Set<String>> = emptySet())

    private fun chiudi(n: String) = n.replace("%", "%25").replace(";", "%3B").replace("~", "%7E")
    private fun apri(n: String) = n.replace("%7E", "~").replace("%3B", ";").replace("%25", "%")

    fun encode(s: Stato): String {
        fun riga(segno: String, c: Set<String>) = segno + c.sorted().joinToString("~") { chiudi(it) }
        return (s.nuovi.map { riga("+", it) } + s.sciolti.map { riga("-", it) }).sorted().joinToString(";")
    }

    fun decode(t: String?): Stato {
        val nuovi = HashSet<Set<String>>(); val sciolti = HashSet<Set<String>>()
        t.orEmpty().split(";").forEach { r ->
            if (r.length < 4) return@forEach
            val c = r.drop(1).split("~").map { apri(it) }.toSet()
            if (c.size == 2) when (r[0]) { '+' -> nuovi += c; '-' -> sciolti += c }
        }
        return Stato(nuovi, sciolti)
    }

    fun gemellate(a: String, b: String, s: Stato = Stato()): Boolean {
        if (a == b) return false
        val c = setOf(a, b)
        return c in s.nuovi || (c !in s.sciolti && STORICI.any { it.first in c && it.second in c })
    }

    /** Le squadre amiche di [nome]: prima quelle storiche. */
    fun di(nome: String, s: Stato = Stato()): List<String> {
        val storiche = STORICI.filter { it.first == nome || it.second == nome }.map { if (it.first == nome) it.second else it.first }
            .filter { setOf(nome, it) !in s.sciolti }
        return (storiche + s.nuovi.filter { nome in it }.map { c -> c.first { it != nome } }.sorted()).distinct()
    }

    fun storico(a: String, b: String): Boolean = STORICI.any { setOf(it.first, it.second) == setOf(a, b) }

    fun aggiungi(s: Stato, a: String, b: String): Stato { val c = setOf(a, b); return Stato(if (storico(a, b)) s.nuovi else s.nuovi + setOf(c), s.sciolti - setOf(c)) }
    fun togli(s: Stato, a: String, b: String): Stato { val c = setOf(a, b); return Stato(s.nuovi - setOf(c), if (storico(a, b)) s.sciolti + setOf(c) else s.sciolti) }

    /**
     * Probabilità (0..100) che l'altra curva dica sì. Contano l'umore della tua curva, le vecchie ruggini ([rivalita] = punti di rivalità),
     * un nemico in comune e un amico in comune. Con la rivale storica non se ne parla.
     */
    fun probabilita(io: String, altra: String, umore: Int, rivalita: Int, stessaNazione: Boolean, s: Stato = Stato(), rivaleMia: String? = Rivalita.rivaleDi(io)): Int {
        if (io == altra || Rivalita.isDerby(io, altra) || altra == rivaleMia || gemellate(io, altra, s)) return 0
        var p = 40 + (umore - 50) / 3 - rivalita / 2
        if (!stessaNazione) p -= 10
        val nemica = Rivalita.rivaleDi(altra)
        if (nemica != null && nemica == rivaleMia) p += 25
        if (rivaleMia != null && gemellate(altra, rivaleMia, s)) p -= 35      // amica dei nostri nemici
        if (di(io, s).any { gemellate(it, altra, s) }) p += 20                 // gli amici dei miei amici
        return p.coerceIn(5, 90)
    }

    fun decodeNo(t: String?): Map<String, Long> = Tifoserie.decodePunteggi(t).mapValues { it.value.toLong() }
    fun encodeNo(m: Map<String, Long>): String = Tifoserie.encodePunteggi(m.mapValues { it.value.toInt() })
    /** Giorni che mancano per poter riprovare (0 = si può). */
    fun attesa(no: Map<String, Long>, altra: String, oggi: Long): Int = no[altra]?.let { (it + ATTESA - oggi).toInt().coerceIn(0, ATTESA) } ?: 0

    private val SCENE = listOf("sciarpe scambiate e coro del gemellaggio", "le due curve cantano insieme", "striscione «Amici per sempre» e salamelle per tutti",
        "bandiere delle due squadre legate insieme")

    /** Coreografia con gli amici: nessuna pressione sugli ospiti, nessuna multa, morale alto per tutti. */
    fun coreografia(curva: String, passione: Int, rng: Random): Tifoserie.Coreografia {
        val q = (passione * 0.6 + rng.nextInt(20, 41)).toInt().coerceIn(20, 100)
        return Tifoserie.Coreografia("$curva: ${SCENE[rng.nextInt(SCENE.size)]} (qualità $q)", q, if (q >= 50) 3 else 2, 0, 0L)
    }

    /** Quanto umore ridare alla curva dopo una sconfitta contro gli amici (la sconfitta costa -5). */
    fun sconto(gf: Int, gs: Int): Int = if (gf < gs) 3 else 0
}
