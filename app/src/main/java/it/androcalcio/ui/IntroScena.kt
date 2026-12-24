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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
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
    const val FOLLA = 15.5f                           // 08/12: la tribuna con le bandiere
    const val LETTERE = 18.5f                         // ANDROCALCIO a lettere di bandiere
    const val TITOLO = 22.0f                          // schermata del titolo
    const val ANNUNCIO = 22.6f
    /** Dissolvenza di una sezione che va da [a] a [b]. */
    fun sezione(t: Float, a: Float, b: Float) = minOf(((t - a + 0.4f) / 0.4f), ((b - t) / 0.4f)).coerceIn(0f, 1f)
    fun titolo(t: Float) = ((t - TITOLO) / 0.8f).coerceIn(0f, 1f)
    fun flash(t: Float) = if (t < FLASH) 0f else (1f - (t - FLASH) / 0.7f).coerceIn(0f, 1f)
}

/**
 * Due squadre a caso tra tutte quelle del gioco (assets/squadre.json), diverse a ogni avvio (Marco 07/12:
 * niente nazionali né bandiere). La prima tira il rigore.
 */
/** Due divise vere del gioco per il titolo: casa della prima squadra e, della seconda, quella tra casa e trasferta che si distingue di più. */
private fun diviseACaso(s: Pair<it.androcalcio.data.Team, it.androcalcio.data.Team>): Pair<it.androcalcio.engine.Maglie.Kit, it.androcalcio.engine.Maglie.Kit> {
    val rng = kotlin.random.Random.Default
    val m = it.androcalcio.engine.Maglie
    val a = m.genera(m.MARCHI.random(rng), s.first.colorPrimary, s.first.colorSecondary, rng)
    val b = m.genera(m.MARCHI.random(rng), s.second.colorPrimary, s.second.colorSecondary, rng)
    fun dist(x: Long, y: Long): Int = (0..2).sumOf { i -> val sh = 16 - 8 * i; Math.abs(((x shr sh) and 0xFF).toInt() - ((y shr sh) and 0xFF).toInt()) }
    return a.casa to listOf(b.casa, b.trasferta).maxByOrNull { dist(it.c1, a.casa.c1) }!!
}

private fun squadreACaso(c: android.content.Context): Pair<it.androcalcio.data.Team, it.androcalcio.data.Team> {
    fun sq(id: Long, nome: String, sigla: String, c1: Long, c2: Long) = it.androcalcio.data.Team(
        id = id, name = nome, shortName = sigla, colorPrimary = c1, colorSecondary = c2, budget = 0L, stadiumCapacity = 0, ticketPrice = 0, sponsor = "")
    val riserva = sq(-1, "Androcalcio", "AND", 0xFFD62828, 0xFFFFFFFF) to sq(-2, "Avversari", "AVV", 0xFF1E4FD8, 0xFFFFD21F)
    return runCatching {
        val arr = org.json.JSONArray(c.assets.open("squadre.json").bufferedReader().use { it.readText() })
        fun colore(h: String) = (0xFF000000L or h.removePrefix("#").toLong(16))
        val scelte = (0 until arr.length()).shuffled().take(2).map { arr.getJSONObject(it) }
        val a = scelte[0]; val b = scelte[1]
        sq(-1, a.getString("squadra"), a.optString("sigla", "A"), colore(a.getString("colore1")), colore(a.optString("colore2", "#FFFFFF"))) to
            sq(-2, b.getString("squadra"), b.optString("sigla", "B"), colore(b.getString("colore1")), colore(b.optString("colore2", "#FFFFFF")))
    }.getOrDefault(riserva)
}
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
    val squadre = remember { squadreACaso(c) }
    // 09/12: nel titolo i giocatori indossano vere divise del gioco (stile, colori, colletto), a caso a ogni avvio
    val divise = remember { diviseACaso(squadre) }
    // 08/12: a ogni avvio un'azione, una gara e un minuto diversi
    val copione = remember { Copione.values().random() }
    // 21/12: a volte il tiro va fuori (il mister scaglia la giacca a terra), di solito è gol (il marcatore corre dal mister)
    val gol = remember { Math.random() < 0.65 }
    val gara = remember { Copione.GARE.random() }
    val recupero = remember { (1..6).random() }
    val minuto = "90'+$recupero"
    val fine by rememberUpdatedState(onFine)
    // 23/12 sera: dopo il titolo (al tocco, o da sola dopo 12 secondi) una scenetta di Biagio a caso
    var scenetta by remember { androidx.compose.runtime.mutableStateOf(false) }
    var t by remember { mutableFloatStateOf(0f) }
    val suoni = remember { c.getSharedPreferences("androcalcio", 0).getBoolean("suoni_on", true) }

    // Musica (stessi tempi dell'azione) e voce dell'annuncio
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    val folla = remember { arrayOfNulls<MediaPlayer>(1) }
    // 24/12: intro nuova in video (approvata da Marco). Finito o saltato il video si va al titolo; se il telefono
    // non riesce a riprodurlo parte l'intro di prima, disegnata dal vivo
    var video by remember { androidx.compose.runtime.mutableStateOf(true) }
    val pronti = !video
    fun alTitolo() { if (video) { t = Rig.TITOLO; video = false } }
    // 24/12: stile 83Kfake (quello di partenza) = intro tutta in 83Kfake, disegnata dal vivo; retroHD = il filmato in pixel art, che resta sul suo titolo
    // Salvagente: se l'intro 83Kfake non e' arrivata in fondo (app chiusa di colpo), la volta dopo parte quella retroHD; poi si riprova
    val prefs = remember { c.getSharedPreferences("androcalcio", 0) }
    val prudente = remember { prefs.getBoolean("intro_83k_aperta", false).also { prefs.edit().putBoolean("intro_83k_aperta", StilePartita.in83K && !it).commit() } }
    fun chiusaBene() { prefs.edit().putBoolean("intro_83k_aperta", false).apply() }
    DisposableEffect(Unit) { onDispose { chiusaBene() } }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) { chiusaBene() }
    val moderno = StilePartita.in83K && !prudente
    val regia = remember { it.androcalcio.ui.components.BiagioScenetta.pronto = false; RegiaIntro(gol) }
    var titoloRetro by remember { androidx.compose.runtime.mutableStateOf(false) }
    fun allaScenetta() { if (prudente) fine() else if (!scenetta) { regia.fuoco = androidx.compose.ui.geometry.Offset(0.5f, 0.985f); scenetta = true } }
    LaunchedEffect(titoloRetro) { if (titoloRetro) { tts[0]?.speak("Androcalcio!", TextToSpeech.QUEUE_ADD, null, "intro"); kotlinx.coroutines.delay(12000); allaScenetta() } }
    DisposableEffect(Unit) {
        if (suoni) tts[0] = try {
            TextToSpeech(c) { stato ->
                if (stato == TextToSpeech.SUCCESS) tts[0]?.apply { language = if (Lingua.inglese) Locale.ENGLISH else Locale.ITALIAN; setPitch(0.85f); setSpeechRate(0.9f) }
            }
        } catch (_: RuntimeException) { null }
        onDispose { tts[0]?.let { try { it.stop(); it.shutdown() } catch (_: RuntimeException) {} } }
    }
    DisposableEffect(pronti) {
        if (!pronti) return@DisposableEffect onDispose { }
        // 08/12: sotto tutto il rumore dello stadio (mp3 di Marco, res/raw/folla_loop), il volume segue l'azione
        val mp: MediaPlayer? = if (suoni) try {
            MediaPlayer.create(c, it.androcalcio.R.raw.folla_loop)?.apply { isLooping = true; setVolume(0.35f, 0.35f); start() }
        } catch (_: RuntimeException) { null } else null
        folla[0] = mp
        onDispose {
            folla[0] = null
            try { mp?.release() } catch (_: IllegalStateException) {}
        }
    }

    // App in sottofondo: lo stadio e la voce tacciono, al ritorno riprendono
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) {
        try { folla[0]?.pause() } catch (_: IllegalStateException) {}
        try { tts[0]?.stop() } catch (_: RuntimeException) {}
    }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) {
        try { folla[0]?.start() } catch (_: IllegalStateException) {}
    }

    // Suoni dell'intro (Marco 07/12): battito del cuore, fischio, tiro, poi rete, urlo del tiratore e boato dei tifosi
    val audio = remember { if (suoni) it.androcalcio.audio.Riproduttore(c) else null }
    DisposableEffect(Unit) { onDispose { audio?.rilascia() } }
    val urla = remember { listOf("Gooool!", "Sììì! Evvai!", "Siamo campioni!", "Grandeee!", "Gol! Gol! Gol!").random() }
    val urlaEn = remember { listOf("Goooal!", "Yes! Come on!", "We are the champions!", "Get in!", "Goal! Goal! Goal!").random() }
    LaunchedEffect(pronti) {
        if (!pronti) return@LaunchedEffect
        var prima = withFrameNanos { it }
        var annunciato = false
        val scaletta = mutableListOf(0.05f to it.androcalcio.engine.Suoni.Effetto.FOLLA_TENSIONE, copione.tiro to it.androcalcio.engine.Suoni.Effetto.TIRO,
            Rig.FLASH to (if (gol) it.androcalcio.engine.Suoni.Effetto.GOL else it.androcalcio.engine.Suoni.Effetto.FOLLA_OOH),
            Rig.FLASH + 0.05f to (if (gol) it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO else it.androcalcio.engine.Suoni.Effetto.FOLLA_OOH),
            Rig.FLASH + 2.2f to (if (gol) it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO else it.androcalcio.engine.Suoni.Effetto.FISCHIO_FALLO),
            Rig.FOLLA to (if (gol) it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO else it.androcalcio.engine.Suoni.Effetto.FOLLA_APPLAUSI), Rig.FOLLA + 1.2f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO,
            Rig.LETTERE to it.androcalcio.engine.Suoni.Effetto.FISCHIO_INIZIO, Rig.TITOLO to (if (gol) it.androcalcio.engine.Suoni.Effetto.GOL else it.androcalcio.engine.Suoni.Effetto.FISCHIO_INIZIO),
            Rig.TITOLO + 0.05f to (if (gol) it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO else it.androcalcio.engine.Suoni.Effetto.FOLLA_APPLAUSI), Rig.TITOLO + 1.6f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO,
            Rig.TITOLO + 4.5f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO, Rig.TITOLO + 7.5f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO)
        when (copione) {
            Copione.RIGORE, Copione.PUNIZIONE -> scaletta += 2.5f to it.androcalcio.engine.Suoni.Effetto.FISCHIO_FALLO
            Copione.CONTROPIEDE -> { scaletta += 2.4f to it.androcalcio.engine.Suoni.Effetto.FOLLA_OOH; scaletta += 4.2f to it.androcalcio.engine.Suoni.Effetto.FOLLA_OOH }
            else -> { scaletta += 3.6f to it.androcalcio.engine.Suoni.Effetto.TOCCO; scaletta += 4.0f to it.androcalcio.engine.Suoni.Effetto.FOLLA_OOH }
        }
        // il cuore batte sempre più veloce fino al tiro (solo sui piazzati, quando lo stadio trattiene il fiato)
        var b = 0.2f; var passo = 0.95f
        while (copione.fermo && b < 4.5f) { scaletta += b to it.androcalcio.engine.Suoni.Effetto.CUORE; b += passo; passo = (passo * 0.9f).coerceAtLeast(0.5f) }
        scaletta.sortBy { it.first }
        var prossimo = 0
        var urlato = false
        // Dopo il titolo resta fermo su "TOCCA PER GIOCARE": si va avanti solo toccando lo schermo
        while (true) {
            // il tempo dell'intro non corre mentre l'app è in sottofondo (un salto lungo tra due fotogrammi si ignora)
            withFrameNanos { ns ->
                val passo = (ns - prima) / 1e9f
                prima = ns
                if (passo < 0.5f) t += passo
                if (t > Rig.TITOLO + 12f) allaScenetta()
            }
            // volume dello stadio: basso nell'attesa, al massimo al gol e sui cori del titolo
            val vol = when {
                t < Rig.FLASH -> 0.35f + 0.25f * ((t - copione.tiro) / 1.5f).coerceIn(0f, 1f)
                t < Rig.FOLLA -> 1f
                t < Rig.TITOLO -> 0.85f
                else -> 0.75f
            }
            try { folla[0]?.setVolume(vol, vol) } catch (_: IllegalStateException) {}
            while (prossimo < scaletta.size && t >= scaletta[prossimo].first) { if (t - scaletta[prossimo].first < 1f) audio?.suona(scaletta[prossimo].second); prossimo++ }   // dopo il video i suoni gia' passati non si sentono
            if (!urlato && gol && t >= Rig.FLASH + 0.3f && t < Rig.TITOLO) {   // esultanza a voce del tiratore (a caso)
                urlato = true
                tts[0]?.speak(if (Lingua.inglese) urlaEn else urla, TextToSpeech.QUEUE_FLUSH, null, "urlo")
            }
            if (!annunciato && t >= Rig.ANNUNCIO) {
                annunciato = true
                tts[0]?.speak("Androcalcio!", TextToSpeech.QUEUE_ADD, null, "intro")
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (t >= Rig.TITOLO && !scenetta) allaScenetta() else fine() },
        contentAlignment = Alignment.Center
    ) {
        if (moderno) {
            CampoIntro(regia, squadre, divise)
            OrologioIntro(regia, suoni, titolo = !video) { alTitolo() }
        }
        if (scenetta) {
            ScenettaBiagio(squadre, onLeccata = { tts[0]?.speak("Sluuurp!", TextToSpeech.QUEUE_FLUSH, null, "slurp") }, onFuoco = if (moderno) { o -> regia.fuoco = o } else null) { fine() }
            return@Box
        }
        if (video) {
            if (moderno) {
                if (!it.androcalcio.ui.components.BiagioScenetta.pronto) Box(Modifier.fillMaxSize().background(Color(0xFF0A1020)), contentAlignment = Alignment.Center) { Titolone("MARCO JANNINO", 26) }
                else ScritteIntro(regia)
            } else VideoIntro(titoloRetro, if (gol) it.androcalcio.R.raw.intro_gol else it.androcalcio.R.raw.intro_fuori, suoni, onFine = { titoloRetro = true }, onErrore = { video = false })
            // un tocco in qualunque punto salta al titolo
            Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (moderno) alTitolo() else if (titoloRetro) allaScenetta() else titoloRetro = true })
            if (titoloRetro && !moderno) { PiedeTitolo(1f, true, Modifier.align(Alignment.BottomCenter)); return@Box }
            Text("SALTA ▸", Modifier.align(Alignment.TopEnd).padding(14.dp), color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            return@Box
        }
        // Scossa della telecamera al gol
        val scossa = ((0.6f - (t - Rig.FLASH)) / 0.6f).coerceIn(0f, 1f) * (if (t >= Rig.FLASH && gol) 1f else 0f)
        val vScena = Rig.sezione(t, 0f, Rig.FOLLA + 0.3f)
        if (vScena > 0f) ScenaAzione3D(t, squadre, divise, copione, minuto, gol, Modifier.fillMaxSize().alpha(vScena).graphicsLayer {
            translationX = scossa * 22f * kotlin.math.sin(t * 90f); translationY = scossa * 16f * kotlin.math.cos(t * 77f)
        })
        // 08/12 (foto di Marco): tribuna con le bandiere, poi il nome a lettere di bandiere, poi il titolo
        val vFolla = Rig.sezione(t, Rig.FOLLA, Rig.LETTERE + 0.3f)
        if (vFolla > 0f) Tribuna(t - Rig.FOLLA, Color(squadre.first.colorPrimary), Color(squadre.first.colorSecondary), Modifier.fillMaxSize().alpha(vFolla)
            .graphicsLayer { val z = 1f + 0.12f * ((t - Rig.FOLLA) / 3f).coerceIn(0f, 1f); scaleX = z; scaleY = z })
        val vLettere = Rig.sezione(t, Rig.LETTERE, Rig.TITOLO + 0.3f)
        if (vLettere > 0f && !moderno) LettereBandiere(t - Rig.LETTERE, Modifier.fillMaxSize().alpha(vLettere))
        if (t >= Rig.TITOLO - 0.3f && !moderno) SfondoTitolo(t - Rig.TITOLO, divise.first, divise.second,
            Modifier.fillMaxSize().alpha(((t - Rig.TITOLO + 0.3f) / 0.5f).coerceIn(0f, 1f)))
        // 21/12: a bordo campo il mister (esultanza comica o giacca scagliata a terra)
        val vMister = Rig.sezione(t, Rig.FLASH + 2.0f, Rig.FOLLA + 0.3f)
        if (vMister > 0f) ScenaAllenatore(t - Rig.FLASH - 2.0f, gol, Color(divise.first.c1), Color(divise.first.c2), Modifier.fillMaxSize().alpha(vMister))
        EffettiIntro(t, copione, "$gara · $minuto · 0-0", gol)
        // bagliore alla palla in rete
        val fl = if (gol) Rig.flash(t) else 0f
        if (fl > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = fl)))
        if (t >= Rig.FLASH + 0.1f) {
            val k = ((t - Rig.FLASH) / 0.3f).coerceIn(0f, 1f)
            if (t < Rig.FLASH + 2f) Titolone(if (gol) "GOL!" else "FUORI!", 64, Modifier.scale(2.2f - 1.2f * k).alpha(((Rig.FLASH + 3f - t) / 0.5f).coerceIn(0f, 1f)))
        }
        if (t >= Rig.TITOLO) Titolo(t, moderno)
        Text("SALTA ▸", Modifier.align(Alignment.TopEnd).padding(14.dp), color = Color.White.copy(alpha = 0.75f),
            fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/** Il filmato dell'intro (res/raw, 640x360): sta al centro, con la sua musica; senza "Suoni e musica" è muto e non ferma la musica del telefono. */
@Composable
private fun VideoIntro(alTitolo: Boolean, res: Int, suoni: Boolean, onFine: () -> Unit, onErrore: () -> Unit) {
    val fine by rememberUpdatedState(onFine)
    val errore by rememberUpdatedState(onErrore)
    val vista = remember { arrayOfNulls<android.widget.VideoView>(1) }
    androidx.compose.ui.viewinterop.AndroidView(factory = { ctx ->
        android.widget.VideoView(ctx).apply {
            if (!suoni) setAudioFocusRequest(android.media.AudioManager.AUDIOFOCUS_NONE)
            setOnPreparedListener { mp -> if (!suoni) mp.setVolume(0f, 0f) }
            setOnCompletionListener { fine() }
            setOnErrorListener { _, _, _ -> errore(); true }
            setVideoURI(android.net.Uri.parse("android.resource://${ctx.packageName}/$res"))
            start()
            vista[0] = this
        }
    }, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
    LaunchedEffect(alTitolo) { if (alTitolo) vista[0]?.let { v -> if (v.isPlaying && v.currentPosition < 17_500) v.seekTo(17_500) } }   // saltato: si va al titolo del filmato, che resta fermo alla fine
    DisposableEffect(Unit) { onDispose { vista[0]?.stopPlayback() } }
}

/** Titolo in stile ISS anni '90: lettere spesse e inclinate, oro→rosso con bordo blu scuro, fasce che entrano. */
@Composable
private fun Titolo(t: Float, moderno: Boolean = false) {
    val k = Rig.titolo(t)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().align(Alignment.Center).offset(y = (-70).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Fasce tricolore che scorrono dentro da sinistra
            listOf(Color(0xFF1FA84F), Color.White, Color(0xFFD62828)).forEachIndexed { i, col ->
                Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (i * 10).dp).background(col))
            }
            TitoloPixel(t, Modifier.fillMaxWidth(0.94f).padding(vertical = 8.dp).scale(3f - 2f * k).alpha(k))
            listOf(Color(0xFFD62828), Color.White, Color(0xFF1FA84F)).forEachIndexed { i, col ->
                Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (-i * 10).dp).background(col))
            }
            Text("by Marco & Biagio", Modifier.padding(top = 10.dp).alpha(k), color = if (moderno) Color.White else Color(0xFF0A1440),
                fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
        PiedeTitolo(k, t > Rig.ANNUNCIO + 0.4f, Modifier.align(Alignment.BottomCenter), lampeggia = (t * 2.5f).toInt() % 2 == 0)
    }
}

/** Firma e invito a toccare, in fondo alla schermata del titolo (nei due stili). */
@Composable
private fun PiedeTitolo(k: Float, invito: Boolean, modifier: Modifier, lampeggia: Boolean = true) {
    Column(modifier.fillMaxWidth().padding(bottom = 48.dp).alpha(k), horizontalAlignment = Alignment.CenterHorizontally) {
        Copyright("© 2026 MARCO JANNINO")
        Copyright("ALL RIGHTS RESERVED")
        if (invito) Text("TOCCA PER GIOCARE", Modifier.padding(top = 18.dp).alpha(if (lampeggia) 1f else 0.25f),
            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
}

/** Scritta gialla a quadretti con bordo scuro, come i crediti dei giochi anni '90. */
@Composable
private fun Copyright(testo: String) {
    val st = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
    Box(contentAlignment = Alignment.Center) {
        listOf(-1 to -1, 1 to -1, -1 to 1, 1 to 1, 0 to 2).forEach { (x, y) ->
            androidx.compose.material3.Text(testo, Modifier.offset((1.5f * x).dp, (1.5f * y).dp), style = st.copy(color = Color(0xFF5A2A00)))
        }
        androidx.compose.material3.Text(testo, style = st.copy(brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300)))))
    }
}

/** Disegna la bandiera [n] nel rettangolo, con [modo] (SrcIn = solo dentro la lettera già disegnata). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.bandiera(n: Int, x: Float, y: Float, w: Float, h: Float,
                                                                       modo: androidx.compose.ui.graphics.BlendMode) {
    fun r(c: Color, x0: Float, y0: Float, x1: Float, y1: Float) =
        drawRect(c, Offset(x + w * x0, y + h * y0), Size(w * (x1 - x0), h * (y1 - y0)), blendMode = modo)
    fun verticali(c: List<Color>) = c.forEachIndexed { i, col -> r(col, i / c.size.toFloat(), 0f, (i + 1) / c.size.toFloat(), 1f) }
    fun orizzontali(c: List<Color>) = c.forEachIndexed { i, col -> r(col, 0f, i / c.size.toFloat(), 1f, (i + 1) / c.size.toFloat()) }
    val rosso = Color(0xFFE53935); val bianco = Color.White; val blu = Color(0xFF1E5BFF); val verde = Color(0xFF1B7F3A)
    val giallo = Color(0xFFFFCC00); val celeste = Color(0xFF6CB4EE)
    when (n % 12) {
        0 -> verticali(listOf(verde, bianco, rosso))                                   // Italia
        1 -> verticali(listOf(blu, bianco, rosso))                                     // Francia
        2 -> orizzontali(listOf(Color(0xFF111111), rosso, giallo))                     // Germania
        3 -> orizzontali(listOf(rosso, giallo, giallo, rosso))                         // Spagna
        4 -> orizzontali(listOf(celeste, bianco, celeste))                             // Argentina
        5 -> {                                                                 // Brasile
            r(verde, 0f, 0f, 1f, 1f)
            drawPath(androidx.compose.ui.graphics.Path().apply {
                moveTo(x + w * 0.5f, y + h * 0.1f); lineTo(x + w * 0.92f, y + h * 0.5f)
                lineTo(x + w * 0.5f, y + h * 0.9f); lineTo(x + w * 0.08f, y + h * 0.5f); close()
            }, giallo, blendMode = modo)
            drawCircle(Color(0xFF0D2F8A), minOf(w, h) * 0.22f, Offset(x + w / 2, y + h / 2), blendMode = modo)
        }
        6 -> orizzontali(listOf(rosso, bianco, blu))                                   // Olanda
        7 -> { r(blu, 0f, 0f, 1f, 1f); r(giallo, 0.3f, 0f, 0.42f, 1f); r(giallo, 0f, 0.42f, 1f, 0.58f) }   // Svezia
        8 -> { r(bianco, 0f, 0f, 1f, 1f); drawCircle(rosso, minOf(w, h) * 0.28f, Offset(x + w / 2, y + h / 2), blendMode = modo) }   // Giappone
        9 -> { r(bianco, 0f, 0f, 1f, 1f); r(rosso, 0.43f, 0f, 0.57f, 1f); r(rosso, 0f, 0.4f, 1f, 0.6f) }   // Inghilterra
        10 -> { for (i in 0 until 7) r(if (i % 2 == 0) rosso else bianco, 0f, i / 7f, 1f, (i + 1) / 7f)   // USA
                r(Color(0xFF1A3A8F), 0f, 0f, 0.45f, 4f / 7f)
                for (i in 0 until 4) for (j in 0 until 3) drawCircle(bianco, w * 0.022f, Offset(x + w * (0.07f + i * 0.1f), y + h * (0.1f + j * 0.15f)), blendMode = modo) }
        else -> { r(rosso, 0f, 0f, 0.27f, 1f); r(bianco, 0.27f, 0f, 0.73f, 1f); r(rosso, 0.73f, 0f, 1f, 1f)   // Canada
                 drawCircle(rosso, minOf(w, h) * 0.17f, Offset(x + w / 2, y + h / 2), blendMode = modo) }
    }
}

/** Tribuna piena sotto la copertura, con bandiere e sciarpe dei colori della squadra che sventolano (foto di Marco 08/12). */
@Composable
private fun Tribuna(t: Float, c1: Color, c2: Color, modifier: Modifier = Modifier) {
    val celle = remember { val r = java.util.Random(23); IntArray(60 * 110) { r.nextInt(100) } }
    val bandiere = remember { val r = java.util.Random(5); List(14) { floatArrayOf(r.nextFloat(), 0.33f + r.nextFloat() * 0.5f, r.nextFloat() * 6f, r.nextInt(2).toFloat(), 0.6f + r.nextFloat() * 0.6f) } }
    val pelli = listOf(Color(0xFFE0A57A), Color(0xFFB9784F), Color(0xFF8A5638), Color(0xFFF2C39A))
    val maglie = listOf(Color(0xFF2B4FA8), Color(0xFF6F8FD8), Color(0xFFE8EEF8), c1, c2, Color(0xFF3A2A22))
    Canvas(modifier.background(Color.Black)) {
        val w = size.width; val h = size.height
        val tetto = h * 0.26f; val pubblicita = h * 0.88f
        // Copertura: travi e fari
        drawRect(Brush.verticalGradient(listOf(Color(0xFF123238), Color(0xFF2E6E78)), 0f, tetto), Offset.Zero, Size(w, tetto))
        for (i in -6..12) drawLine(Color(0xFF9FD8E0).copy(alpha = 0.35f), Offset(w * i / 6f, 0f), Offset(w * (i + 3) / 6f, tetto * 0.8f), 3f)
        for (i in -6..12) drawLine(Color(0xFF9FD8E0).copy(alpha = 0.35f), Offset(w * i / 6f, 0f), Offset(w * (i - 3) / 6f, tetto * 0.8f), 3f)
        drawRect(Color(0xFFDDF6FA), Offset(0f, tetto * 0.8f), Size(w, tetto * 0.12f))
        for (i in 0 until 4) {
            val c = Offset(w * (0.14f + i * 0.24f), tetto * 0.65f)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF7FC8D4).copy(alpha = 0f)), c, w * 0.09f), w * 0.09f, c)
        }
        // Pubblico: quadretti di volti e maglie che saltano a onde
        val lato = w / 40f
        val righe = ((pubblicita - tetto * 0.92f) / lato).toInt() + 1
        val scorre = t * 1.6f                                  // panoramica lenta verso sinistra (colonne al secondo)
        val primaCol = scorre.toInt(); val resto = (scorre - primaCol) * lato
        for (rr in 0 until righe) for (k in 0 until 41) {
            val cc = k
            val v = celle[(rr * 60 + (k + primaCol) % 60) % celle.size]
            val salto = (kotlin.math.sin(t * 7f + cc * 0.35f + rr * 0.9f)).coerceAtLeast(0f) * lato * 0.35f * (if ((rr + cc / 6) % 3 == 0) 1f else 0.3f)
            val y0 = tetto * 0.92f + rr * lato - salto
            val x0 = cc * lato - resto
            drawRect(maglie[v % maglie.size], Offset(x0, y0 + lato * 0.45f), Size(lato, lato * 0.6f))
            drawRect(pelli[v % pelli.size], Offset(x0 + lato * 0.2f, y0), Size(lato * 0.6f, lato * 0.5f))
        }
        // Bandiere e sciarpe che sventolano
        bandiere.forEach { b ->
            val px = (((b[0] - t * 0.04f) % 1.2f + 1.2f) % 1.2f - 0.1f) * w; val py = b[1] * h; val lw = w * 0.16f * b[4]; val lh = lw * 0.5f
            val sciarpa = b[3] > 0.5f
            val strisce = 12
            for (k in 0 until strisce) {
                val f = k / strisce.toFloat()
                val onda = kotlin.math.sin(t * 6f + b[2] + f * 5f) * lh * 0.22f * f
                val col = if (sciarpa) (if (k % 3 == 0) c2 else c1) else (if (f < 0.5f) c1 else c2)
                drawRect(col, Offset(px + f * lw, py + onda), Size(lw / strisce + 1f, if (sciarpa) lh * 0.35f else lh))
            }
            if (!sciarpa) drawLine(Color(0xFFCCCCCC), Offset(px, py - lh * 0.2f), Offset(px - lw * 0.15f, py + lh * 1.6f), 4f)
        }
        // Cartelloni a bordo campo
        drawRect(Color(0xFFC9C6E6), Offset(0f, pubblicita), Size(w, h - pubblicita))
        for (i in 0 until 5) drawRect(Color(0xFF3A3850), Offset(w * (0.02f + i * 0.2f), pubblicita + h * 0.012f), Size(w * 0.16f, h * 0.03f))
    }
}

/** ANDROCALCIO a lettere piene di bandiere che cambiano (foto "SOCCER" di Marco 08/12). */
@Composable
private fun LettereBandiere(t: Float, modifier: Modifier = Modifier) {
    val st = TextStyle(fontSize = 72.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color.White)
    val caso = remember { val r = java.util.Random(); List(11) { floatArrayOf(r.nextFloat() * 6.28f, r.nextFloat() * 2f - 1f, r.nextInt(12).toFloat()) } }
    Box(modifier.background(Color.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var n = 0
            listOf("ANDRO", "CALCIO").forEach { parola ->
                androidx.compose.foundation.layout.Row {
                    parola.forEach { lettera ->
                        val i = n++
                        val k = ((t - 0.2f - i * 0.16f) / 0.35f).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }
                        val giro = (t / 0.55f).toInt() + caso[i][2].toInt()
                        val ondeggia = if (k >= 1f) kotlin.math.sin(t * 5f + i * 0.7f) * 6f else 0f
                        Box(Modifier.alpha(k)
                            .graphicsLayer {
                                val via = (1f - k) * 900f
                                translationX = kotlin.math.cos(caso[i][0]) * via; translationY = kotlin.math.sin(caso[i][0]) * via + ondeggia
                                rotationZ = (1f - k) * 360f * caso[i][1]; scaleX = 0.4f + 0.6f * k; scaleY = scaleX
                            }
                            .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                val m = androidx.compose.ui.graphics.BlendMode.SrcIn
                                bandiera(i * 5 + giro * 7, 0f, 0f, size.width, size.height / 2f, m)
                                bandiera(i * 3 + giro * 5 + 4, 0f, size.height / 2f, size.width, size.height / 2f, m)
                            }) {
                            androidx.compose.material3.Text(lettera.toString(), style = st)
                        }
                    }
                }
            }
        }
    }
}

/** Sfondo della schermata del titolo: cielo chiaro, prato, pennellata rossa e un dribbling (uno prova a scartare l'altro). */
@Composable
private fun SfondoTitolo(t: Float, kitA: it.androcalcio.engine.Maglie.Kit, kitB: it.androcalcio.engine.Maglie.Kit, modifier: Modifier = Modifier) {
    val ctxB = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { it.androcalcio.ui.components.BiagioFigure.carica(ctxB) } }
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val orizzonte = h * 0.5f
        drawRect(Brush.verticalGradient(listOf(Color(0xFFE6E6EA), Color(0xFFD5D5DC)), 0f, orizzonte), Offset.Zero, Size(w, orizzonte))
        drawRect(Brush.verticalGradient(listOf(Color(0xFF7FA35A), Color(0xFF4F7A33)), orizzonte, h), Offset(0f, orizzonte), Size(w, h - orizzonte))
        for (i in 0 until 8) drawRect(Color.Black.copy(alpha = 0.05f), Offset(0f, orizzonte + (h - orizzonte) * i / 8f), Size(w, (h - orizzonte) / 16f))
        // Pennellata rossa e arancio dietro il nome
        val cy = h * 0.5f - 70.dp.toPx()
        val k = (t / 0.6f).coerceIn(0f, 1f)
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.04f, cy + h * 0.05f)
            for (i in 0..10) lineTo(w * (0.04f + 0.92f * k * i / 10f), cy - h * 0.06f + (if (i % 2 == 0) 0f else h * 0.015f))
            for (i in 10 downTo 0) lineTo(w * (0.04f + 0.92f * k * i / 10f) + (if (i % 2 == 0) w * 0.03f else 0f), cy + h * 0.07f)
            close()
        }
        drawPath(p, Brush.horizontalGradient(listOf(Color(0xFFD50000), Color(0xFFFF6F00), Color(0xFFFFB300).copy(alpha = 0.6f))))
        // Dribbling (Marco 08/12): un giocatore prova a scartare l'altro con una finta, il difensore lo segue e tenta l'intervento
        val base = h * 0.7f; val u = w * 0.03f
        val T = 3.2f; val fz = (t % T) / T
        fun liscio(x: Float) = x.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
        val ax = w * (0.26f + 0.50f * liscio(fz / 0.9f))                       // l'attaccante avanza da sinistra a destra
        val finta = kotlin.math.sin(fz * 6.2832f * 2.5f) * (1f - liscio((fz - 0.55f) / 0.3f))   // finta a destra e a sinistra, poi scatto
        val ay = base + finta * u * 1.4f
        val dx = w * 0.54f - liscio((fz - 0.35f) / 0.4f) * w * 0.03f + (if (fz > 0.6f) liscio((fz - 0.6f) / 0.3f) * w * 0.05f else 0f)
        val dy = base + finta * u * 1.0f * (1f - liscio((fz - 0.6f) / 0.2f)) - (if (fz > 0.6f) liscio((fz - 0.6f) / 0.2f) * u * 0.8f else 0f)
        val passo = t * 9f
        fun omino(x: Float, y: Float, kit: it.androcalcio.engine.Maglie.Kit, verso: Float, intervento: Float) {
            val pelle = Color(0xFFE6B48A)
            val salto = kotlin.math.abs(kotlin.math.sin(passo + x * 0.01f)) * u * 0.35f
            val yy = y - salto
            val inclina = verso * (0.25f * u + intervento * u * 1.2f)
            val sw = kotlin.math.sin(passo + x * 0.01f) * u * 0.7f
            drawOval(Color(0xFF2E4A1E), Offset(x - u * 1.3f, y + u * 3.3f), Size(u * 2.6f, u * 0.7f))
            // gambe: coscia nuda e calzettone del colore della maglia, scarpini neri
            fun gamba(x0: Float, x1: Float) {
                val xm = x0 + (x1 - x0) * 0.45f
                drawLine(pelle, Offset(x0, yy + u * 1.7f), Offset(xm, yy + u * 2.5f), u * 0.5f)
                drawLine(Color(kit.c1), Offset(xm, yy + u * 2.5f), Offset(x1, yy + u * 3.4f), u * 0.5f)
                drawLine(Color(0xFF111111), Offset(x1, yy + u * 3.3f), Offset(x1 + u * 0.3f, yy + u * 3.5f), u * 0.5f)
            }
            gamba(x - u * 0.4f, x - u * 0.6f + sw + inclina)
            gamba(x + u * 0.4f, x + u * 0.7f - sw + inclina + verso * intervento * u * 1.4f)
            drawRect(Color(kit.c3), Offset(x - u * 0.95f, yy + u * 1.0f), Size(u * 1.9f, u * 0.9f))
            drawLine(pelle, Offset(x - u * 1.3f, yy - u * 0.3f), Offset(x - u * 1.6f - sw * 0.5f, yy + u * 0.6f), u * 0.4f)
            drawLine(pelle, Offset(x + u * 1.3f, yy - u * 0.3f), Offset(x + u * 1.6f + sw * 0.5f, yy + u * 0.6f), u * 0.4f)
            // la maglia vera del gioco: stile, colori, colletto e bordino
            translate(x - u * 1.6f + inclina * 0.4f, yy - u * 1.0f) { disegnaMagliaKit(kit, u * 3.2f, u * 2.4f) }
            drawCircle(pelle, u * 0.7f, Offset(x + inclina * 0.5f, yy - u * 1.6f))
            drawArc(Color(0xFF3A2A1A), 180f, 180f, true, Offset(x - u * 0.7f + inclina * 0.5f, yy - u * 2.3f), Size(u * 1.4f, u * 1.4f))
        }
        val tackle = liscio((fz - 0.45f) / 0.15f) * (1f - liscio((fz - 0.75f) / 0.2f))
        omino(dx, dy, kitB, -1f, tackle)
        omino(ax, ay, kitA, 1f, 0f)
        // Pallone incollato al piede dell'attaccante, che lo sposta a ogni finta
        val bx = ax + u * 1.6f + finta * u * 0.6f
        val by = ay + u * 3.1f - kotlin.math.abs(kotlin.math.sin(passo * 1.3f)) * u * 0.25f
        drawOval(Color(0x55000000), Offset(bx - u * 0.5f, by + u * 0.35f), Size(u * 1.0f, u * 0.3f))
        drawCircle(Color.White, u * 0.5f, Offset(bx, by)); drawCircle(Color(0xFF222222), u * 0.18f, Offset(bx, by))
        with(it.androcalcio.ui.components.BiagioTitolo) { biagioNelTitolo(t, u, base + u * 6.2f) }   // Biagio (23/12)
    }
}

/**
 * Titolo originale ANDROCALCIO (lavoro 98): lettere a quadretti come le scritte del campo, in rilievo,
 * da giallo a rosso con bordo blu scuro, inclinate in avanti; la "O" di ANDRO è un pallone. Un riflesso le attraversa.
 * Nessuna grafica di altri giochi: tutto disegnato qui.
 */
@Composable
private fun TitoloPixel(t: Float, modifier: Modifier = Modifier) {
    val testo = "ANDROCALCIO"
    val colonne = testo.length * 6 - 1
    val pallone = listOf(".###.", "#####", "#x#x#", "##x##", "#x#x#", "#####", ".###.")
    val inclina = 0.45f            // spostamento a destra per riga (in quadretti), dal basso verso l'alto
    val rilievo = 2                // profondità in quadretti
    val largTot = colonne + 7 * inclina + rilievo + 2f
    val altTot = 7f + rilievo + 2f
    androidx.compose.foundation.Canvas(modifier.then(Modifier.aspectRatio(largTot / altTot))) {
        val px = size.width / largTot
        val riflesso = ((t * 0.45f) % 1.6f) * colonne - colonne * 0.2f     // colonna del riflesso che scorre
        fun pos(n: Int, c: Int, r: Int) = Offset((1f + n * 6 + c + (6 - r) * inclina) * px, (1f + r) * px)
        val gradiente = listOf(Color(0xFFFFF59D), Color(0xFFFFE04A), Color(0xFFFFB300), Color(0xFFFF8F00),
            Color(0xFFFF6A00), Color(0xFFE53A12), Color(0xFFC81E12))
        fun ogniQuadretto(fa: (n: Int, c: Int, r: Int, ch: Char) -> Unit) {
            testo.forEachIndexed { n, lettera ->
                val g = if (n == 4) pallone else it.androcalcio.ui.components.PixelFont.glifo(lettera)
                for (r in 0 until 7) for (c in 0 until 5) { val ch = g[r][c]; if (ch != '.') fa(n, c, r, ch) }
            }
        }
        // 1) rilievo scuro verso il basso a destra
        for (d in rilievo downTo 1) ogniQuadretto { n, c, r, _ ->
            val p = pos(n, c, r); drawRect(if (d == rilievo) Color(0xFF0A1440) else Color(0xFF7A1208), Offset(p.x + d * px * 0.5f, p.y + d * px * 0.7f), Size(px + 0.6f, px + 0.6f))
        }
        // 2) bordo blu scuro intorno
        ogniQuadretto { n, c, r, _ ->
            val p = pos(n, c, r); drawRect(Color(0xFF0A1440), Offset(p.x - px * 0.35f, p.y - px * 0.35f), Size(px * 1.7f, px * 1.7f))
        }
        // 3) quadretti colorati con luce in alto
        ogniQuadretto { n, c, r, ch ->
            val p = pos(n, c, r)
            val col = when {
                n == 4 && ch == 'x' -> Color(0xFF111111)
                n == 4 -> Color.White
                else -> gradiente[r]
            }
            drawRect(col, p, Size(px + 0.6f, px + 0.6f))
            if (n != 4) drawRect(Color.White.copy(alpha = 0.35f), p, Size(px + 0.6f, px * 0.25f))
            val colonna = n * 6 + c
            val luce = (1f - kotlin.math.abs(colonna + (6 - r) * 0.5f - riflesso) / 2.5f).coerceIn(0f, 1f)
            if (luce > 0f) drawRect(Color.White.copy(alpha = 0.7f * luce), p, Size(px + 0.6f, px + 0.6f))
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


/** Azione dell'intro, scelta a caso a ogni avvio (Marco 08/12: "dinamica", più azioni di gioco). */
internal enum class Copione(val tiro: Float, val scritta: String, val daScritta: Float, val fermo: Boolean) {
    RIGORE(4.4f, "RIGORE!", 2.5f, true),
    PUNIZIONE(4.4f, "PUNIZIONE!", 2.5f, true),
    CONTROPIEDE(5.6f, "CONTROPIEDE!", 0.5f, false),
    CROSS_TESTA(5.6f, "CROSS!", 3.4f, false),
    ROVESCIATA(5.6f, "CROSS!", 3.4f, false);
    /** Cosa c'è scritto in alto all'inizio (gara e minuto, a caso). */
    companion object { val GARE = listOf("FINALE", "SEMIFINALE", "DERBY", "SPAREGGIO") }
}

/**
 * Intro in 3D dal vivo: un'azione decisiva all'ultimo minuto, diversa a ogni avvio (rigore, punizione, contropiede
 * con dribbling, cross e testa, rovesciata). La palla entra sempre in rete a Rig.FLASH (audio a tempo), con il
 * rallentatore dal tiro in poi; poi la festa più lenta (Marco 08/12) e la telecamera che segue la palla.
 */
@Composable
private fun ScenaAzione3D(t: Float, squadre: Pair<it.androcalcio.data.Team, it.androcalcio.data.Team>,
                          divise: Pair<it.androcalcio.engine.Maglie.Kit, it.androcalcio.engine.Maglie.Kit>, cop: Copione, minuto: String,
                          gol: Boolean = true, modifier: Modifier = Modifier) {
    val (squadraA, squadraB) = squadre
    val esultanza = remember { it.androcalcio.engine.Esultanza.Tipo.values().random() }
    val versoBandierina = remember { if (Math.random() < 0.5) 0.1f else 0.9f }
    val festa0 = t - Rig.FLASH
    val hud = remember(festa0 >= 0f) {
        it.androcalcio.ui.components.Hud3D(squadraA, squadraB, if (festa0 >= 0f && gol) 1 else 0, 0, minuto, "", stemmi = true, scala = 1f)   // a metà nel campo (lavoro 98), come in partita
    }
    // 09/12: le stesse divise del gioco del titolo (casa per chi segna, la più diversa per gli avversari)
    val rosso = Color(divise.first.c1); val giallo = Color(0xFFFFD21F)
    val blu = Color(divise.second.c1)
    val FERMA = it.androcalcio.engine.Esultanza.Pose.FERMA
    fun kitDi(m: Color) = when (m) { rosso -> divise.first; blu -> divise.second; else -> null }
    fun o(x: Float, y: Float, m: Color, n: Int, casa: Boolean, portiere: Boolean = false, forza: it.androcalcio.engine.Animazioni.Gesto? = null,
          forzaT: Float = 0f, lato: Float = 1f, id: Long = 0L, pose: it.androcalcio.engine.Esultanza.Pose = FERMA) =
        Omino3D(x, y, m, kitDi(m)?.let { k -> Color(k.c3) } ?: Color.White, kitDi(m)?.let { k -> Color(k.c3) } ?: Color(0xFF1A1A1A),
            Pelli[n % Pelli.size], Capelli[n % Capelli.size], kit = if (portiere) null else kitDi(m),
            casa = casa, id = id, ruolo = if (portiere) "P" else "", num = n, guanti = if (portiere) Color(0xFFFF7A00) else Color.White,
            forza = forza, forzaT = forzaT, forzaLato = lato, forzaEsito = 0, pose = pose)
    fun lungo(a: Float, b: Float, k: Float) = a + (b - a) * k.coerceIn(0f, 1f)
    fun liscio(k: Float) = k.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
    fun tra(a: Offset, b: Offset, k: Float) = Offset(lungo(a.x, b.x, k), lungo(a.y, b.y, k))
    val ts = cop.tiro
    val dopoTiro = t - ts
    val festa = if (gol) t - Rig.FLASH else -1f   // tiro fuori: niente festa, restano tutti fermi
    val kb = (dopoTiro / (Rig.FLASH - ts)).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }   // parte veloce, poi rallenta

    // --- Tiratore prima del tiro, punto di battuta e bersaglio ---
    val tiratore: Offset; val battuta: Offset; val q0: Float; var bersaglio: Offset; val qt: Float
    var gestoTiro = it.androcalcio.engine.Animazioni.Gesto.CALCIO
    var pallaPrima: Triple<Float, Float, Float>
    when (cop) {
        Copione.RIGORE, Copione.PUNIZIONE -> {
            val pun = cop == Copione.PUNIZIONE
            battuta = if (pun) Offset(0.80f, 0.40f) else Offset(0.895f, 0.5f)
            val dietro = Offset(battuta.x - 0.035f, battuta.y + 0.03f)
            val kRun = liscio((t - 2.5f) / 1.9f)
            tiratore = when {
                t < 1.2f -> Offset(battuta.x - 0.003f, battuta.y)
                t < 2.5f -> tra(Offset(battuta.x - 0.003f, battuta.y), dietro, liscio((t - 1.2f) / 1.0f))
                else -> tra(dietro, Offset(battuta.x - 0.007f, battuta.y + 0.005f), kRun)
            }
            pallaPrima = Triple(battuta.x, battuta.y, 0f)
            q0 = 0f
            bersaglio = Offset(1f, if (pun) 0.54f else 0.535f); qt = if (pun) 0.36f else 0.2f
        }
        Copione.CONTROPIEDE -> {
            // corsa palla al piede da centrocampo, due dribbling (finte a destra e sinistra), tiro dal limite
            val k = liscio(t / ts)
            val finta = 0.03f * kotlin.math.sin(((t - 2.2f) / 0.6f).coerceIn(0f, 1f) * 3.14f) - 0.035f * kotlin.math.sin(((t - 4.0f) / 0.6f).coerceIn(0f, 1f) * 3.14f)
            tiratore = Offset(lungo(0.56f, 0.858f, k), lungo(0.32f, 0.46f, k) + finta)
            val tocco = 0.006f + 0.004f * kotlin.math.abs(kotlin.math.sin(t * 4.2f))
            pallaPrima = Triple(tiratore.x + tocco, tiratore.y + 0.004f, 0f)
            battuta = Offset(0.866f, 0.465f); q0 = 0f
            bersaglio = Offset(1f, 0.54f); qt = 0.33f
        }
        Copione.CROSS_TESTA, Copione.ROVESCIATA -> {
            val rov = cop == Copione.ROVESCIATA
            // l'ala corre sulla fascia e crossa a 3,6 s; il centravanti attacca il primo palo e colpisce a ts
            val kAla = liscio(t / 3.6f)
            val ala = Offset(lungo(0.70f, 0.94f, kAla), 0.1f)
            val kc = ((t - 3.6f) / (ts - 3.6f)).coerceIn(0f, 1f)
            pallaPrima = if (t < 3.6f) Triple(ala.x + 0.007f, ala.y + 0.004f, 0f)
                else Triple(lungo(0.947f, 0.915f, kc), lungo(0.104f, 0.5f, kc), (if (rov) 0.3f else 0.38f) * kc + 0.9f * kotlin.math.sin(3.14f * kc) * 0.5f)
            tiratore = tra(Offset(0.83f, 0.66f), Offset(0.912f, 0.505f), liscio((t - 2.4f) / (ts - 2.4f)))
            battuta = Offset(0.915f, 0.5f); q0 = if (rov) 0.3f else 0.38f
            bersaglio = Offset(1f, 0.54f); qt = if (rov) 0.3f else 0.2f
            gestoTiro = if (rov) it.androcalcio.engine.Animazioni.Gesto.ROVESCIATA else it.androcalcio.engine.Animazioni.Gesto.TESTA
        }
    }
    // --- Festa: corsa verso la bandierina (circa 7 m/s), esultanza solo all'arrivo ---
    val kPos = when {
        dopoTiro < 0f -> tiratore
        festa < 0f -> tra(battuta, Offset(battuta.x + 0.012f, battuta.y - 0.005f), dopoTiro / 1.5f)
        else -> tra(Offset(battuta.x + 0.012f, battuta.y - 0.005f), Offset(0.975f, versoBandierina), liscio(festa / 4.2f))
    }
    val lungoGesto = if (gestoTiro == it.androcalcio.engine.Animazioni.Gesto.CALCIO) 1.4f else 1.6f
    val calcio = if (dopoTiro in -0.6f..(lungoGesto - 0.6f)) gestoTiro else null
    val poseKicker = if (festa > 4.2f) it.androcalcio.engine.Esultanza.poseMarcatore(esultanza, festa - 4.2f) else FERMA
    val kicker = o(kPos.x, kPos.y, rosso, 9, true, forza = calcio, forzaT = ((dopoTiro + 0.6f) / lungoGesto).coerceIn(0f, 1f), id = 9L, pose = poseKicker)
    // Portiere: esce un passo e si tuffa dalla parte sbagliata; poi resta a terra
    val tTuffo = ts + (Rig.FLASH - ts) * 0.36f
    val portiere = o(lungo(0.987f, 0.978f, (t - 1f) / 3f), lungo(0.5f, 0.47f, (t - tTuffo) / 1.2f), giallo, 1, false, portiere = true,
        forza = if (t >= tTuffo) it.androcalcio.engine.Animazioni.Gesto.TUFFO else null, forzaT = ((t - tTuffo) * 0.55f).coerceIn(0f, 1.4f), lato = -1f, id = 1L)
    // --- Gli altri ---
    val altri = mutableListOf<Omino3D>()
    fun compagnoInFesta(i: Int, da: Offset): Offset =
        if (festa > 0.6f) tra(da, Offset(kPos.x - 0.012f * (i + 1), kPos.y + 0.02f * (i - 2)), liscio((festa - 0.6f) / 4.6f)) else da
    fun poseComp(i: Int) = if (festa > 5.2f) it.androcalcio.engine.Esultanza.poseCompagno(esultanza, festa - 5.2f, i) else FERMA
    when (cop) {
        Copione.RIGORE -> listOf(0.3f, 0.38f, 0.46f, 0.54f, 0.62f, 0.7f).forEachIndexed { i, y ->
            val comp = i % 2 == 0; val x0 = if (i < 3) 0.815f else 0.805f
            val pos = if (comp) compagnoInFesta(i, Offset(x0, y)) else Offset(x0 + 0.004f * kotlin.math.sin(t * 1.3f + i), y)
            altri += o(pos.x, pos.y, if (comp) rosso else blu, 4 + i, comp, id = 20L + i, pose = if (comp) poseComp(i) else FERMA)
        }
        Copione.PUNIZIONE -> {
            // barriera a 9 m che salta sul tiro
            for (i in 0 until 4) {
                val salto = if (dopoTiro in 0f..0.9f) 0.7f * kotlin.math.sin(3.14f * dopoTiro / 0.9f) else 0f
                altri += o(0.885f + 0.002f * i, 0.43f + 0.022f * i, blu, 12 + i, false, id = 30L + i,
                    pose = it.androcalcio.engine.Esultanza.Pose(dy = salto))
            }
            listOf(0.56f, 0.62f, 0.68f).forEachIndexed { i, y ->
                val pos = compagnoInFesta(i, Offset(0.93f - 0.01f * i, y))
                altri += o(pos.x, pos.y, rosso, 5 + i, true, id = 20L + i, pose = poseComp(i))
            }
        }
        Copione.CONTROPIEDE -> {
            // due difensori saltati: il primo in scivolata, il secondo si lancia e resta piantato
            val d1 = Offset(0.70f, 0.42f); val d2 = Offset(0.80f, 0.47f)
            altri += o(lungo(d1.x, d1.x + 0.03f, (t - 2.0f) / 0.8f), d1.y, blu, 3, false, id = 31L,
                forza = if (t >= 2.0f) it.androcalcio.engine.Animazioni.Gesto.SCIVOLATA else null, forzaT = ((t - 2.0f) / 0.8f).coerceIn(0f, 0.75f))
            altri += o(lungo(d2.x, d2.x + 0.015f, (t - 3.8f) / 0.5f), lungo(d2.y, d2.y - 0.03f, (t - 3.8f) / 0.5f), blu, 5, false, id = 32L,
                forza = if (t in 3.8f..4.8f) it.androcalcio.engine.Animazioni.Gesto.CONTRASTO else null, forzaT = ((t - 3.8f) / 1f).coerceIn(0f, 1f))
            // un avversario rincorre, due compagni accompagnano l'azione
            altri += o(lungo(0.50f, 0.83f, liscio(t / ts)), lungo(0.30f, 0.40f, t / ts), blu, 6, false, id = 33L)
            listOf(Offset(0.52f, 0.62f), Offset(0.48f, 0.2f)).forEachIndexed { i, da ->
                val corsa = tra(da, Offset(0.86f, if (i == 0) 0.62f else 0.25f), liscio(t / (ts + 1f)))
                altri += o(compagnoInFesta(i, corsa).x, compagnoInFesta(i, corsa).y, rosso, 7 + i * 3, true, id = 20L + i, pose = poseComp(i))
            }
        }
        Copione.CROSS_TESTA, Copione.ROVESCIATA -> {
            val kAla = liscio(t / 3.6f)
            val ala = compagnoInFesta(0, Offset(lungo(0.70f, 0.94f, kAla), 0.1f))
            altri += o(ala.x, ala.y, rosso, 11, true, id = 21L, forza = if (t in 3.3f..4.0f) it.androcalcio.engine.Animazioni.Gesto.CALCIO else null,
                forzaT = ((t - 3.3f) / 0.7f).coerceIn(0f, 1f), pose = poseComp(0))
            // terzino che insegue l'ala, due difensori in area: il marcatore salta in ritardo
            altri += o(lungo(0.66f, 0.92f, kAla), 0.14f, blu, 2, false, id = 34L)
            val marc = tra(Offset(0.86f, 0.6f), Offset(0.905f, 0.53f), liscio((t - 2.6f) / (ts - 2.6f)))
            altri += o(marc.x, marc.y, blu, 4, false, id = 35L, forza = if (dopoTiro in -0.2f..1f) it.androcalcio.engine.Animazioni.Gesto.TESTA else null,
                forzaT = ((dopoTiro + 0.2f) / 1.2f).coerceIn(0f, 1f))
            altri += o(0.93f, 0.42f, blu, 5, false, id = 36L)
            val c2 = compagnoInFesta(2, tra(Offset(0.8f, 0.5f), Offset(0.86f, 0.4f), liscio(t / ts)))
            altri += o(c2.x, c2.y, rosso, 10, true, id = 22L, pose = poseComp(2))
        }
    }
    val omini = listOf(kicker, portiere) + altri
    // --- Palla: prima del tiro segue il copione, poi al rallentatore in rete; dentro la porta gonfia la rete e rimbalza ---
    val rete = if (gol) ((t - Rig.FLASH) / 0.6f).coerceIn(0f, 1f) else 0f
    val fondo = 1f + 2.8f / 105f
    // tiro fuori: sulla linea di porta la palla passa larga di quasi due metri oltre il palo
    if (!gol) {
        val suLinea = if (bersaglio.y >= 0.5f) 0.583f else 0.417f
        val parte = (1f - battuta.x) / (fondo - battuta.x)
        bersaglio = Offset(bersaglio.x, battuta.y + (suLinea - battuta.y) / parte)
    }
    val bx: Float; val by: Float; val quota: Float
    when {
        dopoTiro < 0f -> { bx = pallaPrima.first; by = pallaPrima.second; quota = pallaPrima.third }
        festa < 0f && (gol || t < Rig.FLASH) -> {
            bx = lungo(battuta.x, fondo, kb); by = lungo(battuta.y, bersaglio.y, kb)
            quota = lungo(q0, qt, kb) + (if (cop == Copione.PUNIZIONE) 0.12f * kotlin.math.sin(3.14f * kb) else 0.04f * kotlin.math.sin(3.14f * kb))
        }
        !gol -> {
            // uscita: continua oltre la linea, cade e si ferma
            val dopo = t - Rig.FLASH
            bx = fondo + 0.025f * liscio(dopo / 1.2f); by = bersaglio.y
            quota = qt * (1f - liscio(dopo / 0.5f)) + 0.04f * kotlin.math.abs(kotlin.math.sin(dopo * 7f)) * (1f - (dopo / 1.3f).coerceIn(0f, 1f))
        }
        else -> {
            bx = fondo + 0.012f * kotlin.math.sin(kotlin.math.PI.toFloat() * rete) - 0.006f * liscio((festa - 0.6f) / 0.8f); by = bersaglio.y
            quota = qt * 0.7f * (1f - liscio(festa / 0.45f)) + 0.03f * kotlin.math.abs(kotlin.math.sin(festa * 7f)) * (1f - (festa / 1.2f).coerceIn(0f, 1f)) * (if (festa > 0.45f) 1f else 0f)
        }
    }
    // --- Regia: segue la palla, si stringe sul rallentatore, si allarga sulla festa ---
    val pulsa = if (dopoTiro in 0f..0.5f) 0.12f * kotlin.math.sin(3.14f * dopoTiro / 0.5f) else 0f
    val (focus, zoom) = when {
        dopoTiro < 0f -> Offset(lungo(bx, 0.9f, 0.35f), lungo(by, 0.5f, 0.4f)) to (if (cop.fermo) 1.1f else 0.95f)
        festa < 0f -> Offset(lungo(lungo(battuta.x, 0.9f, 0.35f), 0.95f, kb), 0.5f) to 1.05f + pulsa + 0.1f * kb
        // Festa (Marco 08/12, seconda richiesta): un attimo sulla rete, poi la telecamera va sul marcatore e stringe su di lui
        else -> liscio((festa - 0.6f) / 1.4f).let { k -> tra(Offset(0.95f, 0.5f), kPos, k) to lungo(1.0f, 1.65f, k) }
    }.let { (f, z) -> f to z * 0.85f }   // Marco 07/12: prima del gol si devono vedere tutta la porta e il portiere
    Campo3D(omini, Offset(lungo(0.86f, 0.9f, festa / 4.5f), 0.2f), bx, by, quota, modifier, riempi = true, reteCasaAttacca = true,
        rete = rete, focus = focus, zoom = zoom, hud = hud, proporzioniIss = false)
}

/** Effetti sopra la scena: bande cinema, battito, flash dei fotografi, coriandoli, fuochi e raggi del titolo. */
@Composable
private fun EffettiIntro(t: Float, cop: Copione, inizio: String, gol: Boolean = true) {
    val coriandoli = remember {
        val r = java.util.Random(7)
        List(170) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.6f + 0.25f, r.nextFloat() * 6.28f, r.nextFloat(), r.nextInt(6).toFloat()) }
    }
    val flash = remember { val r = java.util.Random(11); List(60) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.35f, 4.4f + r.nextFloat() * 4.3f) } }
    val colori = listOf(Color(0xFFFFD600), Color(0xFFD62828), Color(0xFF1FA84F), Color.White, Color(0xFF3A86FF), Color(0xFFFF6F00))
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        // Battito del cuore: alone rosso ai bordi che pulsa (fino al fischio)
        if (cop.fermo && t < 4.4f) {
            val b = (t * 1.15f) % 1f
            val pulsa = (if (b < 0.12f) b / 0.12f else (1f - (b - 0.12f) / 0.5f)).coerceIn(0f, 1f) * (1f - t / 4.4f * 0.5f)
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color(0xFF8B0000).copy(alpha = 0.55f * pulsa)), Offset(w / 2, h / 2), maxOf(w, h) * 0.7f))
        }
        // Flash dei fotografi in tribuna durante il rallentatore
        if (t in cop.tiro..9f) flash.forEach { f ->
            val d = t - f[2]
            if (d in 0f..0.18f) {
                val c = Offset(f[0] * w, f[1] * h); val a = 1f - d / 0.18f
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = a), Color.Transparent), c, w * 0.06f), w * 0.06f, c)
            }
        }
        // Raggi di luce dietro il titolo
        if (t > Rig.TITOLO - 0.2f) {
            val k = ((t - Rig.TITOLO + 0.2f) / 0.8f).coerceIn(0f, 1f)
            val c = Offset(w / 2, h / 2); val r = maxOf(w, h)
            for (i in 0 until 14) {
                val a0 = i * (2 * Math.PI / 14) + t * 0.25
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + (r * kotlin.math.cos(a0)).toFloat(), c.y + (r * kotlin.math.sin(a0)).toFloat())
                    lineTo(c.x + (r * kotlin.math.cos(a0 + 0.13)).toFloat(), c.y + (r * kotlin.math.sin(a0 + 0.13)).toFloat()); close()
                }
                drawPath(p, Brush.radialGradient(listOf(Color(0xFFFFE082).copy(alpha = 0.28f * k), Color.Transparent), c, r * 0.8f))
            }
        }
        // Fuochi d'artificio sul titolo
        for ((n, t0) in (if (gol) listOf(9.4f, 10.6f, 11.8f) else emptyList<Float>()).plus(listOf(Rig.TITOLO + 0.1f, Rig.TITOLO + 1.0f, Rig.TITOLO + 1.9f, Rig.TITOLO + 2.8f)).withIndex()) {
            val d = t - t0
            if (d !in 0f..1.4f) continue
            val c = Offset(w * (0.2f + 0.6f * ((n * 37) % 10) / 10f), h * (0.15f + 0.1f * (n % 3)))
            val col = colori[n % colori.size]
            for (i in 0 until 26) {
                val a = i * (2 * Math.PI / 26)
                val rr = w * 0.22f * (1f - (1f - d / 1.4f).let { it * it })
                val p = Offset(c.x + (rr * kotlin.math.cos(a)).toFloat(), c.y + (rr * kotlin.math.sin(a)).toFloat() + d * d * h * 0.04f)
                drawCircle(col.copy(alpha = (1f - d / 1.4f)), w * 0.008f, p)
            }
        }
        // Coriandoli dopo il gol
        val dg = t - Rig.FLASH
        if (gol && dg > 0f && t < Rig.FOLLA) coriandoli.forEach { c ->
            val y = (-0.1f + dg * c[1] * 0.45f) * h
            if (y > h + 20f) return@forEach
            val x = (c[0] + 0.03f * kotlin.math.sin(dg * 2.5f + c[2])) * w
            val lato = w * 0.012f
            rotate((dg * 220f + c[2] * 57f) % 360f, Offset(x, y)) {
                drawRect(colori[c[4].toInt()], Offset(x - lato, y - lato * 0.5f), Size(lato * 2f, lato))
            }
        }
        // Bande nere da cinema che si aprono al gol
        val banda = h * 0.11f * (1f - ((t - Rig.FLASH) / 0.5f).coerceIn(0f, 1f))
        if (banda > 0f) { drawRect(Color.Black, Offset.Zero, Size(w, banda)); drawRect(Color.Black, Offset(0f, h - banda), Size(w, banda)) }
    }
    // Scritte del racconto
    val scritta = when {
        t in cop.daScritta..(cop.daScritta + 1.1f) -> cop.scritta
        t in 0.3f..2.4f -> inizio
        t in (cop.tiro + 0.2f)..8.6f -> "● RALLENTATORE"
        else -> null
    }
    if (scritta != null) Box(Modifier.fillMaxSize().padding(top = 70.dp, start = 18.dp)) {
        val grande = scritta == cop.scritta
        if (grande) Titolone(scritta, 52, Modifier.align(Alignment.Center).scale(1f + 0.6f * (1f - ((t - cop.daScritta) / 0.25f).coerceIn(0f, 1f))))
        else {
            val piena = if (Lingua.inglese) Traduzioni.en(scritta) else scritta
            val lettere = if (scritta == inizio) (((t - 0.3f) * 14).toInt()).coerceIn(0, piena.length) else piena.length
            val vis = if (scritta.startsWith("●") && ((t * 2).toInt() % 2 == 1)) 0.35f else 1f
            androidx.compose.material3.Text(piena.take(lettere), Modifier.alpha(vis), color = if (scritta.startsWith("●")) Color(0xFFFF5252) else Color.White,
                fontSize = 17.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
    }
}
