package it.androcalcio.audio

import android.media.AudioManager
import android.media.ToneGenerator
import it.androcalcio.engine.Suoni

/**
 * Sorgente audio reale del gioco: usa i suoni di sistema del telefono (ToneGenerator),
 * senza file né librerie. Sostituibile: basta un'altra classe che implementa Suoni.Sorgente.
 * Il fischio della folla e gli inni arrivano nel passo successivo.
 */
class Riproduttore : Suoni.Sorgente {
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

    fun rilascia() {
        tono?.release()
    }
}
