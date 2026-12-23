package it.androcalcio.engine

import it.androcalcio.data.MatchResult

/**
 * Presentazione delle partite importanti prima del fischio d'inizio (squadre, bandiere, "inni" visivi).
 * Quali partite: finale della Coppa nazionale, finale delle tre coppe europee e della Coppa del Sud America,
 * tutta la Supercoppa. Le nazionali (Mondiali, Europei) oggi si simulano senza partita dal vivo: non hanno presentazione.
 */
object Presentazione {
    data class Info(val competizione: String, val turno: String)

    /**
     * [m] = la partita; [partiteDelTurno] = quante partite ha il suo stesso turno nella stessa competizione
     * (serve a riconoscere la finale della Coppa nazionale: una sola partita).
     */
    fun info(m: MatchResult, partiteDelTurno: Int): Info? {
        if (!Cup.isCup(m.round)) return null
        val stage = Cup.stageOf(m.round)
        CoppeEuropee.coppaDi(m.league)?.let { c ->
            return if (stage == CoppeEuropee.STAGE_FINALE) Info(c.nome, "Finale") else null
        }
        if (stage >= CoppeEuropee.STAGE_GIRONI) return null
        if (stage >= Cup.SUPER_STAGE) {
            return Info("Supercoppa", if (stage == Cup.SUPER_FINAL_STAGE || partiteDelTurno <= 1) "Finale" else "Semifinale")
        }
        if (m.league.startsWith("COPPA|") && stage >= 1 && partiteDelTurno <= 1)
            return Info("Coppa ${m.league.removePrefix("COPPA|")}", "Finale")
        return null
    }

    /** Nome del file audio (senza estensione) dell'inno per una nazione: solo quelli di pubblico dominio, gli altri generico. */
    fun innoDi(nazione: String): String = when (nazione.trim().lowercase()) {
        "inghilterra" -> "inno_inghilterra"
        "francia" -> "inno_francia"
        else -> "inno_generico"
    }
}
