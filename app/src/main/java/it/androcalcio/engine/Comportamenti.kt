package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Motore, pezzo 1 (08/12): comportamenti dei giocatori. Rifinisce i bersagli dopo [Cervello.applica].
 * Solo movimento (2D, 3D e replay): i risultati delle partite non cambiano. Non usa né rng né rngI del motore:
 * l'unico caso (il difensore distratto) è un Random fisso sul ciclo di gioco.
 *
 * 1. Smarcamenti a tempo: gli attaccanti aspettano sul filo del fuorigioco e scattano quando parte il passaggio;
 *    a turno uno viene incontro e l'altro attacca la profondità; ogni tanto le due punte si incrociano.
 * 2. Coperture e scalate: se un difensore esce, i compagni scalano verso il buco e il mediano lo chiude;
 *    il terzino lontano dalla palla stringe verso il centro.
 * 3. Pressing di squadra: con pressing deciso il 2° e il 3° chiudono le linee di passaggio del portatore;
 *    l'intensità cala con i minuti e con la resistenza (RE) dei giocatori.
 * 4. Linea del fuorigioco viva: sale insieme sul passaggio all'indietro, scappa indietro su palla libera o lancio
 *    alle spalle; ogni tanto un difensore distratto resta indietro e tiene in gioco l'attaccante.
 *
 * Indici e coordinate come in [Cervello]: 0..10 casa (porta a x = 0), 11..21 ospiti (porta a x = 1), 0..1.
 */
object Comportamenti {
    /** Quello che succede alla palla adesso (dal pallone simulato). */
    data class Azione(
        val possessore: Int = -1,           // chi ha la palla (0..21), -1 nessuno
        val ricevente: Int = -1,            // passaggio in volo verso questo giocatore, -1 nessuno
        val miraX: Float = -1f,             // x del punto dove arriva il passaggio (-1 = non si sa)
        val passaggioIndietro: Boolean = false,
        val pallaLibera: Boolean = false,   // nessuno la controlla e non è un passaggio (rimpallo, respinta)
        val minuto: Int = 0,
        val ciclo: Int = 0,                 // cresce ogni ~2 s di gioco: tempi di smarcamenti, incroci, distrazioni
    ) {
        /** true = palla alla casa, false = agli ospiti, null = di nessuno. */
        val casaInPossesso: Boolean? get() = when {
            possessore in 0..10 || ricevente in 0..10 -> true
            possessore in 11..21 || ricevente in 11..21 -> false
            else -> null
        }
    }

    private fun lim(v: Float) = v.coerceIn(0.03f, 0.97f)

    /** Fiato per correre e pressare: 1 = fresco. Dal 55' cala fino a -35% al 90', meno con alta resistenza [re] (0..1). */
    fun fiato(minuto: Int, re: Float): Float {
        val t = ((minuto - 55) / 35f).coerceIn(0f, 1f)
        return 1f - 0.35f * t * (1f - 0.6f * re.coerceIn(0f, 1f))
    }

    /** Il difensore distratto di questo tratto di gioco (~6 s): una volta su quattro, altrimenti -1. */
    fun distratto(ciclo: Int, casa: Boolean, reparto: IntArray): Int {
        val r = kotlin.random.Random((ciclo / 3) * 7919 + if (casa) 1 else 2)
        if (r.nextInt(4) != 0) return -1
        val da = if (casa) 0 else 11
        val dd = (1..10).map { da + it }.filter { reparto.getOrNull(it) == Cervello.DIF }
        return if (dd.isEmpty()) -1 else dd[r.nextInt(dd.size)]
    }

    /**
     * Rifinisce i bersagli [x], [y] (modificati sul posto), già passati da [Cervello.applica].
     * [primaX], [primaY]: i posti prima del cervello (dove sarebbe ognuno: serve per sapere quale buco chiudere).
     * [resistenza]: RE di ognuno da 0 a 1 (null = 0,5 per tutti).
     */
    fun applica(x: FloatArray, y: FloatArray, primaX: FloatArray, primaY: FloatArray, reparto: IntArray,
                pallaX: Float, pallaY: Float, spinta: Float, azione: Azione = Azione(), resistenza: FloatArray? = null,
                tatCasa: Cervello.Tattica = Cervello.Tattica.NORMALE, tatOspiti: Cervello.Tattica = Cervello.Tattica.NORMALE) {
        if (x.size < 22 || y.size < 22 || primaX.size < 22 || primaY.size < 22 || reparto.size < 22) return
        fun re(i: Int) = resistenza?.getOrNull(i) ?: 0.5f
        // prima chi difende (la sua linea cambia), poi chi attacca (si smarca sulla linea nuova)
        for (casa in booleanArrayOf(true, false)) {
            val dif = max(-(if (casa) 1f else -1f) * spinta, 0f)
            if (dif >= 0.3f) difendi(casa, dif, x, y, primaX, primaY, reparto, pallaX, pallaY, azione, ::re, if (casa) tatCasa else tatOspiti)
        }
        for (casa in booleanArrayOf(true, false)) {
            val att = max((if (casa) 1f else -1f) * spinta, 0f)
            if (att >= 0.3f && azione.casaInPossesso == casa) attacca(casa, att, x, y, reparto, pallaX, pallaY, azione)
        }
        Cervello.scosta(x, y)
        for (i in 0 until 22) { x[i] = lim(x[i]); y[i] = lim(y[i]) }
    }

    private fun difendi(casa: Boolean, dif: Float, x: FloatArray, y: FloatArray, px: FloatArray, py: FloatArray,
                        reparto: IntArray, bx: Float, by: Float, az: Azione, re: (Int) -> Float, tat: Cervello.Tattica) {
        val da = if (casa) 0 else 11
        val avv = if (casa) 11 else 0
        val segno = if (casa) 1f else -1f
        val miei = (1..10).map { da + it }
        val ordine = miei.sortedBy { hypot(x[it] - bx, (y[it] - by) * 0.7f) }
        val p1 = ordine[0]

        // 3. Pressing di squadra: intensità dalla tattica, calata dalla stanchezza
        val fiatoSquadra = miei.map { fiato(az.minuto, re(it)) }.average().toFloat()
        val pres = ((0.5f + 0.4f * tat.pressing) * fiatoSquadra).coerceIn(0f, 1f)
        // chi è senza fiato accorcia meno sul portatore
        val f1 = fiato(az.minuto, re(p1))
        if (f1 < 1f) { val k = (1f - f1) * 0.8f; x[p1] += (px[p1] - x[p1]) * k; y[p1] += (py[p1] - y[p1]) * k }
        if (pres >= 0.5f) {
            // il portatore e i suoi due compagni più vicini: il 2° e il 3° dei miei si mettono sulle linee di passaggio
            val portatore = az.possessore.takeIf { it in avv..avv + 10 }
                ?: (avv..avv + 10).minByOrNull { hypot(x[it] - bx, y[it] - by) } ?: -1
            val sbocchi = (avv + 1..avv + 10).filter { it != portatore }
                .sortedBy { hypot(x[it] - bx, (y[it] - by) * 0.8f) }.take(2)
            // i centrali di difesa non escono: restano a guardia della linea
            val chiudono = ordine.drop(1).filter { reparto[it] != Cervello.DIF || abs(py[it] - 0.5f) > 0.26f }.take(2)
            for ((k, j) in chiudono.withIndex()) {
                val s = sbocchi.getOrNull(k) ?: continue
                val tx = bx + (x[s] - bx) * 0.45f; val ty = by + (y[s] - by) * 0.45f
                val w = ((pres - 0.4f) * 1.2f * dif * fiato(az.minuto, re(j))).coerceIn(0f, 0.7f)
                x[j] += (tx - x[j]) * w; y[j] += (ty - y[j]) * w
            }
        }

        // 2. Coperture e scalate: il buco lasciato da chi è uscito sul portatore
        val bucoX = px[p1]; val bucoY = py[p1]
        val difensori = miei.filter { reparto[it] == Cervello.DIF }
        when (reparto[p1]) {
            Cervello.DIF -> {
                for (j in difensori) if (j != p1) {
                    // scivolano verso il buco; chi è lontano dalla palla resta più basso (diagonale)
                    y[j] += (bucoY - y[j]) * 0.22f * dif
                    x[j] = lim(x[j] - segno * 0.025f * (abs(y[j] - by) / 0.5f).coerceAtMost(1f) * dif)
                }
                // il mediano (il centrocampista più basso) scende a chiudere il buco
                miei.filter { reparto[it] == Cervello.CEN && it != p1 }.minByOrNull { segno * px[it] }?.let { m ->
                    val k = 0.5f * dif
                    x[m] += (bucoX + segno * 0.01f - x[m]) * k; y[m] += (bucoY - y[m]) * k
                }
            }
            Cervello.CEN -> miei.filter { reparto[it] == Cervello.CEN && it != p1 }
                .minByOrNull { hypot(px[it] - bucoX, py[it] - bucoY) }?.let { m ->
                    val k = 0.4f * dif
                    x[m] += (bucoX - x[m]) * k; y[m] += (bucoY - y[m]) * k
                }
            else -> {}
        }
        // il terzino lontano dalla palla stringe verso il centro (e resta un po' più basso)
        if (abs(by - 0.5f) > 0.08f) for (j in difensori) {
            if (j == p1 || abs(py[j] - 0.5f) <= 0.26f || (py[j] - 0.5f) * (by - 0.5f) >= 0f) continue
            y[j] += (0.5f + (py[j] - 0.5f) * 0.45f - y[j]) * 0.6f * dif
            x[j] = lim(x[j] - segno * 0.015f * dif)
        }

        // 4. Linea del fuorigioco viva
        lineaViva(casa, dif, x, reparto, az, p1)
    }

    /** La linea difensiva di [casa]: sale, scappa indietro, oppure resta com'è; il distratto resta indietro. */
    private fun lineaViva(casa: Boolean, dif: Float, x: FloatArray, reparto: IntArray, az: Azione, esce: Int) {
        val da = if (casa) 0 else 11
        val segno = if (casa) 1f else -1f
        val dd = (1..10).map { da + it }.filter { reparto[it] == Cervello.DIF && it != esce }
        if (dd.size < 2) return
        val loro = az.ricevente >= 0 && (az.ricevente < 11) != casa
        val linea = dd.map { x[it] }.average().toFloat()
        // lancio alle spalle: il passaggio arriva tra la mia linea e la mia porta
        val lancioDietro = loro && az.miraX >= 0f && segno * (az.miraX - linea) < 0f
        val mossa = when {
            loro && az.passaggioIndietro -> 0.045f                       // passaggio indietro: tutti su insieme
            az.pallaLibera || lancioDietro -> -0.05f                     // palla scoperta: si scappa verso la porta
            else -> 0f
        }
        if (mossa != 0f) dd.forEach { x[it] = lim(x[it] + segno * mossa * dif) }
        // il distratto: resta ~3 m dietro la linea e tiene in gioco l'attaccante
        val d = distratto(az.ciclo, casa, reparto)
        if (d in dd && !(loro && az.passaggioIndietro)) {
            val nuova = dd.filter { it != d }.map { x[it] }.average().toFloat()
            x[d] = lim(nuova - segno * 0.03f)
        }
    }

    private fun attacca(casa: Boolean, att: Float, x: FloatArray, y: FloatArray, reparto: IntArray,
                        bx: Float, by: Float, az: Azione) {
        val da = if (casa) 0 else 11
        val avv = if (casa) 11 else 0
        val segno = if (casa) 1f else -1f
        // linea del fuorigioco: l'ultimo difensore di movimento avversario (con la linea già aggiornata)
        var ultimo = if (casa) 0f else 1f
        for (k in 1..10) { val j = avv + k; ultimo = if (casa) max(ultimo, x[j]) else min(ultimo, x[j]) }
        val punte = (1..10).map { da + it }.filter { reparto[it] == Cervello.ATT && it != az.possessore && it != az.ricevente }
        if (punte.isEmpty()) return
        val sulFilo = ultimo - segno * 0.012f
        val inVolo = az.ricevente in da..da + 10
        if (inVolo) {
            // il passaggio è partito: chi era sul filo scatta alle spalle della difesa (il fuorigioco si giudica alla partenza)
            if (!az.passaggioIndietro) for (j in punte) x[j] = lim(x[j] + (ultimo + segno * 0.06f - x[j]) * att)
            return
        }
        val fase = ((az.ciclo % 4) + 4) % 4
        if (punte.size >= 2) {
            val (a, b) = punte.sortedBy { y[it] }.let { it[0] to it[1] }
            val incontro = if (fase % 2 == 0) a else b
            val profondo = if (incontro == a) b else a
            // uno attacca la profondità sul filo, l'altro viene incontro al portatore
            x[profondo] += (sulFilo - x[profondo]) * att
            x[incontro] += (bx + segno * 0.09f - x[incontro]) * 0.6f * att
            y[incontro] += (by - y[incontro]) * 0.3f * att
            // incrocio: ogni tanto si scambiano la corsia
            if (fase >= 2) { val ya = y[a]; y[a] += (y[b] - ya) * 0.8f * att; y[b] += (ya - y[b]) * 0.8f * att }
        } else {
            // punta sola: aspetta sul filo e taglia, una volta verso il centro e una verso la palla
            val j = punte[0]
            x[j] += (sulFilo - x[j]) * att
            val verso = if (fase % 2 == 0) 0.5f else by
            y[j] += (if (verso >= y[j]) 1f else -1f) * min(abs(verso - y[j]), 0.07f) * att
        }
        // finché il passaggio non parte, nessuno oltre la linea
        for (j in punte) x[j] = if (casa) min(x[j], ultimo - 0.006f) else max(x[j], ultimo + 0.006f)
    }
}
