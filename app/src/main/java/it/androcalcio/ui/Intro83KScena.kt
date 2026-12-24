package it.androcalcio.ui

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import it.androcalcio.data.Team
import it.androcalcio.engine.Intro83K
import it.androcalcio.engine.Maglie
import it.androcalcio.ui.components.BiagioOra
import it.androcalcio.ui.components.BiagioScenetta
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Hud3D
import it.androcalcio.ui.components.Omino3D

/** Orologio dell'intro 83Kfake: secondi della scena, e punto guardato durante la scenetta di Biagio. */
internal class RegiaIntro(val gol: Boolean) {
    var t by mutableFloatStateOf(0f)
    /** Diverso da null = scenetta di Biagio in corso (stesso campo, senza ricaricare lo stadio). */
    var fuoco by mutableStateOf<Offset?>(null)
}

private val PELLI = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFFE8B98F), Color(0xFF8D5A3B))
private val CHIOME = listOf(Color(0xFF111111), Color(0xFF3A2A1A), Color(0xFFC9A04A), Color(0xFF5A3A1A))
private val TUTA = Color(0xFF1C3E8C)

private fun px(x: Float) = (x + 52.5f) / 105f
private fun py(z: Float) = (34f - z) / 68f

private fun omino(a: Intro83K.Attore, casa: Maglie.Kit, ospiti: Maglie.Kit): Omino3D {
    val verso = Intro83K.angolo(a.vx, a.vz)
    if (a.chi == Intro83K.MISTER) return Omino3D(px(a.x), py(a.z), TUTA, Color(0xFFD8202A), TUTA, PELLI[2], Color(0xFF8A8A8E), casa = true, id = -1000L, mossa = a.mossa, mossaK = a.k, verso = verso)
    val portiere = a.chi == 6; val diCasa = a.chi < 6; val k = if (diCasa) casa else ospiti
    return Omino3D(px(a.x), py(a.z), if (portiere) Color(0xFF16B07E) else Color(k.c1), if (portiere) Color(0xFF0A1512) else Color(k.c3), if (portiere) Color(0xFF0A3A30) else Color(k.c2),
        PELLI[(a.chi * 3) % 4], CHIOME[(a.chi * 5) % 4], casa = diCasa, id = (if (diCasa) 1L else 101L) + a.chi, num = intArrayOf(10, 4, 7, 8, 5, 11, 1, 3, 6, 9, 2)[a.chi],
        ruolo = if (portiere) "P" else "", kit = if (portiere) null else k, scarpe = if (a.chi % 3 == 0) Color(0xFFF01858) else if (a.chi % 3 == 1) Color(0xFFF4F4F6) else Color(0xFF18B8E8),
        mossa = a.mossa, mossaK = a.k, verso = verso)
}

/**
 * Un solo campo 83Kfake per filmato, titolo e scenetta di Biagio (24/12): lo stadio si carica una volta sola.
 */
@Composable
internal fun CampoIntro(r: RegiaIntro, squadre: Pair<Team, Team>, divise: Pair<Maglie.Kit, Maglie.Kit>) {
    val hud = remember { Hud3D(squadre.first, squadre.second, 0, 0, "", "", stemmi = false) }
    val fuoco = r.fuoco
    val q = if (fuoco == null) Intro83K.quadro(r.t, r.gol) else null
    if (q != null) BiagioScenetta.ora = q.biagio?.let { b -> BiagioOra(px(b.x), py(b.z), b.mossa, b.k, 0f, null, null) }
    // una sola chiamata: cosi' il motore grafico resta lo stesso dal filmato alla scenetta
    Campo3D(q?.attori?.sortedBy { it.chi }?.map { omino(it, divise.first, divise.second) } ?: emptyList(),
        if (q != null) Offset(px(q.arbitro.first), py(q.arbitro.second)) else Offset(-0.9f, 0.4f),
        if (q != null) px(q.palla[0]) else fuoco!!.x, if (q != null) py(q.palla[2]) else fuoco!!.y,
        if (q != null) ((q.palla[1] - 0.13f) / it.androcalcio.ui.components.QUOTA_MAX).coerceIn(0f, 1f) else 0f,
        Modifier.fillMaxSize(), riempi = true, hud = hud, proporzioniIss = false, sera = true, scenetta = q == null,
        tiene = if (q?.portaPalla == true) -999L else 0L, guardano = q?.guardano ?: true,
        // scenetta: telecamera bassa e vicina, a bordo campo
        cinepresa = q?.cine ?: (fuoco!!.x * 105f - 52.5f).let { x -> val z = 34f - fuoco.y * 68f; floatArrayOf(x - 0.6f, 1.45f, z + 7.8f, x, 1.05f, z, 38f) })
}

/** Fa scorrere l'intro 83Kfake con la musica del filmato; aspetta che lo stadio sia pronto. [onTitolo] quando arriva il titolo. */
@Composable
internal fun OrologioIntro(r: RegiaIntro, suoni: Boolean, titolo: Boolean, onTitolo: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val musica = remember { arrayOfNulls<MediaPlayer>(1) }
    val arrivo = androidx.compose.runtime.rememberUpdatedState(onTitolo)
    val alTitolo = androidx.compose.runtime.rememberUpdatedState(titolo)
    DisposableEffect(Unit) { onDispose { try { musica[0]?.release() } catch (_: IllegalStateException) {}; musica[0] = null } }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) { try { musica[0]?.pause() } catch (_: IllegalStateException) {} }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) { try { if (r.t > 0f && r.t < 20f) musica[0]?.start() } catch (_: IllegalStateException) {} }
    LaunchedEffect(titolo) {   // saltata dal giocatore: anche la musica va al titolo
        if (titolo && r.t < Intro83K.titolo(r.gol)) { r.t = Intro83K.titolo(r.gol); try { musica[0]?.seekTo((r.t * 1000).toInt()) } catch (_: IllegalStateException) {} }
    }
    LaunchedEffect(Unit) {
        var prima = 0L; var partita = false
        while (true) withFrameNanos { ns ->
            val dt = if (prima == 0L) 0f else (ns - prima) / 1e9f; prima = ns
            if (!BiagioScenetta.pronto) return@withFrameNanos
            if (!partita) {
                partita = true
                if (suoni) musica[0] = try { MediaPlayer.create(ctx, if (r.gol) it.androcalcio.R.raw.intro_gol_audio else it.androcalcio.R.raw.intro_fuori_audio)?.apply { if (r.t > 0f) seekTo((r.t * 1000).toInt()); start() } } catch (_: RuntimeException) { null }
            }
            if (dt < 0.5f) r.t += dt
            if (!alTitolo.value && r.t >= Intro83K.titolo(r.gol)) arrivo.value()
        }
    }
}

/** Le scritte sopra il filmato: presenta, GOOOL!, REPLAY. */
@Composable
internal fun ScritteIntro(r: RegiaIntro) {
    val s = Intro83K.quadro(r.t, r.gol).scritta ?: return
    Box(Modifier.fillMaxSize()) {
        when (s) {
            "REPLAY" -> Titolone("REPLAY", 22, Modifier.align(Alignment.TopStart).padding(18.dp))
            "MARCO JANNINO" -> Titolone(if (Lingua.inglese) "MARCO JANNINO\npresents" else "MARCO JANNINO\npresenta", 26, Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp))
            else -> Titolone(if (Lingua.inglese) Traduzioni.en(s) else s, if (s.length > 10) 26 else 52, Modifier.align(Alignment.TopCenter).padding(top = 90.dp).scale(1f + 0.04f * kotlin.math.sin(r.t * 9f)))
        }
    }
}
