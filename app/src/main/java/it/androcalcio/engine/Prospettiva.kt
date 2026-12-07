package it.androcalcio.engine

import kotlin.math.sqrt

/**
 * Telecamera stile ISS Deluxe (lavoro 19): alta, vicina all'azione (pochi giocatori grandi), e con le linee
 * trasversali inclinate ([taglio]) come nei calcio SNES. Segue la palla in lungo e in largo. Solo calcoli.
 * Mondo in metri: x lungo il campo (-52,5..52,5), y largo (-34 lato vicino, +34 lato lontano), z in alto.
 */
class Prospettiva(
    /** Metri di campo visibili in larghezza all'altezza della palla: meno = giocatori più grandi. */
    val vistaMetri: Float = 15f,   // era 18: giocatori piu' grandi come nel video di ISS (07/12)
    val distanza: Float = 8f,        // metri oltre la linea laterale vicina
    val altezza: Float = 46f,
    val inseguimento: Float = 0.12f,
    /** Inclinazione delle linee trasversali: x sullo schermo scorre di [taglio] metri per metro di profondità. */
    val taglio: Float = -0.62f,
) {
    var tx = 0f; private set          // punto guardato
    var ty = 0f; private set
    private var larghezzaPx = 1f; private var altezzaPx = 1f

    data class Schermo(val x: Float, val y: Float, val pxMetro: Float, val davanti: Boolean)

    private fun bersaglio(bx: Float, by: Float): Pair<Float, Float> {
        val mx = (bx - 0.5f) * Falso3D.LUNGHEZZA
        val my = (by - 0.5f) * Falso3D.LARGHEZZA
        val lim = Falso3D.LUNGHEZZA / 2 - vista() * 0.30f
        val limY = Falso3D.LARGHEZZA / 2 - vista() * 0.18f
        return mx.coerceIn(-lim, lim) to my.coerceIn(-limY, limY)
    }

    fun salta(bx: Float, by: Float) { val (a, b) = bersaglio(bx, by); tx = a; ty = b }
    fun segui(bx: Float, by: Float) {
        val (a, b) = bersaglio(bx, by)
        tx += (a - tx) * inseguimento; ty += (b - ty) * inseguimento
        // Zoom sulle azioni pericolose: palla vicina all'area, la telecamera si avvicina piano
        val obiettivo = zoomForzato ?: if ((bx < 0.2f || bx > 0.8f) && by in 0.2f..0.8f) ZOOM_PERICOLO else 1f
        zoom += (obiettivo - zoom) * 0.03f
    }
    /** Dopo il gol: la telecamera stringe sul marcatore (null = zoom normale). */
    var zoomForzato: Float? = null
    /** 1 = inquadratura normale, fino a ZOOM_PERICOLO vicino all'area. */
    var zoom = 1f; private set
    private fun vista() = vistaMetri / zoom
    fun schermo(w: Float, h: Float) { larghezzaPx = w; altezzaPx = h }

    /** Proietta (x, y) del campo 0..1 e la quota in metri. */
    fun proietta(x: Float, y: Float, quota: Float = 0f): Schermo =
        metri((x - 0.5f) * Falso3D.LUNGHEZZA, (y - 0.5f) * Falso3D.LARGHEZZA, quota)

    fun metri(mx: Float, my: Float, mz: Float): Schermo {
        // Telecamera alta, davanti al punto guardato, che guarda (tx, ty, 0)
        val cy = ty - Falso3D.LARGHEZZA / 2 - distanza
        val fy = ty - cy; val fz = -altezza
        val fl = sqrt(fy * fy + fz * fz)
        val ay = fy / fl; val az = fz / fl                 // avanti (nessuna componente x)
        // destra = (1,0,0); su = destra × avanti
        val uy = -az; val uz = ay
        val dx = mx - tx + taglio * (my - ty); val dy = my - cy; val dz = mz - altezza
        val prof = dy * ay + dz * az
        val alto = dy * uy + dz * uz
        val p = if (prof < 0.5f) 0.5f else prof
        val focale = larghezzaPx * fl / vista()
        return Schermo(larghezzaPx / 2 + focale * dx / p, altezzaPx * 0.52f - focale * alto / p, focale / p, prof > 0.5f)
    }
    companion object { const val ZOOM_PERICOLO = 1.15f }
}
