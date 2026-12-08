package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Motore, pezzo 2 (fisica), passo 2: il vento (decisione A2 di Marco, 08/12).
 *
 * Ha una forza (0 = calmo, 1 = brezza, 2 = forte) e una direzione. La direzione è scritta nel verso della scena,
 * dove la squadra di casa attacca sempre verso destra: [lungo] > 0 = soffia verso la porta di destra,
 * [largo] > 0 = soffia verso il basso dello schermo. Nel secondo tempo le squadre cambiano campo: nella scena
 * il vento si gira (vedi [alMinuto]).
 *
 * La direzione e la brezza nascono da un numero fisso della partita (squadre e meteo), non da `rng`:
 * così le altre partite restano identiche a prima.
 *
 * Effetto sul risultato (piccolo): chi ha il vento alle spalle tira da lontano e crossa un po' meglio, chi ce l'ha
 * contro un po' peggio. Al massimo ±[BONUS_FORTE] (vento forte) o ±[BONUS_BREZZA] (brezza), in proporzione a [lungo].
 */
object Vento {
    data class Stato(val forza: Int = 0, val lungo: Float = 0f, val largo: Float = 0f) {
        val calmo get() = forza <= 0
    }

    val CALMO = Stato()
    const val BONUS_FORTE = 0.03
    const val BONUS_BREZZA = 0.01
    /** Probabilità di brezza quando il tempo non è VENTO (in percento). */
    const val BREZZA_PCT = 40

    /** Numero fisso della partita: stesse squadre e stesso meteo = stesso vento. */
    fun chiave(casaId: Long, ospitiId: Long, c: Meteo.Condizioni): Long =
        casaId * 1_000_003L + ospitiId * 7_919L + c.tempo.ordinal * 131L + c.campo.ordinal * 17L + (if (c.sera) 5L else 0L)

    private fun mescola(k: Long): Long {
        var z = k + -0x61c8864680b583ebL
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    /** Vento del primo tempo con il tempo [tempo]. Nebbia = aria ferma; VENTO = forte; altrimenti a volte brezza. */
    fun di(tempo: Meteo.Tempo, chiave: Long): Stato {
        val h = mescola(chiave)
        val forza = when (tempo) {
            Meteo.Tempo.VENTO -> 2
            Meteo.Tempo.NEBBIA -> 0
            else -> if (((h ushr 8) and 0xFFFF) % 100 < BREZZA_PCT) 1 else 0
        }
        if (forza == 0) return CALMO
        val ang = ((h ushr 24) and 0xFFFF) % 360 * PI / 180.0
        return Stato(forza, cos(ang).toFloat(), sin(ang).toFloat())
    }

    /** Vento nella scena al [minuto]: segue il cambio di tempo e si gira nel secondo tempo (le squadre cambiano campo). */
    fun alMinuto(c: Meteo.Condizioni, chiave: Long, minuto: Int): Stato {
        val v = di(Meteo.alMinuto(c, minuto).first, chiave)
        return if (minuto > 45) v.copy(lungo = -v.lungo, largo = -v.largo) else v
    }

    /** Quanto il vento è alle spalle di chi attacca: +1 tutto a favore, -1 tutto contro, 0 di traverso o calmo. */
    fun aFavore(v: Stato, casa: Boolean): Float = if (v.calmo) 0f else if (casa) v.lungo else -v.lungo

    /** Spinta su tiri da lontano e cross per la squadra [casa]: entro ±[BONUS_FORTE]. */
    fun bonus(v: Stato, casa: Boolean): Double {
        val max = when (v.forza) { 2 -> BONUS_FORTE; 1 -> BONUS_BREZZA; else -> 0.0 }
        return aFavore(v, casa) * max
    }

    /** Effetti del meteo con il vento della squadra: solo tiri da lontano e cross. */
    fun conVento(e: Meteo.Effetti, b: Double): Meteo.Effetti =
        if (b == 0.0) e else e.copy(tiriLontani = e.tiriLontani + b, cross = e.cross + b)

    /** Freccia per le scritte: verso in cui soffia nella scena; doppia se forte; vuota se calmo. */
    fun freccia(v: Stato): String {
        if (v.calmo) return ""
        val gradi = ((atan2(v.largo.toDouble(), v.lungo.toDouble()) * 180 / PI) + 360) % 360
        val f = listOf("→", "↘", "↓", "↙", "←", "↖", "↑", "↗")[(((gradi + 22.5) / 45).toInt()) % 8]
        return if (v.forza >= 2) f + f else f
    }

    /** Spinta del vento sul volo alto, in frazione della caduta: >0 vola più lungo (vento a favore del passaggio). */
    fun spintaVolo(v: Stato, dirX: Float, dirY: Float): Float {
        if (v.calmo) return 0f
        val l = kotlin.math.hypot(dirX, dirY).coerceAtLeast(0.0001f)
        val k = if (v.forza >= 2) 0.22f else 0.08f
        return ((v.lungo * dirX + v.largo * dirY) / l) * k
    }

    /** Deriva laterale del volo alto (frazione del campo a metà volo), con segno rispetto alla sinistra del passaggio. */
    fun derivaVolo(v: Stato, dirX: Float, dirY: Float): Float {
        if (v.calmo) return 0f
        val l = kotlin.math.hypot(dirX, dirY).coerceAtLeast(0.0001f)
        val k = if (v.forza >= 2) 0.035f else 0.012f
        // perpendicolare al passaggio (-dy, dx): stessa convenzione dell'effetto in PallonePista
        return ((-dirY * v.lungo + dirX * v.largo) / l) * k
    }

    /** Inclinazione della bandierina 0..1 (0 = pende ferma, 1 = tesa). */
    fun tensione(v: Stato): Float = when (v.forza) { 2 -> 1f; 1 -> 0.5f; else -> 0f }
}
