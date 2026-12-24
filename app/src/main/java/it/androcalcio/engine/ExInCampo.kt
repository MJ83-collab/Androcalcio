package it.androcalcio.engine

import kotlin.random.Random

/**
 * Ex in campo (24/12, scelta di Marco): chi ha giocato con te ti ritrova da avversario.
 * La memoria sta in una sola chiave di stato e si riempie dalle partite giocate. Il motore della partita non cambia:
 * cambiano accoglienza, telecronaca scritta, giornale e, di poco, l'umore dei tifosi.
 */
object ExInCampo {
    const val KEY = "ex_rosa"
    /** Sotto queste presenze nessuno se lo ricorda. */
    const val MINIMO = 5
    /** Da queste presenze in su è una bandiera. */
    const val BANDIERA = 60
    private const val MASSIMO = 600

    data class Ricordo(val presenze: Int, val gol: Int)
    /** [squadra] = il club di cui si ricordano i giocatori: se l'allenatore cambia panchina si riparte. */
    data class Memoria(val squadra: Long, val giocatori: Map<Long, Ricordo>)

    enum class Accoglienza { APPLAUSI, TIEPIDA, FISCHI }
    data class Ex(val id: Long, val nome: String, val presenze: Int, val gol: Int, val accoglienza: Accoglienza)

    fun encode(m: Memoria): String = "${m.squadra};" +
        m.giocatori.entries.toList().takeLast(MASSIMO).joinToString(";") { "${it.key}:${it.value.presenze}:${it.value.gol}" }

    /** Null se non c'è memoria o se riguarda un altro club. */
    fun decode(s: String?, squadra: Long): Memoria? {
        val p = s.orEmpty().split(";")
        if (p[0].toLongOrNull() != squadra) return null
        val m = LinkedHashMap<Long, Ricordo>()
        p.drop(1).forEach { r ->
            val q = r.split(":")
            if (q.size == 3) m[q[0].toLongOrNull() ?: return@forEach] = Ricordo(q[1].toIntOrNull() ?: 0, q[2].toIntOrNull() ?: 0)
        }
        return Memoria(squadra, m)
    }

    /** Prima volta (anche nelle carriere già iniziate): si parte dalle statistiche salvate, (giocatore, presenze, gol) per stagione. */
    fun daStatistiche(squadra: Long, righe: List<Triple<Long, Int, Int>>): Memoria {
        val m = LinkedHashMap<Long, Ricordo>()
        righe.forEach { (id, p, g) -> val v = m[id]; m[id] = Ricordo((v?.presenze ?: 0) + p, (v?.gol ?: 0) + g) }
        return Memoria(squadra, m)
    }

    /** Una partita in più: chi gioca va in fondo alla lista, così si dimentica per primo chi manca da più tempo. */
    fun dopoPartita(m: Memoria, giocato: Collection<Long>, marcatori: List<Long>): Memoria {
        val n = LinkedHashMap(m.giocatori)
        giocato.forEach { id -> val v = n.remove(id) ?: Ricordo(0, 0); n[id] = Ricordo(v.presenze + 1, v.gol + marcatori.count { it == id }) }
        return Memoria(m.squadra, n)
    }

    /** Gli ex fra gli avversari, dal più importante. [inPrestito] = giocatori ancora tuoi, prestati ad altri. */
    fun trova(m: Memoria?, avversari: List<Pair<Long, String>>, rivale: Boolean, inPrestito: Set<Long> = emptySet()): List<Ex> =
        if (m == null) emptyList() else avversari.mapNotNull { (id, nome) ->
            val r = m.giocatori[id]?.takeIf { it.presenze >= MINIMO && id !in inPrestito } ?: return@mapNotNull null
            Ex(id, cognome(nome), r.presenze, r.gol,
                if (rivale) Accoglienza.FISCHI else if (r.presenze >= BANDIERA) Accoglienza.APPLAUSI else Accoglienza.TIEPIDA)
        }.sortedByDescending { it.presenze + it.gol * 2 }

    fun cognome(nome: String) = nome.trim().substringAfterLast(' ').ifBlank { nome }

    /** Riga per il rapporto sull'avversario e per le formazioni. */
    fun riga(e: Ex): String = if (e.gol > 0) "${e.nome}: ${e.presenze} partite e ${e.gol} gol con noi" else "${e.nome}: ${e.presenze} partite con noi"

    private val APPLAUSI = listOf(
        "{a} torna da avversario: i suoi vecchi tifosi si alzano in piedi e applaudono.",
        "Che accoglienza per {a}! Uno striscione dice solo: grazie.",
        "{a} saluta la sua vecchia curva con la mano sul cuore. Qualcuno ha qualcosa in un occhio.")
    private val TIEPIDA = listOf(
        "{a} ritrova la sua vecchia squadra: qualche applauso, qualche faccia lunga.",
        "Oggi {a} gioca contro il suo passato. Ha salutato tutti, anche il magazziniere.",
        "{a} contro i vecchi compagni: ha quasi sbagliato spogliatoio.")
    private val FISCHI = listOf(
        "Bordata di fischi per {a}: passare ai rivali non si perdona.",
        "{a} tocca il primo pallone e lo stadio fischia. Si sente fino al casello.",
        "Per {a} niente applausi: i suoi vecchi tifosi hanno portato i fischietti da casa.")

    /** Telecronaca scritta all'inizio della partita. */
    fun benvenuto(e: Ex, rng: Random): String = when (e.accoglienza) {
        Accoglienza.APPLAUSI -> APPLAUSI; Accoglienza.TIEPIDA -> TIEPIDA; Accoglienza.FISCHI -> FISCHI
    }.random(rng).replace("{a}", e.nome)

    private val GOL = listOf(
        "Gol dell'ex! {a} segna e non esulta.",
        "La legge dell'ex non fa sconti: ha segnato {a}.",
        "{a} colpisce la sua vecchia squadra e alza le mani, come a chiedere scusa.")
    private val GOL_RIVALE = listOf(
        "Gol dell'ex! {a} esulta, eccome se esulta.",
        "{a} segna e si porta le mani alle orecchie. I fischi raddoppiano.")

    fun gol(e: Ex, rng: Random): String = (if (e.accoglienza == Accoglienza.FISCHI) GOL_RIVALE else GOL).random(rng).replace("{a}", e.nome)

    /** Articolo di spalla del giornale. */
    fun spalla(e: Ex, segnato: Boolean, vinto: Boolean, rng: Random): String = "L'EX|" + (when {
        segnato && !vinto -> listOf(
            "{a} segna contro la sua vecchia squadra. In sede qualcuno sfoglia il contratto di cessione e sospira.",
            "La legge dell'ex colpisce ancora: decide anche {a}. Il direttore sportivo ha spento il telefono.")
        segnato -> listOf(
            "{a} segna ma non basta. Ha chiesto scusa ai vecchi tifosi, che gli hanno offerto un caffè.",
            "Gol dell'ex per {a}, vittoria per noi: finale perfetto per tutti, tranne che per lui.")
        vinto -> listOf(
            "{a} torna da avversario e perde. A fine gara ha scambiato la maglia con mezzo spogliatoio.",
            "Serata amara per {a}: ha riconosciuto tutti gli schemi, non ne ha fermato nessuno.")
        else -> listOf(
            "{a} ritrova i vecchi compagni e non la dà vinta. Abbracci alla fine, durante un po' meno.",
            "{a} ha salutato tutti per nome. Poi ha corso come se gli dovessero ancora uno stipendio.")
    }).random(rng).replace("{a}", e.nome)

    /** Titolo di prima pagina: solo se l'ex segna e la tua squadra non vince. */
    fun titolo(e: Ex, mia: String, rng: Random): String =
        listOf("La legge dell'ex: {a} punisce {b}", "{a}, che sgarbo: gol al suo passato").random(rng).replace("{a}", e.nome).replace("{b}", mia)

    /** Umore dei tifosi: -1 se l'ex segna e non vinci, +1 se in casa si applaude una bandiera. Mai di più. */
    fun tifosi(e: List<Ex>, segnato: Boolean, vinto: Boolean, inCasa: Boolean): Int = when {
        segnato && !vinto -> -1
        inCasa && e.any { it.accoglienza == Accoglienza.APPLAUSI } -> 1
        else -> 0
    }

    fun messaggio(e: Ex, delta: Int): String =
        if (delta < 0) "Gol dell'ex: ${e.nome} ci ha segnato. I tifosi si chiedono perché l'abbiamo lasciato andare (umore dei tifosi -1)."
        else "Il pubblico ha applaudito ${e.nome}, che ha giocato ${e.presenze} partite con noi (umore dei tifosi +1)."

    /** Tutte le frasi, per i test delle traduzioni. */
    internal val FRASI get() = APPLAUSI + TIEPIDA + FISCHI + GOL + GOL_RIVALE
}
