package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Tutoraggio stile Football Manager: un compagno che fa già un ruolo lo insegna a un altro giocatore.
 * Conta solo il tempo (giorni di calendario), non le partite giocate insieme. Se il tutor non c'è
 * (ceduto, infortunato, fuori squadra) il conteggio si ferma e resta salvato; riprende col tutor tornato
 * o con un altro tutor per lo stesso ruolo. Cambiando ruolo il conteggio riparte da zero.
 * Nel gioco si impara un solo ruolo extra: serve non averne già. Colonne: tutorId, tutorRuolo, tutorPartite (= giorni fatti).
 */
object Tutoraggio {
    const val GIORNI = 90               // circa mezza stagione
    const val AFF_TUTOR_MIN = 80        // il tutor deve fare il ruolo almeno all'80%
    const val AFF_INIZIALE = 50         // affinità del ruolo appena imparato

    data class Opzione(val tutor: Player, val ruolo: String, val aff: Int)

    /** Il giocatore può avere un tutor solo se non ha già un ruolo extra. */
    fun puoImparare(p: Player) = p.ruoliExtra.isEmpty()

    private fun conosce(p: Player, r: String) = RuoliExtra.affinita(p, r) != null

    /** Tutor possibili tra i compagni: (compagno, ruolo che sa fare ad almeno l'80% e che [p] non conosce), migliori prima. */
    fun opzioni(p: Player, rosa: List<Player>): List<Opzione> {
        if (!puoImparare(p)) return emptyList()
        return rosa.filter { it.id != p.id && it.teamId == p.teamId }.flatMap { t ->
            (listOf(t.pos, t.sec2, t.sec3, t.sec4) + RuoliExtra.decode(t.ruoliExtra).keys).filter { it.isNotEmpty() }.distinct()
                .mapNotNull { r -> val a = RuoliExtra.affinita(t, r) ?: return@mapNotNull null
                    if (a >= AFF_TUTOR_MIN && !conosce(p, r)) Opzione(t, r, a) else null }
        }.sortedWith(compareByDescending<Opzione> { it.aff }.thenBy { it.tutor.name }).take(15)
    }

    /** Assegna il tutor: stesso ruolo = il conteggio resta (FM), ruolo diverso = riparte da 0. */
    fun assegna(p: Player, tutor: Player, ruolo: String): Player =
        p.copy(tutorId = tutor.id, tutorRuolo = ruolo, tutorPartite = if (p.tutorRuolo == ruolo) p.tutorPartite else 0)

    /** Toglie il tutor tenendo i giorni già fatti: se poi si riassegna lo stesso ruolo si riparte da lì. */
    fun togli(p: Player): Player = p.copy(tutorId = 0)

    /** Il tutor sta insegnando oggi? Deve essere in rosa, non infortunato e fare ancora il ruolo. */
    fun attivo(p: Player, rosa: Map<Long, Player>): Boolean {
        if (p.tutorId == 0L || p.tutorRuolo.isEmpty()) return false
        val t = rosa[p.tutorId] ?: return false
        return t.teamId == p.teamId && t.injuredRounds == 0 && (RuoliExtra.affinita(t, p.tutorRuolo) ?: 0) >= AFF_TUTOR_MIN
    }

    /** Fa passare [giorni] giorni: i giocatori col tutor attivo avanzano; a [GIORNI] imparano il ruolo (extra, al 50%). */
    fun avanza(rosa: List<Player>, giorni: Int): List<Player> {
        if (giorni <= 0 || rosa.none { it.tutorId != 0L }) return rosa
        val per = rosa.associateBy { it.id }
        return rosa.map { p ->
            if (p.tutorId == 0L || !attivo(p, per)) return@map p
            if (conosce(p, p.tutorRuolo) || !puoImparare(p)) return@map p.copy(tutorId = 0L, tutorRuolo = "", tutorPartite = 0)
            val n = p.tutorPartite + giorni
            if (n < GIORNI) p.copy(tutorPartite = n)
            else p.copy(ruoliExtra = RuoliExtra.encode(mapOf(p.tutorRuolo to AFF_INIZIALE)), tutorId = 0L, tutorRuolo = "", tutorPartite = 0)
        }
    }

    /** Testo per la scheda: stato del tutoraggio, o null se non c'è. */
    fun testo(p: Player, rosa: Map<Long, Player>): String? {
        if (p.tutorRuolo.isEmpty()) return null
        val t = rosa[p.tutorId]
        val perc = (p.tutorPartite * 100 / GIORNI).coerceIn(0, 100)
        val stato = when {
            p.tutorId == 0L -> "senza tutor: in pausa"
            t == null || t.teamId != p.teamId -> "tutor non più in squadra: in pausa"
            t.injuredRounds > 0 -> "tutor infortunato: in pausa"
            (RuoliExtra.affinita(t, p.tutorRuolo) ?: 0) < AFF_TUTOR_MIN -> "tutor non fa più il ruolo: in pausa"
            else -> "con ${t.name}"
        }
        return "Impara ${TacticalRoles.label(p.tutorRuolo)} · $perc% · $stato"
    }
}
