package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Pareri del vice su richiesta (Marco 09/12): in ogni schermata importante si può chiedere "cosa ne pensi?".
 * Ogni parere ha da 1 a 5 punti con nomi e motivi; i punti con [Azione] hanno un tasto Applica.
 * Solo testo: non cambia il motore delle partite.
 */
object ParereVice {
    enum class Azione { APPLICA_XI, APPLICA_TATTICA }

    /** [live]: azione da fare subito durante la partita (mentalità, ritmo, contropiede, cambio): il dialogo mostra il tasto Applica. */
    data class Punto(val testo: String, val azione: Azione? = null, val urgenza: Int = 1, val live: AssistenteLive.Azione? = null,
                     val mossa: ViceTattico.Mossa? = null)
    data class Parere(val titolo: String, val punti: List<Punto>)

    const val MAX_PUNTI = 5

    private fun scegli(l: List<Punto>, max: Int = MAX_PUNTI) = l.sortedByDescending { it.urgenza }.take(max)
    /** Formazione e tattica hanno più cose da dire (ruoli, compiti, avversario). */
    const val MAX_PUNTI_TATTICA = 8
    private fun reparto1(r: String) = when (r) { "P" -> "portiere"; "D" -> "difensore"; "C" -> "centrocampista"; else -> "attaccante" }
    private fun reparto(r: String) = when (r) { "P" -> "portieri"; "D" -> "difensori"; "C" -> "centrocampisti"; else -> "attaccanti" }

    /** Formazione e tattica: chi schierare al posto di chi, stanchi, tattica contro il prossimo avversario. */
    fun formazione(rosa: List<Player>, advice: AssistantCoach.Advice?, stato: ViceTattico.Stato? = null): Parere {
        if (advice?.assistantName == null)
            return Parere("Formazione e tattica", listOf(Punto("Non hai un allenatore in seconda: assumilo dallo Staff per avere i suoi pareri.", urgenza = 3)))
        val punti = mutableListOf<Punto>()
        val attuali = rosa.filter { it.starter && it.injuredRounds == 0 }
        val nuovi = advice.xi.filter { it !in attuali }.toMutableList()
        val fuori = attuali.filter { it !in advice.xi }.toMutableList()
        var primo = true
        for (n in nuovi.toList()) {
            val e = fuori.firstOrNull { it.role == n.role } ?: fuori.firstOrNull() ?: continue
            fuori.remove(e)
            punti += Punto("Metti ${n.name} (overall ${n.overall}, forma ${n.condition}) al posto di ${e.name} (overall ${e.overall}, forma ${e.condition}).",
                if (primo) Azione.APPLICA_XI else null, 3)
            primo = false
            if (punti.size >= 2) break
        }
        if (punti.isEmpty() && attuali.size == 11) punti += Punto("L'undici attuale è anche il mio: confermo la formazione.", urgenza = 1)
        if (attuali.size < 11) punti += Punto("Hai ${attuali.size} titolari scelti: lascio decidere a me l'undici, applica la formazione consigliata.", Azione.APPLICA_XI, 3)
        advice.xiNotes.take(2).forEach { punti += Punto(it, urgenza = 2) }
        advice.tatticaNota?.let { punti += Punto("Tattica: $it", if (advice.tattica != null) Azione.APPLICA_TATTICA else null, 2) }
        val consigli = advice.opponentNotes.filter { !it.startsWith("Di solito") && !it.startsWith("Il portiere") && !it.startsWith("Il loro uomo") }
        if (advice.opponent != null) consigli.firstOrNull()?.let { punti += Punto("Contro ${advice.opponent}: $it", urgenza = 2) }
        // Ruoli, compiti e movimenti secondo le caratteristiche dei giocatori e dell'avversario (Marco 09/12)
        val xi = if (attuali.size == 11) attuali else advice.xi
        val panchina = rosa.filter { it !in xi && it.injuredRounds == 0 }
        ViceTattico.tutti(xi, panchina, advice.opponentXI).forEach { c -> punti += Punto(c.testo, urgenza = c.urgenza, mossa = c.mossa) }
        advice.studioAvversario.forEach { c -> punti += Punto(c.testo, urgenza = c.urgenza + 1, mossa = c.mossa) }
        if (punti.none { it.mossa?.marca != null })
            advice.opponentNotes.firstOrNull { it.startsWith("Il loro uomo") }?.let { punti += Punto(it + " Mettigli sopra il difensore più veloce.", urgenza = 1) }
        // Un consiglio già applicato non si ripropone (Marco 10/12: loop di ripetizioni)
        val daFare = if (stato == null) punti else punti.filter { p -> p.mossa == null || !ViceTattico.giaApplicata(p.mossa, rosa, stato) }
        return Parere("Formazione e tattica", scegli(daFare, MAX_PUNTI_TATTICA))
    }

    /** Rosa: chi riposare, morale, rientri, reparti scoperti, contratti e anni. */
    fun rosa(rosa: List<Player>): Parere {
        val punti = mutableListOf<Punto>()
        val sani = rosa.filter { it.injuredRounds == 0 }
        val stanchi = sani.filter { it.condition < 65 }.sortedBy { it.condition }
        if (stanchi.isNotEmpty()) punti += Punto("Da far riposare: " + stanchi.take(3).joinToString { "${it.name} (forma ${it.condition})" } +
            ". Sotto 60 rendono meno e si infortunano di più.", urgenza = 3)
        val giu = sani.filter { it.morale < 45 }.sortedBy { it.morale }
        if (giu.isNotEmpty()) punti += Punto("Morale basso: " + giu.take(3).joinToString { "${it.name} (${it.morale})" } +
            ". Falli giocare o parla con lo psicologo, altrimenti rendono sotto le attese.", urgenza = 2)
        val fuori = rosa.filter { it.injuredRounds > 0 }.sortedBy { it.injuredRounds }
        if (fuori.isNotEmpty()) punti += Punto("Infermeria: " + fuori.take(3).joinToString { "${it.name} (${it.injuredRounds} giorni)" } +
            ". Non forzare i rientri.", urgenza = 2)
        val minimi = mapOf("P" to 2, "D" to 6, "C" to 6, "A" to 4)
        minimi.forEach { (r, n) ->
            val c = sani.count { it.role == r }
            if (c < n) punti += Punto("Reparto scoperto: hai solo $c ${reparto(r)} disponibili su un minimo di $n. Cercane uno sul mercato o promuovi un giovane.", urgenza = 3)
        }
        val media = if (sani.isEmpty()) 0.0 else sani.map { it.overall }.average()
        val vecchi = rosa.filter { it.age >= 33 && it.contract <= 1 }.sortedByDescending { it.overall }
        if (vecchi.isNotEmpty()) punti += Punto("Contratto in scadenza e ${vecchi.first().age} anni: ${vecchi.first().name} (overall ${vecchi.first().overall}). " +
            if (vecchi.first().overall >= media) "Ancora utile: rinnovo breve (1 anno)." else "Meglio lasciarlo andare e investire sui giovani.", urgenza = 2)
        val promesse = rosa.filter { it.age <= 21 && it.potential - it.overall >= 10 }.sortedByDescending { it.potential - it.overall }
        if (promesse.isNotEmpty()) punti += Punto("Da far crescere: ${promesse.first().name} (${promesse.first().age} anni, overall ${promesse.first().overall}): ha margine. " +
            "Dagli minuti e un allenatore del fondamentale.", urgenza = 1)
        if (punti.isEmpty()) punti += Punto("La rosa sta bene: nessun problema di forma, morale o organico.")
        return Parere("Rosa", scegli(punti))
    }

    /** Allenamento: intensità giusta per la forma, fondamentali dei giovani, reparto più debole, carico dei veterani. */
    fun allenamento(rosa: List<Player>, piano: TrainingPlan): Parere {
        val punti = mutableListOf<Punto>()
        val sani = rosa.filter { it.injuredRounds == 0 }
        if (sani.isNotEmpty()) {
            val forma = sani.map { it.condition }.average().toInt()
            when {
                forma < 70 && piano.intensity != TrainIntensity.BASSA && piano.focus != TrainFocus.RIPOSO ->
                    punti += Punto("Forma media $forma: abbassa l'intensità (ora ${piano.intensity.label.lowercase()}) o fai riposare, altrimenti salgono gli infortuni.", urgenza = 3)
                forma >= 85 && piano.intensity == TrainIntensity.BASSA ->
                    punti += Punto("Forma media $forma: la squadra sta bene, puoi alzare l'intensità e far crescere di più i giocatori.", urgenza = 2)
                else -> punti += Punto("Forma media $forma con intensità ${piano.intensity.label.lowercase()}: va bene così.", urgenza = 1)
            }
        }
        val senzaFond = rosa.filter { it.age <= 23 && it.potential - it.overall >= 8 && it.id !in Fondamentali.attivi }
            .sortedByDescending { it.potential - it.overall }.take(2)
        if (senzaFond.isNotEmpty()) punti += Punto("Assegna un allenatore del fondamentale a " + senzaFond.joinToString { "${it.name} (${it.age} anni, overall ${it.overall})" } +
            ": hanno margine e crescono il 50% in più.", urgenza = 2)
        val deboli = listOf("P", "D", "C", "A").mapNotNull { r ->
            val l = sani.filter { it.role == r }.sortedByDescending { it.overall }.take(if (r == "P") 1 else 4)
            if (l.isEmpty()) null else r to l.map { it.overall }.average()
        }.minByOrNull { it.second }
        if (deboli != null) punti += Punto("Il reparto più debole sono i ${reparto(deboli.first)} (media titolari ${deboli.second.toInt()}): " +
            "metti lì gli allenatori dei fondamentali e il focus tecnica.", urgenza = 2)
        val veterani = sani.filter { it.age >= 31 && it.condition < 80 }.sortedBy { it.condition }.take(2)
        if (veterani.isNotEmpty()) punti += Punto("Veterani da gestire: " + veterani.joinToString { "${it.name} (${it.age} anni, forma ${it.condition})" } +
            ". Usa il carico leggero dai fisioterapisti.", urgenza = 2)
        val stanchi = sani.count { it.condition < 60 }
        if (stanchi >= 3) punti += Punto("$stanchi giocatori sotto forma 60: una giornata di riposo prima della partita vale più di un allenamento.", urgenza = 3)
        return Parere("Allenamento", scegli(punti))
    }

    /** Mercato: reparti scoperti, chi vendere, contratti e quanto puoi spendere. */
    fun mercato(rosa: List<Player>, budget: Long, maxRosa: Int): Parere {
        val punti = mutableListOf<Punto>()
        val minimi = mapOf("P" to 2, "D" to 6, "C" to 6, "A" to 4)
        val scoperti = minimi.filter { (r, n) -> rosa.count { it.role == r } < n }
        scoperti.forEach { (r, n) -> punti += Punto("Ti manca un ${reparto1(r)}: ne hai ${rosa.count { it.role == r }} su $n. Cerca prima lì.", urgenza = 3) }
        val titolari = rosa.sortedByDescending { it.overall }.take(11)
        val mediaTit = if (titolari.isEmpty()) 0.0 else titolari.map { it.overall }.average()
        val debole = listOf("P", "D", "C", "A").mapNotNull { r ->
            val l = rosa.filter { it.role == r }.sortedByDescending { it.overall }.take(if (r == "P") 1 else 3)
            if (l.isEmpty()) null else r to l.map { it.overall }.average()
        }.minByOrNull { it.second }
        if (debole != null && scoperti.isEmpty()) punti += Punto("Punto debole: i ${reparto(debole.first)} (media ${debole.second.toInt()}). Un titolare da overall ${mediaTit.toInt() + 3} o più li alza.", urgenza = 2)
        val scadenza = rosa.filter { it.contract <= 1 && it.overall >= mediaTit }.sortedByDescending { it.overall }.take(2)
        if (scadenza.isNotEmpty()) punti += Punto("Contratto in scadenza: " + scadenza.joinToString { "${it.name} (overall ${it.overall})" } +
            ". Rinnovali prima che vadano via a zero.", urgenza = 3)
        val da_vendere = rosa.filter { it.age >= 32 && it.overall >= mediaTit - 4 }.sortedByDescending { it.overall }.take(2)
        if (da_vendere.isNotEmpty()) punti += Punto("Venderei ora: " + da_vendere.joinToString { "${it.name} (${it.age} anni, overall ${it.overall})" } +
            ". A questa età il valore scende ogni anno.", urgenza = 1)
        val panca = rosa.filter { it.overall < mediaTit - 12 && it.age >= 26 }.sortedBy { it.overall }.take(2)
        if (panca.isNotEmpty() && rosa.size >= maxRosa - 2) punti += Punto("Rosa quasi piena (${rosa.size}/$maxRosa): fai spazio vendendo " + panca.joinToString { "${it.name} (overall ${it.overall})" } + ".", urgenza = 2)
        // Rosa e mercato più precisi (Marco 10/12, pezzo 4): ruolo preciso che manca, erede dei vecchi, esuberi, promesse da tenere
        val naturali = mapOf(
            "terzino" to (setOf("TS", "TD") to 2), "difensore centrale" to (setOf("DC", "CS", "CD") to 3),
            "mediano" to (setOf("MED") to 1), "centravanti" to (setOf("CA") to 2))
        naturali.forEach { (nome, v) ->
            val c = rosa.count { it.pos in v.first && it.injuredRounds == 0 }
            if (c < v.second && scoperti.isEmpty())
                punti += Punto("Ti serve un $nome di ruolo: ne hai $c su ${v.second}. Cercalo con il filtro \"Ruolo preciso\" nel Mercato.", urgenza = 2)
        }
        titolari.filter { it.age >= 32 }.sortedByDescending { it.overall }.take(1).forEach { v ->
            val erede = rosa.any { it.role == v.role && it.age <= 26 && it.id != v.id && it.overall >= v.overall - 6 }
            if (!erede) punti += Punto("${v.name} (${v.age} anni, overall ${v.overall}) è titolare ma tra poco cala: prepara l'erede, un giovane ${reparto1(v.role)} vicino al suo livello.", urgenza = 2)
        }
        val massimi = mapOf("P" to 3, "D" to 8, "C" to 8, "A" to 6)
        massimi.forEach { (r, n) ->
            val l = rosa.filter { it.role == r }
            if (l.size > n) punti += Punto("Troppi ${reparto(r)} (${l.size}, ne bastano $n): vendi " +
                l.filter { it !in titolari }.sortedBy { it.overall }.take(l.size - n).joinToString { "${it.name} (overall ${it.overall})" }.ifEmpty { "i più deboli" } + ".", urgenza = 2)
        }
        val tenere = rosa.filter { it.age <= 22 && it.potential - it.overall >= 12 && it !in titolari }.sortedByDescending { it.potential }.take(2)
        if (tenere.isNotEmpty()) punti += Punto("Non venderli: " + tenere.joinToString { "${it.name} (${it.age} anni, overall ${it.overall}, potenziale ${it.potential})" } +
            " sono promesse. Falli crescere con i fondamentali.", urgenza = 1)
        punti += Punto(if (budget > 0) "Budget disponibile: ${budget / 1_000_000.0}M. Non spenderlo tutto: tieni una riserva per gli stipendi." else "Budget finito: puoi comprare solo vendendo prima.", urgenza = 1)
        return Parere("Mercato e contratti", scegli(punti))
    }

    /** In partita: tutti i consigli validi adesso, dal più urgente. */
    fun partita(consigli: List<AssistenteLive.Consiglio>, minuto: Int, golMiei: Int, golLoro: Int): Parere {
        val punti = consigli.take(MAX_PUNTI).map { Punto(it.testo, urgenza = it.urgenza, live = it.azione) }.toMutableList()
        if (punti.isEmpty()) punti += Punto(
            when {
                golMiei > golLoro -> "Siamo avanti ($golMiei-$golLoro) al $minuto': niente da cambiare, continua così."
                golMiei < golLoro -> "Siamo sotto ($golMiei-$golLoro) al $minuto': per ora non vedo errori evidenti, tieni il ritmo e valuta i cambi."
                else -> "Parità ($golMiei-$golLoro) al $minuto': la partita è equilibrata, nessun cambio urgente."
            })
        return Parere("In partita", punti)
    }
}
