package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.floor

/**
 * Passo e corsa realistici (22/12): angoli di anca, ginocchio e caviglia lungo il ciclo del passo, presi dalle curve tipiche
 * del cammino e della corsa umana. Camminata e corsa si fondono con la velocità. Solo calcoli.
 * Il ciclo va da 0 (il piede tocca terra davanti) a 1; l'altra gamba è avanti di mezzo ciclo.
 */
object Andatura {
    private const val N = 12
    // Un valore ogni 1/12 di ciclo, in gradi. Anca: + = coscia in avanti. Ginocchio: + = piegato. Caviglia: + = punta in su.
    private val ANCA_C = floatArrayOf(26f, 20f, 12f, 4f, -4f, -11f, -13f, -6f, 8f, 20f, 27f, 28f)
    private val GINO_C = floatArrayOf(5f, 15f, 17f, 10f, 6f, 8f, 22f, 45f, 60f, 48f, 22f, 5f)
    private val CAVI_C = floatArrayOf(0f, -6f, 2f, 7f, 10f, 9f, -10f, -18f, -6f, 0f, 2f, 1f)
    private val ANCA_R = floatArrayOf(38f, 28f, 12f, -6f, -22f, -26f, -14f, 8f, 32f, 52f, 58f, 50f)
    private val GINO_R = floatArrayOf(18f, 38f, 42f, 28f, 18f, 42f, 88f, 118f, 122f, 96f, 55f, 22f)
    private val CAVI_R = floatArrayOf(2f, 14f, 20f, 4f, -24f, -30f, -22f, -12f, -4f, 2f, 5f, 4f)

    private const val RAD = (PI / 180.0).toFloat()

    /** Curva chiusa e morbida (Catmull-Rom) sui 12 valori di [v] al punto [c] del ciclo. */
    private fun curva(v: FloatArray, c: Float): Float {
        val x = (c - floor(c)) * N
        val i = x.toInt() % N; val f = x - x.toInt()
        val a = v[(i + N - 1) % N]; val b = v[i]; val d = v[(i + 1) % N]; val e = v[(i + 2) % N]
        return b + 0.5f * f * (d - a + f * (2f * a - 5f * b + 4f * d - e + f * (3f * (b - d) + e - a)))
    }

    /** Quanto è corsa (0 = cammina, 1 = corre) alla velocità [vel] in m/s: il passaggio avviene tra 1,8 e 3,6 m/s. */
    fun quotaCorsa(vel: Float): Float { val k = ((vel - 1.8f) / 1.8f).coerceIn(0f, 1f); return k * k * (3f - 2f * k) }

    /** Ampiezza del gesto: quasi fermo = passetti; in scatto le cosce salgono di più. */
    fun ampiezza(vel: Float): Float =
        if (vel < 1.8f) (0.25f + 0.75f * vel / 1.4f).coerceAtMost(1f) * (vel / 0.3f).coerceAtMost(1f) else 0.78f + 0.28f * ((vel - 1.8f) / 6.5f).coerceIn(0f, 1f)

    /** Metri percorsi in un ciclo completo (due passi): cresce con la velocità, così i piedi non pattinano sul prato. */
    fun ciclo(vel: Float): Float = (1.0f + 0.37f * vel).coerceIn(1.0f, 4.6f)

    /** Scrive in [out] anca, ginocchio e caviglia (radianti) della gamba al punto [c] del ciclo. */
    fun gamba(c: Float, vel: Float, out: FloatArray) {
        val r = quotaCorsa(vel); val a = ampiezza(vel)
        fun m(cam: FloatArray, cor: FloatArray): Float {
            val x = if (r < 1f) curva(cam, c) else 0f; val y = if (r > 0f) curva(cor, c) else 0f
            return x + (y - x) * r
        }
        out[0] = m(ANCA_C, ANCA_R) * a * RAD
        out[1] = (m(GINO_C, GINO_R) * (0.3f + 0.7f * a)).coerceAtLeast(3f) * RAD
        out[2] = m(CAVI_C, CAVI_R) * a * RAD
    }

    /** Fase di volo della corsa: metri da terra (0 nella camminata). Due volte a ciclo, tra lo stacco e l'appoggio. */
    fun volo(c: Float, vel: Float): Float {
        val m = (c * 2f - floor(c * 2f))
        return if (m < 0.62f) 0f else kotlin.math.sin((m - 0.62f) / 0.38f * PI.toFloat()) * 0.07f * quotaCorsa(vel) * (vel / 7f).coerceAtMost(1.1f)
    }
}
