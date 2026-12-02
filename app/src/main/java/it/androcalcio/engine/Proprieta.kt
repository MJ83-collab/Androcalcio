package it.androcalcio.engine

import kotlin.random.Random

/**
 * Proprietà della società (lavoro 7, decisione 99): ogni squadra ha un tipo di proprietario e sei parametri 0..100.
 * Testo salvato in `stato`, una chiave per squadra: `TIPO;ricchezza;pazienza;ambizione;conti;vivaio;affidabilita`.
 * Questo file è solo dati e regole: gli effetti nel gioco (budget, esonero, obiettivi) vengono dopo.
 */
object Proprieta {
    const val MIN = 0
    const val MAX = 100

    enum class Tipo(val nome: String, val descrizione: String) {
        SUGAR_DADDY("Sugar daddy", "Soldi a fondo perduto, ma pretende risultati subito."),
        FUFFAGURU("Fuffaguru", "Promesse grandi, soldi incerti, molti annunci."),
        FONDO("Fondo d'investimento", "Budget stabile; vuole bilanci in ordine e plusvalenze."),
        FAMIGLIA("Famiglia storica", "Paziente e legata al club; spende con prudenza."),
        AZIONARIATO("Azionariato popolare", "Pochi soldi, molta pazienza, punta sul vivaio."),
        IMPRENDITORE("Imprenditore locale", "Investe quanto può; segue da vicino i conti.")
    }

    /** Parametri, tutti 0..100. */
    data class Dati(
        val tipo: Tipo,
        val ricchezza: Int,       // quanto può spendere
        val pazienza: Int,        // quanto aspetta prima di esonerare
        val ambizione: Int,       // quanto in alto fissa gli obiettivi
        val conti: Int,           // attenzione ai bilanci
        val vivaio: Int,          // spinta sul vivaio
        val affidabilita: Int     // puntualità dei pagamenti
    ) {
        fun corretti() = copy(
            ricchezza = ricchezza.coerceIn(MIN, MAX), pazienza = pazienza.coerceIn(MIN, MAX),
            ambizione = ambizione.coerceIn(MIN, MAX), conti = conti.coerceIn(MIN, MAX),
            vivaio = vivaio.coerceIn(MIN, MAX), affidabilita = affidabilita.coerceIn(MIN, MAX)
        )
    }

    /** Chiave di `stato` con la proprietà di una squadra. */
    fun chiave(teamId: Long) = "proprieta_$teamId"

    /** Valori tipici di ogni tipo: ricchezza, pazienza, ambizione, conti, vivaio, affidabilità. */
    private fun profilo(t: Tipo): IntArray = when (t) {
        Tipo.SUGAR_DADDY -> intArrayOf(90, 20, 90, 15, 25, 75)
        Tipo.FUFFAGURU -> intArrayOf(50, 30, 85, 15, 35, 25)
        Tipo.FONDO -> intArrayOf(75, 55, 65, 90, 45, 90)
        Tipo.FAMIGLIA -> intArrayOf(55, 85, 45, 60, 65, 85)
        Tipo.AZIONARIATO -> intArrayOf(25, 90, 30, 75, 85, 70)
        Tipo.IMPRENDITORE -> intArrayOf(40, 55, 50, 70, 55, 60)
    }

    /** Ricchezza di `RoseFisse` (0,6 .. 2,0) portata su 0..100. */
    fun ricchezzaSuCento(r: Double): Int = (((r - 0.6) / 1.4) * 100).toInt().coerceIn(MIN, MAX)

    /** Tipi possibili con peso, in base alla ricchezza del club (0..100): chi è ricco ha proprietari ricchi. */
    private fun pesi(ricchezza: Int): List<Pair<Tipo, Int>> = when {
        ricchezza >= 75 -> listOf(Tipo.SUGAR_DADDY to 45, Tipo.FONDO to 40, Tipo.FAMIGLIA to 10, Tipo.FUFFAGURU to 5)
        ricchezza >= 45 -> listOf(Tipo.FONDO to 30, Tipo.FAMIGLIA to 30, Tipo.IMPRENDITORE to 20, Tipo.SUGAR_DADDY to 10, Tipo.FUFFAGURU to 10)
        ricchezza >= 20 -> listOf(Tipo.IMPRENDITORE to 35, Tipo.FAMIGLIA to 25, Tipo.AZIONARIATO to 20, Tipo.FUFFAGURU to 15, Tipo.FONDO to 5)
        else -> listOf(Tipo.AZIONARIATO to 35, Tipo.IMPRENDITORE to 30, Tipo.FUFFAGURU to 25, Tipo.FAMIGLIA to 10)
    }

    /**
     * Proprietà di partenza di una squadra, sempre uguale per lo stesso [teamId] e [ricchezzaClub] (scala 0,6..2,0):
     * serve anche alle carriere già iniziate, senza cambiare altro. Il tipo dipende dalla ricchezza del club,
     * i parametri sono il profilo del tipo con un po' di caso; la ricchezza è un misto tra profilo e club.
     */
    fun iniziale(teamId: Long, ricchezzaClub: Double): Dati {
        val rng = Random(teamId * 7919L + 17L)
        val club = ricchezzaSuCento(ricchezzaClub)
        val p = pesi(club)
        var x = rng.nextInt(p.sumOf { it.second })
        var tipo = p.last().first
        for ((t, w) in p) { if (x < w) { tipo = t; break }; x -= w }
        val b = profilo(tipo)
        fun v(i: Int) = b[i] + rng.nextInt(-10, 11)
        return Dati(tipo, (club + b[0]) / 2 + rng.nextInt(-5, 6), v(1), v(2), v(3), v(4), v(5)).corretti()
    }

    /** Proprietà di un nuovo proprietario (bancarotta): tipo a caso tra quelli seri, ricchezza media. */
    fun nuovo(rng: Random): Dati {
        val tipo = listOf(Tipo.FONDO, Tipo.FAMIGLIA, Tipo.IMPRENDITORE, Tipo.AZIONARIATO, Tipo.SUGAR_DADDY).random(rng)
        val b = profilo(tipo)
        fun v(i: Int) = b[i] + rng.nextInt(-10, 11)
        return Dati(tipo, v(0), v(1), v(2), v(3), v(4), v(5)).corretti()
    }

    fun codifica(d: Dati): String = with(d.corretti()) {
        "${tipo.name};$ricchezza;$pazienza;$ambizione;$conti;$vivaio;$affidabilita"
    }

    /** Legge il testo salvato; testo vuoto o rovinato = null (si usa [iniziale]). */
    fun decodifica(s: String?): Dati? {
        if (s.isNullOrBlank()) return null
        val c = s.split(';')
        if (c.size != 7) return null
        val tipo = Tipo.values().firstOrNull { it.name == c[0] } ?: return null
        val n = c.drop(1).map { it.toIntOrNull() ?: return null }
        return Dati(tipo, n[0], n[1], n[2], n[3], n[4], n[5]).corretti()
    }
}
