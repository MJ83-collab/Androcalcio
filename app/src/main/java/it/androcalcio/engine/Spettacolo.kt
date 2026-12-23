package it.androcalcio.engine

import it.androcalcio.engine.Pubblico.Coreo

/**
 * Spettacolo sugli spalti (22/12): quando ci sono fumogeni e bandieroni e cosa passa sui megaschermi. Solo logica;
 * il disegno sta in ui/components/Spettacolo.kt.
 */
object Spettacolo {
    const val SECONDI_SPOT = 5
    /** Quanto dura la festa sul megaschermo dopo un gol (secondi). */
    const val SECONDI_GOL = 9f

    sealed interface Scena {
        data object Risultato : Scena
        data object Forza : Scena
        data class Gol(val secondi: Float) : Scena
        data class Spot(val n: Int) : Scena
    }

    /** Cosa mostra lo schermo [quale] (0 o 1): risultato, poi due spot, poi l'incitamento; dopo un gol sempre GOL. */
    fun scena(secondi: Long, quale: Int, spot: Int, dalGol: Float): Scena {
        if (dalGol < SECONDI_GOL) return Scena.Gol(dalGol)
        val giro = secondi / SECONDI_SPOT + quale * 2     // i due schermi non mostrano mai la stessa cosa
        return when ((giro % 4).toInt()) {
            0 -> Scena.Risultato
            2 -> Scena.Forza
            else -> if (spot <= 0) Scena.Risultato else Scena.Spot(Math.floorMod(giro / 2, spot.toLong()).toInt())
        }
    }

    /** Avanzamento (0..1) dentro la scena in corso. */
    fun dentro(secondi: Double): Float = ((secondi % SECONDI_SPOT) / SECONDI_SPOT).toFloat()

    /** Forza dei fumogeni (0..1): coreografia, primi minuti, e dopo un gol di casa. */
    fun fumo(coreo: Coreo?, minuto: Int, dalGol: Float, golDiCasa: Boolean): Float {
        val base = when (coreo) { Coreo.FUMOGENI, Coreo.FUMO_E_TORCE -> 1f; Coreo.SILENZIO, Coreo.CONTESTAZIONE -> 0f; else -> if (minuto <= 2) 0.8f else 0f }
        val gol = if (golDiCasa && dalGol < 14f) (dalGol / 0.8f).coerceAtMost(1f) * ((14f - dalGol) / 5f).coerceIn(0f, 1f) else 0f
        return maxOf(base, gol)
    }

    /** Velo di fumo che scende sul campo dopo un gol: sale in 1 secondo, sparisce entro 9. */
    fun fumoInCampo(dalGol: Float): Float =
        if (dalGol > 9f) 0f else (dalGol / 1f).coerceIn(0f, 1f) * ((9f - dalGol) / 5f).coerceIn(0f, 1f)

    /** Secondi dell'esultanza in cui la telecamera stacca sulla curva: dopo l'abbraccio dei compagni, prima del replay. */
    fun staccoCurva(festa: Float): Boolean = festa in 5.4f..7.6f

    /** Quanti bandieroni sventolano nella curva di casa. */
    fun bandiere(coreo: Coreo?, dalGol: Float, golDiCasa: Boolean): Int = when {
        golDiCasa && dalGol < 14f -> 9
        coreo == Coreo.SILENZIO || coreo == Coreo.CONTESTAZIONE -> 0
        coreo == Coreo.BANDIERE -> 9
        coreo == Coreo.BANDIERA_GIGANTE -> 2
        coreo?.name?.startsWith("MOSAICO") == true || coreo?.name?.startsWith("SCRITTA") == true || coreo == Coreo.FIGURA -> 2
        else -> 5
    }

    /** Posto del bandierone [i], in metri dalla metà campo: sparsi, mai davanti ai megaschermi. */
    fun postoBandiera(i: Int): Float = POSTI[Math.floorMod(i, POSTI.size)]
    private val POSTI = floatArrayOf(-16f, 10f, -44f, 4f, -50f, 17f, -8f, -3f, -40f)
    fun postoFumogeno(i: Int): Float = FUMI[Math.floorMod(i, FUMI.size)]
    private val FUMI = floatArrayOf(-43f, -15f, -3f, 11f, 37f)

    /** Slogan inventati e scherzosi per gli spot; lo stesso sponsor ha sempre lo stesso. */
    private val SLOGAN_BASE = listOf(
        "Meglio del rigore al 90'", "Garantito fino ai supplementari", "Approvato dal magazziniere",
        "Più affidabile della difesa", "Provaci, il VAR conferma", "Il Mister ne vuole due",
        "Zero fuorigioco, tanta qualità", "Sconti fino al triplice fischio", "Consigliato da chi sta in panchina",
        "La scelta di chi non passa mai la palla")
    /** Prima gli slogan di tutti (posti fissi: le scelte salvate usano il numero), poi quelli delle aziende per cani. */
    val SLOGAN = SLOGAN_BASE + SponsorCane.MARCHE.map { it.slogan }
    fun indiceSlogan(sponsor: String): Int = SponsorCane.MARCHE.indexOfFirst { it.nome == sponsor }
        .let { if (it >= 0) SLOGAN_BASE.size + it else Math.floorMod(sponsor.hashCode(), SLOGAN_BASE.size) }
    fun slogan(sponsor: String): String = SLOGAN[indiceSlogan(sponsor)]
}
