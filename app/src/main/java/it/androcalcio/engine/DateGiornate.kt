package it.androcalcio.engine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Date delle giornate di campionato (miglioria 18, scelta di Marco 08/12): si parte a metà agosto, una giornata a
 * settimana; quattro soste per le nazionali (settembre, ottobre, novembre, marzo: una settimana prima delle giornate
 * [SOSTE]) e una settimana di Natale prima della giornata [NATALE]. Con 38 giornate si finisce verso il 7 giugno.
 */
object DateGiornate {
    /**
     * Giornate precedute da una sosta per le nazionali (in quella settimana giocano le nazionali). Scelte perché
     * nessuna coppa giochi a metà settimana durante la sosta (cioè dopo la giornata prima: 1, 6, 11, 29 sono liberi).
     * Con l'inizio a metà agosto: fine agosto, inizio ottobre, metà novembre, inizio aprile.
     */
    val SOSTE = setOf(2, 7, 12, 30)
    /** Giornata che riprende dopo la settimana di Natale. */
    const val NATALE = 17

    /** Settimane di pausa prima della giornata [giornata]. */
    fun pause(giornata: Int): Int = SOSTE.count { it <= giornata } + (if (giornata >= NATALE) 1 else 0)

    private val MESI = listOf("gen", "feb", "mar", "apr", "mag", "giu", "lug", "ago", "set", "ott", "nov", "dic")
    private val GIORNI = listOf("lun", "mar", "mer", "gio", "ven", "sab", "dom")

    /** Data della giornata [giornata] (da 1) nella stagione che inizia nell'anno [anno]. */
    fun data(anno: Int, giornata: Int): LocalDate {
        val inizio = LocalDate.of(anno, 8, 17).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val g = giornata.coerceAtLeast(1)
        return inizio.plusWeeks((g - 1 + pause(g)).toLong())
    }

    /** La domenica della sosta prima della giornata [giornata] (null se non c'è sosta prima). */
    fun dataSosta(anno: Int, giornata: Int): LocalDate? = if (giornata in SOSTE) data(anno, giornata).minusWeeks(1) else null

    /** Es. "dom 30 ago". */
    fun breve(d: LocalDate): String = "${GIORNI[d.dayOfWeek.value - 1]} ${d.dayOfMonth} ${MESI[d.monthValue - 1]}"

    /** Lavoro 115: data breve della giornata, es. "dom 30 ago" (al posto di "giornata N"). */
    fun giorno(anno: Int, giornata: Int): String = breve(data(anno, giornata))

    /** Es. "30 ago" (riquadri stretti). */
    fun corta(anno: Int, giornata: Int): String = giorno(anno, giornata).substringAfter(' ')

    /** Es. "dom 30 ago 2026". */
    fun testo(anno: Int, giornata: Int): String {
        val d = data(anno, giornata)
        return "${GIORNI[d.dayOfWeek.value - 1]} ${d.dayOfMonth} ${MESI[d.monthValue - 1]} ${d.year}"
    }

    /** Anno di inizio da una stagione come "2026/27"; 2026 se non leggibile. */
    fun anno(stagione: String): Int = stagione.take(4).toIntOrNull() ?: 2026
}
