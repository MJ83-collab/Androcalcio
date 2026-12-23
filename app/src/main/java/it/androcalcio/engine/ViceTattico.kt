package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Il vice "intelligente" (Marco 09/12, pezzo 1): giocatori giusti nei ruoli giusti e movimenti giusti,
 * secondo le caratteristiche di chi hai e dell'avversario. Solo consigli: li applichi tu con "Applica".
 * Non usa numeri casuali e non tocca il motore.
 */
object ViceTattico {

    /** Cosa fa il tasto Applica: ruoli in campo, compiti, marcatura, posizione libera, cambio di un titolare. */
    data class Mossa(
        val ruoli: Map<Long, String> = emptyMap(),
        val compiti: Map<Long, String> = emptyMap(),
        val marca: Pair<Long, Long>? = null,
        val libera: Triple<Long, Int, Int>? = null,
        val entra: Pair<Long, Long>? = null,     // (esce, entra): panchinaro al posto di un titolare
        val modulo: Formation? = null,           // cambia modulo (con il nuovo undici)
        val undici: List<Long> = emptyList(),
        val stile: StileTattico? = null          // applica uno stile tattico
    )

    /** Quello che è già in campo: serve a non riproporre un consiglio già applicato (niente ripetizioni). */
    data class Stato(val istruzioni: Istruzioni.Dati = Istruzioni.Dati(), val modulo: Formation? = null,
                     val pressing: Pressing? = null, val linea: DefLine? = null, val ampiezza: Ampiezza? = null)

    /** Vero se ogni parte della mossa è già com'è nel gioco adesso. */
    fun giaApplicata(m: Mossa, rosa: List<Player>, st: Stato): Boolean {
        val per = rosa.associateBy { it.id }
        if (m.modulo != null && st.modulo != m.modulo) return false
        if (m.undici.size == 11 && rosa.filter { it.starter }.map { it.id }.toSet() != m.undici.toSet()) return false
        if (m.stile != null && (st.pressing != m.stile.pressing || st.linea != m.stile.linea || st.ampiezza != m.stile.ampiezza)) return false
        if (m.ruoli.any { (id, r) -> per[id]?.let { TacticalRoles.assigned(it) } != r }) return false
        if (m.compiti.any { (id, c) -> per[id]?.compito != c }) return false
        if (m.marca != null && st.istruzioni.marca[m.marca.first] != m.marca.second) return false
        if (m.libera != null && st.istruzioni.libera[m.libera.first] != (m.libera.second to m.libera.third)) return false
        if (m.entra != null && !(per[m.entra.second]?.starter == true && per[m.entra.first]?.starter != true)) return false
        return true
    }

    data class Consiglio(val testo: String, val urgenza: Int, val mossa: Mossa?)

    /** Pesi degli attributi per ruolo (somma 1). */
    private val PESI: Map<String, List<Pair<(Player) -> Int, Double>>> = mapOf(
        "POR" to listOf({ p: Player -> p.gm } to 0.85, { p: Player -> p.qu } to 0.15),
        "DC" to listOf({ p: Player -> p.en } to 0.40, { p: Player -> p.ag } to 0.15, { p: Player -> p.ve } to 0.15, { p: Player -> p.qu } to 0.15, { p: Player -> p.re } to 0.10, { p: Player -> p.pa } to 0.05),
        "TS" to listOf({ p: Player -> p.en } to 0.25, { p: Player -> p.ve } to 0.25, { p: Player -> p.re } to 0.20, { p: Player -> p.pa } to 0.15, { p: Player -> p.dr } to 0.15),
        "MED" to listOf({ p: Player -> p.en } to 0.30, { p: Player -> p.ag } to 0.20, { p: Player -> p.re } to 0.20, { p: Player -> p.pa } to 0.20, { p: Player -> p.qu } to 0.10),
        "REG" to listOf({ p: Player -> p.pa } to 0.40, { p: Player -> p.qu } to 0.30, { p: Player -> p.en } to 0.10, { p: Player -> p.re } to 0.10, { p: Player -> p.dr } to 0.10),
        "INT" to listOf({ p: Player -> p.pa } to 0.25, { p: Player -> p.re } to 0.20, { p: Player -> p.dr } to 0.15, { p: Player -> p.en } to 0.15, { p: Player -> p.qu } to 0.15, { p: Player -> p.ti } to 0.10),
        "MP" to listOf({ p: Player -> p.dr } to 0.25, { p: Player -> p.pa } to 0.25, { p: Player -> p.qu } to 0.20, { p: Player -> p.ti } to 0.15, { p: Player -> p.fi } to 0.15),
        "FS" to listOf({ p: Player -> p.ve } to 0.25, { p: Player -> p.re } to 0.25, { p: Player -> p.pa } to 0.20, { p: Player -> p.dr } to 0.20, { p: Player -> p.en } to 0.10),
        "ES" to listOf({ p: Player -> p.ve } to 0.35, { p: Player -> p.dr } to 0.30, { p: Player -> p.pa } to 0.15, { p: Player -> p.ti } to 0.10, { p: Player -> p.fi } to 0.10),
        "CA" to listOf({ p: Player -> p.fi } to 0.40, { p: Player -> p.ti } to 0.25, { p: Player -> p.ve } to 0.15, { p: Player -> p.qu } to 0.10, { p: Player -> p.ag } to 0.10)
    )

    private fun famiglia(r: String) = when (r) {
        "CS", "CD" -> "DC"; "TD" -> "TS"; "FD" -> "FS"; "AS", "AD" -> "ES"; else -> r
    }

    /** Quanto le caratteristiche del giocatore servono a quel ruolo (1..99), senza contare se lo conosce. */
    fun caratteristiche(p: Player, ruolo: String): Double {
        val pesi = PESI[famiglia(ruolo)] ?: return p.overall.toDouble()
        return pesi.sumOf { (f, w) -> f(p) * w }
    }

    /** Affinità per il consiglio: un ruolo mai provato vale poco (il vice non lo consiglia senza un motivo forte). */
    fun affinita(p: Player, ruolo: String): Int = RuoliExtra.affinita(p, ruolo) ?: 45

    /** Rendimento atteso in quel ruolo: caratteristiche × affinità × condizione. */
    fun rendimento(p: Player, ruolo: String): Double =
        caratteristiche(p, ruolo) * affinita(p, ruolo) / 100.0 * (0.75 + 0.25 * p.condition.coerceIn(0, 100) / 100.0)

    private fun nome(r: String) = TacticalRoles.label(r).lowercase()

    /** Perché rende in quel ruolo: i suoi due attributi migliori tra quelli che contano. */
    private fun perche(p: Player, ruolo: String): String {
        val sigle = mapOf("en" to "entrate", "ag" to "aggressività", "ve" to "velocità", "qu" to "qualità", "re" to "resistenza",
            "pa" to "passaggio", "dr" to "dribbling", "ti" to "tiro", "fi" to "finalizzazione", "gm" to "parate")
        val valori = mapOf("en" to p.en, "ag" to p.ag, "ve" to p.ve, "qu" to p.qu, "re" to p.re, "pa" to p.pa, "dr" to p.dr, "ti" to p.ti, "fi" to p.fi, "gm" to p.gm)
        val chiavi = when (famiglia(ruolo)) {
            "POR" -> listOf("gm", "qu"); "DC" -> listOf("en", "ag", "ve", "qu"); "TS" -> listOf("en", "ve", "re", "pa")
            "MED" -> listOf("en", "ag", "re", "pa"); "REG" -> listOf("pa", "qu", "dr"); "INT" -> listOf("pa", "re", "dr", "en")
            "MP" -> listOf("dr", "pa", "qu", "ti"); "FS" -> listOf("ve", "re", "pa", "dr"); "ES" -> listOf("ve", "dr", "pa")
            else -> listOf("fi", "ti", "ve")
        }
        return chiavi.sortedByDescending { valori[it] ?: 0 }.take(2).joinToString(" · ") { "${sigle[it]} ${valori[it]}" }
    }

    /**
     * Ruoli: scambi tra titolari che fanno rendere di più la squadra (ognuno prende il ruolo dell'altro),
     * e panchinari che renderebbero di più di un titolare fuori ruolo. Al massimo [max] consigli.
     */
    fun ruoli(xi: List<Player>, panchina: List<Player>, max: Int = 3): List<Consiglio> {
        val out = mutableListOf<Consiglio>()
        val mov = xi.filter { it.role != "P" && it.injuredRounds == 0 }
        val ruolo = mov.associate { it.id to TacticalRoles.assigned(it) }.toMutableMap()
        val usati = mutableSetOf<Long>()
        // 1. Scambi tra titolari: il migliore guadagno per volta, solo se vale almeno il 6%
        repeat(max) {
            var best: Triple<Player, Player, Double>? = null
            for (i in mov.indices) for (j in i + 1 until mov.size) {
                val a = mov[i]; val b = mov[j]
                if (a.id in usati || b.id in usati) continue
                val ra = ruolo.getValue(a.id); val rb = ruolo.getValue(b.id)
                if (ra == rb) continue
                val prima = rendimento(a, ra) + rendimento(b, rb)
                val dopo = rendimento(a, rb) + rendimento(b, ra)
                val g = (dopo - prima) / prima
                if (g > 0.06 && (best == null || g > best.third)) best = Triple(a, b, g)
            }
            val (a, b, g) = best ?: return@repeat
            val ra = ruolo.getValue(a.id); val rb = ruolo.getValue(b.id)
            out += Consiglio("Scambia ${a.name} e ${b.name}: ${a.name} da ${nome(rb)} (${perche(a, rb)}), " +
                "${b.name} da ${nome(ra)} (${perche(b, ra)}). La squadra rende il ${(g * 100).toInt()}% in più in quei due posti.",
                if (g > 0.15) 3 else 2, Mossa(ruoli = mapOf(a.id to rb, b.id to ra)))
            usati += a.id; usati += b.id
            ruolo[a.id] = rb; ruolo[b.id] = ra
        }
        // 2. Titolare fuori ruolo con un panchinaro naturale in quel ruolo che rende di più
        val sani = panchina.filter { it.injuredRounds == 0 && it.role != "P" }
        mov.filter { it.id !in usati && affinita(it, ruolo.getValue(it.id)) < 60 }
            .sortedBy { affinita(it, ruolo.getValue(it.id)) }.forEach { t ->
                if (out.size >= max) return@forEach
                val r = ruolo.getValue(t.id)
                val sost = sani.maxByOrNull { rendimento(it, r) } ?: return@forEach
                if (rendimento(sost, r) > rendimento(t, r) * 1.08)
                    out += Consiglio("${t.name} da ${nome(r)} è fuori ruolo (affinità ${affinita(t, r)}%): metti ${sost.name}, " +
                        "che in quel ruolo rende di più (${perche(sost, r)}).", 2, Mossa(entra = t.id to sost.id, ruoli = mapOf(sost.id to r)))
                else out += Consiglio("${t.name} da ${nome(r)} è fuori ruolo (affinità ${affinita(t, r)}%), ma non hai di meglio. " +
                    "Fagli imparare il ruolo con l'allenamento tattico.", 1, null)
            }
        return out.take(max)
    }

    /** Compito più adatto alle caratteristiche del giocatore nel suo ruolo (codice di Compiti), o null. */
    fun compitoAdatto(p: Player, ruolo: String): Pair<String, String>? = when (famiglia(ruolo)) {
        "DC" -> when {
            p.pa >= 70 && p.pa >= p.en - 5 -> "difensore_centrale_costruttore_di_gioco" to "imposta bene (passaggio ${p.pa})"
            p.ve >= 72 -> "difensore_centrale_che_copre" to "è veloce (${p.ve}) e copre lo spazio alle spalle"
            p.ag >= 72 && p.en >= 65 -> "difensore_centrale_che_ferma" to "è aggressivo (${p.ag}) e anticipa"
            else -> null
        }
        "TS" -> when {
            p.ve >= 72 && p.re >= 70 -> "terzino" to "ha gamba e fiato per spingere (velocità ${p.ve}, resistenza ${p.re})"
            p.pa >= 72 && p.ve < 65 -> "terzino_interno" to "non è veloce ma sa passare (${p.pa}): meglio dentro"
            p.en >= p.ve + 10 -> "terzino_trattenuto" to "difende meglio di quanto spinga (entrate ${p.en})"
            else -> null
        }
        "MED" -> when {
            p.ag >= 72 && p.re >= 68 -> "mediano_che_pressa" to "aggressivo e resistente (${p.ag}, ${p.re})"
            p.en >= 72 -> "mediano_schermante" to "forte nei contrasti (${p.en})"
            else -> null
        }
        "REG" -> if (p.re >= 75) "regista_tutto_campo" to "ha fiato (${p.re}) per creare anche salendo"
            else "regista" to "imposta dal basso (passaggio ${p.pa})"
        "INT" -> when {
            p.re >= 75 && p.ti >= 60 -> "tutto_campo_box_to_box" to "corre tanto (${p.re}) e arriva al tiro (${p.ti})"
            p.ve >= 72 -> "centrocampista_di_spazio" to "è veloce (${p.ve}) negli spazi"
            else -> null
        }
        "MP" -> when {
            p.pa >= p.ti + 8 -> "regista_avanzato" to "crea più che tirare (passaggio ${p.pa})"
            p.ti >= 70 || p.fi >= 70 -> "trequartista" to "tra le linee cerca il tiro (${maxOf(p.ti, p.fi)})"
            else -> null
        }
        "ES" -> when {
            p.fi >= 70 && p.ti >= 65 -> "introversa_inside_forward" to "taglia dentro e segna (finalizzazione ${p.fi})"
            p.ve >= 78 && p.pa >= 60 -> "ala" to "batte l'uomo in velocità (${p.ve}) e crossa"
            else -> null
        }
        "CA" -> when {
            p.pa >= 70 && p.fi < 72 -> "attaccante_arretrato_deep_lying_forward" to "sa giocare per la squadra (passaggio ${p.pa})"
            p.ve >= 78 -> "attaccante_centrale_uscita" to "è veloce (${p.ve}): resta alto per il contropiede"
            p.fi >= 75 -> "trequartista_poacher" to "in area è letale (finalizzazione ${p.fi})"
            else -> null
        }
        else -> null
    }

    /** Compiti: per chi non ne ha uno (o ne ha uno poco adatto), quello giusto per le sue caratteristiche. Al massimo [max]. */
    fun compiti(xi: List<Player>, max: Int = 2): List<Consiglio> {
        val nuovi = xi.filter { it.injuredRounds == 0 }.mapNotNull { p ->
            val r = TacticalRoles.assigned(p)
            val (cod, motivo) = compitoAdatto(p, r) ?: return@mapNotNull null
            if (p.compito == cod) null else Triple(p, cod, motivo)
        }
        if (nuovi.isEmpty()) return emptyList()
        // Un solo consiglio con fino a [max] compiti, così un tocco li applica tutti
        val scelti = nuovi.take(max * 2)
        val testo = "Compiti adatti: " + scelti.joinToString(" · ") { (p, c, m) -> "${p.name}, ${Compiti.trova(c)?.nome ?: c}: $m" }
        return listOf(Consiglio(testo, 1, Mossa(compiti = scelti.associate { it.first.id to it.second })))
    }

    private fun lato(r: String) = when (r) { "TS", "FS", "AS", "CS" -> -1; "TD", "FD", "AD", "CD" -> 1; "ES" -> 0; else -> 0 }

    /**
     * Movimenti contro l'avversario: duelli sulle fasce (velocità), la loro punta contro i tuoi centrali,
     * il loro creatore di gioco da marcare, il tuo attaccante contro i loro centrali.
     */
    fun controAvversario(xi: List<Player>, loro: List<Player>, max: Int = 3): List<Consiglio> {
        if (loro.isEmpty()) return emptyList()
        val out = mutableListOf<Consiglio>()
        val mio = xi.filter { it.injuredRounds == 0 }
        fun miei(vararg r: String) = mio.filter { TacticalRoles.assigned(it) in r }
        fun suoi(vararg r: String) = loro.filter { TacticalRoles.assigned(it) in r }
        // Fasce: il loro esterno offensivo destro attacca il tuo terzino sinistro, e viceversa
        for ((mioR, loroR) in listOf(listOf("TS") to listOf("AD", "FD", "ES"), listOf("TD") to listOf("AS", "FS", "ES"))) {
            val t = miei(*mioR.toTypedArray()).firstOrNull() ?: continue
            val a = suoi(*loroR.toTypedArray()).maxByOrNull { it.ve } ?: continue
            if (a.ve - t.ve >= 8) {
                out += Consiglio("Il loro ${a.name} (velocità ${a.ve}) è molto più veloce di ${t.name} (${t.ve}): " +
                    "tienilo basso da terzino trattenuto, così non lo puntano alle spalle.", 3,
                    Mossa(compiti = mapOf(t.id to "terzino_trattenuto")))
            } else if (t.ve - a.ve >= 10 && t.re >= 65) {
                out += Consiglio("${t.name} (velocità ${t.ve}) è più veloce del loro ${a.name} (${a.ve}): spingilo in avanti, " +
                    "la fascia è tua.", 1, Mossa(libera = Triple(t.id, 1, 0)))
            }
        }
        // Le tue ali contro i loro terzini
        miei("ES", "AS", "AD").forEach { w ->
            val lw = lato(TacticalRoles.assigned(w))
            val terz = suoi("TS", "TD").filter { lw == 0 || lato(TacticalRoles.assigned(it)) == -lw }.minByOrNull { it.ve } ?: return@forEach
            if (w.ve - terz.ve >= 10)
                out += Consiglio("${w.name} (velocità ${w.ve}) brucia il loro ${terz.name} (${terz.ve}): fallo restare alto ad attaccare la profondità.", 2,
                    Mossa(libera = Triple(w.id, 1, 0)))
        }
        // La loro punta contro i tuoi centrali
        val punta = suoi("CA").maxByOrNull { it.fi + it.ve } ?: loro.filter { it.role == "A" }.maxByOrNull { it.fi + it.ve }
        val centrali = miei("DC", "CS", "CD")
        if (punta != null && centrali.isNotEmpty()) {
            val lento = centrali.minByOrNull { it.ve }!!
            if (punta.ve - (centrali.maxOf { it.ve }) >= 8)
                out += Consiglio("${punta.name} è più veloce di tutti i tuoi centrali (velocità ${punta.ve}, il più rapido dei tuoi ${centrali.maxOf { it.ve }}): " +
                    "${lento.name} copra la profondità invece di salire.", 3, Mossa(compiti = mapOf(lento.id to "difensore_centrale_che_copre")))
            else if (punta.fi >= 75) {
                val stopper = centrali.maxByOrNull { it.en + it.ag }!!
                out += Consiglio("${punta.name} in area è letale (finalizzazione ${punta.fi}): ${stopper.name} (entrate ${stopper.en}) lo segua a uomo.", 2,
                    Mossa(marca = stopper.id to punta.id))
            }
        }
        // Il loro creatore di gioco
        val creatore = suoi("REG", "MP").maxByOrNull { it.pa + it.qu }
        val schermo = miei("MED", "INT", "REG").maxByOrNull { it.en + it.re + it.ag }
        if (creatore != null && schermo != null && creatore.pa >= 72 && out.none { it.mossa?.marca != null })
            out += Consiglio("Il gioco passa da ${creatore.name} (passaggio ${creatore.pa}): ${schermo.name} gli stia addosso (entrate ${schermo.en}, resistenza ${schermo.re}).", 2,
                Mossa(marca = schermo.id to creatore.id))
        // Il tuo attaccante contro i loro centrali
        val mioCA = miei("CA").maxByOrNull { it.fi }
        val loroDC = suoi("DC", "CS", "CD")
        if (mioCA != null && loroDC.isNotEmpty()) {
            val vel = loroDC.maxOf { it.ve }
            if (mioCA.ve - vel >= 8)
                out += Consiglio("${mioCA.name} è più veloce dei loro centrali (${mioCA.ve} contro ${vel}): fallo giocare sul filo del fuorigioco.", 2,
                    Mossa(compiti = mapOf(mioCA.id to "attaccante_centrale_uscita")))
        }
        return out.sortedByDescending { it.urgenza }.take(max)
    }

    /** Tutti i consigli su ruoli e movimenti, dal più urgente. */
    fun tutti(xi: List<Player>, panchina: List<Player>, avversari: List<Player>): List<Consiglio> =
        (ruoli(xi, panchina) + controAvversario(xi, avversari) + compiti(xi)).sortedByDescending { it.urgenza }
}
