package it.androcalcio.engine

import kotlin.math.abs
import kotlin.random.Random

/**
 * Tifoserie e rivalità. Ogni club ha una curva con un nome e una passione (dai tifosi e dallo stadio).
 * Le rivalità storiche sono fisse (vedi Rivalita); quelle nuove nascono dagli incontri: più si gioca contro
 * una squadra, più cresce il punteggio, soprattutto con partite equilibrate e ricche di gol.
 * Ogni partita la curva di casa prepara una coreografia da sola: più è passionale, più scalda la squadra;
 * contro una rivale la curva ospite contesta e può arrivare una multa per le pirotecniche.
 */
object Tifoserie {
    const val KEY_RIVALI = "rivali_punteggi"
    const val SOGLIA_RIVALITA = 30

    private val NOMI = listOf("Brigata", "Commando", "Fossa", "Gruppo", "Furia", "Vecchia Guardia", "Fedelissimi", "Ultras")

    fun curva(nome: String, sigla: String): String = "${NOMI[Math.floorMod(nome.hashCode(), NOMI.size)]} $sigla"

    /** Passione 20..99: nasce dai tifosi (0..100) e dalla capienza dello stadio. */
    fun passione(tifosi: Int, capienza: Int): Int = (tifosi * 0.7 + (capienza / 1000).coerceAtMost(30)).toInt().coerceIn(20, 99)

    fun decodePunteggi(s: String?): Map<String, Int> = s.orEmpty().split(";").mapNotNull {
        val kv = it.split("="); if (kv.size != 2) null else sbloccaNome(kv[0]) to (kv[1].toIntOrNull() ?: return@mapNotNull null)
    }.toMap()

    fun encodePunteggi(m: Map<String, Int>): String = m.entries.joinToString(";") { "${proteggiNome(it.key)}=${it.value}" }

    /** Nomi squadra con ';' o '=' (i separatori) vengono scritti in forma protetta e riletti uguali. */
    private fun proteggiNome(n: String) = n.replace("%", "%25").replace(";", "%3B").replace("=", "%3D")
    private fun sbloccaNome(n: String) = n.replace("%3B", ";").replace("%3D", "=").replace("%25", "%")

    /** Ogni incontro aggiunge punti alla rivalità con l'avversario: partita equilibrata e con gol valgono di più. */
    fun aggiorna(punteggi: Map<String, Int>, avversario: String, gf: Int, gs: Int): Map<String, Int> {
        var p = 10
        if (abs(gf - gs) <= 1) p += 10
        if (gf + gs >= 4) p += 5
        return punteggi + (avversario to (punteggi[avversario] ?: 0) + p)
    }

    /** Rivale attuale: la storica (intensità 100) oppure la squadra con il punteggio più alto sopra soglia. */
    fun rivale(nome: String, punteggi: Map<String, Int>, amiche: List<String> = emptyList()): Pair<String, Int>? =
        Rivalita.rivaleDi(nome)?.let { it to 100 }
            ?: punteggi.filterKeys { it !in amiche }.maxByOrNull { it.value }?.takeIf { it.value >= SOGLIA_RIVALITA }?.toPair()

    data class Coreografia(val testo: String, val qualita: Int, val moraleCasa: Int, val pressioneOspiti: Int, val multa: Long)

    /** La curva prepara la coreografia da sola: il tipo dipende da derby e rivalità, la qualità da passione e caso. */
    fun coreografia(curva: String, passione: Int, rivalita: Boolean, derby: Boolean, rng: Random): Coreografia {
        val tipi = when {
            derby -> listOf("pirotecnica e striscione contro la rivale", "bandieroni e coro di derby")
            rivalita -> listOf("coro di sfida e striscioni", "torce e cori contro gli avversari")
            else -> listOf("bandieroni", "striscione di sostegno", "coreografia coi colori sociali", "coro continuo")
        }
        val tipo = tipi.random(rng)
        val q = (passione * 0.6 + rng.nextInt(0, 41)).toInt().coerceIn(10, 100)
        val morale = when { q >= 75 -> 4; q >= 50 -> 2; else -> 1 }
        val pressione = if (rivalita) (if (derby) 3 else 2) else 0
        val multa = if (derby && tipo.startsWith("pirotecnica") && rng.nextInt(100) < 30) 20_000L + passione * 200L else 0L
        val coda = if (multa > 0) " · pirotecnica: il club paga la multa di ${multa / 1000}k" else ""
        return Coreografia("$curva: $tipo (qualità $q)$coda", q, morale, pressione, multa)
    }

    // ---- Umore della curva (chiave "ultras", 0..100), mercato, contestazioni, scioperi, cori, storico ----
    const val KEY_UMORE = "ultras"
    const val KEY_SCIOPERO = "sciopero"          // giornate in casa di sciopero ancora da scontare
    const val KEY_SERIE = "tifo_serie"           // vittorie di fila (per i cori)
    const val KEY_STORICO = "coreo_storico"      // ultime coreografie
    const val ATMOSFERA_SCIOPERO = 40            // curva vuota: nessuna spinta del pubblico
    const val UMORE_INIZIALE = 60
    const val SOGLIA_CONTESTAZIONE = 30
    const val SOGLIA_SCIOPERO = 15
    const val STAGIONI_BANDIERA = 5
    const val OVERALL_BIG = 84
    const val MAX_STORICO = 20

    fun bandiera(stagioniNelClub: Int) = stagioniNelClub >= STAGIONI_BANDIERA

    /** Giornate di sciopero: più l'umore è basso, più è lungo (1..5). */
    fun giornateSciopero(umore: Int): Int = (5 - umore.coerceAtLeast(0) / 8).coerceIn(1, 5)

    data class EventoMercato(val delta: Int, val testo: String?, val sciopero: Int)

    /** Cessione: il migliore della rosa o una bandiera costano -10; una bandiera ceduta con umore sotto 30 fa scioperare. */
    fun cessione(nome: String, eraIlMigliore: Boolean, stagioniNelClub: Int, umore: Int, scioperoInCorso: Boolean): EventoMercato {
        val band = bandiera(stagioniNelClub)
        if (!eraIlMigliore && !band) return EventoMercato(0, null, 0)
        val sciopero = if (band && umore < SOGLIA_CONTESTAZIONE && !scioperoInCorso) giornateSciopero(umore) else 0
        val chi = if (band) "la bandiera $nome" else "il migliore, $nome"
        val coda = if (sciopero > 0) " La curva proclama $sciopero giornate di sciopero." else ""
        val cosa = if (band) "della bandiera" else "del migliore"
        return EventoMercato(-10, "La curva non perdona la cessione $cosa: via $chi (umore -10).$coda", sciopero)
    }

    /** Acquisto: un big (84+) vale +5; se arriva da un club rivale -5 (i due effetti si sommano). */
    fun acquisto(nome: String, overall: Int, daRivale: Boolean): EventoMercato {
        var d = 0; val note = ArrayList<String>()
        if (overall >= OVERALL_BIG) { d += 5; note += "la curva festeggia l'arrivo di $nome (+5)" }
        if (daRivale) { d -= 5; note += "$nome arriva dai rivali: striscioni di protesta (-5)" }
        return EventoMercato(d, note.takeIf { it.isNotEmpty() }?.joinToString("; ")?.replaceFirstChar { it.uppercase() }?.plus("."), 0)
    }

    data class Esito(
        val umore: Int, val serie: Int, val coro: String?, val moraleCoro: Int,
        val contestazione: Boolean, val sciopero: Int, val testo: String?
    )

    /**
     * Dopo ogni partita: vittoria +4, pari 0, sconfitta -5; derby vinto +3 in più, perso -3 in più; prezzi alti -penalitaPrezzi.
     * Cori dopo un derby vinto o 3 vittorie di fila (morale +1). Sotto 30 contestazione (solo dopo una sconfitta),
     * sotto 15 sciopero (se non già in corso).
     */
    fun dopoPartita(umore: Int, serie: Int, gf: Int, gs: Int, derby: Boolean, penalitaPrezzi: Int, scioperoInCorso: Boolean, curva: String): Esito {
        val vinta = gf > gs; val persa = gf < gs
        var d = if (vinta) 4 else if (persa) -5 else 0
        if (derby && vinta) d += 3
        if (derby && persa) d -= 3
        d -= penalitaPrezzi.coerceAtLeast(0)
        val u = (umore + d).coerceIn(0, 100)
        val s = if (vinta) serie + 1 else 0
        val coro = when {
            derby && vinta -> "$curva canta per tutta la notte dopo il derby vinto"
            vinta && s >= 3 && s % 3 == 0 -> "$curva intona il coro della serie: $s vittorie di fila"
            else -> null
        }
        val contesta = persa && u < SOGLIA_CONTESTAZIONE
        val sciopero = if (u < SOGLIA_SCIOPERO && !scioperoInCorso) giornateSciopero(u) else 0
        val testo = when {
            sciopero > 0 -> "$curva proclama lo sciopero: $sciopero giornate in casa senza tifo, incasso dimezzato."
            contesta -> "$curva contesta squadra e società: striscione contro la dirigenza."
            else -> null
        }
        return Esito(u, s, coro, if (coro != null) 1 else 0, contesta, sciopero, testo)
    }

    /** Penalità per i prezzi: biglietto oltre il prezzo di riferimento. Ogni +25% sopra costa 1 punto, massimo 3. */
    fun penalitaPrezzi(prezzo: Long, riferimento: Long): Int =
        if (riferimento <= 0 || prezzo <= riferimento) 0 else (((prezzo - riferimento) * 4 / riferimento).toInt()).coerceIn(0, 3)

    /** Durante lo sciopero: incasso dimezzato, nessuna spinta del pubblico. */
    fun incassoSciopero(incasso: Long): Long = incasso / 2

    data class VoceStorico(val giorno: Long, val testo: String, val qualita: Int)

    fun decodeStorico(s: String?): List<VoceStorico> = s.orEmpty().split("\n").mapNotNull {
        val f = it.split("\t"); if (f.size != 3) null
        else VoceStorico(f[0].toLongOrNull() ?: return@mapNotNull null, f[1], f[2].toIntOrNull() ?: return@mapNotNull null)
    }

    fun encodeStorico(l: List<VoceStorico>): String =
        l.takeLast(MAX_STORICO).joinToString("\n") { "${it.giorno}\t${it.testo.replace('\t', ' ').replace('\n', ' ')}\t${it.qualita}" }

    fun aggiungiStorico(s: String?, v: VoceStorico): String = encodeStorico(decodeStorico(s) + v)

    // ---- Registro eventi della curva (chiave "tifo_eventi", ultimi 20): usa lo stesso formato dello storico, qualita = tipo ----
    const val KEY_EVENTI = "tifo_eventi"
    const val EV_CORO = 0
    const val EV_CONTESTAZIONE = 1
    const val EV_SCIOPERO = 2
    const val EV_MERCATO = 3

    fun aggiungiEvento(s: String?, giorno: Long, tipo: Int, testo: String): String = aggiungiStorico(s, VoceStorico(giorno, testo, tipo))

    /** Umore in parole, per la schermata. Le soglie sono quelle delle regole (30 contestazione, 15 sciopero). */
    fun statoUmore(umore: Int, sciopero: Int): String = when {
        sciopero > 0 -> "In sciopero"
        umore < SOGLIA_SCIOPERO -> "Sull'orlo dello sciopero"
        umore < SOGLIA_CONTESTAZIONE -> "In contestazione"
        umore < 50 -> "Freddi"
        umore < 75 -> "Tranquilli"
        else -> "Infuocati"
    }

    // ---- Squadre del computer: umore della curva aggiornato solo a fine stagione (chiave "tifo_squadre", nome=umore;...) ----
    const val KEY_SQUADRE = "tifo_squadre"

    /**
     * Umore a fine stagione dalla posizione finale (pos 0 = prima). Prima l'umore torna un po' verso 60 (1/5 della distanza),
     * poi: titolo +10, primo terzo +5, centro 0, ultimo terzo -8, ultime 3 -12. Valori da tarare dopo la prova.
     */
    fun umoreFineStagione(umore: Int, pos: Int, squadre: Int): Int {
        if (pos < 0 || squadre < 2) return umore.coerceIn(0, 100)
        val base = umore + (UMORE_INIZIALE - umore) / 5
        val frac = (squadre - 1 - pos).toDouble() / (squadre - 1)
        val d = when {
            pos == 0 -> 10
            pos >= squadre - 3 -> -12
            frac >= 2.0 / 3 -> 5
            frac >= 1.0 / 3 -> 0
            else -> -8
        }
        return (base + d).coerceIn(0, 100)
    }

    /** Sciopero semplificato: ogni giornata in casa di sciopero toglie metà dell'incasso di quella giornata. */
    fun taglioScioperoStagione(incassoStagione: Long, partiteInCasa: Int, giornate: Int): Long =
        if (giornate <= 0 || partiteInCasa <= 0 || incassoStagione <= 0) 0L
        else incassoSciopero(incassoStagione / partiteInCasa * giornate.coerceAtMost(partiteInCasa))
}
