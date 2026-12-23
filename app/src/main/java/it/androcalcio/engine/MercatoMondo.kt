package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import kotlin.random.Random

/**
 * Lavoro 5 (mercato stile PC Calcio 7): lista vendite aperta a tutto il mondo, offerte dei club
 * (anche per chi non è in vendita, solo a mercato aperto, valide 3 giorni), contropartite fino a 2
 * giocatori più soldi, trattativa prima col club (Marco) e poi col giocatore, visite mediche.
 * Solo funzioni pure: lo stato si salva nelle chiavi KEY_* (anche nell'export).
 */
object MercatoMondo {
    const val KEY_LISTA = "mm_lista"          // giocatori messi in vendita: id:prezzo;...
    const val KEY_OFFERTE = "mm_offerte"      // offerte ricevute
    const val KEY_CONTRO = "mm_contro_"       // + id del giocatore che compri: contropartite offerte (id,id)
    const val GIORNI_VALIDITA = 3
    const val MAX_CONTROPARTITE = 2

    // ---------------- Lista vendite ----------------
    fun decodeLista(s: String?): Map<Long, Long> = s.orEmpty().split(";").mapNotNull {
        val c = it.split(":"); val id = c.getOrNull(0)?.toLongOrNull(); val p = c.getOrNull(1)?.toLongOrNull()
        if (id == null || p == null) null else id to p
    }.toMap()
    fun encodeLista(m: Map<Long, Long>) = m.entries.joinToString(";") { "${it.key}:${it.value}" }

    /** Prezzo proposto quando metti in vendita: il valore di mercato arrotondato. */
    fun prezzoSuggerito(p: Player): Long = arrotonda(Market.value(p))

    // ---------------- Offerte ricevute ----------------
    enum class Fase(val testo: String) {
        NUOVA("Da decidere"),
        CONTRO("Hai chiesto di più: risposta domani"),
        GIOCATORE("Il club tratta con il giocatore: risposta domani"),
        CHIUSA("Chiusa")
    }

    data class Offerta(
        val id: Long, val playerId: Long, val clubId: Long,
        val soldi: Long, val contropartite: List<Long>,
        val massimo: Long,            // soldi massimi che il club è disposto a mettere (nascosto)
        val scade: Long,              // epochDay
        val fase: Fase = Fase.NUOVA,
        val richiesta: Long = 0L,     // soldi chiesti da Marco nella controproposta
        val rilanci: Int = 0,         // controproposte già fatte (massimo 2)
        val inVendita: Boolean = false,
        val nota: String = ""         // esito o motivo della chiusura
    )

    private const val SEP = "§"
    fun encode(l: List<Offerta>) = l.joinToString(SEP) { o ->
        listOf(o.id, o.playerId, o.clubId, o.soldi, o.contropartite.joinToString(","), o.massimo, o.scade, o.fase.name,
            o.richiesta, o.rilanci, if (o.inVendita) 1 else 0, o.nota.replace("|", "/").replace(SEP, "")).joinToString("|")
    }
    fun decode(s: String?): List<Offerta> = s.orEmpty().split(SEP).mapNotNull { r ->
        val c = r.split("|"); if (c.size < 12) return@mapNotNull null
        val id = c[0].toLongOrNull() ?: return@mapNotNull null
        Offerta(id, c[1].toLongOrNull() ?: return@mapNotNull null, c[2].toLongOrNull() ?: return@mapNotNull null,
            c[3].toLongOrNull() ?: 0L, c[4].split(",").mapNotNull { it.toLongOrNull() },
            c[5].toLongOrNull() ?: 0L, c[6].toLongOrNull() ?: 0L,
            runCatching { Fase.valueOf(c[7]) }.getOrDefault(Fase.CHIUSA),
            c[8].toLongOrNull() ?: 0L, c[9].toIntOrNull() ?: 0, c[10] == "1", c[11])
    }

    /** Valore che un club dà a una contropartita: 90% del valore di mercato; infortunati e 33+ anni molto meno. */
    fun valoreContropartita(p: Player): Long {
        val f = when { p.injuredRounds > 0 -> 0.5; p.age >= 33 -> 0.6; else -> 0.9 }
        return (Market.value(p) * f).toLong()
    }

    /** Valore totale di un'offerta: soldi più le contropartite. */
    fun valoreTotale(soldi: Long, contro: List<Player>): Long = soldi + contro.sumOf { valoreContropartita(it) }

    /** Probabilità al giorno che arrivi un'offerta (poche: circa 1-2 a settimana, di più con giocatori in vendita). */
    fun probGiorno(inVendita: Int): Double = (0.17 + 0.08 * inVendita.coerceAtMost(4)).coerceAtMost(0.5)

    /** Peso del giocatore come bersaglio: chi è in vendita e i più forti attirano di più. */
    fun pesoBersaglio(p: Player, inVendita: Boolean): Double =
        (if (inVendita) 4.0 else 1.0) * Math.pow(1.08, (p.overall - 60).toDouble()).coerceAtLeast(0.2) * (if (p.injuredRounds > 0) 0.3 else 1.0)

    /** Il club può essere interessato: non il tuo, non All Star, giocatore utile alla rosa, soldi sufficienti. */
    fun clubAdatto(t: Team, mediaRosa: Double, p: Player, soldi: Long, mia: Long): Boolean =
        t.id != mia && !AllStar.isAllStar(t) && t.budget >= soldi && p.overall >= mediaRosa - 3 && p.overall <= mediaRosa + 12

    /**
     * Crea un'offerta di [club] per [p]. Chi è in vendita riceve tra l'80% e il 105% del prezzo chiesto;
     * chi non è in vendita tra il 105% e il 130% del valore (il club deve convincerti). A volte (30%)
     * il club mette dentro 1 o 2 giocatori della sua rosa e toglie il loro valore dai soldi.
     */
    fun crea(id: Long, p: Player, club: Team, rosaClub: List<Player>, prezzoLista: Long?, oggi: Long, rng: Random): Offerta? {
        val base = prezzoLista ?: Market.value(p)
        val quota = if (prezzoLista != null) rng.nextDouble(0.80, 1.05) else rng.nextDouble(1.05, 1.30)
        val totale = (base * quota).toLong()
        val candidati = rosaClub.filter { it.injuredRounds == 0 && it.role != "P" && valoreContropartita(it) < totale * 6 / 10 }
        val contro = if (rosaClub.size > Market.MIN_SQUAD + 2 && candidati.isNotEmpty() && rng.nextInt(100) < 30)
            candidati.shuffled(rng).take(if (rng.nextInt(100) < 35) 2 else 1)
                .takeIf { c -> c.sumOf { valoreContropartita(it) } < totale * 7 / 10 } ?: emptyList()
        else emptyList()
        val soldi = arrotonda((totale - contro.sumOf { valoreContropartita(it) }).coerceAtLeast(0L))
        if (soldi > club.budget) return null
        val massimo = arrotonda(minOf(club.budget, (soldi * rng.nextDouble(1.08, 1.22)).toLong()))
        return Offerta(id, p.id, club.id, soldi, contro.map { it.id }, massimo, oggi + GIORNI_VALIDITA, inVendita = prezzoLista != null)
    }

    /** Risposta del club alla tua controproposta: accetta fino al suo massimo, altrimenti rilancia a metà strada o si ritira. */
    sealed class Risposta {
        data class Accetta(val soldi: Long) : Risposta()
        data class Rilancia(val soldi: Long) : Risposta()
        object Ritira : Risposta()
    }
    fun rispondi(o: Offerta, rng: Random): Risposta = when {
        o.richiesta <= o.massimo -> Risposta.Accetta(o.richiesta)
        o.richiesta <= o.massimo * 13 / 10 && o.rilanci < 2 && rng.nextInt(100) < 70 -> Risposta.Rilancia(o.massimo)
        else -> Risposta.Ritira
    }

    /**
     * Il giocatore accetta il trasferimento? Va volentieri in una squadra più forte o più ricca;
     * chi ha il morale basso o non gioca parte più facilmente; i 30+ anni meno esigenti.
     */
    fun giocatoreAccetta(p: Player, forzaMia: Int, forzaClub: Int, budgetMio: Long, budgetClub: Long, rng: Random): Boolean {
        var prob = 0.55 + (forzaClub - forzaMia) * 0.05
        if (budgetClub > budgetMio) prob += 0.1
        if (p.morale < 40) prob += 0.2
        if (!p.starter) prob += 0.1
        if (p.age >= 30) prob += 0.1
        return rng.nextDouble() < prob.coerceIn(0.1, 0.95)
    }

    /**
     * Rifiuti l'offerta di un club più forte per un giocatore non in vendita: a volte (non sempre) ci resta male.
     * Solo se il club è almeno 3 punti più forte; più è forte e più il giocatore è giovane, più è probabile (max 60%).
     */
    fun probDelusione(p: Player, forzaMia: Int, forzaClub: Int): Double {
        val diff = forzaClub - forzaMia
        if (diff < 3) return 0.0
        return (0.25 + 0.04 * (diff - 3) + (if (p.age < 27) 0.15 else 0.0)).coerceAtMost(0.6)
    }
    const val MORALE_DELUSIONE = 8

    // ---------------- Visite mediche ----------------
    /** Il giocatore ha un problema fisico che le visite possono scoprire: infortunato o molto fragile (70+). */
    fun problemaFisico(p: Player): Boolean = p.injuredRounds > 0 || Fisio.fragilita(p) >= 70

    /**
     * Probabilità che il medico scopra il problema. Con il tuo fisioterapista (abilità 1..99) quando compri;
     * senza fisioterapista (-1) il 30%. Quando vendi, il club che compra scopre il 60%.
     */
    fun probScoperta(abilitaFisio: Int): Double = if (abilitaFisio < 0) 0.30 else 0.40 + 0.55 * abilitaFisio.coerceIn(0, 99) / 99.0
    const val PROB_SCOPERTA_ALTRI = 0.60

    /** Esito della visita: true = superata. Chi non ha problemi la supera sempre. */
    fun visitaSuperata(p: Player, probScoperta: Double, rng: Random): Boolean = !problemaFisico(p) || rng.nextDouble() >= probScoperta

    fun motivoVisita(p: Player): String = when {
        p.injuredRounds > 0 -> "infortunio in corso"
        else -> "fisico fragile, rischio di ricadute"
    }

    // ---------------- Acquisti con contropartite ----------------
    fun decodeContro(s: String?): List<Long> = s.orEmpty().split(",").mapNotNull { it.toLongOrNull() }.take(MAX_CONTROPARTITE)
    fun encodeContro(l: List<Long>) = l.take(MAX_CONTROPARTITE).joinToString(",")

    /** Una contropartita che il club non vuole: portiere che lascerebbe il club senza, infortunato. Null = va bene. */
    fun controRifiutata(mie: List<Player>, loro: Player): String? = when {
        mie.size > MAX_CONTROPARTITE -> "Al massimo $MAX_CONTROPARTITE giocatori nell'offerta."
        mie.any { it.injuredRounds > 0 } -> "${mie.first { it.injuredRounds > 0 }.name} è infortunato: il club non lo vuole."
        mie.any { it.id == loro.id } -> "Non puoi offrire il giocatore che vuoi comprare."
        else -> null
    }

    fun arrotonda(v: Long): Long = if (v >= 1_000_000L) v / 100_000L * 100_000L else v / 10_000L * 10_000L
}
