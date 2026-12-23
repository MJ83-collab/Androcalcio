package it.androcalcio.engine

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Telecamera stile ISS Deluxe (lavoro 19): alta, vicina all'azione (pochi giocatori grandi), e con le linee
 * trasversali inclinate ([taglio]) come nei calcio SNES. Segue la palla in lungo e in largo. Solo calcoli.
 * Mondo in metri: x lungo il campo (-52,5..52,5), y largo (-34 lato vicino, +34 lato lontano), z in alto.
 */
class Prospettiva(
    /** Metri di campo visibili in larghezza all'altezza della palla: meno = giocatori più grandi. */
    val vistaMetri: Float = 15f,
    /** Con [yaw] = 0 (ISS Deluxe): metri oltre la linea laterale vicina. Con la telecamera ruotata: metri dal punto guardato. */
    val distanza: Float = 8f,
    val arretra: Float = 27f,
    val altezza: Float = 46f,
    val inseguimento: Float = 0.12f,
    /** Inclinazione delle linee trasversali, come in ISS Deluxe (foto di Marco 07/12). */
    val taglio: Float = -0.62f,
    /** Rotazione della telecamera (radianti); 0 = vista di lato ISS Deluxe. */
    val yaw: Float = 0f,
) {
    private val cy0 = cos(yaw); private val sy0 = sin(yaw)
    /** Direzione in cui guarda la telecamera, nel campo (metri): serve a sapere se un giocatore mostra schiena o faccia. */
    val avantiX: Float get() = sy0
    val avantiY: Float get() = cy0
    /** Gradi di cui la telecamera guarda in giù: sceglie le figure dei giocatori (23/12). */
    val inclinazione: Float = Math.toDegrees(kotlin.math.atan2(altezza, if (yaw == 0f) Falso3D.LARGHEZZA / 2 + distanza else arretra).toDouble()).toFloat()
    var tx = 0f; private set          // punto guardato
    var ty = 0f; private set
    private var larghezzaPx = 1f; private var altezzaPx = 1f
    /** Larghezza del riquadro "come ISS" usata per la grandezza dei giocatori (lavoro 98). */
    private var basePx = 1f

    data class Schermo(val x: Float, val y: Float, val pxMetro: Float, val davanti: Boolean)

    private fun bersaglio(bx: Float, by: Float): Pair<Float, Float> {
        val mx = (bx - 0.5f) * Falso3D.LUNGHEZZA
        val my = (by - 0.5f) * Falso3D.LARGHEZZA
        val lim = (Falso3D.LUNGHEZZA / 2 - vista() * 0.30f * larghezzaPx / basePx).coerceAtLeast(0f)
        val limY = Falso3D.LARGHEZZA / 2 - vista() * 0.18f
        return mx.coerceIn(-lim, lim) to my.coerceIn(-limY, limY) + versoTribuna(by)
    }

    /**
     * Palla sulla fascia lontana (22/12): la telecamera di lato alza lo sguardo di qualche metro, così si vedono cartelloni,
     * tifosi e megaschermi come in ISS. Solo dove [mostraTribuna] è acceso (partita).
     */
    private fun versoTribuna(by: Float): Float {
        if (!mostraTribuna || yaw != 0f) return 0f
        val k = ((by - 0.58f) / 0.32f).coerceIn(0f, 1f)
        return ALZA_TRIBUNA * k * k * (3f - 2f * k)
    }
    var mostraTribuna = false

    fun salta(bx: Float, by: Float) { val (a, b) = bersaglio(bx, by); tx = a; ty = b }
    /** [dt] = secondi dal fotogramma precedente: la telecamera è uguale su schermi a 60, 90 e 120 Hz (22/12). */
    fun segui(bx: Float, by: Float, dt: Float = 1f / 60f) {
        val (a, b) = bersaglio(bx, by)
        val kp = Animazioni.morbido(inseguimento, dt)
        tx += (a - tx) * kp; ty += (b - ty) * kp
        // Zoom sulle azioni pericolose: palla vicina all'area, la telecamera si avvicina piano
        val obiettivo = zoomForzato ?: if (mostraTribuna && by > 0.72f) ZOOM_TRIBUNA else if ((bx < 0.2f || bx > 0.8f) && by in 0.2f..0.8f) ZOOM_PERICOLO else 1f
        zoom += (obiettivo - zoom) * Animazioni.morbido(if (zoomForzato != null) 0.07f else 0.03f, dt)   // dopo il gol arriva prima vicino al marcatore
    }
    /** Dopo il gol: la telecamera stringe sul marcatore (null = zoom normale). */
    var zoomForzato: Float? = null
    /** 1 = inquadratura normale, fino a ZOOM_PERICOLO vicino all'area. */
    var zoom = 1f; private set
    private fun vista() = vistaMetri / zoom
    /**
     * [largo] (lavoro 98, scelta A di Marco): su uno schermo più largo di ISS (256×224) i giocatori restano grandi
     * come in ISS e si vede più campo ai lati. Senza [largo] la vista riempie la larghezza, come prima.
     */
    fun schermo(w: Float, h: Float, largo: Boolean = false) {
        larghezzaPx = w; altezzaPx = h
        basePx = if (largo) minOf(w, h * RAPPORTO_ISS) else w
    }

    /** Proietta (x, y) del campo 0..1 e la quota in metri. */
    fun proietta(x: Float, y: Float, quota: Float = 0f): Schermo =
        metri((x - 0.5f) * Falso3D.LUNGHEZZA, (y - 0.5f) * Falso3D.LARGHEZZA, quota)

    /** Profondità del punto davanti alla telecamera (metri): più grande = più lontano. */
    fun prof(mx: Float, my: Float, mz: Float): Float {
        val rx = mx - tx; val ry = my - ty
        val ry2 = rx * sy0 + ry * cy0
        val dd = if (yaw == 0f) Falso3D.LARGHEZZA / 2 + distanza else arretra   // distanza orizzontale telecamera → punto guardato
        val fl = sqrt(dd * dd + altezza * altezza)
        return ((ry2 + dd) * dd + (mz - altezza) * -altezza) / fl
    }

    fun metri(mx0: Float, my0: Float, mz: Float): Schermo {
        // Rotazione intorno al punto guardato (campo in diagonale)
        val rx = mx0 - tx; val ry = my0 - ty
        val mx = tx + rx * cy0 - ry * sy0; val my = ty + rx * sy0 + ry * cy0
        // Telecamera alta, davanti al punto guardato, che guarda (tx, ty, 0)
        val cy = if (yaw == 0f) ty - Falso3D.LARGHEZZA / 2 - distanza else ty - arretra
        val fy = ty - cy; val fz = -altezza
        val fl = sqrt(fy * fy + fz * fz)
        val ay = fy / fl; val az = fz / fl                 // avanti (nessuna componente x)
        // destra = (1,0,0); su = destra × avanti
        val uy = -az; val uz = ay
        val dx = mx - tx + taglio * (my - ty); val dy = my - cy; val dz = mz - altezza
        val prof = dy * ay + dz * az
        val alto = dy * uy + dz * uz
        val p = if (prof < 0.5f) 0.5f else prof
        val focale = basePx * fl / vista()   // grandezza dei giocatori: riquadro ISS (256×224), anche su schermo largo
        return Schermo(larghezzaPx / 2 + focale * dx / p, altezzaPx * 0.52f - focale * alto / p, focale / p, prof > 0.5f)
    }
    companion object { const val ZOOM_PERICOLO = 1.15f; const val ALZA_TRIBUNA = 5f; const val ZOOM_TRIBUNA = 0.78f; const val RAPPORTO_ISS = 256f / 224f }
}
