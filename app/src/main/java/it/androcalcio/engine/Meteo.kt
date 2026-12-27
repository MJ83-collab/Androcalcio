package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/** Meteo e campo: cambiano la voglia di segnare, la fatica e il rischio di brutte partite. */
object Meteo {
    enum class Tempo(val nome: String, val icona: String, val gol: Double, val fatica: Double) {
        SOLE("Sole", "☀", 1.00, 1.00),
        NUVOLOSO("Nuvoloso", "☁", 1.00, 1.00),
        PIOGGIA("Pioggia", "🌧", 0.94, 1.10),
        NEBBIA("Nebbia", "🌫", 0.96, 1.00),
        VENTO("Vento", "💨", 0.95, 1.05),
        NEVE("Neve", "❄", 0.88, 1.25),
        CALDO("Caldo torrido", "🔥", 0.97, 1.30)
    }

    enum class Campo(val nome: String, val gol: Double) {
        OTTIMO("Ottimo", 1.03), BUONO("Buono", 1.0), DISCRETO("Discreto", 0.98), PESANTE("Pesante", 0.94), PESSIMO("Pessimo", 0.90)
    }

    /**
     * Condizioni di una partita. [sera]: partita serale (solo grafica). [cambio]: il tempo cambia durante la partita
     * (es. comincia a piovere nel secondo tempo); null = resta uguale.
     */
    data class Condizioni(val tempo: Tempo, val campo: Campo, val sera: Boolean = false, val cambio: Cambio? = null) {
        /** Moltiplicatore sui gol attesi. */
        fun fattoreGol() = tempo.gol * campo.gol
        fun descrizione() = "${tempo.icona} ${tempo.nome} · campo ${campo.nome.lowercase()}"
    }

    /** mese 1..12 (agosto = 8). Estate calda, inverno piovoso e nevoso. */
    fun tempo(mese: Int, rng: Random): Tempo {
        val r = rng.nextDouble()
        return when (mese) {
            6, 7, 8 -> if (r < 0.35) Tempo.CALDO else if (r < 0.80) Tempo.SOLE else if (r < 0.92) Tempo.NUVOLOSO else Tempo.PIOGGIA
            12, 1, 2 -> if (r < 0.15) Tempo.NEVE else if (r < 0.40) Tempo.PIOGGIA else if (r < 0.55) Tempo.NEBBIA else if (r < 0.80) Tempo.NUVOLOSO else Tempo.SOLE
            3, 4, 5, 9, 10, 11 -> if (r < 0.30) Tempo.PIOGGIA else if (r < 0.40) Tempo.VENTO else if (r < 0.50) Tempo.NEBBIA else if (r < 0.75) Tempo.NUVOLOSO else Tempo.SOLE
            else -> Tempo.NUVOLOSO
        }
    }

    /**
     * Stato del campo: manto ibrido e riscaldamento (migliorie) lo tengono bene sotto pioggia e neve;
     * la manutenzione dipende dal livello del curatore (0..3).
     */
    fun campo(tempo: Tempo, ibrido: Boolean, riscaldamento: Boolean, manutenzione: Int, rng: Random): Campo {
        var punti = 3 + manutenzione.coerceIn(0, 3) / 2 + (if (ibrido) 1 else 0)
        if (tempo == Tempo.PIOGGIA) punti -= if (ibrido) 1 else 2
        if (tempo == Tempo.NEVE) punti -= if (riscaldamento) 1 else 3
        if (tempo == Tempo.CALDO) punti -= 1
        punti += rng.nextInt(-1, 2)
        return when {
            punti >= 5 -> Campo.OTTIMO
            punti == 4 -> Campo.BUONO
            punti == 3 -> Campo.DISCRETO
            punti == 2 -> Campo.PESANTE
            else -> Campo.PESSIMO
        }
    }

    /** Il mese di una giornata: da agosto a maggio, in proporzione. */
    fun meseDellaGiornata(giornata: Int, totali: Int): Int {
        val idx = ((giornata - 1) * 10 / totali.coerceAtLeast(1)).coerceIn(0, 9)
        return intArrayOf(8, 9, 10, 11, 12, 1, 2, 3, 4, 5)[idx]
    }

    // ------------------------------------------------------------------ clima per zona (meteo stile FM)

    /** Zone di clima: cambiano quanto spesso piove, nevica o fa caldo. [SUD] ha le stagioni rovesciate. */
    enum class Zona { MEDITERRANEA, TEMPERATA, ATLANTICA, FREDDA, SUD, TROPICALE }

    fun zona(nazione: String): Zona = when (nazione) {
        "Italia", "Spagna", "Portogallo", "Grecia", "Turchia" -> Zona.MEDITERRANEA
        "Inghilterra", "Scozia", "Olanda", "Belgio" -> Zona.ATLANTICA
        "Norvegia", "Svezia", "Danimarca", "Polonia", "Ucraina", "Russia" -> Zona.FREDDA
        "Argentina", "Uruguay", "Cile", "Paraguay" -> Zona.SUD
        "Brasile", "Colombia", "Ecuador", "Perù" -> Zona.TROPICALE
        else -> Zona.TEMPERATA   // Francia, Germania, Svizzera, Austria, Rep. Ceca, Croazia, Serbia, Giappone, Stati Uniti...
    }

    // Pesi nell'ordine di Tempo: SOLE, NUVOLOSO, PIOGGIA, NEBBIA, VENTO, NEVE, CALDO (estate, inverno, mezze stagioni)
    private val PESI: Map<Zona, Triple<IntArray, IntArray, IntArray>> = mapOf(
        Zona.MEDITERRANEA to Triple(intArrayOf(45, 10, 5, 0, 5, 0, 35), intArrayOf(30, 25, 25, 8, 7, 5, 0), intArrayOf(40, 25, 20, 5, 8, 0, 2)),
        Zona.TEMPERATA to Triple(intArrayOf(45, 12, 10, 0, 5, 0, 28), intArrayOf(20, 25, 25, 15, 5, 10, 0), intArrayOf(25, 25, 30, 10, 10, 0, 0)),
        Zona.ATLANTICA to Triple(intArrayOf(35, 30, 20, 2, 10, 0, 3), intArrayOf(10, 25, 35, 10, 15, 5, 0), intArrayOf(15, 30, 35, 5, 15, 0, 0)),
        Zona.FREDDA to Triple(intArrayOf(45, 20, 15, 0, 8, 0, 12), intArrayOf(10, 20, 10, 10, 10, 40, 0), intArrayOf(20, 25, 25, 10, 10, 10, 0)),
        Zona.SUD to Triple(intArrayOf(50, 10, 10, 0, 5, 0, 25), intArrayOf(25, 25, 25, 12, 8, 5, 0), intArrayOf(35, 25, 25, 5, 10, 0, 0)),
        Zona.TROPICALE to Triple(intArrayOf(30, 15, 35, 0, 5, 0, 15), intArrayOf(30, 15, 35, 0, 5, 0, 15), intArrayOf(30, 15, 35, 0, 5, 0, 15))
    )

    /** Tempo per mese (1..12) e zona. Nell'emisfero sud ([Zona.SUD]) l'estate è a dicembre-febbraio. */
    fun tempo(mese: Int, zona: Zona, rng: Random): Tempo {
        val m = if (zona == Zona.SUD) (mese + 5) % 12 + 1 else mese
        val (estate, inverno, mezze) = PESI.getValue(zona)
        val pesi = when (m) { 6, 7, 8 -> estate; 12, 1, 2 -> inverno; else -> mezze }
        var r = rng.nextInt(pesi.sum())
        Tempo.values().forEachIndexed { i, t -> r -= pesi[i]; if (r < 0) return t }
        return Tempo.NUVOLOSO
    }

    // ------------------------------------------------------------------ tempo che cambia in partita

    /** Il tempo cambia al [minuto]: da quel momento valgono [tempo] e [campo]. */
    data class Cambio(val minuto: Int, val tempo: Tempo, val campo: Campo)

    /** Probabilità che il tempo cambi durante una partita. */
    const val PROB_CAMBIO = 0.20

    /** Come può cambiare ogni tempo (es. il caldo finisce in un temporale, la nebbia si alza). */
    private val CAMBI: Map<Tempo, List<Tempo>> = mapOf(
        Tempo.SOLE to listOf(Tempo.NUVOLOSO, Tempo.VENTO),
        Tempo.NUVOLOSO to listOf(Tempo.PIOGGIA, Tempo.PIOGGIA, Tempo.SOLE, Tempo.VENTO),
        Tempo.PIOGGIA to listOf(Tempo.NUVOLOSO, Tempo.VENTO),
        Tempo.NEBBIA to listOf(Tempo.NUVOLOSO),
        Tempo.VENTO to listOf(Tempo.PIOGGIA, Tempo.NUVOLOSO),
        Tempo.NEVE to listOf(Tempo.NUVOLOSO),
        Tempo.CALDO to listOf(Tempo.PIOGGIA)
    )

    /** Cambio di tempo tra il 25' e l'80' (o null). Pioggia e neve nuove peggiorano il campo di un gradino. */
    fun cambio(tempo: Tempo, campo: Campo, rng: Random): Cambio? {
        if (rng.nextDouble() >= PROB_CAMBIO) return null
        val nuovo = CAMBI.getValue(tempo).let { it[rng.nextInt(it.size)] }
        val c = if (nuovo == Tempo.PIOGGIA || nuovo == Tempo.NEVE) peggiore(campo) else campo
        return Cambio(25 + rng.nextInt(56), nuovo, c)
    }

    fun peggiore(c: Campo): Campo = Campo.values()[(c.ordinal + 1).coerceAtMost(Campo.values().size - 1)]

    /** Tempo e campo validi a un certo minuto. */
    fun alMinuto(c: Condizioni, minuto: Int): Pair<Tempo, Campo> =
        c.cambio?.takeIf { minuto >= it.minuto }?.let { it.tempo to it.campo } ?: (c.tempo to c.campo)

    /** Usura del prato 0..1 durante la partita (per la grafica): cresce col tempo, più in fretta con pioggia, neve e campo cattivo. */
    fun usura(campo: Campo, tempo: Tempo, minuto: Int): Float {
        val base = 0.15f + 0.12f * campo.ordinal + when (tempo) { Tempo.PIOGGIA -> 0.25f; Tempo.NEVE -> 0.20f; else -> 0f }
        return (base * minuto.coerceIn(0, 120) / 90f).coerceIn(0f, 1f)
    }

    /** Prato rovinato al [minuto] contando anche il cambio di tempo: non torna mai indietro. */
    fun usuraPartita(c: Condizioni, minuto: Int): Float {
        val k = c.cambio?.takeIf { minuto > it.minuto } ?: return usura(c.campo, c.tempo, minuto)
        val dopo = usura(k.campo, k.tempo, minuto) - usura(k.campo, k.tempo, k.minuto)
        return (usura(c.campo, c.tempo, k.minuto) + dopo.coerceAtLeast(0f)).coerceIn(0f, 1f)
    }

    /** Minuti di [tempo] caduti fino a [minuto] (prima e dopo il cambio). */
    private fun minutiDi(c: Condizioni, tempo: Tempo, minuto: Int): Int {
        val m = minuto.coerceIn(0, 120)
        val k = c.cambio ?: return if (c.tempo == tempo) m else 0
        return (if (c.tempo == tempo) minOf(m, k.minuto) else 0) + (if (k.tempo == tempo) (m - k.minuto).coerceAtLeast(0) else 0)
    }

    const val MAX_POZZE = 10

    /** Pozzanghere sul campo: dipendono dalla pioggia caduta e da quanto il campo è pesante; restano se smette. */
    fun pozzanghere(c: Condizioni, minuto: Int): Int {
        val pioggia = minutiDi(c, Tempo.PIOGGIA, minuto)
        val gia = if (c.tempo != Tempo.PIOGGIA) 0 else when (c.campo) { Campo.PESSIMO -> 6; Campo.PESANTE -> 4; else -> 1 }
        return (gia + pioggia / 15).coerceAtMost(MAX_POZZE)
    }

    /** Neve a terra 0..1. */
    fun neveATerra(c: Condizioni, minuto: Int): Float {
        val neve = minutiDi(c, Tempo.NEVE, minuto)
        return ((if (c.tempo == Tempo.NEVE) 0.25f else 0f) + neve / 120f).coerceIn(0f, 1f)
    }

    // ------------------------------------------------------------------ partite di sera

    /** Coppe continentali sempre di sera; le altre partite una su tre, sempre la stessa per quella giornata e quel campo. */
    fun sera(stagione: String, giornata: Int, casaId: Long, coppaContinentale: Boolean): Boolean =
        coppaContinentale || Math.floorMod((stagione.hashCode() * 31 + giornata) * 17 + casaId.toInt(), 3) == 0

    // ------------------------------------------------------------------ effetti in partita (tetto 8%)

    /** Peso massimo del meteo su ogni aspetto del gioco. */
    const val MAX_EFFETTO = 0.08

    /**
     * Moltiplicatori in partita (1.0 = nessun effetto), ognuno entro ±[MAX_EFFETTO].
     * [passaggi] e [dribbling]: precisione; [tiriLontani] e [cross]: palle alte e lunghe; [portiere]: sicurezza tra i pali;
     * [fatica]: quanto in fretta cala la condizione; [infortuni]: rischio di farsi male.
     */
    data class Effetti(
        val passaggi: Double = 1.0, val dribbling: Double = 1.0, val tiriLontani: Double = 1.0, val cross: Double = 1.0,
        val portiere: Double = 1.0, val fatica: Double = 1.0, val infortuni: Double = 1.0
    )

    fun effetti(tempo: Tempo, campo: Campo): Effetti {
        var pa = 0.0; var dr = 0.0; var tl = 0.0; var cr = 0.0; var gk = 0.0; var fa = 0.0; var inf = 0.0
        when (tempo) {
            Tempo.PIOGGIA -> { pa -= 0.04; dr -= 0.04; gk -= 0.02; fa += 0.03 }
            Tempo.NEVE -> { pa -= 0.05; dr -= 0.05; cr -= 0.02; fa += 0.06; inf += 0.03 }
            Tempo.VENTO -> { tl -= 0.06; cr -= 0.05; pa -= 0.01 }
            Tempo.NEBBIA -> { gk -= 0.05; cr -= 0.02 }
            Tempo.CALDO -> { fa += 0.08; pa -= 0.01 }
            Tempo.SOLE, Tempo.NUVOLOSO -> Unit
        }
        when (campo) {
            Campo.OTTIMO -> { pa += 0.01; dr += 0.01 }
            Campo.BUONO, Campo.DISCRETO -> Unit
            Campo.PESANTE -> { pa -= 0.02; dr -= 0.03; fa += 0.03; inf += 0.02 }
            Campo.PESSIMO -> { pa -= 0.04; dr -= 0.05; fa += 0.05; inf += 0.06 }
        }
        fun t(v: Double) = 1.0 + v.coerceIn(-MAX_EFFETTO, MAX_EFFETTO)
        return Effetti(t(pa), t(dr), t(tl), t(cr), t(gk), t(fa), t(inf))
    }

    fun effetti(c: Condizioni, minuto: Int = 0): Effetti = alMinuto(c, minuto).let { (t, k) -> effetti(t, k) }

    /** Peso del meteo su una squadra in partita: [centrocampo], [attacco], [portiere], [fatica], [infortuni]. */
    data class Peso(
        val centrocampo: Double = 1.0, val attacco: Double = 1.0, val portiere: Double = 1.0,
        val fatica: Double = 1.0, val infortuni: Double = 1.0
    )

    /**
     * Il meteo è uguale per le due squadre, ma pesa di più su chi gioca di dribbling (dr), tira da lontano (ti)
     * o va sulle fasce (cross). Ogni valore resta entro ±[MAX_EFFETTO].
     */
    fun peso(e: Effetti, xi: List<Player>, fasce: Fasce): Peso {
        if (e == Effetti()) return Peso()
        val campo = xi.filter { it.role != "P" }
        fun media(f: (Player) -> Int) = if (campo.isEmpty()) 60.0 else campo.map(f).average()
        val wDr = (media { Scala.piena(it.dr) } / 60.0).coerceIn(0.6, 1.4)
        val wTi = (media { Scala.piena(it.ti) } / 60.0).coerceIn(0.6, 1.4)
        val wCr = when (fasce) { Fasce.LATERALE -> 1.4; Fasce.CENTRALE -> 0.6; Fasce.MISTO -> 1.0 }
        val mid = (e.passaggi - 1) + (e.dribbling - 1) * 0.5 * wDr
        val atk = (e.tiriLontani - 1) * 0.6 * wTi + (e.cross - 1) * 0.6 * wCr + (e.dribbling - 1) * 0.4 * wDr
        fun t(v: Double) = 1.0 + v.coerceIn(-MAX_EFFETTO, MAX_EFFETTO)
        return Peso(t(mid), t(atk), e.portiere, e.fatica, e.infortuni)
    }

    /** Testo della telecronaca quando il tempo cambia (comincia con "Meteo:", come "Recupero:"). */
    fun testoCambio(c: Cambio): String = "Meteo: " + when (c.tempo) {
        Tempo.PIOGGIA -> "comincia a piovere, il campo si appesantisce"
        Tempo.NEVE -> "comincia a nevicare"
        Tempo.NUVOLOSO -> "il cielo si copre, il tempo si calma"
        Tempo.SOLE -> "esce il sole"
        Tempo.VENTO -> "si alza il vento"
        Tempo.NEBBIA -> "scende la nebbia"
        Tempo.CALDO -> "il caldo si fa pesante"
    }

    // ------------------------------------------------------------------ previsioni e consiglio del vice

    /** Riga principale della previsione: tempo, campo, giorno o sera. */
    fun titoloPrevisione(c: Condizioni): String =
        "${c.tempo.icona} ${c.tempo.nome} · campo ${c.campo.nome.lowercase()} · ${if (c.sera) "di sera, luci accese" else "di giorno"}"

    /** Possibile cambio durante la partita, oppure null. */
    fun previsioneCambio(c: Condizioni): String? = c.cambio?.let {
        "Possibile cambio nel ${if (it.minuto <= 45) "primo" else "secondo"} tempo: ${it.tempo.icona} ${it.tempo.nome.lowercase()}" +
            if (it.campo != c.campo) ", campo ${it.campo.nome.lowercase()}" else ""
    }

    /** Effetti in parole, solo quelli presenti (es. "Passaggi −4%"). */
    fun effettiInBreve(e: Effetti): List<String> = listOf(
        "Passaggi" to e.passaggi, "Dribbling" to e.dribbling, "Tiri da lontano" to e.tiriLontani, "Cross" to e.cross,
        "Portieri" to e.portiere, "Fatica" to e.fatica, "Infortuni" to e.infortuni
    ).mapNotNull { (n, v) ->
        val p = kotlin.math.round((v - 1) * 100).toInt()
        if (p == 0) null else "$n ${if (p > 0) "+" else "−"}${kotlin.math.abs(p)}%"
    }

    /** Consiglio del vice per la partita (tattica adatta al tempo e al campo). */
    fun consiglio(c: Condizioni): String {
        val base = when {
            c.tempo == Tempo.NEVE -> "Passaggi corti e cambi presto: la neve rallenta tutto e stanca."
            c.tempo == Tempo.PIOGGIA || c.campo == Campo.PESANTE || c.campo == Campo.PESSIMO ->
                "Palla a terra e passaggi sicuri, meno dribbling: il campo frena la palla."
            c.tempo == Tempo.VENTO -> "Meno tiri da lontano e meno cross: meglio giocare per vie centrali."
            c.tempo == Tempo.NEBBIA -> "Tira spesso in porta: con la nebbia i portieri vedono male."
            c.tempo == Tempo.CALDO -> "Pressing più basso e cambi presto: il caldo stanca molto."
            else -> "Tempo buono: nessuna precauzione, gioca il tuo calcio."
        }
        val cambio = c.cambio?.takeIf { it.tempo != Tempo.SOLE && it.tempo != Tempo.NUVOLOSO }
            ?.let { " Attento: nel ${if (it.minuto <= 45) "primo" else "secondo"} tempo può cambiare." } ?: ""
        return base + cambio
    }
}
