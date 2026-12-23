package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Profilo dell'allenatore come in Football Manager (21/12): carriera per anno, titoli, durata dell'incarico,
 * miglior undici di sempre, sicurezza del posto degli altri allenatori, centro pre/post partita.
 * Solo calcoli e testo salvato nella tabella Stato.
 */
object ProfiloAllenatore {
    const val KEY_CARRIERA = "carriera_all"
    const val KEY_UNDICI = "undici_storico"
    const val KEY_INIZIO = "incarico_inizio"
    const val KEY_CANDIDATURE = "candidature"

    /** Una stagione della carriera: squadra, campionato, posizione finale, titoli vinti. */
    data class Stagione(val stagione: String, val squadra: String, val campionato: String, val posizione: Int,
                        val squadre: Int, val titoli: List<String>)

    fun encodeCarriera(l: List<Stagione>): String = l.joinToString("\n") {
        listOf(it.stagione, it.squadra, it.campionato, it.posizione, it.squadre, it.titoli.joinToString(",")).joinToString("|")
    }

    fun decodeCarriera(s: String?): List<Stagione> = s.orEmpty().lines().mapNotNull { r ->
        val p = r.split("|")
        if (p.size < 6) null else Stagione(p[0], p[1], p[2], p[3].toIntOrNull() ?: 0, p[4].toIntOrNull() ?: 0,
            p[5].split(",").filter { it.isNotBlank() })
    }

    /** Aggiunge (o sostituisce) la stagione: chiudere due volte la stessa stagione non la duplica. */
    fun aggiungi(l: List<Stagione>, s: Stagione): List<Stagione> = l.filter { it.stagione != s.stagione } + s

    /** Un giocatore che ha giocato per te: il nome (gli id dei ritirati vengono riusati), il ruolo, il massimo raggiunto. */
    data class Storico(val nome: String, val ruolo: String, val overall: Int, val presenze: Int, val gol: Int)

    fun encodeUndici(m: Map<String, Storico>): String = m.values.joinToString("\n") {
        "${it.nome}|${it.ruolo}|${it.overall}|${it.presenze}|${it.gol}"
    }

    fun decodeUndici(s: String?): Map<String, Storico> = s.orEmpty().lines().mapNotNull { r ->
        val p = r.split("|")
        if (p.size < 5) null else p[0] to Storico(p[0], p[1], p[2].toIntOrNull() ?: 0, p[3].toIntOrNull() ?: 0, p[4].toIntOrNull() ?: 0)
    }.toMap()

    /** A fine stagione: chi ha giocato almeno 10 partite entra nello storico (si tiene il massimo, presenze e gol si sommano). */
    fun aggiornaStorico(m: Map<String, Storico>, giocatori: List<Triple<Player, Int, Int>>): Map<String, Storico> {
        val out = m.toMutableMap()
        giocatori.filter { it.second >= 10 }.forEach { (p, pres, gol) ->
            val v = out[p.name]
            out[p.name] = if (v == null) Storico(p.name, p.role, p.overall, pres, gol)
                else v.copy(overall = maxOf(v.overall, p.overall), presenze = v.presenze + pres, gol = v.gol + gol)
        }
        return out
    }

    /** Miglior undici di sempre in 4-4-2: 1 portiere, 4 difensori, 4 centrocampisti, 2 attaccanti. */
    fun miglioreUndici(m: Map<String, Storico>): List<Storico> {
        fun top(r: String, n: Int) = m.values.filter { it.ruolo == r }
            .sortedWith(compareByDescending<Storico> { it.overall }.thenByDescending { it.presenze }).take(n)
        return top("P", 1) + top("D", 4) + top("C", 4) + top("A", 2)
    }

    /** Anni sulla panchina attuale (stagioni "2026/27": conta la differenza tra gli anni iniziali). */
    fun anniIncarico(inizio: String?, attuale: String): Int {
        val a = inizio?.take(4)?.toIntOrNull() ?: return 0
        val b = attuale.take(4).toIntOrNull() ?: return 0
        return (b - a).coerceAtLeast(0)
    }

    fun etichettaReputazione(r: Int): String = when {
        r >= 85 -> "Leggendaria"
        r >= 70 -> "Mondiale"
        r >= 55 -> "Continentale"
        r >= 40 -> "Nazionale"
        r >= 25 -> "Regionale"
        else -> "Locale"
    }

    // ---- Sicurezza del posto (altri allenatori) e cerca lavoro ----

    enum class Posto(val etichetta: String, val emoji: String) {
        LIBERO("Panchina libera", "🟢"), A_RISCHIO("A rischio", "🔴"), IN_BILICO("In bilico", "🟠"),
        STABILE("Stabile", "🟡"), SICURO("Sicuro", "⚪")
    }

    /** Posto dell'allenatore: [attesa] e [posizione] in classifica (1 = primo); fama alta protegge. */
    fun sicurezza(haAllenatore: Boolean, posizione: Int, attesa: Int, squadre: Int, fama: Int, giornate: Int): Posto {
        if (!haAllenatore) return Posto.LIBERO
        if (giornate < 5 || posizione <= 0) return Posto.STABILE   // troppo presto per giudicare
        val sotto = posizione - attesa                               // positivo = peggio delle attese
        val margine = squadre / 4 + fama / 25
        return when {
            sotto >= margine + 4 || (posizione > squadre - 3 && attesa <= squadre / 2) -> Posto.A_RISCHIO
            sotto >= margine -> Posto.IN_BILICO
            sotto <= -3 -> Posto.SICURO
            else -> Posto.STABILE
        }
    }

    /**
     * Probabilità che il club risponda con un'offerta alla tua candidatura: [rangoClub] 0 = club più forte
     * su [club] in tutto; la reputazione (0..100) indica fino a dove puoi arrivare. Posto libero +15%.
     */
    fun probabilitaCandidatura(reputazione: Int, rangoClub: Int, club: Int, posto: Posto): Double {
        val livelloClub = 1.0 - rangoClub.toDouble() / club.coerceAtLeast(1)   // 1 = top
        val livelloMio = reputazione.coerceIn(0, 100) / 100.0
        var p = 0.55 - (livelloClub - livelloMio) * 1.6
        if (posto == Posto.LIBERO) p += 0.15
        if (posto == Posto.SICURO) p -= 0.3
        return p.coerceIn(0.03, 0.9)
    }

    // ---- Centro pre-partita ----

    /** Media dei titolari per reparto (P, D, C, A); 0 se il reparto è vuoto. */
    fun reparti(xi: List<Player>): Map<String, Int> =
        listOf("P", "D", "C", "A").associateWith { r -> xi.filter { it.role == r }.map { it.overall }.average().takeIf { !it.isNaN() }?.toInt() ?: 0 }

    private val NOMI_REPARTO = mapOf("P" to "portiere", "D" to "difesa", "C" to "centrocampo", "A" to "attacco")

    /** Punti forti e deboli dell'avversario confrontati con i tuoi reparti opposti (la loro difesa contro il tuo attacco...). */
    fun fortiDeboli(miei: List<Player>, loro: List<Player>): Pair<List<String>, List<String>> {
        val m = reparti(miei); val l = reparti(loro)
        val contro = mapOf("P" to "A", "D" to "A", "C" to "C", "A" to "D")
        val forti = mutableListOf<String>(); val deboli = mutableListOf<String>()
        contro.forEach { (loroR, mioR) ->
            val a = l.getValue(loroR); val b = m.getValue(mioR)
            if (a == 0 || b == 0) return@forEach
            val testo = "${NOMI_REPARTO.getValue(loroR).replaceFirstChar { it.uppercase() }} $a contro il tuo ${NOMI_REPARTO.getValue(mioR)} $b"
            if (a >= b + 3) forti += testo
            if (a <= b - 3) deboli += testo
        }
        return forti to deboli
    }

    /** Giocatore chiave dell'avversario: il più forte, a parità il più giovane. */
    fun giocatoreChiave(xi: List<Player>): Player? = xi.maxWithOrNull(compareBy<Player> { it.overall }.thenByDescending { -it.age })

    // ---- Centro post-partita ----

    /** xG stimati dagli eventi: gol 0,35, parata 0,15, tiro fuori 0,07, più 0,04 per ogni altro tiro registrato. */
    fun xg(gol: Int, parate: Int, fuori: Int, tiri: Int): Double {
        val contati = gol + parate + fuori
        return gol * 0.35 + parate * 0.15 + fuori * 0.07 + (tiri - contati).coerceAtLeast(0) * 0.04
    }

    private val CITAZIONI_VITTORIA = listOf(
        "\"{s} gioca un calcio che fa sognare\", titola il giornale locale.",
        "\"Lezione di calcio\": la stampa applaude {s}.",
        "\"Qualcuno avvisi il resto del campionato\": {s} vola.",
        "L'opinionista in tv: \"{s}? Pratica, organizzata, perfino simpatica\"."
    )
    private val CITAZIONI_PARI = listOf(
        "\"Un punto a testa e tutti a casa\": cronaca senza entusiasmo per {s}.",
        "\"Pareggio giusto, noia anche\", scrive il quotidiano sportivo.",
        "La stampa: \"{s} non vince e non perde: il tifoso medio sbadiglia\"."
    )
    private val CITAZIONI_SCONFITTA = listOf(
        "\"Notte fonda\": la stampa non perdona {s}.",
        "\"Dov'era la squadra?\", chiede il titolo in prima pagina.",
        "Il talk show della sera processa {s}: \"Serve una scossa\".",
        "\"Lo spogliatoio si interroghi\": durissimo il commento su {s}."
    )

    /** Citazione della stampa dopo la partita: dipende dal risultato, sempre la stessa per lo stesso seme. */
    fun citazione(gf: Int, gs: Int, squadra: String, seme: Int): String {
        val l = when { gf > gs -> CITAZIONI_VITTORIA; gf == gs -> CITAZIONI_PARI; else -> CITAZIONI_SCONFITTA }
        return l[Math.floorMod(seme, l.size)].replace("{s}", squadra)
    }
}
