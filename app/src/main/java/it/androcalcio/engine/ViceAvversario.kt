package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Il vice studia la prossima avversaria (Marco 10/12, pezzo 2): modulo e stile consigliati
 * secondo la forza dei reparti e le caratteristiche dei giocatori. Solo consigli, nessun numero casuale.
 */
object ViceAvversario {
    private fun totale(r: MatchEngine.Ratings) = r.atk + r.mid + r.def

    /** Modulo migliore contro questa avversaria (con l'undici che il vice sceglie per quel modulo). Null se non c'è un vantaggio chiaro. */
    fun modulo(mine: List<Player>, opp: List<Player>, schemaOpp: Formation, attuale: Formation, coachMia: Int, coachOpp: Int): ViceTattico.Consiglio? {
        val liberi = mine.filter { it.injuredRounds == 0 }
        val loro = opp.filter { it.injuredRounds == 0 }
        if (liberi.size < 11 || loro.size < 11) return null
        val oppR = MatchEngine.ratings(AssistantCoach.startingXI(loro, schemaOpp), schemaOpp, coachOpp)
        val denom = totale(oppR).coerceAtLeast(1.0)
        fun valore(f: Formation): Double {
            val xi = AssistantCoach.startingXI(liberi, f)
            return totale(MatchEngine.ratings(xi, f, coachMia)) / denom
        }
        val adesso = valore(attuale)
        val (miglior, v) = Formation.values().map { it to valore(it) }.maxByOrNull { it.second } ?: return null
        if (miglior == attuale || v < adesso * 1.03) return null
        val guadagno = ((v / adesso - 1) * 100).toInt().coerceAtLeast(1)
        val xi = AssistantCoach.startingXI(liberi, miglior)
        val motivo = when {
            miglior.lines.first() > attuale.lines.first() -> "più uomini in difesa contro il loro ${schemaOpp.label}"
            miglior.lines.last() > attuale.lines.last() -> "più peso in attacco contro il loro ${schemaOpp.label}"
            miglior.lines.getOrNull(1) ?: 0 > attuale.lines.getOrNull(1) ?: 0 -> "più uomini a centrocampo contro il loro ${schemaOpp.label}"
            else -> "i tuoi giocatori rendono meglio contro il loro ${schemaOpp.label}"
        }
        return ViceTattico.Consiglio(
            "Contro il loro ${schemaOpp.label} gioca con il ${miglior.label} invece del ${attuale.label}: $motivo (circa +$guadagno% di forza).",
            3, ViceTattico.Mossa(modulo = miglior, undici = xi.map { it.id })
        )
    }

    /** Stile consigliato: guarda forza relativa, velocità della loro difesa, tecnica del loro centrocampo. */
    fun stile(mine: List<Player>, opp: List<Player>, schemaOpp: Formation, f: Formation, coachMia: Int, coachOpp: Int): ViceTattico.Consiglio? {
        val mio = AssistantCoach.startingXI(mine, f)
        val loro = AssistantCoach.startingXI(opp, schemaOpp)
        if (mio.size < 11 || loro.size < 11) return null
        val q = totale(MatchEngine.ratings(mio, f, coachMia)) / totale(MatchEngine.ratings(loro, schemaOpp, coachOpp)).coerceAtLeast(1.0)
        fun media(l: List<Player>, g: (Player) -> Int) = if (l.isEmpty()) 50.0 else l.map(g).average()
        val difLoro = media(loro.filter { it.role == "D" }) { it.ve }
        val attMiei = media(mio.filter { it.role == "A" }) { it.ve }
        val cenMiei = media(mio.filter { it.role == "C" }) { it.pa }
        val cenLoro = media(loro.filter { it.role == "C" }) { it.pa }
        val fiatoMio = media(mio.filter { it.role == "C" }) { it.re }
        val fiatoLoro = media(loro.filter { it.role == "C" }) { it.re }
        val (s, perche) = when {
            q < 0.85 -> StileTattico.PARCHEGGIA_AUTOBUS to "sono molto più forti (circa ${((1 - q) * 100).toInt()}% in più): chiudi gli spazi e punta su un episodio"
            q < 0.95 && difLoro < 58 && attMiei >= 62 ->
                StileTattico.CONTROPIEDE_DIRETTO to "sono più forti, ma la loro difesa è lenta (velocità ${difLoro.toInt()}) e i tuoi attaccanti corrono (${attMiei.toInt()})"
            q < 0.95 -> StileTattico.CATENACCIO to "sono più forti: difesa ordinata e ripartenze"
            q > 1.08 && cenMiei >= cenLoro + 5 ->
                StileTattico.CONTROLLO_POSSESSO to "siete più forti e il tuo centrocampo passa meglio (${cenMiei.toInt()} contro ${cenLoro.toInt()})"
            q > 1.08 && fiatoMio >= fiatoLoro ->
                StileTattico.GEGENPRESS to "siete più forti e hai più fiato a centrocampo (${fiatoMio.toInt()} contro ${fiatoLoro.toInt()}): pressa alto"
            q > 1.08 -> StileTattico.GIOCO_SULLE_FASCE to "siete più forti: allarga il gioco e sfrutta le fasce"
            difLoro < 55 && attMiei >= 60 -> StileTattico.CONTROPIEDE_FLUIDO to "forze pari, ma la loro difesa è lenta (${difLoro.toInt()}): ripartenze veloci"
            cenLoro < 52 -> StileTattico.GEGENPRESS to "forze pari, ma il loro centrocampo passa poco (${cenLoro.toInt()}): rubagli palla alta"
            else -> return null
        }
        return ViceTattico.Consiglio("Stile consigliato: ${s.nome}. Perché: $perche.", 2, ViceTattico.Mossa(stile = s))
    }

    fun tutti(mine: List<Player>, opp: List<Player>, schemaOpp: Formation, f: Formation, coachMia: Int, coachOpp: Int): List<ViceTattico.Consiglio> =
        listOfNotNull(modulo(mine, opp, schemaOpp, f, coachMia, coachOpp), stile(mine, opp, schemaOpp, f, coachMia, coachOpp))
}
