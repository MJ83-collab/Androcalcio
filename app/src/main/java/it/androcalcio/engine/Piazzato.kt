package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Rigori e punizioni visti da dietro il battitore (lavoro 13): cosa succede e quando. Solo calcoli, nessun disegno.
 * Coordinate della porta: x da -1 (palo sinistro) a +1 (palo destro), quota 0 = prato, 1 = traversa;
 * profondità 0 = pallone sul dischetto, 1 = linea di porta.
 */
object Piazzato {
    enum class Tipo { RIGORE, PUNIZIONE }
    enum class Esito { GOL, PARATO, FUORI, PALO }

    /** [tx]/[ty]: dove arriva il pallone; [tuffo]: dove si butta il portiere (-1..1); [muro]: giocatori in barriera (0 = rigore). */
    data class Piano(val tipo: Tipo, val esito: Esito, val tx: Float, val ty: Float, val tuffo: Float, val muro: Int)

    const val DURATA_MS = 3600
    const val FINE_RINCORSA = 0.30f      // il battitore colpisce
    const val FINE_VOLO = 0.62f          // il pallone arriva
    const val INIZIO_ESITO = 0.66f       // compare la scritta

    /** Il piano di un evento, oppure null se non è un rigore né una punizione. */
    fun piano(e: MatchEvent): Piano? {
        val rigore = e.text.contains("rigore", ignoreCase = true)
        val punizione = !rigore && e.text.contains("punizione", ignoreCase = true)
        if (!rigore && !punizione) return null
        val esito = when (e.type) {
            EventType.GOAL -> Esito.GOL
            EventType.SAVE -> Esito.PARATO
            EventType.MISS -> if (e.text.contains("palo", true) || e.text.contains("traversa", true)) Esito.PALO else Esito.FUORI
            else -> return null
        }
        val r = Random(e.text.hashCode() * 31 + e.minute)
        val lato = if (r.nextBoolean()) 1f else -1f
        val (tx, ty, tuffo) = when (esito) {
            Esito.GOL -> Triple(lato * (0.55f + 0.35f * r.nextFloat()), 0.15f + 0.65f * r.nextFloat(),
                if (r.nextInt(100) < 70) -lato * (0.5f + 0.4f * r.nextFloat()) else lato * 0.3f)   // di solito il portiere sbaglia lato
            Esito.PARATO -> Triple(lato * (0.25f + 0.45f * r.nextFloat()), 0.2f + 0.4f * r.nextFloat(), lato * (0.6f + 0.3f * r.nextFloat()))
            Esito.FUORI -> if (r.nextBoolean()) Triple(lato * (1.2f + 0.3f * r.nextFloat()), 0.3f + 0.5f * r.nextFloat(), -lato * 0.6f)
                else Triple(lato * 0.8f * r.nextFloat(), 1.3f + 0.3f * r.nextFloat(), lato * 0.5f)
            Esito.PALO -> if (r.nextInt(100) < 65) Triple(lato, 0.3f + 0.5f * r.nextFloat(), lato * 0.7f)
                else Triple(lato * 0.6f * r.nextFloat(), 1.0f, lato * 0.6f)                  // traversa
        }
        return Piano(if (rigore) Tipo.RIGORE else Tipo.PUNIZIONE, esito, tx, ty, tuffo, if (rigore) 0 else 3 + r.nextInt(3))
    }

    private fun morbido(t: Float) = (t.coerceIn(0f, 1f)).let { it * it * (3 - 2 * it) }

    /** Posizione del pallone a [t] (0..1 della scena): (x, quota, profondità). */
    fun palla(p: Piano, t: Float): Triple<Float, Float, Float> {
        if (t < FINE_RINCORSA) return Triple(0f, 0f, 0f)
        val u = ((t - FINE_RINCORSA) / (FINE_VOLO - FINE_RINCORSA)).coerceIn(0f, 1f)
        val arco = if (p.tipo == Tipo.PUNIZIONE) 0.55f else 0.10f           // la punizione scavalca la barriera
        val quota = p.ty * u + arco * sin(PI * u).toFloat() * (1f - 0.5f * u)
        // Dopo l'arrivo: in rete il pallone entra un poco, parato cade, palo torna indietro
        val dopo = ((t - FINE_VOLO) / (1f - FINE_VOLO)).coerceIn(0f, 1f)
        val prof = when (p.esito) {
            Esito.GOL -> u + 0.06f * morbido(dopo)
            Esito.PARATO -> u * 0.97f
            Esito.FUORI -> u + 0.10f * morbido(dopo)
            Esito.PALO -> u - 0.12f * morbido(dopo)
        }
        val q2 = if (p.esito == Esito.PARATO && dopo > 0f) (quota * (1f - morbido(dopo))) else quota
        return Triple(p.tx * u, q2, prof)
    }

    /** Portiere a [t]: (spostamento in unità di porta, inclinazione 0..1 del tuffo). */
    fun portiere(p: Piano, t: Float): Pair<Float, Float> {
        if (t < FINE_RINCORSA) return 0.12f * sin(t * 40f) to 0f
        val u = morbido((t - FINE_RINCORSA) / 0.22f)
        return p.tuffo * u to abs(p.tuffo) * u
    }

    /** Il battitore: quanto ha avanzato (0..1) e se ha il piede alzato nel tiro. */
    fun rincorsa(t: Float): Pair<Float, Boolean> = morbido(t / FINE_RINCORSA) to (t in (FINE_RINCORSA - 0.04f)..(FINE_RINCORSA + 0.08f))

    /** Scritta finale. */
    fun scritta(esito: Esito) = when (esito) { Esito.GOL -> "GOOOL!"; Esito.PARATO -> "PARATO!"; Esito.FUORI -> "FUORI!"; Esito.PALO -> "PALO!" }
}
