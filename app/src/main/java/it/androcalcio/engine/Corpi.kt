package it.androcalcio.engine

import kotlin.math.hypot
import kotlin.math.min

/**
 * Corpi veri in campo (24/12, richiesta di Marco): due persone non stanno nello stesso posto. Chi si scontra viene spostato di lato
 * quel tanto che basta, con continuità; chi ha la palla cede meno. Vale per il disegno dei due stili 3D: il motore della partita non cambia.
 * Misure in metri, tempi in secondi.
 */
object Corpi {
    /** Distanza minima fra due uomini in piedi, spalla contro spalla. */
    const val SPALLE = 0.58f
    /** Chi è a terra o in scivolata occupa più posto: gli altri gli girano attorno. */
    const val A_TERRA = 0.95f

    /** [peso] alto = si sposta poco (chi ha la palla, chi è a terra). [fisso] = non si sposta mai (portiere in tuffo, ferito). */
    class Uomo(val chiave: Long, val x: Float, val y: Float, val peso: Float = 1f, val giu: Boolean = false, val fisso: Boolean = false)

    class Memoria { val sposta = HashMap<Long, FloatArray>(); var ns = 0L }

    /** Spostamento (x, y) di ogni uomo, nello stesso ordine. [stretti] = abbracci dell'esultanza: ci si può avvicinare di più. */
    fun separa(m: Memoria, uomini: List<Uomo>, dt: Float, stretti: Boolean = false): List<FloatArray> {
        val n = uomini.size
        val px = FloatArray(n) { uomini[it].x }; val py = FloatArray(n) { uomini[it].y }
        // si riparte da dove ognuno era stato spostato: niente scatti fra un fotogramma e l'altro
        for (i in 0 until n) m.sposta[uomini[i].chiave]?.let { if (!uomini[i].fisso) { px[i] += it[0]; py[i] += it[1] } }
        repeat(4) {
            for (i in 0 until n) for (j in i + 1 until n) {
                val a = uomini[i]; val b = uomini[j]
                if (a.fisso && b.fisso) continue
                val minima = if (a.giu || b.giu) A_TERRA else if (stretti) 0.45f else SPALLE
                var dx = px[j] - px[i]; var dy = py[j] - py[i]
                var d = hypot(dx, dy)
                if (d >= minima) continue
                if (d < 0.02f) { dx = if ((a.chiave + b.chiave) % 2L == 0L) 1f else -1f; dy = 0.6f; d = hypot(dx, dy) * 1f; dx /= d; dy /= d; d = 0f } else { dx /= d; dy /= d }
                val manca = minima - d
                val qa = if (a.fisso) 0f else if (b.fisso) 1f else b.peso / (a.peso + b.peso)
                px[i] -= dx * manca * qa; py[i] -= dy * manca * qa
                px[j] += dx * manca * (1f - qa); py[j] += dy * manca * (1f - qa)
            }
        }
        val vivi = HashSet<Long>()
        val out = List(n) { i ->
            val u = uomini[i]; vivi += u.chiave
            val s = m.sposta.getOrPut(u.chiave) { FloatArray(2) }
            val mx = px[i] - u.x; val my = py[i] - u.y
            // verso il posto libero in fretta, ma mai a scatti; se lo spazio è libero lo spostamento sparisce piano
            val libero = hypot(mx - s[0], my - s[1]) < 0.001f
            val tx = if (libero) 0f else mx; val ty = if (libero) 0f else my
            val k = Animazioni.morbido(if (libero) 0.035f else 0.30f, dt.coerceIn(0f, 0.1f))
            var ex = (tx - s[0]) * k; var ey = (ty - s[1]) * k
            val passo = hypot(ex, ey); val tetto = 5f * dt.coerceIn(0f, 0.1f)
            if (passo > tetto && passo > 0f) { ex *= tetto / passo; ey *= tetto / passo }
            s[0] += ex; s[1] += ey
            val lungo = hypot(s[0], s[1]); if (lungo > 1.6f) { val q = min(1f, 1.6f / lungo); s[0] *= q; s[1] *= q }
            floatArrayOf(s[0], s[1])
        }
        if (m.sposta.size > n + 12) m.sposta.keys.retainAll(vivi)
        return out
    }
}
