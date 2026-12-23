package it.androcalcio.engine

import it.androcalcio.data.Youth
import kotlin.random.Random

/**
 * Scuole calcio affiliate (richiesta di Marco 09/12, punto 2).
 * Il club si affilia a scuole calcio del territorio, pagando una quota all'anno: da [MIN_AFFILIATE] (reputazione 0) a [MAX_AFFILIATE] (reputazione 100), vedi [limite].
 * Ogni stagione ogni scuola segnala bambini di 7-9 anni. Il club li segue al massimo [MAX_ANNI] stagioni:
 * li valuta con l'allenatore delle giovanili, poi li promuove nel vivaio (da [Giovanili.ETA_MIN] anni) o li manda via.
 * Dopo [MAX_ANNI] stagioni chi non è stato promosso torna a giocare con gli amici.
 * Solo la squadra di Marco: il motore delle altre squadre non cambia. Salvato come testo nello stato "scuole_calcio".
 */
object ScuoleCalcio {
    /** Tetto assoluto delle affiliazioni (con reputazione 100). */
    const val MAX_AFFILIATE = 10
    /** Affiliazioni possibili con reputazione 0. */
    const val MIN_AFFILIATE = 3
    /** Scuole del territorio tra cui scegliere (lavoro 4). */
    const val NUM_SCUOLE = 20
    const val MAX_ANNI = 5
    const val ETA_MIN_SEGNALATI = 7
    const val ETA_MAX_SEGNALATI = 9
    const val CHIAVE = "scuole_calcio"

    data class Scuola(val id: Int, val nome: String, val qualita: Int, val ruolo: String, val costo: Long)

    data class Bambino(
        val id: Long, val scuola: Int, val nome: String, val ruolo: String, val eta: Int,
        val livello: Int, val potenziale: Int, val naz: String,
        val anni: Int,            // stagioni in cui il club lo segue (1..MAX_ANNI)
        val valutazioni: Int,     // quante volte l'allenatore delle giovanili lo ha valutato
        val valutatoIn: String    // stagione dell'ultima valutazione ("" = mai)
    )

    data class Stato(val teamId: Long, val affiliate: List<Int>, val bambini: List<Bambino>, val prossimoId: Long) {
        companion object { fun vuoto(teamId: Long) = Stato(teamId, emptyList(), emptyList(), 1) }
    }

    // Nomi di fantasia, un po' scherzosi (tono del gioco)
    private val NOMI = listOf(
        "Scuola Calcio Stella Azzurra", "ASD Piccoli Campioni", "Accademia Pulcini d'Oro", "Junior Club Aurora",
        "Polisportiva San Giorgio", "Oratorio Don Bosco", "Real Cortile", "Atletico Periferia",
        "Sporting Quartiere", "Dinamo Parrocchia", "Football Academy Bar Sport", "Virtus Campetto"
    )
    // Altre 8 scuole (lavoro 4): le prime 12 e il loro ordine non cambiano, così le scuole già affiliate nei salvataggi restano le stesse
    private val NOMI_NUOVI = listOf(
        "Accademia Sotto il Ponte", "Scuola Calcio Gol e Merenda", "Giovani Promesse del Rione", "Calcio Baby Il Tacco d'Oro",
        "Polisportiva Santa Rita", "Pulcini Fuoriclasse", "Villaggio del Pallone", "Campetto dei Sogni"
    )
    private val SPEC = listOf("", "P", "D", "C", "A")

    /** Quante scuole puoi avere affiliate: 3 con reputazione 0, 10 con reputazione 100. */
    fun limite(reputazione: Int): Int =
        (MIN_AFFILIATE + (MAX_AFFILIATE - MIN_AFFILIATE) * reputazione.coerceIn(0, 100) / 100.0).toInt().coerceIn(MIN_AFFILIATE, MAX_AFFILIATE)

    /** Le [NUM_SCUOLE] scuole del territorio del club: sempre le stesse per quel club. Le prime 6 (id 0-5) sono quelle di prima. */
    fun catalogo(teamId: Long, scala: Double): List<Scuola> {
        val r = Random(teamId * 7_919 + 11)
        val vecchi = NOMI.indices.shuffled(r).map { NOMI[it] }   // stesso mescolamento di prima: id 0-5 invariati
        val nomi = vecchi + NOMI_NUOVI.shuffled(Random(teamId * 7_919 + 13))
        return nomi.take(NUM_SCUOLE).mapIndexed { i, n ->
            val q = r.nextInt(1, 6)
            Scuola(i, n, q, SPEC[r.nextInt(SPEC.size)], costo(q, scala))
        }.sortedByDescending { it.qualita }
    }

    /** Quota annua: cresce con la qualità della scuola, in proporzione alla categoria del club (scala 0,3..1). */
    fun costo(qualita: Int, scala: Double): Long = ((qualita * 25_000L * scala.coerceIn(0.3, 1.0)).toLong() / 1_000L) * 1_000L

    fun ruoloNome(r: String) = when (r) { "P" -> "portieri"; "D" -> "difensori"; "C" -> "centrocampisti"; "A" -> "attaccanti"; else -> "tutti i ruoli" }

    /** Bambini segnalati da una scuola a inizio stagione: 3 dalle scuole forti (4-5 stelle), altrimenti 2. */
    fun segnala(s: Scuola, naz: String, primoId: Long, rng: Random, bonusVivaio: Int = 0): List<Bambino> {
        val n = if (s.qualita >= 4) 3 else 2
        val ruoli = listOf("P", "D", "C", "A")
        return List(n) { i ->
            val eta = rng.nextInt(ETA_MIN_SEGNALATI, ETA_MAX_SEGNALATI + 1)
            val pot = (48 + s.qualita * 4 + bonusVivaio + rng.nextInt(-8, 15)).coerceIn(45, 94)
            val ruolo = if (s.ruolo.isNotEmpty() && rng.nextInt(100) < 50) s.ruolo else ruoli[rng.nextInt(ruoli.size)]
            Bambino(primoId + i, s.id, Nomi.genera(rng, naz), ruolo, eta,
                Giovanili.overallAllEta(pot, eta, rng), pot, naz, 1, 0, "")
        }
    }

    /** Un anno nella scuola: cresce meno che nel vivaio, di più se la scuola è buona. */
    fun cresci(b: Bambino, qualita: Int, rng: Random): Bambino {
        val anniRimasti = (19 - b.eta).coerceAtLeast(1)
        val base = (b.potenziale - b.livello).toDouble() / anniRimasti * (0.6 + rng.nextDouble() * 0.4)
        val delta = Math.round(base + (qualita - 3) / 2.0).toInt().coerceIn(0, (b.potenziale - b.livello).coerceAtLeast(0))
        return b.copy(eta = b.eta + 1, livello = b.livello + delta, anni = b.anni + 1)
    }

    fun puoEntrareNelVivaio(b: Bambino) = b.eta >= Giovanili.ETA_MIN
    fun ultimoAnno(b: Bambino) = b.anni >= MAX_ANNI

    /** Quanto conosce il bambino l'allenatore delle giovanili: base dalla sua abilità, +8 per ogni valutazione. */
    fun conoscenza(b: Bambino, coachSkill: Int) = (Conoscenza.daStaff(coachSkill) + b.valutazioni * 8).coerceAtMost(95)

    /** Un Youth "finto" con gli stessi numeri, per riusare stime e stelle del vivaio. */
    fun comeYouth(b: Bambino, teamId: Long, season: String) =
        Youth(id = 900_000L + b.id, teamId = teamId, season = season, name = b.nome, role = b.ruolo,
            age = b.eta, overall = b.livello, potential = b.potenziale, nationality = b.naz)

    /** Il bambino entra nel vivaio come Youth vero (id nuovo dal database). */
    fun inVivaio(b: Bambino, teamId: Long, season: String) = comeYouth(b, teamId, season).copy(id = 0)

    /** Consiglio dell'allenatore delle giovanili. */
    fun consiglio(b: Bambino, potStimato: Int?): String = when {
        ultimoAnno(b) && !puoEntrareNelVivaio(b) -> "Ultimo anno con noi ma è ancora piccolo: a fine stagione andrà via."
        ultimoAnno(b) && (potStimato ?: 0) >= 65 -> "Ultimo anno: promuovilo nel vivaio, o lo perdiamo."
        ultimoAnno(b) -> "Ultimo anno e potenziale modesto: può andare."
        potStimato == null -> "Non lo conosco ancora abbastanza: valutiamolo."
        potStimato >= 75 && puoEntrareNelVivaio(b) -> "Talento vero: portiamolo subito nel vivaio."
        potStimato >= 75 -> "Talento vero: seguiamolo finché ha l'età per il vivaio."
        potStimato < 55 -> "Difficilmente diventerà un calciatore: mandiamolo via."
        else -> "Seguiamolo ancora un anno."
    }

    // ---- Salvataggio come testo ----
    fun encode(s: Stato): String = buildString {
        append("${s.teamId};${s.prossimoId};${s.affiliate.joinToString(",")}")
        s.bambini.forEach { b ->
            append("\n")
            append(listOf(b.id, b.scuola, b.ruolo, b.eta, b.livello, b.potenziale, b.naz, b.anni, b.valutazioni, b.valutatoIn, b.nome.replace("|", " ").replace("\n", " ")).joinToString("|"))
        }
    }

    fun decode(testo: String?, teamId: Long): Stato {
        val righe = testo.orEmpty().lines()
        val testa = righe.firstOrNull()?.split(";") ?: return Stato.vuoto(teamId)
        if (testa.getOrNull(0)?.toLongOrNull() != teamId) return Stato.vuoto(teamId)   // altra squadra: si riparte da zero
        val prossimo = testa.getOrNull(1)?.toLongOrNull() ?: 1
        val aff = testa.getOrNull(2).orEmpty().split(",").mapNotNull { it.toIntOrNull() }
        val bambini = righe.drop(1).mapNotNull { r ->
            val p = r.split("|", limit = 11)
            if (p.size < 11) return@mapNotNull null
            Bambino(p[0].toLongOrNull() ?: return@mapNotNull null, p[1].toIntOrNull() ?: return@mapNotNull null, p[10], p[2],
                p[3].toIntOrNull() ?: return@mapNotNull null, p[4].toIntOrNull() ?: return@mapNotNull null,
                p[5].toIntOrNull() ?: return@mapNotNull null, p[6], p[7].toIntOrNull() ?: 1, p[8].toIntOrNull() ?: 0, p[9])
        }
        return Stato(teamId, aff, bambini, prossimo)
    }

    data class FineStagione(val stato: Stato, val cresciuti: Int, val via: List<String>, val nuovi: Int, val costo: Long, val disdette: List<String>)

    /**
     * Fine stagione: i bambini crescono di un anno; chi ha finito i [MAX_ANNI] anni va via;
     * le affiliazioni si rinnovano se il budget basta (altrimenti la scuola più cara si disdice); arrivano le nuove segnalazioni.
     */
    fun fineStagione(st: Stato, catalogo: List<Scuola>, budget: Long, naz: String, rng: Random, bonusVivaio: Int = 0): FineStagione {
        val perId = catalogo.associateBy { it.id }
        val cresciuti = st.bambini.map { b -> cresci(b, perId[b.scuola]?.qualita ?: 3, rng) }
        val (restano, vanno) = cresciuti.partition { it.anni <= MAX_ANNI }
        // Rinnovo delle affiliazioni: si tengono finché il budget basta, partendo dalla scuola migliore
        var spesa = 0L
        val tenute = ArrayList<Int>(); val disdette = ArrayList<String>()
        st.affiliate.mapNotNull { perId[it] }.sortedByDescending { it.qualita }.forEach { s ->
            if (spesa + s.costo <= budget) { spesa += s.costo; tenute += s.id } else disdette += s.nome
        }
        // Chi era in una scuola disdetta resta seguito fino alla scadenza (niente penalità per i bambini)
        var id = st.prossimoId
        val nuovi = ArrayList<Bambino>()
        tenute.mapNotNull { perId[it] }.forEach { s ->
            val l = segnala(s, naz, id, rng, bonusVivaio); id += l.size; nuovi += l
        }
        return FineStagione(Stato(st.teamId, tenute, restano + nuovi, id), restano.size, vanno.map { it.nome }, nuovi.size, spesa, disdette)
    }
}
