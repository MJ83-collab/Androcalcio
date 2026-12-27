package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Centro Pro: funzioni da gestionale moderno (dati avanzati, fair play, carichi, giovani, avversario,
 * discorsi, promesse, eventi). Tutto puro e deterministico, quindi verificabile con test.
 */
object GestionalePro {

    // ---- 1. Dati avanzati del giocatore (stime dai parametri e dalle presenze) ----
    data class Avanzati(val tiri: Int, val xg: Double, val passChiave: Int, val recuperi: Int) {
        fun differenza(gol: Int) = gol - xg
    }

    fun avanzati(p: Player, presenze: Int, gol: Int): Avanzati {
        val pesoTiro = when (p.role) { "A" -> 3.4; "C" -> 1.5; "D" -> 0.5; else -> 0.0 }
        val tiri = (presenze * pesoTiro * (0.6 + Scala.piena(p.ti) / 150.0)).roundToInt().coerceAtLeast(gol)
        val xg = tiri * (0.06 + Scala.piena(p.fi) / 1200.0)
        val pesoChiave = when (p.role) { "C" -> 1.7; "A" -> 1.0; "D" -> 0.5; else -> 0.05 }
        val chiave = (presenze * pesoChiave * (0.3 + (p.pa + p.qu) / 250.0)).roundToInt()
        val pesoRec = when (p.role) { "D" -> 5.5; "C" -> 4.5; "A" -> 2.0; else -> 1.0 }
        val rec = (presenze * pesoRec * (0.5 + (p.en + p.re) / 200.0)).roundToInt()
        return Avanzati(tiri, xg, chiave, rec)
    }

    // ---- 5. Fair play finanziario ----
    enum class Fascia(val nome: String) { VERDE("Regolare"), GIALLA("A rischio"), ROSSA("Sanzione") }

    data class Ffp(val monte: Long, val tetto: Long, val percento: Int, val fascia: Fascia, val multa: Long, val daTagliare: Long)

    /** Confronta il monte ingaggi col tetto. Tetto 0 = nessun tetto fissato: si usa il 110% del monte attuale. */
    fun ffp(rosa: List<Player>, tetto: Long): Ffp {
        val monte = rosa.sumOf { it.salary }
        val t = if (tetto > 0) tetto else (monte * 1.1).toLong()
        val pct = if (t <= 0L) 0 else (monte * 100 / t).toInt()
        val fascia = when { pct <= 90 -> Fascia.VERDE; pct <= 100 -> Fascia.GIALLA; else -> Fascia.ROSSA }
        val eccesso = (monte - t).coerceAtLeast(0L)
        return Ffp(monte, t, pct, fascia, (eccesso * 0.5).toLong(), eccesso)
    }

    /** I tre contratti meno convenienti: stipendio alto rispetto alla qualità. */
    fun contrattiDaTagliare(rosa: List<Player>): List<Player> =
        rosa.sortedByDescending { it.salary.toDouble() / it.overall.coerceAtLeast(1) }.take(3)

    // ---- 8. Carichi di allenamento e rischio infortuni ----
    enum class Carico(val nome: String, val fattore: Double, val crescita: Int) {
        LEGGERO("Leggero", 0.6, 0), MEDIO("Medio", 1.0, 1), INTENSO("Intenso", 1.5, 2)
    }

    fun carico(codice: String?): Carico = Carico.values().firstOrNull { it.name == codice } ?: Carico.MEDIO

    /** Rischio infortunio 1..95 nella prossima settimana. */
    fun rischio(p: Player, c: Carico): Int {
        val stanchezza = (100 - p.condition) * 0.5
        val eta = (p.age - 28).coerceAtLeast(0) * 2.0
        val forma = (100 - p.fo) * 0.2
        val base = Infortuni.fattoreRischio(p).coerceIn(0.5, 2.0)
        return ((8 + stanchezza + eta + forma) * base * c.fattore).roundToInt().coerceIn(1, 95)
    }

    // ---- 9. Piani personali dei giovani e mentore ----
    enum class Piano(val nome: String, val nota: String) {
        TECNICA("Tecnica", "Più qualità e passaggio"),
        FISICO("Fisico", "Più velocità e resistenza"),
        MENTALE("Mentalità", "Più costanza e morale")
    }

    fun piano(codice: String?): Piano? = Piano.values().firstOrNull { it.name == codice }

    fun giovani(rosa: List<Player>): List<Player> =
        rosa.filter { it.age <= 21 && it.potential > it.overall }.sortedByDescending { it.potential - it.overall }

    /** Il mentore è un veterano dello stesso ruolo, almeno forte quanto il giovane. */
    fun mentore(giovane: Player, rosa: List<Player>): Player? =
        rosa.filter { it.id != giovane.id && it.role == giovane.role && it.age >= 27 && it.overall >= giovane.overall }
            .maxByOrNull { it.overall + it.morale / 10 }

    /**
     * Probabilità (%) per partita di guadagnare un punto di abilità.
     * Senza piano 4, con un piano 6 più il carico. Il mentore accelera del 25%.
     */
    fun probCrescita(p: Player, conPiano: Boolean, conMentore: Boolean, c: Carico = Carico.MEDIO): Double {
        if (p.overall >= p.potential) return 0.0
        val base = if (conPiano) 6 + c.crescita else 4
        return base * (if (conMentore) 1.25 else 1.0)
    }

    /** "5" oppure "8,8": una cifra decimale solo se serve. */
    fun percento(v: Double): String {
        val d = Math.round(v * 10)
        return if (d % 10 == 0L) "${d / 10}" else "${d / 10},${d % 10}"
    }

    // ---- 10. Avversario: punti deboli e consiglio del vice ----
    fun puntiDeboli(xi: List<Player>): List<String> {
        if (xi.isEmpty()) return emptyList()
        fun media(ruoli: Set<String>, f: (Player) -> Int): Double? =
            xi.filter { it.role in ruoli }.map(f).takeIf { it.isNotEmpty() }?.average()
        val l = mutableListOf<String>()
        media(setOf("D")) { it.ve }?.let { if (it < 43) l += "Difesa lenta: punta sul contropiede e sui lanci lunghi." }
        media(setOf("P")) { it.gm }?.let { if (it < 40) l += "Portiere insicuro: tira da fuori area." }
        media(setOf("C")) { it.en }?.let { if (it < 40) l += "Centrocampo poco fisico: pressa alto e vinci i contrasti." }
        media(setOf("A")) { it.fi }?.let { if (it < 40) l += "Attacco poco concreto: concede poco, difendi con ordine." }
        if (xi.map { it.age }.average() > 31) l += "Squadra anziana: soffre nel finale, tieni forze fresche per il secondo tempo."
        if (xi.map { it.morale }.average() < 50) l += "Morale basso: un gol presto può metterli in crisi."
        if (xi.map { it.re }.average() < 37) l += "Poca resistenza: alza il ritmo dopo l'intervallo."
        return l
    }

    fun consiglioVice(deboli: List<String>): String = when {
        deboli.isEmpty() -> "Nessun punto debole evidente: gioca il tuo calcio e non sbagliare."
        deboli.size == 1 -> "Il vice consiglia: ${deboli[0].substringBefore(':').lowercase()} è il punto su cui spingere."
        else -> "Il vice consiglia di insistere su due cose: ${deboli[0].substringBefore(':').lowercase()} e ${deboli[1].substringBefore(':').lowercase()}."
    }

    // ---- 13. Discorsi all'intervallo ----
    enum class Discorso(val nome: String, val nota: String) {
        CARICA("Carica", "Alza l'energia"), CALMA("Calma", "Tieni la testa fredda"),
        DURO("Duro", "Scuoti la squadra"), FIDUCIA("Fiducia", "Credi nei tuoi")
    }

    /** Variazione di morale (-4..+6) in base al discorso e al punteggio dell'intervallo. */
    fun effettoDiscorso(d: Discorso, golFatti: Int, golSubiti: Int, rng: Random): Int {
        val base = when {
            golFatti < golSubiti -> when (d) { Discorso.DURO -> 4; Discorso.CARICA -> 3; Discorso.FIDUCIA -> 2; Discorso.CALMA -> 1 }
            golFatti > golSubiti -> when (d) { Discorso.CALMA -> 3; Discorso.FIDUCIA -> 3; Discorso.CARICA -> 1; Discorso.DURO -> -3 }
            else -> when (d) { Discorso.CARICA -> 3; Discorso.FIDUCIA -> 2; Discorso.CALMA -> 2; Discorso.DURO -> 0 }
        }
        return (base + rng.nextInt(-1, 2)).coerceIn(-4, 6)
    }

    // ---- 16. Promesse alla stampa ----
    data class Promessa(val id: Int, val testo: String, val posMax: Int, val scadenza: Int, val stato: Int = 0) {
        // stato: 0 aperta, 1 mantenuta, 2 tradita
        val aperta get() = stato == 0
    }

    val PROMESSE_POSSIBILI = listOf(
        Triple("Finiremo nei primi 10", 10, 8), Triple("Finiremo nei primi 5", 5, 12),
        Triple("Lotteremo per il titolo", 2, 15), Triple("Ci salveremo senza paura", 14, 8)
    )

    fun encodePromesse(l: List<Promessa>) = l.joinToString("§") { "${it.id}|${it.testo}|${it.posMax}|${it.scadenza}|${it.stato}" }

    fun decodePromesse(s: String?): List<Promessa> = s.orEmpty().split("§").mapNotNull { r ->
        val c = r.split("|")
        if (c.size < 5) null else Promessa(c[0].toIntOrNull() ?: return@mapNotNull null, c[1], c[2].toIntOrNull() ?: return@mapNotNull null,
            c[3].toIntOrNull() ?: return@mapNotNull null, c[4].toIntOrNull() ?: 0)
    }

    /** Verifica le promesse scadute: mantenuta se la posizione è entro il limite. Ritorna le promesse aggiornate. */
    fun verifica(l: List<Promessa>, giornata: Int, posizione: Int?): List<Promessa> =
        l.map { p ->
            if (!p.aperta || posizione == null || giornata < p.scadenza) p
            else p.copy(stato = if (posizione <= p.posMax) 1 else 2)
        }

    // ---- 17. Carriera dell'allenatore: interesse delle nazionali ----
    data class OffertaNazionale(val nazione: String, val motivo: String)

    fun interesseNazionali(reputazione: Int, titoli: Int, coppe: Int): List<OffertaNazionale> {
        val punti = reputazione + titoli * 8 + coppe * 4
        val l = mutableListOf<OffertaNazionale>()
        if (punti >= 60) l += OffertaNazionale("Nazionale giovanile", "Hanno visto il lavoro con i giovani")
        if (punti >= 90) l += OffertaNazionale("Nazionale B", "Il tuo curriculum li ha convinti")
        if (punti >= 130) l += OffertaNazionale("Nazionale maggiore", "Sei tra i candidati al ruolo di CT")
        return l
    }

    // ---- 15. Umore dei tifosi sui social ----
    fun umore(tifosi: Int, clima: Int, fiducia: Int): Int = ((tifosi + clima + fiducia) / 3.0).roundToInt().coerceIn(0, 100)

    fun reazioni(umore: Int): List<String> = when {
        umore >= 75 -> listOf("@CurvaViva: Quest'anno ci credo. Ho già preso l'abbonamento per tutta la famiglia.",
            "@BarSport: Il mister ha il campo in mano. Chi lo critica non guarda le partite.")
        umore >= 50 -> listOf("@CurvaViva: Una squadra normale. Normale vuol dire che sabato litigo con mio cognato.",
            "@BarSport: Si può fare di più, ma non si può fare di meno.")
        umore >= 30 -> listOf("@CurvaViva: Il morale è sotto i tacchi. Serve una scossa, e presto.",
            "@BarSport: Il presidente guarda i conti, i tifosi guardano il vuoto.")
        else -> listOf("@CurvaViva: Contestazione. Domenica sciarpe giù e striscione in curva.",
            "@BarSport: Ci vuole un miracolo. O un nuovo allenatore.")
    }

    // ---- 19. Stadio di proprietà: eventi ----
    enum class Evento(val nome: String, val costo: Long, val incassoPerPosto: Int, val tifosi: Int, val minCapienza: Int) {
        CONCERTO("Concerto estivo", 150_000L, 28, 1, 15_000),
        FESTA("Festa del club", 20_000L, 6, 3, 0),
        TORNEO("Torneo giovanile", 40_000L, 9, 2, 5_000),
        VISITE("Tour dello stadio", 10_000L, 4, 1, 0)
    }

    fun incassoEvento(e: Evento, capienza: Int, reputazione: Int): Long =
        (capienza.toLong() * e.incassoPerPosto * (0.6 + reputazione / 100.0)).toLong()

    fun utileEvento(e: Evento, capienza: Int, reputazione: Int): Long = incassoEvento(e, capienza, reputazione) - e.costo

    fun disponibile(e: Evento, capienza: Int) = capienza >= e.minCapienza
}
