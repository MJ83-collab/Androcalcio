package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * Tipi di infortunio e malattia (database 27). Colonna `infortunio` del giocatore: "CODICE:durata iniziale"
 * (es. "CAV:3"); vuota = infortunio generico dei salvataggi vecchi. Le giornate che mancano restano in `injuredRounds`.
 * Fase "leggermente infortunato": ultima giornata di stop degli infortuni (non malattie) da 2 giornate in su:
 * convocabile, ma con rischio doppio di farsi male e possibile ricaduta.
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

    /** Ultima giornata di uno stop di almeno 2 giornate (non malattia): convocabile, rischio più alto. */
    fun leggero(p: Player): Boolean {
        if (p.injuredRounds != 1) return false
        val i = info(p) ?: return false
        return i.tipo != null && !i.tipo.malattia && i.durata >= 2
    }

    /** Si può convocare: sano o solo leggermente infortunato. */
    fun convocabile(p: Player): Boolean = p.injuredRounds == 0 || leggero(p)

    /** Moltiplicatore del rischio di infortunio in partita per chi gioca da leggermente infortunato. */
    const val RISCHIO_LEGGERO = 2.0

    /** Probabilità di ricaduta per chi gioca da leggermente infortunato (da tarare dopo la prova). */
    const val PROB_RICADUTA = 0.15

    /** Peso per scegliere chi si fa male in partita: fragilità, peso del giocatore, fase leggera (rischio doppio). */
    fun pesoScelta(p: Player): Double = Fisio.peso(p) * fattoreRischio(p) * (if (leggero(p)) RISCHIO_LEGGERO else 1.0)

    /** Ricaduta: stesso tipo, da 1 a 3 giornate. */
    fun ricaduta(p: Player, rng: Random): Player {
        val t = info(p)?.tipo ?: Tipo.CONTRATTURA
        val d = rng.nextInt(1, 4)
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
        val d = rng.nextInt(t.min, t.max + 1)
        return p.copy(injuredRounds = d, infortunio = codifica(t, d))
    }

    /** Probabilità che un giocatore sano si ammali tra una partita e l'altra. */
    const val PROB_MALATTIA = 0.004

    /** Malattia (in settimana, non in partita). */
    fun malattia(p: Player, rng: Random): Player {
        val t = scegli(Tipo.values().filter { it.malattia }.associateWith { it.frequenza.toDouble() }, rng)
        val d = rng.nextInt(t.min, t.max + 1)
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
        val g = if (p.injuredRounds == 1) "1 giornata" else "${p.injuredRounds} giornate"
        return when {
            leggero(p) -> "LEGGERMENTE INFORTUNATO ($nome): convocabile, rischio più alto"
            i.tipo?.malattia == true -> "MALATO ($nome): indisponibile per $g"
            else -> "INFORTUNATO ($nome): indisponibile per $g"
        }
    }

    /** Nome breve per elenchi (centro medico). */
    fun nomeBreve(p: Player): String = info(p)?.tipo?.nome ?: "Infortunio"
}
