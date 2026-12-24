package it.androcalcio.engine

import it.androcalcio.data.Player

/** Il migliore in campo: voto più alto; a parità chi ha segnato di più, poi chi ha vinto. */
object Migliore {
    class Scelto(val giocatore: Player, val casa: Boolean, val voto: Double, val gol: Int, val assist: Int)

    fun di(r: MatchReport): Scelto? = r.playedPlayers.filter { it.id in r.playerRatings }.map { p ->
        val casa = p.id in r.homePlayed
        Scelto(p, casa, r.playerRatings.getValue(p.id), r.events.count { it.type == EventType.GOAL && it.playerId == p.id }, r.events.count { it.type == EventType.GOAL && it.assistId == p.id })
    }.maxWithOrNull(compareBy<Scelto>({ Math.round(it.voto * 10) }, { it.gol }, { if (it.casa) r.homeGoals - r.awayGoals else r.awayGoals - r.homeGoals }, { it.assist }, { -it.giocatore.id }))
}
