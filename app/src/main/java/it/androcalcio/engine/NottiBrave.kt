package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * Notti brave (lavoro 12): chi ha poca professionalità esce la sera, il giornale lo racconta, il giocatore perde
 * condizione e prende peso. Tu scegli come reagire; la reazione dipende dal carattere, dall'età e dall'esperienza.
 * I recidivi ("mele marce") non cambiano: dopo la terza volta spogliatoio, tifosi e dirigenza chiedono la cessione.
 * Solo calcoli e testi (nessun database nuovo): le recidive stanno in `stato`, chiave [KEY_RECIDIVE].
 */
object NottiBrave {
    const val KEY_RECIDIVE = "notti_recidive"
    const val KEY_ULTIMA = "notti_ultima"        // numero di partite giocate all'ultima notte brava
    const val PR_MAX = 50                         // sotto questa professionalità si esce la sera
    const val PARTITE_MIN = 3                     // almeno 3 partite fra due notti brave (circa 1-2 al mese)
    const val CHANCE = 30                         // % a partita, se c'è qualcuno che può uscire
    const val RECIDIVE_CESSIONE = 3

    /** Cosa succede subito, qualunque scelta tu faccia (decisione 148). */
    data class Effetto(val condizione: Int, val pesoDecimi: Int)

    data class Notte(val giocatore: Player, val effetto: Effetto, val evento: Evento, val recidive: Int)

    fun decodeRecidive(s: String?): Map<Long, Int> = s.orEmpty().split(";").mapNotNull {
        val kv = it.split(":"); val id = kv.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
        id to (kv.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null)
    }.toMap()

    fun encodeRecidive(m: Map<Long, Int>): String = m.filterValues { it > 0 }.entries.joinToString(";") { "${it.key}:${it.value}" }

    private fun cognome(p: Player) = p.name.substringAfterLast(' ')

    /** Chi può uscire: sano, con professionalità bassa; più è bassa più è probabile. */
    fun candidato(rosa: List<Player>, delta: Map<Long, IntArray>, rng: Random): Player? {
        val pesi = rosa.filter { it.injuredRounds == 0 && it.role != "" }.map { it to (PR_MAX - Mente.valore(it, delta, Mente.Attr.PRO)) }
            .filter { it.second > 0 }
        if (pesi.isEmpty()) return null
        var r = rng.nextInt(pesi.sumOf { it.second })
        for ((p, w) in pesi) { r -= w; if (r < 0) return p }
        return pesi.last().first
    }

    /** Giocatori molto giovani reagiscono di più, i veterani meno. */
    private fun eta(p: Player, v: Int): Int = when { p.age >= 31 -> v / 2; p.age <= 21 -> v * 3 / 2; else -> v }

    /** Variazione di morale per una reazione, secondo il carattere (tabella base) e l'età. */
    fun reazione(p: Player, base: Map<Personalita.Tipo, Int>): Int = eta(p, base[Personalita.tipo(p)] ?: 0)

    private val RICHIAMO = mapOf(Personalita.Tipo.PROFESSIONISTA to 3, Personalita.Tipo.LEADER to 2, Personalita.Tipo.AMBIZIOSO to -2,
        Personalita.Tipo.MERCENARIO to -3, Personalita.Tipo.SENSIBILE to -6, Personalita.Tipo.FEDELE to 4)
    private val MULTA = mapOf(Personalita.Tipo.PROFESSIONISTA to -2, Personalita.Tipo.LEADER to -4, Personalita.Tipo.AMBIZIOSO to -6,
        Personalita.Tipo.MERCENARIO to -10, Personalita.Tipo.SENSIBILE to -8, Personalita.Tipo.FEDELE to -3)
    private val FUORI = mapOf(Personalita.Tipo.PROFESSIONISTA to -8, Personalita.Tipo.LEADER to -10, Personalita.Tipo.AMBIZIOSO to -16,
        Personalita.Tipo.MERCENARIO to -12, Personalita.Tipo.SENSIBILE to -14, Personalita.Tipo.FEDELE to -9)

    private val FRASI = listOf(
        "«%s fino alle 4 in discoteca, poi in campo»: il giornale lo ha scoperto.",
        "«Cena e nottata fuori per %s alla vigilia»: le foto girano sui social.",
        "«%s al compleanno di un amico fino all'alba»: la voce è arrivata allo spogliatoio.",
        "«%s fotografato all'uscita di un locale»: l'allenamento di stamattina non è stato dei migliori.")

    fun cessione(p: Player): Evento = Evento("Si chiede la cessione di ${cognome(p)}",
        "${p.name} ha combinato troppi guai: lo spogliatoio, i tifosi e la dirigenza chiedono di venderlo.", listOf(p.id), listOf(
            Scelta("Lo metto fuori rosa e lo vendo", morale = -10, clima = 4, tifosi = 2, fiducia = 2, fuoriRosa = true,
                esito = "${cognome(p)} è fuori rosa: puoi cederlo dal Mercato."),
            Scelta("Lo tengo, ultima possibilità", morale = 4, clima = -4, tifosi = -3, fiducia = -3,
                esito = "Lo spogliatoio non è d'accordo, ma ti dà fiducia.")))

    /**
     * Prepara la notte brava: l'effetto immediato, e l'evento con le scelte. [capitano] è chi può parlare al giocatore.
     * Alla terza recidiva (con professionalità bassa) arriva invece la richiesta di cessione.
     */
    fun genera(p: Player, delta: Map<Long, IntArray>, recidivePrima: Int, capitano: Player?, rng: Random): Notte {
        val pr = Mente.valore(p, delta, Mente.Attr.PRO)
        val effetto = Effetto(condizione = if (pr < 30) -20 else -10, pesoDecimi = 5)
        val rec = recidivePrima + 1
        if (rec >= RECIDIVE_CESSIONE && pr < 40) return Notte(p, effetto, cessione(p), 0)
        val dice = FRASI[rng.nextInt(FRASI.size)].format(cognome(p))
        val testo = "$dice ${if (rng.nextBoolean()) "Stamattina è arrivato in ritardo." else "Ha saltato la rifinitura."} " +
            (if (rec > 1) "Non è la prima volta (${rec}ª)." else "")
        val cap = capitano?.takeIf { it.id != p.id }
        val scelte = buildList {
            add(Scelta("Richiamo in privato", morale = reazione(p, RICHIAMO), clima = 1, esito = "Parlato a quattro occhi con ${cognome(p)}."))
            add(Scelta("Multa del 10% dello stipendio mensile", morale = reazione(p, MULTA), clima = 1, multaPct = 10,
                esito = "Multa a ${cognome(p)}."))
            add(Scelta("Multa del 25% dello stipendio mensile", morale = reazione(p, MULTA) * 2, clima = 2, multaPct = 25,
                esito = "Multa pesante a ${cognome(p)}."))
            add(Scelta("Fuori rosa: non gioca la prossima", morale = reazione(p, FUORI), clima = 3, tifosi = 1, fuoriRosa = true,
                esito = "${cognome(p)} resta fuori dagli undici."))
            if (cap != null) {
                val lea = Mente.valore(cap, delta, Mente.Attr.LEA)
                add(Scelta("Gli parla il capitano (${cognome(cap)})", morale = ((lea - 50) / 10).coerceIn(-2, 6), clima = 1,
                    esito = if (lea >= 60) "${cognome(cap)} lo ha convinto." else "${cognome(cap)} non ha molta autorità su di lui."))
            }
            add(Scelta("Lascio correre", morale = 2, clima = -4, tifosi = -1, esito = "Lo spogliatoio nota che a lui è permesso tutto."))
        }
        return Notte(p, effetto, Evento("Notte brava: ${cognome(p)}", testo.trim(), listOf(p.id), scelte), rec)
    }

    /** Multa in euro: percentuale dello stipendio mensile (stipendio annuo / 12). */
    fun multa(stipendioAnnuo: Long, pct: Int): Long = stipendioAnnuo / 12 * pct / 100
}
