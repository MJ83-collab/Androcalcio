package it.androcalcio.engine

/**
 * Intro all'avvio (10 secondi, si salta con un tocco): un'azione scritta a mano nel campo in falso 3D
 * (passaggio, dribbling, cross, tiro, gol ed esultanza), poi il titolo ANDROCALCIO in stile anni '90 con l'annuncio a voce.
 * Solo posizioni nel tempo: il disegno sta in `ui/IntroScena.kt`, i suoni nel file `intro.wav` (stessi tempi).
 * Coordinate del campo 0..1 (x lungo il campo, la porta attaccata è a x = 1).
 */
object Intro {
    const val DURATA = 10f
    const val INIZIO_TITOLO = 7f
    const val GOL = 4.9f
    const val ANNUNCIO = 7.6f

    /** Tappa: al tempo [t] (secondi) la cosa è in (x, y), la palla anche a quota [q] (0..1). */
    data class Tappa(val t: Float, val x: Float, val y: Float, val q: Float = 0f)

    data class Posa(val x: Float, val y: Float, val q: Float = 0f)

    /** Posizione lungo le tappe, lineare tra una e l'altra; prima della prima e dopo l'ultima resta ferma. */
    fun lungo(tappe: List<Tappa>, t: Float): Posa {
        val a = tappe.lastOrNull { it.t <= t } ?: tappe.first()
        val b = tappe.firstOrNull { it.t > t } ?: return Posa(a.x, a.y, a.q)
        if (t <= a.t) return Posa(a.x, a.y, a.q)
        val k = (t - a.t) / (b.t - a.t)
        fun m(u: Float, v: Float) = u + (v - u) * k
        return Posa(m(a.x, b.x), m(a.y, b.y), m(a.q, b.q))
    }

    /** Palla: conduzione, passaggio, dribbling, cross alto, tiro, rete. */
    val PALLA = listOf(
        Tappa(0f, 0.55f, 0.50f), Tappa(1.1f, 0.62f, 0.48f),            // A conduce
        Tappa(1.8f, 0.70f, 0.26f, 0.1f), Tappa(1.9f, 0.705f, 0.25f),   // passaggio a B
        Tappa(2.6f, 0.76f, 0.23f), Tappa(3.2f, 0.82f, 0.20f),          // B dribbla il difensore
        Tappa(3.7f, 0.86f, 0.38f, 0.75f), Tappa(4.2f, 0.89f, 0.53f, 0.25f), // cross alto
        Tappa(4.3f, 0.895f, 0.54f, 0.2f), Tappa(4.9f, 1.005f, 0.46f, 0.18f), // tiro al volo di C
        Tappa(5.2f, 1.02f, 0.455f), Tappa(10f, 1.02f, 0.455f)          // in rete
    )

    /** Un giocatore: casa = attacca (maglia della tua squadra), altrimenti difende. */
    data class Giocatore(val casa: Boolean, val numero: Int, val tappe: List<Tappa>)

    val GIOCATORI = listOf(
        Giocatore(true, 8, listOf(Tappa(0f, 0.545f, 0.505f), Tappa(1.1f, 0.615f, 0.485f), Tappa(3f, 0.72f, 0.42f), Tappa(5.3f, 0.86f, 0.62f), Tappa(7f, 0.9f, 0.8f))),
        Giocatore(true, 11, listOf(Tappa(0f, 0.63f, 0.20f), Tappa(1.9f, 0.70f, 0.245f), Tappa(3.2f, 0.815f, 0.195f), Tappa(4.2f, 0.84f, 0.26f), Tappa(7f, 0.92f, 0.78f))),
        Giocatore(true, 9, listOf(Tappa(0f, 0.70f, 0.60f), Tappa(2.5f, 0.80f, 0.60f), Tappa(4.25f, 0.89f, 0.545f), Tappa(5.2f, 0.93f, 0.62f), Tappa(7f, 0.95f, 0.88f))),
        Giocatore(true, 7, listOf(Tappa(0f, 0.60f, 0.78f), Tappa(4f, 0.80f, 0.74f), Tappa(7f, 0.93f, 0.86f))),
        Giocatore(false, 4, listOf(Tappa(0f, 0.80f, 0.30f), Tappa(2.6f, 0.78f, 0.25f), Tappa(2.9f, 0.775f, 0.215f), Tappa(4f, 0.83f, 0.30f), Tappa(7f, 0.86f, 0.40f))),
        Giocatore(false, 5, listOf(Tappa(0f, 0.84f, 0.48f), Tappa(4f, 0.875f, 0.50f), Tappa(4.4f, 0.885f, 0.525f), Tappa(7f, 0.88f, 0.52f))),
        Giocatore(false, 6, listOf(Tappa(0f, 0.75f, 0.55f), Tappa(4f, 0.84f, 0.60f), Tappa(7f, 0.85f, 0.62f))),
        Giocatore(false, 1, listOf(Tappa(0f, 0.985f, 0.50f), Tappa(4.3f, 0.985f, 0.51f), Tappa(4.8f, 0.985f, 0.43f), Tappa(7f, 0.985f, 0.43f))),
    )

    /** Momenti dei suoni (secondi): fischio, tocchi di palla, tiro, gol. Gli stessi dello script della musica. */
    val FISCHIO = 0.15f
    val TOCCHI = listOf(1.1f, 1.8f, 3.2f, 4.3f)

    /** Scritta GOL! a schermo tra il gol e l'inizio del titolo. */
    fun scrittaGol(t: Float) = t in GOL..INIZIO_TITOLO

    /** Quanto è visibile il titolo (0..1): entra in 0,6 secondi da [INIZIO_TITOLO]. */
    fun titolo(t: Float): Float = ((t - INIZIO_TITOLO) / 0.6f).coerceIn(0f, 1f)
}
