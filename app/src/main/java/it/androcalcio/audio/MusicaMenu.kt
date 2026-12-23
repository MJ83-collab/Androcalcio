package it.androcalcio.audio

import android.content.Context
import android.media.MediaPlayer
import it.androcalcio.R

/**
 * Musica dei menu (22/12): tre brani originali in stile fine anni '90 (rock, big beat, breakbeat), uno dopo l'altro partendo da uno a caso.
 * Generati da strumenti/intro_hd/musica_menu.py. Si ferma in partita, nell'intro e quando l'app va in secondo piano.
 */
object MusicaMenu {
    private val BRANI = listOf(R.raw.menu_rock, R.raw.menu_bigbeat, R.raw.menu_breakbeat)
    private const val VOLUME = 0.32f
    private var player: MediaPlayer? = null
    private var brano = -1

    fun aggiorna(c: Context, deveSuonare: Boolean) {
        val p = player
        try {
            if (deveSuonare) { if (p == null) avvia(c.applicationContext) else if (!p.isPlaying) p.start() }
            else if (p != null && p.isPlaying) p.pause()
        } catch (e: IllegalStateException) { libera() }
    }

    private fun avvia(c: Context) {
        brano = if (brano < 0) BRANI.indices.random() else (brano + 1) % BRANI.size
        player = try {
            MediaPlayer.create(c, BRANI[brano])?.apply {
                setVolume(VOLUME, VOLUME)
                setOnCompletionListener { libera(); avvia(c) }
                start()
            }
        } catch (e: RuntimeException) { null }
    }

    fun libera() { try { player?.release() } catch (e: RuntimeException) {}; player = null }
}
