package it.androcalcio.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import it.androcalcio.R
import it.androcalcio.engine.Suoni

/**
 * Sorgente audio reale del gioco: effetti di campo (SoundPool), voci del pubblico e folla in loop (MediaPlayer),
 * tutti generati da tools/genera_musica.py. Sostituibile: basta un'altra classe che implementa Suoni.Sorgente.
 */
class Riproduttore(private val contesto: Context? = null) : Suoni.Sorgente {
    private var musica: MediaPlayer? = null
    private var folla: MediaPlayer? = null

    // Effetti di campo (lavoro 19): fischietto, tocchi, tiri, parate, rete, palo da res/raw/sfx_* con SoundPool (bassa latenza)
    private val pool: SoundPool? = try {
        SoundPool.Builder().setMaxStreams(6).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    } catch (e: RuntimeException) { null }
    private val id = HashMap<Int, Int>()
    init {
        val c = contesto
        if (c != null && pool != null) for (r in listOf(R.raw.sfx_fischio, R.raw.sfx_fischio_breve, R.raw.sfx_fischio_finale, R.raw.sfx_tocco,
                R.raw.sfx_tiro, R.raw.sfx_parata, R.raw.sfx_rete, R.raw.sfx_palo, R.raw.sfx_cuore))
            try { id[r] = pool.load(c, r, 1) } catch (e: RuntimeException) {}
    }
    private fun sfx(r: Int, vol: Float) { val s = id[r] ?: return; try { pool?.play(s, vol, vol, 1, 0, 1f) } catch (e: RuntimeException) {} }

    override fun suona(effetto: Suoni.Effetto) {
        when (effetto) {
            Suoni.Effetto.FISCHIO_INIZIO -> sfx(R.raw.sfx_fischio, 0.8f)
            Suoni.Effetto.FISCHIO_FINALE -> sfx(R.raw.sfx_fischio_finale, 0.8f)
            Suoni.Effetto.FISCHIO_FALLO, Suoni.Effetto.CARTELLINO -> sfx(R.raw.sfx_fischio_breve, 0.75f)
            Suoni.Effetto.GOL -> sfx(R.raw.sfx_rete, 1f)
            Suoni.Effetto.TIRO -> sfx(R.raw.sfx_tiro, 0.9f)
            Suoni.Effetto.PALO -> sfx(R.raw.sfx_palo, 0.9f)
            Suoni.Effetto.PARATA -> sfx(R.raw.sfx_parata, 0.9f)
            Suoni.Effetto.TOCCO -> sfx(R.raw.sfx_tocco, 0.55f)
            Suoni.Effetto.CUORE -> sfx(R.raw.sfx_cuore, 1f)
            Suoni.Effetto.FOLLA -> {}
            Suoni.Effetto.FOLLA_BOATO -> voce(R.raw.folla_boato, 1.0f)
            Suoni.Effetto.FOLLA_OOH -> voce(R.raw.folla_ooh, 0.8f)
            Suoni.Effetto.FOLLA_SOSPIRO -> voce(R.raw.folla_sospiro, 0.7f)
            Suoni.Effetto.FOLLA_FISCHI -> voce(R.raw.folla_fischi, 0.8f)
            Suoni.Effetto.FOLLA_CORO -> voce(R.raw.folla_coro, 0.8f)
            Suoni.Effetto.FOLLA_TENSIONE -> voce(R.raw.folla_tensione, 0.7f)
            Suoni.Effetto.FOLLA_APPLAUSI -> voce(R.raw.folla_applausi, 0.8f)
            Suoni.Effetto.FOLLA_BATTIMANI -> voce(R.raw.folla_battimani, 0.85f)
            Suoni.Effetto.FOLLA_OLA -> voce(R.raw.folla_ola, 0.8f)
        }
    }

    override fun ferma() {}

    private fun anello(c: Context, risorsa: Int, volume: Float): MediaPlayer? = try {
        MediaPlayer.create(c, risorsa)?.apply { isLooping = true; setVolume(volume, volume); start() }
    } catch (e: RuntimeException) { null }

    /** Colonna sonora chiptune + brusio della folla in loop per tutta la partita. */
    fun avviaSottofondo(volumeFolla: Float) {
        val c = contesto ?: return
        // Musica di partita tolta (decisione di Marco, 03/12): restano effetti, cori e fischi
        if (folla == null) folla = anello(c, R.raw.folla_loop, volumeFolla)
    }

    fun volumeFolla(v: Float) { folla?.setVolume(v, v) }

    /** Voce del pubblico una tantum: si ferma da sola e libera la memoria. Se ne sentono al massimo due insieme. */
    private val voci = mutableListOf<MediaPlayer>()
    private fun voce(risorsa: Int, volume: Float) {
        val c = contesto ?: return
        try {
            if (voci.size >= 2) { voci.removeAt(0).let { try { it.release() } catch (e: IllegalStateException) {} } }
            val mp = MediaPlayer.create(c, risorsa) ?: return
            mp.setVolume(volume, volume)
            mp.setOnCompletionListener { p -> voci.remove(p); try { p.release() } catch (e: IllegalStateException) {} }
            voci.add(mp); mp.start()
        } catch (e: RuntimeException) { /* senza audio il gioco va avanti */ }
    }

    /** Pausa e ripresa insieme alla partita. */
    fun pausaSottofondo(pausa: Boolean) {
        listOfNotNull(musica, folla).forEach { try { if (pausa) it.pause() else it.start() } catch (e: IllegalStateException) {} }
    }

    fun rilascia() {
        try { pool?.release() } catch (e: RuntimeException) {}
        listOfNotNull(musica, folla).forEach { try { it.release() } catch (e: IllegalStateException) {} }
        voci.forEach { try { it.release() } catch (e: IllegalStateException) {} }; voci.clear()
        musica = null; folla = null
    }
}
