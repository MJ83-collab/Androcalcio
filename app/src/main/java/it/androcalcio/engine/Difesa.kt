package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.hypot

/**
 * Difensori svegli (23/12 sera, Marco: "sembrano degli ebeti"). Chi pressa sta fra il portatore e la porta, a una distanza che dipende da
 * entrate e aggressività; poi entra, scivola, allunga la gamba, fa muro sul tiro, salta. Dopo la scivolata resta giù e si rialza davvero.
 * Solo scena: se passa o no lo decide [Duelli], i risultati li decide il motore.
 */
object Difesa {
    /** [nome] = mossa di assets/k83; [contatto] = secondi in cui tocca (o mancherebbe) la palla; [fermo] = da quando resta sul posto. */
    enum class Azione(val nome: String, val gesto: Animazioni.Gesto, val durata: Float, val contatto: Float, val fermo: Float) {
        SCIVOLATA("scivolata", Animazioni.Gesto.SCIVOLATA, 1.75f, 0.42f, 0.95f), CONTRASTO("contrasto", Animazioni.Gesto.CONTRASTO, 0.62f, 0.28f, 0.40f),
        AFFONDO("affondo", Animazioni.Gesto.AFFONDO, 0.80f, 0.30f, 0.34f), MURO("muro", Animazioni.Gesto.MURO, 0.75f, 0.30f, 0.30f),
        SPALLATA("spallata", Animazioni.Gesto.SPALLATA, 0.80f, 0.36f, 0.80f), STACCO("testa", Animazioni.Gesto.TESTA, 0.90f, 0.42f, 0.30f)
    }

    /** Un difensore che fa qualcosa: [t] parte sotto zero se deve aspettare il momento giusto. [meta] = dove va (0..1), null = resta lì. */
    data class Reazione(val chi: Int, val azione: Azione, val lato: Float, val meta: Pair<Float, Float>?, val t: Float = 0f) {
        val k: Float get() = (t / azione.durata).coerceIn(0f, 1f)
        val attiva: Boolean get() = t >= 0f
        val finita: Boolean get() = t >= azione.durata
        /** Velocità massima (frazione di quella di corsa): piena fino al contatto, poi l'erba frena; a terra e mentre si rialza zero. */
        val slancio: Float get() = when {
            t < azione.contatto -> 1.15f
            t < azione.fermo -> 1.15f * (1f - (t - azione.contatto) / (azione.fermo - azione.contatto))
            azione == Azione.SCIVOLATA && t < 1.55f -> 0f
            else -> 0.25f
        }
    }

    fun azione(t: Duelli.Tipo): Azione = when (t) {
        Duelli.Tipo.PIEDE -> Azione.CONTRASTO; Duelli.Tipo.SCIVOLATA -> Azione.SCIVOLATA; Duelli.Tipo.SPALLA -> Azione.SPALLATA; Duelli.Tipo.AEREO -> Azione.STACCO
    }

    private const val L = Falso3D.LUNGHEZZA
    private const val W = Falso3D.LARGHEZZA
    fun metri(ax: Float, ay: Float, bx: Float, by: Float): Float = hypot((ax - bx) * L, (ay - by) * W)

    /** A quanti metri marca il portatore: l'aggressivo gli sta addosso, chi ha entrate basse temporeggia. */
    fun distanzaMarcatura(d: Duelli.Atleta): Float = (3.1f - d.ag / 99f * 1.2f - d.en / 99f * 0.6f).coerceIn(1.3f, 3.1f)

    /** Posto di chi pressa: fra il portatore ([ax], [ay]) e la porta che difende ([difendeCasa] = porta a x 0), a [m] metri. */
    fun postoPressa(ax: Float, ay: Float, difendeCasa: Boolean, m: Float): Pair<Float, Float> {
        val dx = ((if (difendeCasa) 0f else 1f) - ax) * L; val dy = (0.5f - ay) * W; val d = hypot(dx, dy).coerceAtLeast(0.1f)
        val k = m.coerceAtMost(d * 0.8f) / d
        return (ax + dx * k / L).coerceIn(0.02f, 0.98f) to (ay + dy * k / W).coerceIn(0.03f, 0.97f)
    }

    /** Il secondo difensore copre: più indietro e verso il centro, pronto se il primo viene saltato. */
    fun postoCopertura(ax: Float, ay: Float, difendeCasa: Boolean): Pair<Float, Float> {
        val (x, y) = postoPressa(ax, ay, difendeCasa, 6.5f)
        return x to (y + (if (ay > 0.5f) -2.2f else 2.2f) / W).coerceIn(0.03f, 0.97f)
    }

    /** Il difensore più adatto a pressare: il più vicino, ma chi già pressa resta finché un altro non è molto più vicino. */
    fun chiPressa(pos: List<Pair<Float, Float>>, difensori: IntRange, ax: Float, ay: Float, attuale: Int, esclusi: Set<Int>, massimo: Float = 24f): Int {
        var best = -1; var bd = massimo
        for (i in difensori) {
            if (i % 11 == 0 || i in esclusi) continue
            val (x, y) = pos.getOrNull(i) ?: continue
            val d = metri(x, y, ax, ay) - (if (i == attuale) 2f else 0f)
            if (d < bd) { bd = d; best = i }
        }
        return best
    }

    /** Distanza in metri di (px, py) dal segmento a-b, e punto del segmento più vicino (0..1). */
    fun dallaLinea(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Pair<Float, Float> {
        val vx = (bx - ax) * L; val vy = (by - ay) * W; val qx = (px - ax) * L; val qy = (py - ay) * W
        val l2 = (vx * vx + vy * vy).coerceAtLeast(0.01f); val k = ((qx * vx + qy * vy) / l2).coerceIn(0f, 1f)
        return hypot(qx - vx * k, qy - vy * k) to k
    }

    /** Punto vicino alla linea, ma [manca] metri prima di toccarla: la palla passa lo stesso. */
    private fun quasi(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float, k: Float, d: Float, manca: Float): Pair<Float, Float> {
        val x = ax + (bx - ax) * k; val y = ay + (by - ay) * k; val q = ((d - manca) / d.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        return px + (x - px) * q to py + (y - py) * q
    }

    /**
     * Sul tiro: i due più vicini alla traiettoria si buttano. Davanti alla palla fanno muro, di lato vanno in scivolata se hanno entrate o
     * aggressività; sulla palla alta saltano. [secondi] = durata del volo.
     */
    fun sulTiro(pos: List<Pair<Float, Float>>, difensori: IntRange, atleta: (Int) -> Duelli.Atleta, ax: Float, ay: Float, bx: Float, by: Float,
                secondi: Float, alta: Boolean, esclusi: Set<Int> = emptySet()): List<Reazione> =
        difensori.filter { it % 11 != 0 && it !in esclusi && it < pos.size }.mapNotNull { i ->
            val (x, y) = pos[i]; val (d, k) = dallaLinea(x, y, ax, ay, bx, by)
            if (d > 3.4f || k > 0.8f || (k <= 0f && metri(x, y, ax, ay) > 2.6f)) return@mapNotNull null
            val a = atleta(i); val lato = if (ay >= y) 1f else -1f
            val az = when { alta -> Azione.STACCO; d < 1.1f -> Azione.MURO; a.en * 0.6f + a.ag * 0.4f > 42f -> Azione.SCIVOLATA; else -> Azione.AFFONDO }
            d to Reazione(i, az, lato, quasi(x, y, ax, ay, bx, by, k.coerceAtLeast(0.08f), d, 0.75f), (az.contatto - secondi * k).coerceIn(-0.2f, 0.16f))
        }.sortedBy { it.first }.take(2).map { it.second }

    /** Sul passaggio: chi è vicino alla linea allunga la gamba (o scivola, se aggressivo) quando passa la palla. [r] in 0..1. */
    fun sulPassaggio(pos: List<Pair<Float, Float>>, difensori: IntRange, atleta: (Int) -> Duelli.Atleta, ax: Float, ay: Float, bx: Float, by: Float,
                     secondi: Float, r: Float, esclusi: Set<Int> = emptySet()): Reazione? =
        difensori.filter { it % 11 != 0 && it !in esclusi && it < pos.size }.mapNotNull { i ->
            val (x, y) = pos[i]; val (d, k) = dallaLinea(x, y, ax, ay, bx, by)
            val a = atleta(i)
            if (d > 1.6f + a.en / 99f * 2.2f || k !in 0.15f..0.9f || r > 0.35f + a.ag / 99f * 0.5f) null
            else { val az = if (d > 1.9f && a.ag > 55) Azione.SCIVOLATA else Azione.AFFONDO
                d to Reazione(i, az, if (y <= ay) 1f else -1f, quasi(x, y, ax, ay, bx, by, k, d, 0.8f), az.contatto - secondi * k) }
        }.minByOrNull { it.first }?.second

    /** Punto (0..1) della caduta ai secondi [t] su [durata] a terra: cade, resta giù tenendosi la caviglia, si rialza. */
    fun puntoCaduta(t: Float, durata: Float): Float {
        val giu = 0.95f; val su = 0.95f; val tutta = 2.10f
        val attesa = (durata - giu - su).coerceAtLeast(0f)
        @Suppress("NAME_SHADOWING") val t = if (durata < giu + su) t * (giu + su) / durata else t      // cade e si rialza più in fretta
        return when {
            t < giu -> t
            t < giu + attesa -> giu + 0.10f * (1f - kotlin.math.cos((t - giu) * 3f)) / 2f * (if (abs(attesa) > 0.3f) 1f else 0f)
            else -> 1.15f + (t - giu - attesa).coerceAtMost(su)
        }.coerceIn(0f, tutta) / tutta
    }
}
