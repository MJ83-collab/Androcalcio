package it.androcalcio.engine

import kotlin.random.Random

/**
 * Motore, pezzo 2 (fisica), passo 4: contrasti e cadute (decisioni di Marco, 08/12: solo scena; caduta solo sui falli;
 * l'arbitro può non fischiare; la partita si ferma o no "come nella realtà"). Il risultato resta deciso da `rng`:
 * qui si decide solo cosa si vede, con numeri casuali della scena.
 *
 * - [impatto]: quanto è forte l'urto, da massa (peso) e velocità dei due. 1 = pari, più di 1 = il difensore è più "pesante".
 * - [spinta]: di quanto viene spostato chi subisce il contrasto.
 * - [pFallo]: quanto spesso un contrasto non pulito è un fallo (solo se il difensore non prende la palla).
 * - [verdetto]: l'arbitro fischia, lascia il vantaggio o non vede.
 * - [caduta]: come cade chi subisce il fallo.
 */
object Contrasto {
    /** Come cade: [BARCOLLA] resta in piedi (usa l'inciampo), [CORTA] e [LUNGA] vanno a terra per [durata] secondi. */
    enum class Caduta(val durata: Float) { NESSUNA(0f), BARCOLLA(1.0f), CORTA(1.6f), LUNGA(2.8f) }

    enum class Verdetto { FISCHIA, VANTAGGIO, CORRE }

    /** Slancio di un giocatore: massa × velocità (la velocità conta meno della massa). */
    private fun slancio(a: Duelli.Atleta): Double = a.peso * (0.6 + a.ve / 150.0)

    /** 0,4..1,7: 1 = pari. La spallata pesa di più della scivolata, che pesa più del contrasto di piede. */
    fun impatto(tipo: Duelli.Tipo, dif: Duelli.Atleta, att: Duelli.Atleta): Float {
        val m = slancio(dif); val a = slancio(att)
        val rapporto = (m / (m + a)).toFloat()
        val base = (rapporto * 2f).coerceIn(0.5f, 1.5f)
        val k = when (tipo) { Duelli.Tipo.PIEDE -> 0.85f; Duelli.Tipo.SCIVOLATA -> 1.05f; Duelli.Tipo.SPALLA -> 1.25f; Duelli.Tipo.AEREO -> 1.0f }
        return (base * k).coerceIn(0.4f, 1.7f)
    }

    /** Spostamento di chi subisce l'urto (frazione del campo): da 0,003 a 0,03. */
    fun spinta(impatto: Float, tipo: Duelli.Tipo): Float =
        (0.010f * impatto * (if (tipo == Duelli.Tipo.SPALLA) 1.5f else 1f)).coerceIn(0.003f, 0.03f)

    /**
     * Probabilità che il contrasto sia un fallo. Se il difensore prende la palla ([Duelli.Esito.RUBATA]) non c'è fallo.
     * Più è aggressivo, più falla; chi è saltato entra in ritardo e falla di più.
     */
    fun pFallo(tipo: Duelli.Tipo, dif: Duelli.Atleta, att: Duelli.Atleta, esito: Duelli.Esito): Float {
        if (esito == Duelli.Esito.RUBATA || tipo == Duelli.Tipo.AEREO) return 0f
        val base = when (tipo) { Duelli.Tipo.SCIVOLATA -> 0.22f; Duelli.Tipo.SPALLA -> 0.10f; else -> 0.06f }
        val aggressivo = 0.5f + dif.ag / 99f
        val tardi = if (esito == Duelli.Esito.SALTATO) 1.5f else 1f
        return (base * aggressivo * tardi * impatto(tipo, dif, att)).coerceIn(0f, 0.6f)
    }

    /**
     * L'arbitro: fischia con probabilità che sale con la severità e con l'urto, scende se è scarso (capacità 1);
     * se non fischia, nel 65% dei casi lascia il vantaggio, altrimenti non vede niente (più o meno secondo quanto ama il [vantaggio], 1..3). Lontano dall'azione ([distanza] in metri) vede peggio. [r1], [r2] in 0..1.
     */
    fun verdetto(severita: Int, capacita: Int, impatto: Float, r1: Float, r2: Float, vantaggio: Int = 2, distanza: Float = 17f): Verdetto {
        val p = (0.55f + 0.12f * (severita - 2) + 0.12f * (impatto - 1f) + (capacita - 2) * 0.06f - (distanza - 20f).coerceIn(0f, 20f) * 0.012f).coerceIn(0.2f, 0.95f)
        return when {
            r1 < p -> Verdetto.FISCHIA
            r2 < 0.25f + vantaggio * 0.20f -> Verdetto.VANTAGGIO
            else -> Verdetto.CORRE
        }
    }

    /** Come cade chi subisce il fallo, dal tipo di contrasto e dall'urto. [r] in 0..1. */
    fun caduta(tipo: Duelli.Tipo, impatto: Float, r: Float): Caduta = when (tipo) {
        Duelli.Tipo.SCIVOLATA -> if (impatto > 0.9f && r < 0.6f) Caduta.LUNGA else Caduta.CORTA
        Duelli.Tipo.SPALLA -> if (impatto > 1.3f) Caduta.CORTA else Caduta.BARCOLLA
        Duelli.Tipo.PIEDE -> if (impatto > 1.15f) Caduta.CORTA else if (r < 0.5f) Caduta.BARCOLLA else Caduta.CORTA
        Duelli.Tipo.AEREO -> Caduta.BARCOLLA
    }

    /** Caduta per i falli veri del motore (ammonizione, espulsione, punizione, rigore): numero fisso dell'evento. */
    fun cadutaFallo(grave: Boolean, seme: Int): Caduta {
        val r = Random(seme).nextFloat()
        return if (grave) (if (r < 0.7f) Caduta.LUNGA else Caduta.CORTA)
        else when { r < 0.55f -> Caduta.CORTA; r < 0.80f -> Caduta.LUNGA; else -> Caduta.BARCOLLA }
    }
}
