package it.androcalcio.engine

import kotlin.math.max

/**
 * Soccorsi in campo (motore, pezzo 4, Marco 08/12), come nella realtà:
 * - l'arbitro ferma il gioco e chiama la panchina;
 * - due medici entrano dalla linea laterale più vicina con la barella, curano il giocatore e lo portano fuori;
 * - GRAVE: esce in barella e non rientra (entra il sostituto, lo decide il motore della partita);
 * - SEMBRA_GRAVE: fuori dal campo si rialza; a gioco ripreso rientra dalla linea laterale al cenno dell'arbitro.
 * Solo grafica: non decide niente del risultato. Coordinate di campo 0..1; [t] = secondi dal fischio.
 * 24/12: i tempi dipendono dalla distanza (prima in 2,6 secondi attraversavano mezzo campo: sembravano volare).
 */
object Soccorsi {
    enum class Caso { SEMBRA_GRAVE, GRAVE }

    const val CENNO = 1.6f      // secondi della scritta "RIENTRA IN CAMPO"
    const val OLTRE = 0.035f    // appena fuori dalla linea laterale
    /** Altezza della barella portata a mano e appoggiata sull'erba (metri). */
    const val PORTATA = 0.90f
    const val A_TERRA = 0.12f
    /** Quanto sta di lato la barella mentre lo curano (metri). */
    const val ACCANTO = 1.35f
    private const val CORSA = 6.5f; private const val PASSO = 3.0f     // m/s: di corsa all'andata, passo svelto con il ferito
    private const val CARICO = 0.8f                                     // secondi per metterlo sulla barella e alzarla
    private const val MEZZA_BARELLA = 1.20f   // metri: medici ai due capi della barella

    /** Linea laterale più vicina (y). */
    fun bordo(py: Float) = if (py < 0.5f) -OLTRE else 1f + OLTRE
    /** Verso della linea più vicina: +1 = y più grandi. */
    fun verso(py: Float) = if (py < 0.5f) -1f else 1f

    /** Tempi della scena per un giocatore a terra in [py]. */
    class Tempi(py: Float) {
        private val strada = kotlin.math.abs(bordo(py) - py) * Falso3D.LARGHEZZA
        val arrivo = max(1.6f, strada / CORSA)
        /** Fine delle cure: lo caricano sulla barella. */
        val cure = arrivo + 2.8f
        val alzata = cure + CARICO
        /** Barella oltre la linea laterale. */
        val uscita = alzata + max(1.4f, strada / PASSO)
        /** Secondi di gioco fermo. */
        val fermo = uscita + 0.2f
        /** Cenno dell'arbitro: rientra (solo SEMBRA_GRAVE). */
        val rientro = uscita + 6f
        fun fine(caso: Caso) = if (caso == Caso.GRAVE) uscita + 1.5f else rientro + CENNO
    }
    fun tempi(py: Float) = Tempi(py)

    /** Tempi medi, per il pubblico (applausi e fischi). */
    const val CURE = 5.6f
    const val RIENTRO = 17f

    /** Una volta su tre il colpo leggero "sembra grave" (scelta solo grafica, fissa per lo stesso evento). */
    fun sembraGrave(minuto: Int, giocatore: Long): Boolean =
        java.util.Random(minuto * 7919L + giocatore * 31L).nextInt(3) == 0

    private fun liscio(f: Float): Float { val k = f.coerceIn(0f, 1f); return k * k * (3f - 2f * k) }
    private fun tra(a: Pair<Float, Float>, b: Pair<Float, Float>, f: Float) =
        (a.first + (b.first - a.first) * f) to (a.second + (b.second - a.second) * f)
    /** Parte e si ferma con dolcezza, in mezzo va a passo costante. */
    private fun tragitto(f: Float): Float { val k = f.coerceIn(0f, 1f); val r = 0.15f
        return when { k < r -> k * k / (2f * r); k > 1f - r -> 1f - r - (1f - k) * (1f - k) / (2f * r); else -> k - r / 2f } / (1f - r) }

    /** Centro della barella al secondo [t] e se è sollevata (portata dai medici). null = non c'è più. */
    fun barella(px: Float, py: Float, caso: Caso, t: Float): Triple<Float, Float, Boolean>? {
        val q = Tempi(py); val lato = accanto(px)
        val bordo = lato to bordo(py); val fuori = lato to bordo(py) + verso(py) * 0.05f
        val vicino = lato to py   // a terra accanto al giocatore
        return when {
            t < q.arrivo -> tra(bordo, vicino, tragitto(t / q.arrivo)).let { Triple(it.first, it.second, true) }
            t < q.cure -> Triple(vicino.first, vicino.second, false)
            t < q.uscita -> tra(vicino, bordo, tragitto((t - q.alzata) / (q.uscita - q.alzata))).let { Triple(it.first, it.second, true) }
            t < q.uscita + 1.5f -> tra(bordo, fuori, liscio((t - q.uscita) / 1.5f)).let { Triple(it.first, it.second, true) }
            else -> null
        }
    }
    private fun accanto(px: Float) = px + (if (px < 0.5f) 1f else -1f) * ACCANTO / Falso3D.LUNGHEZZA

    /** Altezza della barella da terra, in metri. */
    fun altezza(py: Float, t: Float): Float { val q = Tempi(py)
        return when { t < q.arrivo - 0.35f -> PORTATA; t < q.arrivo -> PORTATA + (A_TERRA - PORTATA) * liscio((t - q.arrivo + 0.35f) / 0.35f)
            t < q.cure + 0.3f -> A_TERRA; else -> A_TERRA + (PORTATA - A_TERRA) * liscio((t - q.cure - 0.3f) / (CARICO - 0.3f)) } }

    /** I due medici: ai capi della barella (il primo davanti quando si esce); durante le cure in ginocchio ai lati del giocatore. Vuoto = sono usciti. */
    fun medici(px: Float, py: Float, caso: Caso, t: Float): List<Pair<Float, Float>> {
        val b = barella(px, py, caso, t) ?: return emptyList(); val q = Tempi(py)
        val dy = verso(py) * MEZZA_BARELLA / Falso3D.LARGHEZZA; val m = 0.72f / Falso3D.LUNGHEZZA
        val capi = listOf(b.first to b.second + dy, b.first to b.second - dy)
        val curano = liscio((t - q.arrivo) / 0.6f) * (1f - liscio((t - q.cure + 0.6f) / 0.6f))
        val ai = listOf((px - m) to py, (px + m) to py)
        return List(2) { i -> tra(capi[i], ai[i], curano) }
    }
    /** I medici sono in ginocchio accanto al giocatore. */
    fun curano(py: Float, t: Float): Boolean { val q = Tempi(py); return t > q.arrivo + 0.5f && t < q.cure - 0.55f }

    /** Dove sta il giocatore soccorso. null = scena finita (torna a giocare o è già uscito). */
    fun ferito(px: Float, py: Float, caso: Caso, t: Float): Pair<Float, Float>? { val q = Tempi(py); return when {
        t < q.cure -> px to py
        t < q.cure + 0.3f -> barella(px, py, caso, t)?.let { tra(px to py, it.first to it.second, liscio((t - q.cure) / 0.3f)) }
        t < q.uscita || caso == Caso.GRAVE -> barella(px, py, caso, t)?.let { it.first to it.second }
        t < q.rientro -> px to bordo(py)    // in piedi oltre la linea, aspetta il cenno
        else -> null
    } }

    /** Il giocatore è disteso (a terra o in barella). */
    fun disteso(py: Float, caso: Caso, t: Float): Boolean { val q = Tempi(py); return t < q.uscita || (caso == Caso.GRAVE && t < q.fine(caso)) }

    /** Sulla barella: il giocatore sta alla sua altezza. */
    fun inBarella(py: Float, caso: Caso, t: Float): Boolean { val q = Tempi(py); return t >= q.cure && (t < q.uscita || caso == Caso.GRAVE) }

    /** Dove va l'arbitro: accanto al giocatore finché lo curano (null = segue l'azione). */
    fun arbitro(px: Float, py: Float, t: Float): Pair<Float, Float>? =
        if (t < Tempi(py).cure) (px + 2.5f / Falso3D.LUNGHEZZA).coerceAtMost(0.97f) to (py - 2f / Falso3D.LARGHEZZA).coerceIn(0.03f, 0.97f) else null

    /** Gesto dell'arbitro: fischio e chiamata alla panchina, poi il cenno per il rientro. */
    fun gesto(py: Float, caso: Caso, t: Float): Arbitri.Gesto? { val q = Tempi(py); return when {
        t < 1.6f -> Arbitri.Gesto.FISCHIO
        caso == Caso.SEMBRA_GRAVE && t >= q.rientro && t < q.rientro + CENNO -> Arbitri.Gesto.PUNIZIONE
        else -> null
    } }

    /** Scritta a schermo fuori dal gioco fermo (il cenno per il rientro). */
    fun scritta(py: Float, caso: Caso, t: Float): String? { val q = Tempi(py)
        return if (caso == Caso.SEMBRA_GRAVE && t >= q.rientro && t < q.rientro + CENNO) "RIENTRA IN CAMPO" else null }
}
