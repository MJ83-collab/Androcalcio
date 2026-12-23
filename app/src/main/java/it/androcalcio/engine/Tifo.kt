package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pubblico vivo (motore, pezzo 3, Marco 08/12): da ogni evento della partita ricava cosa fa lo stadio.
 * Chi reagisce (curva di casa o settore ospiti), con quale gesto, per quanto, con quale scritta e quale suono.
 * Il 2D, il 3D e l'audio leggono tutti da qui. Solo grafica e suono: non decide niente del risultato.
 *
 * Reazioni: gol, occasione (OOOH), arbitro (fischi / "FUORI!"), VAR (silenzio teso, poi esito),
 * soccorsi (applauso alla barella, fischi a chi "sembrava grave" e rientra), piazzati a favore (battimani),
 * finale (applausi o fischi, stadio che si svuota), ola nel finale vinto, cori con il nome della squadra.
 */
object Tifo {
    enum class Gesto { NORMALE, SALTANO, MANI_IN_TESTA, FISCHIANO, APPLAUDONO, BATTIMANI, TESI, ZITTI, OLA }

    /**
     * Un momento del pubblico. [ritardo] = secondi dall'arrivo dell'evento (es. l'esito dopo il VAR);
     * [forza] = priorità: un momento più forte copre quello in corso, uno più debole aspetta che finisca.
     */
    data class Momento(
        val casa: Gesto, val ospiti: Gesto,
        val scritta: String? = null,
        val suono: Suoni.Effetto? = null,
        val durata: Float = 4f,
        val ritardo: Float = 0f,
        val forza: Int = 1
    )

    // Durate (secondi)
    const val GOL = 7f
    const val OOH = 3f
    const val ARBITRO = 4f
    const val VAR_ATTESA = 3.5f
    const val APPLAUSO = 4.5f
    const val FINALE = 7f
    const val CORO = 3.5f
    const val OLA_DURATA = 5f
    const val OLA_GIRO = 2.4f   // secondi per un giro dell'onda

    /** Tipo di calcio piazzato scritto nel testo dell'evento di tiro (stessi testi del campo 2D). */
    fun piazzato(testo: String): String? = when {
        testo.contains("Rigore") -> "RIGORE"
        testo.contains("Calcio d'angolo") -> "CALCIO D'ANGOLO"
        testo.contains("Punizione") -> "PUNIZIONE"
        else -> null
    }

    /** Secondi di attesa prima del tiro (stessi tempi del fischio nel campo). */
    fun attesa(p: String): Float = when (p) {
        "RIGORE" -> 2.4f
        "PUNIZIONE" -> Barriera.DURATA
        else -> 1.8f
    }

    private fun palo(testo: String) = testo.contains("palo", true) || testo.contains("traversa", true)

    /** Esito del gol: la curva di chi segna salta, l'altra resta zitta. */
    private fun gol(casa: Boolean, ritardo: Float = 0f) =
        if (casa) Momento(Gesto.SALTANO, Gesto.ZITTI, "GOOOL!", Suoni.Effetto.FOLLA_BOATO, GOL, ritardo, 5)
        else Momento(Gesto.ZITTI, Gesto.SALTANO, null, Suoni.Effetto.FOLLA_SOSPIRO, GOL - 1f, ritardo, 5)

    /** Tiro parato o fuori: "OOOH" di chi attacca; se sbagliano gli ospiti la casa applaude di sollievo. */
    private fun occasione(e: MatchEvent, ritardo: Float): Momento =
        if (e.home) Momento(Gesto.MANI_IN_TESTA, Gesto.NORMALE, "OOOH!", Suoni.Effetto.FOLLA_OOH, OOH, ritardo, 3)
        else Momento(Gesto.APPLAUDONO, Gesto.MANI_IN_TESTA, null, Suoni.Effetto.FOLLA_APPLAUSI, OOH, ritardo, 2)

    /**
     * Momenti del pubblico per un evento, in ordine di ritardo. Vuoto se lo stadio non reagisce.
     * [golCasa] e [golOspiti] = risultato dopo l'evento (servono per il fischio finale).
     */
    fun momenti(e: MatchEvent, golCasa: Int = 0, golOspiti: Int = 0): List<Momento> {
        val t = e.text
        return when (e.type) {
            EventType.GOAL, EventType.SAVE, EventType.MISS -> {
                val p = piazzato(t)
                val r = if (p != null) attesa(p) else 0f
                val esito = if (e.type == EventType.GOAL) gol(e.home, r) else occasione(e, r)
                if (p == null) listOf(esito)
                else listOf(prima(p, e.home), esito)
            }
            EventType.YELLOW, EventType.RED -> {
                val rosso = e.type == EventType.RED
                if (e.home) listOf(Momento(Gesto.FISCHIANO, Gesto.NORMALE, "BUUU!", Suoni.Effetto.FOLLA_FISCHI, ARBITRO, 0f, if (rosso) 4 else 3))
                else listOf(Momento(Gesto.BATTIMANI, Gesto.FISCHIANO, if (rosso) "FUORI! FUORI!" else "FUORI!", Suoni.Effetto.FOLLA_CORO, ARBITRO, 0f, if (rosso) 4 else 3))
            }
            EventType.OFFSIDE ->
                if (e.home) listOf(Momento(Gesto.FISCHIANO, Gesto.NORMALE, "BUUU!", Suoni.Effetto.FOLLA_FISCHI, 3f, 0f, 2))
                else listOf(Momento(Gesto.APPLAUDONO, Gesto.NORMALE, null, null, 2.5f, 0f, 1))
            EventType.VAR -> listOf(Momento(Gesto.TESI, Gesto.TESI, "VAR...", Suoni.Effetto.FOLLA_TENSIONE, VAR_ATTESA, 0f, 4)) + listOfNotNull(esitoVar(e))
            EventType.INJURY -> listOf(
                // Cure in silenzio, poi applauso di tutto lo stadio quando esce in barella
                Momento(Gesto.TESI, Gesto.TESI, null, null, Soccorsi.CURE, 0f, 2),
                Momento(Gesto.APPLAUDONO, Gesto.APPLAUDONO, "APPLAUSI", Suoni.Effetto.FOLLA_APPLAUSI, APPLAUSO, Soccorsi.CURE, 3))
            EventType.COMMENTO -> when {
                t.startsWith(COLPO) && Soccorsi.sembraGrave(e.minute, e.playerId) -> listOf(
                    Momento(Gesto.TESI, Gesto.TESI, null, null, Soccorsi.CURE, 0f, 2),
                    // Rientra dalla linea: fischi se è un avversario ("sceneggiata"), applausi se è dei nostri
                    if (e.home) Momento(Gesto.APPLAUDONO, Gesto.NORMALE, null, Suoni.Effetto.FOLLA_APPLAUSI, 3f, Soccorsi.RIENTRO, 2)
                    else Momento(Gesto.FISCHIANO, Gesto.NORMALE, "SCENEGGIATA!", Suoni.Effetto.FOLLA_FISCHI, ARBITRO, Soccorsi.RIENTRO, 3))
                else -> emptyList()
            }
            EventType.FULLTIME -> listOf(finale(golCasa, golOspiti))
            else -> emptyList()
        }
    }

    /** Attesa del calcio piazzato: battimani di chi batte; sul rigore avversario la casa fischia. */
    private fun prima(p: String, casa: Boolean): Momento {
        val d = attesa(p)
        return when {
            casa -> Momento(Gesto.BATTIMANI, Gesto.TESI, if (p == "RIGORE") "RIGORE!" else "DAI! DAI! DAI!", Suoni.Effetto.FOLLA_BATTIMANI, d, 0f, 2)
            p == "RIGORE" -> Momento(Gesto.FISCHIANO, Gesto.BATTIMANI, "BUUU!", Suoni.Effetto.FOLLA_FISCHI, d, 0f, 2)
            else -> Momento(Gesto.TESI, Gesto.BATTIMANI, null, null, d, 0f, 2)
        }
    }

    /** Esito del VAR, dopo l'attesa: gol convalidato, gol annullato o rosso cancellato. */
    private fun esitoVar(e: MatchEvent): Momento? {
        val t = e.text
        val r = VAR_ATTESA
        return when {
            t.contains("valido") -> gol(e.home, r)
            t.contains("rosso cancellato") ->
                if (e.home) Momento(Gesto.APPLAUDONO, Gesto.FISCHIANO, "GIUSTIZIA!", Suoni.Effetto.FOLLA_APPLAUSI, ARBITRO, r, 4)
                else Momento(Gesto.FISCHIANO, Gesto.APPLAUDONO, "BUUU!", Suoni.Effetto.FOLLA_FISCHI, ARBITRO, r, 4)
            t.contains("annullato") ->
                if (e.home) Momento(Gesto.FISCHIANO, Gesto.SALTANO, "ARBITRO?!", Suoni.Effetto.FOLLA_FISCHI, ARBITRO + 1f, r, 4)
                else Momento(Gesto.SALTANO, Gesto.FISCHIANO, "ANNULLATO!", Suoni.Effetto.FOLLA_BOATO, ARBITRO + 1f, r, 4)
            else -> null
        }
    }

    /** Coro del settore ospiti (22/12): più rumoroso quando sono in vantaggio; la curva di casa non partecipa. */
    fun momentoCoroOspiti(nome: String, golCasa: Int, golOspiti: Int): Momento {
        val n = nome.uppercase()
        val testo = when { golOspiti > golCasa -> "OSPITI: OLÉ $n!"; golOspiti < golCasa -> "OSPITI: NOI CI CREDIAMO!"; else -> "OSPITI: FORZA $n!" }
        return Momento(Gesto.NORMALE, if (golOspiti > golCasa) Gesto.SALTANO else Gesto.BATTIMANI, testo,
            if (golOspiti > golCasa) Suoni.Effetto.FOLLA_CORO else Suoni.Effetto.FOLLA_BATTIMANI, CORO, 0f, 1)
    }

    /** Fischio finale: applausi se la casa vince o pareggia, fischi se perde. */
    fun finale(golCasa: Int, golOspiti: Int): Momento = when {
        golCasa > golOspiti -> Momento(Gesto.APPLAUDONO, Gesto.ZITTI, "GRAZIE RAGAZZI!", Suoni.Effetto.FOLLA_APPLAUSI, FINALE, 0f, 5)
        golCasa == golOspiti -> Momento(Gesto.APPLAUDONO, Gesto.APPLAUDONO, null, Suoni.Effetto.FOLLA_APPLAUSI, FINALE - 2f, 0f, 5)
        else -> Momento(Gesto.FISCHIANO, Gesto.SALTANO, "TUTTI A CASA!", Suoni.Effetto.FOLLA_FISCHI, FINALE, 0f, 5)
    }

    /**
     * Quota di tifosi di casa ancora sugli spalti (1 = tutti): dopo l'80', se la casa perde di 2 o più gol,
     * la gente comincia ad andarsene; fino al 90' ne esce un terzo (metà se si perde di 3 o più).
     */
    fun presenzaCasa(minuto: Int, golCasa: Int, golOspiti: Int): Float {
        val scarto = golOspiti - golCasa
        if (minuto < 80 || scarto < 2) return 1f
        val k = ((minuto - 80) / 10f).coerceIn(0f, 1f)
        return 1f - (if (scarto >= 3) 0.5f else 0.35f) * k
    }

    /** Ola: nel finale (dal 70') quando la casa vince di 2 o più. */
    fun olaPossibile(minuto: Int, golCasa: Int, golOspiti: Int): Boolean = minuto >= 70 && golCasa - golOspiti >= 2

    fun momentoOla(): Momento = Momento(Gesto.OLA, Gesto.NORMALE, "OLAAA!", Suoni.Effetto.FOLLA_OLA, OLA_DURATA, 0f, 1)

    /** Altezza dell'onda (0..1) per un tifoso al posto [posto] (0 = un capo dello stadio, 1 = l'altro) dopo [t] secondi. */
    fun onda(posto: Float, t: Float): Float {
        val testa = (t / OLA_GIRO) % 1f * 1.3f - 0.15f     // l'onda entra ed esce dallo stadio
        val d = posto - testa
        return exp(-(d * d) / 0.006f).coerceIn(0f, 1f)
    }

    /** Nome da cantare: corto e in maiuscolo. */
    fun nomeCoro(nome: String, corto: String): String = (if (nome.length <= 10) nome else corto).uppercase()

    /** Coro della curva con il nome della squadra, secondo il risultato. [seme] fisso per lo stesso momento. */
    fun coro(nome: String, golCasa: Int, golOspiti: Int, seme: Long): String {
        val n = nome
        val lista = when {
            golCasa > golOspiti -> listOf("OLÉ! OLÉ!", "ALÉ $n!", "$n! $n!", "CAMPIONI!")
            golCasa < golOspiti -> listOf("FORZA $n!", "TIRATE IN PORTA!", "NON MOLLARE $n!", "ALÉ $n!")
            else -> listOf("ALÉ $n!", "FORZA $n!", "OH $n!", "$n! $n!", "ALÉ ALÉ ALÉ!")
        }
        return lista[Math.floorMod(seme, lista.size.toLong()).toInt()]
    }

    /** Coro in sottofondo: la curva batte le mani e canta. Il più debole dei momenti. */
    fun momentoCoro(scritta: String): Momento = Momento(Gesto.BATTIMANI, Gesto.NORMALE, scritta, Suoni.Effetto.FOLLA_CORO, CORO, 0f, 0)

    /** Il nuovo momento può coprire quello in corso? (più forte o uguale, oppure quello in corso è finito) */
    fun copre(nuovo: Momento, inCorso: Momento?, trascorso: Float): Boolean =
        inCorso == null || trascorso >= inCorso.durata || nuovo.forza >= inCorso.forza

    // ---- Disegno (comune a 2D e 3D): numeri puri, così si possono provare nei test ----

    /** Quanto il gesto si è spento verso la fine del momento (1 = pieno, 0 = finito). */
    fun intensita(t: Float, durata: Float): Float =
        if (t < 0f || t >= durata) 0f else ((durata - t) / (durata * 0.3f)).coerceIn(0f, 1f)

    /**
     * Salto del tifoso (0..1, in altezze di testa) al tempo [t] del momento. [seme] = posto del tifoso,
     * così non saltano tutti insieme (tranne i battimani, che sono all'unisono).
     */
    fun salto(g: Gesto, t: Float, durata: Float, seme: Int): Float {
        val k = intensita(t, durata)
        val fase = seme * 0.7f
        val riposo = 0.06f * abs(sin(t * 1.6f + fase))
        val v = when (g) {
            Gesto.SALTANO -> abs(sin(t * 9f + fase)) * 0.9f
            Gesto.MANI_IN_TESTA -> 0.18f
            Gesto.FISCHIANO -> 0.12f * abs(sin(t * 14f + fase))
            Gesto.APPLAUDONO -> 0.08f + 0.10f * abs(sin(t * 16f + fase * 1.3f))
            Gesto.BATTIMANI -> 0.30f * abs(sin((t * (2.2f + t * 0.5f) * PI).toFloat()))
            Gesto.TESI, Gesto.ZITTI -> 0f
            Gesto.NORMALE, Gesto.OLA -> riposo
        }
        return riposo * (1f - k) + v * k
    }

    /** Braccia alzate (sciarpe o mani) durante il gesto. */
    fun braccia(g: Gesto): Boolean = g == Gesto.SALTANO || g == Gesto.MANI_IN_TESTA || g == Gesto.APPLAUDONO || g == Gesto.BATTIMANI || g == Gesto.OLA

    /** Luce del settore: chi resta zitto o teso si "spegne" un po'. */
    fun luce(g: Gesto, t: Float, durata: Float): Float {
        val k = intensita(t, durata)
        val v = when (g) { Gesto.ZITTI -> 0.5f; Gesto.TESI -> 0.75f; else -> 1f }
        return 1f - (1f - v) * k
    }

    /** Flash delle macchine fotografiche: tanti dopo un gol, ogni tanto negli altri momenti. Ogni quanti posti uno. */
    fun flash(g: Gesto): Int = when (g) { Gesto.SALTANO -> 9; Gesto.OLA -> 25; else -> 97 }
}
