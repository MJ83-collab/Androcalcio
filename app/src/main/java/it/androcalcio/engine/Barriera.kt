package it.androcalcio.engine

import kotlin.math.ceil
import kotlin.math.hypot

/**
 * Punizione (motore, pezzo 5, Marco 08/12): l'arbitro fa rispettare la distanza.
 * 1) La barriera si piazza troppo vicina (ruba metri).
 * 2) L'arbitro va sul pallone, poi cammina verso la barriera contando i passi.
 * 3) La barriera indietreggia fino a 9,15 m (a volte un difensore protesta).
 * 4) L'arbitro traccia la linea con la bomboletta e si sposta di lato. Poi si batte.
 * Solo grafica: non decide niente del risultato.
 * Coordinate di campo 0..1 (x lungo 105 m, y largo 68 m); [t] = secondi dal fischio.
 */
object Barriera {
    const val DISTANZA = 9.15f     // metri: la distanza del regolamento
    const val RUBATI = 6.0f        // metri: dove si mette la barriera all'inizio
    const val PASSI = 10           // passi contati dall'arbitro
    const val ARRIVA = 0.8f        // l'arbitro è sul pallone
    const val CONTA = 2.6f         // l'arbitro è arrivato a 9,15 m contando i passi
    const val INDIETRO = 3.2f      // la barriera è a 9,15 m
    const val SPRUZZO = 3.9f       // la linea della bomboletta è finita
    const val DURATA = 4.6f        // fischio: si batte
    const val LARGO = 0.6f         // metri tra un giocatore e l'altro in barriera
    const val VITA_SCHIUMA = 3.5f  // secondi in cui la schiuma resta dopo il calcio (sparisce piano)

    private fun liscio(f: Float): Float { val k = f.coerceIn(0f, 1f); return k * k * (3f - 2f * k) }

    /** Distanza (metri) della barriera dal pallone al secondo [t]. */
    fun distanza(t: Float): Float = when {
        t < CONTA -> RUBATI
        t < INDIETRO -> RUBATI + (DISTANZA - RUBATI) * liscio((t - CONTA) / (INDIETRO - CONTA))
        else -> DISTANZA
    }

    /** Versore (in metri) dal pallone [sx],[sy] verso il centro della porta difesa. */
    fun direzione(sx: Float, sy: Float, difCasa: Boolean): Pair<Float, Float> {
        val dx = ((if (difCasa) 0f else 1f) - sx) * Falso3D.LUNGHEZZA
        val dy = (0.5f - sy) * Falso3D.LARGHEZZA
        val d = hypot(dx, dy).coerceAtLeast(0.01f)
        return dx / d to dy / d
    }

    /** Punto a [metri] dal pallone verso la porta, spostato di [lato] metri di fianco (coordinate di campo). */
    fun punto(sx: Float, sy: Float, difCasa: Boolean, metri: Float, lato: Float): Pair<Float, Float> {
        val (ux, uy) = direzione(sx, sy, difCasa)
        return (sx + (ux * metri - uy * lato) / Falso3D.LUNGHEZZA) to (sy + (uy * metri + ux * lato) / Falso3D.LARGHEZZA)
    }

    /** Posto del giocatore [j] (0..n-1) in una barriera di [n] al secondo [t]: spalla a spalla. */
    fun posto(sx: Float, sy: Float, difCasa: Boolean, j: Int, n: Int, t: Float): Pair<Float, Float> =
        punto(sx, sy, difCasa, distanza(t), (j - (n - 1) / 2f) * LARGO)

    /** Lato (metri) da cui passa l'arbitro: fuori dalla barriera, così non ci cammina attraverso. */
    private fun latoArbitro(n: Int) = -((n - 1) / 2f * LARGO + 1.0f)

    /** Dove vuole andare l'arbitro al secondo [t]. */
    fun arbitro(sx: Float, sy: Float, difCasa: Boolean, n: Int, t: Float): Pair<Float, Float> {
        val lato = latoArbitro(n)
        return when {
            t < ARRIVA -> punto(sx, sy, difCasa, 0.6f, lato * 0.5f)                                  // accanto al pallone
            t < CONTA -> punto(sx, sy, difCasa, DISTANZA * liscio((t - ARRIVA) / (CONTA - ARRIVA)), lato)   // conta i passi
            t < INDIETRO -> punto(sx, sy, difCasa, DISTANZA - 0.9f, lato)                            // braccio teso: indietro!
            t < SPRUZZO -> punto(sx, sy, difCasa, DISTANZA - 0.9f,                                    // spruzza camminando lungo la linea
                lato + (-2f * lato) * liscio((t - INDIETRO) / (SPRUZZO - INDIETRO)))
            else -> punto(sx, sy, difCasa, DISTANZA * 0.45f, lato * 4f)                              // si toglie dalla linea del tiro
        }
    }

    /** Passi contati al secondo [t] (0 = non sta contando). */
    fun passi(t: Float): Int = if (t < ARRIVA || t >= CONTA) 0
        else ceil(PASSI * (t - ARRIVA) / (CONTA - ARRIVA)).toInt().coerceIn(1, PASSI)

    /** Scritta sopra l'arbitro: i passi contati, poi la distanza. null = niente. */
    fun scritta(t: Float): String? = when {
        t >= ARRIVA && t < CONTA -> passi(t).toString()
        t >= CONTA && t < INDIETRO + 0.3f -> "9,15 m"
        else -> null
    }

    /** L'arbitro tiene il braccio teso verso la barriera (la fa indietreggiare). */
    fun bracciTeso(t: Float) = t >= CONTA - 0.2f && t < INDIETRO

    /** Gesto dell'arbitro: indica il punto, braccio teso verso la barriera, poi il braccio alzato per il fischio. */
    fun gesto(t: Float): Arbitri.Gesto = when {
        t < ARRIVA || bracciTeso(t) -> Arbitri.Gesto.PUNIZIONE
        t >= SPRUZZO + 0.3f -> Arbitri.Gesto.FISCHIO
        else -> Arbitri.Gesto.NESSUNO
    }

    /** Linea della bomboletta: due estremi (coordinate di campo) e quanto è disegnata (0..1). */
    class Schiuma(val a: Pair<Float, Float>, val b: Pair<Float, Float>, val fatta: Float, val pallone: Pair<Float, Float>, val segnoPallone: Boolean)

    /** La schiuma al secondo [t] (null = ancora niente). Davanti ai piedi della barriera e un segno sul punto del pallone. */
    fun schiuma(sx: Float, sy: Float, difCasa: Boolean, n: Int, t: Float): Schiuma? {
        if (t < ARRIVA) return null
        val mezza = (n - 1) / 2f * LARGO + 0.5f
        val f = if (t < INDIETRO) 0f else liscio((t - INDIETRO) / (SPRUZZO - INDIETRO))
        return Schiuma(punto(sx, sy, difCasa, DISTANZA - 0.4f, -mezza), punto(sx, sy, difCasa, DISTANZA - 0.4f, mezza), f, sx to sy, true)
    }

    /** Trasparenza della schiuma: piena, poi sparisce piano [dopo] secondi dal calcio. */
    fun alfaSchiuma(dopo: Float): Float = if (dopo <= 0f) 1f else (1f - dopo / VITA_SCHIUMA).coerceIn(0f, 1f)

    /** Protesta: il difensore [chi] della barriera allarga le braccia mentre l'arbitro lo fa indietreggiare. */
    fun protesta(t: Float) = t >= CONTA - 0.4f && t < INDIETRO + 0.6f
    fun protestaT(t: Float) = ((t - (CONTA - 0.4f)) / (INDIETRO + 0.6f - (CONTA - 0.4f))).coerceIn(0f, 1f)
}
