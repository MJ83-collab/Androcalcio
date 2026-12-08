package it.androcalcio.engine

/**
 * Soccorsi in campo (motore, pezzo 4, Marco 08/12), come nella realtà:
 * - l'arbitro ferma il gioco e chiama la panchina;
 * - due medici entrano dalla linea laterale (lato panchine) con la barella, curano il giocatore e lo portano fuori;
 * - GRAVE: esce in barella e non rientra (entra il sostituto, lo decide il motore della partita);
 * - SEMBRA_GRAVE: fuori dal campo si rialza; a gioco ripreso rientra dalla linea laterale al cenno dell'arbitro.
 * Solo grafica: non decide niente del risultato. Coordinate di campo 0..1; [t] = secondi dal fischio.
 */
object Soccorsi {
    enum class Caso { SEMBRA_GRAVE, GRAVE }

    const val ARRIVO = 2.6f     // medici e barella arrivano dal giocatore
    const val CURE = 5.2f       // fine delle cure: lo caricano sulla barella
    const val USCITA = 8.2f     // barella oltre la linea laterale
    const val FERMO = 8.4f      // secondi di gioco fermo
    const val RIENTRO = 15.5f   // cenno dell'arbitro: rientra (solo SEMBRA_GRAVE)
    const val CENNO = 1.6f      // secondi della scritta "RIENTRA IN CAMPO"
    const val FINE_GRAVE = USCITA + 1.5f
    const val FINE_SEMBRA = RIENTRO + CENNO
    const val BORDO = 1.035f    // y appena fuori dalla linea laterale delle panchine
    private const val MEZZA_BARELLA = 1.15f   // metri: medici ai due capi della barella

    /** Una volta su tre il colpo leggero "sembra grave" (scelta solo grafica, fissa per lo stesso evento). */
    fun sembraGrave(minuto: Int, giocatore: Long): Boolean =
        java.util.Random(minuto * 7919L + giocatore * 31L).nextInt(3) == 0

    private fun liscio(f: Float): Float { val k = f.coerceIn(0f, 1f); return k * k * (3f - 2f * k) }
    private fun tra(a: Pair<Float, Float>, b: Pair<Float, Float>, f: Float) =
        (a.first + (b.first - a.first) * f) to (a.second + (b.second - a.second) * f)

    fun fine(caso: Caso) = if (caso == Caso.GRAVE) FINE_GRAVE else FINE_SEMBRA

    /** Centro della barella al secondo [t] e se è sollevata (portata dai medici). null = non c'è più. */
    fun barella(px: Float, py: Float, caso: Caso, t: Float): Triple<Float, Float, Boolean>? {
        val bordo = px to BORDO
        val fuori = px to BORDO + 0.06f
        val vicino = px to (py + 0.6f / Falso3D.LARGHEZZA)   // a terra accanto al giocatore
        return when {
            t < ARRIVO -> tra(bordo, vicino, liscio(t / ARRIVO)).let { Triple(it.first, it.second, true) }
            t < CURE -> Triple(vicino.first, vicino.second, false)
            t < USCITA -> tra(px to py, bordo, liscio((t - CURE) / (USCITA - CURE))).let { Triple(it.first, it.second, true) }
            t < fine(caso).coerceAtMost(FINE_GRAVE) -> tra(bordo, fuori, liscio((t - USCITA) / 1.5f)).let { Triple(it.first, it.second, true) }
            else -> null
        }
    }

    /** I due medici: ai capi della barella; durante le cure in ginocchio ai lati del giocatore. Vuoto = sono usciti. */
    fun medici(px: Float, py: Float, caso: Caso, t: Float): List<Pair<Float, Float>> {
        val b = barella(px, py, caso, t) ?: return emptyList()
        val dx = MEZZA_BARELLA / Falso3D.LUNGHEZZA
        return if (t in ARRIVO..CURE) listOf((px - 0.8f / Falso3D.LUNGHEZZA) to py, (px + 0.8f / Falso3D.LUNGHEZZA) to py)
        else listOf((b.first - dx) to b.second, (b.first + dx) to b.second)
    }

    /** Dove sta il giocatore soccorso. null = scena finita (torna a giocare o è già uscito). */
    fun ferito(px: Float, py: Float, caso: Caso, t: Float): Pair<Float, Float>? = when {
        t < CURE -> px to py
        t < USCITA -> barella(px, py, caso, t)?.let { it.first to it.second }
        caso == Caso.GRAVE -> barella(px, py, caso, t)?.let { it.first to it.second }
        t < RIENTRO -> px to BORDO + 0.02f    // in piedi oltre la linea, aspetta il cenno
        else -> null
    }

    /** Il giocatore è disteso (a terra o in barella). */
    fun disteso(caso: Caso, t: Float) = t < USCITA || (caso == Caso.GRAVE && t < FINE_GRAVE)

    /** In barella sollevata: il giocatore sta all'altezza della barella. */
    fun inBarella(caso: Caso, t: Float) = t >= CURE && (t < USCITA || caso == Caso.GRAVE)

    /** Dove va l'arbitro: accanto al giocatore finché lo curano (null = segue l'azione). */
    fun arbitro(px: Float, py: Float, t: Float): Pair<Float, Float>? =
        if (t < CURE) (px + 2.5f / Falso3D.LUNGHEZZA).coerceAtMost(0.97f) to (py - 2f / Falso3D.LARGHEZZA).coerceIn(0.03f, 0.97f) else null

    /** Gesto dell'arbitro: fischio e chiamata alla panchina, poi il cenno per il rientro. */
    fun gesto(caso: Caso, t: Float): Arbitri.Gesto? = when {
        t < 1.6f -> Arbitri.Gesto.FISCHIO
        caso == Caso.SEMBRA_GRAVE && t >= RIENTRO && t < RIENTRO + CENNO -> Arbitri.Gesto.PUNIZIONE
        else -> null
    }

    /** Scritta a schermo fuori dal gioco fermo (il cenno per il rientro). */
    fun scritta(caso: Caso, t: Float): String? =
        if (caso == Caso.SEMBRA_GRAVE && t >= RIENTRO && t < RIENTRO + CENNO) "RIENTRA IN CAMPO" else null
}
