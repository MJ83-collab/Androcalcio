package it.androcalcio.engine

import kotlin.math.cos
import kotlin.math.sin

/**
 * Falso 3D (lavoro 7): proiezione del campo e telecamera, solo calcoli (nessuna grafica).
 * Campo in coordinate 0..1 come la partita 2D (x = lunghezza, y = larghezza), misure reali 105 x 68 m.
 * Il campo è ruotato di [ANGOLO] gradi e schiacciato in verticale al [SCHIACCIA] (stile ISS SNES).
 * Il risultato è in metri "di schermo", con il centro del campo in (0, 0).
 */
object Falso3D {
    const val LUNGHEZZA = 105f
    const val LARGHEZZA = 68f
    const val ANGOLO = 40f
    const val SCHIACCIA = 0.6f
    /** Quanto la telecamera si avvicina alla palla a ogni fotogramma (0..1): più alto = più rapida. */
    const val INSEGUIMENTO = 0.12f

    data class Punto(val x: Float, val y: Float)

    /** Omino pixel 12 x 17 (disegno originale). H capelli, S pelle, M maglia, N numero, C calzoncini, K calzettoni, B scarpe. */
    const val PIXEL_LARGO = 12
    const val PIXEL_ALTO = 17
    private val BUSTO = listOf(
        "....HHHH....",
        "...HHHHHH...",
        "...HSSSSH...",
        "...SSSSSS...",
        "....SSSS....",
        "..MMMMMMMM..",
        ".MMMMNNMMMM.",
        ".SMMMNNMMMS.",
        ".SMMMMMMMMS.",
        "..MMMMMMMM..",
        "...CCCCCC...",
    )
    /** Due passi: gambe unite e gambe aperte. */
    val PASSI: List<List<String>> = listOf(
        BUSTO + listOf(
            "...CCCCCC...",
            "...CC..CC...",
            "...SS..SS...",
            "...KK..KK...",
            "...KK..KK...",
            "..BBB..BBB..",
        ),
        BUSTO + listOf(
            "..CCC..CCC..",
            "..SS....SS..",
            "..KK....KK..",
            ".KK......KK.",
            ".KK......KK.",
            "BBB......BBB",
        ),
    )

    /**
     * Scritte grandi del falso 3D per un evento (null = nessuna). Non c'è un evento "fallo" a sé:
     * FALLO compare con i cartellini e con punizioni e rigori.
     */
    fun scritta(e: MatchEvent): List<String>? = when (e.type) {
        EventType.GOAL -> listOf("GOL!")
        EventType.YELLOW -> listOf("FALLO", "AMMONITO")
        EventType.RED -> listOf("FALLO", "ESPULSO")
        EventType.SAVE, EventType.MISS ->
            if (e.text.startsWith("Punizione") || e.text.startsWith("Rigore")) listOf("FALLO") else null
        else -> null
    }

    /** Cartellini fin qui: 1 = ammonito, 2 = espulso (secondo giallo o rosso diretto). */
    fun cartellini(eventi: List<MatchEvent>): Map<Long, Int> {
        val m = HashMap<Long, Int>()
        for (e in eventi) if (e.playerId != 0L) when (e.type) {
            EventType.YELLOW -> m[e.playerId] = minOf(2, (m[e.playerId] ?: 0) + 1)
            EventType.RED -> m[e.playerId] = 2
            else -> {}
        }
        return m
    }

    /** Passo da mostrare: cambia ogni [METRI_PASSO] metri percorsi (fermo = sempre lo stesso). */
    const val METRI_PASSO = 1.2f
    fun passo(x: Float, y: Float): Int = (((x * LUNGHEZZA + y * LARGHEZZA) / METRI_PASSO).toInt() and 1)

    private val rad = Math.toRadians(ANGOLO.toDouble())
    private val c = cos(rad).toFloat()
    private val s = sin(rad).toFloat()

    /** Proietta il punto (x, y) del campo (0..1) e un'altezza [quota] in metri (la palla sale verso l'alto). */
    fun proj(x: Float, y: Float, quota: Float = 0f): Punto {
        val mx = (x - 0.5f) * LUNGHEZZA
        val my = (y - 0.5f) * LARGHEZZA
        val rx = mx * c - my * s
        val ry = mx * s + my * c
        return Punto(rx, ry * SCHIACCIA - quota)
    }

    /** Rettangolo che contiene il campo proiettato (minX, minY, maxX, maxY). */
    fun limiti(): FloatArray {
        val angoli = listOf(proj(0f, 0f), proj(1f, 0f), proj(0f, 1f), proj(1f, 1f))
        return floatArrayOf(angoli.minOf { it.x }, angoli.minOf { it.y }, angoli.maxOf { it.x }, angoli.maxOf { it.y })
    }

    /**
     * Telecamera: centro della vista. Segue la palla con un inseguimento morbido e non mostra
     * oltre il bordo del campo. [larghezzaVista] e [altezzaVista] in metri di schermo.
     */
    class Telecamera(val larghezzaVista: Float, val altezzaVista: Float) {
        var centro = Punto(0f, 0f)
            private set

        /** Mette subito la telecamera sulla palla (inizio partita, dopo un gol). */
        fun salta(bx: Float, by: Float) { centro = blocca(proj(bx, by)) }

        /** Un passo di inseguimento verso la palla in (bx, by). */
        fun segui(bx: Float, by: Float, k: Float = INSEGUIMENTO): Punto {
            val t = blocca(proj(bx, by))
            centro = Punto(centro.x + (t.x - centro.x) * k, centro.y + (t.y - centro.y) * k)
            return centro
        }

        /** Da metri di schermo a posizione sulla vista (0..larghezzaVista, 0..altezzaVista). */
        fun aVista(p: Punto) = Punto(p.x - centro.x + larghezzaVista / 2, p.y - centro.y + altezzaVista / 2)

        private fun blocca(p: Punto): Punto {
            val (minX, minY, maxX, maxY) = limiti().let { listOf(it[0], it[1], it[2], it[3]) }
            fun clamp(v: Float, lo: Float, hi: Float, mezza: Float) =
                if (hi - lo <= 2 * mezza) (lo + hi) / 2 else v.coerceIn(lo + mezza, hi - mezza)
            return Punto(clamp(p.x, minX, maxX, larghezzaVista / 2), clamp(p.y, minY, maxY, altezzaVista / 2))
        }
    }
}
