package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * Tipi di infortunio e malattia (database 27). Colonna `infortunio` del giocatore: "CODICE:durata iniziale"
 * (es. "CAV:21"); vuota = infortunio generico dei salvataggi vecchi. I GIORNI di stop che mancano restano in
 * `injuredRounds` (lavoro 111: prima erano giornate; i salvataggi vecchi sono convertiti una volta ×7, chiave [KEY_GIORNI]).
 * [Tipo.min] e [Tipo.max] restano in settimane: la durata in giorni nasce con [giorni] (×7 ±2; malattie 2-6 giorni).
 * Fase "leggermente infortunato": ultimi [GIORNI_LEGGERO] giorni di uno stop (non malattia) di almeno [DURATA_LEGGERO]
 * giorni: convocabile, ma con rischio doppio di farsi male e possibile ricaduta.
 */
object Infortuni {
    enum class Zona { MALATTIA, CONTATTO, MUSCOLO, CAVIGLIA, GINOCCHIO, COSTOLE }

    enum class Tipo(val codice: String, val nome: String, val min: Int, val max: Int, val zona: Zona, val frequenza: Int) {
        FEBBRE("FEB", "Febbre", 1, 1, Zona.MALATTIA, 8),
        GASTRO("GAS", "Gastroenterite", 1, 1, Zona.MALATTIA, 6),
        INFLUENZA("INF", "Influenza", 1, 2, Zona.MALATTIA, 6),
        BOTTA("BOT", "Botta", 1, 1, Zona.CONTATTO, 14),
        AFFATICAMENTO("AFF", "Affaticamento muscolare", 1, 1, Zona.MUSCOLO, 10),
        CONTRATTURA("CON", "Contrattura", 1, 2, Zona.MUSCOLO, 12),
        STIRAMENTO("STI", "Stiramento", 2, 3, Zona.MUSCOLO, 10),
        STRAPPO("STR", "Strappo muscolare", 4, 8, Zona.MUSCOLO, 5),
        TRAUMA_CRANICO("TCR", "Trauma cranico", 1, 3, Zona.CONTATTO, 2),
        CAVIGLIA("CAV", "Distorsione alla caviglia", 2, 4, Zona.CAVIGLIA, 9),
        COSTOLA("COS", "Costola incrinata", 2, 5, Zona.COSTOLE, 4),
        SPALLA("SPA", "Lussazione alla spalla", 3, 6, Zona.CONTATTO, 3),
        GINOCCHIO("GIN", "Distorsione al ginocchio", 3, 6, Zona.GINOCCHIO, 5),
        MENISCO("MEN", "Lesione al menisco", 6, 10, Zona.GINOCCHIO, 2),
        FRATTURA("FRA", "Frattura", 10, 16, Zona.CONTATTO, 1),
        CROCIATO("LCA", "Rottura del crociato", 24, 30, Zona.GINOCCHIO, 1);

        val malattia get() = zona == Zona.MALATTIA
    }

    /** Giorni in una settimana (una giornata di campionato). */
    const val SETTIMANA = 7
    /** Chiave di stato: i salvataggi sono già in giorni (conversione una tantum fatta). */
    const val KEY_GIORNI = "inf_giorni"
    /** Chiave di stato: per ogni squadra il giorno (epochDay) fino a cui gli stop sono già stati scalati. */
    const val KEY_ULTIMO = "inf_ultimo"
    /** Ultimi giorni di stop in cui si è "leggermente infortunato". */
    const val GIORNI_LEGGERO = 3
    /** Durata minima (giorni) dello stop perché ci sia la fase leggera. */
    const val DURATA_LEGGERO = 10

    /** Durata in giorni di uno stop di [settimane] settimane: ×7 con ±2 giorni a caso (almeno 1). */
    fun giorni(settimane: Int, rng: Random): Int = (settimane * SETTIMANA + rng.nextInt(-2, 3)).coerceAtLeast(1)

    /** Durata in giorni di un tipo: malattie 2-6 giorni, il resto tra minimo e massimo in settimane. */
    fun durata(t: Tipo, rng: Random): Int =
        if (t.malattia) rng.nextInt(2, 7) else giorni(rng.nextInt(t.min, t.max + 1), rng)

    /** Settimane intere (per eccesso) di uno stop di [giorni] giorni: per costi e rimborsi tarati a giornate. */
    fun settimane(giorni: Int): Int = (giorni + SETTIMANA - 1) / SETTIMANA

    /**
     * Fa passare [giorni] giorni di stop. [extraPct] = probabilità al giorno di guarire un giorno in più
     * (strutture del fisio), solo se mancano più di 2 settimane.
     */
    fun scala(p: Player, giorni: Int, rng: Random, extraPct: Int = 0): Player {
        if (p.injuredRounds <= 0 || giorni <= 0) return p
        var extra = 0
        if (extraPct > 0 && p.injuredRounds > 2 * SETTIMANA) repeat(giorni) { if (rng.nextInt(100) < extraPct) extra++ }
        val n = (p.injuredRounds - giorni - extra).coerceAtLeast(0)
        return if (n == 0) p.copy(injuredRounds = 0, infortunio = "") else p.copy(injuredRounds = n)
    }

    /** Conversione una tantum di un salvataggio vecchio: giornate → giorni, anche la durata iniziale nel codice. */
    fun inGiorni(p: Player): Player {
        if (p.injuredRounds <= 0) return p
        val parti = p.infortunio.split(":")
        val cod = if (parti.size == 2 && parti[1].toIntOrNull() != null) "${parti[0]}:${parti[1].toInt() * SETTIMANA}" else p.infortunio
        return p.copy(injuredRounds = p.injuredRounds * SETTIMANA, infortunio = cod)
    }

    /** Mappa squadra → giorno (epochDay) fino a cui gli stop sono già scalati: "id:giorno;id:giorno". */
    fun leggiUltimo(s: String?): HashMap<Long, Long> {
        val m = HashMap<Long, Long>()
        s.orEmpty().split(";").forEach { v ->
            val p = v.split(":")
            val id = p.getOrNull(0)?.toLongOrNull(); val g = p.getOrNull(1)?.toLongOrNull()
            if (id != null && g != null) m[id] = g
        }
        return m
    }

    fun scriviUltimo(m: Map<Long, Long>): String = m.entries.joinToString(";") { "${it.key}:${it.value}" }

    /**
     * Giorni di stop da scalare per [teamId] arrivando al giorno [giorno], e segna il nuovo giorno.
     * Mai visto prima: una settimana (come una giornata). Mai negativo, al massimo [MAX_SALTO] giorni.
     * Un giorno molto più vecchio del segno (più di un mese: nuova carriera in una stagione precedente) riparte da lì.
     */
    fun giorniDa(m: MutableMap<Long, Long>, teamId: Long, giorno: Long): Int {
        val prima = m[teamId]
        if (prima != null && prima - giorno > 30) { m[teamId] = giorno; return 0 }
        if (prima == null || giorno > prima) m[teamId] = giorno
        return if (prima == null) SETTIMANA else (giorno - prima).coerceIn(0L, MAX_SALTO.toLong()).toInt()
    }

    /** Salto massimo di giorni in una volta (pausa estiva compresa). */
    const val MAX_SALTO = 400

    /** Testo "1 giorno" / "N giorni". */
    fun testoGiorni(n: Int): String = if (n == 1) "1 giorno" else "$n giorni"

    fun tipo(codice: String): Tipo? = Tipo.values().firstOrNull { it.codice == codice }

    /** Testo della colonna: "CAV:3". */
    fun codifica(t: Tipo, durata: Int): String = "${t.codice}:$durata"

    data class Info(val tipo: Tipo?, val durata: Int)

    fun info(p: Player): Info? {
        if (p.injuredRounds <= 0) return null
        val parti = p.infortunio.split(":")
        val t = tipo(parti.getOrElse(0) { "" })
        val d = parti.getOrNull(1)?.toIntOrNull() ?: p.injuredRounds
        return Info(t, maxOf(d, p.injuredRounds))
    }

    /** Ultimi [GIORNI_LEGGERO] giorni di uno stop di almeno [DURATA_LEGGERO] giorni (non malattia): convocabile, rischio più alto. */
    fun leggero(p: Player): Boolean {
        if (p.injuredRounds !in 1..GIORNI_LEGGERO) return false
        val i = info(p) ?: return false
        return i.tipo != null && !i.tipo.malattia && i.durata >= DURATA_LEGGERO
    }

    /** Si può convocare: sano o solo leggermente infortunato. */
    fun convocabile(p: Player): Boolean = p.injuredRounds == 0 || leggero(p)

    /** Moltiplicatore del rischio di infortunio in partita per chi gioca da leggermente infortunato. */
    const val RISCHIO_LEGGERO = 2.0

    /** Probabilità di ricaduta per chi gioca da leggermente infortunato (da tarare dopo la prova). */
    const val PROB_RICADUTA = 0.15

    /** Peso per scegliere chi si fa male in partita: fragilità, peso del giocatore, fase leggera (rischio doppio). */
    fun pesoScelta(p: Player): Double = Fisio.peso(p) * fattoreRischio(p) * (if (leggero(p)) RISCHIO_LEGGERO else 1.0)

    /** Ricaduta: stesso tipo, da 1 a 3 settimane (in giorni). */
    fun ricaduta(p: Player, rng: Random): Player {
        val t = info(p)?.tipo ?: Tipo.CONTRATTURA
        val d = giorni(rng.nextInt(1, 4), rng)
        return p.copy(injuredRounds = d, infortunio = codifica(t, d))
    }

    /** Pesi dei tipi in partita (niente malattie), corretti dal peso del giocatore. */
    fun pesiPartita(e: Fisico.Effetti = Fisico.Effetti()): Map<Tipo, Double> =
        Tipo.values().filter { !it.malattia }.associateWith { t ->
            t.frequenza * when (t.zona) {
                Zona.GINOCCHIO, Zona.CAVIGLIA -> e.rischioGambe
                Zona.COSTOLE -> e.rischioCostole
                else -> 1.0
            }
        }

    private val BASE_PARTITA = pesiPartita().values.sum()

    /** Quanto il peso alza il rischio complessivo di infortunio in partita (1.0 = nessun effetto). */
    fun fattoreRischio(p: Player): Double = pesiPartita(Fisico.effetti(p)).values.sum() / BASE_PARTITA

    /** Infortunio in partita: tipo scelto secondo i pesi, durata tra minimo e massimo. */
    fun inPartita(p: Player, rng: Random): Player {
        val t = scegli(pesiPartita(Fisico.effetti(p)), rng)
        val d = durata(t, rng)
        return p.copy(injuredRounds = d, infortunio = codifica(t, d))
    }

    /** Probabilità che un giocatore sano si ammali tra una partita e l'altra. */
    const val PROB_MALATTIA = 0.004

    /** Malattia (in settimana, non in partita). */
    fun malattia(p: Player, rng: Random): Player {
        val t = scegli(Tipo.values().filter { it.malattia }.associateWith { it.frequenza.toDouble() }, rng)
        val d = durata(t, rng)
        return p.copy(injuredRounds = d, infortunio = codifica(t, d))
    }

    private fun scegli(pesi: Map<Tipo, Double>, rng: Random): Tipo {
        var r = rng.nextDouble() * pesi.values.sum()
        for ((t, w) in pesi) { r -= w; if (r < 0) return t }
        return pesi.keys.last()
    }

    /** Testo di stato per scheda e centro medico. */
    fun stato(p: Player): String {
        val i = info(p) ?: return "DISPONIBILE"
        val nome = i.tipo?.nome ?: "Infortunio"
        val g = testoGiorni(p.injuredRounds)
        return when {
            leggero(p) -> "LEGGERMENTE INFORTUNATO ($nome): convocabile, rischio più alto"
            i.tipo?.malattia == true -> "MALATO ($nome): indisponibile per $g"
            else -> "INFORTUNATO ($nome): indisponibile per $g"
        }
    }

    /** Nome breve per elenchi (centro medico). */
    fun nomeBreve(p: Player): String = info(p)?.tipo?.nome ?: "Infortunio"
}
