package it.androcalcio.engine

/**
 * Motore, pezzo 2 (fisica), passo 1: palla vera. Gravità, rimbalzi che si smorzano e attrito del prato.
 * Solo scena: il risultato resta deciso da `rng`. Il tragitto è misurato in frazione t (0 = partenza, 1 = arrivo).
 *
 * Palla alta: vola in parabola fino al punto di caduta, poi fa due rimbalzi sempre più bassi e corti
 * e arriva a terra proprio sul ricevitore. Ogni rimbalzo è alto [Terreno.rimbalzo]² volte il precedente
 * (la quota va col quadrato del tempo di volo) e lungo [Terreno.rimbalzo] × [Terreno.presa] volte il precedente
 * (dopo ogni rimbalzo la palla corre meno). Prato buono: cade prima e salta avanti; prato pesante: cade e muore lì.
 */
object PallaFisica {
    /**
     * [attrito]: quanto il prato frena il rasoterra (1 = normale). [rimbalzo]: coefficiente di restituzione
     * (quanta velocità verticale resta dopo il rimbalzo). [presa]: quanta velocità orizzontale resta dopo il rimbalzo.
     */
    data class Terreno(val attrito: Float = 1f, val rimbalzo: Float = 0.58f, val presa: Float = 0.80f)

    val NORMALE = Terreno()

    /** Terreno dal tempo e dallo stato del campo (null = campo buono, tempo asciutto). */
    fun terreno(tempo: Meteo.Tempo?, campo: Meteo.Campo?): Terreno {
        val base = when (campo) {
            Meteo.Campo.OTTIMO -> Terreno(0.80f, 0.62f, 0.85f)
            Meteo.Campo.DISCRETO -> Terreno(1.10f, 0.54f, 0.77f)
            Meteo.Campo.PESANTE -> Terreno(1.40f, 0.42f, 0.68f)
            Meteo.Campo.PESSIMO -> Terreno(1.70f, 0.34f, 0.60f)
            else -> NORMALE
        }
        return when (tempo) {
            // Prato bagnato: il rasoterra scivola, il rimbalzo è basso e "sfila" in avanti
            Meteo.Tempo.PIOGGIA -> base.copy(attrito = base.attrito * 0.85f, rimbalzo = base.rimbalzo * 0.85f, presa = (base.presa * 1.06f).coerceAtMost(0.92f))
            // Neve: la palla si pianta
            Meteo.Tempo.NEVE -> base.copy(attrito = base.attrito * 1.4f, rimbalzo = base.rimbalzo * 0.6f, presa = base.presa * 0.85f)
            // Terreno secco e duro: rimbalza di più
            Meteo.Tempo.CALDO -> base.copy(rimbalzo = (base.rimbalzo * 1.08f).coerceAtMost(0.7f))
            else -> base
        }
    }

    /** Quanto si accorcia ogni rimbalzo rispetto al volo precedente (in distanza). */
    private fun q(te: Terreno) = (te.rimbalzo * te.presa).coerceIn(0.05f, 0.9f)

    /**
     * Frazione del tragitto in cui la palla alta tocca terra la prima volta (poi due rimbalzi fino all'arrivo).
     * [spinta] (passo 2, vento): > 0 vento alle spalle, la palla vola più lunga e cade dopo; < 0 vento contro, cade prima.
     */
    fun caduta(te: Terreno, spinta: Float = 0f): Float {
        val k = q(te); val base = 1f / (1f + k + k * k)
        return if (spinta == 0f) base else (base * (1f + spinta)).coerceIn(0.30f, 0.95f)
    }

    /** Lunghezza del primo rimbalzo: il resto del tragitto si divide tra i due rimbalzi come k : k². */
    private fun primo(te: Terreno, tl: Float): Float = (1f - tl) / (1f + q(te))

    /** Rimbalzo in corso: 0 = ancora in volo, 1 = primo rimbalzo, 2 = secondo. */
    fun rimbalzo(t: Float, te: Terreno, spinta: Float = 0f): Int {
        val tl = caduta(te, spinta)
        return when { t < tl -> 0; t < tl + primo(te, tl) -> 1; else -> 2 }
    }

    /** Quota della palla alta (stessa scala di [picco]) alla frazione [t] del tragitto. */
    fun quota(t: Float, picco: Float, te: Terreno, spinta: Float = 0f): Float {
        if (picco <= 0f) return 0f
        val tt = t.coerceIn(0f, 1f)
        val tl = caduta(te, spinta); val k = q(te); val e2 = te.rimbalzo * te.rimbalzo
        fun arco(u: Float, h: Float) = h * 4f * u * (1f - u)
        val l1 = primo(te, tl)
        return when {
            tt < tl -> arco(tt / tl, picco)
            tt < tl + l1 -> arco((tt - tl) / l1, picco * e2)
            else -> arco(((tt - tl - l1) / (l1 * k)).coerceAtMost(1f), picco * e2 * e2)
        }
    }

    /** Velocità orizzontale della palla alta (× velocità di partenza): in volo quasi costante, poi frenata a ogni rimbalzo. */
    fun ritmoAlto(t: Float, te: Terreno, spinta: Float = 0f): Float = when (rimbalzo(t, te, spinta)) {
        0 -> 1.1f - 0.1f * (t / caduta(te, spinta)).coerceIn(0f, 1f) + 0.3f * spinta
        1 -> te.presa
        else -> te.presa * te.presa
    }.coerceAtLeast(0.35f)

    /** Velocità del rasoterra (× velocità di partenza): parte forte e il prato lo frena; più attrito = frena di più. */
    fun ritmoRasoterra(t: Float, te: Terreno): Float = (1.3f - 0.6f * te.attrito * t.coerceIn(0f, 1f)).coerceAtLeast(0.4f)
}
