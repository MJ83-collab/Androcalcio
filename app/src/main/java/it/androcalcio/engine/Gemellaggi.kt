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
    /** Quanti gemellaggi nuovi può fare il mister, oltre a quelli storici della squadra. */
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

    /**
     * Gemellaggi veri fra tifoserie, con i nomi delle squadre del gioco (ricerca del 26/12: elenco del 2014 di Rincon del Curvero, voci di Wikipedia
     * su Vicenza, Alessandria, Pescara e Genoa, hellas1903.it, sky.de e joyn.de). Lasciati fuori quelli finiti (Cagliari-Foggia, Napoli-Genoa,
     * Sampdoria-Marsiglia, Hertha-Union) e quelli con squadre che nel gioco non ci sono. Valce-Potenza e Valce-Venezia sono di Marco.
     */
    private val STORICI: List<Pair<String, String>> = listOf(
        g("Valce", "Potenza", "Venezia AN"),
        g("Inter NA", "Lazio BC", "Varese", "Valencio NB2"),
        g("Milano RN", "Brescia BC2", "Sivilla NB"),
        g("Piemonte BN", "Avellino", "Den Haag Zee", "Varsavia Grifone"),
        g("Lazio BC", "Trieste", "Royal Madril"),
        g("Partenope AZ", "Ancona"),
        g("Firenze VI", "Torino GT", "Verona GB", "Catanzaro GR3"),
        g("Torino GT", "Genova GF", "Alessandria"),
        g("Verona GB", "Genova BL", "Trieste"),
        g("Genova BL", "Parma CR", "Bari BR2", "Terni RV", "Bergamo DA"),
        g("Genova GF", "Cosenza RB2", "Ancona", "Reggio EM", "Alessandria", "Pisa NA2"),
        g("Bergamo DA", "Terni RV", "Eintrach FR2"),
        g("Bologna RB", "Ravenna"),
        g("Parma CR", "Empoli CE", "Spezia AQ"),
        g("Udine ZB", "Vicenza"),
        g("Sassuolo NV", "Bolzano SU"),
        g("Palermo RN2", "Lecce SA", "Padova", "Cesena"),
        g("Lecce SA", "Foggia"),
        g("Venezia AN", "Modena GC", "Pistoia", "Cosenza RB2", "Vienna Verde"),
        g("Modena GC", "Pistoia"),
        g("Siena", "Pistoia"),
        g("Vicenza", "Pescara", "Reggio EM", "Cremona GR2", "Como", "Ravenna"),
        g("Pisa NA2", "Carrara MA", "Cosenza RB2", "Reggio EM", "Karlsruhn KSC", "Nissa OGC"),
        g("Brescia BC2", "Cesena", "Mantova VG", "Catanzaro GR3", "Salerno GR5", "StEtienn ASSE"),
        g("Cesena", "Mantova VG", "Osasuna RJ3", "StEtienn ASSE"),
        g("Mantova VG", "Prato"),
        g("Bari BR2", "Salerno GR5", "Spezia AQ"),
        g("Empoli CE", "Perugia GR4"),
        g("Terni RV", "Livorno", "StPauli FC4"),
        g("Livorno", "Marsiglia OM2"),
        g("Alessandria", "Trento", "Cosenza RB2"),
        g("Foggia", "Latina", "Monza BR"),
        g("Novara", "Rimini"),
        g("Baviera MO", "Bochium VF"),
        g("Schalka GZ", "Norimberg FCN"),
        g("Herta BC4", "Karlsruhn KSC"),
        g("Glabach FH", "Liverpoole RD2", "Union BE"),
        g("Amburgo HSV", "Bielefeld DSC")
    ).flatten()
    private fun g(a: String, vararg b: String): List<Pair<String, String>> = b.map { a to it }
    private val PER_NOME: Map<String, List<String>> by lazy {
        val m = HashMap<String, ArrayList<String>>()
        for ((a, b) in STORICI) { m.getOrPut(a) { ArrayList() } += b; m.getOrPut(b) { ArrayList() } += a }
        m.mapValues { it.value.distinct() }
    }
    /** Quanti gemellaggi storici ci sono in tutto. */
    val quantiStorici: Int get() = STORICI.size

    /** L'elenco completo, una riga per squadra: "Squadra" to le sue amiche. Ogni coppia compare una volta sola. */
    fun elenco(): List<Pair<String, List<String>>> = STORICI.groupBy({ it.first }, { it.second }).toList()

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
        return c in s.nuovi || (c !in s.sciolti && storico(a, b))
    }

    /** Le squadre amiche di [nome]: prima quelle storiche. */
    fun di(nome: String, s: Stato = Stato()): List<String> {
        val storiche = PER_NOME[nome].orEmpty().filter { setOf(nome, it) !in s.sciolti }
        return (storiche + s.nuovi.filter { nome in it }.map { c -> c.first { it != nome } }.sorted()).distinct()
    }

    fun storico(a: String, b: String): Boolean = PER_NOME[a]?.contains(b) == true

    /** Quanti ne ha fatti il mister con questa squadra, oltre a quelli storici. */
    fun nuoviDi(nome: String, s: Stato): Int = s.nuovi.count { nome in it }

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
