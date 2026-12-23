package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import kotlin.random.Random

/** Nazionali: convocazioni alle date internazionali (giornate di campionato) e tornei a fine stagione. */
object Nazionali {
    /**
     * Soste per le nazionali (miglioria 18, 08/12): nella settimana prima di queste giornate il campionato si ferma
     * e le nazionali giocano due partite. I convocati NON saltano più il club: tornano prima della giornata, a volte
     * stanchi, raramente infortunati, spesso con il morale più alto (vedi [rientro]).
     */
    val DATE = DateGiornate.SOSTE
    /** Under 21: giocano nelle stesse soste (non tutte). */
    val DATE_U21 = setOf(7, 12, 30)
    /** Le partite delle nazionali si registrano con un turno proprio, così non tolgono nessuno al club. */
    fun chiave(giornata: Int, partita: Int) = 1000 + giornata * 2 + partita
    fun chiaveU21(giornata: Int) = 2000 + giornata

    /** Turno leggibile di una partita delle nazionali (Marco 09/12: "giornata 1004" non aveva senso). */
    fun descriviTurno(turno: Int, anno: Int): String {
        // la sosta è la domenica della settimana prima della giornata
        fun sosta(g: Int) = "sosta di " + DateGiornate.breve(DateGiornate.data(anno, g).minusWeeks(1))
        return when {
            turno >= 2000 -> sosta(turno - 2000)
            turno >= 1000 -> "${sosta((turno - 1000) / 2)} · partita ${(turno - 1000) % 2 + 1} di 2"
            turno > 0 -> DateGiornate.giorno(anno, turno)
            else -> ""
        }
    }

    /**
     * Rientro dalla sosta di un convocato: stanchezza (di più se ha viaggiato in un altro continente), piccolo rischio
     * di infortunio (4%), morale più alto e a volte un punto di abilità (giocare in nazionale fa crescere).
     * Ritorna il giocatore aggiornato e una nota breve (null se niente da dire).
     */
    fun rientro(p: Player, lontano: Boolean, rng: Random): Pair<Player, String?> {
        val stanco = (6 + rng.nextInt(7) + (if (lontano) 6 else 0)).coerceAtMost(p.condition - 40).coerceAtLeast(0)
        val infortunio = p.injuredRounds == 0 && rng.nextDouble() < 0.04
        val cresce = p.overall < p.potential && p.age <= 27 && rng.nextDouble() < 0.08
        val q = p.copy(
            condition = p.condition - stanco,
            injuredRounds = if (infortunio) Infortuni.giorni(1 + rng.nextInt(3), rng) else p.injuredRounds,
            morale = (p.morale + 3 + rng.nextInt(4)).coerceAtMost(100),
            overall = if (cresce) p.overall + 1 else p.overall)
        val nota = when {
            infortunio -> "${p.name} torna infortunato (${q.injuredRounds} giorni)"
            cresce -> "${p.name} cresce con la nazionale (+1)"
            stanco >= 12 -> "${p.name} torna stanco${if (lontano) " dal viaggio" else ""}"
            else -> null
        }
        return q to nota
    }

    /** Ha viaggiato lontano: nazionale e club in continenti diversi (Europa / resto del mondo). */
    fun lontano(nazionalita: String, nazioneClub: String): Boolean = (nazionalita in EUROPA) != (nazioneClub in EUROPA)
    const val ETA_U21 = 21
    const val SUFFISSO_U21 = " U21"
    const val CONVOCATI = 23
    const val MIN_ROSA = 11
    val EUROPA = setOf("Italia", "Spagna", "Inghilterra", "Germania", "Francia", "Portogallo", "Olanda",
        "Belgio", "Croazia", "Polonia", "Serbia", "Scozia", "Turchia", "Grecia",
        "Svizzera", "Austria", "Danimarca", "Svezia", "Norvegia", "Rep. Ceca", "Ucraina", "Russia")

    /** Squadre ai Mondiali, agli Europei e all'Europeo Under 21 (v0.9: 32, 16, 16). */
    const val SQUADRE_MONDIALI = 32
    const val SQUADRE_EUROPEI = 16

    /** Partecipanti a un torneo a eliminazione: la potenza di 2 più grande che non supera [disponibili] e [massimo]. */
    fun partecipanti(disponibili: Int, massimo: Int): Int {
        var n = 1
        while (n * 2 <= minOf(disponibili, massimo)) n *= 2
        return if (n < 2) 0 else n
    }

    /** Europeo Under 21 ogni due anni (stagioni che iniziano in anni dispari). */
    fun europeoU21(annoInizio: Int) = annoInizio % 2 == 1

    fun nomeU21(nazione: String) = nazione + SUFFISSO_U21
    fun isU21(nome: String) = nome.endsWith(SUFFISSO_U21)
    fun senzaU21(nome: String) = nome.removeSuffix(SUFFISSO_U21)

    /** Giocatori di una nazione utili all'Under 21: massimo 21 anni. */
    fun eleggibiliU21(rosa: List<Player>): List<Player> = rosa.filter { it.age <= ETA_U21 }

    /** Mondiali ogni quattro anni (stagioni che iniziano nel 2026, 2030…). */
    fun mondiale(annoInizio: Int) = annoInizio % 4 == 2

    /** Europei ogni quattro anni, sfalsati di due (stagioni che iniziano nel 2028, 2032…). */
    fun europei(annoInizio: Int) = annoInizio % 4 == 0

    /** I convocati: i migliori disponibili, senza infortunati. */
    fun convoca(rosa: List<Player>): List<Player> =
        Medical.available(rosa).sortedByDescending { it.overall }.take(CONVOCATI)

    /** Forza di una nazionale: media dei convocati. */
    fun forza(rosa: List<Player>): Double = convoca(rosa).map { it.overall }.ifEmpty { listOf(0) }.average()

    /** Squadra fittizia per la partita: parametri di un club, con id e nome della nazionale. */
    fun squadra(base: Team, nazione: String, indice: Int): Team {
        // Indice pari = squadra di casa (maglia da casa), dispari = ospite (maglia da trasferta)
        val (c1, c2) = colori(senzaU21(nazione), trasferta = indice % 2 == 1)
        return base.copy(
            id = -(indice + 1L), name = nazione, shortName = nazione.take(3).uppercase(),
            nazione = nazione, campionato = "Nazionale", colorPrimary = c1, colorSecondary = c2
        )
    }

    /** Maglie tipiche: (colore principale, secondo colore) da casa e da trasferta. */
    private val KIT: Map<String, Pair<Pair<Long, Long>, Pair<Long, Long>>> = mapOf(
        "Italia" to ((0xFF1F5FBFL to 0xFFFFFFFFL) to (0xFFF5F5F5L to 0xFF1F5FBFL)),
        "Spagna" to ((0xFFC8102EL to 0xFFFFC400L) to (0xFFF5F5F5L to 0xFFC8102EL)),
        "Inghilterra" to ((0xFFF5F5F5L to 0xFF14215CL) to (0xFFC8102EL to 0xFFF5F5F5L)),
        "Germania" to ((0xFFF5F5F5L to 0xFF1A1A1AL) to (0xFF1A1A1AL to 0xFFDD0000L)),
        "Francia" to ((0xFF1B3C8CL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF1B3C8CL)),
        "Brasile" to ((0xFFFFDC02L to 0xFF009C3BL) to (0xFF1D3F94L to 0xFFF5F5F5L)),
        "Argentina" to ((0xFF75AADBL to 0xFFF5F5F5L) to (0xFF1B2A6BL to 0xFF75AADBL)),
        "Portogallo" to ((0xFFC8102EL to 0xFF006600L) to (0xFFF5F5F5L to 0xFFC8102EL)),
        "Olanda" to ((0xFFFF6600L to 0xFFF5F5F5L) to (0xFF1B3C8CL to 0xFFFF6600L)),
        "Belgio" to ((0xFFC8102EL to 0xFF1A1A1AL) to (0xFFF5F5F5L to 0xFFC8102EL)),
        "Croazia" to ((0xFFC8102EL to 0xFFF5F5F5L) to (0xFF1B2A6BL to 0xFFF5F5F5L)),
        "Polonia" to ((0xFFF5F5F5L to 0xFFC8102EL) to (0xFFC8102EL to 0xFFF5F5F5L)),
        "Serbia" to ((0xFFC6363CL to 0xFF0C4076L) to (0xFFF5F5F5L to 0xFF0C4076L)),
        "Stati Uniti" to ((0xFFF5F5F5L to 0xFF14215CL) to (0xFF14215CL to 0xFFC8102EL)),
        "Giappone" to ((0xFF1F3C88L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF1F3C88L)),
        "Marocco" to ((0xFFC1272DL to 0xFF006233L) to (0xFFF5F5F5L to 0xFF006233L)),
        "Scozia" to ((0xFF0B2A5BL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF0B2A5BL)),
        "Turchia" to ((0xFFE30A17L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFE30A17L)),
        "Grecia" to ((0xFF0D5EAFL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF0D5EAFL)),
        "Nigeria" to ((0xFF008751L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF008751L)),
        "Senegal" to ((0xFFF5F5F5L to 0xFF00853FL) to (0xFF00853FL to 0xFFFDEF42L)),
        "Egitto" to ((0xFFCE1126L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFCE1126L)),
        "Messico" to ((0xFF006847L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF006847L)),
        "Canada" to ((0xFFD52B1EL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFD52B1EL)),
        "Corea del Sud" to ((0xFFCD2E3AL to 0xFF0047A0L) to (0xFFF5F5F5L to 0xFFCD2E3AL)),
        "Australia" to ((0xFFFFCD00L to 0xFF00843DL) to (0xFF00843DL to 0xFFFFCD00L)),
        "Cina" to ((0xFFDE2910L to 0xFFFFDE00L) to (0xFFF5F5F5L to 0xFFDE2910L)),
        "Russia" to ((0xFFF5F5F5L to 0xFF0039A6L) to (0xFFD52B1EL to 0xFFF5F5F5L)),
        "Svizzera" to ((0xFFD52B1EL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFD52B1EL)),
        "Austria" to ((0xFFED2939L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFED2939L)),
        "Danimarca" to ((0xFFC8102EL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFFC8102EL)),
        "Svezia" to ((0xFFFECC00L to 0xFF006AA7L) to (0xFF006AA7L to 0xFFFECC00L)),
        "Norvegia" to ((0xFFBA0C2FL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF00205BL)),
        "Rep. Ceca" to ((0xFFD7141AL to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF11457EL)),
        "Ucraina" to ((0xFFFFD500L to 0xFF005BBBL) to (0xFF005BBBL to 0xFFFFD500L)),
        "Uruguay" to ((0xFF7BAFD4L to 0xFF1A1A1AL) to (0xFFF5F5F5L to 0xFF7BAFD4L)),
        "Cile" to ((0xFFD52B1EL to 0xFF0039A6L) to (0xFFF5F5F5L to 0xFFD52B1EL)),
        "Colombia" to ((0xFFFCD116L to 0xFF003893L) to (0xFF003893L to 0xFFFCD116L)),
        "Paraguay" to ((0xFFD52B1EL to 0xFFF5F5F5L) to (0xFF0038A8L to 0xFFF5F5F5L)),
        "Perù" to ((0xFFF5F5F5L to 0xFFD91023L) to (0xFFD91023L to 0xFFF5F5F5L)),
        "Ecuador" to ((0xFFFFDD00L to 0xFF034EA2L) to (0xFF034EA2L to 0xFFFFDD00L)),
        "Camerun" to ((0xFF007A5EL to 0xFFCE1126L) to (0xFFFCD116L to 0xFF007A5EL)),
        "Costa d'Avorio" to ((0xFFF77F00L to 0xFFF5F5F5L) to (0xFFF5F5F5L to 0xFF009E60L)),
        "Ghana" to ((0xFFF5F5F5L to 0xFF1A1A1AL) to (0xFFCE1126L to 0xFFFCD116L)),
        "Algeria" to ((0xFFF5F5F5L to 0xFF006233L) to (0xFF006233L to 0xFFF5F5F5L))
    )

    /** Colori di maglia di una nazionale; per nazioni senza maglia tipica: bianco in casa, nero in trasferta. */
    fun colori(nazione: String, trasferta: Boolean): Pair<Long, Long> {
        val k = KIT[nazione] ?: return if (trasferta) 0xFF1A1A1AL to 0xFFF5F5F5L else 0xFFF5F5F5L to 0xFF1A1A1AL
        return if (trasferta) k.second else k.first
    }

    private fun simili(a: Long, b: Long): Boolean {
        fun ch(c: Long, s: Int) = ((c shr s) and 0xFF).toInt()
        val d = Math.abs(ch(a, 16) - ch(b, 16)) + Math.abs(ch(a, 8) - ch(b, 8)) + Math.abs(ch(a, 0) - ch(b, 0))
        return d < 150
    }

    /** Partita tra due nazionali: l'IA sceglie l'undici tra i convocati. */
    fun gioca(casa: Team, convCasa: List<Player>, trasf: Team, convTrasf: List<Player>, rng: Random): MatchReport {
        // Se le due maglie si somigliano, l'ospite scambia i due colori della sua maglia da trasferta
        val ospite = if (simili(casa.colorPrimary, trasf.colorPrimary))
            trasf.copy(colorPrimary = trasf.colorSecondary, colorSecondary = trasf.colorPrimary) else trasf
        return MatchEngine.simulate(casa, convCasa, ospite, convTrasf, rng = rng)
    }
}
