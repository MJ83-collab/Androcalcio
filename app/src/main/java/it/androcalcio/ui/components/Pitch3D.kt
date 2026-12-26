package it.androcalcio.ui.components

import it.androcalcio.engine.Migliorie
import it.androcalcio.ui.cartellone
import it.androcalcio.ui.cartellonePiano
import it.androcalcio.ui.scenaEsultanza
import it.androcalcio.ui.scrittaEsultanza

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Team
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.OminiVolto
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Un omino del falso 3D: posizione sul campo (0..1) e colori. */
data class Omino3D(
    val x: Float, val y: Float,
    val maglia: Color, val numero: Color, val calzoncini: Color,
    val pelle: Color, val capelli: Color,
    val casa: Boolean, val mio: Boolean = false,
    val id: Long = 0, val nome: String = "", val ruolo: String = "", val num: Int = 0,
    // Volto della scheda (null = omino base: arbitro e intro)
    val aspetto: OminiVolto.Aspetto? = null,
    val barba: Color = capelli, val fascia: Color = Color.White,
    val scarpe: Color = Color(0xFF111111), val guanti: Color = Color.White,
    // Gesto di esultanza (salto, capriola, giro...): vedi Esultanza.pose
    val pose: it.androcalcio.engine.Esultanza.Pose = it.androcalcio.engine.Esultanza.Pose.FERMA,
    // Gesto imposto dalla scena del tiro (calcio o tuffo): vince su quello calcolato dai movimenti
    val forza: Animazioni.Gesto? = null, val forzaT: Float = 0f, val forzaLato: Float = 1f,
    // Tuffo del portiere (forza = TUFFO, forzaT = secondi dal tiro): lato lungo la linea di porta (+1/-1 in y),
    // esito (0 gol, 1 parata, 2 fuori) e palla alta (salto e deviazione)
    val forzaEsito: Int = 0, val forzaAlto: Boolean = false,
    /** Variante del gesto (22/12): parata a una mano, di pugno, di piede; caduta che rotola, che si salva, seduta. */
    val forzaStile: Int = 0,
    /** Panchina: seduto; braccia al cielo; fango addosso (0..1). */
    val seduto: Boolean = false, val braccia: Boolean = false, val sporco: Float = 0f,
    // Difende vicino alla palla: posizione d'attesa (gambe larghe, ginocchia piegate)
    val attesa: Boolean = false,
    /** 83Kfake (23/12 sera): mossa intera scelta dalla scena e suo punto 0..1; [mossaLati] = ha un verso (S o D). Vince su tutto il resto. */
    val mossa: String? = null, val mossaK: Float = 0f, val mossaLati: Boolean = false,
    /** Direzione imposta al corpo (radianti): il portiere in tuffo guarda il tiro. */
    val verso: Float? = null,
    /** Sta marcando il portatore: si muove di lato guardando la palla. */
    val marca: Boolean = false,
    /** 24/12: sta per colpire in rovesciata, dà le spalle alla porta (stile 83Kfake). */
    val diSpalle: Boolean = false,
    /** Modalità Testoni in retroHD: grandezza del corpo e della testa. */
    val corpo: Float = 1f, val testa: Float = 1f,
    // 09/12: divisa del gioco (stile, secondo colore, colletto); null = maglia a tinta unita
    val kit: it.androcalcio.engine.Maglie.Kit? = null,
)

/**
 * Dati delle scritte del falso 3D (passo 3): squadre, punteggio, minuto, icona del tempo,
 * cartellini (1 giallo, 2 rosso) e ultima scritta grande (numero dell'evento, righe).
 */
data class Hud3D(
    val casa: Team, val ospiti: Team, val golCasa: Int, val golOspiti: Int,
    val minuto: String, val meteo: String,
    val cartellini: Map<Long, Int> = emptyMap(),
    val scritta: Pair<Int, List<String>>? = null,
    /** true = stemmi delle squadre al posto delle bandiere (intro, Marco 07/12). */
    val stemmi: Boolean = false,
    /** Scritte piccole come la fascia sottile di ISS (intro, Marco 07/12): fattore di scala. */
    val scala: Float = 1f,
    /** Ultimo gol per la scritta GOAL (07/12, come ISS): nome del marcatore, suoi gol nella partita, tipo di gol (null = normale). */
    val gol: Triple<String, Int, String?>? = null,
)

/** Larghezza della vista in metri: circa metà campo, come ISS. */
private const val VISTA_METRI = 40f   // era 52: omini più grandi (lavoro 13)
private const val RAPPORTO = 256f / 224f   // schermo SNES di ISS Deluxe (foto di Marco 07/12)
/** Altezza massima della palla in metri (quota 1). */
internal const val QUOTA_MAX = 6f
/** Lavoro 98: scritte e bandiere a metà grandezza; radar largo 15% del riquadro ISS (era 30%). */
private const val META = 0.5f
private const val QUOTA_RADAR = 0.15f
/** Lavoro 99: quanto la telecamera si avvicina a chi esulta (era 1,45). */

// Prato stile ISS Deluxe: verde chiaro e brillante, strisce larghe, grana fine
// Lavoro 98: strisce più marcate (foto ISS Deluxe di Marco), senza scacchi
private val ErbaA = Color(0xFF58B93C)
private val ErbaB = Color(0xFF3A932B)
private val Fuori = Color(0xFF4C9139)
private val GranaChiara = Color(0xFF9BE07A).copy(alpha = 0.45f)
private val GranaScura = Color(0xFF2A6E1E).copy(alpha = 0.50f)
private val Linea = Color.White.copy(alpha = 0.92f)
private val AnelloPalla = Color(0xFFFF9A1E)
private val AnelloDifesa = Color(0xFF3C6BFF)

/** Zone che si rovinano per prime (aree di porta, centrocampo, fasce), in coordinate campo: uguali in 2D e 3D. */
internal val ZONE_USURA = listOf(0.07f to 0.50f, 0.93f to 0.50f, 0.50f to 0.50f, 0.14f to 0.50f, 0.86f to 0.50f,
    0.40f to 0.46f, 0.60f to 0.55f, 0.30f to 0.10f, 0.70f to 0.90f, 0.70f to 0.10f, 0.30f to 0.90f)
/** Posti fissi delle pozzanghere, uguali in 2D e 3D. */
internal val POSTI_POZZE = listOf(0.12f to 0.62f, 0.52f to 0.40f, 0.82f to 0.34f, 0.34f to 0.76f, 0.66f to 0.70f,
    0.22f to 0.24f, 0.90f to 0.72f, 0.45f to 0.16f, 0.74f to 0.52f, 0.08f to 0.28f)

/** Sposta di lato chi sta addosso a un altro ([it.androcalcio.engine.Corpi]); chi ha la palla cede poco, chi è a terra non si muove. */
private fun distanzia(m: it.androcalcio.engine.Corpi.Memoria, omini: List<Omino3D>, bx: Float, by: Float, festa: Boolean): List<Omino3D> {
    val ora = System.nanoTime(); val dt = if (m.ns == 0L) 0.016f else ((ora - m.ns) / 1e9f).coerceIn(0f, 0.1f); m.ns = ora
    val conPalla = omini.minByOrNull { hypot((it.x - bx) * Falso3D.LUNGHEZZA, (it.y - by) * Falso3D.LARGHEZZA) }
    val uomini = omini.mapIndexed { i, o ->
        val aTerra = o.forza == Animazioni.Gesto.SCIVOLATA || o.forza == Animazioni.Gesto.INCIAMPO || kotlin.math.abs(o.pose.rot) in 80f..100f
        it.androcalcio.engine.Corpi.Uomo(if (o.id != 0L) o.id else -(i + 1L), o.x * Falso3D.LUNGHEZZA, o.y * Falso3D.LARGHEZZA,
            peso = if (o === conPalla) 4f else if (aTerra) 3f else 1f, giu = aTerra, fisso = o.id == 0L || o.forza == Animazioni.Gesto.TUFFO || o.mossaLati || kotlin.math.abs(o.pose.rot) in 80f..100f)
    }
    val d = it.androcalcio.engine.Corpi.separa(m, uomini, dt, festa)
    return omini.mapIndexed { i, o -> val s = d[i]; if (kotlin.math.abs(s[0]) + kotlin.math.abs(s[1]) < 0.002f) o else o.copy(x = o.x + s[0] / Falso3D.LUNGHEZZA, y = o.y + s[1] / Falso3D.LARGHEZZA) }
}

/**
 * Campo in falso 3D (lavoro 7, passo 2): campo ruotato e schiacciato, telecamera che segue la palla,
 * omini pixel con ombra e due passi, anelli blu (casa) e arancio (ospiti) sotto chi è più vicino alla palla.
 * Le posizioni arrivano già calcolate dalla partita 2D (stesso motore).
 */
@Composable
fun Campo3D(omini: List<Omino3D>, arbitro: Offset, bx: Float, by: Float, quota: Float, modifier: Modifier = Modifier,
    riempi: Boolean = false,   // tutto schermo: il campo prende tutto il riquadro dato (si vede più profondità)
            hud: Hud3D? = null,
            meteo: Meteo.Tempo? = null, prato: Meteo.Campo? = null,
            sera: Boolean = false, usura: Float = 0f, pozze: Int = 0, neve: Float = 0f,
            reteCasaAttacca: Boolean = true, rete: Float = 0f,
            festa: Triple<it.androcalcio.engine.Esultanza.Tipo, Offset, Float>? = null,
            focus: Offset? = null, zoom: Float? = null,
            /** Scenetta di Biagio dopo l'intro: campo vuoto, niente tabellone (vedi [BiagioScenetta]). */
            scenetta: Boolean = false,
            /** Migliorie dello stadio da disegnare (null = stadio normale) e cantieri aperti (gru gialle). */
            strutture: Set<String>? = null, cantieri: Set<String> = emptySet(),
            /** Campo di allenamento: niente tribune, guardalinee e fotografi; siepe e coni. */
            allenamento: Boolean = false, coni: List<Offset> = emptyList(),
            /** false = il campo riempie tutto lo schermo, senza bande nere (intro in verticale, Marco 07/12). */
            proporzioniIss: Boolean = true,   // focus/zoom: telecamera scritta a mano (intro)
            /** Rigore o punizione (lavoro D): true = batte chi attacca a destra, false = a sinistra; telecamera bassa dietro il tiratore. */
            piazzato: Boolean? = null,
            /** Arbitro (07/12): gesto (fischio, cartellino alzato, punizione), linee dei due guardalinee (x della metà
             *  di destra e di sinistra; null = seguono la palla) e bandierina alzata (1 = destra, 2 = sinistra). */
            gestoArbitro: it.androcalcio.engine.Arbitri.Gesto = it.androcalcio.engine.Arbitri.Gesto.NESSUNO,
            lineeGuardalinee: Pair<Float, Float>? = null, bandiera: Int = 0,
            /** Vento (fisica, passo 2): le bandierine d'angolo sventolano nel suo verso. */
            vento: it.androcalcio.engine.Vento.Stato = it.androcalcio.engine.Vento.CALMO,
            /** Dove cadrà la palla alta: cerchio arancione a terra, come in ISS (null = nessuno). */
            caduta: Offset? = null,
            /** Chi attacca (telecamera "Dietro"): true = la squadra di casa verso destra. */
            attaccoCasa: Boolean? = null,
            /** Punizione (08/12): linea della bomboletta con la sua trasparenza, e scritta sopra l'arbitro (passi, 9,15 m). */
            schiuma: it.androcalcio.engine.Barriera.Schiuma? = null, alfaSchiuma: Float = 1f, scrittaArbitro: String? = null,
            /** Soccorsi (08/12): barella (x, y, sollevata) portata dai medici; null = nessuna. */
            barella: Triple<Float, Float, Boolean>? = null,
            /** Pubblico vivo (pezzo 3, 08/12): gesti della curva e degli ospiti; null = tribuna come prima. */
            tifo: TifoVista? = null,
            /** Lavoro 98 (scelta A): schermo largo in orizzontale = più campo ai lati, giocatori grandi come in ISS. */
            largo: Boolean = false,
            /** Replay (lavoro 107): telecamera imposta da fuori (null = quella scelta nelle opzioni). */
            telecamera: it.androcalcio.ui.Telecamera.Tipo? = null,
            /** Scena filmata (24/12: intro, ingresso, festa): inquadratura di [it.androcalcio.engine.Scena83K.CINEPRESA], solo stile 83Kfake; niente tabellone né radar. */
            cinepresa: FloatArray? = null,
            /** 24/12: soccorsi completi (barella vera, medici, ferito) per lo stile 83Kfake. */
            soccorsi: Soccorsi83K? = null,
            /** Chi tiene il pallone fra le mani (id del portiere; -999 = l'arbitro lo porta sotto il braccio; 0 = nessuno). */
            tiene: Long = 0L,
            /** Scena filmata: gli occhi seguono la palla. */
            guardano: Boolean = true,
            /** Gioco fermo (fischio, soccorsi): ci si rilassa. */
            giocoFermo: Boolean = false,
            /** Effetti speciali (null = scena senza partita). */
            segnali: SegnaliFx? = null) {
    // Corpi veri (24/12): nessuno attraversa nessuno, nei due stili. Le scene filmate hanno già i posti giusti
    val corpi = remember { it.androcalcio.engine.Corpi.Memoria() }
    @Suppress("NAME_SHADOWING") val omini = if (cinepresa != null || scenetta || allenamento || omini.size < 2) omini else distanzia(corpi, omini, bx, by, festa != null)
    // Stile 83Kfake (23/12): stessa partita, altro motore grafico; se non parte si torna da soli a retroHD
    if (it.androcalcio.ui.StilePartita.in83K && hud != null && !hud.stemmi && !allenamento) {
        if (cinepresa == null && !scenetta && it.androcalcio.ui.StilePartita.scenaSopra > 0) { Box((if (riempi) modifier.fillMaxSize() else modifier.fillMaxWidth().aspectRatio(256f / 224f)).background(Color(0xFF0A1020))); return }
        Campo83K(Quadro83K(omini, arbitro, bx, by, quota, hud, sera, tifo, festa, piazzato, lineeGuardalinee, attaccoCasa, telecamera, gestoArbitro, scenetta, cinepresa, soccorsi, tiene, guardano, giocoFermo, segnali), meteo, modifier, riempi)
        return
    }
    val fxMem = remember { it.androcalcio.engine.EffettiSpeciali.Memoria() }
    val fxScena = remember { arrayOfNulls<it.androcalcio.engine.EffettiSpeciali.Scena>(1) }
    val camBase = remember { it.androcalcio.engine.Prospettiva().also { c -> c.salta(focus?.x ?: bx, focus?.y ?: by) } }   // stile ISS Deluxe (lavoro 19)
    // Telecamere dei calci piazzati (Marco 07/12, come ISS): bassa e dietro il pallone, guarda la porta
    val camDx = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 24f, arretra = 15f, altezza = 7f, taglio = 0f, yaw = (Math.PI / 2).toFloat(), inseguimento = 0.2f) }
    val camSx = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 24f, arretra = 15f, altezza = 7f, taglio = 0f, yaw = (-Math.PI / 2).toFloat(), inseguimento = 0.2f) }
    // Telecamere della partita (miglioria 11): solo con le scritte della partita (hud); intro e schermate restano ISS
    val camTv = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 30f, distanza = 26f, altezza = 30f, taglio = 0f, inseguimento = 0.07f) }
    val camAlta = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 34f, distanza = 0f, altezza = 95f, taglio = 0f, inseguimento = 0.08f) }
    val camVicina = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 10f, distanza = 6f, altezza = 22f, inseguimento = 0.15f) }
    val camDietroDx = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 30f, arretra = 24f, altezza = 16f, taglio = 0f, yaw = (Math.PI / 2).toFloat(), inseguimento = 0.1f) }
    val camDietroSx = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 30f, arretra = 24f, altezza = 16f, taglio = 0f, yaw = (-Math.PI / 2).toFloat(), inseguimento = 0.1f) }
    // Stacco sulla curva in festa durante l'esultanza (22/12): bandieroni, fumogeni e megaschermi in primo piano
    val camCurva = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 34f, distanza = 4f, altezza = 15f, taglio = 0f, inseguimento = 0.05f).also { c -> c.salta(0.5f, 0.9f) } }
    // Telecamera bassa (22/12): esultanza e primo piano del replay, con tribune e megaschermi dietro i giocatori
    val camFesta = remember { it.androcalcio.engine.Prospettiva(vistaMetri = 14f, distanza = 4f, altezza = 7f, taglio = 0f, inseguimento = 0.1f).also { c -> c.salta(bx, by) } }
    val inCurva = festa != null && focus == null && tifo?.spettacolo != null && it.androcalcio.engine.Spettacolo.staccoCurva(festa.third)
    val bassa = focus == null && tifo?.spettacolo != null && (festa != null || telecamera == it.androcalcio.ui.Telecamera.Tipo.VICINA)
    val cam = if (inCurva) camCurva else if (bassa) camFesta else when (piazzato) {
        true -> camDx; false -> camSx
        null -> if (telecamera == null && (hud == null || festa != null || focus != null)) camBase else when (telecamera ?: it.androcalcio.ui.Telecamera.tipo) {
            it.androcalcio.ui.Telecamera.Tipo.ISS -> camBase
            it.androcalcio.ui.Telecamera.Tipo.TV -> camTv
            it.androcalcio.ui.Telecamera.Tipo.ALTA -> camAlta
            it.androcalcio.ui.Telecamera.Tipo.VICINA -> camVicina
            it.androcalcio.ui.Telecamera.Tipo.DIETRO -> if (attaccoCasa == false) camDietroSx else camDietroDx
        }
    }
    val focusOra = rememberUpdatedState(focus)
    val zoomOra = rememberUpdatedState(zoom)
    val palla = rememberUpdatedState(bx to by)
    val festaOra = rememberUpdatedState(festa)
    val spettacoloOra = rememberUpdatedState(tifo?.spettacolo != null)
    val fotogramma = remember { mutableLongStateOf(0L) }
    val animazioni = remember { Animazioni.Memoria() }   // corsa e gesti (lavoro 14b)
    val ctxFigure = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { FigureVista.carica(ctxFigure); BiagioFigure.carica(ctxFigure) } }   // giocatori nuovi (23/12)
    LaunchedEffect(Unit) {
        var prima = 0L
        while (true) { it.androcalcio.ui.PausaVera.attendi(); withFrameNanos { ns ->
            val dtc = if (prima == 0L) 1f / 60f else ((ns - prima) / 1e9f).coerceIn(0.001f, 0.05f); prima = ns
            val (x, y) = palla.value
            val f = festaOra.value
            val fo = focusOra.value
            if (f != null && fo == null) { camBase.zoomForzato = it.androcalcio.engine.Esultanza.zoom(f.third); camBase.segui(f.second.x, f.second.y, dtc) }   // dopo il gol: vicina al marcatore (lavoro 99)
            else if (fo != null) { camBase.zoomForzato = zoomOra.value; camBase.segui(fo.x, fo.y, dtc) }
            else { camBase.zoomForzato = null; camBase.mostraTribuna = spettacoloOra.value; camBase.segui(x, y, dtc) }
            if (f != null) camFesta.segui(f.second.x, f.second.y + 0.07f, dtc) else camFesta.segui(x, y + 0.07f, dtc)   // guarda poco oltre: tribune in alto, giocatori al centro
            camCurva.segui(0.5f + 0.18f * sin(ns / 2.6e9).toFloat(), 0.9f, dtc)
            // piazzati: guardano un punto tra il pallone e la porta
            camDx.segui(x + (1f - x) * 0.45f, y + (0.5f - y) * 0.45f, dtc)
            camSx.segui(x - x * 0.45f, y + (0.5f - y) * 0.45f, dtc)
            camTv.segui(x, y, dtc); camAlta.segui(x, y, dtc); camVicina.segui(x, y, dtc)
            // Dietro chi attacca: guarda un po' davanti alla palla, verso la porta attaccata
            camDietroDx.segui(x + 0.08f, y, dtc); camDietroSx.segui(x - 0.08f, y, dtc)
            fotogramma.longValue = ns
        } }
    }

    // Il campo ha sempre le proporzioni dello schermo di ISS; a tutto schermo resta centrato con bande nere
    androidx.compose.foundation.layout.BoxWithConstraints(if (riempi) modifier.fillMaxSize().background(Color.Black) else modifier.fillMaxWidth().aspectRatio(RAPPORTO),
        contentAlignment = Alignment.Center) {
    val interno = if (!riempi || !proporzioniIss) Modifier.fillMaxSize()
        else if (maxWidth / maxHeight > RAPPORTO) Modifier.fillMaxHeight().aspectRatio(RAPPORTO) else Modifier.fillMaxWidth().aspectRatio(RAPPORTO)
    val quotaRadar = if (largo) 1f / (maxWidth / maxHeight / RAPPORTO).coerceAtLeast(1f) else 1f   // radar: parte della larghezza
    Box(interno) {
    val pixel = remember { arrayOfNulls<androidx.compose.ui.graphics.ImageBitmap>(1) }
    val scia = remember { ArrayDeque<Triple<Float, Float, Float>>() }   // ultime posizioni della palla (scia dei tiri)
    val pennelloPixel = remember { androidx.compose.ui.graphics.drawscope.CanvasDrawScope() }
    Canvas(Modifier.fillMaxSize().clipToBounds()) {   // il campo non esce più dal riquadro
        // Pixel art come ISS Deluxe (07/12, foto di Marco): la scena si disegna a circa 256×224 e si ingrandisce a pixel netti
        // stessa quantità di pixel (circa 512×448) anche quando il riquadro non ha le proporzioni di ISS
        // riquadro "come ISS" dentro lo schermo: sullo schermo largo i pixel restano grandi come in ISS (lavoro 98)
        val bwPx = if (largo) minOf(size.width, size.height * RAPPORTO) else size.width
        val bhPx = if (largo) minOf(size.height, size.width / RAPPORTO) else size.height
        val kPix = kotlin.math.sqrt(bwPx * bhPx / (512f * 448f)).coerceAtLeast(1f)   // pixel art HD: doppio dello SNES (Marco 07/12)
        val lw = (size.width / kPix).toInt().coerceAtLeast(16); val lh = (size.height / kPix).toInt().coerceAtLeast(16)
        val img = pixel[0]?.takeIf { it.width == lw && it.height == lh } ?: androidx.compose.ui.graphics.ImageBitmap(lw, lh).also { pixel[0] = it }
        pennelloPixel.draw(this, layoutDirection, androidx.compose.ui.graphics.Canvas(img), Size(lw.toFloat(), lh.toFloat())) {
        val ns = fotogramma.longValue   // ridisegna a ogni passo della telecamera
        cam.schermo(size.width, size.height, largo)
        val largoK = if (largo) (size.width / minOf(size.width, size.height * RAPPORTO)).coerceAtLeast(1f) else 1f
        fun s(x: Float, y: Float, q: Float = 0f): Offset { val v = cam.proietta(x, y, q); return Offset(v.x, v.y) }
        fun metro(x: Float, y: Float) = cam.proietta(x, y).pxMetro   // pixel per metro in quel punto
        val scala = metro(0.5f + cam.tx / Falso3D.LUNGHEZZA, 0.5f + cam.ty / Falso3D.LARGHEZZA)
        if (allenamento) {
            drawRect(Color(0xFF2F5A26))
            // Centro sportivo (Marco 09/12): edifici costruiti in fondo, cantieri davanti
            if (strutture != null) edifici3D(cam, Migliorie.TUTTE
                .filter { m -> m.area == Migliorie.CENTRO || m.area == Migliorie.GIOVANILI }.map { m -> m.id }, strutture, -Falso3D.LARGHEZZA / 2 - 28f)
            if (cantieri.isNotEmpty()) cantieri3D(cam, cantieri, ns, -Falso3D.LARGHEZZA / 2 - 14f, 16f)
        }
        else if (cam.yaw == 0f) {
            tribuna(cam, ns, tifo)
            if (strutture != null) struttureStadio(cam, strutture, cantieri, ns)
            drawRect(Fuori, Offset(0f, s(0.5f, 1.04f).y), Size(size.width, size.height))
        } else drawRect(Fuori)   // telecamera in diagonale (07/12): intorno al campo solo prato più scuro
        strisce(::s, false)   // lavoro 98: solo strisce diagonali, come ISS
        grana(cam, scala, largoK)
        pratoRovinato3D(::s, prato, usura, pozze, neve)
        linee(::s, scala)
        if (cam.yaw != 0f) stadio3D(cam, ns, tifo)
        // Palla dentro la porta: si disegna prima di pali, traversa e rete, così resta dietro (Marco 07/12)
        val pallaInPorta = bx > 1f || bx < 0f
        if (caduta != null) {   // cerchio di caduta della palla alta (ISS): arancione, pulsa piano
            val pulsa = 0.85f + 0.15f * sin(ns / 120_000_000.0).toFloat()
            val c = Path()
            for (k in 0..20) {
                val a = k / 20.0 * 2 * PI
                val q = s(caduta.x + (0.9f * pulsa * cos(a)).toFloat() / Falso3D.LUNGHEZZA, caduta.y + (0.9f * pulsa * sin(a)).toFloat() / Falso3D.LARGHEZZA)
                if (k == 0) c.moveTo(q.x, q.y) else c.lineTo(q.x, q.y)
            }
            drawPath(c, Color(0xFFFF8A1E), style = Stroke(width = (metro(caduta.x, caduta.y) * 0.16f).coerceAtLeast(1.5f)))
        }
        if (schiuma != null && alfaSchiuma > 0f) {   // bomboletta dell'arbitro: segno sul pallone e linea davanti alla barriera
            val bianco = Color.White.copy(alpha = alfaSchiuma * 0.9f)
            val (px, py) = schiuma.pallone
            val arco = Path()
            for (k in 0..10) {
                val a = PI * (0.15 + 0.7 * k / 10.0)
                val q = s(px + (0.45f * cos(a)).toFloat() / Falso3D.LUNGHEZZA, py - (0.45f * sin(a)).toFloat() / Falso3D.LARGHEZZA)
                if (k == 0) arco.moveTo(q.x, q.y) else arco.lineTo(q.x, q.y)
            }
            drawPath(arco, bianco, style = Stroke(width = (metro(px, py) * 0.09f).coerceAtLeast(1.2f)))
            if (schiuma.fatta > 0f) {
                val (ax, ay) = schiuma.a; val (bx0, by0) = schiuma.b
                drawLine(bianco, s(ax, ay), s(ax + (bx0 - ax) * schiuma.fatta, ay + (by0 - ay) * schiuma.fatta),
                    (metro(ax, ay) * 0.14f).coerceAtLeast(1.5f), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
        }
        if (barella != null) {   // barella dei soccorsi: telo bianco con i due manici, sollevata quando la portano
            val (cx, cy, su) = barella
            val q = if (su) 0.75f else 0.12f
            val lx = 1.0f / Falso3D.LUNGHEZZA; val ly = 0.32f / Falso3D.LARGHEZZA
            val telo = Path().apply {
                val a = s(cx - lx, cy - ly, q); moveTo(a.x, a.y)
                s(cx + lx, cy - ly, q).let { lineTo(it.x, it.y) }
                s(cx + lx, cy + ly, q).let { lineTo(it.x, it.y) }
                s(cx - lx, cy + ly, q).let { lineTo(it.x, it.y) }
                close()
            }
            val u = metro(cx, cy)
            if (su) drawOval(Color.Black.copy(alpha = 0.25f), Offset(s(cx, cy).x - 1.1f * u, s(cx, cy).y - 0.2f * u), Size(2.2f * u, 0.4f * u))
            drawPath(telo, Color(0xFFF4F4F4))
            drawPath(telo, Color(0xFF8A1C1C), style = Stroke(width = (0.05f * u).coerceAtLeast(1f)))
            for (lato in listOf(-1f, 1f)) drawLine(Color(0xFF666666), s(cx - lx * 1.25f, cy + ly * lato, q), s(cx + lx * 1.25f, cy + ly * lato, q), (0.05f * u).coerceAtLeast(1f))
        }
        if (pallaInPorta) pallaFx(::s, bx, by, quota, metro(bx, by), neve > 0f || meteo == Meteo.Tempo.NEVE, fxMem)
        // 24/12: i fotografi oltre la porta (più in alto sullo schermo) si disegnano prima, così la porta li copre
        val fotografiOmini = if (!allenamento && it.androcalcio.ui.Grafica.livello >= 1) fotografiDietro() else emptyList()
        val oltre = fotografiOmini.filter { s(it.x, it.y).y < s(if (it.x < 0.5f) 0f else 1f, 0.5f).y }.map { it.id }.toHashSet()
        for (o in fotografiOmini.filter { it.id in oltre }.sortedBy { s(it.x, it.y).y }) {
            atletaHD(o, (o.x - 0.5f) * Falso3D.LUNGHEZZA, (o.y - 0.5f) * Falso3D.LARGHEZZA, cam, animazioni.st[o.id], sera)
            macchinaFoto(::s, o, metro(o.x, o.y), ns)
        }
        porta(::s, 0f, metro(0f, 0.5f), if (!reteCasaAttacca) rete else 0f)
        porta(::s, 1f, metro(1f, 0.5f), if (reteCasaAttacca) rete else 0f)
        if (it.androcalcio.ui.Grafica.livello >= 1) bandierine(::s, scala, vento)
        // Il buio della sera va sotto omini e palla, che restano ben visibili
        if (sera) luciSera3D()

        // Omini dal fondo verso lo schermo: chi è più in basso copre chi è dietro; più lontano = più piccolo
        val arb = Omino3D(arbitro.x, arbitro.y, Color(0xFFFFE23D), Color(0xFF111111), Color(0xFF111111),
            Color(0xFFF1C9A0), Color(0xFF3A2A1A), casa = false)
        // Animazioni: chiave = id del giocatore (o posto nella lista), arbitro a parte
        fun chiave(o: Omino3D, i: Int) = if (o === arb) -999L else if (o.id != 0L) o.id else -(i + 1L)
        // Guardalinee (uno per lato, seguono l'azione) e fotografi inginocchiati dietro le porte, come in ISS
        val extra = ArrayList<Omino3D>()
        if (!allenamento && !scenetta) {   // nella scenetta il guardalinee finiva addosso a Biagio
            extra += Omino3D(lineeGuardalinee?.first ?: (bx.coerceIn(0.52f, 0.97f)), 1.012f, Color(0xFFFFE23D), Color(0xFF111111), Color(0xFF111111), Color(0xFFE8B98F), Color(0xFF3A2A1A), casa = false, id = -801L)
            extra += Omino3D(lineeGuardalinee?.second ?: (bx.coerceIn(0.03f, 0.48f)), -0.012f, Color(0xFFFFE23D), Color(0xFF111111), Color(0xFF111111), Color(0xFFC68B5E), Color(0xFF111111), casa = false, id = -802L)
            extra += fotografiOmini
        }
        // Panchine vive (22/12): allenatori nell'area tecnica e riserve sedute, sul lato lontano davanti ai cartelloni
        val sp0 = tifo?.spettacolo
        if (!allenamento && sp0 != null && it.androcalcio.ui.Grafica.livello >= 1) {
            panchine(cam)
            extra += genteInPanchina(sp0, tifo, System.nanoTime(), it.androcalcio.ui.Grafica.livello)
        }
        // Biagio (23/12): comparsata a bordo campo, col quarto uomo che lo rincorre
        val biagio = if (scenetta) BiagioScenetta.ora else null   // 24/12, richiesta di Marco: le scenette stanno solo nell'intro, mai in partita
        biagio?.quarto?.let { q ->
            extra += Omino3D(q.x, q.y, Color(0xFF1A1D26), Color(0xFFE8E8E8), Color(0xFF14161C), Color(0xFFE8B98F), Color(0xFF6B6B72), casa = false, id = -890L,
                forza = q.gesto, forzaT = q.t)
        }
        if (biagio != null) extra += biagio.addetti()
        // Coni del campo di allenamento
        for (c in coni) {
            val p = s(c.x, c.y); val r = metro(c.x, c.y) * 0.18f
            val cono = Path().apply { moveTo(p.x, p.y - r * 2.4f); lineTo(p.x + r, p.y); lineTo(p.x - r, p.y); close() }
            drawPath(cono, Color(0xFFFF6D00)); drawLine(Color.White, Offset(p.x - r * 0.5f, p.y - r * 1.1f), Offset(p.x + r * 0.5f, p.y - r * 1.1f), (r * 0.3f).coerceAtLeast(1f))
        }
        val elenco = omini + arb + extra
        val dt = if (animazioni.ultimoNs == 0L) 0f else (ns - animazioni.ultimoNs) / 1e9f
        if (ns != animazioni.ultimoNs) {
            Animazioni.aggiorna(animazioni, elenco.mapIndexed { i, o ->
                Animazioni.Giocatore(chiave(o, i), o.x * Falso3D.LUNGHEZZA, o.y * Falso3D.LARGHEZZA, o.casa, o.ruolo == "P", attivo = o !== arb && (o.id == 0L || o.id > -800L), verso = o.verso, guarda = o.marca)
            }, bx * Falso3D.LUNGHEZZA, by * Falso3D.LARGHEZZA, dt, quota.coerceIn(0f, 1f) * QUOTA_MAX)
            animazioni.ultimoNs = ns
            // Fango (22/12): col campo pesante ci si sporca correndo, molto di più scivolando o tuffandosi
            val terra = when (prato) { Meteo.Campo.PESSIMO -> 1f; Meteo.Campo.PESANTE -> 0.65f; else -> if (meteo == Meteo.Tempo.PIOGGIA) 0.4f else 0f }
            if (hud != null && terra > 0f) for (o in omini) if (o.id > 0L) {
                val giu = o.forza == Animazioni.Gesto.SCIVOLATA || o.forza == Animazioni.Gesto.TUFFO || o.forza == Animazioni.Gesto.INCIAMPO
                FangoPartita.sporca(o.id, terra * dt * (if (giu) 0.22f else 0.0016f))
            }
            // Effetti speciali (24/12): stesso motore di 83Kfake
            if (segnali != null && hud != null && it.androcalcio.ui.EffettiScelti.attivi) {
                val sc = scenaFx(segnali, omini, animazioni.st, bx, by, quota.coerceIn(0f, 1f) * QUOTA_MAX, dt, arbitro, gestoArbitro, festa, piazzato != null, tiene != 0L,
                    tifo?.coloriCasa ?: (Color(hud.casa.colorPrimary) to Color(hud.casa.colorSecondary)))
                it.androcalcio.engine.EffettiSpeciali.passo(fxMem, sc); fxScena[0] = sc
            } else if (fxScena[0] != null) { fxMem.azzera(); fxScena[0] = null }
            if (hud != null) RegistroAzione.passo(ns, omini, bx, by, quota, festa?.third)
            // Rumore del tocco di palla (passaggi e tiri), come in ISS
            if (animazioni.calci > 0) it.androcalcio.engine.Suoni.campo.suona(it.androcalcio.engine.Suoni.Effetto.TOCCO)
        }
        val chiavi = elenco.withIndex().associate { (i, o) -> o to chiave(o, i) }
        val tutti = elenco.sortedBy { s(it.x, it.y).y }
        if (biagio != null && biagio.y > 0.5f) biagioInCampo(biagio, cam)
        // Scia della palla sui tiri forti e sui lanci
        scia.addLast(Triple(bx, by, quota)); while (scia.size > 9) scia.removeFirst()
        if (animazioni.bv > 13f) scia.forEachIndexed { i, (x, y, q) ->
            val p = s(x, y, q.coerceIn(0f, 1f) * QUOTA_MAX + 0.3f)
            drawCircle(Color.White.copy(alpha = 0.06f + 0.05f * i), metro(x, y) * 0.3f * (i + 1) / scia.size, p)
        }
        val pallaTerra = s(bx, by)
        var pallaDisegnata = pallaInPorta
        val conPalla = omini.minByOrNull { hypot(it.x - bx, it.y - by) }
        val marcatore = conPalla?.let { c -> omini.filter { it.casa != c.casa && it.ruolo != "P" }
            .minByOrNull { hypot((it.x - c.x) * Falso3D.LUNGHEZZA, (it.y - c.y) * Falso3D.LARGHEZZA) }
            ?.takeIf { hypot((it.x - c.x) * Falso3D.LUNGHEZZA, (it.y - c.y) * Falso3D.LARGHEZZA) < 9f } }
        for (o in tutti) {
            if (o.id in oltre) continue
            val piedi = s(o.x, o.y)
            val px = metro(o.x, o.y) * 0.11f   // 17 unità ≈ 1,9 m
            if (!pallaDisegnata && pallaTerra.y < piedi.y) { pallaFx(::s, bx, by, quota, metro(bx, by), neve > 0f || meteo == Meteo.Tempo.NEVE, fxMem); pallaDisegnata = true }
            // Anello arancione sotto chi ha la palla, come in ISS
            if (o === conPalla && hypot((o.x - bx) * Falso3D.LUNGHEZZA, (o.y - by) * Falso3D.LARGHEZZA) < 3f) anello(piedi, AnelloPalla, px)
            // Secondo anello sotto il difensore che va sul portatore, come in ISS
            if (o === marcatore) anello(piedi, AnelloDifesa, px)
            // Direzione del tuffo sullo schermo: lungo la linea di porta (che in prospettiva è inclinata)
            val dirTuffo = if (o.forza == Animazioni.Gesto.TUFFO) {
                val a = s(o.x, o.y); val b = s(o.x, o.y + 0.03f * o.forzaLato)
                val l = hypot(b.x - a.x, b.y - a.y).coerceAtLeast(0.001f); Offset((b.x - a.x) / l, (b.y - a.y) / l)
            } else null
            val ombraPalla = conPalla != null && o !== conPalla && o.casa != conPalla.casa &&
                hypot((o.x - bx) * Falso3D.LUNGHEZZA, (o.y - by) * Falso3D.LARGHEZZA) < 14f
            val oo = if (ombraPalla && !o.attesa) o.copy(attesa = true) else o
            // Giocatore HD in 3D (07/12), anche il tuffo del portiere
            @Suppress("UNUSED_VARIABLE") val dt0 = dirTuffo
            val pazzo = fxScena[0]?.assurda == true
            val o1 = if (!pazzo) oo else oo.copy(corpo = if (o === arb) it.androcalcio.engine.EffettiSpeciali.ARBITRO else fxMem.corpi[o.id] ?: 1f, testa = it.androcalcio.engine.EffettiSpeciali.TESTONE * (fxMem.teste[o.id] ?: 1f))
            atletaHD(if (hud != null && o.id > 0L) FangoPartita.di(o.id).let { f -> if (f > 0.03f) o1.copy(sporco = f) else o1 } else o1, (o.x - 0.5f) * Falso3D.LUNGHEZZA, (o.y - 0.5f) * Falso3D.LARGHEZZA, cam, animazioni.st[chiavi[o]], sera)
            if (o.id in -829L..-810L) {
                macchinaFoto(::s, o, metro(o.x, o.y), ns)
            } else if (o === arb && gestoArbitro != it.androcalcio.engine.Arbitri.Gesto.NESSUNO && gestoArbitro != it.androcalcio.engine.Arbitri.Gesto.VAR) {
                // Arbitro (07/12): braccio alzato col fischio, cartellino giallo o rosso mostrato in alto, braccio teso per la punizione
                val u = metro(o.x, o.y)
                val spalla = s(o.x + 0.003f, o.y, 1.45f)
                if (gestoArbitro == it.androcalcio.engine.Arbitri.Gesto.VANTAGGIO || gestoArbitro == it.androcalcio.engine.Arbitri.Gesto.CALMA) {   // due braccia avanti: si gioca! / state calmi
                    val z2 = if (gestoArbitro == it.androcalcio.engine.Arbitri.Gesto.CALMA) 1.15f + 0.1f * sin(ns / 1e8f) else 1.4f
                    val m2 = s(o.x + 0.009f, o.y, z2)
                    drawLine(Color(0xFF111111), spalla, m2, (0.13f * u).coerceAtLeast(1.5f)); drawCircle(Color(0xFFF1C9A0), (0.07f * u).coerceAtLeast(1f), m2)
                }
                val mano = when (gestoArbitro) {
                    it.androcalcio.engine.Arbitri.Gesto.VANTAGGIO, it.androcalcio.engine.Arbitri.Gesto.CALMA -> s(o.x - 0.009f, o.y, 1.3f)
                    it.androcalcio.engine.Arbitri.Gesto.PUNIZIONE -> s(o.x + 0.012f, o.y, 2.0f)
                    else -> s(o.x + 0.004f, o.y, 2.25f)
                }
                drawLine(Color(0xFF111111), spalla, mano, (0.13f * u).coerceAtLeast(1.5f))
                drawCircle(Color(0xFFF1C9A0), (0.07f * u).coerceAtLeast(1f), mano)
                val carta = when (gestoArbitro) {
                    it.androcalcio.engine.Arbitri.Gesto.GIALLO -> Color(0xFFFFE600)
                    it.androcalcio.engine.Arbitri.Gesto.ROSSO -> Color(0xFFE00000)
                    else -> null
                }
                if (carta != null) {
                    drawRect(carta, Offset(mano.x - 0.09f * u, mano.y - 0.32f * u), Size(0.18f * u, 0.26f * u))
                    drawRect(Color.Black, Offset(mano.x - 0.09f * u, mano.y - 0.32f * u), Size(0.18f * u, 0.26f * u),
                        style = androidx.compose.ui.graphics.drawscope.Stroke((0.025f * u).coerceAtLeast(1f)))
                }
            } else if (o.id == -801L || o.id == -802L) {   // guardalinee: bandierina rossa e gialla (alzata sul fuorigioco)
                val su = (o.id == -801L && bandiera == 1) || (o.id == -802L && bandiera == 2)
                val sventola = if (su) sin(ns / 60_000_000.0).toFloat() * 0.06f else 0f
                val m0 = s(o.x + 0.004f, o.y, if (su) 1.5f else 1.0f); val m1 = s(o.x + 0.004f + sventola * 0.05f, o.y, if (su) 2.5f else 1.55f); val u = metro(o.x, o.y)
                drawLine(Color(0xFFDDDDDD), m0, m1, (0.04f * u).coerceAtLeast(1f))
                drawRect(Color(0xFFE53935), Offset(m1.x, m1.y), Size(0.22f * u, 0.15f * u))
                drawRect(Color(0xFFFFEB3B), Offset(m1.x, m1.y + 0.075f * u), Size(0.22f * u, 0.075f * u))
            }
        }
        if (!pallaDisegnata) pallaFx(::s, bx, by, quota, metro(bx, by), neve > 0f || meteo == Meteo.Tempo.NEVE, fxMem)
        if (scrittaArbitro != null) {   // punizione: passi contati e distanza sopra la testa dell'arbitro
            val q = s(arbitro.x, arbitro.y, 2.7f)
            val testo = if (it.androcalcio.ui.Lingua.inglese) it.androcalcio.ui.Traduzioni.en(scrittaArbitro) else scrittaArbitro
            val pen = android.graphics.Paint().apply {
                isAntiAlias = true; textSize = (metro(arbitro.x, arbitro.y) * 0.7f).coerceIn(22f, 54f)
                typeface = android.graphics.Typeface.DEFAULT_BOLD; textAlign = android.graphics.Paint.Align.CENTER
            }
            val larg = pen.measureText(testo)
            drawRect(Color.Black.copy(alpha = 0.6f), Offset(q.x - larg / 2f - 6f, q.y - pen.textSize), Size(larg + 12f, pen.textSize * 1.25f))
            pen.color = android.graphics.Color.WHITE
            drawContext.canvas.nativeCanvas.drawText(testo, q.x, q.y, pen)
        }
        festa?.let { (tipo, dove, t) ->   // lavoro 107: oggetti dalla 2ª fase, scritta nel finale
            val e0 = it.androcalcio.engine.Esultanza.FINE_CORSA; val e1 = it.androcalcio.engine.Esultanza.FINE_ARRIVO
            if (t >= e0) scenaEsultanza(tipo, s(dove.x, dove.y), metro(dove.x, dove.y) * 0.11f * 17f, t - e0)
            if (t >= e1) scrittaEsultanza(tipo.scritta, t - e1, tipo.extra == it.androcalcio.engine.Esultanza.Extra.RETRO)
        }
        if (biagio != null && biagio.y <= 0.5f) biagioInCampo(biagio, cam)
        if (biagio != null) biagioSopra(biagio, cam) { i -> animazioni.st[-891L - i]?.mano }
        tifo?.spettacolo?.let { sp -> if (cam.yaw == 0f && !allenamento) fumoInCampo(cam, sp, tifo, System.nanoTime(), it.androcalcio.ui.Grafica.livello) }
        fxScena[0]?.let { sc -> effettiVista(fxMem, sc, ::s, ::metro) }
        cielo3D(meteo, ns, scala)
        if (hud != null) radar(omini, bx, by, size.width / largoK)
        }
        drawImage(img, dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
            filterQuality = androidx.compose.ui.graphics.FilterQuality.None)
    }
    if (hud != null) Scritte3D(hud, quotaRadar, omini.filter { it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) },
        omini.filter { !it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) })
    if (hud != null) ScritteGol(hud, festa)
    }
    }
}

/** Scritta GOAL e risultato dopo il gol: uguali nei due stili di partita. */
@Composable
internal fun BoxScope.ScritteGol(hud: Hud3D, festa: Triple<it.androcalcio.engine.Esultanza.Tipo, Offset, Float>?) {
    // Scritta GOAL come nel video di ISS Deluxe (07/12): fascia azzurra trasparente, lettere che cambiano colore,
    // sotto il nome del marcatore e i suoi gol nella partita; poi il risultato grande
    // Lavoro 99: fasce piccole in alto, sotto il tabellone, così chi esulta si vede tutto
    val sottoTabellone = (30f * hud.scala).dp
    if (festa != null && festa.third < 2.8f) {
        val t = festa.third
        val entra = (t / 0.25f).coerceIn(0f, 1f)
        Box(Modifier.align(Alignment.TopCenter).padding(top = sottoTabellone).fillMaxWidth(0.62f).offset(x = (260f * (1f - entra)).dp)
            .background(Color(0xFF9CC3E6).copy(alpha = 0.55f)).padding(vertical = 2.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TestoIss("GOAL", 30f, arcobaleno = t)
                hud.gol?.let { (nome, n, tipo) ->
                    Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TestoIss(nome, 10f); TestoIss("$n GOAL", 10f)
                    }
                    if (tipo != null) TestoIss(tipo, 9f, Color(0xFFFFE23D), Modifier.padding(top = 1.dp))
                }
            }
        }
    } else if (festa != null && festa.third < 4.6f)
        Box(Modifier.align(Alignment.TopCenter).padding(top = sottoTabellone).fillMaxWidth(0.4f).background(Color(0xFF8DB4D8).copy(alpha = 0.6f))
            .padding(vertical = 3.dp), contentAlignment = Alignment.Center) {
            TestoIss("${hud.golCasa} - ${hud.golOspiti}", 18f)
        }
}

/** Colori della scritta GOAL che cambia colore (video di ISS Deluxe). */
private val ArcobalenoIss = listOf(Color(0xFFFFD21F), Color(0xFFE8233A), Color(0xFFD62BD0), Color(0xFFFF7A1A), Color(0xFF9B2BE8), Color(0xFFFFF07A))

/** Testo stile ISS: bianco pieno con bordo viola. */
private val ViolaIss = Color(0xFF3A1FA8)
@Composable
private fun TestoIss(t: String, dim: Float, colore: Color = Color.White, mod: Modifier = Modifier, arcobaleno: Float? = null) {
    // Carattere pixel 5×7 come in ISS Deluxe (07/12): ogni lettera è disegnata a quadretti con il bordo viola
    val testo = (if (it.androcalcio.ui.Lingua.inglese) it.androcalcio.ui.Traduzioni.en(t) else t).uppercase()
    val px = with(androidx.compose.ui.platform.LocalDensity.current) { (dim * 0.13f).dp.toPx() }
    val larg = with(androidx.compose.ui.platform.LocalDensity.current) { (testo.length * 6 * px + 2 * px).toDp() }
    val alt = with(androidx.compose.ui.platform.LocalDensity.current) { (9 * px).toDp() }
    Canvas(mod.size(larg, alt)) {
        fun lettere(dx: Float, dy: Float, col: Color?) {
            testo.forEachIndexed { n, ch ->
                val g = PixelFont.glifo(ch)
                for (r in 0 until 7) for (c in 0 until 5) if (g[r][c] == '#') {
                    // Arcobaleno (scritta GOAL di ISS): ogni lettera ha il suo colore, con una sfumatura dall'alto in basso, e i colori scorrono
                    val cc = col ?: ArcobalenoIss[(n + ((arcobaleno ?: 0f) * 7f).toInt()) % ArcobalenoIss.size].let { b ->
                        androidx.compose.ui.graphics.lerp(b, Color.White, (0.35f - r * 0.08f).coerceAtLeast(0f)) }
                    drawRect(cc, Offset(px + (n * 6 + c) * px + dx, px + r * px + dy), Size(px + 0.5f, px + 0.5f))
                }
            }
        }
        for ((ox, oy) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, 1 to 1, -1 to 1)) lettere(ox * px * 0.8f, oy * px * 0.8f, ViolaIss)
        lettere(0f, 0f, if (arcobaleno != null) null else colore)
    }
}

private fun sigla(r: String) = when (r) { "P" -> "POR"; "D" -> "DIF"; "C" -> "CEN"; "A" -> "ATT"; else -> r.uppercase() }

/**
 * Scritte stile ISS Deluxe (lavoro 19): in alto bandiere con il nome sotto e punteggio grande, a destra tempo e minuto;
 * in basso due fasce azzurre con il giocatore più vicino alla palla di ogni squadra (il radar sta in mezzo, nel Canvas).
 */
@Composable
internal fun BoxScope.Scritte3D(hud0: Hud3D, quotaRadar: Float, vicinoCasa: Omino3D?, vicinoOspiti: Omino3D?) {
    // Lavoro 98 (foto ISS di Marco): scritte, bandiere e radar a metà grandezza
    val hud = hud0.copy(scala = hud0.scala * META)
    Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hud.stemmi) Crest(hud.casa, (30 * hud.scala).dp) else FlagBox(hud.casa.nazione, Modifier.size((34 * hud.scala).dp, (22 * hud.scala).dp))
                TestoIss(hud.casa.shortName.uppercase(), 11f * hud.scala)
            }
            TestoIss("${hud.golCasa}-${hud.golOspiti}", 26f * hud.scala)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hud.stemmi) Crest(hud.ospiti, (30 * hud.scala).dp) else FlagBox(hud.ospiti.nazione, Modifier.size((34 * hud.scala).dp, (22 * hud.scala).dp))
                TestoIss(hud.ospiti.shortName.uppercase(), 11f * hud.scala)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Icona del tempo di gioco: spicchio che si riempie nel tempo, con 1 o 2
            val min = hud.minuto.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
            val secondo = min > 45
            val frazione = ((if (secondo) min - 45 else min) / 45f).coerceIn(0f, 1f)
            Box(Modifier.size((24 * hud.scala).dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(ViolaIss)
                    drawArc(Color(0xFFFFD23D), -90f, 360f * frazione, true)
                    drawCircle(Color.White, style = Stroke(width = 2.5f))
                }
                TestoIss(if (secondo) "2" else "1", 11f * hud.scala)
            }
            Text(hud.meteo, fontSize = (13 * hud.scala).sp)
            TestoIss(hud.minuto, 20f * hud.scala)
        }
    }
    // In basso: fasce azzurre con nome, ruolo e numero dei due giocatori più vicini alla palla
    val qr = (QUOTA_RADAR * quotaRadar * 1.08f).coerceIn(0.05f, 0.5f)   // posto del radar, un po' più largo del radar
    Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = 3.dp), verticalAlignment = Alignment.Bottom) {
        Fascia(vicinoCasa, hud, Modifier.weight((1f - qr) / 2f), Alignment.End)
        Box(Modifier.weight(qr))
        Fascia(vicinoOspiti, hud, Modifier.weight((1f - qr) / 2f), Alignment.Start)
    }
    // Scritta grande al centro per 2,5 secondi (non all'apertura, solo per gli eventi nuovi)
    val primo = remember { hud.scritta?.first }
    var righe by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(hud.scritta?.first) {
        val s = hud.scritta ?: return@LaunchedEffect
        if (s.first == primo) return@LaunchedEffect
        righe = s.second; delay(2500); righe = null
    }
    righe?.let { r ->
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            r.forEach { riga ->
                val col = when (riga) { "GOL!", "AMMONITO" -> Color(0xFFFFE23D); "ESPULSO" -> Color(0xFFFF3B3B); else -> Color.White }
                TestoIss(riga, (if (riga == "GOL!") 48f else 30f) * META, col)
            }
        }
    }
}

@Composable
private fun Fascia(o: Omino3D?, hud: Hud3D, mod: Modifier, lato: Alignment.Horizontal) {
    val k = hud.scala   // già a metà (lavoro 98)
    Box(mod.padding(horizontal = 3.dp)) {
        if (o == null || o.nome.isEmpty()) return@Box
        Column(Modifier.fillMaxWidth().background(Color(0xFF8DB4D8).copy(alpha = 0.55f)).padding(horizontal = 5.dp, vertical = 1.dp),
            horizontalAlignment = lato) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                TestoIss(o.nome.substringAfterLast(' ').replaceFirstChar { it.uppercase() }, 18f * k)
                when (hud.cartellini[o.id]) {
                    1 -> Box(Modifier.size((8 * k).dp, (11 * k).dp).background(Color(0xFFFFE23D)))
                    2 -> Box(Modifier.size((8 * k).dp, (11 * k).dp).background(Color(0xFFE53935)))
                    else -> {}
                }
            }
            TestoIss("${sigla(o.ruolo)}  ${o.num}", 11f * k)
        }
    }
}

private val PelliTifo = listOf(Color(0xFFE8B98F), Color(0xFFC68B5E), Color(0xFFF1C9A0), Color(0xFF8D5A3B))
private val NeutriTifo = listOf(Color(0xFF4A5578), Color(0xFFB9BDCB), Color(0xFF8C6A3C), Color(0xFF35507E), Color(0xFF2C3550), Color(0xFF6C757D))

/** Tribuna sul lato lontano e cielo, stile PES: muro di pubblico a puntini colorati, con piccoli flash. */
private fun DrawScope.tribuna(cam: it.androcalcio.engine.Prospettiva, ns: Long, tifo: TifoVista? = null) {
    val ora = System.nanoTime()
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1A3A), Color(0xFF26375F))))
    val L = Falso3D.LUNGHEZZA / 2; val y0 = Falso3D.LARGHEZZA / 2 + 6f
    // Gradoni: 10 file che salgono e si allontanano. Di lato la x sullo schermo è lineare: basta una proiezione per fila,
    // e le file sopra il bordo dello schermo non si calcolano (22/12).
    val colori = NeutriTifo
    val fase = (ns / 90_000_000L).toInt()
    val sp = tifo?.spettacolo
    for (r in 9 downTo -1) {   // la fila −1 è subito dietro ai cartelloni
        val yy = y0 + r * 1.6f; val z = 1.2f + r * 1.1f
        val a = cam.metri(-L - 12f, yy, z)
        if (a.y < 0f) continue
        val a2 = cam.metri(-L - 12f, yy + 1.6f, z + 1.1f)
        val alto = (a.y - a2.y).coerceAtLeast(2f)
        drawRect(if (r % 2 == 0) Color(0xFF1C2541) else Color(0xFF18203A), Offset(0f, a2.y), Size(size.width, alto + 1f))
        val passo = 1.05f
        val q = cam.metri(0f, yy + 0.8f, z + 0.5f)
        val lato = q.pxMetro * 0.62f
        val sfalsa = if (r % 2 == 0) 0f else 0.5f   // file sfalsate, come i posti veri
        var i = Math.floor(((-10f - q.x) / q.pxMetro / passo).toDouble()).toInt()
        val fine = ((size.width + 10f - q.x) / q.pxMetro / passo).toInt()
        while (i <= fine) {
            val mx = (i + sfalsa) * passo
            val px = q.x + mx * q.pxMetro
            val k = (i * 7 + r * 13).let { if (it < 0) -it else it }
            if (tifo == null) drawRect(if ((k + fase) % 97 == 0) Color.White else colori[k % colori.size], Offset(px - lato / 2, q.y - lato), Size(lato, lato * 1.3f))
            else {
                val ospite = mx > TifoVista.OSPITI_DA_METRI
                val carta = if (sp == null || ospite || tifo.vuoto(false, k)) null else sp.cartoncino(mx, r, 10, passo, ora, tifo.coloriCasa)
                if (carta != null) {   // cartoncino della coreografia, tenuto sopra la testa
                    val su = tifo.salto(false, ((mx + L) / (2 * L)).coerceIn(0f, 1f), k, ora) * lato * 0.4f
                    drawRect(carta, Offset(px - q.pxMetro * 0.52f, q.y - lato * 2f - su), Size(q.pxMetro * 1.04f, lato * 2.1f))
                    drawRect(Color(0x33000000), Offset(px - q.pxMetro * 0.52f, q.y - lato * 0.15f - su), Size(q.pxMetro * 1.04f, lato * 0.25f))
                } else tifoso3D(tifo, ospite, ((mx + L) / (2 * L)).coerceIn(0f, 1f), k, fase, ora, px, q.y, lato, colori, testa = true)
            }
            i++
        }
    }
    if (sp != null) spettacolo(Fianco(cam, 0f, Falso3D.LARGHEZZA / 2, 1f, 0f, 0f, 1f, L + 4f), sp, tifo, ora, it.androcalcio.ui.Grafica.livello, schermi = true)
    // Cartelloni pubblicitari a bordo campo
    val c0 = cam.metri(-L - 5f, Falso3D.LARGHEZZA / 2 + 3f, 0f); val c1 = cam.metri(-L - 5f, Falso3D.LARGHEZZA / 2 + 3f, 1f)
    drawRect(Color(0xFF0D47A1), Offset(0f, c1.y), Size(size.width, (c0.y - c1.y).coerceAtLeast(2f)))
    var mx = cam.tx - 50f; mx -= mx % 8f
    while (mx < cam.tx + 50f) {
        val p0 = cam.metri(mx, Falso3D.LARGHEZZA / 2 + 3f, 0.05f); val p1 = cam.metri(mx + 7.6f, Falso3D.LARGHEZZA / 2 + 3f, 1.15f)
        cartellone(kotlin.math.abs((mx / 8f).toInt()), p0.x, p1.y, p1.x - p0.x, (p0.y - p1.y).coerceAtLeast(4f))
        mx += 8f
    }
}

/** Radar stile ISS in basso al centro: riquadro azzurro trasparente, linee a puntini, quadratini blu e rossi. */
internal fun DrawScope.radar(omini: List<Omino3D>, bx: Float, by: Float, larghezzaIss: Float) {
    val rw = larghezzaIss * QUOTA_RADAR   // lavoro 98: metà di prima (era 0,30)
    val rh = rw * Falso3D.LARGHEZZA / Falso3D.LUNGHEZZA
    val o = Offset((size.width - rw) / 2, size.height - rh - size.height * 0.012f)
    drawRect(Color(0xFF8DB4D8).copy(alpha = 0.55f), o, Size(rw, rh))
    val tratto = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(3f, 4f))
    val lin = Stroke(width = 1f, pathEffect = tratto)
    val bianco = Color.White.copy(alpha = 0.9f)
    drawRect(bianco, o, Size(rw, rh), style = lin)
    drawLine(bianco, Offset(o.x + rw / 2, o.y), Offset(o.x + rw / 2, o.y + rh), 1f, pathEffect = tratto)
    drawCircle(bianco, rh * 9.15f / Falso3D.LARGHEZZA, Offset(o.x + rw / 2, o.y + rh / 2), style = lin)
    val aw = rw * 16.5f / Falso3D.LUNGHEZZA; val ah = rh * 40.3f / Falso3D.LARGHEZZA
    drawRect(bianco, Offset(o.x, o.y + (rh - ah) / 2), Size(aw, ah), style = lin)
    drawRect(bianco, Offset(o.x + rw - aw, o.y + (rh - ah) / 2), Size(aw, ah), style = lin)
    val q = (rw * 0.034f).coerceAtLeast(1.2f)
    for (g in omini) drawCircle(if (g.casa) Color(0xFF1F3BFF) else Color(0xFFE52B2B), q * 0.6f, Offset(o.x + g.x * rw, o.y + g.y * rh))
    drawCircle(Color.Black, q * 0.8f, Offset(o.x + bx * rw, o.y + by * rh))
    drawCircle(Color.White, q * 0.55f, Offset(o.x + bx * rw, o.y + by * rh))
}

private typealias Proietta = (Float, Float, Float) -> Offset

private fun DrawScope.quad(a: Offset, b: Offset, c: Offset, d: Offset, col: Color) {
    val p = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
    drawPath(p, col)
}

/** Prato a strisce trasversali: con la telecamera ISS escono in diagonale, parallele alla metà campo. */
private fun DrawScope.strisce(s: Proietta, scacchi: Boolean = true) {
    val n = 20
    for (i in 0 until n) {
        val x0 = i / n.toFloat(); val x1 = (i + 1) / n.toFloat()
        quad(s(x0, 0f, 0f), s(x1, 0f, 0f), s(x1, 1f, 0f), s(x0, 1f, 0f), if (i % 2 == 0) ErbaA else ErbaB)
    }
    // Fasce lungo il campo, una si' e una no: con le strisce trasversali fanno gli scacchi di ISS
    val m = 12
    if (scacchi) for (j in 0 until m step 2) {
        val y0 = j / m.toFloat(); val y1 = (j + 1) / m.toFloat()
        quad(s(0f, y0, 0f), s(1f, y0, 0f), s(1f, y1, 0f), s(0f, y1, 0f), Color.Black.copy(alpha = 0.11f))
    }
}

/** Grana dell'erba: puntini chiari e scuri fissi sul terreno (si muovono col campo), solo intorno alla telecamera. */
private fun DrawScope.grana(cam: it.androcalcio.engine.Prospettiva, scala: Float, largoK: Float = 1f) {
    // Lavoro 98: grana più fine e fitta (puntini di 1 pixel ogni mezzo metro), come il prato di ISS
    val chiari = ArrayList<Offset>(4000); val scuri = ArrayList<Offset>(4000)
    val passo = 0.55f
    val mezzoX = 34f * largoK
    val L = Falso3D.LUNGHEZZA / 2; val W = Falso3D.LARGHEZZA / 2
    if (cam.yaw == 0f) {
        // Telecamera di lato (22/12): per ogni riga di prato la proiezione è lineare in x, quindi si calcolano solo
        // i punti dentro lo schermo (prima circa 13.000 proiezioni a fotogramma, quasi tutte fuori)
        for (j in Math.ceil(-W / passo.toDouble()).toInt()..(W / passo).toInt()) {
            val y = j * passo
            val p0 = cam.metri(0f, y, 0f)
            if (p0.y < -4f || p0.y > size.height + p0.pxMetro) continue
            val p1 = cam.metri(0f, y + passo, 0f)
            val i0 = Math.ceil(maxOf(-L, -p0.x / p0.pxMetro - 1f) / passo.toDouble()).toInt()
            val i1 = (minOf(L, (size.width - p0.x) / p0.pxMetro + 1f) / passo).toInt()
            for (i in i0..i1) {
                val x = i * passo
                val k = ((x * 13.1f).toInt() * 73856093) xor ((y * 10.3f).toInt() * 19349663)
                val r = Math.floorMod(k, 7)
                if (r >= 3) continue
                val fy = Math.floorMod(k shr 9, 100) / 100f
                val px = p0.pxMetro + (p1.pxMetro - p0.pxMetro) * fy
                val sx = p0.x + (p1.x - p0.x) * fy + (x + Math.floorMod(k shr 4, 100) / 100f * passo) * px
                val sy = p0.y + (p1.y - p0.y) * fy
                if (sx in 0f..size.width && sy in 0f..size.height) (if (r == 0) chiari else scuri).add(Offset(sx, sy))
            }
        }
    } else {
    var x = ((cam.tx - mezzoX) / passo).toInt() * passo
    while (x < cam.tx + mezzoX) {
        var y = ((cam.ty - 30f) / passo).toInt() * passo
        while (y < cam.ty + 30f) {
            if (x in -L..L && y in -W..W) {
                val k = ((x * 13.1f).toInt() * 73856093) xor ((y * 10.3f).toInt() * 19349663)
                val r = Math.floorMod(k, 7)
                val sx = Math.floorMod(k shr 4, 100) / 100f * passo; val sy = Math.floorMod(k shr 9, 100) / 100f * passo
                if (r < 3) {
                    val p = cam.metri(x + sx, y + sy, 0f)
                    if (p.x in 0f..size.width && p.y in 0f..size.height) (if (r == 0) chiari else scuri).add(Offset(p.x, p.y))
                }
            }
            y += passo
        }
        x += passo
    }
    }
    val w = (scala * 0.06f).coerceAtLeast(1f)
    drawPoints(chiari, androidx.compose.ui.graphics.PointMode.Points, GranaChiara, w, StrokeCap.Square)
    drawPoints(scuri, androidx.compose.ui.graphics.PointMode.Points, GranaScura, w, StrokeCap.Square)
}

/** Macchia rotonda sul terreno (raggio in metri): proiettata, quindi segue la prospettiva. */
private fun DrawScope.macchia(s: Proietta, x: Float, y: Float, rx: Float, ry: Float, col: Color) {
    val p = Path()
    for (k in 0 until 16) {
        val a = k / 16.0 * 2 * PI
        val q = s(x + (rx * cos(a)).toFloat() / Falso3D.LUNGHEZZA, y + (ry * sin(a)).toFloat() / Falso3D.LARGHEZZA, 0f)
        if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
    }
    p.close()
    drawPath(p, col)
}

/** Neve a terra, chiazze di terra, pozzanghere e velo scuro del campo pesante. */
private fun DrawScope.pratoRovinato3D(s: Proietta, campo: Meteo.Campo?, usura: Float, pozze: Int, neve: Float) {
    if (campo == Meteo.Campo.PESANTE || campo == Meteo.Campo.PESSIMO)
        drawRect(Color(0xFF5A3B1E).copy(alpha = if (campo == Meteo.Campo.PESSIMO) 0.20f else 0.11f))
    if (neve > 0f) {
        // Neve come nel video di ISS (07/12): tanti mucchietti bianchi sparsi sul prato, fermi sul terreno, più fitti sui lati
        drawRect(Color.White.copy(alpha = 0.18f * neve))
        val n = (90 + 420 * neve).toInt()
        for (k in 0 until n) {
            val h = (k * 2654435761L) and 0xFFFFFFL
            val x = ((h % 997) / 997f) * 1.02f - 0.01f
            var y = (((h / 997) % 991) / 991f)
            if (k % 3 == 0) y = if (y < 0.5f) y * 0.35f else 1f - (1f - y) * 0.35f   // più neve vicino alle linee laterali
            val r = 0.25f + ((h / 31) % 7) * 0.09f
            macchia(s, x, y, r * 1.3f, r, Color.White.copy(alpha = 0.85f))
            if (k % 2 == 0) macchia(s, x + 0.006f, y + 0.008f, r * 0.5f, r * 0.4f, Color(0xFFDDEBFF).copy(alpha = 0.9f))
        }
    }
    if (usura > 0.05f) {
        val quante = (3 + usura * 8).toInt().coerceAtMost(ZONE_USURA.size)
        ZONE_USURA.take(quante).forEachIndexed { i, (x, y) ->
            val terra = Color(0xFF6B4A22).copy(alpha = 0.20f + 0.40f * usura)
            macchia(s, x, y, 1.9f + 3.1f * usura, 1.6f + 2.9f * usura, terra)
            macchia(s, x + 0.022f, y + if (i % 2 == 0) 0.03f else -0.03f, 1.3f, 1.1f, terra)
        }
    }
    POSTI_POZZE.take(pozze.coerceIn(0, POSTI_POZZE.size)).forEachIndexed { i, (x, y) ->
        val rx = 2.9f + 0.6f * (i % 3); val ry = 1.6f + 0.3f * (i % 2)
        macchia(s, x, y, rx * 1.15f, ry * 1.2f, Color(0xFF4A3A22).copy(alpha = 0.45f))
        macchia(s, x, y, rx, ry, Color(0xFF7FA6C9).copy(alpha = 0.70f))
        macchia(s, x - 0.008f, y - 0.006f, rx * 0.35f, ry * 0.22f, Color.White.copy(alpha = 0.65f))
    }
}

/** Partita di sera: velo blu notte e aloni dei riflettori dai quattro angoli dello schermo. */
private fun DrawScope.luciSera3D() {
    val w = size.width; val h = size.height
    drawRect(Color(0xFF06102B).copy(alpha = 0.38f))
    for (a in listOf(Offset(0f, 0f), Offset(w, 0f), Offset(0f, h), Offset(w, h)))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF4C2).copy(alpha = 0.34f), Color.Transparent), a, w * 0.45f), w * 0.45f, a)
}

/** Il tempo sopra il campo: pioggia, neve, nebbia, vento, caldo. [ns] = tempo del fotogramma, per il movimento. */
internal fun DrawScope.cielo3D(meteo: Meteo.Tempo?, ns: Long, scala: Float) {
    val w = size.width; val h = size.height
    fun fase(millis: Long) = (ns / 1_000_000L % millis) / millis.toFloat()
    when (meteo) {
        Meteo.Tempo.PIOGGIA -> {
            drawRect(Color(0xFF1B2A44).copy(alpha = 0.14f))
            val f = fase(1100)
            for (k in 0 until 110) {
                val x = ((k * 97) % 101) / 101f * w
                val y = ((((k * 53) % 103) / 103f + f) % 1f) * h
                drawLine(Color(0xFFBFD8FF).copy(alpha = 0.55f), Offset(x, y), Offset(x - scala * 0.35f, y + scala * 1.2f), 2f)
            }
        }
        Meteo.Tempo.NEVE -> {
            val f = fase(4000)
            for (k in 0 until 90) {
                val x = ((k * 97) % 101) / 101f * w + sin(f * 2 * PI + k).toFloat() * scala * 0.8f
                val y = ((((k * 53) % 103) / 103f + f) % 1f) * h
                drawCircle(Color.White.copy(alpha = 0.85f), scala * (0.10f + 0.04f * (k % 3)), Offset(x, y))
            }
        }
        // Più fitta in alto, cioè nella parte lontana del campo
        Meteo.Tempo.NEBBIA -> drawRect(Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f))))
        Meteo.Tempo.VENTO -> {
            val f = fase(1100)
            for (k in 0 until 16) {
                val x = ((((k * 37) % 101) / 101f + f) % 1f) * w
                val y = ((k * 71) % 103) / 103f * h
                drawLine(Color.White.copy(alpha = 0.35f), Offset(x, y), Offset(x + scala * 3f, y), 2f, StrokeCap.Round)
            }
        }
        Meteo.Tempo.CALDO -> drawRect(Brush.verticalGradient(
            listOf(Color(0xFFFFB300).copy(alpha = 0.22f), Color(0xFFFF8A00).copy(alpha = 0.08f))))
        else -> {}
    }
}

private fun DrawScope.linea(s: Proietta, x0: Float, y0: Float, x1: Float, y1: Float, w: Float) =
    drawLine(Linea, s(x0, y0, 0f), s(x1, y1, 0f), w)

/** Linee del campo in misure reali (area 16,5 m, area piccola 5,5 m, cerchio 9,15 m). */
private fun DrawScope.linee(s: Proietta, scala: Float) {
    val w = (scala * 0.13f).coerceAtLeast(1.5f)   // righe sottili e nette come su SNES
    val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
    fun rett(x0: Float, y0: Float, x1: Float, y1: Float) {
        linea(s, x0, y0, x1, y0, w); linea(s, x1, y0, x1, y1, w); linea(s, x1, y1, x0, y1, w); linea(s, x0, y1, x0, y0, w)
    }
    rett(0f, 0f, 1f, 1f)
    linea(s, 0.5f, 0f, 0.5f, 1f, w)
    val ay = 20.16f / W; val py = 9.16f / W
    rett(0f, 0.5f - ay, 16.5f / L, 0.5f + ay)
    rett(1f - 16.5f / L, 0.5f - ay, 1f, 0.5f + ay)
    rett(0f, 0.5f - py, 5.5f / L, 0.5f + py)
    rett(1f - 5.5f / L, 0.5f - py, 1f, 0.5f + py)
    // Cerchio di centrocampo: poligono di 40 lati, già deformato dalla proiezione
    val p = Path()
    for (k in 0..40) {
        val a = k / 40.0 * 2 * PI
        val q = s(0.5f + (9.15f * cos(a)).toFloat() / L, 0.5f + (9.15f * sin(a)).toFloat() / W, 0f)
        if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
    }
    drawPath(p, Linea, style = Stroke(width = w))
    for (x in listOf(0.5f, 11f / L, 1f - 11f / L)) drawCircle(Linea, w * 1.2f, s(x, 0.5f, 0f))
}

/** Porta in piedi: pali alti 2,44 m, larga 7,32 m, rete dietro. */
private fun DrawScope.porta(s: Proietta, x: Float, scala: Float, gonfia: Float = 0f) {
    // Porta in proporzioni ISS (foto di Marco 07/12): più alta e profonda del vero rispetto ai giocatori
    val mezza = 3.9f / Falso3D.LARGHEZZA
    val h = 3.2f
    val dietro = if (x == 0f) -2.8f / Falso3D.LUNGHEZZA else 2.8f / Falso3D.LUNGHEZZA
    val y0 = 0.5f - mezza; val y1 = 0.5f + mezza
    val rete = Color.White.copy(alpha = 0.16f)
    quad(s(x, y0, h), s(x, y1, h), s(x + dietro, y1, h * 0.8f), s(x + dietro, y0, h * 0.8f), rete)
    quad(s(x + dietro, y0, h * 0.8f), s(x + dietro, y1, h * 0.8f), s(x + dietro, y1, 0f), s(x + dietro, y0, 0f), rete)
    // Rete a quadretti come in ISS: fili ogni 0,4 m sul fondo, sul tetto e sui lati
    val filo = Color.White.copy(alpha = 0.9f); val wf = (scala * 0.035f).coerceAtLeast(1f)
    val nY = 28; val nZ = 9
    val onda = { k: Int -> if (gonfia > 0f) 0.004f * gonfia * sin(k * 1.3f + gonfia * 18f) else 0f }   // la rete ondeggia sul gol
    for (k in 0..nY) {
        val yy = y0 + (y1 - y0) * k / nY
        drawLine(filo, s(x + dietro + onda(k), yy, 0f), s(x + dietro + onda(k), yy, h * 0.8f), wf)
        drawLine(filo, s(x + dietro, yy, h * 0.8f), s(x, yy, h), wf)
    }
    for (k in 0..nZ) {
        val zz = h * 0.8f * k / nZ
        drawLine(filo, s(x + dietro, y0, zz), s(x + dietro, y1, zz), wf)
    }
    for (k in 1..4) { val f = k / 5f; drawLine(filo, s(x + dietro * f, y0, h * (1f - 0.2f * f)), s(x + dietro * f, y1, h * (1f - 0.2f * f)), wf) }
    for (lato in listOf(y0, y1)) {
        quad(s(x, lato, 0f), s(x, lato, h), s(x + dietro, lato, h * 0.8f), s(x + dietro, lato, 0f), rete)
        for (k in 1..4) { val f = k / 5f; drawLine(filo, s(x + dietro * f, lato, 0f), s(x + dietro * f, lato, h * (1f - 0.2f * f)), wf) }
        for (k in 1..nZ) { val zz = h * 0.8f * k / nZ; drawLine(filo, s(x, lato, zz), s(x + dietro, lato, zz), wf) }
    }
    if (gonfia > 0f) {   // gol: il fondo della rete sporge
        val fuori = dietro * (1f + 1.8f * gonfia)
        val sacca = Color.White.copy(alpha = 0.62f)
        val m0 = y0 + (y1 - y0) * 0.2f; val m1 = y1 - (y1 - y0) * 0.2f
        quad(s(x + dietro, y0, h * 0.8f), s(x + fuori, m0, h * 0.6f), s(x + fuori, m1, h * 0.6f), s(x + dietro, y1, h * 0.8f), sacca)
        quad(s(x + fuori, m0, h * 0.6f), s(x + fuori, m1, h * 0.6f), s(x + dietro, y1, 0f), s(x + dietro, y0, 0f), sacca)
        for (k in 0..4) { val yy = m0 + (m1 - m0) * k / 4f; drawLine(Color.White, s(x + fuori, yy, h * 0.6f), s(x + dietro, yy, 0f), 2f) }
    }
    val pw = (scala * 0.26f).coerceAtLeast(2f)
    drawLine(Color(0xFF9AA4AE), s(x, y0, 0f), s(x, y0, h), pw * 1.35f)   // ombra dei pali: volume come in ISS
    drawLine(Color(0xFF9AA4AE), s(x, y1, 0f), s(x, y1, h), pw * 1.35f)
    drawLine(Color.White, s(x, y0, 0f), s(x, y0, h), pw)
    drawLine(Color.White, s(x, y1, 0f), s(x, y1, h), pw)
    drawLine(Color.White, s(x, y0, h), s(x, y1, h), pw)
}

/** Bandierine d'angolo: asta gialla alta 1,5 m con bandierina bianca, come in ISS. */
private fun DrawScope.bandierine(s: Proietta, scala: Float, vento: it.androcalcio.engine.Vento.Stato = it.androcalcio.engine.Vento.CALMO) {
    val tens = it.androcalcio.engine.Vento.tensione(vento)
    val lv = kotlin.math.hypot(vento.lungo, vento.largo).coerceAtLeast(0.001f)
    val tv = System.nanoTime() / 1e9f   // si ridisegna a ogni fotogramma (fotogramma.longValue letto nel disegno)
    val ond = kotlin.math.sin(tv * 7f) * tens
    val ond2 = kotlin.math.sin(tv * 5f + 1.3f) * tens
    for (x in listOf(0f, 1f)) for (y in listOf(0f, 1f)) {
        val base = s(x, y, 0f); val cima = s(x, y, 1.5f)
        drawLine(Color(0xFFFFD21F), base, cima, (scala * 0.07f).coerceAtLeast(2f))
        val dir = if (x == 0f) 1f else -1f
        val p = if (vento.calmo) Path().apply {
            moveTo(cima.x, cima.y); lineTo(cima.x + dir * scala * 0.55f, cima.y + scala * 0.14f); lineTo(cima.x, cima.y + scala * 0.32f); close()
        } else Path().apply {
            // Vento: il drappo (0,6 m) si tende nel verso in cui soffia; brezza = mezzo teso e più basso, forte = teso e sventola
            // Il drappo (1,1 m) si tende nel verso del vento; brezza = mezzo teso e che pende, forte = teso e frusta
            val l = 1.1f * (0.55f + 0.45f * tens); val ux = vento.lungo / lv; val uy = vento.largo / lv
            val sv = 0.28f * ond   // sventolio: la punta oscilla di lato rispetto al vento
            val punta = s(x + (ux * l - uy * sv) / 105f, y + (uy * l + ux * sv) / 68f, 1.5f - 0.30f * (1f - tens) + 0.07f * ond2)
            val sotto = s(x + (ux * l * 0.2f) / 105f, y + (uy * l * 0.2f) / 68f, 1.16f + 0.05f * ond2)
            moveTo(cima.x, cima.y); lineTo(punta.x, punta.y); lineTo(sotto.x, sotto.y); close()
        }
        drawPath(p, Color.White); drawPath(p, Color(0xFF15171C), style = Stroke(width = 1f))
    }
}

/** I dodici fotografi inginocchiati dietro le porte. */
private fun fotografiDietro(): List<Omino3D> = buildList {
    for ((n, x) in listOf(-0.035f, 1.035f).withIndex()) for ((k, y) in listOf(0.2f, 0.27f, 0.34f, 0.66f, 0.73f, 0.8f).withIndex())
        add(Omino3D(x, y, if (k % 2 == 0) Color(0xFF37474F) else Color(0xFFFF8F00), Color.White, Color(0xFF263238),
            if (k % 3 == 0) Color(0xFFC68B5E) else Color(0xFFF1C9A0), Color(0xFF2A1F14), casa = false, id = -810L - n * 10 - k,
            forza = Animazioni.Gesto.PRESA, forzaT = 0.5f))
}

/** La macchina fotografica davanti al viso, ogni tanto col flash. */
private fun DrawScope.macchinaFoto(s: Proietta, o: Omino3D, u: Float, ns: Long) {
    val dentro = if (o.x < 0.5f) 0.006f else -0.006f
    val c = s(o.x + dentro, o.y, 1.15f)
    drawRect(Color(0xFF151515), Offset(c.x - 0.18f * u, c.y - 0.12f * u), Size(0.36f * u, 0.24f * u))
    drawCircle(Color(0xFF555555), 0.08f * u, c)
    if (((ns / 90_000_000L) + o.id * 7) % 41 == 0L) drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), c, 0.9f * u), 0.9f * u, c)
}

/** Fotografi dietro le porte: accovacciati con il teleobiettivo, come nelle schermate di ISS. */
private fun DrawScope.fotografi(s: Proietta, metro: (Float, Float) -> Float) {
    val maglie = listOf(Color(0xFF9AA7B8), Color(0xFF5E7FA3), Color(0xFFB9B2A4))
    for ((i, x) in listOf(-0.035f, 1.035f).withIndex()) for ((k, y) in listOf(0.14f, 0.30f, 0.70f, 0.86f).withIndex()) {
        val m = metro(x, y)
        val p = s(x, y, 0f)
        val dir = if (x < 0f) 1f else -1f
        drawOval(Color(0xFF1C3A14).copy(alpha = 0.5f), Offset(p.x - 0.4f * m, p.y - 0.1f * m), Size(0.9f * m, 0.24f * m))
        val col = maglie[(i + k) % maglie.size]
        // corpo accovacciato
        drawRect(col, Offset(p.x - 0.22f * m, p.y - 0.95f * m), Size(0.44f * m, 0.9f * m))
        drawCircle(Color(0xFFF1C9A0), 0.13f * m, Offset(p.x, p.y - 1.1f * m))
        drawCircle(Color(0xFF3A2A1A), 0.13f * m, Offset(p.x, p.y - 1.17f * m))
        // macchina fotografica con teleobiettivo bianco puntato verso il campo
        drawLine(Color(0xFF15171C), Offset(p.x, p.y - 0.85f * m), Offset(p.x + dir * 0.18f * m, p.y - 0.95f * m), 0.18f * m)
        drawLine(Color.White, Offset(p.x + dir * 0.1f * m, p.y - 0.95f * m), Offset(p.x + dir * 0.7f * m, p.y - 0.98f * m), 0.14f * m)
    }
}

private fun DrawScope.anello(c: Offset, col: Color, px: Float) =
    drawOval(col, Offset(c.x - px * 6.5f, c.y - px * 1.6f), Size(px * 13f, px * 3.2f), style = Stroke(width = px * 0.9f))

/** Lo stesso colore un po' più scuro, per le ombre dell'omino. */
private fun ombra(c: Color) = Color(c.red * 0.74f, c.green * 0.74f, c.blue * 0.74f, c.alpha)

/** Pallone con ombra a terra: più è alto, più l'ombra resta lontana e piccola. */
/** La palla, oppure (Modalità Testoni) quello che è diventata. */
private fun DrawScope.pallaFx(s: Proietta, bx: Float, by: Float, quota: Float, scala: Float, neve: Boolean, m: it.androcalcio.engine.EffettiSpeciali.Memoria) {
    if (m.palla < 0) { palla(s, bx, by, quota, scala * m.pallaGrande, neve); return }
    val t = s(bx, by, 0f); val r = scala * 0.17f * m.pallaGrande
    drawOval(Color.Black.copy(alpha = 0.3f), Offset(t.x - r, t.y - r * 0.4f), Size(2 * r, 0.8f * r))
    simboloFx(it.androcalcio.engine.EffettiSpeciali.SIMBOLI[m.palla], s(bx, by, quota.coerceIn(0f, 1f) * QUOTA_MAX + 0.17f * m.pallaGrande), r * 2.2f, 1f)
}

private fun DrawScope.palla(s: Proietta, bx: Float, by: Float, quota: Float, scala: Float, neve: Boolean = false) {
    val q = quota.coerceIn(0f, 1f) * QUOTA_MAX
    val terra = s(bx, by, 0f)
    val aria = s(bx, by, q + 0.2f)
    val r = scala * 0.15f   // pallone in proporzione: circa un sesto dell'altezza del giocatore, come in ISS (foto di Marco 07/12)
    val om = 1f - 0.4f * quota.coerceIn(0f, 1f)
    drawOval(Color.Black.copy(alpha = 0.35f * om), Offset(terra.x - r * om, terra.y - r * 0.4f * om), Size(2 * r * om, 0.8f * r * om))
    with(Pallone) { disegna(aria, r, bx * 30f + by * 8f, by * 22f + bx * 6f, neve) }
}

/**
 * Stadio in 3D per la telecamera in diagonale (07/12): cartelloni a bordo campo e tribune con il pubblico,
 * solo sui lati che la telecamera vede da davanti (quelli vicini resterebbero sopra il campo).
 */
private val ColoriTifo = listOf(Color(0xFFD62828), Color(0xFFF1FAEE), Color(0xFFFFB703), Color(0xFF3A86FF), Color(0xFF2A9D8F),
    Color(0xFF6C757D), Color(0xFFE76F51), Color(0xFF264653))
private val ColoriCartelli = listOf(Color(0xFF0D47A1), Color(0xFFC62828), Color(0xFF00897B), Color(0xFFF9A825), Color(0xFF4A148C))
private fun DrawScope.stadio3D(cam: it.androcalcio.engine.Prospettiva, ns: Long, tifo: TifoVista? = null) {
    val ora = System.nanoTime()
    val L = Falso3D.LUNGHEZZA / 2; val W = Falso3D.LARGHEZZA / 2
    val livello = it.androcalcio.ui.Grafica.livello
    fun q(x: Float, y: Float, z: Float): Offset { val p = cam.metri(x, y, z); return Offset(p.x, p.y) }
    data class Lato(val ax: Float, val ay: Float, val bx: Float, val by: Float, val nx: Float, val ny: Float)
    val lati = listOf(Lato(-L, -W, L, -W, 0f, -1f), Lato(L, -W, L, W, 1f, 0f), Lato(L, W, -L, W, 0f, 1f), Lato(-L, W, -L, -W, -1f, 0f))
    val fase = (ns / 120_000_000L).toInt()
    for (l in lati) {
        if (l.nx * cam.avantiX + l.ny * cam.avantiY < -0.25f) continue   // lato vicino: niente tribuna davanti al campo
        val len = hypot(l.bx - l.ax, l.by - l.ay); val ux = (l.bx - l.ax) / len; val uy = (l.by - l.ay) / len
        val estA = -6f; val estB = len + 6f
        // Tribune: gradoni dal più alto al più basso
        val file = if (livello >= 1) 9 else 5
        for (r in file - 1 downTo 0) {
            val d0 = 7f + r * 1.6f; val d1 = d0 + 1.6f; val z0 = 1.6f + r * 1.15f; val z1 = z0 + 1.15f
            fun pt(k: Float, d: Float, z: Float) = q(l.ax + ux * k + l.nx * d, l.ay + uy * k + l.ny * d, z)
            quad(pt(estA, d0, z0), pt(estB, d0, z0), pt(estB, d1, z1), pt(estA, d1, z1), if (r % 2 == 0) Color(0xFF2B3550) else Color(0xFF232C44))
            quad(pt(estA, d0, z0 - 1.15f), pt(estB, d0, z0 - 1.15f), pt(estB, d0, z0), pt(estA, d0, z0), Color(0xFF161D30))
            if (livello >= 1) {
                var k = estA
                while (k < estB) {
                    val c = pt(k, d0 + 0.7f, z0 + 0.35f)
                    if (c.x in -20f..size.width + 20f && c.y in -20f..size.height + 20f) {
                        val pm = cam.metri(l.ax + ux * k, l.ay + uy * k, z0).pxMetro
                        val h = ((k * 7.3f).toInt() * 31 + r * 17 + (l.nx * 3 + l.ny * 5).toInt() * 101).let { if (it < 0) -it else it }
                        val lato = pm * 0.42f
                        if (tifo != null) {
                            val wx = l.ax + ux * k
                            val carta = if (l.nx > 0.5f || (l.ny != 0f && wx > TifoVista.OSPITI_DA_METRI) || tifo.vuoto(false, h)) null
                                else tifo.spettacolo?.cartoncino(k - len / 2, r, file, 1.3f, ora, tifo.coloriCasa,
                                    if (l.ny == 0f) -len / 2 - 6f else -Falso3D.LUNGHEZZA / 2 - 12f, if (l.ny == 0f) len / 2 + 6f else TifoVista.OSPITI_DA_METRI)
                            if (carta != null) drawRect(carta, Offset(c.x - pm * 0.62f, c.y - lato * 2.4f), Size(pm * 1.24f, lato * 2.5f))
                            else tifoso3D(tifo, wx > TifoVista.OSPITI_DA_METRI, ((wx + L) / (2 * L)).coerceIn(0f, 1f), h, fase, ora, c.x, c.y, lato, ColoriTifo, testa = true)
                        } else {
                        val salta = ((h + fase) % 23 == 0)
                        val col = if ((h + fase) % 211 == 0) Color.White else ColoriTifo[h % ColoriTifo.size]
                        drawRect(col, Offset(c.x - lato / 2, c.y - lato * (if (salta) 1.6f else 1.2f)), Size(lato, lato * 1.15f))
                        drawCircle(Color(0xFFE8B98F), lato * 0.32f, Offset(c.x, c.y - lato * (if (salta) 1.85f else 1.45f)))
                        }
                    }
                    k += 1.3f
                }
            }
        }
        tifo?.spettacolo?.let { sp ->
            // La curva dietro la porta di destra è degli ospiti: fumogeni e bandieroni nei loro colori
            val tf = if (l.nx > 0.5f) tifo.copy(coloriCasa = tifo.coloriOspiti) else tifo
            spettacolo(Fianco(cam, (l.ax + l.bx) / 2, (l.ay + l.by) / 2, ux, uy, l.nx, l.ny, len / 2), sp, tf, ora, livello, schermi = l.ny != 0f || len < 70f)
        }
        // Cartelloni pubblicitari a 3 metri dalla linea, alti 1 metro
        var k = -4f; var i = 0
        while (k < len + 4f) {
            val k2 = minOf(k + 7.5f, len + 4f)
            fun pt(kk: Float, z: Float) = q(l.ax + ux * kk + l.nx * 3.5f, l.ay + uy * kk + l.ny * 3.5f, z)
            // Nome dello sponsor sul cartellone, letto sempre da sinistra a destra
            var a = k; var b = k2
            if (pt(a, 0f).x > pt(b, 0f).x) { a = k2; b = k }
            val bs = pt(a, 0f); val bd = pt(b, 0f); val ad = pt(b, 1f); val alto = pt(a, 1f)
            val inVista = listOf(bs, bd, ad, alto).all { it.x > -size.width && it.x < size.width * 2 && it.y > -size.height && it.y < size.height * 2 }
            if (inVista && bd.x - bs.x > 12f && bs.y - alto.y > 4f) cartellonePiano(i + (l.nx * 2 + l.ny).toInt(), bs, bd, ad, alto)
            else quad(pt(k, 0f), pt(k2, 0f), pt(k2, 1f), pt(k, 1f), ColoriCartelli[Math.floorMod(i + (l.nx * 2 + l.ny).toInt(), ColoriCartelli.size)])
            k = k2; i++
        }
    }
}

/**
 * Migliorie dello stadio in 3D (07/12, richiesta di Marco): curve dietro le porte, anello superiore, copertura,
 * maxischermo, torri faro, skybox; i cantieri aperti hanno una gru gialla. Visuale ISS (telecamera di lato).
 */
private fun DrawScope.struttureStadio(cam: it.androcalcio.engine.Prospettiva, f: Set<String>, cantieri: Set<String>, ns: Long) {
    val L = Falso3D.LUNGHEZZA / 2; val W = Falso3D.LARGHEZZA / 2
    fun q(x: Float, y: Float, z: Float): Offset { val p = cam.metri(x, y, z); return Offset(p.x, p.y) }
    val y0 = W + 6f
    // Anello superiore: altre file sopra la tribuna
    if ("anello" in f) for (r in 10 until 15) {
        val yy = y0 + r * 1.6f; val z = 1.2f + r * 1.1f + 1.5f
        quad(q(-L - 14f, yy, z), q(L + 14f, yy, z), q(L + 14f, yy + 1.6f, z + 1.1f), q(-L - 14f, yy + 1.6f, z + 1.1f), if (r % 2 == 0) Color(0xFF3A4A6A) else Color(0xFF2E3C58))
    }
    // Skybox: fascia di vetro a metà tribuna
    if ("skybox" in f) quad(q(-18f, y0 + 8.2f, 6.2f), q(18f, y0 + 8.2f, 6.2f), q(18f, y0 + 8.2f, 7.6f), q(-18f, y0 + 8.2f, 7.6f), Color(0xFF8FD3FF).copy(alpha = 0.85f))
    // Tribuna coperta / copertura totale: tetto sopra le file
    val alto = if ("anello" in f) 21f else 15f
    if ("tribuna" in f || "copertura" in f) {
        val da = if ("copertura" in f) -L - 14f else -28f; val a = if ("copertura" in f) L + 14f else 28f
        quad(q(da, y0 + 2f, alto + 1.5f), q(a, y0 + 2f, alto + 1.5f), q(a, y0 + 26f, alto + 4f), q(da, y0 + 26f, alto + 4f), Color(0xFFB0BEC5))
        quad(q(da, y0 + 2f, alto + 1.2f), q(a, y0 + 2f, alto + 1.2f), q(a, y0 + 2f, alto + 1.5f), q(da, y0 + 2f, alto + 1.5f), Color(0xFF78909C))
    }
    // Maxischermo sopra la tribuna, con il risultato che lampeggia
    if ("maxischermo" in f) {
        val a = q(-7f, y0 + 20f, alto + 5f); val b = q(7f, y0 + 20f, alto + 5f); val c = q(7f, y0 + 20f, alto + 10f); val d = q(-7f, y0 + 20f, alto + 10f)
        quad(a, b, c, d, Color(0xFF111111))
        val acceso = (ns / 400_000_000L) % 2 == 0L
        quad(q(-6.3f, y0 + 20f, alto + 5.6f), q(6.3f, y0 + 20f, alto + 5.6f), q(6.3f, y0 + 20f, alto + 9.4f), q(-6.3f, y0 + 20f, alto + 9.4f),
            if (acceso) Color(0xFF1565C0) else Color(0xFF0D47A1))
    }
    // Torri faro agli angoli (LED = luce più bianca e calda)
    if ("faretti" in f || "led" in f) for (x in listOf(-L - 10f, L + 10f)) {
        val base = q(x, y0 + 12f, 0f); val cima = q(x, y0 + 12f, alto + 12f)
        drawLine(Color(0xFF90A4AE), base, cima, (cam.metri(x, y0, 0f).pxMetro * 0.6f).coerceAtLeast(2f))
        val p = cam.metri(x, y0 + 12f, alto + 12f).pxMetro
        drawRect(Color(0xFF37474F), Offset(cima.x - 2.5f * p, cima.y - 1.6f * p), Size(5f * p, 2.2f * p))
        val luce = if ("led" in f) Color(0xFFFFFDE7) else Color(0xFFFFE082)
        drawCircle(Brush.radialGradient(listOf(luce, Color.Transparent), cima, 6f * p), 6f * p, cima)
    }
    // Curve dietro le porte
    for ((id, segno) in listOf("curva_n" to -1f, "curva_s" to 1f)) {
        val costruita = id in f
        val file = if (costruita) 8 else 3
        for (r in file - 1 downTo 0) {
            val x0 = segno * (L + 8f + r * 1.6f); val x1 = segno * (L + 8f + (r + 1) * 1.6f); val z = 1.0f + r * 1.1f
            quad(q(x0, -W - 4f, z), q(x0, W + 4f, z), q(x1, W + 4f, z + 1.1f), q(x1, -W - 4f, z + 1.1f),
                if (costruita) (if (r % 2 == 0) Color(0xFF2B3550) else Color(0xFF232C44)) else Color(0xFF4A4F57))
        }
    }
    // Cantieri aperti (Marco 09/12): terra, transenna a strisce gialle e nere, gru, camion e ruspa al lavoro
    // Pannelli solari sul tetto della tribuna (Marco 09/12: la miglioria si vede)
    if ("solare" in f && ("tribuna" in f || "copertura" in f)) for (k in 0 until 8) {
        val xs = -26f + k * 6.6f
        quad(q(xs, y0 + 6f, alto + 2.1f), q(xs + 5.6f, y0 + 6f, alto + 2.1f), q(xs + 5.6f, y0 + 14f, alto + 2.9f), q(xs, y0 + 14f, alto + 2.9f), Color(0xFF1E3A8A))
    }
    // Edifici esterni costruiti (store, museo, bar, parcheggi...) dietro la tribuna
    edifici3D(cam, Migliorie.TUTTE.filter { it.area == Migliorie.STADIO && it.id !in DISEGNATE_3D }.map { it.id }, f, y0 + 42f)
    cantieri3D(cam, cantieri, ns, y0 + 28f, alto + 22f)
}


/** Cantieri in 3D (lavori 8 e 9 di Marco, 09/12): un recinto di terra per ogni cantiere aperto, con transenna
 *  a strisce gialle e nere, gru che gira, camion che fa la spola e ruspa che scava. [yc] = riga dei cantieri. */
private fun DrawScope.cantieri3D(cam: it.androcalcio.engine.Prospettiva, cantieri: Set<String>, ns: Long, yc: Float, altoGru: Float) {
    fun q(x: Float, y: Float, z: Float): Offset { val p = cam.metri(x, y, z); return Offset(p.x, p.y) }
    val giallo = Color(0xFFFFC107); val nero = Color(0xFF1A1A1A)
    fun scatola(x0: Float, y0: Float, x1: Float, y1: Float, z0: Float, z1: Float, top: Color, lato: Color) {
        quad(q(x0, y1, z0), q(x1, y1, z0), q(x1, y1, z1), q(x0, y1, z1), lato)
        quad(q(x0, y0, z1), q(x1, y0, z1), q(x1, y1, z1), q(x0, y1, z1), top)
        quad(q(x0, y0, z0), q(x1, y0, z0), q(x1, y0, z1), q(x0, y0, z1), lato)
    }
    cantieri.forEachIndexed { i, id ->
        val x = -30f + (Math.floorMod(id.hashCode(), 60)).toFloat()
        val t = ns / 1e9f + i * 1.3f
        // terra del cantiere
        quad(q(x - 10f, yc - 6f, 0.05f), q(x + 10f, yc - 6f, 0.05f), q(x + 10f, yc + 6f, 0.05f), q(x - 10f, yc + 6f, 0.05f), Color(0xFF8D6E63))
        // gru: torre, braccio e gancio che sale e scende
        val px = (cam.metri(x, yc, 0f).pxMetro * 0.5f).coerceAtLeast(2f)
        val gx = x + 6f; val gy = yc + 4f
        val a = t * 0.3f
        val fine = q(gx + 14f * kotlin.math.cos(a), gy + 6f * kotlin.math.sin(a), altoGru)
        drawLine(giallo, q(gx, gy, 0f), q(gx, gy, altoGru), px)
        drawLine(giallo, q(gx - 4f * kotlin.math.cos(a), gy - 2f * kotlin.math.sin(a), altoGru), fine, px)
        drawLine(Color(0xFF424242), fine, q(gx + 14f * kotlin.math.cos(a), gy + 6f * kotlin.math.sin(a), altoGru * (0.45f + 0.25f * kotlin.math.sin(t))), (px * 0.3f).coerceAtLeast(1f))
        // ruspa: corpo giallo e braccio che scava
        scatola(x - 6f, yc + 1f, x - 2.5f, yc + 3.5f, 0f, 2.2f, giallo, Color(0xFFF9A825))
        val alza = 1.5f + 1.2f * kotlin.math.sin(t * 2f)
        drawLine(Color(0xFFF9A825), q(x - 2.5f, yc + 2.2f, 2f), q(x + 0.5f, yc + 2.2f, alza + 1f), px * 0.8f)
        drawLine(Color(0xFFF9A825), q(x + 0.5f, yc + 2.2f, alza + 1f), q(x + 1.5f, yc + 2.2f, alza - 0.8f), px * 0.8f)
        // camion che fa la spola
        val f = (t * 0.12f) % 2f; val k = if (f < 1f) f else 2f - f
        val cx = x - 7f + 12f * k
        scatola(cx, yc - 3.5f, cx + 3.2f, yc - 1.5f, 0.4f, 1.8f, Color(0xFF9E9E9E), Color(0xFF757575))
        scatola(cx + 3.2f, yc - 3.5f, cx + 4.6f, yc - 1.5f, 0.4f, 2.4f, giallo, Color(0xFFF9A825))
        // transenna a strisce sul lato verso il campo (disegnata per ultima: sta davanti)
        val yb = yc - 6f
        quad(q(x - 10f, yb, 0.2f), q(x + 10f, yb, 0.2f), q(x + 10f, yb, 1.3f), q(x - 10f, yb, 1.3f), giallo)
        var xa = x - 10f
        while (xa < x + 9.5f) {
            quad(q(xa, yb, 0.2f), q(xa + 0.5f, yb, 0.2f), q((xa + 1.0f).coerceAtMost(x + 10f), yb, 1.3f), q((xa + 0.5f).coerceAtMost(x + 10f), yb, 1.3f), nero)
            xa += 1.4f
        }
    }
}


/** Migliorie dello stadio che hanno già un disegno loro in struttureStadio. */
private val DISEGNATE_3D = setOf("anello", "skybox", "tribuna", "copertura", "maxischermo", "faretti", "led", "curva_n", "curva_s", "solare")

/**
 * Edifici costruiti in 3D (lavoro 11 di Marco, 09/12): una casetta per ogni miglioria fatta di [ids], in fila sulla riga [yc].
 * Muri chiari con finestre, tetto colorato; i parcheggi sono un piazzale grigio con le auto.
 */
private fun DrawScope.edifici3D(cam: it.androcalcio.engine.Prospettiva, ids: List<String>, fatte: Set<String>, yc: Float) {
    if (ids.isEmpty()) return
    fun q(x: Float, y: Float, z: Float): Offset { val p = cam.metri(x, y, z); return Offset(p.x, p.y) }
    val tetti = listOf(Color(0xFFC62828), Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFF6A1B9A), Color(0xFFEF6C00), Color(0xFF00838F))
    val passo = 110f / ids.size
    ids.forEachIndexed { i, id ->
        if (id !in fatte) return@forEachIndexed
        val x0 = -55f + i * passo + passo * 0.1f; val x1 = x0 + passo * 0.8f
        val y0 = yc; val y1 = yc + 7f
        if (id == "parcheggi") {
            quad(q(x0, y0, 0.05f), q(x1, y0, 0.05f), q(x1, y1, 0.05f), q(x0, y1, 0.05f), Color(0xFF616161))
            for (k in 0 until 4) {
                val cx = x0 + (x1 - x0) * (0.12f + k * 0.22f)
                quad(q(cx, y0 + 2f, 1.2f), q(cx + 1.6f, y0 + 2f, 1.2f), q(cx + 1.6f, y0 + 5f, 1.2f), q(cx, y0 + 5f, 1.2f), tetti[(k + i) % tetti.size])
            }
            return@forEachIndexed
        }
        val alto = 3.5f + Math.floorMod(id.hashCode(), 5)
        val tetto = tetti[Math.floorMod(id.hashCode(), tetti.size)]
        quad(q(x0, y1, 0f), q(x1, y1, 0f), q(x1, y1, alto), q(x0, y1, alto), Color(0xFFBDBDBD))
        quad(q(x0, y0, alto), q(x1, y0, alto), q(x1, y1, alto), q(x0, y1, alto), tetto)
        quad(q(x0, y0, 0f), q(x1, y0, 0f), q(x1, y0, alto), q(x0, y0, alto), Color(0xFFECEFF1))
        // finestre
        var xf = x0 + 0.8f
        while (xf < x1 - 1.2f) {
            quad(q(xf, y0, alto * 0.45f), q(xf + 0.8f, y0, alto * 0.45f), q(xf + 0.8f, y0, alto * 0.75f), q(xf, y0, alto * 0.75f), Color(0xFF90CAF9))
            xf += 1.8f
        }
    }
}


/**
 * Un tifoso del pubblico vivo (pezzo 3, 08/12): corpo nei colori della squadra, salta, alza le braccia,
 * si spegne quando lo stadio ammutolisce; posto vuoto se la gente se ne va. [h] = numero fisso del posto.
 */
private fun DrawScope.tifoso3D(tifo: TifoVista, ospite: Boolean, posto: Float, h: Int, fase: Int, ora: Long,
                               x: Float, y: Float, lato: Float, neutri: List<Color>, testa: Boolean = false) {
    if (tifo.vuoto(ospite, h)) {   // seggiolino vuoto
        drawRect(Color(0xFF39415F), Offset(x - lato / 2, y - lato * 0.5f), Size(lato, lato * 0.5f))
        return
    }
    val su = tifo.salto(ospite, posto, h, ora) * lato
    val col = if (tifo.flash(ospite, h, fase, ora)) Color.White else tifo.colore(ospite, h, neutri).conLuce(tifo.luce(ospite, ora))
    drawRect(col, Offset(x - lato / 2, y - lato * 1.2f - su), Size(lato, lato * 1.15f))
    if (testa) {
        drawRect(Color(0x33000020), Offset(x, y - lato * 1.2f - su), Size(lato / 2, lato * 1.15f))   // metà in ombra: il pubblico ha volume
        drawCircle(PelliTifo[h / 7 % 4].conLuce(tifo.luce(ospite, ora)), lato * 0.33f, Offset(x, y - lato * 1.45f - su))
    }
    if (tifo.braccia(ospite, posto, ora)) {
        val b = lato * 0.2f
        drawRect(col, Offset(x - lato / 2 - b * 0.3f, y - lato * 1.95f - su), Size(b, lato * 0.8f))
        drawRect(col, Offset(x + lato / 2 - b * 0.7f, y - lato * 1.95f - su), Size(b, lato * 0.8f))
    }
}
