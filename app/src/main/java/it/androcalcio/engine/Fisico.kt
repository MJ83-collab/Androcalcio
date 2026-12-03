package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Altezza e peso (database 27).
 * - Altezza adulta: colonna `altezzaAdulta` (cm); 0 = ricavata da nome e ruolo (media dei giocatori veri per ruolo
 *   più una piccola differenza fissa). L'altezza di oggi cresce con l'età fino a 25 anni, poi si ferma.
 * - Peso: colonna `pesoDelta` in decimi di kg rispetto al peso forma; 0 = in forma.
 *   Il peso forma si calcola dall'altezza (indice di massa ~23 da adulto, meno da ragazzo).
 * - Effetti: nulla entro 4 kg dal peso forma, pieni a 10 kg (vedi [effetti]).
 */
object Fisico {
    /** Media in cm dei giocatori veri per ruolo dettagliato (campionati europei di vertice). */
    val MEDIA_POS = mapOf(
        "POR" to 189, "DC" to 186, "TD" to 179, "TS" to 179, "MED" to 181, "REG" to 179,
        "INT" to 179, "MP" to 176, "ES" to 176, "CA" to 184
    )
    val MEDIA_RUOLO = mapOf("P" to 189, "D" to 183, "C" to 179, "A" to 181)

    const val ALTEZZA_MIN = 160
    const val ALTEZZA_MAX = 205

    /** Quota dell'altezza adulta raggiunta a ogni età (10..25 anni). */
    private val CRESCITA = mapOf(
        10 to 0.78, 11 to 0.80, 12 to 0.83, 13 to 0.865, 14 to 0.90, 15 to 0.935, 16 to 0.96, 17 to 0.975,
        18 to 0.985, 19 to 0.99, 20 to 0.993, 21 to 0.996, 22 to 0.998, 23 to 0.999, 24 to 0.9995
    )

    fun mediaRuolo(role: String, pos: String): Int = MEDIA_POS[pos] ?: MEDIA_RUOLO[role] ?: 181

    /** Altezza adulta ricavata dal nome: sempre uguale per lo stesso giocatore (differenza circa ±12 cm). */
    fun altezzaDaNome(nome: String, role: String, pos: String): Int {
        var s = nome.hashCode().toLong() * 0x2545F4914F6CDD1DL + 77L
        var d = 0
        repeat(3) { s = s * 6364136223846793005L + 1442695040888963407L; d += ((s ushr 33) % 9L).toInt() - 4 }
        return (mediaRuolo(role, pos) + d).coerceIn(ALTEZZA_MIN, ALTEZZA_MAX)
    }

    fun altezzaAdulta(p: Player): Int =
        if (p.altezzaAdulta > 0) p.altezzaAdulta else altezzaDaNome(p.name, p.role, p.pos)

    fun quotaCrescita(eta: Int): Double = if (eta >= 25) 1.0 else CRESCITA[eta.coerceAtLeast(10)] ?: 1.0

    /** Altezza di oggi in cm. */
    fun altezza(p: Player): Int = altezza(altezzaAdulta(p), p.age)
    fun altezza(adulta: Int, eta: Int): Int = (adulta * quotaCrescita(eta)).roundToInt()

    /** Altezza adulta che dà questa altezza all'età data (per l'editor). */
    fun adultaDa(altezzaOggi: Int, eta: Int): Int =
        (altezzaOggi / quotaCrescita(eta)).roundToInt().coerceIn(ALTEZZA_MIN, ALTEZZA_MAX)

    /** Indice di massa ideale: 17 a 10 anni, 23 da 22 anni in su. */
    fun bmiForma(eta: Int): Double = if (eta >= 22) 23.0 else 17.0 + (eta.coerceAtLeast(10) - 10) * 0.5

    /** Peso forma in kg (una cifra decimale). */
    fun pesoForma(p: Player): Double = pesoForma(altezza(p), p.age)
    fun pesoForma(cm: Int, eta: Int): Double = Math.round(bmiForma(eta) * (cm / 100.0) * (cm / 100.0) * 10) / 10.0

    fun peso(p: Player): Double = Math.round((pesoForma(p) + p.pesoDelta / 10.0) * 10) / 10.0

    /** Scarto dal peso forma in kg: positivo = sovrappeso. */
    fun scarto(p: Player): Double = p.pesoDelta / 10.0

    const val SOGLIA_KG = 4.0
    const val PIENO_KG = 10.0

    /** 0 entro 4 kg, 1 da 10 kg in su, in mezzo lineare. */
    fun intensita(scartoKg: Double): Double = ((abs(scartoKg) - SOGLIA_KG) / (PIENO_KG - SOGLIA_KG)).coerceIn(0.0, 1.0)

    /**
     * Effetti del peso (moltiplicatori, 1.0 = nessun effetto).
     * Pesante: velocità fino a −5%, fatica fino a +5%, ginocchio e caviglia fino a +25% di rischio.
     * Magro: velocità fino a +5%, potenza (tiro, contrasti) fino a −5%, costole fino a +25% negli scontri.
     */
    data class Effetti(
        val velocita: Double = 1.0, val fatica: Double = 1.0, val potenza: Double = 1.0,
        val rischioGambe: Double = 1.0, val rischioCostole: Double = 1.0
    )

    fun effetti(p: Player): Effetti = effetti(scarto(p))

    fun effetti(scartoKg: Double): Effetti {
        val k = intensita(scartoKg)
        if (k == 0.0) return Effetti()
        return if (scartoKg > 0) Effetti(velocita = 1 - 0.05 * k, fatica = 1 + 0.05 * k, rischioGambe = 1 + 0.25 * k)
        else Effetti(velocita = 1 + 0.05 * k, potenza = 1 - 0.05 * k, rischioCostole = 1 + 0.25 * k)
    }

    /** Effetto del peso sul contributo in campo: velocità e potenza pesano secondo il ruolo. */
    fun fattoreGioco(p: Player): Double {
        val e = effetti(p)
        return when (p.role) {
            "P" -> 0.5 * e.velocita + 0.5
            "D" -> 0.4 * e.velocita + 0.6 * e.potenza
            else -> 0.5 * e.velocita + 0.5 * e.potenza
        }
    }

    /** Corporatura per il disegno in campo: 0 snello, 1 normale, 2 robusto (decisione: dal peso). */
    fun corporatura(p: Player): Int = when {
        scarto(p) <= -SOGLIA_KG -> 0
        scarto(p) >= SOGLIA_KG -> 2
        else -> 1
    }

    fun descrizionePeso(p: Player): String {
        val s = scarto(p)
        return when {
            s >= PIENO_KG -> "molto sovrappeso"
            s >= SOGLIA_KG -> "sovrappeso"
            s <= -PIENO_KG -> "molto sottopeso"
            s <= -SOGLIA_KG -> "sottopeso"
            else -> "in peso forma"
        }
    }

    /** Professionalità di base (da nome e carattere): sotto 35 il giocatore tende a ingrassare. */
    private fun professionalita(p: Player): Int = Mente.base(p)[Mente.Attr.PRO.ordinal]

    /**
     * Una settimana (una partita) di vita del peso, per tutte le squadre. Valori in decimi di kg.
     * Infortunato: +0,3..0,8 kg. Sano: torna verso il peso forma di 0,5 kg (fino a ~1 kg con un ottimo preparatore).
     * Poco professionale: +0..0,4 kg a settimana. Piccola oscillazione casuale.
     */
    fun settimana(p: Player, preparatore: Int, rng: kotlin.random.Random): Player {
        var d = p.pesoDelta
        if (p.injuredRounds > 0) d += rng.nextInt(3, 9)
        else {
            val passo = (5 + (preparatore - Staffing.NEUTRAL) / 10).coerceIn(2, 10)
            d = if (d > 0) (d - passo).coerceAtLeast(0) else (d + passo).coerceAtMost(0)
        }
        if (professionalita(p) < 35) d += rng.nextInt(0, 5)
        d += rng.nextInt(-2, 3)
        d = d.coerceIn(-250, 400)
        return if (d == p.pesoDelta) p else p.copy(pesoDelta = d)
    }

    /** Vacanze estive: da +0,5 a +3 kg, fino a +6 kg per chi è poco professionale. */
    fun vacanze(p: Player, rng: kotlin.random.Random): Player {
        val extra = if (professionalita(p) < 35) rng.nextInt(10, 31) else 0
        return p.copy(pesoDelta = (p.pesoDelta + rng.nextInt(5, 31) + extra).coerceIn(-250, 400))
    }

    /** Nuovo pesoDelta (decimi di kg) da un peso scelto nell'editor. */
    fun deltaDa(pesoKg: Double, p: Player): Int = ((pesoKg - pesoForma(p)) * 10).roundToInt().coerceIn(-250, 400)
}
