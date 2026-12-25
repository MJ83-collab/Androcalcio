package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * I compiti visti in campo (25/12, richiesta di Marco): ogni compito ha il suo movimento, con la palla e senza.
 * Senza un compito scelto vale quello previsto dallo stile (es. Gioco sulle fasce: terzini di spinta e ali larghe).
 * Lo usano la partita, le frecce della Tattica e la Lavagna: quello che si vede disegnato è quello che i giocatori provano a fare.
 * Solo movimento: il risultato lo decide il motore.
 */
object MovimentiRuolo {
    /**
     * Movimento in frazioni di campo. [ax] avanti e [ay] verso la linea laterale (negativo = verso il centro) con la palla;
     * [dx], [dy] lo stesso senza palla. [taglio]: spostamento laterale in più quando la palla arriva nella trequarti avversaria.
     * [lato]: con la palla vale pieno solo se la palla è dalla sua parte (sovrapposizione). [pressa]: esce sul portatore vicino.
     * [resta]: senza palla non rientra oltre la metà campo.
     */
    data class Mossa(val ax: Float = 0f, val ay: Float = 0f, val dx: Float = 0f, val dy: Float = 0f, val taglio: Float = 0f,
                     val lato: Boolean = false, val pressa: Float = 0f, val resta: Boolean = false) {
        val ferma get() = this == NULLA
    }
    val NULLA = Mossa()

    private val MOSSE: Map<String, Mossa> = mapOf(
        // Difensori centrali
        "difensore_centrale_avanzato" to Mossa(ax = 0.10f),
        "difensore_centrale_largo" to Mossa(ax = 0.02f, ay = 0.08f),
        "difensore_centrale_che_si_sovrappone" to Mossa(ax = 0.13f, ay = 0.10f, lato = true),
        "difensore_centrale_costruttore_di_gioco" to Mossa(ax = 0.03f),
        "difensore_centrale_che_ferma" to Mossa(dx = 0.03f, pressa = 0.35f),
        "difensore_centrale_che_copre" to Mossa(dx = -0.04f),
        // Terzini
        "terzino" to Mossa(ax = 0.04f, lato = true),
        "terzino_di_spinta" to Mossa(ax = 0.13f, ay = 0.05f, lato = true),
        "terzino_a_tutta_fascia" to Mossa(ax = 0.18f, ay = 0.08f, dx = 0.03f),
        "terzino_interno" to Mossa(ax = 0.05f, ay = -0.15f),
        "terzino_che_pressa" to Mossa(ax = 0.04f, dx = 0.05f, pressa = 0.40f, lato = true),
        "terzino_trattenuto" to Mossa(ax = -0.08f, dx = -0.02f),
        // Mediani, registi, interni
        "mediano" to Mossa(ax = -0.03f, dx = -0.01f),
        "regista" to Mossa(ax = -0.05f),
        "mezzala_half_back" to Mossa(ax = -0.12f),
        "mediano_che_si_ritira" to Mossa(dx = -0.08f),
        "mediano_schermante" to Mossa(ax = -0.03f, dx = -0.05f, dy = -0.04f),
        "mediano_che_pressa" to Mossa(dx = 0.04f, pressa = 0.40f),
        "mediano_che_copre_largo" to Mossa(dx = -0.02f, dy = 0.12f),
        "regista_in_movimento_midfield_playmaker" to Mossa(ax = 0.03f),
        "tutto_campo_box_to_box" to Mossa(ax = 0.13f, dx = -0.04f),
        "regista_tutto_campo" to Mossa(ax = 0.09f, dx = -0.02f),
        "centrocampista_di_spazio" to Mossa(ax = 0.10f, ay = 0.08f),
        "centrocampista_che_pressa" to Mossa(dx = 0.04f, pressa = 0.40f),
        "centrocampista_schermante" to Mossa(ax = -0.03f, dx = -0.05f, dy = -0.04f),
        "centrocampista_che_copre_largo" to Mossa(dx = -0.02f, dy = 0.12f),
        // Trequartisti
        "trequartista" to Mossa(ax = 0.04f),
        "regista_avanzato" to Mossa(ax = 0.03f, ay = 0.05f),
        "ruolo_libero" to Mossa(ax = 0.05f, ay = 0.09f),
        "trequartista_che_segue" to Mossa(dx = -0.08f),
        "trequartista_uscita_centrale" to Mossa(dy = -0.05f, resta = true),
        "trequartista_uscita_divisa" to Mossa(dy = 0.08f, resta = true),
        // Esterni e ali
        "ala" to Mossa(ax = 0.09f, ay = 0.11f),
        "ala_introversa" to Mossa(ax = 0.08f, ay = 0.07f, taglio = -0.24f),
        "ala_di_spazio" to Mossa(ax = 0.09f, ay = -0.08f),
        "regista_largo" to Mossa(ax = 0.02f, ay = 0.06f, taglio = -0.20f),
        "ampia_wide_forward" to Mossa(ax = 0.13f, ay = 0.07f, taglio = -0.12f),
        "introversa_inside_forward" to Mossa(ax = 0.12f, ay = 0.03f, taglio = -0.22f),
        "ala_che_segue" to Mossa(ax = 0.05f, ay = 0.08f, dx = -0.09f, dy = 0.03f),
        "ala_uscita_largo" to Mossa(ax = 0.09f, ay = 0.10f, dy = 0.08f, resta = true),
        "ala_uscita_introversa" to Mossa(ax = 0.09f, ay = -0.06f, dy = -0.08f, resta = true),
        "esterno_di_centrocampo" to Mossa(ax = 0.03f, ay = 0.07f, dx = -0.02f),
        // Attaccanti
        "centravanti" to Mossa(ax = 0.03f),
        "punta_bersaglio" to Mossa(ax = 0.05f, ay = -0.05f),
        "trequartista_poacher" to Mossa(ax = 0.08f, ay = -0.04f, resta = true),
        "attaccante_arretrato_deep_lying_forward" to Mossa(ax = -0.08f),
        "falso_nove_false_nine" to Mossa(ax = -0.13f),
        "attaccante_di_fascia_channel_forward" to Mossa(ax = 0.06f, ay = 0.13f),
        "seconda_punta" to Mossa(ax = -0.05f, taglio = -0.05f),
        "attaccante_di_spazio" to Mossa(ax = 0.05f, ay = 0.10f),
        "attaccante_centrale_che_segue" to Mossa(dx = -0.10f),
        "attaccante_centrale_uscita" to Mossa(dy = -0.05f, resta = true),
        "attaccante_centrale_uscita_divisa" to Mossa(dy = 0.08f, resta = true)
    )

    /** Movimento di un compito; fermo se il compito non chiede niente di particolare. */
    fun di(codice: String): Mossa = MOSSE[codice] ?: NULLA

    /** Compito che lo stile si aspetta in un ruolo; "" = niente di speciale. [largo] = posto sulla fascia. */
    fun daStile(stile: StileTattico?, ruolo: String, largo: Boolean): String {
        if (stile == null || stile == StileTattico.TABULA_RASA) return ""
        return when (ruolo) {
            "TD", "TS" -> when (stile) {
                StileTattico.GIOCO_SULLE_FASCE, StileTattico.GEGENPRESS, StileTattico.TUTTI_ALL_ATTACCO, StileTattico.CALCIO_TOTALE,
                StileTattico.TIKI_TAKA_VERTICALE, StileTattico.GIOCO_STRETTO -> "terzino_di_spinta"
                StileTattico.TIKI_TAKA -> "terzino_interno"
                StileTattico.CATENACCIO, StileTattico.PARCHEGGIA_AUTOBUS, StileTattico.CONTROPIEDE_DIRETTO, StileTattico.PALLA_LUNGA -> "terzino_trattenuto"
                else -> "terzino"
            }
            "FD", "FS", "AD", "AS", "ES" -> if (!largo) (if (ruolo == "ES") daStile(stile, "CA", false) else "") else when (stile) {
                StileTattico.GIOCO_SULLE_FASCE, StileTattico.TIKI_TAKA, StileTattico.CONTROLLO_POSSESSO, StileTattico.PALLA_LUNGA, StileTattico.TUTTI_ALL_ATTACCO -> "ala"
                StileTattico.GEGENPRESS, StileTattico.TIKI_TAKA_VERTICALE, StileTattico.CONTROPIEDE_FLUIDO, StileTattico.GIOCO_STRETTO, StileTattico.CALCIO_TOTALE -> "ala_introversa"
                StileTattico.CONTROPIEDE_DIRETTO -> if (ruolo == "FD" || ruolo == "FS") "ala" else "ala_uscita_largo"
                StileTattico.CATENACCIO, StileTattico.PARCHEGGIA_AUTOBUS -> "ala_che_segue"
                else -> if (ruolo == "FD" || ruolo == "FS") "esterno_di_centrocampo" else "ala"
            }
            "DC", "CS", "CD" -> if (stile == StileTattico.CATENACCIO && ruolo == "DC") "difensore_centrale_che_copre" else ""
            "MED" -> if (stile == StileTattico.PARCHEGGIA_AUTOBUS || stile == StileTattico.CATENACCIO) "mediano_schermante" else "mediano"
            "INT" -> when (stile) {
                StileTattico.GEGENPRESS, StileTattico.TUTTI_ALL_ATTACCO, StileTattico.CONTROPIEDE_FLUIDO -> "tutto_campo_box_to_box"
                StileTattico.TIKI_TAKA_VERTICALE, StileTattico.GIOCO_STRETTO -> "centrocampista_di_spazio"
                else -> ""
            }
            "CA" -> when (stile) {
                StileTattico.TIKI_TAKA, StileTattico.GIOCO_STRETTO -> "falso_nove_false_nine"
                StileTattico.PALLA_LUNGA -> "punta_bersaglio"
                StileTattico.CONTROPIEDE_DIRETTO -> "trequartista_poacher"
                StileTattico.PARCHEGGIA_AUTOBUS, StileTattico.CATENACCIO -> "attaccante_centrale_uscita"
                else -> "centravanti"
            }
            else -> ""
        }
    }

    /** Un giocatore al suo posto: compito in uso ("" = nessuno), se l'hai scelto tu o viene dallo stile, e movimento con le istruzioni al singolo. */
    class Posto(val p: Player, val compito: String, val scelto: Boolean, val mossa: Mossa)

    /** Il ruolo che conta nel posto [i]: quello che hai dato al giocatore, altrimenti quello del posto (se è della sua linea), altrimenti il naturale. */
    private fun ruolo(p: Player, codicePosto: String): String = p.ruoloPartita.ifEmpty {
        if (codicePosto.isNotEmpty() && ModuloEffettivo.linea(codicePosto) == p.role.firstOrNull()) codicePosto else p.pos }

    /** Gli undici nell'ordine dei posti del modulo ([Lineup.perPosti]). */
    fun posti(piano: PianoTattico?, undici: List<Player>, f: Formation): List<Posto> {
        val coords = f.coords(); val codici = f.postiCompleti()
        return undici.mapIndexed { i, p ->
            if (i == 0 || p.role == "P") return@mapIndexed Posto(p, "", false, NULLA)
            val r = ruolo(p, codici.getOrElse(i) { "" }); val largo = abs((coords.getOrNull(i)?.second ?: 0.5f) - 0.5f) >= 0.2f
            val suo = Compiti.trova(p.compito)?.takeIf { r in it.ruoli || TacticalRoles.assigned(p) in it.ruoli }?.codice
            val codice = suo ?: daStile(piano?.stile, r, largo)
            Posto(p, codice, suo != null, conIstruzioni(di(codice), piano?.istrGioc?.get(p.id).orEmpty()))
        }
    }

    /** Le istruzioni al singolo cambiano il movimento del compito. */
    fun conIstruzioni(m: Mossa, i: Set<IstrGiocatore>): Mossa {
        var q = m
        if (IstrGiocatore.PIU_SORTITE in i) q = q.copy(ax = q.ax + 0.08f)
        if (IstrGiocatore.RESTA_IN_POSIZIONE in i) q = q.copy(ax = min(q.ax, 0f) * 0.5f, ay = q.ay * 0.3f, taglio = q.taglio * 0.3f, dx = q.dx * 0.3f, dy = q.dy * 0.3f)
        if (IstrGiocatore.PRESSA_DI_PIU in i) q = q.copy(pressa = min(q.pressa + 0.35f, 0.7f), dx = q.dx + 0.02f)
        if (IstrGiocatore.PRESSA_DI_MENO in i) q = q.copy(pressa = 0f, dx = q.dx - 0.02f)
        return q
    }

    /** Cosa fa, in parole: "sale molto, si allarga". Vuoto se resta al suo posto. */
    fun parole(m: Mossa, conPalla: Boolean): List<String> = buildList {
        val x = if (conPalla) m.ax else m.dx; val y = if (conPalla) m.ay else m.dy
        if (x >= 0.10f) add("sale molto") else if (x >= 0.03f) add("sale") else if (x <= -0.10f) add("scende molto") else if (x <= -0.03f) add("resta più basso")
        if (y >= 0.04f) add("si allarga") else if (y <= -0.04f) add("si accentra")
        if (conPalla) { if (m.taglio <= -0.04f) add("taglia dentro vicino all'area"); if (m.lato) add("quando la palla è dalla sua parte") }
        else { if (m.pressa > 0f) add("esce a pressare"); if (m.resta) add("non rientra: pronto al contropiede") }
    }

    /**
     * Sposta i dieci di movimento della squadra che parte da [da] (0 casa, 11 ospiti). [segno] +1 = attacca verso destra.
     * [att], [dif]: quanto attacca o difende (0..1). [linea]: ultimo uomo avversario.
     */
    fun applica(x: FloatArray, y: FloatArray, da: Int, segno: Float, att: Float, dif: Float, bx: Float, by: Float, linea: Float,
                mosse: List<Mossa>, gradi: FloatArray) {
        if (mosse.isEmpty()) return
        val vicino = (1..10).minByOrNull { hypot(x[da + it] - bx, (y[da + it] - by) * 0.65f) } ?: -1
        val lati = FloatArray(11) { if (y[da + it] >= 0.5f) 1f else -1f }
        for (i in 1..10) {
            val j = da + i; val m = mosse.getOrElse(i) { NULLA }; val g = gradi.getOrElse(i) { 0.5f }; val lato = lati[i]
            if (att > 0f && !m.ferma) {
                val k = g * att
                val parte = if (!m.lato) 1f else if ((by - 0.5f) * lato > 0.04f) 1f else 0.3f   // l'altro terzino resta a coprire
                // la palla nella trequarti avversaria: chi parte largo taglia dentro
                val t = (((bx - 0.5f) * segno - 0.08f) / 0.2f).coerceIn(0f, 1f)
                val prima = x[j]; x[j] += segno * m.ax * k * parte
                // mai in fuorigioco: oltre la palla o l'ultimo uomo non si va
                if (m.ax > 0f) x[j] = if (segno > 0) max(prima, min(x[j], max(linea - 0.005f, bx))) else min(prima, max(x[j], min(linea + 0.005f, bx)))
                val ny = y[j] + lato * (m.ay * parte + m.taglio * t) * k
                y[j] = if ((ny - 0.5f) * lato < 0.02f && (y[j] - 0.5f) * lato >= 0f) 0.5f + 0.02f * lato else ny   // non passa dall'altra parte
            }
            if (dif > 0f && i != vicino) {
                val k = g * dif
                if (m.ferma) continue
                x[j] += segno * m.dx * k; y[j] += lato * m.dy * k
                if (m.resta) { val alto = 0.5f + 0.02f * segno; if (segno * (alto - x[j]) > 0f) x[j] += (alto - x[j]) * 0.65f * k }
                if (m.pressa > 0f) {
                    val d = hypot(x[j] - bx, (y[j] - by) * 0.65f)
                    if (d in 0.03f..0.26f) { val q = m.pressa * k * (1f - d / 0.26f) * 1.6f; x[j] += (bx - segno * 0.015f - x[j]) * min(q, 0.7f); y[j] += (by - y[j]) * min(q, 0.7f) }
                }
            }
        }
        // terzino e ala sulla stessa corsia: chi arriva da dietro passa all'interno
        if (att > 0f) for (a in 1..10) for (b in a + 1..10) {
            val ja = da + a; val jb = da + b
if (abs(x[ja] - x[jb]) < 0.11f && abs(y[ja] - y[jb]) < 0.08f && abs(y[ja] - 0.5f) > 0.2f) {
                val dietro = if (segno * (x[ja] - x[jb]) <= 0f) a else b; y[da + dietro] -= lati[dietro] * 0.10f * att }
        }
    }

    /**
     * Marcatura a uomo: chi ha un avversario da seguire si mette fra lui e la propria porta, a un paio di metri.
     * Va chiamata per ultima, dopo coperture e scalate ([Comportamenti]), che altrimenti lo riportano in zona.
     */
    fun marcaAUomo(x: FloatArray, y: FloatArray, spinta: Float, casa: Interpretazione.Squadra?, ospiti: Interpretazione.Squadra?) {
        if (x.size < 22 || y.size < 22) return
        for (c in booleanArrayOf(true, false)) {
            val s = (if (c) casa else ospiti) ?: continue
            val dif = max(if (c) -spinta else spinta, 0f); if (dif < 0.3f) continue
            val da = if (c) 0 else 11; val avv = 11 - da; val porta = if (c) 0f else 1f
            for (i in 1..10) {
                val lui = s.marca.getOrElse(i) { -1 }; if (lui !in 0..10) continue
                val ox = x[avv + lui]; val oy = y[avv + lui]; val q = min(0.025f / hypot(ox - porta, oy - 0.5f).coerceAtLeast(0.05f), 0.5f)
                val w = 0.95f * (0.45f + 0.55f * s.gradi.getOrElse(i) { 0.5f }) * dif; val j = da + i
                x[j] = (x[j] + (ox + (porta - ox) * q - x[j]) * w).coerceIn(0.03f, 0.97f); y[j] = (y[j] + (oy + (0.5f - oy) * q - y[j]) * w).coerceIn(0.03f, 0.97f)
            }
        }
    }
}
