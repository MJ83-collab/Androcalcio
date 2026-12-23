package it.androcalcio.engine

import kotlin.math.exp

/**
 * Duelli visibili in partita (lavoro B, Marco 07/12): contrasto col piede, scivolata, spallata e duello aereo.
 * Chi vince dipende dalle caratteristiche vere dei due giocatori (entrate, dribbling, aggressività, velocità,
 * qualità, altezza e peso). Solo scena: i duelli avvengono nei minuti senza episodio, i risultati non cambiano.
 */
object Duelli {
    enum class Tipo(val durata: Float, val scritta: String) {
        PIEDE(0.55f, "CONTRASTO"), SCIVOLATA(0.8f, "SCIVOLATA"), SPALLA(0.9f, "SPALLATA"), AEREO(0.7f, "DI TESTA")
    }
    /** RUBATA = vince chi difende; CONTESA = palla che schizza via tra i due; SALTATO = l'attaccante passa. */
    enum class Esito { RUBATA, CONTESA, SALTATO }

    /** Caratteristiche che contano nei duelli (1..99, altezza in cm, peso in kg). */
    data class Atleta(
        val en: Int = 50, val dr: Int = 50, val ag: Int = 50, val ve: Int = 50, val qu: Int = 50,
        val altezza: Int = 181, val peso: Double = 76.0
    ) {
        /** Forza fisica 0..1 dal fisico (peso e altezza) e dall'aggressività. */
        val forza: Float get() = (((peso - 62.0) / 30.0).toFloat().coerceIn(0f, 1f) * 0.65f + ag / 99f * 0.35f)
        /** Gioco aereo 0..1: altezza, stacco (velocità/aggressività) e qualità. */
        val aereo: Float get() = ((altezza - 165) / 35f).coerceIn(0f, 1f) * 0.6f + ag / 99f * 0.15f + qu / 99f * 0.25f
    }

    private fun logistica(d: Float) = 1f / (1f + exp(-d))

    /**
     * Che contrasto tenta il difensore: da dietro o di lato la scivolata (più spesso se aggressivo),
     * da davanti il piede; la spallata quando corrono affiancati ed è forte fisicamente.
     * [daDietro] = arriva alle spalle dell'attaccante, [affiancati] = corrono vicini nello stesso verso. [r] in 0..1.
     */
    fun tipo(dif: Atleta, daDietro: Boolean, affiancati: Boolean, r: Float): Tipo = when {
        affiancati && r < 0.35f + dif.forza * 0.4f -> Tipo.SPALLA
        daDietro && r < 0.3f + dif.ag / 99f * 0.45f -> Tipo.SCIVOLATA
        !daDietro && r < 0.12f + dif.ag / 99f * 0.2f -> Tipo.SCIVOLATA
        else -> Tipo.PIEDE
    }

    /** Probabilità che vinca chi difende (0,12..0,85). */
    fun pDifensore(tipo: Tipo, dif: Atleta, att: Atleta): Float {
        val d = when (tipo) {
            Tipo.PIEDE -> (dif.en * 0.7f + dif.ve * 0.15f + dif.qu * 0.15f) - (att.dr * 0.7f + att.ve * 0.15f + att.qu * 0.15f)
            Tipo.SCIVOLATA -> (dif.en * 0.6f + dif.ve * 0.3f + dif.ag * 0.1f) - (att.dr * 0.6f + att.ve * 0.4f)
            Tipo.SPALLA -> (dif.forza - att.forza) * 60f + (dif.en - att.dr) * 0.2f
            Tipo.AEREO -> (dif.aereo - att.aereo) * 70f
        }
        // Base: il difensore che entra vince un po' meno della metà delle volte (come nel calcio vero)
        return logistica(d / 14f - 0.2f).coerceIn(0.12f, 0.85f)
    }

    /** Esito del duello; [r] in 0..1. La scivolata lascia più spesso la palla contesa, il duello aereo mai. */
    fun esito(tipo: Tipo, dif: Atleta, att: Atleta, r: Float): Esito {
        val p = pDifensore(tipo, dif, att)
        val contesa = when (tipo) { Tipo.SCIVOLATA -> 0.22f; Tipo.PIEDE -> 0.16f; Tipo.SPALLA -> 0.1f; Tipo.AEREO -> 0f }
        return when {
            r < p -> Esito.RUBATA
            r < p + contesa * (1f - p) -> Esito.CONTESA
            else -> Esito.SALTATO
        }
    }

    /** Probabilità al secondo che il difensore attaccato al portatore entri: più alta se aggressivo o con pressing. */
    fun voglia(dif: Atleta, pressing: Float): Float = 1.1f * (0.6f + dif.ag / 99f * 0.6f) * (0.75f + pressing * 0.5f)

    /** Scritta sul campo per l'esito. */
    fun scritta(tipo: Tipo, esito: Esito): String = when (esito) {
        Esito.RUBATA -> tipo.scritta
        Esito.CONTESA -> "PALLA CONTESA"
        Esito.SALTATO -> if (tipo == Tipo.AEREO) "VINCE DI TESTA" else "DRIBBLING"
    }
}
