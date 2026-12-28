package it.androcalcio.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Esultanza
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.FigureHD
import it.androcalcio.engine.Maglie
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.Scena83K
import it.androcalcio.ui.CartelliCampo
import it.androcalcio.ui.Grafica
import it.androcalcio.ui.StilePartita
import it.androcalcio.ui.Telecamera
import java.io.ByteArrayInputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Scenetta dopo l'intro (ui/ScenettaBiagio): Biagio lo muove la scenetta, non la partita. [pronto] = il motore 83Kfake disegna. */
internal object BiagioScenetta {
    @Volatile var ora: BiagioOra? = null      // letto a ogni fotogramma dal disegno
    var pronto by mutableStateOf(false)
}

/** Un soccorso in corso: chi è a terra e dove, a che secondo siamo; [ferito] = il giocatore com'era in campo. */
class Soccorsi83K(val caso: it.androcalcio.engine.Soccorsi.Caso, val t: Float, val x: Float, val y: Float, val id: Long, val ferito: Omino3D?)

/** Tutto ciò che serve per un fotogramma dello stile 83Kfake (gli stessi dati di [Campo3D]). */
internal class Quadro83K(
    val omini: List<Omino3D>, val arbitro: Offset, val bx: Float, val by: Float, val quota: Float, val hud: Hud3D, val sera: Boolean,
    val tifo: TifoVista?, val festa: Triple<Esultanza.Tipo, Offset, Float>?, val piazzato: Boolean?, val guardalinee: Pair<Float, Float>?,
    val attaccoCasa: Boolean?, val telecamera: Telecamera.Tipo?,
    val gestoArbitro: it.androcalcio.engine.Arbitri.Gesto = it.androcalcio.engine.Arbitri.Gesto.NESSUNO,
    val scenetta: Boolean = false, val cine: FloatArray? = null, val soccorsi: Soccorsi83K? = null, val tiene: Long = 0L, val guardano: Boolean = true, val fermo: Boolean = false, val segnali: SegnaliFx? = null) {
    /** Scena senza partita: niente tabellone, radar, guardalinee. */
    val pulito get() = scenetta || cine != null
}

/**
 * Lo stadio resta pronto (24/12, richiesta di Marco): finita una scena il motore non si butta, si mette da parte e lo usa la scena dopo.
 * Così ingresso, foto, partita, replay e premio partono senza aspettare; il primo caricamento avviene durante l'intro.
 */
internal object Officina83K {
    private var libero: View? = null
    private var qualita = -1
    fun prendi(ctx: Context, q: Int): View {
        val v = libero; libero = null
        if (v != null && qualita == q && StilePartita.guasto == null) { (v.parent as? ViewGroup)?.removeView(v); (v as WebView).onResume(); v.evaluateJavascript("if(window.K83)K83.sosta=false", null); return v }
        (v as? WebView)?.destroy()
        qualita = q
        return Motore83K(ctx.applicationContext, q)
    }
    fun rendi(v: View) {
        if (libero == null && StilePartita.guasto == null) { (v as WebView).evaluateJavascript("if(window.K83)K83.sosta=true", null); libero = v }
        else (v as WebView).let { it.stopLoading(); it.destroy() }
    }
    /** Il telefono ha bisogno di memoria e il motore non è a schermo: si libera. */
    fun svuota() { (libero as? WebView)?.destroy(); libero = null }
}

/** Campi 83Kfake a schermo: disegna solo quello davanti (24/12: prima lavoravano tutti insieme e la partita rallentava). */
private object Davanti { val pila = androidx.compose.runtime.mutableStateListOf<Any>() }

/**
 * Vista del motore grafico: una pagina dell'app (assets/k83), mai internet. Risponde solo ai file della cartella e non prende i tocchi.
 */
@SuppressLint("SetJavaScriptEnabled", "ViewConstructor")
private class Motore83K(ctx: Context, qualita: Int) : WebView(ctx) {
    init {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        isVerticalScrollBarEnabled = false; isHorizontalScrollBarEnabled = false
        setBackgroundColor(android.graphics.Color.rgb(10, 16, 32))
        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, req: WebResourceRequest): WebResourceResponse {
                val nome = req.url.lastPathSegment.orEmpty()
                val tipo = if (req.url.host == SITO) TIPI[nome.substringAfterLast('.')] else null
                val dati = if (tipo == null || !nome.matches(Regex("[a-z0-9_]+\\.[a-z]+"))) null else runCatching { ctx.assets.open("k83/$nome") }.getOrNull()
                return if (dati != null) WebResourceResponse(tipo, if (tipo!!.startsWith("text")) "utf-8" else null, dati)
                    else WebResourceResponse("text/plain", "utf-8", 404, "Non trovato", emptyMap(), ByteArrayInputStream(ByteArray(0)))
            }
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest) = true
            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean { StilePartita.guasto = "il motore 3D si è chiuso"; return true }
        }
        loadUrl("https://$SITO/pagina.html?q=$qualita")
    }

    /** I tocchi passano a chi sta sotto (scorrimento della schermata, comandi del replay). */
    override fun dispatchTouchEvent(e: MotionEvent) = false

    companion object {
        private const val SITO = "k83.androcalcio.invalid"
        private val TIPI = mapOf("webp" to "image/webp", "html" to "text/html", "js" to "text/javascript", "json" to "application/json", "bin" to "application/octet-stream")
    }
}

private fun rgb(c: Color) = ((c.red * 255f).roundToInt() shl 16) or ((c.green * 255f).roundToInt() shl 8) or (c.blue * 255f).roundToInt()

/** Posto fuori dallo stadio per chi in questa scena non c'è (la formazione resta uguale). */
private const val VIA = -0.9f
/** Primo dei due medici (il secondo e il ferito vengono dopo). */
private const val MEDICO = -1101L
/** Numero della telecamera per il motore (regia in partita.js). */
private fun numeroCamera(t: Telecamera.Tipo) = when (t) { Telecamera.Tipo.ISS -> 0; Telecamera.Tipo.TV -> 1; Telecamera.Tipo.ALTA -> 2; Telecamera.Tipo.DIETRO -> 3; Telecamera.Tipo.VICINA -> 4 }
private val FERMI = setOf("fermo", "pronto", "vigile")

/** Traduce i dati della partita in messaggi per il motore grafico; tiene la memoria di corsa, gesti e direzioni. */
private class Regista83K {
    private val animazioni = Animazioni.Memoria()
    private var chiave = 0
    private val giallo = Color(0xFFFFE23D); private val nero = Color(0xFF111111)

    /** Effetti speciali (24/12): memoria, scena di questo fotogramma e messaggio per il motore (null = niente da disegnare). */
    private val fx = it.androcalcio.engine.EffettiSpeciali.Memoria()
    private var eraVuoto = true
    var effetti: String? = null; private set

    fun azzera() { chiave = 0; eraVuoto = false }

    /** (formazione se è cambiata, stato del fotogramma). */
    fun passo(q: Quadro83K, ns: Long): Pair<String?, String> {
        val cane = if (q.pulito) BiagioScenetta.ora else null   // 24/12: Biagio solo nell'intro, mai in partita
        fun uomo(x: Float, y: Float, id: Long, pelle: Long, m: Color = giallo) = Omino3D(x, y, m, nero, nero, Color(pelle), Color(0xFF3A2A1A), casa = false, id = id)
        val tempoScena = (ns / 1_000_000L % 600_000L) / 1000f
        val arb = uomo(q.arbitro.x, q.arbitro.y, -999L, 0xFFF1C9A0).copy(mossa = Scena83K.arbitro(q.gestoArbitro), mossaK = (tempoScena * 0.8f) % 1f,
            verso = if (q.tiene == -999L) -(PI / 2).toFloat() else null)   // col pallone sotto il braccio cammina verso la telecamera (piano: la direzione non si ricava dal passo)
        val quarto = cane?.quarto?.let { uomo(it.x, it.y, -890L, 0xFFE8B98F, Color(0xFF1A1D26)).copy(forza = it.gesto, forzaT = it.t) }
            ?: uomo(if (q.pulito) VIA else 0.5f, 1.045f, -890L, 0xFFE8B98F, Color(0xFF1A1D26))
        // chi non ha un nome (i medici del disegno retroHD) qui lo disegna la scena dei soccorsi
        val gioc = q.omini.filter { it.id != 0L }
        val elenco = gioc + arb + uomo(if (q.pulito) VIA else q.guardalinee?.first ?: q.bx.coerceIn(0.52f, 0.97f), 1.02f, -801L, 0xFFE8B98F) +
            uomo(if (q.pulito) VIA else q.guardalinee?.second ?: q.bx.coerceIn(0.03f, 0.48f), -0.02f, -802L, 0xFFC68B5E) + quarto +
            // due addetti alla sicurezza sempre a bordo campo; nelle scenette di Biagio si muovono loro
            (0..1).map { i -> cane?.addetti()?.getOrNull(i) ?: uomo(if (q.pulito) VIA else if (i == 0) 0.30f else 0.70f, 1.05f, -891L - i, if (i == 0) 0xFFE8B98F else 0xFF9A6240, Color(0xFFE6F01E)) } +
            // allenatori nell'area tecnica; dopo un gol subito si alza anche il vice (sempre quattro posti: la formazione non cambia)
            allenatori(q, ns) + soccorritori(q, gioc)
        fun chi(o: Omino3D, i: Int) = if (o.id != 0L) o.id else -(i + 1L)
        val dt = if (animazioni.ultimoNs == 0L) 0f else ((ns - animazioni.ultimoNs) / 1e9f).coerceIn(0f, 0.1f)   // dopo una pausa si riparte da dove si era
        animazioni.finte = q.festa == null && q.piazzato == null
        Animazioni.aggiorna(animazioni, elenco.mapIndexed { i, o ->
            Animazioni.Giocatore(chi(o, i), o.x * Falso3D.LUNGHEZZA, o.y * Falso3D.LARGHEZZA, o.casa, o.ruolo == "P", attivo = o.id == 0L || o.id > -800L, verso = o.verso, guarda = o.marca, tecnica = it.androcalcio.engine.Tecnica.inCampo[o.id] ?: 0)
        }, q.bx * Falso3D.LUNGHEZZA, q.by * Falso3D.LARGHEZZA, dt, q.quota.coerceIn(0f, 1f) * QUOTA_MAX)
        animazioni.ultimoNs = ns
        val tifosi = q.tifo?.coloriCasa ?: (Color(q.hud.casa.colorPrimary) to Color(q.hud.casa.colorSecondary))
        val scenaFx = if (q.segnali != null && !q.pulito && it.androcalcio.ui.EffettiScelti.attivi) scenaFx(q.segnali, gioc, animazioni.st, q.bx, q.by, q.quota.coerceIn(0f, 1f) * QUOTA_MAX, dt, q.arbitro, q.gestoArbitro, q.festa, q.piazzato != null, q.tiene != 0L, tifosi) else null
        if (scenaFx != null) {
            it.androcalcio.engine.EffettiSpeciali.passo(fx, scenaFx)
            val msg = it.androcalcio.engine.EffettiSpeciali.messaggio(fx, scenaFx)
            effetti = if (msg.isEmpty() && eraVuoto) null else msg; eraVuoto = msg.isEmpty()
        } else { if (!eraVuoto) { fx.azzera(); effetti = "" } else effetti = null; eraVuoto = true }
        if (animazioni.calci > 0) it.androcalcio.engine.Suoni.campo.suona(it.androcalcio.engine.Suoni.Effetto.TOCCO)

        fun metri(o: Omino3D, x: Float, y: Float) = hypot((o.x - x) * Falso3D.LUNGHEZZA, (o.y - y) * Falso3D.LARGHEZZA)
        val con = gioc.withIndex().minByOrNull { metri(it.value, q.bx, q.by) }
        val uomini = elenco.mapIndexed { i, o ->
            val s = animazioni.st[chi(o, i)]
            val difende = con != null && o.id > 0L && o.casa != con.value.casa && metri(o, q.bx, q.by) < 14f
            val m = posa(o, s, dt, difende, q)
            // giocatore curato in campo (sembrava grave): stessa scena di chi esce in barella
            val so = q.soccorsi
            if (so != null && o.id == so.id && it.androcalcio.engine.Soccorsi.disteso(so.y, so.caso, so.t)) sdraiato(so, o, tempoScena) else m
        }
        val arbitroPosto = gioc.size
        val tiene = if (q.tiene == -999L) arbitroPosto else if (q.tiene != 0L) gioc.indexOfFirst { it.id == q.tiene } else -1
        val pazzie = if (scenaFx?.assurda != true) (if (it.androcalcio.ui.EffettiScelti.testoni) Scena83K.Pazzie(it.androcalcio.engine.EffettiSpeciali.TESTONE, 1f, false, emptyList()) else null)
            else Scena83K.Pazzie(it.androcalcio.engine.EffettiSpeciali.TESTONE, fx.pallaGrande, fx.palla >= 0, elenco.mapIndexedNotNull { i, o ->
                val corpo = if (i == arbitroPosto) it.androcalcio.engine.EffettiSpeciali.ARBITRO else fx.corpi[o.id] ?: 1f; val testa = fx.teste[o.id] ?: 1f
                if (corpo == 1f && testa == 1f) null else Triple(i, corpo, testa) })
        val camera = when {
            q.cine != null -> Scena83K.CINEPRESA
            q.scenetta -> 4
            q.festa != null && q.tifo?.spettacolo != null && it.androcalcio.engine.Spettacolo.staccoCurva(q.festa.third) -> 7
            q.festa != null -> 6
            q.piazzato != null -> 5
            else -> numeroCamera(q.telecamera ?: Telecamera.tipo)
        }
        val fuoco = q.festa?.second ?: Offset(q.bx, q.by)
        val stato = Scena83K.stato(q.bx, q.by, if (q.scenetta) -3f else q.quota.coerceIn(0f, 1f) * QUOTA_MAX, camera, q.festa != null, fuoco.x to fuoco.y, q.piazzato ?: q.attaccoCasa ?: true,
            // cerchio a terra: chi comandi tu (azione giocata), altrimenti chi ha la palla
            gioc.withIndex().filter { it.value.mio }.singleOrNull()?.index ?: con?.takeIf { !q.pulito && metri(it.value, q.bx, q.by) < 3f }?.index ?: -1, uomini,
            carta = carta(q, gioc.size), cane = cane?.let { b -> Scena83K.Cane(b.x, b.y, b.versoX, b.mossa, b.k, b.pallina, b.corda, b.oggetti.map { (it.first.ordinal + (if (it.bocca) 1000 else (if (it.palleggio) 2000 else 0) + (if (it.mano >= 0) 10 * (gioc.size + 5 + it.mano) else 0))) to it.second } + carta(q, gioc.size), b.battuta, b.parla, it.androcalcio.ui.Cappellino.addosso) }, cine = q.cine,
            tiene = tiene, come = if (tiene < 0) 0 else if (q.tiene == -999L) 2 else 1, occhi = q.guardano,
            barella = q.soccorsi?.let { so -> it.androcalcio.engine.Soccorsi.barella(so.x, so.y, so.caso, so.t)?.let { b -> val n = elenco.indexOfFirst { o -> o.id == MEDICO }
                Scena83K.Barella(b.first, b.second, it.androcalcio.engine.Soccorsi.altezza(so.y, so.t), it.androcalcio.engine.Soccorsi.verso(so.y) * (PI / 2).toFloat(), n, n + 1, it.androcalcio.engine.Soccorsi.altezza(so.y, so.t) > 0.45f) } }, pazzie = pazzie)

        val nomi = CartelliCampo.nomi.ifEmpty { listOf("Androcalcio", "Sport TV") }
        var k = nomi.hashCode() * 31 + tifosi.hashCode() * 7 + (if (q.sera) 1 else 0)
        for (o in elenco) k = k * 31 + (((o.id.hashCode() * 31 + o.num) * 31 + o.maglia.hashCode()) * 31 + (o.kit?.hashCode() ?: 0))
        if (k == 0) k = 1
        val formazione = if (k == chiave) null else Scena83K.formazione(elenco.map { aspetto(it, q.hud) }, nomi, rgb(tifosi.first) to rgb(tifosi.second), q.sera)
        chiave = k
        return formazione to stato
    }

    /** Cartellino in mano all'arbitro (4 giallo, 5 rosso), come cosa tenuta dall'uomo numero [omini.size]. */
    private fun carta(q: Quadro83K, n: Int): List<Pair<Int, Triple<Float, Float, Float>>> = when (q.gestoArbitro) {
        it.androcalcio.engine.Arbitri.Gesto.GIALLO -> listOf(4 + 10 * (n + 1) to Triple(q.arbitro.x, q.arbitro.y, 2.2f))
        it.androcalcio.engine.Arbitri.Gesto.ROSSO -> listOf(5 + 10 * (n + 1) to Triple(q.arbitro.x, q.arbitro.y, 2.2f)); else -> emptyList() }

    /** Due medici e chi è uscito dalla formazione: sempre tre posti (fuori dallo stadio quando non servono), così la formazione non si ricarica. */
    private fun soccorritori(q: Quadro83K, gioc: List<Omino3D>): List<Omino3D> {
        if (q.pulito) return emptyList()
        val so = q.soccorsi; val S = it.androcalcio.engine.Soccorsi
        val bianco = Color(0xFFF2F4F8); val rosso = Color(0xFFD8202A)
        fun medico(i: Int, x: Float, y: Float, mossa: String?, verso: Float?) = Omino3D(x, y, bianco, rosso, bianco, if (i == 0) Color(0xFFE8B98F) else Color(0xFF9A6240), Color(0xFF2A1C12), casa = true, id = MEDICO - i,
            scarpe = Color(0xFFF4F4F6), mossa = mossa, mossaK = ((so?.t ?: 0f) * 0.9f + i * 0.37f) % 1f, verso = verso)
        val posti = so?.let { S.medici(it.x, it.y, it.caso, it.t) }.orEmpty()
        val curano = so != null && S.curano(so.y, so.t); val fuori = if (so == null) 0f else S.verso(so.y) * (PI / 2).toFloat()
        val versoCampo = so != null && so.t < S.tempi(so.y).arrivo
        val medici = (0..1).map { i -> val p = posti.getOrNull(i)
            if (p == null) medico(i, VIA, 0.5f, "fermo", 0f)
            // in ginocchio uno di fronte all'altro, col ferito in mezzo; con la barella guardano dove vanno
            else medico(i, p.first, p.second, if (curano) "cura" else null, if (curano) (if (i == 0) 0f else PI.toFloat()) else if (versoCampo) -fuori else fuori) }
        val f = if (so != null && gioc.none { it.id == so.id }) S.ferito(so.x, so.y, so.caso, so.t) else null
        val ferito = if (so != null && f != null && so.ferito != null) so.ferito.copy(x = f.first, y = f.second, forza = null, mossa = null, marca = false, attesa = false, verso = fuori, pose = Esultanza.Pose.FERMA)
            else Omino3D(VIA, 0.5f, bianco, rosso, bianco, Color(0xFFE8B98F), Color(0xFF2A1C12), casa = true, id = MEDICO - 2, mossa = "fermo", verso = 0f)
        return medici + ferito
    }

    /** Il ferito: a terra si tiene il ginocchio, poi sdraiato sulla barella all'altezza a cui la portano. */
    private fun sdraiato(so: Soccorsi83K, o: Omino3D, t: Float): Scena83K.Uomo {
        val S = it.androcalcio.engine.Soccorsi; val su = S.inBarella(so.y, so.caso, so.t)
        val ang = S.verso(so.y) * (PI / 2).toFloat()
        val z = if (su) (S.altezza(so.y, so.t) + 0.015f) * ((so.t - S.tempi(so.y).cure) / 0.3f).coerceIn(0f, 1f) else 0f
        return Scena83K.Uomo(o.x, o.y, z, ang, if (su) "barellato" else "ferito", (t * (if (su) 0.22f else 0.45f)) % 1f)
    }

    private fun allenatori(q: Quadro83K, ns: Long): List<Omino3D> {
        val tifo = q.tifo ?: return emptyList(); val sp = tifo.spettacolo ?: return emptyList()
        if (Grafica.livello < 1) return emptyList()
        val g = genteInPanchina(sp, tifo, ns, 1)
        val panchine = listOf(-1000L, -1020L).flatMap { id ->
            val all = g.firstOrNull { it.id == id } ?: return@flatMap emptyList<Omino3D>()
            val vice = g.firstOrNull { it.id == id - 15 } ?: all.copy(id = id - 15, x = 0.5f + (it.androcalcio.engine.Panchina.centro(id == -1000L) + 2.6f) / Falso3D.LUNGHEZZA, y = 1f + 1.9f / Falso3D.LARGHEZZA, mossa = "fianchi", mossaK = 0.2f, forza = null, braccia = false, pose = Esultanza.Pose.FERMA, maglia = Color(0xFF23262E), calzoncini = Color(0xFF1C2238))
            listOf(all, vice.copy(maglia = Color(0xFF23262E)))
        }
        // le riserve sedute (o in piedi a fare festa): sempre le stesse cinque per parte, cosi' la formazione non cambia
        val seduti = genteInPanchina(sp, tifo, ns, Grafica.livello).filter { o -> val n = (-1000L - o.id) % 20; o.id <= -1001L && n in 1L..it.androcalcio.engine.Panchina.SEDUTI.toLong() }
        return panchine + seduti
    }

    private fun posa(o: Omino3D, s: Animazioni.Stato?, dt: Float, difende: Boolean, q: Quadro83K): Scena83K.Uomo {
        val ang = s?.ang ?: 0f; val vel = s?.vel ?: 0f
        val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
        // braccia larghe solo quando servono: portiere, o difensore a due passi da chi ha la palla (24/12)
        val distante = hypot((o.x - q.bx) * Falso3D.LUNGHEZZA, (o.y - q.by) * Falso3D.LARGHEZZA) > 36f
        val pronto = !q.fermo && ((o.ruolo == "P" && !distante) || s?.marca == true)
        val vigile = !q.fermo && (o.attesa || difende || o.ruolo == "P")
        val aTerra = abs(o.pose.rot) in 80f..100f && o.pose.gesto == Esultanza.Gesto.NESSUNO   // ferito: disteso sul prato o sulla barella
        val libera = gesto == Animazioni.Gesto.NESSUNO && o.mossa == null
        val m = if (o.seduto) FigureHD.Companion.Mossa("panchina", ((s?.tempo ?: 0f) * 0.15f + (abs(o.id) % 7) * 0.14f) % 1f, viso = true)
            else if (o.mossa != null) FigureHD.Companion.Mossa(if (o.mossaLati && o.mossa != "seduto_gol" && o.mossa != "pronto") Scena83K.conLato(o.mossa, o.forzaLato, ang) else o.mossa, o.mossaK.coerceIn(0f, 1f), if (o.id <= -1000L) o.pose.dy * 1.83f else 0f)
            else if (o.pose.reazione != null && vel < 0.8f) FigureHD.Companion.Mossa(o.pose.reazione!!.mossa, (o.pose.t * 0.5f + (abs(o.id) % 7) * 0.13f) % 1f)
            // marca: passi di lato e all'indietro guardando la palla; a contatto gli mette la mano sul fianco
            else if (libera && o.marca && vel in 0.7f..4.2f) FigureHD.Companion.Mossa("guardia", ((s?.fase ?: 0f) / (2f * PI.toFloat()) * 1.5f) % 1f)
            else if (libera && !q.fermo && s?.marca == true && vel < 0.9f && !aTerra) FigureHD.Companion.Mossa("addosso", ((s.tempo) * 0.8f) % 1f)
            else if (aTerra) FigureHD.Companion.Mossa("disteso", 0f, o.pose.dy * 1.83f)
            else Scena83K.gesto(gesto, if (o.forza != null) o.forzaT else s?.t ?: 0f, o.forza != null, if (o.forza != null) o.forzaLato else s?.lato ?: 1f, ang)
                ?: FigureHD.mossa(o.pose, vel, (s?.fase ?: 0f) / (2f * PI.toFloat()), s?.tempo ?: 0f, abs(o.id), pronto, o.braccia)
                ?: FigureHD.Companion.Mossa("pronto", 0f)
        val nome0 = if (m.nome == "corre" && vel < 4.6f) "corsetta" else m.nome
        val nome = when {
            o.id > 0L && o.id == q.tiene && nome0 in FERMI -> "tiene"
            nome0 == "fermo" && vigile -> "vigile"
            // gioco fermo: qualcuno aspetta con le mani sui fianchi
            nome0 == "fermo" && q.fermo && o.id > 0L && abs(o.id) % 5 == 2L -> "fianchi"
            else -> nome0
        }      // falcata giusta: i piedi non pattinano
        // in festa ci si gira verso la telecamera, che sta sul lato vicino (y = 0)
        val mira = if (o.diSpalle && (gesto == Animazioni.Gesto.ROVESCIATA || gesto == Animazioni.Gesto.SFORBICIATA)) ang + PI.toFloat() else if (m.viso) -(PI / 2).toFloat() + ((abs(o.id) % 5) - 2) * 0.28f else ang
        val giro2 = 2f * PI.toFloat()
        fun corto(a: Float): Float { var d = a % giro2; if (d > PI) d -= giro2; if (d < -PI) d += giro2; return d }
        var a = mira
        if (s != null) {
            if (!s.angFigura.isNaN()) { val d = corto(mira - s.angFigura); val p = 11f * dt.coerceIn(0f, 0.1f); a = s.angFigura + d.coerceIn(-p, p) }
            s.angFigura = a
        }
        return Scena83K.Uomo(o.x, o.y, m.salto, corto(a + m.giro), nome, m.k)
    }

    private fun aspetto(o: Omino3D, hud: Hud3D): Scena83K.Aspetto {
        val k = o.kit; val c1 = rgb(o.maglia); val pelato = o.aspetto?.taglio == 3; val squadra = o.id > 0L
        val c3 = if (k != null) rgb(Color(k.c3)) else if (squadra) rgb(o.numero) else c1
        return Scena83K.Aspetto(c1, if (k != null) rgb(Color(k.c2)) else c1, c3, k?.stile ?: Maglie.Stile.TINTA, rgb(o.numero), rgb(o.calzoncini),
            if (squadra) o.num else 0, if (squadra) o.nome else "", if (squadra) (if (o.casa) hud.casa else hud.ospiti).sponsor else "",
            rgb(o.pelle), rgb(if (pelato) o.pelle else o.capelli), if (o.id == -1000L) 3 else FigureHD.taglio(o.aspetto?.taglio, abs(o.id)),
            if ((o.aspetto?.barba ?: 0) > 0) 0.65f else 0f, rgb(o.scarpe),
            when (o.id) { -1000L -> 1; -1020L, -1015L, -1035L, MEDICO, MEDICO - 1 -> 2; else -> if (squadra && o.ruolo == "P") 3 else 0 })
    }
}

/** Campo nello stile 83Kfake: motore 3D sotto, tabellone, radar e meteo del gioco sopra. */
@Composable
internal fun Campo83K(q: Quadro83K, meteo: Meteo.Tempo?, modifier: Modifier, riempi: Boolean) {
    val quadro = rememberUpdatedState(q)
    val vista = remember { arrayOfNulls<WebView>(1) }
    val regista = remember { Regista83K() }
    val nota = remember { arrayOf("") }
    var pronto by remember { mutableStateOf(false) }
    var misura by remember { mutableStateOf("") }
    val orologio = remember { mutableLongStateOf(0L) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val io = remember { Any() }
    androidx.compose.runtime.DisposableEffect(Unit) { Davanti.pila += io; onDispose { Davanti.pila.remove(io) } }
    LaunchedEffect(Unit) {
        var inizio = 0L; var controllo = 0L; var sosta = false; var ferma = false; var ultimo = 0L
        while (true) {
        // Pausa vera (26/12): il motore resta sull'ultima immagine e non disegna più; si può ancora cambiare telecamera
        if (it.androcalcio.ui.PausaVera.ferma && pronto) {
            if (!ferma) { ferma = true; vista[0]?.evaluateJavascript("if(window.K83)K83.pausa(true)", null) }
            vista[0]?.evaluateJavascript("if(window.K83)K83.camera(${numeroCamera(quadro.value.telecamera ?: Telecamera.tipo)})", null)
            kotlinx.coroutines.delay(150); continue
        } else if (ferma) { ferma = false; vista[0]?.evaluateJavascript("if(window.K83)K83.pausa(false)", null) }
        withFrameNanos { ns ->
            if (inizio == 0L) inizio = ns
            if (ns - ultimo in 0L until it.androcalcio.ui.PASSO_NS) return@withFrameNanos
            ultimo = ns
            orologio.longValue = ns
            val v = vista[0] ?: return@withFrameNanos
            if (ns - controllo > 1_000_000_000L || (!pronto && ns - controllo > 150_000_000L)) {
                controllo = ns
                v.evaluateJavascript(Scena83K.DOMANDA) { r ->
                    val p = r.orEmpty().trim('"').split('|')
                    if (p[0].startsWith("errore")) { StilePartita.guasto = p[0].removePrefix("errore "); android.util.Log.w("K83", p[0]) }
                    if (p[0] == "pronto" && !pronto) { regista.azzera(); pronto = true
                        v.evaluateJavascript("K83.simboli([" + it.androcalcio.engine.EffettiSpeciali.SIMBOLI.joinToString(",") { s -> "\"$s\"" } + "])", null)
                         BiagioScenetta.pronto = true; android.util.Log.i("K83", "pronto") }
                    p.getOrNull(3)?.takeIf { it.isNotEmpty() && it != nota[0] }?.let { nota[0] = it; android.util.Log.i("K83", it) }
                    val fps = p.getOrNull(1)?.toIntOrNull() ?: 0
                    if (fps > 0) { misura = "83Kfake · $fps fps · ${p.getOrNull(2)}p"; StilePartita.segna(ctx, fps, p.getOrNull(2)?.toIntOrNull() ?: 0) }
                }
            }
            if (!pronto && ns - inizio > 35_000_000_000L) { StilePartita.guasto = "il motore 3D non è partito in 35 secondi"; android.util.Log.w("K83", "tempo scaduto") }
            val (formazione, stato) = regista.passo(quadro.value, ns)
            val dietro = Davanti.pila.lastOrNull() !== io
            if (dietro != sosta) { sosta = dietro; v.evaluateJavascript("if(window.K83)K83.sosta=$dietro", null) }
            if (pronto) v.evaluateJavascript((if (formazione != null) "K83.prepara($formazione);" else "") + "K83.stato([$stato])" + (regista.effetti?.let { e -> ";K83.effetti([$e])" } ?: ""), null)
        } }
    }
    // finché lo stadio si prepara la partita aspetta (LiveMatchScreen e il ticker leggono StilePartita.prepara)
    androidx.compose.runtime.DisposableEffect(pronto) { val conta = !pronto; if (conta) StilePartita.inPreparazione++; onDispose { if (conta) StilePartita.inPreparazione-- } }
    Box((if (riempi) modifier.fillMaxSize() else modifier.fillMaxWidth().aspectRatio(256f / 224f)).background(Color(0xFF0A1020)).clipToBounds(),
        contentAlignment = Alignment.Center) {
        // qualche fotogramma di attesa: la scena prima deve aver restituito il motore già pronto
        var avanti by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { repeat(4) { withFrameNanos { } }; avanti = true }
        if (avanti) AndroidView(factory = { c -> Officina83K.prendi(c, Grafica.livello).also { vista[0] = it as WebView } }, modifier = Modifier.fillMaxSize(),
            onRelease = { vista[0] = null; (it as WebView).evaluateJavascript("if(window.K83)K83.pausa(false)", null); Officina83K.rendi(it) })
        Canvas(Modifier.fillMaxSize()) {
            cielo3D(meteo, orologio.longValue, size.height / 26f)
            if (!q.pulito) radar(q.omini, q.bx, q.by, minOf(size.width, size.height * 256f / 224f))
        }
        if (!q.pulito) Scritte3D(q.hud, 1f, q.omini.filter { it.casa }.minByOrNull { hypot(it.x - q.bx, it.y - q.by) }, q.omini.filter { !it.casa }.minByOrNull { hypot(it.x - q.bx, it.y - q.by) })
        if (!q.pulito) ScritteGol(q.hud, q.festa)
        if (!pronto) Text("Preparo lo stadio…", color = Color.White, fontSize = 13.sp, modifier = Modifier.background(Color(0x99000000)).padding(8.dp))
        else if (misura.isNotEmpty() && !q.pulito) androidx.compose.material3.Text(misura, color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp))
    }
}
