package it.androcalcio.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import it.androcalcio.engine.Suoni

/**
 * Sorgente audio reale del gioco: usa i suoni di sistema del telefono (ToneGenerator),
 * senza file né librerie. Sostituibile: basta un'altra classe che implementa Suoni.Sorgente.
 * Il fischio della folla e gli inni arrivano nel passo successivo.
 */
class Riproduttore(private val contesto: Context? = null) : Suoni.Sorgente {
    private var musica: MediaPlayer? = null
    private var folla: MediaPlayer? = null

    private val tono: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 60)
    } catch (e: RuntimeException) {
        null   // dispositivo senza audio: il gioco va avanti in silenzio
    }

    override fun suona(effetto: Suoni.Effetto) {
        val t = when (effetto) {
            Suoni.Effetto.FISCHIO_INIZIO, Suoni.Effetto.FISCHIO_FINALE, Suoni.Effetto.FISCHIO_FALLO -> ToneGenerator.TONE_PROP_BEEP2
            Suoni.Effetto.GOL -> ToneGenerator.TONE_PROP_ACK
            Suoni.Effetto.TIRO, Suoni.Effetto.PALO -> ToneGenerator.TONE_PROP_NACK
            Suoni.Effetto.CARTELLINO -> ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE
            Suoni.Effetto.FOLLA -> return   // nel passo successivo
        }
        tono?.startTone(t, 250)
    }

    override fun ferma() {
        tono?.stopTone()
    }

    private fun anello(c: Context, risorsa: Int, volume: Float): MediaPlayer? = try {
        MediaPlayer.create(c, risorsa)?.apply { isLooping = true; setVolume(volume, volume); start() }
    } catch (e: RuntimeException) { null }

    /** Colonna sonora chiptune + brusio della folla in loop per tutta la partita. */
    fun avviaSottofondo(volumeFolla: Float) {
        val c = contesto ?: return
        // Musica di partita tolta (decisione di Marco, 03/12): restano effetti, cori e fischi
        if (folla == null) folla = anello(c, it.androcalcio.R.raw.folla_loop, volumeFolla)
    }

    fun volumeFolla(v: Float) { folla?.setVolume(v, v) }

    /** Pausa e ripresa insieme alla partita. */
    fun pausaSottofondo(pausa: Boolean) {
        listOfNotNull(musica, folla).forEach { try { if (pausa) it.pause() else it.start() } catch (e: IllegalStateException) {} }
    }

    fun rilascia() {
        tono?.release()
        listOfNotNull(musica, folla).forEach { try { it.release() } catch (e: IllegalStateException) {} }
        musica = null; folla = null
    }
}
