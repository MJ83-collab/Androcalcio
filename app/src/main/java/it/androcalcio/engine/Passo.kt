package it.androcalcio.engine

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Corsa con un corpo vero (26/12, richiesta di Marco: in campo sembravano pattinare).
 * Prima chiunque passava da fermo a 10 m/s in due decimi, si girava senza rallentare e, quasi arrivato, scivolava a 20 cm al secondo.
 * Ora le gambe spingono con una forza umana, in curva si rallenta, si frena prima di arrivare e i ritocchi di pochi centimetri non si fanno.
 * Metri e secondi; le posizioni arrivano in frazioni di campo. Il risultato della partita non cambia: qui si decide solo come ci si sposta.
 */
object Passo {
    private const val L = Falso3D.LUNGHEZZA
    private const val W = Falso3D.LARGHEZZA
    /** Spinta da fermo, frenata e tenuta in curva (m/s²). */
    const val SPINTA = 6.2f
    const val FRENATA = 7.5f
    const val CURVA = 8.5f
    /** Sotto questa velocità non cammina nessuno: o si fa un passo vero o si sta fermi. */
    const val MINIMA = 0.85f
    /** Fermo, riparte solo se il suo posto si è allontanato di tanto; in cammino, si ferma quando è arrivato a tanto. */
    const val RIPARTE = 1.15f
    const val ARRIVATO = 0.22f

    /** Memoria di uno: velocità in m/s e se sta fermo ad aspettare. */
    class Stato { var vx = 0f; var vy = 0f; var fermo = false; fun azzera() { vx = 0f; vy = 0f; fermo = false } }

    /** Spinta disponibile alla velocità [v]: tanta da fermo, poca vicino al massimo. */
    fun spinta(v: Float, forza: Float = 1f): Float = max(2.2f, SPINTA * (1f - v / 12f)) * forza

    /**
     * Un passo di [dt] secondi verso (gx, gy) partendo da (x, y), al massimo a [vmax] m/s. [preciso] = deve arrivare proprio lì (palla, piazzati).
     * [forza] > 1 per gli scatti. Restituisce la posizione nuova.
     */
    fun muovi(s: Stato, x: Float, y: Float, gx: Float, gy: Float, vmax: Float, dt: Float, preciso: Boolean = false, forza: Float = 1f): Pair<Float, Float> {
        if (dt <= 0f) return x to y
        val dx = (gx - x) * L; val dy = (gy - y) * W; val d = hypot(dx, dy); val v = hypot(s.vx, s.vy)
        if (s.fermo) { if (d > (if (preciso) 0.30f else RIPARTE)) s.fermo = false }
        else if (d < (if (preciso) 0.06f else ARRIVATO) && v < 1.1f || (!preciso && d < 0.6f && v < 0.25f)) s.fermo = true
        // velocità voluta: tale da poter frenare in tempo, mai sotto un passo vero
        val voluta = if (s.fermo || d < 1e-4f) 0f else min(vmax, min(d * 2.4f, sqrt(2f * 5f * d)).coerceAtLeast(min(MINIMA, d / dt)))
        val tx = if (d > 1e-4f) dx / d * voluta else 0f; val ty = if (d > 1e-4f) dy / d * voluta else 0f
        val k = min(1f, dt * 7f)
        var ax = (tx - s.vx) * k; var ay = (ty - s.vy) * k          // variazione che vorrebbe in questo istante
        if (v > 0.3f) {                                             // lungo la corsa e di lato: due limiti diversi
            val ux = s.vx / v; val uy = s.vy / v
            var a = ax * ux + ay * uy; var b = -ax * uy + ay * ux
            a = a.coerceIn(-FRENATA * forza * dt, spinta(v, forza) * dt)
            b = b.coerceIn(-CURVA * forza * dt, CURVA * forza * dt)
            ax = a * ux - b * uy; ay = a * uy + b * ux
        } else {
            val a = hypot(ax, ay); val m = spinta(0f, forza) * dt
            if (a > m) { ax *= m / a; ay *= m / a }
        }
        s.vx += ax; s.vy += ay
        if (s.fermo && hypot(s.vx, s.vy) < 0.12f) { s.vx = 0f; s.vy = 0f }
        return (x + s.vx * dt / L) to (y + s.vy * dt / W)
    }
}
