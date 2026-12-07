package it.androcalcio.ui

import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Intro
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Omino3D
import java.util.Locale

/** Tempi dell'intro del rigore (fotogrammi pixel generati da strumenti/intro_ps1/rigore.py). */
private object Rig {
    const val FOTOGRAMMI = 70
    const val FPS = 8f
    const val FINE_FOTOGRAMMI = FOTOGRAMMI / FPS      // 8,75 s: la palla è in rete
    const val FLASH = FINE_FOTOGRAMMI                 // bagliore e boato; la musica parte qui
    const val TITOLO = 9.3f
    const val ANNUNCIO = 9.9f
    const val DURATA = 12.5f
    fun titolo(t: Float) = ((t - TITOLO) / 0.8f).coerceIn(0f, 1f)
    fun flash(t: Float) = if (t < FLASH) 0f else (1f - (t - FLASH) / 0.7f).coerceIn(0f, 1f)
}

private val MagliaCasa = Color(0xFF1E4FD8)
private val MagliaOspiti = Color(0xFFD62828)
private val Pelli = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B), Color(0xFFE8B98F))
private val Capelli = listOf(Color(0xFF3A2A1A), Color(0xFF111111), Color(0xFFC9A04A), Color(0xFF5A3A1A))

/**
 * Intro all'avvio (lavoro "intro"): azione in falso 3D, scritta GOL!, poi titolo ANDROCALCIO in stile anni '90
 * con l'annuncio a voce (sintesi vocale del telefono). Un tocco in qualunque punto la salta. Musica e voce solo
 * con "Suoni e musica" acceso nelle Opzioni.
 */
@Composable
fun IntroScena(onFine: () -> Unit) {
    val c = LocalContext.current
    val fine by rememberUpdatedState(onFine)
    var t by remember { mutableFloatStateOf(0f) }
    val suoni = remember { c.getSharedPreferences("androcalcio", 0).getBoolean("suoni_on", true) }

    // Musica (stessi tempi dell'azione) e voce dell'annuncio
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    // Fotogrammi pixel: decodificati tutti prima di partire (sono piccoli: 160x346)
    val fotogrammi = remember { arrayOfNulls<androidx.compose.ui.graphics.ImageBitmap>(Rig.FOTOGRAMMI) }
    var pronti by remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            for (i in 0 until Rig.FOTOGRAMMI) {
                try {
                    val id = c.resources.getIdentifier("intro_f%03d".format(i), "drawable", c.packageName)
                    if (id != 0) fotogrammi[i] = android.graphics.BitmapFactory.decodeResource(c.resources, id)?.asImageBitmap()
                } catch (_: Throwable) { }
            }
        }
        pronti = true
    }
    DisposableEffect(pronti) {
        if (!pronti) return@DisposableEffect onDispose { }
        val mp = if (suoni) try { MediaPlayer.create(c, it.androcalcio.R.raw.intro)?.apply { setVolume(0.8f, 0.8f); start() } } catch (_: RuntimeException) { null } else null
        if (suoni) tts[0] = try {
            TextToSpeech(c) { stato ->
                if (stato == TextToSpeech.SUCCESS) tts[0]?.apply { language = Locale.ITALIAN; setPitch(0.85f); setSpeechRate(0.9f) }
            }
        } catch (_: RuntimeException) { null }
        onDispose {
            try { mp?.release() } catch (_: IllegalStateException) {}
            tts[0]?.let { try { it.stop(); it.shutdown() } catch (_: RuntimeException) {} }
        }
    }

    LaunchedEffect(pronti) {
        if (!pronti) return@LaunchedEffect
        val zero = withFrameNanos { it }
        var annunciato = false
        // Dopo il titolo resta fermo su "TOCCA PER GIOCARE": si va avanti solo toccando lo schermo
        while (true) {
            withFrameNanos { ns -> t = (ns - zero) / 1e9f }
            if (!annunciato && t >= Rig.ANNUNCIO) {
                annunciato = true
                tts[0]?.speak("Androcalcio!", TextToSpeech.QUEUE_FLUSH, null, "intro")
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fine() },
        contentAlignment = Alignment.Center
    ) {
        val indice = (t * Rig.FPS).toInt().coerceIn(0, Rig.FOTOGRAMMI - 1)
        val quadro = fotogrammi[indice] ?: (indice downTo 0).firstNotNullOfOrNull { fotogrammi[it] }
        if (quadro != null) {
            androidx.compose.foundation.Image(
                quadro, null, Modifier.fillMaxSize().alpha(1f - 0.55f * Rig.titolo(t)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                filterQuality = androidx.compose.ui.graphics.FilterQuality.None
            )
        }
        // bagliore alla palla in rete
        val fl = Rig.flash(t)
        if (fl > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = fl)))
        if (t >= Rig.FLASH + 0.1f) {
            val k = ((t - Rig.FLASH) / 0.3f).coerceIn(0f, 1f)
            if (t < Rig.TITOLO + 0.2f) Titolone("GOL!", 64, Modifier.scale(2.2f - 1.2f * k).alpha(1f - Rig.titolo(t)))
        }
        if (t >= Rig.TITOLO) Titolo(t)
        Text("SALTA ▸", Modifier.align(Alignment.TopEnd).padding(14.dp), color = Color.White.copy(alpha = 0.75f),
            fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/** Titolo in stile ISS anni '90: lettere spesse e inclinate, oro→rosso con bordo blu scuro, fasce che entrano. */
@Composable
private fun Titolo(t: Float) {
    val k = Rig.titolo(t)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Fasce tricolore che scorrono dentro da sinistra
        listOf(Color(0xFF1FA84F), Color.White, Color(0xFFD62828)).forEachIndexed { i, col ->
            Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (i * 10).dp).background(col))
        }
        Titolone("ANDROCALCIO", 46, Modifier.padding(vertical = 8.dp).scale(3f - 2f * k).alpha(k))
        listOf(Color(0xFFD62828), Color.White, Color(0xFF1FA84F)).forEachIndexed { i, col ->
            Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (-i * 10).dp).background(col))
        }
        Text("by Marco Jannino", Modifier.padding(top = 10.dp).alpha(k), color = Color.White,
            fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        if (t > Rig.ANNUNCIO + 0.4f) {
            val lampeggia = ((t * 2.5f).toInt() % 2 == 0)
            Text("TOCCA PER GIOCARE", Modifier.padding(top = 18.dp).alpha(if (lampeggia) 1f else 0.25f),
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
    }
}

/** Scritta grande con bordo spesso: otto copie scure spostate sotto quella colorata. */
@Composable
internal fun Titolone(testo: String, dimensione: Int, modifier: Modifier = Modifier) {
    val base = TextStyle(fontSize = dimensione.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
        fontFamily = FontFamily.SansSerif, letterSpacing = 1.sp)
    Box(modifier.graphicsLayer { rotationZ = -4f }, contentAlignment = Alignment.Center) {
        val d = 3.dp
        listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1).forEach { (x, y) ->
            Text(testo, Modifier.offset(d * x, d * y), style = base.copy(color = Color(0xFF0A1440)))
        }
        Text(testo, style = base.copy(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFFF6F00), Color(0xFFD50000))),
            shadow = Shadow(Color.Black, Offset(6f, 8f), 2f)))
    }
}
