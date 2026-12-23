package it.androcalcio.engine

/**
 * Regia del replay (lavoro 107, Marco 14/12): la telecamera cambia da sola durante il replay.
 * 1ª visione a velocità normale: larga sull'azione, poi da dietro chi tira quando parte la scena del tiro.
 * 2ª visione automatica al rallentatore (×½): vicina, dal momento poco prima del tiro.
 * Con il pulsante 🎥 si sceglie una telecamera fissa (vince sulla regia).
 */
object RegiaReplay {
    enum class Cam { LARGA, DIETRO, VICINA }

    /** Secondi di azione rivisti prima del tiro nella seconda visione. */
    const val PRIMA_DEL_TIRO = 2.5f
    /** Velocità della seconda visione. */
    const val RALLENTATORE = 0.5f

    /** Telecamera automatica: [seconda] = moviola al rallentatore; [t] = secondo del replay; [inizioTiro] = quando parte il tiro (null = non ancora). */
    fun inquadratura(seconda: Boolean, t: Float, inizioTiro: Float?): Cam = when {
        seconda -> Cam.VICINA
        inizioTiro != null && t >= inizioTiro -> Cam.DIETRO
        else -> Cam.LARGA
    }

    /** Da dove riparte la seconda visione: poco prima del tiro (senza tiro registrato, poco prima della fine). */
    fun inizioMoviola(inizioTiro: Float?, durata: Float): Float =
        ((inizioTiro ?: durata) - PRIMA_DEL_TIRO).coerceIn(0f, durata.coerceAtLeast(0f))
}
