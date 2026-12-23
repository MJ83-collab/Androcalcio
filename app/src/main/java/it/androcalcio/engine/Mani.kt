package it.androcalcio.engine

/**
 * Dove sta la mano destra nelle figure del giocatore (strumenti/giocatori_hd/pose.py), in centimetri dal centro dei piedi:
 * sinistra (+), altezza, avanti (+). Serve a chi tiene in mano la pallina di Biagio: prima restava sospesa a mezz'aria (23/12, Marco).
 */
object Mani {
    private val TAVOLA: Map<String, IntArray> = mapOf(
        "fermo" to intArrayOf(-33, 93, 10, -33, 94, 10, -33, 93, 10, -33, 92, 10),
        "pronto" to intArrayOf(-50, 102, 30, -50, 99, 30, -50, 102, 30, -50, 105, 30),
        "cammina" to intArrayOf(-27, 98, 23, -27, 98, 12, -27, 98, 0, -27, 98, -10, -27, 98, -16, -27, 98, -14, -27, 98, -7, -27, 98, 4, -27, 98, 16, -27, 98, 26, -27, 98, 32, -27, 98, 30),
        "corre" to intArrayOf(-20, 123, 27, -23, 117, 19, -25, 111, 9, -28, 107, 0, -30, 105, -7, -31, 104, -12, -31, 104, -13, -30, 105, -10, -29, 106, -4, -26, 109, 4, -24, 114, 14, -21, 120, 23, -19, 126, 30, -18, 130, 35, -18, 131, 36, -19, 129, 33),
        "tiro" to intArrayOf(-42, 108, -10, -43, 109, -16, -46, 111, -27, -48, 112, -34, -51, 116, -23, -56, 122, -8, -58, 127, 3, -60, 135, 18, -59, 137, 22, -54, 140, 30, -52, 142, 34, -49, 134, 28, -44, 122, 19, -42, 116, 14),
        "passa" to intArrayOf(-40, 102, -2, -43, 103, -13, -46, 104, -22, -50, 108, -2, -50, 110, 3, -50, 113, 11, -50, 114, 14, -47, 111, 12, -42, 108, 9, -40, 106, 8)
    )
    private val FERMA = TAVOLA.getValue("fermo")

    /** Metri: [sinistra, altezza, avanti] al punto [k] (0..1) della mossa. */
    fun destra(mossa: String, k: Float): FloatArray {
        val t = TAVOLA[mossa] ?: FERMA; val n = t.size / 3
        val i = (k * n).toInt().coerceIn(0, n - 1) * 3
        return floatArrayOf(t[i] / 100f, t[i + 1] / 100f, t[i + 2] / 100f)
    }
}
