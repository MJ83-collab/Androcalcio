package it.androcalcio.ui

import it.androcalcio.engine.Lancio
import it.androcalcio.engine.PallaVera
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.AvatarGen
import it.androcalcio.engine.COLPO
import it.androcalcio.engine.EventType
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Meteo
import it.androcalcio.ui.components.AvatarSpec
import it.androcalcio.ui.components.LocalAvatarModificati
import it.androcalcio.ui.components.coloriPersona
import it.androcalcio.ui.components.coloreBarba
import it.androcalcio.ui.components.coloreFascia
import it.androcalcio.engine.OminiVolto
import it.androcalcio.engine.Fisico
import androidx.compose.ui.graphics.toArgb
import it.androcalcio.ui.theme.PcTitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Inchiostro = Color(0xFF111111)

private fun luminanza(c: Color) = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue
private fun simili(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue) < 0.45f

/** Colori delle due squadre in campo: se le maglie si somigliano, gli ospiti usano il secondo colore o una maglia neutra. */
internal fun maglie(home: Team, away: Team): Pair<Pair<Color, Color>, Pair<Color, Color>> {
    val h = Color(home.colorPrimary) to Color(home.colorSecondary)
    var a = Color(away.colorPrimary) to Color(away.colorSecondary)
    if (simili(h.first, a.first)) a = a.second to a.first
    if (simili(h.first, a.first)) a = (if (luminanza(h.first) > 0.5f) Color(0xFF1A1A2E) else Color.White) to a.second
    return h to a
}

/**
 * Campo realistico in stile anime: tribune a retino, prato tagliato a strisce con luce dei riflettori,
 * porte con la rete, giocatori come figurine (maglia, capelli, ombra) e linee di velocità dietro il pallone.
 */
@Composable
fun MangaPitch(
    home: Team, away: Team, bx: Float, by: Float, hf: Formation, af: Formation,
    homeXI: List<Player>, awayXI: List<Player>, attaccoCasa: Boolean?,
    scia: List<Offset> = emptyList(),   // percorso della palla nell'azione, in coordinate 0..1 (traiettoria blu tratteggiata)
    quota: Float = 0f,                  // altezza della palla 0..1 (0 = rasoterra)
    inMoto: Boolean = true,             // la palla sta viaggiando (linee di velocità)
    meteo: it.androcalcio.engine.Meteo.Tempo? = null, prato: it.androcalcio.engine.Meteo.Campo? = null,
    lineaCasa: it.androcalcio.engine.DefLine? = null, lineaOspiti: it.androcalcio.engine.DefLine? = null,
    sim: PallonePista? = null,          // se presente, la palla è simulata sui giocatori (portata e passata) invece di essere disegnata dove dice bx,by
    ruoliSenzaCasa: Map<Long, String> = emptyMap(),   // ruoli senza palla (piano tattico): ci si sposta lì quando si difende
    ruoliSenzaOspiti: Map<Long, String> = emptyMap(),
    mioCasa: Boolean? = null,           // la squadra dell'utente: true = casa, false = ospiti (alone giallo e etichetta)
    vista3D: Boolean = false,           // falso 3D (lavoro 7): stessi movimenti, disegno di Campo3D
    hud3D: it.androcalcio.ui.components.Hud3D? = null,  // scritte del falso 3D (tabellone, pannello, radar)
    esultanza: it.androcalcio.engine.Esultanza.Attiva? = null,  // dopo un gol: i compagni corrono (stessa cosa in 2D e in 3D)
    sera: Boolean = false,      // partita di sera: cielo scuro e luci dello stadio
    usura: Float = 0f,          // prato rovinato 0..1
    pozze: Int = 0,             // pozzanghere sul campo
    neve: Float = 0f,           // neve a terra 0..1
    vento: it.androcalcio.engine.Vento.Stato = it.androcalcio.engine.Vento.CALMO,   // bandierine e freccia del vento (fisica, passo 2)
    tatticaCasa: it.androcalcio.engine.Cervello.Tattica = it.androcalcio.engine.Cervello.Tattica.NORMALE,   // indicazioni tattiche: pressing, linea, ampiezza, mentalità
    tatticaOspiti: it.androcalcio.engine.Cervello.Tattica = it.androcalcio.engine.Cervello.Tattica.NORMALE,
    tiroScena: it.androcalcio.engine.ScenaTiro.Tiro? = null,  // replay: il tiro da disegnare (dal vivo lo dà sim)
    riquadro: Modifier? = null,  // tutto schermo: dimensione del campo decisa da fuori (null = larghezza piena, rapporto 1,45)
    ritmo: Float = 1f,           // velocità dell'animazione: ×½ = 0,5, ×1 = 1, ×2 = 2, ×4 = 4 (Marco 07/12)
    fotogramma: List<Offset>? = null,   // replay registrato: posizioni dei 22 giocatori di questo fotogramma (niente simulazione)
    registra: ((Float, List<Offset>) -> Unit)? = null,   // replay: a ogni fotogramma simulato riceve il tempo di gioco e le posizioni
    tifo: it.androcalcio.ui.components.TifoVista? = null,  // pubblico vivo (pezzo 3, 08/12): gesti di curva e ospiti; null = spalti fermi
    minuto: Int = 0,             // minuto di gioco (pezzo 1): il pressing cala con la stanchezza
    spostamentiCasa: it.androcalcio.engine.PosizioniFase.Spostamenti? = null,    // posizioni per fase della lavagna (Marco 09/12)
    spostamentiOspiti: it.androcalcio.engine.PosizioniFase.Spostamenti? = null,
    live: it.androcalcio.engine.LiveMatch? = null,   // per le reazioni al gol subito (mentalità, capitano, scossa)
    telecamera: Telecamera.Tipo? = null,   // replay (lavoro 107): telecamera del 3D decisa dalla regia o dal pulsante 🎥
    tattiche: Pair<it.androcalcio.engine.Interpretazione.Squadra, it.androcalcio.engine.Interpretazione.Squadra>? = null   // 24/12: le istruzioni del mister (casa, ospiti)
) {
    val fotogrammaOra = androidx.compose.runtime.rememberUpdatedState(fotogramma)
    val registraOra = androidx.compose.runtime.rememberUpdatedState(registra)
    val ritmoOra = androidx.compose.runtime.rememberUpdatedState(ritmo)
    val tiro = tiroScena ?: sim?.scenaTiro
    val tiroOra = androidx.compose.runtime.rememberUpdatedState(tiro)
    val animato = meteo == it.androcalcio.engine.Meteo.Tempo.PIOGGIA || meteo == it.androcalcio.engine.Meteo.Tempo.NEVE ||
        meteo == it.androcalcio.engine.Meteo.Tempo.VENTO
    val fase = if (animato) androidx.compose.animation.core.rememberInfiniteTransition(label = "meteo").animateFloat(
        0f, 1f, androidx.compose.animation.core.infiniteRepeatable(
            tween(if (meteo == it.androcalcio.engine.Meteo.Tempo.NEVE) 4000 else 1100, easing = androidx.compose.animation.core.LinearEasing)),
        label = "fase").value else 0f
    val spinta = androidx.compose.animation.core.animateFloatAsState(
        when (attaccoCasa) { null -> 0f; true -> 1f; false -> -1f }, tween(800), label = "spinta")
    // I giocatori seguono la palla con un leggero ritardo (molla): niente scatti, movimento continuo
    val molla = androidx.compose.animation.core.spring<Float>(dampingRatio = 1f, stiffness = 45f)
    val pbxS = androidx.compose.animation.core.animateFloatAsState(bx, molla, label = "pbx")
    val pbyS = androidx.compose.animation.core.animateFloatAsState(by, molla, label = "pby")
    val mappa = LocalAvatarModificati.current
    val (mH, mA) = remember(home.id, away.id) { maglie(home, away) }
    val homeNums = numbered(homeXI, hf)
    val awayNums = numbered(awayXI, af)
    val colori = remember(homeXI, awayXI, mappa) { (homeXI + awayXI).associate { it.id to coloriPersona(it.name, mappa) } }
    // Falso 3D: volto, corporatura e accessori di ognuno; maglia del portiere propria di ogni squadra
    val volti = remember(homeXI, awayXI, mappa) { (homeXI + awayXI).associate { it.id to AvatarGen.specDi(it.name, mappa) } }
    val portieri = remember(home.id, away.id, mH, mA) {
        val casa = OminiVolto.magliaPortiere(home.name, listOf(mH.first.argb(), mA.first.argb()))
        val ospiti = OminiVolto.magliaPortiere(away.name, listOf(mH.first.argb(), mA.first.argb(), casa))
        Color(casa) to Color(ospiti)
    }
    val textMeasurer = rememberTextMeasurer()

    // Ogni giocatore ha una posizione sua che si aggiorna a ogni fotogramma: accelera e frena dolcemente verso il bersaglio
    // (formazione + spinta dell'azione + attrazione della palla), con velocità massima. Niente salti, come in Football Manager.
    val pbx = pbxS.value; val pby = pbyS.value
    val sp = spinta.value
    // Il blocco squadra scorre verso la palla lungo il campo (più compatto quando difende)
    val shift = (pbx - 0.5f) * 0.30f
    // profondita = distanza dalla propria porta (0 = porta, 0.5 = metà campo), uguale per casa e ospiti
    fun dove(profondita: Float, ny: Float, casa: Boolean, portiere: Boolean): Offset {
        val segno = if (casa) 1f else -1f
        val att = kotlin.math.max(segno * sp, 0f)
        val dif = kotlin.math.max(-segno * sp, 0f)
        val linea = if (casa) lineaCasa else lineaOspiti
        val extraLinea = if (portiere || profondita >= 0.3f) 0f else when (linea) {
            it.androcalcio.engine.DefLine.ALTA -> 0.05f; it.androcalcio.engine.DefLine.BASSA -> -0.04f; else -> 0f }
        // In attacco la squadra sale (gli attaccanti più dei difensori); in difesa scende e si compatta
        val rel = if (portiere) profondita + 0.02f * att
            else profondita + (0.04f + 0.35f * profondita) * att - 0.10f * profondita * dif + extraLinea
        val xRel = if (casa) rel else 1f - rel
        val x0 = (xRel + shift * (if (portiere) 0.15f else 1f)).coerceIn(0.04f, 0.96f)
        // Lateralmente: chi difende stringe verso la palla più di chi attacca
        val y0 = ny + (pby - ny) * (if (portiere) 0.25f else 0.12f + 0.20f * dif)
        val d = hypot(pbx - x0, (pby - y0) * 0.55f)
        val k = 0.8f * (1f - d / 0.18f).coerceAtLeast(0f).let { it * it }
        return Offset(x0 + (pbx - x0) * k, y0 + (pby - y0) * k)
    }
    val bersagli = Array<Offset?>(22) { null }
    // Pezzo 1: ciclo di gioco (+1 ogni 2,2 s) per i tempi degli smarcamenti, e resistenza (RE) dei 22 da 0 a 1
    val cicloGioco = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    // Tecnica dei 22: decide finte e colpi difficili che si vedono (engine/Tecnica)
    remember(homeXI, awayXI, hf, af) { it.androcalcio.engine.Tecnica.inCampo = (homeNums + awayNums).associate { n -> n.second.id to it.androcalcio.engine.Tecnica.di(n.second) }; 0 }
    val resistenzaGioc = remember(homeXI, awayXI, hf, af) {
        FloatArray(22) { i ->
            val pl = (if (i < 11) homeNums else awayNums).firstOrNull { it.first == (i % 11) + 1 }?.second
            (it.androcalcio.engine.Scala.piena(pl?.re ?: 35) - 1) / 98f
        }
    }
    // Senza palla ogni giocatore scivola verso il suo ruolo di non possesso, tanto più quanto più la squadra difende
    fun spostaFase(nums: List<Pair<Int, Player>>, ruoli: Map<Long, String>, i: Int, casa: Boolean): Pair<Float, Float> {
        val p = nums.getOrNull(i)?.second ?: return 0f to 0f
        val r = ruoli[p.id] ?: return 0f to 0f
        val dif = kotlin.math.max(-(if (casa) 1f else -1f) * sp, 0f)
        val (dd, dw) = it.androcalcio.engine.PostoRuolo.spostamento(it.androcalcio.engine.TacticalRoles.assigned(p), r)
        return dd * 0.5f * dif to dw * 0.8f * dif
    }
    hf.coords().forEachIndexed { i, (fx, fy) -> if (i < 11) {
        val (dd, dw) = spostaFase(homeNums, ruoliSenzaCasa, i, true)
        bersagli[i] = dove(fx + dd, fy + dw + (pby - fy) * 0.08f, true, i == 0)
    } }
    af.coords().forEachIndexed { i, (fx, fy) -> if (i < 11) {
        val (dd, dw) = spostaFase(awayNums, ruoliSenzaOspiti, i, false)
        bersagli[11 + i] = dove(fx + dd, fy + dw + (pby - fy) * 0.08f, false, i == 0)
    } }
    // Il cervello dei giocatori: smarcamento, pressing, marcatura, linea difensiva e portiere (engine/Cervello.kt)
    run {
        val xs = FloatArray(22) { bersagli[it]?.x ?: 0.5f }; val ys = FloatArray(22) { bersagli[it]?.y ?: 0.5f }
        val rep = IntArray(22)
        it.androcalcio.engine.Cervello.reparti(hf.lines).forEachIndexed { i, v -> rep[i] = v }
        it.androcalcio.engine.Cervello.reparti(af.lines).forEachIndexed { i, v -> rep[11 + i] = v }
        // pressing e marcature sulla palla vera (senza ritardo): chi difende reagisce subito a passaggi e dribbling
        val primaX = xs.copyOf(); val primaY = ys.copyOf()
        it.androcalcio.engine.Cervello.applica(xs, ys, rep, bx, by, sp, tatCasa = tatticaCasa, tatOspiti = tatticaOspiti)
        // 24/12: le istruzioni del mister, seguite tanto quanto i giocatori le sanno interpretare
        tattiche?.let { tt -> it.androcalcio.engine.Interpretazione.applica(xs, ys, rep, bx, by, sp, tt.first, tt.second, (System.nanoTime() / 1_000_000L % 3_600_000L) / 1000f) }
        // Pezzo 1 (08/12): smarcamenti a tempo, coperture e scalate, pressing di squadra, linea del fuorigioco viva
        it.androcalcio.engine.Comportamenti.applica(xs, ys, primaX, primaY, rep, bx, by, sp,
            sim?.azione(minuto, cicloGioco.intValue) ?: it.androcalcio.engine.Comportamenti.Azione(minuto = minuto, ciclo = cicloGioco.intValue),
            resistenzaGioc, tatticaCasa, tatticaOspiti)
        tattiche?.let { tt -> it.androcalcio.engine.MovimentiRuolo.marcaAUomo(xs, ys, sp, tt.first, tt.second) }   // 25/12
        // 26/12: linea difensiva a distanza vera dalla porta e modulo riconoscibile (engine/Assetto)
        it.androcalcio.engine.Assetto.applica(xs, ys, rep, hf.coords(), af.coords(), bx, by, sp, tatticaCasa, tatticaOspiti, sim?.azione(minuto, 0)?.ricevente ?: -1)
        // Posizioni per fase trascinate sulla lavagna (Marco 09/12): in quella fase il giocatore va dove l'hai messo
        if (spostamentiCasa != null || spostamentiOspiti != null) {
            it.androcalcio.engine.PosizioniFase.applica(xs, ys, spostamentiCasa, true, bx, sp)
            it.androcalcio.engine.PosizioniFase.applica(xs, ys, spostamentiOspiti, false, bx, sp)
            it.androcalcio.engine.Cervello.scosta(xs, ys)
        }
        // Tiro: il portiere di chi difende va (e si tuffa) verso il punto di arrivo
        tiro?.let { t ->
            if (t.t >= 0f) { val gk = if (t.casa) 11 else 0; xs[gk] = t.portiereX; ys[gk] = t.portiereY }
        }
        for (i in 0 until 22) bersagli[i] = Offset(xs[i], ys[i])
    }
    val bersagliOra = androidx.compose.runtime.rememberUpdatedState(bersagli)
    val posiz = remember { androidx.compose.runtime.mutableStateListOf<Offset>().also { l -> repeat(22) { l.add(Offset(0.5f, 0.5f)) } } }
    // Esultanza: all'inizio calcolo dove deve andare ciascun compagno del marcatore; poi il ciclo dei movimenti li porta lì
    // Lavoro 107: chi parte e quando (esuParte), chi lo raggiunge (esuInGruppo); gli altri applaudono sul posto
    val esuMappa = remember { HashMap<Int, Offset>() }
    val esuParte = remember { HashMap<Int, Float>() }
    val esuInGruppo = remember { HashSet<Long>() }   // id di marcatore e compagni che lo raggiungono
    androidx.compose.runtime.LaunchedEffect(esultanza?.id) {
        esuMappa.clear(); esuParte.clear(); esuInGruppo.clear()
        val e = esultanza ?: return@LaunchedEffect
        val nums = if (e.casa) homeNums else awayNums
        val base = if (e.casa) 0 else 11
        val campo = nums.filter { it.second.role != "P" }.associate { (base + it.first - 1) to posiz[base + it.first - 1] }
        val marcatore = nums.firstOrNull { it.second.id == e.marcatoreId }?.let { base + it.first - 1 } ?: -1
        it.androcalcio.engine.Esultanza.piano(e.tipo, e.casa, marcatore,
            campo.mapValues { (_, o) -> it.androcalcio.engine.Esultanza.Pt(o.x, o.y) })
            .forEach { (i, q) ->
                esuMappa[i] = Offset(q.dove.x, q.dove.y); esuParte[i] = q.parte
                if (q.partecipa) nums.firstOrNull { (pos, _) -> base + pos - 1 == i }?.let { (_, pl) -> esuInGruppo.add(pl.id) }
            }
    }
    // Tempo dall'inizio dell'esultanza (secondi) e gesto di ogni omino: salto, capriola, giro, ginocchia...
    val esuT = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val esultanzaOra = androidx.compose.runtime.rememberUpdatedState(esultanza)
    // Gol subito (23/12 sera): reazione di ognuno e chi va a centrocampo a chiamare i compagni
    val reazioniGol = remember(esultanza?.id) {
        val e = esultanza
        if (e == null) emptyMap() else {
            val xi = if (e.casa) awayXI else homeXI; val sotto = live?.let { m -> if (e.casa) m.hg - m.ag else m.ag - m.hg } ?: 1
            val cap = it.androcalcio.engine.Leadership.capitano(xi)?.id
            xi.associate { p -> p.id to it.androcalcio.engine.ReazioneGol.modo(p, live?.menteDi(p) ?: it.androcalcio.engine.Mente.base(p), p.id == cap, sotto, e.id * 7 + e.marcatoreId.toInt()) }
        }
    }
    val trascinatore = remember(esultanza?.id) { esultanza?.let { e -> it.androcalcio.engine.ReazioneGol.trascinatore(if (e.casa) awayXI else homeXI) { p -> live?.menteDi(p) ?: it.androcalcio.engine.Mente.base(p) }?.id } ?: 0L }
    val trascinatoreOra = androidx.compose.runtime.rememberUpdatedState(trascinatore)
    fun poseDi(pl: Player, casa: Boolean, k: Int): it.androcalcio.engine.Esultanza.Pose {
        val e = esultanza ?: return it.androcalcio.engine.Esultanza.Pose.FERMA
        if (e.casa != casa) {   // chi ha subito: ognuno reagisce col suo carattere
            val modo = reazioniGol[pl.id] ?: return it.androcalcio.engine.Esultanza.DELUSO
            val parte = 0.5f + (pl.id % 5) * 0.16f   // non tutti nello stesso istante
            return if (esuT.floatValue < parte) it.androcalcio.engine.Esultanza.DELUSO else it.androcalcio.engine.Esultanza.DELUSO.copy(rot = 0f, sy = 1f, reazione = modo, t = esuT.floatValue - parte)
        }
        return if (pl.id == e.marcatoreId) it.androcalcio.engine.Esultanza.poseMarcatoreFasi(e.tipo, esuT.floatValue)
        else it.androcalcio.engine.Esultanza.poseCompagnoFasi(e.tipo, esuT.floatValue, k,
            partecipa = pl.id in esuInGruppo)
    }
    // Velocità di corsa: dalla Velocità (VE) del giocatore, da 0,8 (lento) a 1,25 (velocissimo)
    val passoGioc = remember(homeXI, awayXI, hf, af) {
        FloatArray(22) { i ->
            val nums = if (i < 11) homeNums else awayNums
            val pl = nums.firstOrNull { it.first == (i % 11) + 1 }?.second
            if (pl == null) 1f else 0.8f + 0.45f * (pl.ve.coerceIn(20, 99) - 20) / 79f
        }
    }
    val idPerIndice = remember(homeXI, awayXI, hf, af) {
        LongArray(22) { i -> (if (i < 11) homeNums else awayNums).firstOrNull { it.first == (i % 11) + 1 }?.second?.id ?: 0L }
    }
    // Duelli (lavoro B): caratteristiche vere dei 22 (entrate, dribbling, aggressività, velocità, qualità, altezza, peso)
    val atletiDuello = remember(homeXI, awayXI, hf, af) {
        Array<it.androcalcio.engine.Duelli.Atleta?>(22) { i ->
            val pl = (if (i < 11) homeNums else awayNums).firstOrNull { it.first == (i % 11) + 1 }?.second
            pl?.let { q -> it.androcalcio.engine.Duelli.Atleta(it.androcalcio.engine.Scala.piena(q.en), it.androcalcio.engine.Scala.piena(q.dr), it.androcalcio.engine.Scala.piena(q.ag), it.androcalcio.engine.Scala.piena(q.ve), it.androcalcio.engine.Scala.piena(q.qu), it.androcalcio.engine.Fisico.altezza(q), it.androcalcio.engine.Fisico.pesoForma(q)) }
        }
    }
    val idOra = androidx.compose.runtime.rememberUpdatedState(idPerIndice)
    val idPrima = remember { LongArray(22) }
    val postoUscita = remember { HashMap<Long, Offset>() }   // dov'era chi non è più in campo (serve alla barella)
    if (sim != null) sim.ids = idPerIndice
    if (sim != null) {   // lavoro 100: posti del calcio d'inizio dalla formazione vera
        val cc = hf.coords(); val co = af.coords()
        sim.schieramentoCasa = it.androcalcio.engine.CalcioInizio.schieramento(cc, co, true).map { (x, y) -> Offset(x, y) }
        sim.schieramentoOspiti = it.androcalcio.engine.CalcioInizio.schieramento(cc, co, false).map { (x, y) -> Offset(x, y) }
    }
    if (sim != null) { sim.portieri = (homeXI.firstOrNull { p -> p.role == "P" }?.let { p -> it.androcalcio.engine.Portieri.dati(p) } ?: it.androcalcio.engine.Portieri.Dati()) to
        (awayXI.firstOrNull { p -> p.role == "P" }?.let { p -> it.androcalcio.engine.Portieri.dati(p) } ?: it.androcalcio.engine.Portieri.Dati()) }
    if (sim != null) { sim.atleti = atletiDuello; sim.pressingCasa = tatticaCasa.pressing; sim.pressingOspiti = tatticaOspiti.pressing }
    val velocita = remember { FloatArray(44) }
    val passi = remember { Array(22) { _ -> it.androcalcio.engine.Passo.Stato() } }   // 26/12: corsa con un corpo vero (engine/Passo)
    val partiti = remember { BooleanArray(22) }
    // Arbitro (07/12): corre davvero dietro l'azione in diagonale, sempre nell'inquadratura
    val pallaOra = androidx.compose.runtime.rememberUpdatedState(bx to by)
    val arbitroPos = remember { androidx.compose.runtime.mutableStateOf(Offset(0.42f, 0.58f)) }
    // Pezzo 1 (08/12): guardalinee che corrono di lato a velocità vera (x di quello a destra e di quello a sinistra)
    val guardalinee = remember { androidx.compose.runtime.mutableStateOf(0.75f to 0.25f) }
    val tempoVivo = remember { FloatArray(1) }
    val tempoCiclo = remember { FloatArray(4) }   // tempo del ciclo, palla di prima (x, y), velocità della palla verso la porta
    androidx.compose.runtime.LaunchedEffect(Unit) {
        var prima = 0L
        while (true) { PausaVera.attendi(); androidx.compose.runtime.withFrameNanos { ns ->
            if (prima != 0L && ns - prima in 0L until PASSO_NS) return@withFrameNanos
            val dtVero = if (prima == 0L) 0.016f else ((ns - prima) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            prima = ns
            val dt = dtVero * ritmoOra.value   // tempo di gioco: corsa e palla seguono la velocità scelta
            val fg = fotogrammaOra.value
            if (fg != null) {   // replay registrato: i giocatori sono dove erano, nessuna simulazione
                for (i in 0 until minOf(22, fg.size)) { posiz[i] = fg[i]; partiti[i] = true }
                val rbx = pallaOra.value.first   // guardalinee sulla linea del fotogramma (pezzo 1)
                guardalinee.value = it.androcalcio.engine.Arbitri.linea((11..21).map { j -> posiz[j].x }, rbx, true) to
                    it.androcalcio.engine.Arbitri.linea((0..10).map { j -> posiz[j].x }, rbx, false)
                return@withFrameNanos
            }
            esuT.floatValue = if (esultanzaOra.value != null) esuT.floatValue + dtVero else 0f
            val tg = bersagliOra.value
            // Cambi (24/12): chi entra parte dalla panchina, chi cambia ruolo parte da dov'era; prima comparivano dal nulla
            val adesso = idOra.value
            if (!adesso.contentEquals(idPrima)) {
                val vecchi = posiz.toList()
                for (i in 0 until 22) if (idPrima[i] != 0L && idPrima[i] !in adesso) postoUscita[idPrima[i]] = vecchi[i]
                for (i in 0 until 22) if (partiti[i] && idPrima[i] != 0L && idPrima[i] != adesso[i]) {
                    val j = idPrima.indexOf(adesso[i])
                    posiz[i] = if (j >= 0) vecchi[j] else Offset(0.5f + (if (i < 11) -0.03f else 0.03f), 1.03f)
                    velocita[2 * i] = 0f; velocita[2 * i + 1] = 0f
                }
                adesso.copyInto(idPrima)
            }
            sim?.soccorso?.let { so -> if (!so.trovato) { postoUscita[so.id]?.let { q -> so.punto = q }; if (so.t > 0.05f) so.trovato = true } }
            tempoVivo[0] += dt
            for (i in 0 until 22) {
                // Lavoro 107: durante l'esultanza gli avversari si fermano; i compagni aspettano il loro turno per partire
                val eOra = esultanzaOra.value
                val fermo = eOra != null && ((i < 11) != eOra.casa || (esuParte[i]?.let { esuT.floatValue < it } == true))
                val subito = eOra != null && (i < 11) != eOra.casa
                // Gol subito: il trascinatore corre verso il centro chiamando i compagni; gli altri dopo un po' tornano piano al loro posto
                val versoCentro = subito && idOra.value[i] == trascinatoreOra.value && esuT.floatValue > 1.6f
                val tornano = subito && !versoCentro && i % 11 != 0 && esuT.floatValue > 5.2f + (i % 4) * 0.4f
                val esu = when { versoCentro -> Offset(if (i < 11) 0.485f else 0.515f, 0.5f)
                    tornano -> (if (eOra!!.casa) sim?.schieramentoOspiti else sim?.schieramentoCasa)?.getOrNull(i) ?: posiz[i]
                    fermo -> posiz[i]; else -> esuMappa[i] }
                // Il tiratore va sul punto del tiro; il portiere si lancia
                val tr = tiroOra.value
                val tiratore = tr != null && tr.tiratoreId != 0L && tr.tiratoreId == idOra.value[i] && tr.t > -1.4f && tr.t < 0.5f
                val imposto = esu ?: (if (tiratore) sim?.rincorsa(tr!!) ?: Offset(tr!!.daX, tr.daY) else null) ?: sim?.forzato(i)
                var g = imposto ?: tg[i] ?: continue
                // Gioco aperto (24/12): chi è lontano dalla palla si muove sempre un po', non resta imbambolato
                if (imposto == null && sim != null && sim.fermo == null && i % 11 != 0 && i != sim.possessore &&
                    hypot(g.x - pallaOra.value.first, g.y - pallaOra.value.second) > 0.06f) {
                    val (ox, oy) = it.androcalcio.engine.Vivacita.scarto(i, tempoVivo[0])
                    g = Offset(g.x + ox, g.y + oy)
                }
                if (!partiti[i]) { posiz[i] = g; partiti[i] = true; continue }
                // Tuffo: il corpo segue il volo del tuffo (engine/Portieri), un movimento solo; poi si rialza dov'è caduto
                if (tr != null && esu == null && tr.t >= 0f && tr.t < it.androcalcio.engine.ScenaTiro.DURATA && i == (if (tr.casa) 11 else 0)) {
                    posiz[i] = it.androcalcio.engine.Portieri.posizione(tr).let { q -> Offset(q.first, q.second) }
                    velocita[2 * i] = 0f; velocita[2 * i + 1] = 0f
                    continue
                }
                // Soccorsi (08/12): il giocatore curato resta a terra, va fuori in barella e aspetta oltre la linea
                val so = sim?.soccorso
                if (so != null && so.id == idOra.value[i]) {
                    if (so.punto == null) so.punto = posiz[i]
                    val pu = so.punto!!
                    val fe = it.androcalcio.engine.Soccorsi.ferito(pu.x, pu.y, so.caso, so.t)
                    if (fe != null) {
                        val q = Offset(fe.first, fe.second)
                        // in barella si muove con i medici; a piedi oltre la linea ci va camminando
                        posiz[i] = if (it.androcalcio.engine.Soccorsi.disteso(pu.y, so.caso, so.t)) q else Offset(posiz[i].x + (q.x - posiz[i].x) * minOf(1f, dt * 2f), posiz[i].y + (q.y - posiz[i].y) * minOf(1f, dt * 2f))
                        velocita[2 * i] = 0f; velocita[2 * i + 1] = 0f
                        continue
                    }
                }
                val c = posiz[i]
                var vx = (g.x - c.x) * 2.4f; var vy = (g.y - c.y) * 2.4f
                val colpito = sim != null && sim.aTerraId != 0L && sim.aTerraId == idOra.value[i]
                // Corsa come ISS (Marco 07/12): circa 10 m/s al massimo a ×1 (prima 17), 13 m/s nell'esultanza
                var vmax = (if (esu != null) 0.115f else 0.095f) * passoGioc[i]
                if (tornano) vmax = 0.016f else if (versoCentro) vmax = 0.05f
                if (tiratore) { vmax = if (tr!!.t < 0f) 0.12f else 0.25f; vx *= 3f; vy *= 3f }
                if (sim?.fermo != null && !sim.inBarriera(i) && !sim.batte(i)) vmax = when (sim.fermo) { it.androcalcio.engine.CalcioInizio.TESTO -> RIENTRO; INTERVALLO -> 0.065f; else -> 0.04f }   // gioco fermo: si cammina (dopo il gol si corre al proprio posto)
                if (colpito) vmax = if (sim!!.aTerraT < 3f) 0f else 0.05f   // a terra 3 secondi, poi zoppica
                // Duelli: il difensore scatta sul portatore, chi ha la palla rallenta; il saltato e chi inciampa restano indietro
                sim?.duello?.let { du -> if (!du.risolto) {
                    if (i == du.dif) { vmax = 0.16f; vx *= 2.5f; vy *= 2.5f } else if (i == du.att) { vmax *= 0.65f } } }
                if (sim != null && i == sim.saltato && sim.reazione(i) == null) vmax = 0.025f
                if (sim != null && i == sim.inciampa && sim.inciampaT < 1.35f) vmax = 0.01f
                // Entrate, scivolate, muri: slancio pieno fino al contatto, poi l'erba frena; a terra non ci si sposta
                sim?.reazione(i)?.let { r -> if (r.attiva) { vx *= 2.6f; vy *= 2.6f; vmax = 0.095f * r.slancio } else if (r.t > -0.5f) { vx *= 2f; vy *= 2f } }
                // Corsa libera (26/12): spinta, frenata e curve da persona; gli scontri, le cadute e il tiro restano con i loro tempi
                val urto = sim != null && ((i == sim.spintaIdx && sim.spintaT < 0.45f) || i == sim.inciampa || sim.reazione(i) != null || sim.duello?.let { du -> !du.risolto && i == du.dif } == true)
                if (!tiratore && !colpito && !urto && vmax > 0f) {
                    val st = passi[i]
                    st.vx = velocita[2 * i] * it.androcalcio.engine.Falso3D.LUNGHEZZA; st.vy = velocita[2 * i + 1] * it.androcalcio.engine.Falso3D.LARGHEZZA
                    val (nx, ny) = it.androcalcio.engine.Passo.muovi(st, c.x, c.y, g.x, g.y, vmax * it.androcalcio.engine.Falso3D.LUNGHEZZA, dt, preciso = imposto != null, forza = if (imposto != null) 1.35f else 1f)
                    velocita[2 * i] = st.vx / it.androcalcio.engine.Falso3D.LUNGHEZZA; velocita[2 * i + 1] = st.vy / it.androcalcio.engine.Falso3D.LARGHEZZA
                    posiz[i] = Offset(nx, ny)
                    continue
                }
                passi[i].fermo = false
                val m = hypot(vx, vy)
                if (m > vmax) { if (vmax <= 0f) { vx = 0f; vy = 0f } else { vx *= vmax / m; vy *= vmax / m } }
                if (sim != null && i == sim.spintaIdx && sim.spintaT < 0.45f) { vx += sim.spintaVx; vy += sim.spintaVy }   // urto del contrasto (passo 4)
                val a = kotlin.math.min(1f, dt * 4.5f)
                velocita[2 * i] += (vx - velocita[2 * i]) * a
                velocita[2 * i + 1] += (vy - velocita[2 * i + 1]) * a
                posiz[i] = Offset(c.x + velocita[2 * i] * dt, c.y + velocita[2 * i + 1] * dt)
            }
            sim?.let { s -> s.cadutaRichiesta()?.let { r -> idOra.value.getOrNull(r.first)?.let { id -> s.cade(id, r.second) } } }   // cadute sui falli (passo 4)
            sim?.avanza(dt, posiz)
            run {
                val (pbx, pby) = pallaOra.value
                val chi = sim?.possessore?.takeIf { it in 0..21 }?.let { it < 11 }
                // ciclo di gioco per i tempi degli smarcamenti (pezzo 1)
                tempoCiclo[0] += dt
                if (tempoCiclo[0] >= 2.2f) { tempoCiclo[0] = 0f; cicloGioco.intValue = cicloGioco.intValue + 1 }
                // velocità della palla lungo il campo (m/s, media mobile): contropiede se corre forte verso la porta
                val vPalla = if (dt > 0f) (pbx - tempoCiclo[1]) * it.androcalcio.engine.Falso3D.LUNGHEZZA / dt else 0f
                tempoCiclo[1] = pbx; tempoCiclo[2] = pby
                tempoCiclo[3] += (vPalla.coerceIn(-30f, 30f) - tempoCiclo[3]) * kotlin.math.min(1f, dt * 2f)
                val contropiede = chi != null && (if (chi) tempoCiclo[3] else -tempoCiclo[3]) > 5f
                // arbitro in diagonale, a 15-20 m dalla palla, fuori dalle linee di passaggio
                val compagni = if (chi == null) emptyList() else (if (chi) 1..10 else 12..21)
                    .filter { j -> j != sim?.possessore && j < posiz.size }
                    .sortedBy { j -> hypot(posiz[j].x - pbx, posiz[j].y - pby) }.take(3)
                    .map { j -> posiz[j].x to posiz[j].y }
                val a0 = arbitroPos.value
                val n = it.androcalcio.engine.Arbitri.segui(a0.x to a0.y,
                    sim?.miraArbitro() ?: it.androcalcio.engine.Arbitri.miraDiagonale(pbx, pby, chi, compagni, contropiede, sim?.arbitro?.fiato ?: 2), dt,
                    it.androcalcio.engine.Arbitri.corsa(sim?.arbitro?.fiato ?: 2, contropiede))
                arbitroPos.value = Offset(n.first, n.second)
                sim?.posArbitro = arbitroPos.value
                // guardalinee: sul penultimo difensore (o sulla palla se più avanti), correndo di lato
                val (gd, gs) = guardalinee.value
                guardalinee.value = it.androcalcio.engine.Arbitri.corsaGuardalinee(gd,
                    it.androcalcio.engine.Arbitri.linea((11..21).map { j -> posiz[j].x }, pbx, true), dt) to
                    it.androcalcio.engine.Arbitri.corsaGuardalinee(gs,
                        it.androcalcio.engine.Arbitri.linea((0..10).map { j -> posiz[j].x }, pbx, false), dt)
            }
            if (dt > 0f) registraOra.value?.invoke(dt, posiz)
        } }
    }

    val conosciuti = remember { HashMap<Long, it.androcalcio.ui.components.Omino3D>() }
    if (vista3D) {
        fun omini(nums: List<Pair<Int, Player>>, maglia: Pair<Color, Color>, casa: Boolean, base: Int) = nums.mapNotNull { (pos, pl) ->
            val n = posiz.getOrNull(base + pos - 1) ?: return@mapNotNull null
            val (capelli, pelle) = colori[pl.id] ?: (Color(0xFF3A2A1A) to Color(0xFFF1C9A0))
            val portiere = pl.role == "P"
            val m = if (portiere) (if (casa) portieri.first else portieri.second) else maglia.first
            val volto = volti[pl.id] ?: AvatarGen.specDi(pl.name, mappa)
            // disegno vero della maglia (23/12), solo se in campo c'è davvero il suo primo colore
            val kit = if (portiere) null else MaglieInCampo.kit[(if (casa) home else away).id]?.takeIf { k -> Color(k.c1) == maglia.first }
            it.androcalcio.ui.components.Omino3D(n.x, n.y, m, if (portiere) Inchiostro else maglia.second, maglia.second,
                pelle, capelli, casa, mio = mioCasa == casa,
                kit = kit, id = pl.id, nome = pl.name.substringAfterLast(' '), ruolo = pl.role, num = if (pl.numero > 0) pl.numero else pos,
                aspetto = OminiVolto.aspetto(volto, Fisico.corporatura(pl), portiere),
                barba = coloreBarba(volto), fascia = coloreFascia(volto),
                scarpe = Color(OminiVolto.coloreScarpini(volto[AvatarGen.SCARPINI])),
                guanti = Color(OminiVolto.coloreGuanti(volto[AvatarGen.GUANTI])),
                pose = if (sim != null && sim.disteso(pl.id))
                    it.androcalcio.engine.Esultanza.Pose(dy = if (sim.soccorso?.let { so -> so.id == pl.id && it.androcalcio.engine.Soccorsi.inBarella(so.punto?.y ?: 0.5f, so.caso, so.t) } == true) 0.55f else 0f, rot = 90f, sy = 0.6f)
                    else poseDi(pl, casa, pos))
        }
        // Soccorsi nel 3D (08/12): due medici (maglia bianca, croce rossa) con la barella; nel grave il ferito è disegnato a parte
        fun rosa(o: it.androcalcio.ui.components.Omino3D) = o.also { q -> if (q.id != 0L) conosciuti[q.id] = q }
        fun medici(): List<it.androcalcio.ui.components.Omino3D> {
            val so = sim?.soccorso ?: return emptyList()
            val pu = so.punto ?: return emptyList()
            val bianco = Color.White; val rosso = Color(0xFFE53935)
            val curano = it.androcalcio.engine.Soccorsi.curano(pu.y, so.t)
            val doc = it.androcalcio.engine.Soccorsi.medici(pu.x, pu.y, so.caso, so.t).map { (mx, my) ->
                it.androcalcio.ui.components.Omino3D(mx, my, bianco, rosso, bianco, Color(0xFFF1C9A0), Color(0xFF3A2A1A), true,
                    pose = if (curano) it.androcalcio.engine.Esultanza.Pose(sy = 0.72f) else it.androcalcio.engine.Esultanza.Pose.FERMA)
            }
            val ferito = if (so.caso != it.androcalcio.engine.Soccorsi.Caso.GRAVE) null else it.androcalcio.engine.Soccorsi.ferito(pu.x, pu.y, so.caso, so.t)?.let { (fx, fy) ->
                (conosciuti[so.id]?.copy(x = fx, y = fy, id = 0L, forza = null, mossa = null, verso = null, marca = false)
                    ?: it.androcalcio.ui.components.Omino3D(fx, fy, so.maglia, Color.White, so.maglia, Color(0xFFF1C9A0), Color(0xFF3A2A1A), true)).copy(
                    pose = it.androcalcio.engine.Esultanza.Pose(dy = if (it.androcalcio.engine.Soccorsi.inBarella(pu.y, so.caso, so.t)) 0.55f else 0f, rot = 90f, sy = 0.6f))
            }
            return doc + listOfNotNull(ferito)
        }
        // Calcio del tiratore e tuffo del portiere (gesti forzati sull'omino)
        val t0 = tiro
        fun conGesto(o: it.androcalcio.ui.components.Omino3D): it.androcalcio.ui.components.Omino3D {
            if (sim != null && sim.rinvioChi >= 0 && o.id != 0L && o.id == idPerIndice.getOrNull(sim.rinvioChi))
                return o.copy(forza = if (sim.rinvioCorto) it.androcalcio.engine.Animazioni.Gesto.PASSAGGIO else it.androcalcio.engine.Animazioni.Gesto.CALCIO,
                    forzaT = sim.rinvioT, verso = sim.rinvioVerso)
            // Chi ha subito un fallo: cade, si tiene la caviglia, si rialza
            if (sim != null && sim.aTerraId == o.id && sim.aTerraId != 0L && sim.soccorso?.id != o.id && sim.aTerraT < minOf(3f, sim.aTerraFine))
                return o.copy(mossa = "caduta", mossaK = it.androcalcio.engine.Difesa.puntoCaduta(sim.aTerraT, minOf(3f, sim.aTerraFine)))
            // Entrate, scivolate, gambe allungate, muri e salti dei difensori (engine/Difesa)
            sim?.reazione(idPerIndice.indexOf(o.id))?.let { r -> if (r.attiva) return o.copy(forza = r.azione.gesto, forzaT = r.k, forzaLato = r.lato, mossa = r.azione.nome, mossaK = r.k) }
            // Duelli (lavoro B): entrata, scivolata, spallata, stacco di testa in due; chi inciampa; il saltato a terra
            sim?.duello?.let { d ->
                val k = (d.t / d.tipo.durata).coerceIn(0f, 1f)
                if (o.id == idPerIndice.getOrNull(d.dif)) return o.copy(forza = when (d.tipo) {
                    it.androcalcio.engine.Duelli.Tipo.PIEDE -> it.androcalcio.engine.Animazioni.Gesto.CONTRASTO; it.androcalcio.engine.Duelli.Tipo.SCIVOLATA -> it.androcalcio.engine.Animazioni.Gesto.SCIVOLATA; it.androcalcio.engine.Duelli.Tipo.SPALLA -> it.androcalcio.engine.Animazioni.Gesto.SPALLATA; it.androcalcio.engine.Duelli.Tipo.AEREO -> it.androcalcio.engine.Animazioni.Gesto.TESTA
                }, forzaT = k, forzaLato = d.lato, forzaStile = (d.dif + d.att) % 2)
                if (o.id == idPerIndice.getOrNull(d.att)) when (d.tipo) {
                    it.androcalcio.engine.Duelli.Tipo.SPALLA -> return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.SPALLATA, forzaT = k, forzaLato = -d.lato)
                    it.androcalcio.engine.Duelli.Tipo.AEREO -> return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.TESTA, forzaT = k)
                    else -> {}
                }
            }
            // Protesta in barriera (08/12): un difensore allarga le braccia mentre l'arbitro lo fa indietreggiare
            if (sim != null && sim.protestaChi >= 0 && sim.fermo == "PUNIZIONE" && it.androcalcio.engine.Barriera.protesta(sim.barrieraT) && o.id == idPerIndice.getOrNull(sim.protestaChi))
                return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.PROTESTA, forzaT = it.androcalcio.engine.Barriera.protestaT(sim.barrieraT))
            // Barriera (lavoro D): al calcio della punizione salta tutta insieme
            if (sim != null && t0 != null && t0.t in 0f..0.6f) {
                val i = idPerIndice.indexOf(o.id)
                if (i >= 0 && sim.inBarriera(i)) return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.TESTA, forzaT = t0.t / 0.6f)
            }
            if (sim != null && sim.inciampa >= 0 && o.id == idPerIndice.getOrNull(sim.inciampa))
                return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.INCIAMPO, forzaT = (sim.inciampaT / 1.9f).coerceIn(0f, 1f), forzaStile = sim.inciampaStile)
            // Colpo al volo in arrivo (24/12): chi sta per colpire segue il pallone, si gira e stacca prima che arrivi
            sim?.colpoInArrivo?.let { (i, g, manca) -> if (o.id != 0L && o.id == idPerIndice.getOrNull(i)) {
                val dorso = g == it.androcalcio.engine.Animazioni.Gesto.ROVESCIATA || g == it.androcalcio.engine.Animazioni.Gesto.SFORBICIATA
                val porta = if (o.casa) 0f else kotlin.math.PI.toFloat()
                return if (manca > 0.45f) o.copy(verso = if (dorso) porta + kotlin.math.PI.toFloat() else null, diSpalle = dorso)
                    else o.copy(forza = g, forzaT = ((0.45f - manca) / 1.2f).coerceIn(0f, 0.375f), verso = porta, diSpalle = dorso)
            } }
            // Passaggio: la gamba si carica un attimo prima che la palla parta
            if (sim != null && sim.caricaChi >= 0 && o.id != 0L && o.id == idPerIndice.getOrNull(sim.caricaChi))
                return o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.PASSAGGIO, forzaT = sim.caricaK, verso = sim.caricaVerso)
            val t = tiro ?: return o
            val k = t.calcio
            val versoTiro = kotlin.math.atan2((t.aY - t.daY) * it.androcalcio.engine.Falso3D.LARGHEZZA, (t.aX - t.daX) * it.androcalcio.engine.Falso3D.LUNGHEZZA)
            return when {
                t.acrobazia != null && o.id == t.tiratoreId -> o.copy(forza = t.gestoTipo, forzaT = t.acrobazia!!, forzaLato = if (t.aY >= o.y) 1f else -1f, verso = versoTiro, diSpalle = t.gestoTipo == it.androcalcio.engine.Animazioni.Gesto.ROVESCIATA || t.gestoTipo == it.androcalcio.engine.Animazioni.Gesto.SFORBICIATA)
                k != null && o.id == t.tiratoreId -> o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.CALCIO, forzaT = k, verso = versoTiro)
                // scavalcato da centrocampo: corre verso la sua porta, poi si dispera
                o.ruolo == "P" && o.casa != t.casa && t.t >= 0f && it.androcalcio.engine.Portieri.scavalcato(t) ->
                    if (t.t < t.volo + 0.1f) o.copy(verso = if (t.casa) 0f else kotlin.math.PI.toFloat())
                    else o.copy(mossa = "deluso1", mossaK = (t.t * 0.3f) % 1f, verso = if (t.casa) 0f else kotlin.math.PI.toFloat())
                o.ruolo == "P" && o.casa != t.casa && t.t >= 0f && (it.androcalcio.engine.Portieri.guarda(t) || it.androcalcio.engine.Portieri.attende(t)) -> o.copy(marca = true, verso = it.androcalcio.engine.Portieri.direzione(t))
                o.ruolo == "P" && o.casa != t.casa && t.t >= 0f && t.t < it.androcalcio.engine.ScenaTiro.DURATA ->
                    it.androcalcio.engine.Portieri.secondi(t).let { sec -> val mo = it.androcalcio.engine.Portieri.mossa(t)
                    o.copy(forza = it.androcalcio.engine.Animazioni.Gesto.TUFFO, forzaT = sec ?: 2.7f,
                        // 83Kfake: la mossa intera, col lato; sul gol resta seduto invece di rialzarsi
                        mossa = if (sec == null || (t.esito == it.androcalcio.engine.ScenaTiro.Esito.GOL && mo.lati && sec > 1.45f)) (if (t.esito == it.androcalcio.engine.ScenaTiro.Esito.GOL) "seduto_gol" else "pronto") else mo.nome,
                        mossaK = if (sec == null) 0.3f else sec / mo.durata, mossaLati = mo.lati, verso = it.androcalcio.engine.Portieri.direzione(t),
                        forzaLato = it.androcalcio.engine.Portieri.lato(t), forzaAlto = t.alto, forzaStile = it.androcalcio.engine.ScenaTiro.stileParata(t),
                        forzaEsito = when (t.esito) { it.androcalcio.engine.ScenaTiro.Esito.GOL -> 0; it.androcalcio.engine.ScenaTiro.Esito.PARATA -> 1; else -> 2 }) }
                else -> o
            }
        }
        it.androcalcio.ui.components.Campo3D(
            (omini(homeNums, mH, true, 0) + omini(awayNums, mA, false, 11)).map { o -> conGesto(rosa(o)).let { q -> if (sim != null && sim.inMarcatura(idPerIndice.indexOf(q.id))) q.copy(marca = true) else q } } + medici(),
            if (sim?.fermo?.startsWith("VAR") == true) Offset(0.5f, 0.98f)
            else if (esultanza?.tipo?.extra == it.androcalcio.engine.Esultanza.Extra.ARBITRO && posiz.getOrNull(idPerIndice.indexOf(esultanza.marcatoreId)) != null)
                posiz[idPerIndice.indexOf(esultanza.marcatoreId)].let { m -> Offset((m.x + 0.04f).coerceAtMost(0.97f), m.y) } else arbitroPos.value,
            bx, by, quota, (riquadro ?: Modifier).border(3.dp, Inchiostro), riempi = riquadro != null, proporzioniIss = false, hud = hud3D,
            meteo = meteo, prato = prato, sera = sera, usura = usura, pozze = pozze, neve = neve, vento = vento,
            reteCasaAttacca = tiro?.casa == true, rete = tiro?.rete ?: 0f,
            festa = esultanza?.let { e -> posiz.getOrNull(idPerIndice.indexOf(e.marcatoreId))?.let { p -> Triple(e.tipo, p, esuT.floatValue) } },
            piazzato = sim?.piazzato,
            gestoArbitro = sim?.gestoArbitro() ?: it.androcalcio.engine.Arbitri.Gesto.NESSUNO,
            lineeGuardalinee = guardalinee.value,
            bandiera = if (sim?.fermo == "FUORIGIOCO") (if (bx >= 0.5f) 1 else 2) else 0,
            caduta = sim?.caduta,
            attaccoCasa = sim?.possessore?.takeIf { it in 0..21 }?.let { it < 11 } ?: attaccoCasa,
            schiuma = sim?.schiuma(), alfaSchiuma = it.androcalcio.engine.Barriera.alfaSchiuma(sim?.schiumaDopo ?: 0f),
            scrittaArbitro = sim?.scrittaArbitro() ?: sim?.scrittaSoccorso(),
            barella = sim?.soccorso?.let { so -> so.punto?.let { pu -> it.androcalcio.engine.Soccorsi.barella(pu.x, pu.y, so.caso, so.t) } },
            giocoFermo = sim?.fermo.let { f -> f != null && f != "PUNIZIONE" && f != "RIGORE" && f != "CALCIO D'ANGOLO" },
            segnali = if (sim == null) null else it.androcalcio.ui.components.SegnaliFx(tiro, sim.fermo, meteo, vento, golSuoi = hud3D?.gol?.second ?: 1, rigore = sim.golSuRigore,
                golDiCasa = esultanza?.casa ?: true, cure = sim.soccorso?.let { so -> so.punto?.takeIf { pu -> it.androcalcio.engine.Soccorsi.curano(pu.y, so.t) }?.let { pu -> pu.x to pu.y } }),
            soccorsi = sim?.soccorso?.let { so -> so.punto?.let { pu -> it.androcalcio.ui.components.Soccorsi83K(so.caso, so.t, pu.x, pu.y, so.id, conosciuti[so.id]) } },
            tiene = sim?.tienePalla?.let { i -> idPerIndice.getOrNull(i) } ?: 0L,
            tifo = tifo, largo = riquadro != null, telecamera = telecamera)   // tutto schermo: più campo ai lati, giocatori come ISS (lavoro 98)
        return
    }
    // Vento: orologio che fa ridisegnare il campo (altrimenti le bandierine restano ferme quando nulla si muove)
    val orologioVento = remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    if (!vento.calmo) androidx.compose.runtime.LaunchedEffect(Unit) { while (true) { PausaVera.attendi(); androidx.compose.runtime.withFrameNanos { ns -> orologioVento.longValue = ns } } }
    Canvas((riquadro ?: Modifier.fillMaxWidth().aspectRatio(1.45f)).border(3.dp, Inchiostro)) {
        val tVento = orologioVento.longValue / 1e9f   // letto qui: a ogni fotogramma il campo si ridisegna
        val w = size.width; val h = size.height
        val top = h * 0.10f; val bottom = h * 0.90f; val ph = bottom - top
        fun p(fx: Float, fy: Float) = Offset(fx * w, top + fy * ph)

        tribuna(0f, top, mH.first, mA.first, tifo, alta = true)
        tribuna(bottom, h - bottom, mA.first, mH.first, tifo, alta = false)
        for (i in 0 until 4) cartellone(i, i * w / 4f + 1f, top - h * 0.05f, w / 4f - 2f, h * 0.05f)

        // Prato: strisce del tosaerba, luce dei riflettori dall'alto, bordi più scuri
        val strisce = 14
        for (i in 0 until strisce) drawRect(if (i % 2 == 0) Color(0xFF3B9A47) else Color(0xFF33893F),
            Offset(i * w / strisce, top), Size(w / strisce + 1f, ph))
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Black.copy(alpha = 0.14f)), top, bottom),
            Offset(0f, top), Size(w, ph))
        drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.30f)), Offset(w / 2, top + ph / 2), w * 0.75f),
            Offset(0f, top), Size(w, ph))

        pratoRovinato(top, ph, usura, pozze, neve)

        // Linee del campo
        val bianco = Color.White.copy(alpha = 0.88f)
        val st = Stroke(width = 2.5f)
        val m = 0.035f
        drawRect(bianco, p(m, m), Size(w * (1 - 2 * m), ph * (1 - 2 * m)), style = st)
        drawLine(bianco, p(0.5f, m), p(0.5f, 1 - m), 2.5f)
        drawCircle(bianco, ph * 0.15f, p(0.5f, 0.5f), style = st)
        drawCircle(bianco, 3.5f, p(0.5f, 0.5f))
        // Vento (fisica, passo 2): bandierine d'angolo che sventolano nel verso del vento e freccia in alto al centro
        run {
            val tens = it.androcalcio.engine.Vento.tensione(vento)
            val lv = kotlin.math.hypot(vento.lungo, vento.largo).coerceAtLeast(0.001f)
            val ux = if (vento.calmo) 0.25f else vento.lungo / lv; val uy = if (vento.calmo) 1f else vento.largo / lv
            val ond = kotlin.math.sin(tVento * 7f) * 0.35f * tens
            val lb = ph * (0.035f + 0.02f * tens)
            for (cx in listOf(m, 1 - m)) for (cy in listOf(m, 1 - m)) {
                val o = p(cx, cy)
                val px = -uy; val py = ux   // perpendicolare: larghezza del drappo
                val punta = Offset(o.x + (ux + px * ond) * lb, o.y + (uy + py * ond) * lb)
                val lato2 = Offset(o.x + px * lb * 0.45f, o.y + py * lb * 0.45f)
                drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(o.x, o.y); lineTo(punta.x, punta.y); lineTo(lato2.x, lato2.y); close() }, Color(0xFFFFD21F))
                drawCircle(Color.White, 2.5f, o)
            }
            if (!vento.calmo) {
                val c = p(0.5f, 0.10f); val l = ph * (0.05f + 0.025f * vento.forza)
                val fine = Offset(c.x + ux * l / 2, c.y + uy * l / 2); val via = Offset(c.x - ux * l / 2, c.y - uy * l / 2)
                val col = Color.White.copy(alpha = 0.75f)
                drawLine(col, via, fine, 3f)
                for (sg in listOf(-1f, 1f)) drawLine(col, fine, Offset(fine.x - ux * l * 0.3f + -uy * sg * l * 0.2f, fine.y - uy * l * 0.3f + ux * sg * l * 0.2f), 3f)
                if (vento.forza >= 2) drawLine(col, Offset(via.x + -uy * l * 0.12f, via.y + ux * l * 0.12f), Offset(via.x - -uy * l * 0.12f, via.y - ux * l * 0.12f), 3f)
            }
        }
        for (lato in 0..1) {
            val x0 = if (lato == 0) m else 1 - m - 0.14f
            drawRect(bianco, p(x0, 0.22f), Size(w * 0.14f, ph * 0.56f), style = st)
            val x1 = if (lato == 0) m else 1 - m - 0.05f
            drawRect(bianco, p(x1, 0.38f), Size(w * 0.05f, ph * 0.24f), style = st)
            val dischetto = if (lato == 0) m + 0.10f else 1 - m - 0.10f
            drawCircle(bianco, 3f, p(dischetto, 0.5f))
            // Lunetta dell'area
            val cx = p(dischetto, 0.5f)
            drawArc(bianco, if (lato == 0) -55f else 125f, 110f, false,
                Offset(cx.x - ph * 0.15f, cx.y - ph * 0.15f), Size(ph * 0.30f, ph * 0.30f), style = st)
            // Porta con la rete
            val gx = if (lato == 0) m - 0.022f else 1 - m
            val g0 = p(gx, 0.44f)
            val gs = Size(w * 0.022f, ph * 0.12f)
            drawRect(Color.White.copy(alpha = 0.22f), g0, gs)
            for (k in 1..3) drawLine(Color.White.copy(alpha = 0.5f), Offset(g0.x, g0.y + gs.height * k / 4f), Offset(g0.x + gs.width, g0.y + gs.height * k / 4f), 1f)
            for (k in 1..2) drawLine(Color.White.copy(alpha = 0.5f), Offset(g0.x + gs.width * k / 3f, g0.y), Offset(g0.x + gs.width * k / 3f, g0.y + gs.height), 1f)
            drawRect(Color.White, g0, gs, style = Stroke(width = 3f))
        }

        // Gol: la rete si gonfia dove entra il pallone
        if (tiro != null && tiro.rete > 0f) {
            val dir = if (tiro.casa) 1f else -1f
            val fondo = if (tiro.casa) 1f - 0.035f + 0.022f else 0.035f - 0.022f
            val sporge = dir * 0.022f * tiro.rete
            val sacca = androidx.compose.ui.graphics.Path()
            val su = p(fondo, tiro.aY - 0.05f); val punta = p(fondo + sporge * 2f, tiro.aY); val giu = p(fondo, tiro.aY + 0.05f)
            sacca.moveTo(su.x, su.y); sacca.quadraticBezierTo(punta.x, punta.y, giu.x, giu.y); sacca.close()
            drawPath(sacca, Color.White.copy(alpha = 0.45f))
            drawPath(sacca, Color.White, style = Stroke(width = 3f))
            for (k in -2..2) drawLine(Color.White.copy(alpha = 0.7f), p(fondo - dir * 0.015f, tiro.aY + k * 0.018f),
                p(fondo + sporge * (1f - abs(k) * 0.3f), tiro.aY + k * 0.018f), 1.5f)
        }

        // Sera: stadio buio e fasci dei riflettori (i giocatori, disegnati dopo, restano ben visibili)
        if (sera) luciSera()

        // Giocatori
        val r = ph * 0.042f
        val piede = Offset(r * 0.95f, r * 0.45f)   // la palla sta accanto al pallino di chi la gioca

        // Traiettoria blu tratteggiata dell'azione (sotto giocatori e pallone)
        if (scia.size >= 2) {
            val tratteggio = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(r * 0.7f, r * 0.6f))
            val percorso = androidx.compose.ui.graphics.Path()
            scia.forEachIndexed { i, o ->
                val q = p(o.x, o.y) + piede
                if (i == 0) percorso.moveTo(q.x, q.y) else percorso.lineTo(q.x, q.y)
            }
            drawPath(percorso, Color.White.copy(alpha = 0.55f), style = Stroke(width = r * 0.34f, cap = StrokeCap.Round, pathEffect = tratteggio))
            drawPath(percorso, Color(0xFF1E5BFF), style = Stroke(width = r * 0.2f, cap = StrokeCap.Round, pathEffect = tratteggio))
        }

        // Giocatori come pallini numerati (stile Football Manager). Si muovono con l'azione: chi attacca sale,
        // chi difende arretra e si stringe verso la palla, e i vicini alla palla le vanno incontro.
        val bTerra = p(bx, by)
        fun pallino(pl: Player, cBase: Offset, maglia: Pair<Color, Color>, numero: Int, casa: Boolean) {
            val pz = poseDi(pl, casa, numero)
            val colp = sim != null && sim.aTerraId == pl.id && sim.aTerraId != 0L
            val zoppo = if (colp && sim!!.aTerraT >= 3f) abs(sin(sim.aTerraT * 9f)) * r * 0.35f else 0f
            val c = Offset(cBase.x, cBase.y - pz.dy * r * 2.2f - zoppo)    // salto del marcatore; chi zoppica sobbalza
            val portiere = pl.role == "P"
            val col = if (portiere) (if (casa) Color(0xFFF4D03F) else Color(0xFF7CD957)) else maglia.first
            val rp = r * 0.95f
            // La mia squadra: alone giallo sotto il pallino, così si riconosce subito
            if (mioCasa != null && casa == mioCasa) drawCircle(Color(0xFFFFE23D).copy(alpha = 0.55f), rp * 1.45f, c)
            drawCircle(Color.Black.copy(alpha = 0.3f), rp, Offset(c.x + r * 0.15f, c.y + r * 0.22f))
            if (sim != null && sim.disteso(pl.id)) {
                // a terra: pallino disteso
                drawOval(col, Offset(c.x - rp * 1.3f, c.y - rp * 0.5f), Size(rp * 2.6f, rp))
                drawOval(Inchiostro, Offset(c.x - rp * 1.3f, c.y - rp * 0.5f), Size(rp * 2.6f, rp), style = Stroke(width = r * 0.15f))
                return
            }
            val scena = tiro != null && portiere && casa != tiro.casa && tiro.t >= 0f
            val inTuffo = scena && tiro!!.t >= it.androcalcio.engine.ScenaTiro.STACCO && tiro.t < it.androcalcio.engine.ScenaTiro.REAZIONE
            val reazione = if (scena && tiro!!.t >= it.androcalcio.engine.ScenaTiro.REAZIONE && tiro.t < it.androcalcio.engine.ScenaTiro.DURATA) tiro.esito else null
            if (inTuffo) {
                // tuffo basso: stacco, volo breve (ombra che si stacca), poi disteso a terra verso il pallone
                val tt = tiro!!.t
                val k = ((tt - it.androcalcio.engine.ScenaTiro.STACCO) / 0.15f).coerceIn(0f, 1f); val v = tiro.lato
                val su = if (tt < it.androcalcio.engine.ScenaTiro.ATTERRA) sin(PI.toFloat() * (tt - it.androcalcio.engine.ScenaTiro.STACCO) / (it.androcalcio.engine.ScenaTiro.ATTERRA - it.androcalcio.engine.ScenaTiro.STACCO)) else 0f
                val lungo = rp * (2f + 2.2f * k)
                val cy = c.y - su * rp * 0.7f
                val alto = if (v > 0) cy - rp else cy + rp - lungo
                drawRoundRect(Color.Black.copy(alpha = 0.25f), Offset(c.x - rp * 0.6f, alto + su * rp * 0.9f), Size(rp * 1.2f, lungo), CornerRadius(rp * 0.6f))
                drawRoundRect(col, Offset(c.x - rp * 0.75f, alto), Size(rp * 1.5f, lungo), CornerRadius(rp * 0.75f))
                drawRoundRect(Inchiostro, Offset(c.x - rp * 0.75f, alto), Size(rp * 1.5f, lungo), CornerRadius(rp * 0.75f), style = Stroke(width = r * 0.2f))
                val fine = if (v > 0) alto + lungo else alto
                for (lato in listOf(-1f, 1f)) {
                    val mano = Offset(c.x + lato * rp * 0.45f, fine + v * rp * 0.9f * k)
                    drawLine(col, Offset(c.x + lato * rp * 0.4f, fine - v * rp * 0.4f), mano, r * 0.35f, StrokeCap.Round)
                    drawCircle(Color.White, r * 0.3f, mano)
                    drawCircle(Inchiostro, r * 0.3f, mano, style = Stroke(width = r * 0.1f))
                }
                // parata: il pallone resta stretto tra i guanti
                if (tiro.esito == it.androcalcio.engine.ScenaTiro.Esito.PARATA && tt >= it.androcalcio.engine.ScenaTiro.ATTERRA)
                    drawCircle(Color.White, r * 0.45f, Offset(c.x, fine + v * rp * 1.2f))
                return
            }
            val calcio = if (tiro != null && tiro.tiratoreId == pl.id) tiro.calcio else null
            if (calcio != null) {
                // gamba che carica dietro e colpisce in avanti
                val dir = if (tiro!!.casa) 1f else -1f
                val avanti = if (calcio < 0.35f) -calcio / 0.35f else (-1f + (calcio - 0.35f) / 0.25f * 2.2f).coerceAtMost(1.2f)
                val piedeG = Offset(c.x + dir * rp * 2.1f * avanti, c.y + rp * (1.5f - 0.5f * abs(avanti)))
                drawLine(Inchiostro, c, piedeG, r * 0.62f, StrokeCap.Round)
                drawLine(maglia.second, c, piedeG, r * 0.38f, StrokeCap.Round)
                drawCircle(Inchiostro, r * 0.34f, piedeG)
                if (calcio in 0.38f..0.62f) for (j in -1..1) drawLine(Color(0xFFFFE23D),
                    Offset(piedeG.x + dir * r * 0.5f, piedeG.y + j * r * 0.5f), Offset(piedeG.x + dir * r * 1.4f, piedeG.y + j * r * 1.1f), 3f, StrokeCap.Round)
            }
            drawCircle(col, rp, c)
            drawCircle(if (portiere) Inchiostro else maglia.second, rp, c, style = Stroke(width = r * 0.2f))
            // Chi ha la palla ha un anello giallo
            if (hypot(c.x - bTerra.x, c.y - bTerra.y) < rp * 2.3f) drawCircle(Color(0xFFFFE23D), rp * 1.28f, c, style = Stroke(width = r * 0.16f))
            val stile = TextStyle(color = if (luminanza(col) > 0.6f) Inchiostro else Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            val mm = textMeasurer.measure(numero.toString(), stile)
            drawText(textMeasurer, numero.toString(), topLeft = Offset(c.x - mm.size.width / 2f, c.y - mm.size.height / 2f), style = stile)
            // Volto come nella scheda (decisione 131): testa sopra il pallino con pelle, capelli, occhi e barba
            val (capelli, pelle) = colori[pl.id] ?: (Color(0xFF3A2A1A) to Color(0xFFF1C9A0))
            val volto = volti[pl.id]
            val rt = rp * 0.55f
            val tv = Offset(c.x, c.y - rp - rt * 0.55f)
            drawCircle(pelle, rt, tv)
            drawArc(capelli, 180f, 180f, true, Offset(tv.x - rt, tv.y - rt), Size(rt * 2, rt * 1.5f))
            if (volto != null && volto[AvatarGen.BARBA] > 0)
                drawArc(coloreBarba(volto), 20f, 140f, true, Offset(tv.x - rt * 0.85f, tv.y - rt * 0.4f), Size(rt * 1.7f, rt * 1.35f))
            drawCircle(Inchiostro, rt * 0.13f, Offset(tv.x - rt * 0.35f, tv.y + rt * 0.05f))
            drawCircle(Inchiostro, rt * 0.13f, Offset(tv.x + rt * 0.35f, tv.y + rt * 0.05f))
            if (volto != null && volto[AvatarGen.FASCIA] > 0)
                drawRect(coloreFascia(volto), Offset(tv.x - rt, tv.y - rt * 0.45f), Size(rt * 2, rt * 0.28f))
            drawCircle(Inchiostro, rt, tv, style = Stroke(width = r * 0.1f))
            when (reazione) {
                // gol subito: mani nei capelli
                it.androcalcio.engine.ScenaTiro.Esito.GOL -> for (l in listOf(-1f, 1f)) {
                    val mano = Offset(tv.x + l * rt * 1.05f, tv.y - rt * 0.5f)
                    drawCircle(Color.White, r * 0.28f, mano); drawCircle(Inchiostro, r * 0.28f, mano, style = Stroke(width = r * 0.1f))
                }
                // parata: pugno al cielo, saltellando
                it.androcalcio.engine.ScenaTiro.Esito.PARATA -> {
                    val mano = Offset(c.x + rp * 0.9f, tv.y - rt * 2.2f - abs(sin(tiro!!.t * 7f)) * rt)
                    drawLine(col, Offset(c.x + rp * 0.6f, c.y - rp * 0.3f), mano, r * 0.35f, StrokeCap.Round)
                    drawCircle(Color.White, r * 0.32f, mano); drawCircle(Inchiostro, r * 0.32f, mano, style = Stroke(width = r * 0.1f))
                }
                else -> {}
            }
        }
        // Fuorigioco (rifatto il 26/12): la linea era sul giocatore piu' avanzato, non sul penultimo difensore. Ora vale per chi ha la palla davvero
        val attacca = sim?.possessore?.takeIf { it in 0..21 }?.let { it < 11 } ?: attaccoCasa
        val lineaFg = attacca?.let { c -> it.androcalcio.engine.Arbitri.linea((if (c) 11..21 else 0..10).mapNotNull { j -> posiz.getOrNull(j)?.x }, bx, c) }
        val oltre = if (attacca != null && lineaFg != null && sim?.fermo == null) (if (attacca) 0..10 else 11..21).mapNotNull { j -> posiz.getOrNull(j)?.x }
            .let { l -> it.androcalcio.engine.Assetto.inFuorigioco(l, lineaFg, attacca) }.map { it + (if (attacca) 0 else 11) } else emptyList()
        hf.coords().forEachIndexed { i, _ ->
            homeNums.firstOrNull { it.first == i + 1 }?.let { (pos, pl) ->
                val n = posiz.getOrNull(i) ?: return@let
                val c = p(n.x, n.y)
                pallino(pl, c, mH, if (pl.numero > 0) pl.numero else pos, true)
            }
        }
        af.coords().forEachIndexed { i, _ ->
            awayNums.firstOrNull { it.first == i + 1 }?.let { (pos, pl) ->
                val n = posiz.getOrNull(11 + i) ?: return@let
                val c = p(n.x, n.y)
                pallino(pl, c, mA, if (pl.numero > 0) pl.numero else pos, false)
            }
        }
        // Linea del fuorigioco: gialla quando attacchi tu, rossa quando attaccano loro. Chi e' oltre ha un anello rosso e la scritta
        if (lineaFg != null) {
            val lx = p(lineaFg, 0.5f).x
            val mia = mioCasa != null && attacca == mioCasa
            drawLine((if (mia) Color(0xFFFFE23D) else Color(0xFFFF3B6B)).copy(alpha = if (oltre.isEmpty()) 0.6f else 0.95f), Offset(lx, top), Offset(lx, bottom), if (oltre.isEmpty()) 2.5f else 4f,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 9f)))
            for (j in oltre) posiz.getOrNull(j)?.let { q ->
                val c = p(q.x, q.y)
                drawCircle(Color(0xFFFF2D2D), r * 1.5f, c, style = Stroke(width = r * 0.22f))
                val mm = textMeasurer.measure(if (Lingua.inglese) "OFFSIDE" else "FUORIGIOCO", TextStyle(color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black))
                val tl = Offset(c.x - mm.size.width / 2f, c.y + r * 1.6f)
                drawRoundRect(Color(0xFFD01020), Offset(tl.x - 5f, tl.y - 1f), Size(mm.size.width + 10f, mm.size.height + 2f), CornerRadius(5f))
                drawText(mm, topLeft = tl)
            }
        }

        // Bomboletta (08/12): linea bianca davanti alla barriera e segno sul punto del pallone; sparisce piano dopo il calcio
        sim?.schiuma()?.let { sc ->
            val al = it.androcalcio.engine.Barriera.alfaSchiuma(sim.schiumaDopo) * 0.9f
            if (al > 0f) {
                val bianco = Color.White.copy(alpha = al)
                val pp = p(sc.pallone.first, sc.pallone.second)
                drawArc(bianco, 200f, 140f, false, Offset(pp.x - r * 0.9f, pp.y - r * 0.9f), Size(r * 1.8f, r * 1.8f), style = Stroke(width = r * 0.18f))
                if (sc.fatta > 0f) {
                    val a = p(sc.a.first, sc.a.second); val b0 = p(sc.b.first, sc.b.second)
                    drawLine(bianco, a, Offset(a.x + (b0.x - a.x) * sc.fatta, a.y + (b0.y - a.y) * sc.fatta), r * 0.28f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
        }
        // Arbitro: maglia gialla, segue l'azione a debita distanza; al VAR va al monitor a bordo campo
        val alVar = sim?.fermo?.startsWith("VAR") == true
        if (alVar) {
            val mon = p(0.5f, 1.03f)
            drawRect(Color(0xFF222222), Offset(mon.x - r * 1.2f, mon.y - r * 0.9f), Size(r * 2.4f, r * 1.6f))
            drawRect(Color(0xFF7FD0FF), Offset(mon.x - r, mon.y - r * 0.75f), Size(r * 2f, r * 1.2f))
        }
        val marc = esultanza?.let { e -> posiz.getOrNull(idPerIndice.indexOf(e.marcatoreId)) }
        val arb = if (alVar) p(0.5f, 0.97f)
            else if (marc != null && esultanza?.tipo?.extra == it.androcalcio.engine.Esultanza.Extra.ARBITRO) p((marc.x + 0.04f).coerceAtMost(0.97f), marc.y)
            else p(arbitroPos.value.x, arbitroPos.value.y)
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(arb.x - r * 0.8f, arb.y + r * 0.85f), Size(r * 1.6f, r * 0.5f))
        drawRoundRect(Color(0xFFFFE23D), Offset(arb.x - r * 0.65f, arb.y - r * 0.15f), Size(r * 1.3f, r * 1.1f), CornerRadius(r * 0.4f))
        drawRoundRect(Inchiostro, Offset(arb.x - r * 0.65f, arb.y - r * 0.15f), Size(r * 1.3f, r * 1.1f), CornerRadius(r * 0.4f), style = Stroke(width = r * 0.16f))
        drawCircle(Color(0xFFF1C9A0), r * 0.48f, Offset(arb.x, arb.y - r * 0.55f))
        drawCircle(Inchiostro, r * 0.48f, Offset(arb.x, arb.y - r * 0.55f), style = Stroke(width = r * 0.14f))
        // Gesto dell'arbitro (07/12): braccio alzato, cartellino mostrato
        when (val g = sim?.gestoArbitro() ?: it.androcalcio.engine.Arbitri.Gesto.NESSUNO) {
            it.androcalcio.engine.Arbitri.Gesto.NESSUNO, it.androcalcio.engine.Arbitri.Gesto.VAR -> {}
            else -> {
                val mano = Offset(arb.x + r * 0.5f, arb.y - r * 1.9f)
                drawLine(Inchiostro, Offset(arb.x + r * 0.45f, arb.y - r * 0.05f), mano, r * 0.28f)
                drawLine(Color(0xFFFFE23D), Offset(arb.x + r * 0.45f, arb.y - r * 0.05f), mano, r * 0.16f)
                if (g == it.androcalcio.engine.Arbitri.Gesto.GIALLO || g == it.androcalcio.engine.Arbitri.Gesto.ROSSO) {
                    drawRect(if (g == it.androcalcio.engine.Arbitri.Gesto.GIALLO) Color(0xFFFFE600) else Color(0xFFE00000), Offset(mano.x - r * 0.3f, mano.y - r * 0.9f), Size(r * 0.6f, r * 0.85f))
                    drawRect(Inchiostro, Offset(mano.x - r * 0.3f, mano.y - r * 0.9f), Size(r * 0.6f, r * 0.85f), style = Stroke(width = r * 0.1f))
                }
            }
        }
        // Punizione (08/12): passi contati sopra l'arbitro, "!?" sopra il difensore che protesta
        sim?.scrittaArbitro()?.let { sa ->
            val mm = textMeasurer.measure(if (Lingua.inglese) Traduzioni.en(sa) else sa, TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black))
            val tl = Offset(arb.x - mm.size.width / 2f, arb.y - r * 2.4f - mm.size.height)
            drawRect(Color.Black.copy(alpha = 0.6f), Offset(tl.x - 4f, tl.y - 2f), Size(mm.size.width + 8f, mm.size.height + 4f))
            drawText(mm, topLeft = tl)
        }
        if (sim != null && sim.protestaChi >= 0 && sim.fermo == "PUNIZIONE" && it.androcalcio.engine.Barriera.protesta(sim.barrieraT)) posiz.getOrNull(sim.protestaChi)?.let { pr ->
            val q = p(pr.x, pr.y)
            val mm = textMeasurer.measure("!?", TextStyle(color = Inchiostro, fontSize = 12.sp, fontWeight = FontWeight.Black))
            val tl = Offset(q.x - mm.size.width / 2f, q.y - r * 2.2f - mm.size.height)
            drawRoundRect(Color.White, Offset(tl.x - 4f, tl.y - 2f), Size(mm.size.width + 8f, mm.size.height + 4f), CornerRadius(6f))
            drawText(mm, topLeft = tl)
        }
        // Guardalinee sulle linee laterali, in linea col penultimo difensore; bandierina alzata sul fuorigioco
        run {
            val band = if (sim?.fermo == "FUORIGIOCO") (if (bx >= 0.5f) 1 else 2) else 0
            listOf(Triple(it.androcalcio.engine.Arbitri.linea((11..21).map { posiz[it].x }, bx, true), 1.0f, band == 1),
                Triple(it.androcalcio.engine.Arbitri.linea((0..10).map { posiz[it].x }, bx, false), 0.0f, band == 2)).forEach { (lx, ly, su) ->
                val g = p(lx, ly)
                drawCircle(Color(0xFFFFE23D), r * 0.6f, g); drawCircle(Inchiostro, r * 0.6f, g, style = Stroke(width = r * 0.12f))
                val cima = Offset(g.x + r * 0.5f, g.y - r * (if (su) 2.4f else 1.0f))
                drawLine(Color(0xFFDDDDDD), Offset(g.x + r * 0.5f, g.y), cima, r * 0.12f)
                drawRect(Color(0xFFE53935), cima, Size(r * 0.7f, r * 0.45f))
            }
        }

        // Soccorsi (08/12): due medici con la barella arrivano dalla linea laterale, curano il giocatore e lo portano fuori
        sim?.soccorso?.let { so -> so.punto?.let { pu ->
            it.androcalcio.engine.Soccorsi.barella(pu.x, pu.y, so.caso, so.t)?.let { (bx0, by0, _) ->
                val cq = p(bx0, by0)
                drawRect(Color(0xFFF2F2F2), Offset(cq.x - r * 1.6f, cq.y - r * 0.45f), Size(r * 3.2f, r * 0.9f))
                drawRect(Inchiostro, Offset(cq.x - r * 1.6f, cq.y - r * 0.45f), Size(r * 3.2f, r * 0.9f), style = Stroke(width = r * 0.1f))
                if (so.caso == it.androcalcio.engine.Soccorsi.Caso.GRAVE && it.androcalcio.engine.Soccorsi.inBarella(pu.y, so.caso, so.t))
                    drawOval(so.maglia, Offset(cq.x - r * 1.2f, cq.y - r * 0.4f), Size(r * 2.4f, r * 0.8f))
                if (so.caso == it.androcalcio.engine.Soccorsi.Caso.GRAVE && so.t < it.androcalcio.engine.Soccorsi.tempi(pu.y).cure) {   // il giocatore a terra (nel grave non è più in formazione)
                    val cp = p(pu.x, pu.y)
                    drawOval(so.maglia, Offset(cp.x - r * 1.3f, cp.y - r * 0.5f), Size(r * 2.6f, r))
                }
            }
            it.androcalcio.engine.Soccorsi.medici(pu.x, pu.y, so.caso, so.t).forEach { (mx, my) ->   // medici: maglia bianca con la croce rossa
                val m0 = p(mx, my)
                drawCircle(Color.White, r * 0.75f, m0); drawCircle(Inchiostro, r * 0.75f, m0, style = Stroke(width = r * 0.12f))
                drawRect(Color(0xFFE53935), Offset(m0.x - r * 0.12f, m0.y - r * 0.4f), Size(r * 0.24f, r * 0.8f))
                drawRect(Color(0xFFE53935), Offset(m0.x - r * 0.4f, m0.y - r * 0.12f), Size(r * 0.8f, r * 0.24f))
            }
        } }
        // Oggetti e scritta dell'esultanza
        if (esultanza != null) {
            // Lavoro 107: oggetti dal gesto del marcatore (2ª fase), scritta nel finale
            val tE = esuT.floatValue
            if (marc != null && tE >= it.androcalcio.engine.Esultanza.FINE_CORSA)
                scenaEsultanza(esultanza.tipo, p(marc.x, marc.y) + Offset(0f, r), r * 3.4f, tE - it.androcalcio.engine.Esultanza.FINE_CORSA)
            if (tE >= it.androcalcio.engine.Esultanza.FINE_ARRIVO)
                scrittaEsultanza(esultanza.tipo.scritta, tE - it.androcalcio.engine.Esultanza.FINE_ARRIVO, esultanza.tipo.extra == it.androcalcio.engine.Esultanza.Extra.RETRO)
        }
        // Scritte: gioco fermo (fischio) e recupero palla
        val stileFischio = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
        (sim?.fermo ?: sim?.scrittaSoccorso())?.let { tf ->
            val mm = textMeasurer.measure(if (Lingua.inglese) Traduzioni.en(tf) else tf, stileFischio)
            val x0 = (w - mm.size.width) / 2f; val y0 = top + ph * 0.06f
            drawRect(Color.Black.copy(alpha = 0.65f), Offset(x0 - 8f, y0 - 4f), Size(mm.size.width + 16f, mm.size.height + 8f))
            drawText(mm, topLeft = Offset(x0, y0))
        }
        // Duello in 2D (lavoro B): nuvoletta di polvere e stelline al contatto, linea dello scontro
        sim?.duello?.let { du ->
            val pa = posiz.getOrNull(du.att); val pd = posiz.getOrNull(du.dif)
            if (pa != null && pd != null && du.t < du.tipo.durata) {
                val qa = p(pa.x, pa.y); val qd = p(pd.x, pd.y)
                val cc = Offset((qa.x + qd.x) / 2f, (qa.y + qd.y) / 2f)
                val k = (du.t / du.tipo.durata).coerceIn(0f, 1f)
                val forte = kotlin.math.sin(Math.PI.toFloat() * k)
                for (j in 0 until 6) {
                    val a = j * 1.047f + k * 2f
                    drawCircle(Color(0xFFD7C49E).copy(alpha = 0.55f * forte), r * (0.35f + 0.25f * forte),
                        Offset(cc.x + kotlin.math.cos(a) * r * (0.6f + 0.9f * k), cc.y + kotlin.math.sin(a) * r * (0.4f + 0.6f * k)))
                }
                if (du.risolto) for (j in 0 until 4) {
                    val a = j * 1.57f + du.t * 6f
                    drawCircle(Color(0xFFFFE23D).copy(alpha = forte), r * 0.18f,
                        Offset(cc.x + kotlin.math.cos(a) * r * 1.2f, cc.y - r * 1.1f + kotlin.math.sin(a) * r * 0.4f))
                }
            }
        }
        sim?.caduta?.let { c ->   // cerchio di caduta della palla alta, come in ISS
            val q = p(c.x, c.y)
            drawOval(Color(0xFFFF8A1E), Offset(q.x - r * 1.1f, q.y - r * 0.45f), Size(r * 2.2f, r * 0.9f), style = Stroke(width = r * 0.18f))
        }
        sim?.recupero?.let { (tr, dove) ->
            val mm = textMeasurer.measure(if (Lingua.inglese) Traduzioni.en(tr) else tr, stileFischio.copy(color = Color(0xFFFFE23D), fontSize = 11.sp))
            val q = p(dove.x, dove.y)
            drawText(mm, topLeft = Offset(q.x - mm.size.width / 2f, q.y - r * 3.2f))
        }

        // Pallone: gira mentre rotola; se è alto (pallonetto, lancio, tiro alto) si ingrandisce e l'ombra resta a terra
        val ball = if (tiro != null && tiro.t >= 0f) bTerra else bTerra + piede   // tiro: il pallone entra davvero in porta
        val q = quota.coerceIn(0f, 1f)
        val bc = Offset(ball.x, ball.y - q * r * 1.6f)
        val rb = r * 0.55f * (1f + 0.5f * q)
        if (attaccoCasa != null && inMoto) {
            val dir = if (attaccoCasa) 1f else -1f
            for (i in 0..4) {
                val dy = (i - 2) * r * 0.35f
                val lung = r * (2.4f + (i % 2) * 1.3f)
                drawLine(Color.White.copy(alpha = 0.75f), Offset(bc.x - dir * r * 0.9f, bc.y + dy),
                    Offset(bc.x - dir * (r * 0.9f + lung), bc.y + dy), 2.5f, StrokeCap.Round)
            }
        }
        val om = 1f - 0.3f * q
        drawOval(Color.Black.copy(alpha = 0.3f * (1f - 0.4f * q)), Offset(ball.x - r * 0.5f * om, ball.y + r * 0.45f), Size(r * om, r * 0.35f * om))
        with(it.androcalcio.ui.components.Pallone) {
            // rotazione proporzionale alla strada fatta: il pallone ruota mentre rotola e si ferma quando si ferma
            disegna(bc, rb, (bx * 30f + by * 8f), (by * 22f + bx * 6f), neve = neve > 0f || meteo == it.androcalcio.engine.Meteo.Tempo.NEVE, nero = Inchiostro)
        }

        // Meteo e prato sul campo
        when (meteo) {
            Meteo.Tempo.PIOGGIA -> for (k in 0 until 70) {
                val x = ((k * 97) % 100) / 100f * w
                val y = top + ((((k * 53) % 100) / 100f + fase) % 1f) * ph
                drawLine(Color(0xFFBFD8FF).copy(alpha = 0.5f), Offset(x, y), Offset(x - r * 0.3f, y + r * 0.9f), 2f)
            }
            Meteo.Tempo.NEVE -> for (k in 0 until 60) {
                val x = ((k * 97) % 100) / 100f * w + sin(fase * 2 * PI + k).toFloat() * r * 0.6f
                val y = top + ((((k * 53) % 100) / 100f + fase) % 1f) * ph
                drawCircle(Color.White.copy(alpha = 0.85f), 2.5f + (k % 3), Offset(x, y))
            }
            Meteo.Tempo.NEBBIA -> drawRect(Color.White.copy(alpha = 0.22f), Offset(0f, top), Size(w, ph))
            Meteo.Tempo.VENTO -> for (k in 0 until 14) {
                val y = top + ((k * 71) % 100) / 100f * ph
                val x = ((((k * 37) % 100) / 100f + fase) % 1f) * w
                drawLine(Color.White.copy(alpha = 0.35f), Offset(x, y), Offset(x + r * 2.5f, y), 2f, StrokeCap.Round)
            }
            Meteo.Tempo.CALDO -> drawRect(Color(0xFFFF8A00).copy(alpha = 0.10f), Offset(0f, top), Size(w, ph))
            else -> {}
        }
        if (prato == Meteo.Campo.PESANTE || prato == Meteo.Campo.PESSIMO) {
            drawRect(Color(0xFF5A3B1E).copy(alpha = if (prato == Meteo.Campo.PESSIMO) 0.18f else 0.10f), Offset(0f, top), Size(w, ph))
        }
    }
}

/** Chiazze di terra nelle zone più calpestate, neve a terra e pozzanghere: posti fissi, crescono con la partita. */
private fun DrawScope.pratoRovinato(top: Float, ph: Float, usura: Float, pozze: Int, neve: Float) {
    val w = size.width
    fun p(fx: Float, fy: Float) = Offset(fx * w, top + fy * ph)
    fun ovale(c: Offset, rx: Float, ry: Float, col: Color) = drawOval(col, Offset(c.x - rx, c.y - ry), Size(rx * 2, ry * 2))
    if (neve > 0f) {
        drawRect(Color.White.copy(alpha = 0.35f * neve), Offset(0f, top), Size(w, ph))
        for (k in 0 until (40 * neve).toInt()) ovale(p(((k * 61 + 13) % 97) / 97f, ((k * 37 + 5) % 89) / 89f),
            w * 0.022f, ph * 0.016f, Color.White.copy(alpha = 0.45f))
    }
    if (usura > 0.05f) {
        val quante = (3 + usura * 8).toInt().coerceAtMost(it.androcalcio.ui.components.ZONE_USURA.size)
        it.androcalcio.ui.components.ZONE_USURA.take(quante).forEachIndexed { i, (x, y) ->
            val terra = Color(0xFF6B4A22).copy(alpha = 0.20f + 0.40f * usura)
            ovale(p(x, y), w * (0.018f + 0.030f * usura), ph * (0.025f + 0.045f * usura), terra)
            ovale(p(x + 0.022f, y + if (i % 2 == 0) 0.03f else -0.03f), w * 0.012f, ph * 0.016f, terra)
        }
    }
    it.androcalcio.ui.components.POSTI_POZZE.take(pozze.coerceIn(0, it.androcalcio.ui.components.POSTI_POZZE.size)).forEachIndexed { i, (x, y) ->
        val rx = w * (0.028f + 0.006f * (i % 3)); val ry = ph * (0.022f + 0.004f * (i % 2))
        val c = p(x, y)
        ovale(c, rx * 1.15f, ry * 1.2f, Color(0xFF4A3A22).copy(alpha = 0.45f))
        ovale(c, rx, ry, Color(0xFF7FA6C9).copy(alpha = 0.70f))
        ovale(Offset(c.x - rx * 0.3f, c.y - ry * 0.3f), rx * 0.35f, ry * 0.22f, Color.White.copy(alpha = 0.65f))
    }
}

/** Partita di sera: velo blu notte, quattro torri faro negli angoli e il loro alone sul campo. */
private fun DrawScope.luciSera() {
    val w = size.width; val h = size.height
    drawRect(Color(0xFF06102B).copy(alpha = 0.34f), Offset.Zero, size)
    for (angolo in listOf(Offset(w * 0.04f, h * 0.05f), Offset(w * 0.96f, h * 0.05f),
        Offset(w * 0.04f, h * 0.95f), Offset(w * 0.96f, h * 0.95f))) {
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF4C2).copy(alpha = 0.38f), Color.Transparent), angolo, w * 0.34f), w * 0.34f, angolo)
        val l = w * 0.012f
        drawRect(Color(0xFF2B2F3A), Offset(angolo.x - l * 2f, angolo.y - l * 1.2f), Size(l * 4f, l * 2.4f))
        for (i in 0..2) for (j in 0..1) drawCircle(Color(0xFFFFFBE6), l * 0.45f,
            Offset(angolo.x + (i - 1) * l * 1.2f, angolo.y + (j - 0.5f) * l * 1.1f))
    }
}

/** Tribuna con il pubblico disegnato a retino: puntini nei colori delle due squadre e bianchi. */
private fun DrawScope.tribuna(y: Float, alt: Float, c1: Color, c2: Color,
                              tifo: it.androcalcio.ui.components.TifoVista? = null, alta: Boolean = true) {
    val ora = System.nanoTime()
    val fase = (ora / 90_000_000L).toInt()
    drawRect(Color(0xFF1B1F3A), Offset(0f, y), Size(size.width, alt))
    val passo = size.width / 70f
    var riga = 0
    var yy = y + passo / 2
    while (yy < y + alt) {
        var x = passo / 2 + (riga % 2) * passo / 2
        var k = riga * 7
        while (x < size.width) {
            if (tifo == null) {
                val c = when ((k * 31 + riga * 17) % 5) { 0, 1 -> c1; 2 -> c2; 3 -> Color.White; else -> Color(0xFF8A93C9) }
                drawCircle(c.copy(alpha = 0.75f), passo * 0.32f, Offset(x, yy))
            } else {
                // Pubblico vivo: in alto a destra il settore ospiti; salti, braccia, luce e posti vuoti
                val hh = k * 31 + riga * 17
                val osp = alta && x / size.width > it.androcalcio.ui.components.TifoVista.OSPITI_DA_2D
                val posto = if (alta) x / size.width else 1f - x / size.width
                if (tifo.vuoto(osp, hh)) drawCircle(Color(0xFF2A2F52), passo * 0.26f, Offset(x, yy))
                else {
                    val su = tifo.salto(osp, posto, hh, ora) * passo * 0.7f
                    val c = if (tifo.flash(osp, hh, fase, ora)) Color.White
                        else tifo.colore(osp, hh, listOf(Color.White, Color(0xFF8A93C9))).conLuce2D(tifo.luce(osp, ora))
                    drawCircle(c.copy(alpha = 0.85f), passo * 0.32f, Offset(x, yy - su))
                    if (tifo.braccia(osp, posto, ora)) {
                        drawLine(c, Offset(x - passo * 0.25f, yy - su - passo * 0.1f), Offset(x - passo * 0.38f, yy - su - passo * 0.55f), passo * 0.12f)
                        drawLine(c, Offset(x + passo * 0.25f, yy - su - passo * 0.1f), Offset(x + passo * 0.38f, yy - su - passo * 0.55f), passo * 0.12f)
                    }
                }
            }
            x += passo; k++
        }
        yy += passo * 0.9f; riga++
    }
    drawLine(Inchiostro, Offset(0f, if (y == 0f) alt else y), Offset(size.width, if (y == 0f) alt else y), 3f)
}

/**
 * Momento chiave a tutto schermo, come in un fumetto sportivo: linee di concentrazione, banda nei colori
 * della squadra, volto del protagonista e titolo con il contorno. Si chiude da solo o con un tocco.
 */
@Composable
fun MomentoChiave(scena: it.androcalcio.engine.Scene.Scena, testo: String, squadra: Team, giocatore: Player?, onFine: () -> Unit) {
    val titolo = scena.titolo
    val scenaVar = scena.scenaVar
    val anim = remember(titolo, testo) { Animatable(0f) }
    LaunchedEffect(titolo, testo) { anim.animateTo(1f, tween(350, easing = FastOutSlowInEasing)) }
    LaunchedEffect(titolo, testo) { delay(scena.durataMs.toLong()); onFine() }
    // Il cartellino sventola: oscilla da una parte all'altra
    val sventola by androidx.compose.animation.core.rememberInfiniteTransition().animateFloat(
        initialValue = -14f, targetValue = 14f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(tween(260), androidx.compose.animation.core.RepeatMode.Reverse)
    )
    // Il cambio di tempo non è di nessuna squadra: colori del cielo
    val delMeteo = scena.tipo == it.androcalcio.engine.Scene.Tipo.METEO
    val c1 = if (scenaVar) Color(0xFF0B3D91) else if (delMeteo) Color(0xFF1E3A5F) else Color(squadra.colorPrimary)
    val c2 = if (scenaVar) Color(0xFF00E5FF) else if (delMeteo) Color(0xFF9FD8FF) else Color(squadra.colorSecondary)
    val mappa = LocalAvatarModificati.current

    Box(Modifier.fillMaxSize().background(Color.White).clickable { onFine() }) {
        Canvas(Modifier.fillMaxSize()) {
            val ctr = Offset(size.width / 2, size.height * 0.40f)
            val raggio = hypot(size.width, size.height)
            val rnd = java.util.Random(testo.hashCode().toLong())
            val n = 96
            for (i in 0 until n) {
                val a = i * (2 * PI / n) + rnd.nextDouble() * 0.03
                val dentro = raggio * (0.20f + rnd.nextFloat() * 0.12f)
                drawLine(Inchiostro, Offset(ctr.x + (cos(a) * dentro).toFloat(), ctr.y + (sin(a) * dentro).toFloat()),
                    Offset(ctr.x + (cos(a) * raggio).toFloat(), ctr.y + (sin(a) * raggio).toFloat()), 2f + rnd.nextFloat() * 6f)
            }
            rotate(-12f, ctr) {
                val y0 = ctr.y + size.height * 0.12f
                drawRect(Inchiostro, Offset(-size.width, y0 - 6f), Size(size.width * 3, size.height * 0.17f + 12f))
                drawRect(c1, Offset(-size.width, y0), Size(size.width * 3, size.height * 0.12f))
                drawRect(c2, Offset(-size.width, y0 + size.height * 0.12f), Size(size.width * 3, size.height * 0.05f))
            }
        }
        Column(
            Modifier.align(Alignment.Center).padding(16.dp).graphicsLayer {
                val k = 0.6f + 0.4f * anim.value
                scaleX = k; scaleY = k; alpha = anim.value
            },
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (scenaVar) {
                Box(Modifier.background(Inchiostro).border(4.dp, Color(0xFF00E5FF)).padding(horizontal = 28.dp, vertical = 18.dp)) {
                    Text("VAR", color = Color(0xFF00E5FF), fontFamily = PcTitle, fontSize = 56.sp)
                }
            } else if (scena.tipo == it.androcalcio.engine.Scene.Tipo.RECUPERO) {
                // Cartello luminoso del quarto uomo
                Box(Modifier.background(Inchiostro).border(5.dp, Color.White).padding(horizontal = 30.dp, vertical = 14.dp)) {
                    Text("+${scena.minutiRecupero}", color = Color(0xFFFFE23D), fontFamily = PcTitle, fontSize = 72.sp)
                }
            } else if (delMeteo) {
                Box(Modifier.background(Color.White, androidx.compose.foundation.shape.CircleShape)
                    .border(5.dp, Inchiostro, androidx.compose.foundation.shape.CircleShape).size(150.dp), contentAlignment = Alignment.Center) {
                    Text(scena.icona, fontSize = 76.sp, color = Inchiostro)
                }
            } else {
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (giocatore != null) AvatarSpec(AvatarGen.specDi(giocatore.name, mappa), 150.dp,
                        Modifier.background(Color.White, androidx.compose.foundation.shape.CircleShape), maglia = c1 to c2)
                    if (scena.cartellino > 0) Box(
                        Modifier.graphicsLayer { rotationZ = sventola }
                            .size(width = 64.dp, height = 90.dp)
                            .background(if (scena.cartellino == 2) Color(0xFFE53935) else Color(0xFFFFD600), androidx.compose.foundation.shape.RoundedCornerShape(5.dp))
                            .border(4.dp, Inchiostro, androidx.compose.foundation.shape.RoundedCornerShape(5.dp))
                    )
                }
            }
            val onomatopea = scena.onomatopea
            Box(Modifier.graphicsLayer { rotationZ = 8f }) {
                val os = TextStyle(fontFamily = PcTitle, fontSize = 30.sp)
                Text(onomatopea, style = os.copy(color = Inchiostro, drawStyle = Stroke(width = 9f)))
                Text(onomatopea, style = os.copy(color = c2))
            }
            Box(Modifier.graphicsLayer { rotationZ = -6f }) {
                val base = TextStyle(fontFamily = PcTitle, fontSize = 48.sp, textAlign = TextAlign.Center)
                Text(titolo, style = base.copy(color = Inchiostro, drawStyle = Stroke(width = 14f)))
                Text(titolo, style = base.copy(color = Color(0xFFFFE23D)))
            }
            Text(
                testo, Modifier.background(Color.White).border(3.dp, Inchiostro).padding(horizontal = 12.dp, vertical = 8.dp),
                color = Inchiostro, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center
            )
        }
    }
}
/**
 * Pallone con fisica semplice: sta ai piedi di un giocatore (che lo porta correndo), oppure viaggia da un
 * compagno all'altro a velocità costante verso la posizione ATTUALE del ricevente, oppure è libero dopo un tiro.
 * Le posizioni sono quelle disegnate dei 22 giocatori (0..10 casa, 11..21 ospiti; 0 e 11 portieri).
 * I comandi `passa`, `porta` e `tira` sono sospesi finché il gesto non è finito.
 */
/** Lavoro 100: corsetta di rientro al calcio d'inizio (circa 8 m/s a ×1, come 0,095 = 10 m/s). */
private const val RIENTRO = 0.075f
/** Lavoro 101: gioco fermo per l'intervallo; i giocatori camminano verso il tunnel. */
const val INTERVALLO = "INTERVALLO"
/** Imbocco del tunnel: oltre la linea laterale vicina alla telecamera. */
private const val TUNNEL_Y = -0.06f

class PallonePista {
    var x by androidx.compose.runtime.mutableFloatStateOf(0.5f)
    var y by androidx.compose.runtime.mutableFloatStateOf(0.5f)
    var z by androidx.compose.runtime.mutableFloatStateOf(0f)
    var possessore = -1
        private set
    private var pos: List<Offset> = emptyList()
    private var volo = false
    /** Fisica (lavoro 4): effetto laterale della palla alta (0 = dritta) e deriva disegnata rispetto alla linea. */
    private var curva = 0f
    /** Cross per il colpo al volo: la palla arriva a questa quota senza rimbalzare (0 = normale). */
    private var zFine = 0f
    /** Tiro che parte dall'aria (testa, rovesciata, al volo): quota iniziale. */
    private var zInizio = 0f
    /** Punto dove cadrà la palla alta (cerchio arancione di ISS); null se la palla è bassa o ferma. */
    val caduta: Offset? get() = when {
        !volo || picco <= 0.3f -> null
        vero -> if (tv < tCaduta) puntoCaduta else null
        // Fisica (pezzo 2): sul passaggio alto il cerchio è dove la palla tocca terra la prima volta, poi rimbalza
        ricevente >= 0 && zFine <= 0f -> if (tVolo >= it.androcalcio.engine.PallaFisica.caduta(terreno, spinta)) null else {
            val k = it.androcalcio.engine.PallaFisica.caduta(terreno, spinta)
            Offset(partenza.x + (mira.x - partenza.x) * k, partenza.y + (mira.y - partenza.y) * k)
        }
        else -> mira
    }
    /** Fisica (motore, pezzo 2, 08/12): prato e tempo decidono attrito e rimbalzi. Lo imposta rememberPalla. */
    var terreno = it.androcalcio.engine.PallaFisica.NORMALE
    /** Effetto (fisica, passo 3): giro o foglia morta del colpo in corso, e lunghezza del tragitto. */
    private var effetto = it.androcalcio.engine.Effetto.NESSUNO
    private var lungEffetto = 0.1f
    /** Effetto del colpo in corso (per la scritta in campo). */
    val effettoInCorso: it.androcalcio.engine.Effetto.Colpo get() = effetto
    /** Vento (fisica, passo 2): nella scena, casa attacca a destra. Lo imposta rememberPalla. */
    var vento = it.androcalcio.engine.Vento.CALMO
    /** Spinta del vento sul passaggio alto in corso (>0 vola più lungo). */
    private var spinta = 0f
    /** Frazione del tragitto già fatta dalla palla in volo (0..1). */
    private var tVolo = 0f
    var dx by androidx.compose.runtime.mutableFloatStateOf(0f); private set
    var dy by androidx.compose.runtime.mutableFloatStateOf(0f); private set
    private var ricevente = -1
    private var mira = Offset.Zero
    /** Comportamenti (pezzo 1, 08/12): punto da cui è partito l'ultimo passaggio. */
    private var partenza = Offset.Zero
    /** Comportamenti (pezzo 1): cosa fa la palla adesso, per smarcamenti, pressing e linea del fuorigioco. */
    fun azione(minuto: Int, ciclo: Int): it.androcalcio.engine.Comportamenti.Azione {
        val ric = if (volo) ricevente else -1
        val dir = if (ric in 0..10) 1f else -1f
        return it.androcalcio.engine.Comportamenti.Azione(
            possessore = possessore, ricevente = ric, miraX = if (ric >= 0) mira.x else -1f,
            passaggioIndietro = ric >= 0 && dir * (mira.x - partenza.x) < -0.02f,
            pallaLibera = possessore < 0 && ric < 0 && scenaTiro == null && fermo == null,
            minuto = minuto, ciclo = ciclo)
    }
    // ---- Palla libera (engine/PallaVera, 23/12): peso, aria, giro, attrito e rimbalzi. A ×20 resta il tragitto semplice ----
    private val vera = PallaVera()
    /** Il volo in corso segue la palla vera. */
    private var vero = false
    /** La palla corre da sola: in rete, oltre la linea o respinta dal portiere. */
    private var libera = false
    /** Secondi dal calcio e secondi previsti fino all'arrivo. */
    private var tv = 0f; private var tau = 1f
    private var puntoCaduta: Offset? = null; private var tCaduta = 0f
    private var ricalcolo = 0f
    /** Stacco fra dov'era la palla e dove la tiene chi l'ha appena presa: sfuma in un attimo, niente scatti. */
    private var stX = 0f; private var stY = 0f; private var stZ = 0f; private var stT = 9f; private var stTempo = 0.1f
    private fun mx(fx: Float) = fx * PallaVera.L
    private fun my(fy: Float) = fy * PallaVera.W
    private fun punto(p: Pair<Float, Float>) = Offset(p.first / PallaVera.L, p.second / PallaVera.W)
    private fun metri(a: Offset, b: Offset) = hypot(mx(a.x - b.x), my(a.y - b.y))
    private fun mostraVera() { x = vera.x / PallaVera.L; y = vera.y / PallaVera.W; z = ((vera.z - PallaVera.RAGGIO) / 6f).coerceIn(0f, 1f) }
    private fun preparaVera(z0: Float) {
        vera.x = mx(x); vera.y = my(y); vera.z = maxOf(z0 * 6f, PallaVera.RAGGIO); vera.vx = 0f; vera.vy = 0f; vera.vz = 0f
        vera.wx = 0f; vera.wy = 0f; vera.wz = 0f; vero = true; tv = 0f; ricalcolo = 0f; condPrima = -1; puntoCaduta = null; tCaduta = 0f
    }
    /** Dove tocca terra la prima volta (cerchio di caduta). */
    private fun segnaCaduta() {
        if (picco <= 0.3f) return
        val b = PallaVera(); b.copia(vera); var t = 0f
        while (t < 4f && b.rimbalzi == 0 && !(t > 0.1f && b.aTerra)) { b.avanza(1f / 60f, terreno, vento); t += 1f / 60f }
        puntoCaduta = Offset(b.x / PallaVera.L, b.y / PallaVera.W); tCaduta = t
    }

    /** L'ultimo gol è arrivato su rigore (per gli effetti speciali). */
    var golSuRigore = false
    /** Il tiro in corso (calcio, tuffo, rete); resta per 2,4 secondi. */
    var scenaTiro by androidx.compose.runtime.mutableStateOf<it.androcalcio.engine.ScenaTiro.Tiro?>(null)
        private set
    /** Replay (lavoro A): palla ferma sul punto di partenza dell'azione. */
    fun posa(p: Offset) { libera = false; x = p.x; y = p.y; z = 0f; dx = 0f; dy = 0f }
    /** Le posizioni dei 22 giocatori sono arrivate: si può passare la palla. */
    val pronta: Boolean get() = pos.size >= 22
    /** Replay registrato: rimette la palla e le scritte com'erano in quel fotogramma (nessuna fisica). */
    fun ripristina(px: Float, py: Float, pz: Float, tiro: it.androcalcio.engine.ScenaTiro.Tiro?, testoFermo: String?, difensori: List<it.androcalcio.engine.Difesa.Reazione> = emptyList()) {
        libera = false; reazioni = difensori; x = px; y = py; z = pz; dx = 0f; dy = 0f; scenaTiro = tiro; fermo = testoFermo
    }
    // ---- Continuità dei gesti (24/12, foto di Marco): si prepara il gesto PRIMA del tocco ----
    /** Id dei 22 giocatori in campo (li mette MangaPitch). */
    var ids: LongArray = LongArray(22)
    /** Secondi del tiro prima del tocco: gamba caricata nel gioco aperto, rincorsa sui calci piazzati. */
    private val CARICA = 0.30f; private val RINCORSA = 1.15f
    private var attesaTiro: kotlinx.coroutines.CompletableDeferred<Unit>? = null
    /** Chi concluderà l'azione e dove: ci va per tempo, così è lui a ricevere l'ultimo passaggio. */
    private var atteso = -1; private var attesoDove = Offset(0.5f, 0.5f)
    fun aspetta(id: Long, dove: Offset) { atteso = if (id == 0L) -1 else ids.indexOf(id).takeIf { i -> i % 11 != 0 } ?: -1; attesoDove = dove }
    fun nessunAtteso() { atteso = -1 }
    /** Gesto al volo che chiuderà il cross in corso. */
    var gestoAlVolo: it.androcalcio.engine.Animazioni.Gesto? = null
    /** (chi, gesto, secondi che mancano al tocco) mentre arriva il cross; null = niente. */
    val colpoInArrivo: Triple<Int, it.androcalcio.engine.Animazioni.Gesto, Float>? get() {
        val g = gestoAlVolo ?: return null
        return if (volo && vero && zFine > 0f && ricevente >= 0) Triple(ricevente, g, (tau - tv).coerceAtLeast(0f)).takeIf { it.third < 1.3f } else null
    }
    /** Passaggio che sta per partire: chi, avanzamento del gesto (contatto a 0,43) e direzione. */
    var caricaChi = -1; private set
    var caricaVerso = 0f; private set
    private var caricaT = 0f; private var attesaPassa: kotlinx.coroutines.CompletableDeferred<Unit>? = null
    val caricaK: Float get() = (0.4286f - (CARICA_PASSA - caricaT).coerceAtLeast(0f) / 0.7f).coerceIn(0f, 0.4286f)
    /** Chi batte alla ripresa del gioco (-1 = nessuno): va sul pallone mentre il gioco è fermo. */
    private var battitore = -1; private var distBatte = 0.42f
    fun batte(i: Int) = i == battitore && fermo != null
    private fun scegliBattitore(casa: Boolean, dove: Offset): Int =
        (if (casa) 1..10 else 12..21).filter { i -> i < pos.size && ids.getOrElse(i) { 0L }.let { id -> id == 0L || (id != aTerraId && id != soccorso?.id) } }.minByOrNull { i -> metri(pos[i], dove) } ?: -1
    /** Il portiere ha la palla fra le mani (parata trattenuta, uscita): indice, o null. */
    private var inMano = false
    val tienePalla: Int? get() {
        val s = scenaTiro
        if (s != null && s.esito == it.androcalcio.engine.ScenaTiro.Esito.PARATA && s.t >= s.volo && !volo && possessore < 0 && ricevente < 0 && it.androcalcio.engine.Portieri.trattiene(s)) return if (s.casa) 11 else 0
        if (inMano && possessore >= 0 && possessore % 11 == 0 && !volo && (rinvioChi < 0 || rinvioT < LASCIA)) return possessore
        return null
    }
    /** Dove sta il tiratore: rincorsa verso il pallone, piede d'appoggio accanto alla palla al momento del tocco. */
    fun rincorsa(t: it.androcalcio.engine.ScenaTiro.Tiro): Offset {
        val ux = mx(t.aX - t.daX); val uy = my(t.aY - t.daY); val l = hypot(ux, uy).coerceAtLeast(0.1f)
        val d = if (t.gestoTipo != null) 0f else 0.40f + (if (t.t < 0f) -t.t * (if (piazzato != null) 3.4f else 1.2f) else 0f)
        return Offset(t.daX - ux / l * d / PallaVera.L, t.daY - uy / l * d / PallaVera.W)
    }
    private var vel = 1f
    private var picco = 0f
    private var dist0 = 1f
    private var portando = false
    private var raggio = 0.05f
    private var scadenza = 0f
    private var tempo = 0f
    private var fine: kotlinx.coroutines.CompletableDeferred<Unit>? = null

    // ---- Realismo (lavoro 18) ----
    /** Nei minuti senza episodio un avversario vicino può rubare palla (contrasto) o intercettare il passaggio. */
    var contrasti = false
    /** La squadra ha appena perso palla: l'azione in corso si interrompe. */
    var persa = false
    /** Scritta breve sul campo dopo un recupero ("CONTRASTO", "INTERCETTO") e dove. */
    var recupero: Pair<String, Offset>? = null; private set
    private var recuperoT = 0f
    /** Gioco fermo (fischio): testo da mostrare; i giocatori camminano e la palla resta ferma. */
    var fermo: String? = null; private set
    private var fermoT = 0f; private var fermoDurata = 0f
    /** Colpo leggero: id del giocatore e secondi passati (0-3 a terra, 3-9 zoppica). */
    var aTerraId = 0L; private set
    var aTerraT = 0f; private set
    /** Soccorsi (motore, pezzo 4, 08/12): giocatore curato in campo, barella e medici, poi fuori (ed eventuale rientro). */
    class Soccorso(val id: Long, var punto: Offset?, val caso: it.androcalcio.engine.Soccorsi.Caso, val maglia: Color) { var t = 0f; var trovato = false }
    var soccorso: Soccorso? = null; private set
    private val caso = java.util.Random()

    /** Lavoro 100: posti per il calcio d'inizio (li mette MangaPitch dalla formazione), quando batte casa o ospiti. */
    var schieramentoCasa: List<Offset>? = null
    var schieramentoOspiti: List<Offset>? = null
    /** Chi batte il prossimo calcio d'inizio (dopo il gol: chi ha subito). */
    var batteCasa = true
    private fun schieramento(casa: Boolean) = if (casa) schieramentoCasa else schieramentoOspiti
    /** Secondi che servono a tutti per arrivare al posto del calcio d'inizio correndo a [vel]. */
    fun tempoRientro(casa: Boolean, vel: Float): Float {
        val s = schieramento(casa) ?: return 0f
        return pos.indices.maxOfOrNull { i -> s.getOrNull(i)?.let { distanza(pos[i], it) } ?: 0f }?.div(vel) ?: 0f
    }

    /** Lavoro 101: inizio intervallo. Palla al centro, gioco fermo finché non comincia il secondo tempo. */
    fun intervallo() {
        nuovo()
        volo = false; portando = false; ricevente = -1; possessore = -1; z = 0f; dx = 0f; dy = 0f
        x = 0.5f; y = 0.5f
        fermo = INTERVALLO; fermoT = 0f; fermoDurata = Float.MAX_VALUE
    }
    /** Lavoro 101: secondo tempo. Escono dal tunnel, si schierano e batte la squadra ospite. */
    fun secondoTempo() {
        nuovo()
        x = 0.5f; y = 0.5f; batteCasa = false
        fermo = it.androcalcio.engine.CalcioInizio.TESTO; fermoT = 0f
        fermoDurata = (tempoRientro(false, RIENTRO) * 1.15f + 1f).coerceIn(3f, 12f)
    }

    /** Fischio: la palla si ferma nel punto [dove] (null = dov'è) per [durata] secondi. */
    suspend fun ferma(testo: String, dove: Offset?, durata: Float, batte: Boolean? = null, chiBatte: Int = -1, distanza: Float = 0.42f) {
        val att = nuovo()
        volo = false; portando = false; ricevente = -1; possessore = -1; z = 0f; dx = 0f; dy = 0f
        if (dove != null) { x = dove.x; y = dove.y }
        fermo = testo; fermoT = 0f; fermoDurata = durata; distBatte = distanza
        battitore = if (chiBatte >= 0) chiBatte else if (batte != null) scegliBattitore(batte, Offset(x, y)) else -1
        att.await()
    }
    fun colpo(id: Long) { aTerraId = id; aTerraT = 0f; aTerraFine = 9f }
    /** Infortunio grave o che sembra grave: [dove] null = dove si trova il giocatore [id] (lo mette MangaPitch). */
    fun soccorri(id: Long, dove: Offset?, caso: it.androcalcio.engine.Soccorsi.Caso, maglia: Color) { soccorso = Soccorso(id, dove, caso, maglia) }
    /** Il giocatore [id] è disteso: colpo leggero (3 secondi) o soccorso in corso. */
    fun disteso(id: Long): Boolean = id != 0L && ((aTerraId == id && aTerraT < 3f) ||
        soccorso?.let { so -> so.id == id && it.androcalcio.engine.Soccorsi.disteso(so.punto?.y ?: 0.5f, so.caso, so.t) } == true)
    /** Scritta del rientro dopo i soccorsi (null = niente). */
    fun scrittaSoccorso(): String? = soccorso?.let { so -> it.androcalcio.engine.Soccorsi.scritta(so.punto?.y ?: 0.5f, so.caso, so.t) }

    private fun nuovo(): kotlinx.coroutines.CompletableDeferred<Unit> {
        // 09/12: il comando interrotto finisce normalmente (prima veniva annullato: l'azione in corso moriva a metà,
        // restava "in azione" per sempre e i giocatori stavano fermi mentre il tempo scorreva)
        fine?.complete(Unit); libera = false; caricaChi = -1; battitore = -1
        attesaTiro?.let { a -> attesaTiro = null; a.complete(Unit) }; attesaPassa?.let { a -> attesaPassa = null; a.complete(Unit) }
        return kotlinx.coroutines.CompletableDeferred<Unit>().also { fine = it }
    }
    private fun chiudi() { fine?.complete(Unit); fine = null }
    private fun distanza(a: Offset, b: Offset) = hypot(a.x - b.x, (a.y - b.y) * 0.55f)

    /** Se il giocatore `i` deve andare in un punto preciso (chi porta palla, chi sta per ricevere). */
    // ---- Duelli visibili (lavoro B, Marco 07/12) ----
    /** Caratteristiche dei 22 per i duelli (stesso indice delle posizioni), date da MangaPitch. */
    var atleti: Array<it.androcalcio.engine.Duelli.Atleta?> = arrayOfNulls(22)
    /** Pressing delle due squadre (-1 basso .. +1 alto), dalla tattica. */
    var pressingCasa = 0f; var pressingOspiti = 0f
    class Duello(val att: Int, val dif: Int, val tipo: it.androcalcio.engine.Duelli.Tipo, val esito: it.androcalcio.engine.Duelli.Esito, val lato: Float) {
        var t = 0f; var risolto = false
    }
    /** Il duello in corso: chi attacca, chi difende, che contrasto e come finirà (deciso dalle caratteristiche). */
    var duello by androidx.compose.runtime.mutableStateOf<Duello?>(null); private set
    /** Difensore saltato dal dribbling: rallenta (a terra se era in scivolata). */
    var saltato = -1; private set
    var saltatoT = 0f; private set
    var saltatoATerra = false; private set
    /** Fisica, passo 4: arbitro della partita (verdetto sui falli di scena). Lo imposta rememberPalla. */
    var arbitro = it.androcalcio.engine.Disciplina.Arbitro("Arbitro", 2, 2)
    /** Urto: chi subisce il contrasto viene spinto via per 0,45 s (velocità aggiunta a quella della corsa). */
    var spintaIdx = -1; private set
    var spintaT = 0f; private set
    var spintaVx = 0f; private set
    var spintaVy = 0f; private set
    /** Caduta per un fallo: indice del giocatore e durata; MangaPitch la traduce nell'id del giocatore (aTerraId). */
    private var cadutaIdx = -1
    private var cadutaDur = 0f
    var aTerraFine = 9f; private set
    fun cadutaRichiesta(): Pair<Int, Float>? = if (cadutaIdx >= 0) (cadutaIdx to cadutaDur).also { cadutaIdx = -1 } else null
    /** Il giocatore [id] va a terra per [dur] secondi, poi si rialza senza zoppicare. */
    fun cade(id: Long, dur: Float) { aTerraId = id; aTerraT = 0f; aTerraFine = dur }
    /** Il giocatore [i] cade: barcolla (inciampo) o va a terra. */
    fun cadeIdx(i: Int, c: it.androcalcio.engine.Contrasto.Caduta) {
        when (c) {
            it.androcalcio.engine.Contrasto.Caduta.NESSUNA -> {}
            it.androcalcio.engine.Contrasto.Caduta.BARCOLLA -> { inciampa = i; inciampaT = 0f }
            else -> { cadutaIdx = i; cadutaDur = c.durata }
        }
    }
    /** Cade il giocatore di campo della squadra [casa] più vicino a [dove] ([salta] = 1 per scegliere il secondo più vicino). */
    fun cadeVicino(casa: Boolean, dove: Offset, c: it.androcalcio.engine.Contrasto.Caduta, salta: Int = 0) {
        val r = if (casa) 1..10 else 12..21
        val i = r.filter { it < pos.size }.sortedBy { distanza(pos[it], dove) }.let { l -> l.getOrNull(salta) ?: l.firstOrNull() } ?: return
        cadeIdx(i, c)
    }
    /** Fischio non da copione (fallo di scena): il gioco si ferma lì, la palla resta a chi ha subito il fallo. */
    private fun fischia(testo: String, dove: Offset, durata: Float, chi: Int) {
        volo = false; portando = false; ricevente = -1; z = 0f; dx = 0f; dy = 0f; persaAlArrivo = false
        possessore = chi; condPrima = -1   // alla ripresa la palla gli scivola ai piedi da dov'è
        if (metri(dove, Offset(x, y)) > 8.5f) { x = dove.x; y = dove.y }   // la palla già lì vicino resta dov'è: niente salto al fischio
        fermo = testo; fermoT = 0f; fermoDurata = durata
    }
    // ---- Difensori svegli e portieri (23/12 sera): engine/Difesa, engine/Portieri ----
    /** Parata e riflessi dei due portieri (casa, ospiti). */
    var portieri: Pair<it.androcalcio.engine.Portieri.Dati, it.androcalcio.engine.Portieri.Dati> = it.androcalcio.engine.Portieri.Dati() to it.androcalcio.engine.Portieri.Dati()
    /** Dove sta l'arbitro: da lontano vede peggio i falli. */
    var posArbitro = Offset(0.5f, 0.5f)
    /** Azione da copione: i difensori entrano lo stesso, ma chi attacca passa (il risultato è già deciso dal motore). */
    var recita = false
    private var recitati = 0
    var reazioni: List<it.androcalcio.engine.Difesa.Reazione> by androidx.compose.runtime.mutableStateOf(emptyList()); private set
    fun reazione(i: Int): it.androcalcio.engine.Difesa.Reazione? = if (reazioni.isEmpty()) null else reazioni.firstOrNull { r -> r.chi == i }
    private fun reagisci(r: it.androcalcio.engine.Difesa.Reazione) { if (reazione(r.chi) == null && r.chi != inciampa) reazioni = reazioni + r }
    private var pressa = -1; private var copre = -1
    fun inMarcatura(i: Int) = i >= 0 && (i == pressa || i == copre)
    fun inizioRecita(si: Boolean) { recita = si; recitati = 0 }
    private fun posti() = pos.map { q -> q.x to q.y }
    private fun occupati(): Set<Int> = reazioni.mapTo(HashSet()) { r -> r.chi }.also { s -> if (saltato >= 0) s += saltato; if (inciampa >= 0) s += inciampa }
    private fun scegliPressa() {
        val h = if (possessore in 0..21) possessore else if (volo && ricevente in 0..21) ricevente else -1
        if (h < 0 || h % 11 == 0 || fermo != null || scenaTiro != null) { pressa = -1; copre = -1; return }
        val a = pos.getOrNull(h) ?: return
        val dif = if (h < 11) 11..21 else 0..10; val p = posti(); val no = occupati()
        pressa = it.androcalcio.engine.Difesa.chiPressa(p, dif, a.x, a.y, if (pressa in dif) pressa else -1, no)
        copre = if (pressa < 0) -1 else it.androcalcio.engine.Difesa.chiPressa(p, dif, a.x, a.y, if (copre in dif) copre else -1, no + pressa, 26f)
    }
    /** Attaccante che inciampa dopo l'entrata. */
    var inciampa = -1; private set(v) { field = v; if (v >= 0) inciampaStile = kotlin.random.Random.nextInt(4) }
    /** Come cade o si salva chi inciampa (22/12): 0 in avanti, 1 rotola, 2 si salva, 3 seduto. */
    var inciampaStile = 0; private set
    var inciampaT = 0f; private set
    private var persaAlArrivo = false
    private var vantaggioT = 0f
    /** Rigore o punizione in corso (lavoro D): squadra che batte (true = casa), null = nessuno. */
    var piazzato by androidx.compose.runtime.mutableStateOf<Boolean?>(null)
    // Conduzione (lavoro C): posizione precedente del portatore, verso della corsa e fase del tocco
    private var condPrima = -1; private var condX = 0f; private var condY = 0f
    private var condDirX = 1f; private var condDirY = 0f; private var condCorsa = 0f; private var condFase = 0f
    private var aereoFatto = false

    private fun atleta(i: Int) = atleti.getOrNull(i) ?: it.androcalcio.engine.Duelli.Atleta()

    /** Il duello arriva al contatto: palla rubata, contesa o attaccante che passa. */
    private fun risolvi(d: Duello, p: List<Offset>) {
        d.risolto = true
        val a = p.getOrNull(d.att) ?: return; val b = p.getOrNull(d.dif) ?: return
        val testo = it.androcalcio.engine.Duelli.scritta(d.tipo, d.esito)
        val aveva = possessore == d.att && fermo == null
        when (d.esito) {
            it.androcalcio.engine.Duelli.Esito.RUBATA -> {
                if (d.tipo == it.androcalcio.engine.Duelli.Tipo.SCIVOLATA || (d.tipo == it.androcalcio.engine.Duelli.Tipo.PIEDE && caso.nextFloat() < 0.35f)) { inciampa = d.att; inciampaT = 0f }
                if (possessore == d.att) rubata(d.dif, testo)
            }
            it.androcalcio.engine.Duelli.Esito.CONTESA -> {
                // La palla schizza via tra i due: la prende chi ci arriva prima (velocità del giocatore)
                val punto = Offset(((a.x + b.x) / 2f + (caso.nextFloat() - 0.5f) * 0.09f).coerceIn(0.05f, 0.95f),
                    ((a.y + b.y) / 2f + (caso.nextFloat() - 0.5f) * 0.12f).coerceIn(0.05f, 0.95f))
                val chi = (0 until minOf(22, p.size)).filter { it % 11 != 0 }
                    .minByOrNull { distanza(p[it], punto) / (0.8f + atleta(it).ve / 250f) } ?: return
                persaAlArrivo = (chi < 11) != (d.att < 11)
                portando = false; possessore = -1; ricevente = chi; mira = punto
                vel = 0.13f; picco = 0.22f; dist0 = maxOf(distanza(p[chi], Offset(x, y)), 0.01f); volo = true; curva = 0f; spinta = 0f; effetto = it.androcalcio.engine.Effetto.NESSUNO; zFine = 0f; aereoFatto = true
                val m = metri(punto, Offset(x, y)); preparaVera(0f); tau = maxOf(0.4f, m / 9f)      // schizza via con un saltello
                vera.calcia(mx(punto.x), my(punto.y), PallaVera.RAGGIO, tau, terreno, vento)
                recupero = testo to punto; recuperoT = 0f
            }
            it.androcalcio.engine.Duelli.Esito.SALTATO -> {
                saltato = d.dif; saltatoT = 0f; saltatoATerra = d.tipo == it.androcalcio.engine.Duelli.Tipo.SCIVOLATA
                recupero = testo to Offset(x, y); recuperoT = 0f
            }
        }
        // Fisica, passo 4 (solo scena): l'urto dipende da massa e velocità; se il difensore non prende la palla può essere fallo
        val dif = atleta(d.dif); val att = atleta(d.att)
        val imp = it.androcalcio.engine.Contrasto.impatto(d.tipo, dif, att)
        run {
            val ux = a.x - b.x; val uy = a.y - b.y; val l = hypot(ux, uy).coerceAtLeast(0.0001f)
            val sp = it.androcalcio.engine.Contrasto.spinta(imp, d.tipo)
            spintaIdx = d.att; spintaT = 0f; spintaVx = ux / l * sp / 0.45f; spintaVy = uy / l * sp / 0.45f
        }
        if (aveva && !recita && caso.nextFloat() < it.androcalcio.engine.Contrasto.pFallo(d.tipo, dif, att, d.esito)) {
            val c = it.androcalcio.engine.Contrasto.caduta(d.tipo, imp, caso.nextFloat())
            when (it.androcalcio.engine.Contrasto.verdetto(arbitro.severita, arbitro.capacita, imp, caso.nextFloat(), caso.nextFloat(),
                arbitro.vantaggio, it.androcalcio.engine.Difesa.metri(posArbitro.x, posArbitro.y, a.x, a.y))) {
                // Fischia: si ferma, chi ha subito il fallo cade e la palla resta a lui
                it.androcalcio.engine.Contrasto.Verdetto.FISCHIA -> { cadeIdx(d.att, c); fischia("FALLO", Offset(a.x, a.y), if (c == it.androcalcio.engine.Contrasto.Caduta.LUNGA) 2.2f else 1.6f, d.att) }
                // Vantaggio: l'arbitro lascia correre, chi ha subito il fallo barcolla e il gioco continua
                it.androcalcio.engine.Contrasto.Verdetto.VANTAGGIO -> { cadeIdx(d.att, it.androcalcio.engine.Contrasto.Caduta.BARCOLLA); recupero = "VANTAGGIO" to Offset(x, y); recuperoT = 0f; vantaggioT = 1.4f }
                // Non vede niente: si va avanti
                it.androcalcio.engine.Contrasto.Verdetto.CORRE -> cadeIdx(d.att, it.androcalcio.engine.Contrasto.Caduta.BARCOLLA)
            }
        }
    }

    fun forzato(i: Int): Offset? {
        duello?.let { d ->
            if (!d.risolto && i == d.dif) {
                val a = pos.getOrNull(d.att)
                if (d.tipo == it.androcalcio.engine.Duelli.Tipo.AEREO) return mira
                if (a != null) {
                    val dir = if (d.att < 11) 1f else -1f
                    val me = pos.getOrNull(i) ?: a
                    return when (d.tipo) {
                        it.androcalcio.engine.Duelli.Tipo.SPALLA -> Offset(a.x, a.y + (if (me.y >= a.y) 0.011f else -0.011f))   // spalla a spalla
                        it.androcalcio.engine.Duelli.Tipo.SCIVOLATA -> Offset(a.x + dir * 0.006f, a.y)                            // scivola sulla palla
                        else -> Offset(a.x + dir * 0.012f, a.y + (me.y - a.y).coerceIn(-0.006f, 0.006f))   // di fronte, sul pallone
                    }
                }
            }
        }
        reazione(i)?.let { r -> r.meta?.let { q -> return Offset(q.first, q.second) } ?: return pos.getOrNull(i) }
        forzatoBase(i)?.let { q -> return q }
        // Chi pressa e chi copre seguono il portatore passo passo, sempre fra lui e la porta
        if (i == pressa || i == copre) {
            val h = if (possessore in 0..21) possessore else ricevente
            val a = pos.getOrNull(h) ?: return null
            val q = if (i == pressa) it.androcalcio.engine.Difesa.postoPressa(a.x, a.y, i < 11, it.androcalcio.engine.Difesa.distanzaMarcatura(atleta(i)) * (if (volo) 1.4f else 1f)) else it.androcalcio.engine.Difesa.postoCopertura(a.x, a.y, i < 11)
            return Offset(q.first, q.second)
        }
        return null
    }

    /** Gol da centrocampo: posto (0 o 11) del portiere che si trova fuori dai pali, -1 nessuno. */
    var fuoriDaiPali = -1
    private fun forzatoBase(i: Int): Offset? = when {
        i == fuoriDaiPali && fermo == null && scenaTiro == null -> Offset(if (i < 11) it.androcalcio.engine.Conclusioni.FUORI_DAI_PALI else 1f - it.androcalcio.engine.Conclusioni.FUORI_DAI_PALI, 0.5f)
        // Ripresa del gioco: uno va sul pallone e lo batte (prima la palla partiva da sola)
        i == battitore && fermo != null && fermoDurata - fermoT < 1.2f + metri(pos.getOrNull(i) ?: Offset(x, y), Offset(x, y)) / 5f -> { val dir = if (i < 11) 1f else -1f; Offset(x - dir * distBatte / PallaVera.L, y) }
        // Chi concluderà l'azione arriva per tempo sul punto giusto
        fermo == null && scenaTiro == null && i == atteso && i != possessore && !(volo && i == ricevente) -> { val dir = if (i < 11) 1f else -1f; Offset((attesoDove.x - dir * 0.02f).coerceIn(0.03f, 0.97f), attesoDove.y) }
        // Lavoro 101: intervallo, tutti in fila verso il tunnel (sotto la tribuna, sul lato vicino alla telecamera)
        fermo == INTERVALLO -> Offset(0.5f + (if (i < 11) -0.012f else 0.012f), TUNNEL_Y - (i % 11) * 0.014f)
        // Lavoro 100: calcio d'inizio dopo il gol, ognuno al suo posto nella sua metà
        fermo == it.androcalcio.engine.CalcioInizio.TESTO && schieramento(batteCasa) != null -> schieramento(batteCasa)!!.getOrNull(i)
        // Punizione: il portiere si piazza sulla linea, verso il palo dalla parte del pallone (il rigore lo lascia al centro)
        fermo == "PUNIZIONE" && piazzato != null && i == (if (piazzato == true) 11 else 0) ->
            Offset(if (piazzato == true) 0.985f else 0.015f, 0.5f + (y - 0.5f) * 0.18f)
        (fermo != null || scenaTiro != null) && barrieraPosti[i] != null -> postoBarriera(i)
        portando && i == possessore -> mira
        volo && i == ricevente -> mira
        else -> null
    }

    /** Passaggio al compagno di `squadra` più vicino al punto `verso`; `picco` > 0 = palla alta. */
    suspend fun passa(squadra: IntRange, verso: Offset, velocita: Float, alto: Float = 0f, quotaArrivo: Float = 0f, colpo: it.androcalcio.engine.Effetto.Colpo = it.androcalcio.engine.Effetto.NESSUNO, preferito: Int = -1) {
        // Il ricevitore è il compagno più vicino al punto, ma uno marcato stretto da un avversario vale meno (passaggio al libero)
        val avv = if (squadra.first == 0) 11..21 else 0..10
        val r = squadra.filter { it % 11 != 0 && it != possessore && it < pos.size }
            .minByOrNull { c ->
                val marcato = avv.any { a -> a < pos.size && distanza(pos[a], pos[c]) < 0.06f }
                distanza(pos[c], verso) + if (marcato) 0.12f else 0f
            }.let { v -> if (preferito in squadra && preferito % 11 != 0 && preferito != possessore && preferito < pos.size && metri(pos[preferito], verso) < 15f) preferito else v }
        if (r == null) { x = verso.x; y = verso.y; z = 0f; return }
        // La gamba si carica: la palla parte quando il piede la tocca
        if (velocita <= 1f && possessore in 0..21 && possessore % 11 != 0 && !volo && fermo == null && inciampa != possessore) {
            val chi = possessore; attesaPassa?.complete(Unit)
            val a = kotlinx.coroutines.CompletableDeferred<Unit>(); attesaPassa = a
            caricaVerso = kotlin.math.atan2(my(verso.y - y), mx(verso.x - x)); caricaT = 0f; caricaChi = chi
            a.await(); caricaChi = -1
            if (possessore != chi) return            // palla persa mentre calciava
        }
        inMano = false
        val att = nuovo()
        partenza = Offset(x, y)
        partitoDa = possessore; portando = false; possessore = -1; ricevente = r; mira = verso
        vel = velocita; picco = alto; dist0 = maxOf(distanza(pos[r], Offset(x, y)), 0.01f); volo = true; aereoFatto = quotaArrivo > 0f; persaAlArrivo = false
        zFine = quotaArrivo; zInizio = 0f
        effetto = if (alto > 0f && quotaArrivo <= 0f) colpo else it.androcalcio.engine.Effetto.NESSUNO; lungEffetto = dist0
        curva = if (alto > 0f) (caso.nextFloat() - 0.5f) * 0.05f else 0f
        // Vento: sul passaggio alto allunga o accorcia il volo e lo fa scivolare di lato (rasoterra: niente)
        spinta = if (alto > 0f && quotaArrivo <= 0f) it.androcalcio.engine.Vento.spintaVolo(vento, verso.x - x, verso.y - y) else 0f
        if (alto > 0f) curva += it.androcalcio.engine.Vento.derivaVolo(vento, verso.x - x, verso.y - y)
        vero = false
        if (velocita <= 1f) lanciaA(r, verso, velocita, alto, colpo)
        // Un avversario vicino alla linea allunga la gamba o scivola per arrivarci
        if ((contrasti || recita) && alto <= 0.3f) it.androcalcio.engine.Difesa.sulPassaggio(posti(), avv, { j -> atleta(j) }, x, y, mira.x, mira.y,
            if (vero) tau else distanza(Offset(x, y), verso) / velocita.coerceAtLeast(0.05f), caso.nextFloat(), occupati())?.let { q -> reagisci(q) }
        att.await()
    }

    /** Passaggio con la palla vera: si mira dove il compagno può arrivare, con l'errore di chi calcia. */
    private fun lanciaA(r: Int, verso: Offset, velocita: Float, alto: Float, colpo: it.androcalcio.engine.Effetto.Colpo) {
        val qui = Offset(x, y); val lui = pos[r]
        val meta = if (metri(verso, qui) < 3f) lui else verso       // "alla palla": gliela si dà addosso
        fun tempo(m: Float) = if (alto > 0f) maxOf(Lancio.tempoAlto(alto), m / 30f) else Lancio.tempoRasoterra(m, velocita / 0.24f)
        var t = tempo(metri(meta, qui))
        // cross per il colpo al volo: si aspetta il compagno, al massimo mezzo secondo in più
        if (zFine > 0f) t = maxOf(t, minOf(t + 0.5f, metri(meta, lui) / Lancio.CORSA + 0.25f, 2.15f))
        val m = Lancio.mira(mx(lui.x), my(lui.y), mx(meta.x), my(meta.y), t)
        val bersaglio = punto(m); val lung = metri(bersaglio, qui)
        if (zFine <= 0f) t = tempo(lung)
        val scarto = if (zFine > 0f) 0f else if (contrasti) 1f else if (recita) 0.35f else 0.5f
        val (e1, e2) = Lancio.errore(lung, atleta(partitoDa).qu, alto > 0f, caso.nextFloat(), caso.nextFloat())
        val ux = (m.first - mx(x)) / lung.coerceAtLeast(0.1f); val uy = (m.second - my(y)) / lung.coerceAtLeast(0.1f)
        val tx = (m.first + (ux * e1 - uy * e2) * scarto).coerceIn(1f, PallaVera.L - 1f); val ty = (m.second + (uy * e1 + ux * e2) * scarto).coerceIn(1f, PallaVera.W - 1f)
        preparaVera(z.coerceIn(0f, 0.2f)); tau = t.coerceAtLeast(0.2f); mira = bersaglio; picco = alto
        if (alto > 0f) vera.calcia(tx, ty, if (zFine > 0f) zFine * 6f else PallaVera.RAGGIO, tau, terreno, vento, Lancio.giro(colpo, lung, tau))
        else if (z > 0.04f) vera.calcia(tx, ty, PallaVera.RAGGIO, tau, terreno, vento)      // palla ancora in aria: scende da lì
        else vera.rasoterra(tx, ty, tau, terreno)
        segnaCaduta()
    }
    /** Chi ha calciato l'ultimo passaggio (indice), per la precisione. */
    private var partitoDa = -1

    /** Il giocatore con la palla corre verso `meta` (si ferma entro `r` o dopo `massimo` secondi). */
    suspend fun porta(meta: Offset, r: Float, massimo: Float) {
        if (possessore < 0 || volo) return
        val att = nuovo()
        mira = meta; raggio = r; scadenza = massimo; tempo = 0f; portando = true
        att.await()
    }

    /** Tiro: la palla parte dal punto in cui si trova e resta libera nel punto `verso`. */
    suspend fun tira(verso: Offset, velocita: Float, alto: Float = 0f, z0: Float = 0f, colpo: it.androcalcio.engine.Effetto.Colpo = it.androcalcio.engine.Effetto.NESSUNO,
                     durata: Float = 0f, arrivo: Float = 0f) {
        val att = nuovo()
        portando = false; possessore = -1; ricevente = -1; mira = verso; zInizio = z0; zFine = 0f
        vel = velocita; picco = alto; dist0 = maxOf(distanza(verso, Offset(x, y)), 0.01f); volo = true
        effetto = colpo; lungEffetto = dist0
        curva = if (alto > 0f) (caso.nextFloat() - 0.5f) * 0.04f else 0f
        partenza = Offset(x, y); vero = false
        if (velocita <= 1f) {   // palla vera: [durata] secondi per arrivare, a [arrivo] metri da terra (0 = a terra)
            val m = metri(verso, Offset(x, y))
            preparaVera(z0)
            tau = if (durata > 0f) durata else if (alto > 0f) maxOf(Lancio.tempoAlto(alto), m / 30f) else Lancio.tempoRasoterra(m, velocita / 0.24f)
            if (alto <= 0f && z0 <= 0f && arrivo <= 0f) vera.rasoterra(mx(verso.x), my(verso.y), tau, terreno)
            else vera.calcia(mx(verso.x), my(verso.y), maxOf(arrivo, PallaVera.RAGGIO), tau, terreno, vento, Lancio.giro(colpo, m, tau))
            segnaCaduta()
        }
        att.await()
    }

    /** Tiro in porta con scena: calcio, volo verso [verso], portiere in tuffo. */
    suspend fun calcia(casa: Boolean, esito: it.androcalcio.engine.ScenaTiro.Esito, verso: Offset, velocita: Float, alto: Float, tiratoreId: Long,
                       tipo: it.androcalcio.engine.TipoGol.Tipo = it.androcalcio.engine.TipoGol.Tipo.RASOTERRA, z0: Float = 0f, colpo: it.androcalcio.engine.Effetto.Colpo = it.androcalcio.engine.Effetto.NESSUNO) {
        val parata = esito == it.androcalcio.engine.ScenaTiro.Esito.PARATA
        // Prima il gesto, poi la palla (24/12): carica la gamba, o prende la rincorsa sui calci piazzati
        if (velocita <= 1f && z0 <= 0f && tiratoreId != 0L && ids.contains(tiratoreId)) {
            val a = kotlinx.coroutines.CompletableDeferred<Unit>(); attesaTiro?.complete(Unit)
            scenaTiro = it.androcalcio.engine.ScenaTiro.Tiro(casa, esito, x, y, verso.x, verso.y, if (piazzato != null) -RINCORSA else -CARICA, 1f, tiratoreId, false, tipo)
            attesaTiro = a; a.await()
        }
        // le parate non finiscono più tutte nello stesso angolo
        val verso = if (parata && piazzato == null) Offset(verso.x, it.androcalcio.engine.Portieri.variaParata(verso.y, tiratoreId + (x * 1000f).toLong()))
            else if (esito == it.androcalcio.engine.ScenaTiro.Esito.FUORI && piazzato == null) Offset(verso.x, it.androcalcio.engine.Portieri.variaFuori(verso.y, tiratoreId + (x * 1000f).toLong())) else verso
        val durata = if (velocita <= 1f) Lancio.tempoTiro(metri(verso, Offset(x, y)), velocita * PallaVera.L, alto, tipo == TG.PALLONETTO || tipo == TG.CUCCHIAIO || tipo == TG.DA_CENTROCAMPO)
            else (distanza(verso, Offset(x, y)) / velocita).coerceAtLeast(0.05f)
        val gk = pos.getOrNull(if (casa) 11 else 0)
        // la parata finisce dove questo portiere arriva davvero (25/12 sera)
        val arrivo = if (!parata) verso else Offset(verso.x, it.androcalcio.engine.Portieri.raggiungibile(it.androcalcio.engine.ScenaTiro.Tiro(casa, esito, x, y, verso.x, verso.y, 0f, durata, tiratoreId, alto > 0.4f || z0 > 0.3f, tipo,
            gk?.x ?: (if (casa) 0.955f else 0.045f), gk?.y ?: 0.5f, if (casa) portieri.second else portieri.first)))
        scenaTiro = it.androcalcio.engine.ScenaTiro.Tiro(casa, esito, x, y, arrivo.x, arrivo.y, 0f, durata, tiratoreId, alto > 0.4f || z0 > 0.3f, tipo,
            gk?.x ?: (if (casa) 0.955f else 0.045f), gk?.y ?: 0.5f, if (casa) portieri.second else portieri.first)
        // Muro, scivolate disperate e salti di chi è vicino alla traiettoria (non sui piazzati: c'è la barriera)
        if (piazzato == null) it.androcalcio.engine.Difesa.sulTiro(posti(), if (casa) 11..21 else 0..10, { j -> atleta(j) }, x, y, arrivo.x, arrivo.y, durata, z0 > 0.25f, occupati()).forEach { q -> reagisci(q) }
        if (tipo.speciale) { recupero = tipo.nome.uppercase() to Offset(x, y); recuperoT = 0f }
        else it.androcalcio.engine.Effetto.scritta(colpo, esito == it.androcalcio.engine.ScenaTiro.Esito.GOL)?.let { recupero = it to Offset(x, y); recuperoT = 0f }
        val s = scenaTiro
        val h = if (s == null) 0f else Lancio.altezzaTiro(esito, s.alto, Math.floorMod(tiratoreId * 31L + (x * 1000f).toLong() * 7L, 100L) / 100f, if (parata) it.androcalcio.engine.Portieri.mossa(s) else null)
        tira(arrivo, velocita, alto, z0, colpo, durata, h)
    }

    // ---- Portiere e calci piazzati (lavori 6 e 7, 07/12) ----
    // Punizione (motore, pezzo 5, 08/12): barriera che ruba metri, arbitro che conta i passi, bomboletta
    private val barrieraPosti = HashMap<Int, Int>()   // indice del giocatore -> posto in barriera
    var barrieraSpot: Offset? = null; private set
    var barrieraDifCasa = false; private set
    var barrieraN = 4; private set
    /** Difensore che protesta in barriera (-1 = nessuno): scelta solo grafica. */
    var protestaChi = -1; private set
    /** Secondi dal calcio: la schiuma sparisce piano (-1 = niente schiuma). */
    var schiumaDopo = -1f; private set
    /** Secondi dal fischio della punizione (finita la sosta resta al massimo). */
    val barrieraT: Float get() = if (fermo == "PUNIZIONE") fermoT else it.androcalcio.engine.Barriera.DURATA
    fun inBarriera(i: Int) = barrieraPosti.containsKey(i)
    fun schiuma(): it.androcalcio.engine.Barriera.Schiuma? = barrieraSpot?.takeIf { schiumaDopo >= 0f }?.let { sp -> it.androcalcio.engine.Barriera.schiuma(sp.x, sp.y, barrieraDifCasa, barrieraN, barrieraT) }

    /** Barriera: i quattro difensori più vicini si mettono a 6 metri dalla palla; l'arbitro li porta a 9,15 m. */
    fun preparaBarriera(spot: Offset, difCasa: Boolean) {
        barrieraPosti.clear()
        barrieraSpot = spot; barrieraDifCasa = difCasa; schiumaDopo = 0f
        val (cx, cy) = it.androcalcio.engine.Barriera.punto(spot.x, spot.y, difCasa, it.androcalcio.engine.Barriera.RUBATI, 0f)
        val c = Offset(cx, cy)
        (if (difCasa) 0..10 else 11..21).filter { it % 11 != 0 && it < pos.size }
            .sortedBy { distanza(pos[it], c) }.take(4)
            .forEachIndexed { j, i -> barrieraPosti[i] = j }
        barrieraN = barrieraPosti.size.coerceAtLeast(1)
        protestaChi = if (barrieraPosti.isNotEmpty() && caso.nextFloat() < 0.5f) barrieraPosti.keys.elementAt(caso.nextInt(barrieraPosti.size)) else -1
    }
    /** Gesto dell'arbitro: sulla punizione segue i tempi della barriera. */
    fun gestoArbitro(): it.androcalcio.engine.Arbitri.Gesto {
        val so = soccorso
        return when {
            fermo == "PUNIZIONE" && barrieraSpot != null -> it.androcalcio.engine.Barriera.gesto(fermoT)
            so != null && (fermo == null || fermo!!.startsWith("GIOCO FERMO")) -> it.androcalcio.engine.Soccorsi.gesto(so.punto?.y ?: 0.5f, so.caso, so.t) ?: it.androcalcio.engine.Arbitri.Gesto.NESSUNO
            fermo == null && vantaggioT > 0f -> it.androcalcio.engine.Arbitri.Gesto.VANTAGGIO
            // Arbitro che parla: dopo il fischio calma i giocatori a palmi in giù
            fermo == "FALLO" && arbitro.dialogo == 3 && fermoT > 0.9f -> it.androcalcio.engine.Arbitri.Gesto.CALMA
            else -> it.androcalcio.engine.Arbitri.gesto(fermo)
        }
    }
    /** Dove va l'arbitro sulla punizione (null = segue l'azione). */
    fun miraArbitro(): Pair<Float, Float>? = barrieraSpot?.takeIf { fermo == "PUNIZIONE" }?.let { sp -> it.androcalcio.engine.Barriera.arbitro(sp.x, sp.y, barrieraDifCasa, barrieraN, fermoT) }
        ?: soccorso?.let { so -> so.punto?.let { pu -> it.androcalcio.engine.Soccorsi.arbitro(pu.x, pu.y, so.t) } }
    /** Scritta sopra l'arbitro (passi contati, 9,15 m). */
    fun scrittaArbitro(): String? = if (fermo == "PUNIZIONE" && barrieraSpot != null) it.androcalcio.engine.Barriera.scritta(fermoT) else null
    private fun postoBarriera(i: Int): Offset? {
        val j = barrieraPosti[i] ?: return null
        val sp = barrieraSpot ?: return null
        val (px, py) = it.androcalcio.engine.Barriera.posto(sp.x, sp.y, barrieraDifCasa, j, barrieraN, barrieraT)
        return Offset(px, py)
    }

    /** Il portiere ha la palla (parata o rimessa dal fondo): la palla resta nelle sue mani. */
    fun alPortiere(casa: Boolean, testo: String?) {
        fine?.complete(Unit); fine = null; libera = false; battitore = -1
        volo = false; portando = false; ricevente = -1; z = 0f; fermo = null; dx = 0f; dy = 0f
        inMano = testo != null      // sulla rimessa dal fondo la palla resta a terra
        possessore = if (casa) 0 else 11
        if (testo != null) pos.getOrNull(possessore)?.let { x = it.x; y = it.y }
        if (testo != null) { recupero = testo to Offset(x, y); recuperoT = 0f }
    }

    /** Dove si batte la rimessa dal fondo: nell'area piccola, dal lato in cui è uscita la palla. */
    fun puntoFondo(casa: Boolean) = Offset(if (casa) 0.055f else 0.945f, if (y < 0.5f) 0.44f else 0.56f)

    /** Portiere che sta rinviando (-1 nessuno), avanzamento del gesto 0..1 e direzione del corpo. */
    var rinvioChi = -1; private set
    var rinvioT = 0f; private set
    var rinvioCorto = false; private set
    var rinvioVerso = 0f; private set

    /** Rinvio del portiere: lungo e alto verso centrocampo, oppure corto con le mani verso un difensore laterale. */
    suspend fun rinvio(casa: Boolean, corto: Boolean, velocita: Float) {
        val tx = if (corto) (if (casa) 0.17f else 0.83f) else if (casa) 0.52f + caso.nextFloat() * 0.18f else 0.48f - caso.nextFloat() * 0.18f
        val ty = if (corto) (if (caso.nextBoolean()) 0.22f else 0.78f) else 0.25f + caso.nextFloat() * 0.5f
        // 24/12: prima il gesto (il portiere tiene palla e carica), la palla parte al momento del contatto
        if (possessore >= 0) {
            rinvioCorto = corto
            rinvioVerso = kotlin.math.atan2((ty - y) * it.androcalcio.engine.Falso3D.LARGHEZZA, (tx - x) * it.androcalcio.engine.Falso3D.LUNGHEZZA)
            rinvioT = 0f; rinvioChi = possessore
            while (rinvioChi >= 0 && rinvioT < CONTATTO_RINVIO) kotlinx.coroutines.delay(16)
            z = 0f
        }
        passa(if (casa) 0..10 else 11..21, Offset(tx, ty), velocita * (if (corto) 0.9f else 1.3f), if (corto) 0.25f else 1.4f)
    }

    private fun rubata(chi: Int, testo: String) {
        if (!volo || !vero) z = 0f      // intercettata in aria: scende ai piedi in un attimo, senza scatti
        volo = false; portando = false; ricevente = -1; dx = 0f; dy = 0f
        possessore = chi; persa = true
        recupero = testo to Offset(x, y); recuperoT = 0f
        chiudi()
    }



    /** Un passo di simulazione, chiamato a ogni fotogramma dopo il movimento dei giocatori. */
    fun avanza(dt: Float, p: List<Offset>) {
        pos = p
        scenaTiro?.let { s ->
            if (attesaTiro != null && s.t < 0f && s.t + dt >= 0f) {      // il piede arriva sul pallone: adesso parte
                scenaTiro = s.copy(t = -0.0001f); val a = attesaTiro; attesaTiro = null; a?.complete(Unit)
            } else scenaTiro = if (s.t > it.androcalcio.engine.ScenaTiro.DURATA) null else s.copy(t = s.t + dt)
        }
        if (caricaChi >= 0) { caricaT += dt; if (caricaT >= CARICA_PASSA) { val a = attesaPassa; attesaPassa = null; a?.complete(Unit) } }
        if (scenaTiro == null && fermo == null && barrieraPosti.isNotEmpty()) barrieraPosti.clear()
        if (barrieraSpot != null && fermo != "PUNIZIONE") {
            schiumaDopo += dt
            if (schiumaDopo > it.androcalcio.engine.Barriera.VITA_SCHIUMA) { barrieraSpot = null; schiumaDopo = -1f; protestaChi = -1 }
        }
        if (vantaggioT > 0f) vantaggioT -= dt
        if (rinvioChi >= 0) { rinvioT += dt / 1.1f; if (rinvioT >= 1f) rinvioChi = -1 }
        if (recupero != null) { recuperoT += dt; if (recuperoT > 1.3f) recupero = null }
        if (aTerraId != 0L) { aTerraT += dt; if (aTerraT > aTerraFine) aTerraId = 0L }
        if (spintaIdx >= 0) { spintaT += dt; if (spintaT > 0.45f) spintaIdx = -1 }
        scegliPressa()
        if (reazioni.isNotEmpty()) reazioni = reazioni.map { r -> r.copy(t = r.t + dt) }.filter { r -> !r.finita }
        // Parata: la palla resta nelle mani del portiere e si rialza con lui, oppure schizza via
        scenaTiro?.let { s ->
            if (s.esito == it.androcalcio.engine.ScenaTiro.Esito.PARATA && s.t >= s.volo && !volo && possessore < 0 && ricevente < 0 && s.tiratoreId != 0L) {
                val presa = it.androcalcio.engine.Portieri.trattiene(s)
                if (presa || !vero) {
                    val (qx, qy, qz) = if (presa) it.androcalcio.engine.Portieri.pallaInMano(s) else it.androcalcio.engine.Portieri.pallaRespinta(s)
                    // dalla traiettoria alle mani senza scatti
                    val k = if (vero) Lancio.sfuma(s.t - s.volo, 0.12f) else 0f
                    x = qx + (stX - qx) * k; y = qy + (stY - qy) * k; z = qz / 6f + (stZ - qz / 6f) * k; dx = 0f; dy = 0f
                }
            }
        }
        if (saltato >= 0) { saltatoT += dt; if (saltatoT > (if (saltatoATerra) 1.6f else 0.9f)) saltato = -1 }
        if (inciampa >= 0) { inciampaT += dt; if (inciampaT > 1.9f) inciampa = -1 }
        duello?.let { d ->
            d.t += dt
            if (!d.risolto && d.tipo != it.androcalcio.engine.Duelli.Tipo.AEREO && d.t >= d.tipo.durata * 0.55f) {
                if (possessore == d.att && fermo == null) risolvi(d, p) else d.risolto = true
                if (persa) { if (d.t >= d.tipo.durata) duello = null; return }
            }
            if ((d.risolto && d.t >= d.tipo.durata) || d.t > 3f) duello = null
        }
        soccorso?.let { so ->
            so.t += dt
            if (so.punto == null && so.t > 0.1f) so.punto = Offset(x, y)   // giocatore non trovato: dove è la palla
            if (so.t > it.androcalcio.engine.Soccorsi.tempi(so.punto?.y ?: 0.5f).fine(so.caso)) soccorso = null
        }
        if (fermo != null) {
            fermoT += dt
            // si aspetta chi batte, al massimo due secondi e mezzo
            val pronto = battitore < 0 || battitore >= p.size || fermoT > fermoDurata + 2.5f || metri(p[battitore], Offset(x, y)) < maxOf(1.6f, distBatte + 0.6f)
            if (fermoT >= fermoDurata && pronto) {
                fermo = null
                val b = battitore; battitore = -1
                if (b >= 0 && b < p.size && metri(p[b], Offset(x, y)) < 1.6f && !(b % 11 == 0 && inMano)) { possessore = b; condPrima = -1 }
                chiudi()
            }
            return
        }
        if (contrasti && volo && ricevente >= 0) {
            // Intercetto: un avversario sulla traiettoria del passaggio
            val avv = if (ricevente < 11) 11..21 else 0..10
            val ruba = avv.firstOrNull { a -> a % 11 != 0 && a < p.size && distanza(p[a], Offset(x, y)) < 0.03f && z < 0.4f }
            if (ruba != null && caso.nextFloat() < dt * 4f) { rubata(ruba, "INTERCETTO"); return }
        } else if ((contrasti || (recita && recitati < 2)) && !volo && duello == null && fermo == null && possessore in 0..21 && possessore % 11 != 0) {
            // Duello (lavoro B): il difensore attaccato al portatore entra (piede, scivolata o spallata);
            // l'esito è deciso subito dalle caratteristiche dei due e si vede al contatto
            val avv = if (possessore < 11) 11..21 else 0..10
            val h = p.getOrNull(possessore)
            val chi = h?.let { hh -> avv.filter { a -> a % 11 != 0 && a < p.size && a != saltato }.minByOrNull { a -> distanza(p[a], hh) }
                ?.takeIf { a -> distanza(p[a], hh) < 0.035f } }
            if (h != null && chi != null && metri(h, Offset(x, y)) < 1.5f) {   // solo con la palla già ai piedi
                val da = atleta(chi)
                val press = if (chi < 11) pressingCasa else pressingOspiti
                if (caso.nextFloat() < dt * (if (recita) 1.6f else 1.25f) * it.androcalcio.engine.Duelli.voglia(da, (press + 1f) / 2f) && reazione(chi) == null) {
                    val dir = if (possessore < 11) 1f else -1f
                    val c = p[chi]
                    val daDietro = (c.x - h.x) * dir < -0.004f
                    val affiancati = kotlin.math.abs(c.x - h.x) < 0.012f
                    val tipo = it.androcalcio.engine.Duelli.tipo(da, daDietro, affiancati, caso.nextFloat())
                    duello = Duello(possessore, chi, tipo, if (recita) it.androcalcio.engine.Duelli.Esito.SALTATO else it.androcalcio.engine.Duelli.esito(tipo, da, atleta(possessore), caso.nextFloat()), if (c.y >= h.y) 1f else -1f)
                    if (recita) recitati++
                    reazioni = reazioni + it.androcalcio.engine.Difesa.Reazione(chi, it.androcalcio.engine.Difesa.azione(tipo), if (c.y >= h.y) 1f else -1f, null, 0f)
                }
            }
        }
        if (volo && vero) avanzaVera(dt, p)
        else if (volo) {
            val d = p.getOrNull(ricevente) ?: mira
            val dd = distanza(d, Offset(x, y))
            val t = (1f - dd / dist0).coerceIn(0f, 1f)
            val passaggio = ricevente >= 0   // i tiri restano a velocità costante (la scena del portiere conta sui tempi)
            // Duello aereo (lavoro B): sul lancio alto un avversario va a contendere il pallone a chi lo riceve
            if ((contrasti || recita) && passaggio && picco > 0.3f && !aereoFatto && duello == null && t > 0.55f) {
                aereoFatto = true
                val avv = if (ricevente < 11) 11..21 else 0..10
                val rec = p.getOrNull(ricevente)
                val chi = rec?.let { r -> avv.filter { a -> a % 11 != 0 && a < p.size }.minByOrNull { a -> distanza(p[a], r) }?.takeIf { a -> distanza(p[a], r) < 0.06f } }
                if (chi != null && rec != null) duello = Duello(ricevente, chi, it.androcalcio.engine.Duelli.Tipo.AEREO,
                    if (recita) it.androcalcio.engine.Duelli.Esito.SALTATO else it.androcalcio.engine.Duelli.esito(it.androcalcio.engine.Duelli.Tipo.AEREO, atleta(chi), atleta(ricevente), caso.nextFloat()), if (p[chi].y >= rec.y) 1f else -1f)
            }
            tVolo = t
            // Attrito (fisica, pezzo 2): il rasoterra parte forte e il prato lo frena; quello alto vola quasi costante
            // e perde velocità a ogni rimbalzo. I tiri restano costanti (la scena del portiere conta sui tempi).
            val passo = vel * dt * when {
                !passaggio -> 1f
                picco <= 0f -> it.androcalcio.engine.PallaFisica.ritmoRasoterra(t, terreno)
                zFine > 0f -> 1.1f - 0.2f * t
                else -> it.androcalcio.engine.PallaFisica.ritmoAlto(t, terreno, spinta)
            }
            // Palla alta: parabola fino all'80% del tragitto, poi un rimbalzo basso prima del controllo
            z = when {
                !passaggio && (picco > 0f || zInizio > 0f) -> (zInizio * (1f - t) + picco * 4f * t * (1f - t) + it.androcalcio.engine.Effetto.quota(effetto, t, picco)).coerceAtLeast(0f)
                passaggio && zFine > 0f -> zFine * t + picco * 4f * t * (1f - t)   // cross per il colpo al volo: niente rimbalzo
                // Palla alta (fisica, pezzo 2): parabola fino alla caduta, poi due rimbalzi sempre più bassi
                else -> it.androcalcio.engine.PallaFisica.quota(t, picco, terreno, spinta)
            }
            // Effetto: la palla si apre di lato a metà volo e rientra sul punto d'arrivo
            val ddx = d.x - x; val ddy = d.y - y
            val lung = hypot(ddx, ddy).coerceAtLeast(0.0001f)
            val off = curva * kotlin.math.sin(Math.PI.toFloat() * t) + it.androcalcio.engine.Effetto.scarto(effetto, t, lungEffetto)
            dx = -ddy / lung * off; dy = ddx / lung * off
            if (dd <= passo) {
                dx = 0f; dy = 0f
                x = d.x; y = d.y; z = if (passaggio) zFine else 0f; volo = false
                var chiPrende = ricevente
                duello?.let { dA ->
                    if (dA.tipo == it.androcalcio.engine.Duelli.Tipo.AEREO && !dA.risolto && dA.att == ricevente) {
                        dA.risolto = true
                        recupero = it.androcalcio.engine.Duelli.scritta(dA.tipo, dA.esito) to Offset(x, y); recuperoT = 0f
                        if (dA.esito == it.androcalcio.engine.Duelli.Esito.RUBATA) { chiPrende = dA.dif; persa = true }
                    }
                }
                if (persaAlArrivo) { persa = true; persaAlArrivo = false }
                possessore = chiPrende; ricevente = -1
                chiudi()
            } else {
                val f = passo / dd
                x += (d.x - x) * f; y += (d.y - y) * f
            }
        } else if (possessore >= 0) {
            val h = p.getOrNull(possessore) ?: return
            val nuovoPortatore = possessore != condPrima; val ox = x; val oy = y; val oz = z
            // Conduzione come ISS (lavoro C): la palla sta davanti ai piedi nel verso della corsa; a ogni tocco
            // (circa ogni 2,6 m di corsa) parte avanti fino a ~1,1 m, poi il giocatore la riprende. Il portiere la tiene in mano.
            if (possessore % 11 == 0 || possessore != condPrima) { condX = h.x; condY = h.y; condPrima = possessore; condCorsa = 0f
                // si parte da dove sta la palla rispetto a lui; il portiere e chi l'ha già sui piedi guardano avanti
                val bx = mx(ox - h.x); val by = my(oy - h.y); val bl = hypot(bx, by)
                if (nuovoPortatore && possessore % 11 != 0 && bl > 0.25f) { condDirX = bx / bl; condDirY = by / bl } else { condDirX = if (possessore < 11) 1f else -1f; condDirY = 0f } }
            val mx = (h.x - condX) * it.androcalcio.engine.Falso3D.LUNGHEZZA; val my = (h.y - condY) * it.androcalcio.engine.Falso3D.LARGHEZZA
            val passoM = hypot(mx, my)
            condX = h.x; condY = h.y
            if (passoM > 0.0005f) {
                val k = (passoM / dt.coerceAtLeast(0.001f) / 3f).coerceIn(0f, 1f)   // da fermo la palla resta ai piedi
                // la palla gira attorno ai piedi a velocità umana, senza ribaltarsi (e uguale a 60 e a 120 Hz)
                val ora = kotlin.math.atan2(condDirY, condDirX); var diff = kotlin.math.atan2(my, mx) - ora; val pi = Math.PI.toFloat()
                if (diff > pi) diff -= 2 * pi; if (diff < -pi) diff += 2 * pi
                val a = ora + diff.coerceIn(-9f * k * dt, 9f * k * dt); condDirX = kotlin.math.cos(a); condDirY = kotlin.math.sin(a)
                condCorsa += (passoM / dt.coerceAtLeast(0.001f) - condCorsa) * (1f - Lancio.sfuma(dt, 0.075f))
            } else condCorsa *= Lancio.sfuma(dt, 0.16f)
            condFase = (condFase + passoM / 2.6f) % 1f
            val u = condFase
            val rilascia = rinvioChi == possessore && rinvioChi >= 0 && inMano
            val avanti = if (possessore % 11 == 0) (if (rilascia) 0.40f + 0.12f * ((rinvioT - LASCIA) / (CONTATTO_RINVIO - LASCIA)).coerceIn(0f, 1f) else if (inMano) 0f else 0.42f)
                else 0.40f + (condCorsa / 7f).coerceIn(0f, 1f) * (if (u < 0.08f) 0.75f * (u / 0.08f) else 0.75f * (1f - (u - 0.08f) / 0.92f))
            val ln = hypot(condDirX, condDirY).coerceAtLeast(0.001f)
            x = h.x + condDirX / ln * avanti / it.androcalcio.engine.Falso3D.LUNGHEZZA
            y = h.y + condDirY / ln * avanti / it.androcalcio.engine.Falso3D.LARGHEZZA
            z = 0f
            if (rilascia) {      // la lascia cadere sul piede
                x = h.x + kotlin.math.cos(rinvioVerso) * avanti / PallaVera.L; y = h.y + kotlin.math.sin(rinvioVerso) * avanti / PallaVera.W
                val k = ((rinvioT - LASCIA) / (CONTATTO_RINVIO - LASCIA)).coerceIn(0f, 1f); z = (1.02f - 0.72f * k * k) / 6f
            }
            // appena presa: la palla scivola dal punto in cui era fino ai piedi (o alle mani)
            if (nuovoPortatore) { stX = ox - x; stY = oy - y; stZ = oz; val quanto = hypot(mx(stX), my(stY)); stTempo = maxOf(0.10f, quanto / 12f); stT = if (quanto < 9f) 0f else 9f } else stT += dt
            if (stT < 1.5f) { val k = Lancio.sfuma(stT, stTempo); x += stX * k; y += stY * k; z = stZ * k }
            if (portando) {
                tempo += dt
                if (distanza(h, mira) < raggio || tempo >= scadenza) { portando = false; chiudi() }
            }
        } else if (libera) { vera.avanza(dt, terreno, vento, campo = true); mostraVera() }
    }

    /** Un passo del volo con la palla vera: nessuno la guida, è chi riceve che le va incontro. */
    private fun avanzaVera(dt: Float, p: List<Offset>) {
        val rec = p.getOrNull(ricevente); val passaggio = rec != null
        val alVolo = passaggio && zFine > 0f
        // Duello aereo: sul lancio alto un avversario va a contendere il pallone
        if (rec != null && (contrasti || recita) && picco > 0.3f && !aereoFatto && duello == null && tv > tau * 0.55f) {
            aereoFatto = true
            val avv = if (ricevente < 11) 11..21 else 0..10
            val chi = avv.filter { a -> a % 11 != 0 && a < p.size }.minByOrNull { a -> distanza(p[a], rec) }?.takeIf { a -> distanza(p[a], rec) < 0.06f }
            if (chi != null) duello = Duello(ricevente, chi, it.androcalcio.engine.Duelli.Tipo.AEREO,
                if (recita) it.androcalcio.engine.Duelli.Esito.SALTATO else it.androcalcio.engine.Duelli.esito(it.androcalcio.engine.Duelli.Tipo.AEREO, atleta(chi), atleta(ricevente), caso.nextFloat()), if (p[chi].y >= rec.y) 1f else -1f)
        }
        val altezza = if (duello?.tipo == it.androcalcio.engine.Duelli.Tipo.AEREO) 2.4f else 1.6f
        var resta = dt; var arrivata = false
        while (resta > 1e-5f && !arrivata) {
            val h = minOf(resta, 1f / 120f, if (!passaggio || alVolo) (tau - tv).coerceAtLeast(1e-4f) else 1f)
            vera.avanza(h, terreno, vento, campo = passaggio && !alVolo)
            tv += h; resta -= h
            arrivata = if (!passaggio || alVolo) tv >= tau - 1e-4f
                else (tv > maxOf(0.12f, if (picco > 0.3f) tau * 0.6f else 0f) && Lancio.prende(vera, mx(rec!!.x), my(rec.y), altezza)) || tv > tau + 6f
            if (passaggio && tv > tau + 2.5f) { val k = 1f - 4f * h; vera.vx *= k; vera.vy *= k }   // sfuggita a tutti: si spegne e il compagno la raggiunge
        }
        tVolo = (tv / tau).coerceIn(0f, 1f)
        mostraVera()
        // Chi riceve legge la palla: prima corre dove gliela danno, poi dove passerà davvero
        ricalcolo -= dt
        if (passaggio && !alVolo && !arrivata && tv > tau * 0.45f && ricalcolo <= 0f) {
            mira = punto(Lancio.incontro(vera, mx(rec!!.x), my(rec.y), terreno, vento, altezza = altezza)); ricalcolo = 0.1f
        }
        dx = 0f; dy = 0f
        if (alVolo) {   // cross per il colpo al volo: negli ultimi metri la palla si accorda col piede di chi colpisce
            val u = ((tVolo - 0.6f) / 0.4f).coerceIn(0f, 1f); val k = u * u * (3f - 2f * u)
            val sx = mx(rec!!.x) - mx(mira.x); val sy = my(rec.y) - my(mira.y); val f = k * minOf(1f, 2f / hypot(sx, sy).coerceAtLeast(0.01f))
            dx = sx * f / PallaVera.L; dy = sy * f / PallaVera.W
        } else if (effetto.tipo == it.androcalcio.engine.Effetto.Tipo.FOGLIA) {   // foglia morta: balla senza girare
            val ax = mira.x - partenza.x; val ay = mira.y - partenza.y; val l = hypot(ax, ay).coerceAtLeast(0.0001f)
            val off = it.androcalcio.engine.Effetto.scarto(effetto, tVolo, lungEffetto) * 0.6f
            dx = -ay / l * off; dy = ax / l * off
        }
        if (!arrivata) return
        x += dx; y += dy; dx = 0f; dy = 0f; volo = false
        if (!passaggio) {
            stX = x; stY = y; stZ = z
            val s = scenaTiro
            if (s != null && s.esito == it.androcalcio.engine.ScenaTiro.Esito.PARATA) {
                if (s.tiratoreId != 0L && !it.androcalcio.engine.Portieri.trattiene(s)) { Lancio.respinta(vera, s.casa, it.androcalcio.engine.Portieri.lato(s)); libera = true }
            } else if (s != null && (mira.x > 1f || mira.x < 0f)) libera = true      // in rete o fuori: continua finché rete, prato o cartelloni la fermano
            possessore = -1; ricevente = -1; fine?.complete(Unit); fine = null
            return
        }
        var chiPrende = ricevente
        duello?.let { dA ->
            if (dA.tipo == it.androcalcio.engine.Duelli.Tipo.AEREO && !dA.risolto && dA.att == ricevente) {
                dA.risolto = true
                recupero = it.androcalcio.engine.Duelli.scritta(dA.tipo, dA.esito) to Offset(x, y); recuperoT = 0f
                if (dA.esito == it.androcalcio.engine.Duelli.Esito.RUBATA) { chiPrende = dA.dif; persa = true }
            }
        }
        if (persaAlArrivo) { persa = true; persaAlArrivo = false }
        possessore = chiPrende; ricevente = -1
        chiudi()
    }
}

private const val CONTATTO_RINVIO = 0.4286f
/** Il portiere lascia la palla a questo punto del rinvio. */
private const val LASCIA = 0.22f
/** Secondi di carica della gamba prima di un passaggio. */
private const val CARICA_PASSA = 0.17f

private typealias TG = it.androcalcio.engine.TipoGol.Tipo

/** Quota della palla (1 = 6 m) quando la colpisce il tiratore: misurata sulle mosse: testa 2 m, rovesciata 2,1 m, al volo mezzo metro. */
private fun quotaColpo(t: TG?): Float = when (t) {
    TG.TESTA -> 0.325f; TG.ROVESCIATA -> 0.353f; TG.SFORBICIATA -> 0.353f; TG.TUFFO_TESTA -> 0.20f
    TG.VOLEE -> 0.085f; TG.TACCO -> 0.05f; else -> 0f
}

/**
 * Palla animata: la porta e se la passa la squadra in possesso. Negli episodi segue il percorso dell'azione
 * (passaggi ai compagni, conduzione, tiro); negli altri minuti c'è una conduzione e un passaggio.
 * `scia` è il tragitto da disegnare, `quota` l'altezza (0 rasoterra, 1 alta), `inVolo` dice se la palla sta viaggiando.
 */
class PallaAnimata(
    val x: Float, val y: Float, val attacco: Boolean?, val scia: List<Offset> = emptyList(),
    val quota: Float = 0f, val inVolo: Boolean = false, val sim: PallonePista? = null
)

@Composable
fun rememberPalla(
    events: List<it.androcalcio.engine.MatchEvent>, minuto: Int, possessoCasa: Int, veloce: Boolean,
    hf: it.androcalcio.engine.Formation, af: it.androcalcio.engine.Formation,
    fattoreTempo: Float = 1f,  // > 1 con pioggia, neve o prato pesante: la palla corre meno
    terreno: it.androcalcio.engine.PallaFisica.Terreno = it.androcalcio.engine.PallaFisica.NORMALE,  // fisica: prato e tempo
    vento: it.androcalcio.engine.Vento.Stato = it.androcalcio.engine.Vento.CALMO,  // fisica, passo 2: spinge la palla alta
    arbitro: it.androcalcio.engine.Disciplina.Arbitro = it.androcalcio.engine.Disciplina.Arbitro("Arbitro", 2, 2),  // fisica, passo 4: verdetto sui falli
    inPausa: Boolean = false,  // partita in pausa: il gioco continuo si ferma (finisce solo il gesto in corso)
    scalaTempo: Float = 1f,    // velocità dell'animazione (×½ = 0,5 … ×4 = 4): le pause si accorciano o si allungano
    onAzione: (Boolean) -> Unit = {},  // azione in corso: l'orologio della partita aspetta che finisca (Marco 07/12)
    partenza: Offset? = null,          // replay: la palla parte da qui (primo punto dell'azione), non dal centro
    tattiche: Pair<it.androcalcio.engine.Interpretazione.Squadra, it.androcalcio.engine.Interpretazione.Squadra>? = null   // 24/12: giocate secondo lo stile del mister
): PallaAnimata {
    val scalaOra = androidx.compose.runtime.rememberUpdatedState(scalaTempo)
    suspend fun aspetta(ms: Long) = PausaVera.aspetta((ms / scalaOra.value.coerceAtLeast(0.25f)).toLong())
    val sim = remember { PallonePista() }
    sim.terreno = terreno
    sim.vento = vento
    sim.arbitro = arbitro
    val pausaOra = androidx.compose.runtime.rememberUpdatedState(inPausa)
    val tatticheOra = androidx.compose.runtime.rememberUpdatedState(tattiche)
    val scia = remember { androidx.compose.runtime.mutableStateListOf<Offset>() }
    var attacco by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Boolean?>(null) }
    var inAzione by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var inVolo by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }   // la palla sta viaggiando: la scia arriva fino a lei
    val idx = events.indexOfLast { it.percorso.isNotEmpty() }
    val ultimo = events.getOrNull(idx)
    // Velocità della palla come ISS a ×1 (Marco 07/12): passaggio ~25 m/s, tiro ~35 m/s (prima ~115 e ~60).
    // Il tempo di gioco (scalaTempo) è applicato da MangaPitch a tutto: qui solo le velocità di base.
    val ritmo = if (veloce) 10f else 1f / fattoreTempo
    val azioneOra = androidx.compose.runtime.rememberUpdatedState(onAzione)
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { azioneOra.value(false) } }

    LaunchedEffect(idx) {
        val e = ultimo ?: return@LaunchedEffect
        sim.gestoAlVolo = null; sim.nessunAtteso()
        if (partenza != null) { sim.posa(partenza); while (!sim.pronta) delay(16) }
        sim.contrasti = false; sim.persa = false; sim.inizioRecita(!veloce)
        inAzione = true; azioneOra.value(true); attacco = e.home
        try {
        val sq = if (e.home) 0..10 else 11..21
        val rnd = java.util.Random(e.minute * 17L + idx)
        scia.clear(); scia.add(Offset(sim.x, sim.y))
        inVolo = true
        // Tipo di conclusione (07/12): lo stesso della telecronaca e della scritta GOAL
        val tipo = if (veloce) null else it.androcalcio.engine.TipoGol.di(e)
        sim.fuoriDaiPali = if (tipo == TG.DA_CENTROCAMPO) (if (e.home) 11 else 0) else -1
        sim.golSuRigore = e.text.contains("Rigore") || e.text.contains("rigore")
        val piazzato = when {
            e.text.contains("Rigore") -> "RIGORE"
            e.text.contains("Calcio d'angolo") -> "CALCIO D'ANGOLO"
            e.text.contains("Punizione") -> "PUNIZIONE"
            else -> null
        }
        if (piazzato != null && !veloce && e.percorso.size >= 2) {
            // Calcio piazzato (lavoro 7): palla ferma sul punto, barriera sulle punizioni, poi cross o tiro diretto
            val (sx, sy) = e.percorso.first()
            if (piazzato == "PUNIZIONE") sim.preparaBarriera(Offset(sx, sy), !e.home)
            if (piazzato != "CALCIO D'ANGOLO") sim.piazzato = e.home
            // Fisica, passo 4: chi ha subito il fallo è a terra (non il battitore: si prende il secondo più vicino)
            if (piazzato != "CALCIO D'ANGOLO") sim.cadeVicino(e.home, Offset(sx, sy), it.androcalcio.engine.Contrasto.cadutaFallo(piazzato == "RIGORE", it.androcalcio.engine.TipoGol.seme(e) + 17), 1)
            val tira = if (piazzato != "CALCIO D'ANGOLO" && e.percorso.size < 3) sim.ids.indexOf(e.playerId) else -1
            sim.ferma(piazzato, Offset(sx, sy), batte = e.home, chiBatte = if (tira > 0 && tira % 11 != 0) tira else -1, distanza = if (tira > 0) 3.9f else 0.9f, durata = when (piazzato) { "RIGORE" -> 2.4f; "PUNIZIONE" -> it.androcalcio.engine.Barriera.DURATA; else -> 1.8f })
            scia.clear(); scia.add(Offset(sim.x, sim.y))
            if ((piazzato == "CALCIO D'ANGOLO" || piazzato == "PUNIZIONE") && tipo != TG.OLIMPICO) for (k in 1 until e.percorso.lastIndex) {
                val (px, py) = e.percorso[k]
                // Schemi (miglioria 7): tocco corto rasoterra, oppure cross alto in area dove qualcuno salta di testa
                val lontanoDallaPorta = (if (e.home) 1f - px else px) > 0.14f   // "al limite": palla rasoterra fuori area
                val corto = hypot(px - sim.x, (py - sim.y) * 0.65f) < 0.12f || lontanoDallaPorta
                // Effetto (fisica, passo 3): l'angolo e il cross da punizione sono quasi sempre a giro
                val giro = if (corto) it.androcalcio.engine.Effetto.NESSUNO else it.androcalcio.engine.Effetto.scegli(if (piazzato == "CALCIO D'ANGOLO") it.androcalcio.engine.Effetto.Contesto.ANGOLO else it.androcalcio.engine.Effetto.Contesto.CROSS,
                    if (e.home) 1f - px else px, it.androcalcio.engine.TipoGol.seme(e) + 977 * k)
                if (corto) sim.tira(Offset(px, py), 0.2f * ritmo, 0f) else sim.tira(Offset(px, py), 0.2f * ritmo, 1f, 0f, giro,
                    arrivo = if (k == e.percorso.lastIndex - 1 && tipo?.aereo == true) quotaColpo(tipo) * 6f else 0f)   // cade sulla testa o sul piede di chi colpisce
                scia.add(Offset(sim.x, sim.y))
            }
            val esito = it.androcalcio.engine.ScenaTiro.esitoDi(e.type)
            var (ax, ay) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
            if (piazzato == "RIGORE" && esito != it.androcalcio.engine.ScenaTiro.Esito.FUORI) ay = 0.5f + (e.percorso.last().second - 0.5f) * 0.6f
            // Piazzati giocabili (Marco 09/12): la punizione va sul lato scelto
            val mira = if (piazzato == "PUNIZIONE") it.androcalcio.engine.PiazzatiGiocabili.daTesto(e.text) else null
            if (mira != null && esito != it.androcalcio.engine.ScenaTiro.Esito.FUORI) ay = when (mira.first) { 0 -> 0.455f; 1 -> 0.5f; else -> 0.545f }
            when {
                // Gol olimpico: dalla bandierina dritto in porta, palla a giro sul primo palo
                tipo == TG.OLIMPICO -> sim.calcia(e.home, esito, Offset(ax, if (sim.y < 0.5f) 0.47f else 0.53f), 0.3f * ritmo, 0.55f, e.playerId, tipo, 0f,
                    it.androcalcio.engine.Effetto.Colpo(it.androcalcio.engine.Effetto.Tipo.GIRO, (if (e.home) 1f else -1f) * (if (sim.y < 0.5f) -1f else 1f), 1.15f))
                // Cucchiaio: palla lenta e alta al centro, il portiere è già tuffato
                tipo == TG.CUCCHIAIO -> sim.calcia(e.home, esito, Offset(ax, 0.5f), 0.17f * ritmo, 0.4f, e.playerId, tipo)
                // Angolo: colpo dall'aria sul cross (testa, al volo, rovesciata...)
                (piazzato == "CALCIO D'ANGOLO" || (piazzato == "PUNIZIONE" && e.percorso.size >= 3)) && tipo?.aereo == true ->
                    sim.calcia(e.home, esito, Offset(ax, ay), 0.33f * ritmo, 0f, e.playerId, tipo, quotaColpo(tipo))
                else -> sim.calcia(e.home, esito, Offset(ax, ay), 0.35f * ritmo, if (piazzato == "PUNIZIONE" && e.percorso.size < 3) 0.7f else 0f, e.playerId,
                    tipo ?: TG.RASOTERRA, 0f,
                    // Effetto (fisica, passo 3): punizione diretta a giro o a foglia morta (il rigore resta secco)
                    if (piazzato == "PUNIZIONE" && e.percorso.size < 3 && mira != null && !mira.second) it.androcalcio.engine.Effetto.NESSUNO   // tiro secco scelto
                    else if (piazzato == "PUNIZIONE" && e.percorso.size < 3) it.androcalcio.engine.Effetto.scegli(it.androcalcio.engine.Effetto.Contesto.PUNIZIONE, if (e.home) 1f - sx else sx, it.androcalcio.engine.TipoGol.seme(e) + 313)
                        .let { c -> if (mira != null && c.tipo == it.androcalcio.engine.Effetto.Tipo.NESSUNO) it.androcalcio.engine.Effetto.Colpo(it.androcalcio.engine.Effetto.Tipo.GIRO) else c }   // a giro scelto
                    else it.androcalcio.engine.Effetto.NESSUNO)
            }
            scia.add(Offset(sim.x, sim.y))
            aspetta(1400L)   // si vede la palla in rete (o la parata) dalla telecamera dietro il tiratore
            sim.piazzato = null
        } else {
        // chi conclude va per tempo dove riceverà l'ultimo passaggio
        val chiConclude = if (veloce) -1 else sim.ids.indexOf(e.playerId)
        val alVolo = tipo != null && (tipo.aereo || tipo == TG.TACCO)
        if (!veloce && e.playerId != 0L) (if (alVolo) e.percorso.last() else e.percorso.getOrNull(e.percorso.lastIndex - 1))?.let { q -> sim.aspetta(e.playerId, Offset(q.first, q.second)) }
        if (sim.possessore !in sq) { sim.passa(sq, Offset(sim.x, sim.y), 0.24f * ritmo); scia.add(Offset(sim.x, sim.y)) }
        e.percorso.forEachIndexed { i, (px, py) ->
            val pt = Offset(px, py)
            if (i < e.percorso.lastIndex) {
                val lungo = hypot(pt.x - sim.x, (pt.y - sim.y) * 0.55f) > 0.30f
                val distPt = if (e.home) 1f - pt.x else pt.x
                sim.passa(sq, pt, 0.24f * ritmo, if (lungo) 1f else 0f, 0f,
                    if (lungo && distPt < 0.22f && !veloce) it.androcalcio.engine.Effetto.scegli(it.androcalcio.engine.Effetto.Contesto.CROSS, distPt, it.androcalcio.engine.TipoGol.seme(e) + 59 * i) else it.androcalcio.engine.Effetto.NESSUNO,
                    preferito = if (!alVolo && i == e.percorso.lastIndex - 1) chiConclude else -1)
            } else {
                val esito = it.androcalcio.engine.ScenaTiro.esitoDi(e.type)
                val porta = if (e.home) 1f else 0f
                val av = if (e.home) 1f else -1f
                // 25/12: niente tiri da centrocampo. Se la palla è ancora lontana la squadra la gioca fino al punto del tiro
                if (!veloce && tipo?.aereo != true && tipo != TG.DA_CENTROCAMPO && kotlin.math.abs(porta - sim.x) > it.androcalcio.engine.Conclusioni.MASSIMA + 0.02f) {
                    sim.passa(sq, pt, 0.24f * ritmo, preferito = chiConclude); scia.add(Offset(sim.x, sim.y))
                }
                when {
                    tipo == null -> {
                        if (!veloce) sim.porta(pt, 0.04f, 1.8f)
                        val (ax, ay) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
                        scia.add(Offset(sim.x, sim.y))
                        sim.calcia(e.home, esito, Offset(ax, ay), 0.33f * ritmo, if (rnd.nextFloat() < 0.25f) 0.5f else 0f, e.playerId,
                            TG.RASOTERRA, 0f,
                            if (veloce) it.androcalcio.engine.Effetto.NESSUNO else it.androcalcio.engine.Effetto.scegli(it.androcalcio.engine.Effetto.Contesto.TIRO, it.androcalcio.engine.TipoGol.distanza(e), it.androcalcio.engine.TipoGol.seme(e) + 7))
                    }
                    tipo.aereo || tipo == TG.TACCO -> {
                        // Cross dal fondo (se l'azione non arriva già dalla fascia), poi il colpo senza far toccare terra
                        if (!it.androcalcio.engine.TipoGol.daCross(e)) {
                            sim.passa(sq, Offset(porta - av * 0.09f, if (sim.y < 0.5f) 0.12f else 0.88f), 0.24f * ritmo); scia.add(Offset(sim.x, sim.y))
                            if (!veloce) sim.porta(Offset(porta - av * 0.07f, sim.y), 0.02f, 0.8f)
                        }
                        val basso = tipo == TG.TUFFO_TESTA || tipo == TG.TACCO
                        sim.gestoAlVolo = if (veloce) null else it.androcalcio.engine.ScenaTiro.gesto(tipo)
                        sim.passa(sq, pt, 0.2f * ritmo, if (basso) 0.2f else 0.85f, quotaColpo(tipo), preferito = chiConclude); sim.gestoAlVolo = null; sim.nessunAtteso(); scia.add(Offset(sim.x, sim.y))
                        val (ax, ay) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
                        sim.calcia(e.home, esito, Offset(ax, ay), (if (tipo == TG.TESTA || tipo == TG.TACCO) 0.27f else 0.36f) * ritmo, 0f, e.playerId, tipo, quotaColpo(tipo))
                    }
                    tipo == TG.RIBATTUTA -> {
                        // Primo tiro respinto dal portiere, la palla resta in area e il marcatore la ribatte in rete
                        if (!veloce) sim.porta(pt, 0.04f, 1.2f)
                        val (px, py) = it.androcalcio.engine.ScenaTiro.bersaglio(it.androcalcio.engine.ScenaTiro.Esito.PARATA, e.home, sim.y, Vista3D.attiva)
                        sim.calcia(e.home, it.androcalcio.engine.ScenaTiro.Esito.PARATA, Offset(px, py), 0.33f * ritmo, 0f, 0L)
                        scia.add(Offset(sim.x, sim.y))
                        sim.tira(Offset(porta - av * 0.09f, 0.5f + (rnd.nextFloat() - 0.5f) * 0.16f), 0.16f * ritmo, 0.15f)
                        scia.add(Offset(sim.x, sim.y))
                        val (ax, ay) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
                        sim.calcia(e.home, esito, Offset(ax, ay), 0.33f * ritmo, 0f, e.playerId, tipo)
                    }
                    tipo == TG.DRIBBLING -> {
                        // Punta il portiere, lo salta di lato e appoggia a porta vuota
                        if (!veloce) sim.porta(Offset(porta - av * 0.07f, 0.5f), 0.02f, 1.6f)
                        val lato = if (sim.y < 0.5f) -1f else 1f
                        if (!veloce) sim.porta(Offset(porta - av * 0.035f, 0.5f + lato * 0.09f), 0.015f, 0.9f)
                        val (ax, _) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
                        scia.add(Offset(sim.x, sim.y))
                        sim.calcia(e.home, esito, Offset(ax, 0.5f + lato * 0.02f), 0.2f * ritmo, 0f, e.playerId, tipo)
                    }
                    else -> {
                        // Da fuori e a giro: due passi palla al piede e si calcia; pallonetto: palla lenta e alta; tap-in: fin sotto porta
                        val vicino = tipo == TG.TAP_IN
                        if (!veloce) sim.porta(if (vicino) Offset(porta - av * 0.045f, 0.5f + (pt.y - 0.5f) * 0.3f) else pt, 0.03f, 1.8f)
                        val (ax, ay) = it.androcalcio.engine.ScenaTiro.bersaglio(esito, e.home, sim.y, Vista3D.attiva)
                        scia.add(Offset(sim.x, sim.y))
                        val (v, h) = when (tipo) {
                            TG.PALLONETTO -> 0.2f to 0.75f
                            TG.DA_CENTROCAMPO -> 0.3f to 0.95f
                            TG.DA_FUORI -> 0.42f to 0.3f
                            TG.A_GIRO -> 0.33f to 0.35f
                            TG.TAP_IN -> 0.2f to 0f
                            else -> 0.33f to (if (rnd.nextFloat() < 0.25f) 0.5f else 0f)
                        }
                        // Effetto (fisica, passo 3): il "tiro a giro" gira davvero (si apre verso l'esterno e rientra); da fuori ogni tanto pure
                        val colpo = when {
                            veloce -> it.androcalcio.engine.Effetto.NESSUNO
                            tipo == TG.A_GIRO -> it.androcalcio.engine.Effetto.Colpo(it.androcalcio.engine.Effetto.Tipo.GIRO, av * (if (sim.y < 0.5f) -1f else 1f), 1.1f)
                            tipo == TG.DA_FUORI -> it.androcalcio.engine.Effetto.scegli(it.androcalcio.engine.Effetto.Contesto.TIRO, it.androcalcio.engine.TipoGol.distanza(e), it.androcalcio.engine.TipoGol.seme(e) + 11)
                            else -> it.androcalcio.engine.Effetto.NESSUNO
                        }
                        sim.calcia(e.home, esito, Offset(ax, ay), v * ritmo, h, e.playerId, tipo, 0f, colpo)
                    }
                }
            }
            scia.add(Offset(sim.x, sim.y))
        }
        }
        if (!veloce) aspetta(900L)   // si vede il pallone in rete (o la parata) prima dell'esultanza
        inVolo = false
        aspetta(if (veloce) 300L else 600L)   // la traiettoria resta visibile un attimo dopo il tiro; la squadra resta alta
        scia.clear()
        attacco = null
        // Portiere (lavoro 6): dopo la parata tiene la palla e rinvia; dopo il tiro fuori, rimessa dal fondo
        if (!veloce && (e.type == EventType.SAVE || e.type == EventType.MISS)) {
            val difCasa = !e.home
            if (e.type == EventType.SAVE) { sim.alPortiere(difCasa, "PRESA DEL PORTIERE"); aspetta(1300L) }
            else { sim.ferma("RIMESSA DAL FONDO", sim.puntoFondo(difCasa), 2.6f, chiBatte = if (difCasa) 0 else 11, distanza = 0.42f); sim.alPortiere(difCasa, null); aspetta(400L) }
            while (pausaOra.value) delay(150)
            sim.rinvio(difCasa, e.type == EventType.SAVE && rnd.nextFloat() < 0.4f, 0.2f * ritmo)
        }
        // Dopo il gol (decisione di Marco 07/12): finita l'esultanza la palla torna al centro e batte chi ha subito
        if (e.type == EventType.GOAL && !veloce) {
            delay(1500)                              // la partita va in pausa per esultanza e replay
            while (pausaOra.value) delay(150)
            // Lavoro 100: tutti tornano nella loro metà in formazione, poi batte chi ha subito
            sim.batteCasa = !e.home
            sim.ferma(it.androcalcio.engine.CalcioInizio.TESTO, Offset(0.5f, 0.5f), (sim.tempoRientro(!e.home, RIENTRO) * 1.15f + 1f).coerceIn(2f, 9f), batte = !e.home)
            sim.passa(if (e.home) 11..21 else 0..10, Offset(if (e.home) 0.56f else 0.44f, 0.5f), 0.2f * ritmo)
        }
        } finally {
            // sempre, anche se l'azione viene interrotta da un evento nuovo: il gioco continuo deve ripartire
            sim.inizioRecita(false); sim.gestoAlVolo = null; sim.nessunAtteso(); sim.fuoriDaiPali = -1
            inAzione = false; azioneOra.value(false)
        }
    }
    // Riparte anche appena finisce un'azione (prima aspettava il minuto dopo, e se l'azione moriva non ripartiva più)
    LaunchedEffect(minuto, inAzione) {
        if (inAzione) return@LaunchedEffect
        val rnd = java.util.Random(minuto * 131L + possessoCasa)
        var casaPalla = if (sim.possessore in 0..21) sim.possessore < 11 else rnd.nextInt(100) < possessoCasa
        scia.clear()
        // Gioco continuo per tutto il minuto (si ferma da solo al minuto dopo o quando parte un'azione del motore):
        // conduzione breve e passaggio, soprattutto in avanti; contrasti e intercetti possono cambiare il possesso.
        var giri = 0; var appenaPresa = false
        while (!inAzione) {
            while (pausaOra.value || sim.fermo != null) delay(150)   // pausa, o gioco fermo per fischio e soccorsi
            val sq = if (casaPalla) 0..10 else 11..21
            attacco = casaPalla
            sim.contrasti = !veloce; sim.persa = false
            if (sim.possessore !in sq) sim.passa(sq, Offset(sim.x, sim.y), 0.2f * ritmo)
            // la giocata la decide lo stile del mister, se chi ha la palla lo sa interpretare
            val squadra = tatticheOra.value?.let { t -> if (casaPalla) t.first else t.second }
            val gioco = it.androcalcio.engine.Interpretazione.scelta(rnd, sim.x, sim.y, casaPalla, squadra, squadra?.gradi?.getOrNull(sim.possessore % 11) ?: 0.5f, appenaPresa, sim.possessore % 11)
            squadra?.segna(sim.possessore % 11, gioco.seguita)
            appenaPresa = false
            if (!sim.persa && !veloce) {
                sim.porta(Offset(gioco.metaX, gioco.metaY), 0.03f, gioco.durata)
            }
            if (!sim.persa) {
                val mira = Offset(gioco.miraX, gioco.miraY)
                scia.clear(); scia.add(Offset(sim.x, sim.y)); inVolo = true
                sim.passa(sq, mira, 0.2f * ritmo, if (gioco.lungo) 0.6f else 0f)
                inVolo = false
            }
            // palla persa (contrasto o intercetto): ora attacca l'altra squadra
            if (sim.possessore in 0..21) { appenaPresa = casaPalla != (sim.possessore < 11); casaPalla = sim.possessore < 11 }
            giri++
            if (veloce && giri >= 1) break
            aspetta(60)   // sempre una pausa minima: niente giri a vuoto se un comando torna subito
        }
        sim.contrasti = false
    }
    // Fischio dell'arbitro: fuorigioco, fallo con cartellino, infortunio. Il gioco si ferma, poi riparte con la palla all'altra squadra
    val iFischio = events.indexOfLast { it.type in setOf(EventType.OFFSIDE, EventType.YELLOW,
        EventType.RED, EventType.INJURY, EventType.VAR) }
    LaunchedEffect(iFischio) {
        val e = events.getOrNull(iFischio) ?: return@LaunchedEffect
        if (iFischio < 0 || e.minute < minuto - 1) return@LaunchedEffect   // eventi vecchi (schermata riaperta): niente fischio
        val testo = when (e.type) {
            EventType.OFFSIDE -> "FUORIGIOCO"
            EventType.YELLOW -> "FALLO · GIALLO"
            EventType.RED -> "FALLO · ROSSO"
            EventType.VAR -> "VAR · L'ARBITRO RIVEDE AL MONITOR"
            else -> "GIOCO FERMO · INFORTUNIO"
        }
        val dove = if (e.x != 0.5f || e.y != 0.5f) Offset(e.x, e.y) else null
        sim.contrasti = false; scia.clear(); inVolo = false
        // Fisica, passo 4: chi subisce il fallo cade (la palla andrà alla sua squadra)
        if (!veloce && (e.type == EventType.YELLOW || e.type == EventType.RED))
            sim.cadeVicino(!e.home, dove ?: Offset(sim.x, sim.y), it.androcalcio.engine.Contrasto.cadutaFallo(e.type == EventType.RED, it.androcalcio.engine.TipoGol.seme(e) + 31))
        sim.ferma(testo, dove, if (veloce) 0.4f else when (e.type) {
            EventType.INJURY -> it.androcalcio.engine.Soccorsi.tempi(sim.y).fermo
            EventType.VAR -> 6.5f
            else -> 2.5f
        }, batte = if (e.type == EventType.VAR) null else !e.home)
        // Punizione o rimessa: la palla va alla squadra che ha subito il fallo (o che difendeva sul fuorigioco)
        val chi = if (e.type == EventType.OFFSIDE) !e.home else !e.home
        sim.passa(if (chi) 0..10 else 11..21, Offset(sim.x, sim.y), 0.2f * ritmo)
    }
    // Colpi leggeri (a terra 3 secondi, poi zoppica) e infortuni gravi (barella e medici)
    val iColpo = events.indexOfLast { (it.type == EventType.COMMENTO && it.text.startsWith(COLPO)) ||
        it.type == EventType.INJURY }
    LaunchedEffect(iColpo) {
        val e = events.getOrNull(iColpo) ?: return@LaunchedEffect
        if (e.minute < minuto - 1 || veloce) return@LaunchedEffect
        val maglia = if (e.home) Color(0xFF2F6BFF) else Color(0xFFFF8A1E)
        when {
            // Grave: il giocatore è già uscito dalla formazione; la scena parte dove c'è la palla (il fischio la ferma lì)
            e.type == EventType.INJURY -> sim.soccorri(e.playerId, Offset(sim.x, sim.y), it.androcalcio.engine.Soccorsi.Caso.GRAVE, maglia)
            // Sembra grave (1 su 3, solo grafica): gioco fermo, barella, fuori e poi rientra al cenno dell'arbitro
            // 26/12: un tuo giocatore con un infortunio da valutare resta a terra e basta, poi decidi tu
            !e.text.contains("entrano i medici") && !e.text.contains("peggiorato") && it.androcalcio.engine.Soccorsi.sembraGrave(e.minute, e.playerId) -> {
                sim.soccorri(e.playerId, null, it.androcalcio.engine.Soccorsi.Caso.SEMBRA_GRAVE, maglia)
                sim.contrasti = false; scia.clear(); inVolo = false
                sim.ferma("GIOCO FERMO · SOCCORSI", null, it.androcalcio.engine.Soccorsi.tempi(sim.soccorso?.punto?.y ?: sim.y).fermo, batte = !e.home)
                sim.passa(if (!e.home) 0..10 else 11..21, Offset(sim.x, sim.y), 0.2f * ritmo)
            }
            else -> sim.colpo(e.playerId)
        }
    }
    val tragitto = if (inVolo) scia.toList() + Offset(sim.x + sim.dx, sim.y + sim.dy) else scia.toList()
    return PallaAnimata(sim.x + sim.dx, sim.y + sim.dy, attacco, tragitto, sim.z, inVolo, sim)
}

/** Il colore come numero ARGB, per i calcoli del motore. */
internal fun Color.argb(): Long = toArgb().toLong() and 0xFFFFFFFFL


/** Luce del settore nel 2D (zitti o tesi = più scuro). */
private fun Color.conLuce2D(k: Float): Color = if (k >= 0.999f) this else Color(red * k, green * k, blue * k, alpha)
