package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Motore, pezzo 2 (fisica), passo 3: l'effetto sulla palla. Solo scena: il risultato resta deciso da `rng`.
 * La scelta nasce da un numero fisso dell'evento (come [TipoGol]): stesso evento = stessa traiettoria, anche nel replay.
 *
 * - [Tipo.GIRO]: tiri, cross e angoli a giro. La palla si apre di lato e rientra sul punto d'arrivo (picco al 57% del volo).
 * - [Tipo.FOGLIA]: punizione a foglia morta. La palla è quasi senza rotazione: balla da una parte e dall'altra
 *   e a due terzi del volo cade di colpo.
 *
 * Gli scarti sono in frazione del campo, perpendicolari al tragitto (stessa convenzione di `curva` in PallonePista)
 * e proporzionali alla lunghezza del tiro: un'altra regola perché la palla arrivi sempre sul punto previsto.
 */
object Effetto {
    enum class Tipo { NESSUNO, GIRO, FOGLIA }

    /** Dove nasce il colpo. */
    enum class Contesto { PUNIZIONE, ANGOLO, CROSS, TIRO }

    /** [verso]: ±1, da che parte si apre la palla. [forza]: 0,5..1,2. [fase]: 0..2π, sfasamento della foglia morta. */
    data class Colpo(val tipo: Tipo = Tipo.NESSUNO, val verso: Float = 1f, val forza: Float = 1f, val fase: Float = 0f)

    val NESSUNO = Colpo()

    /** Quanto si apre la palla: frazione della lunghezza del tragitto, per forza 1. */
    const val APERTURA_GIRO = 0.16f
    const val APERTURA_FOGLIA = 0.07f
    /** Tetto assoluto dello scarto (frazione del campo): niente palle che escono dal campo. */
    const val TETTO = 0.075f

    /**
     * Sceglie l'effetto. [dist] = distanza dalla porta attaccata (0 = sulla linea, 1 = linea opposta), [seme] = numero fisso dell'evento.
     * Punizione: da lontano foglia morta o giro, da vicino quasi sempre giro. Angolo: quasi sempre a giro.
     * Cross dalla fascia e tiro dal limite: ogni tanto a giro.
     */
    fun scegli(contesto: Contesto, dist: Float, seme: Int): Colpo {
        val r = Random(seme)
        val tiro = r.nextFloat()
        val verso = if (r.nextBoolean()) 1f else -1f
        val forza = 0.8f + r.nextFloat() * 0.4f
        val fase = r.nextFloat() * 2f * PI.toFloat()
        val tipo = when (contesto) {
            Contesto.PUNIZIONE -> when {
                dist >= 0.16f -> if (tiro < 0.28f) Tipo.FOGLIA else if (tiro < 0.68f) Tipo.GIRO else Tipo.NESSUNO
                dist >= 0.09f -> if (tiro < 0.10f) Tipo.FOGLIA else if (tiro < 0.65f) Tipo.GIRO else Tipo.NESSUNO
                else -> Tipo.NESSUNO   // troppo vicino: tiro secco
            }
            Contesto.ANGOLO -> if (tiro < 0.85f) Tipo.GIRO else Tipo.NESSUNO
            Contesto.CROSS -> if (tiro < 0.35f) Tipo.GIRO else Tipo.NESSUNO
            Contesto.TIRO -> if (dist >= 0.12f && tiro < 0.35f) Tipo.GIRO else Tipo.NESSUNO
        }
        if (tipo == Tipo.NESSUNO) return NESSUNO
        val f = when (contesto) { Contesto.CROSS -> forza * 0.7f; Contesto.ANGOLO -> forza * 0.85f; else -> forza }
        return Colpo(tipo, verso, f, fase)
    }

    private fun s(x: Float) = sin(x.toDouble()).toFloat()

    /** Scarto laterale della palla alla frazione [t] del tragitto lungo [lung] (frazione del campo). 0 all'inizio e all'arrivo. */
    fun scarto(c: Colpo, t: Float, lung: Float): Float {
        if (c.tipo == Tipo.NESSUNO) return 0f
        val tt = t.coerceIn(0f, 1f)
        val l = lung.coerceIn(0.08f, 0.5f)
        val base = s(PI.toFloat() * tt)
        val v = when (c.tipo) {
            Tipo.GIRO -> APERTURA_GIRO * c.forza * l * s(PI.toFloat() * tt.pow(1.25f))
            Tipo.FOGLIA -> APERTURA_FOGLIA * c.forza * l * base * (0.35f + 0.65f * s(2f * PI.toFloat() * 1.5f * tt + c.fase))
            Tipo.NESSUNO -> 0f
        }
        return (v * c.verso).coerceIn(-TETTO, TETTO)
    }

    /** Variazione di quota (stessa scala di `picco`): la foglia morta ballonzola e poi cade di colpo; il giro non cambia nulla. */
    fun quota(c: Colpo, t: Float, picco: Float): Float {
        if (c.tipo != Tipo.FOGLIA || picco <= 0f) return 0f
        val tt = t.coerceIn(0f, 1f)
        val ballo = 0.10f * picco * s(2f * PI.toFloat() * 2.5f * tt + c.fase) * s(PI.toFloat() * tt)
        val x = ((tt - 0.55f) / 0.45f).coerceIn(0f, 1f)
        val caduta = -0.40f * picco * (x * x * (3f - 2f * x))
        return ballo + caduta
    }

    /** Scritta breve sul campo (null = niente). Il giro la merita solo sui gol; la foglia morta sempre. */
    fun scritta(c: Colpo, gol: Boolean): String? = when {
        c.tipo == Tipo.FOGLIA -> "FOGLIA MORTA"
        c.tipo == Tipo.GIRO && gol -> "A GIRO"
        else -> null
    }
}
