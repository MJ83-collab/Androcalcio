package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Panchine vive (22/12): cosa fanno i due allenatori nell'area tecnica e i compagni seduti. Solo scena, nessun effetto sul risultato.
 * Tempo in secondi; [casa] = panchina della squadra di casa.
 */
object Panchina {
    enum class Umore { CAMMINA, URLA, BRACCIA_CONSERTE, ESULTA, DISPERATO, SPRONA }

    const val SEDUTI = 5
    /** Centro dell'area tecnica (metri dalla metà campo) e distanza dalla linea laterale. */
    fun centro(casa: Boolean): Float = if (casa) -10.5f else 10.5f
    const val AREA = 3.6f
    const val FESTA = 8f
    /** Dopo un gol subito: tre secondi di sfogo, poi l'allenatore sprona i suoi fino a quando si riparte. */
    const val SFOGO = 3f
    const val SPRONO = 20f
    /** Il vice si alza e batte le mani subito dopo un gol subito; altrimenti resta seduto. */
    fun viceInPiedi(dalGol: Float, golSuo: Boolean): Boolean = !golSuo && dalGol in 1.2f..SPRONO

    /** [dalGol] = secondi dall'ultimo gol, [golSuo] = l'ha segnato la sua squadra, [sotto] = sta perdendo. */
    fun umore(t: Float, casa: Boolean, dalGol: Float, golSuo: Boolean, sotto: Boolean, minuto: Int): Umore {
        if (dalGol < FESTA) return if (golSuo) Umore.ESULTA else if (dalGol < SFOGO) Umore.DISPERATO else Umore.SPRONA
        if (!golSuo && dalGol < SPRONO) return Umore.SPRONA
        val giro = ((t + if (casa) 0f else 6.3f) / 4.5f).toInt()
        val agitato = sotto && minuto >= 60
        return when (Math.floorMod(giro * 7 + (if (casa) 0 else 3), 5)) {
            0, 3 -> Umore.URLA
            1 -> if (agitato) Umore.URLA else Umore.BRACCIA_CONSERTE
            else -> Umore.CAMMINA
        }
    }

    /** Dove sta l'allenatore lungo l'area tecnica (metri dal centro): cammina avanti e indietro, si ferma quando urla. */
    fun passo(t: Float, casa: Boolean): Float = sin((t + if (casa) 0f else 4f) * 2f * PI.toFloat() / 17f) * AREA

    /** I seduti: dopo un gol loro saltano in piedi, uno dopo l'altro. */
    fun inPiedi(posto: Int, dalGol: Float, golSuo: Boolean): Boolean = golSuo && dalGol in (0.15f * posto)..(FESTA - 0.3f * posto)

    fun saltello(t: Float, posto: Int): Float = abs(sin(t * 7f + posto * 0.9f)) * 0.22f
}
