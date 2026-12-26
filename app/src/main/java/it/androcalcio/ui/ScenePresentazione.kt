package it.androcalcio.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Intro83K
import it.androcalcio.engine.PrimaDelFischio
import it.androcalcio.ui.components.Avatar
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.FlagBox
import it.androcalcio.ui.components.Hud3D
import it.androcalcio.ui.components.LocalAvatarModificati
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.Text

private fun qx(x: Float) = (x + 52.5f) / 105f
private fun qy(z: Float) = (34f - z) / 68f
private const val FUORI = -0.9f
private val Oro = Color(0xFFFFD54A)

/**
 * Dopo l'ingresso e la foto (26/12, richiesta di Marco): le stelle delle due squadre una accanto all'altra, poi gli allenatori davanti
 * alla loro panchina con le ultime cinque partite, la posizione in campionato e la fama. Un tocco passa avanti.
 */
@Composable
internal fun PresentazioneSquadre(info: AndrocalcioViewModel.LiveInfo, onFine: () -> Unit) {
    val m = info.m; val fine by rememberUpdatedState(onFine)
    var fase by remember { mutableIntStateOf(0) }              // 0 stelle, 1 allenatore di casa, 2 allenatore ospite
    val casa = remember(m) { PrimaDelFischio.stella(m.xiH) }; val ospite = remember(m) { PrimaDelFischio.stella(m.xiA) }
    fun avanti() { if (fase < 2) fase++ else fine() }
    val moderno = StilePartita.in83K; val t = secondiScena(fase)
    val dritto = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    if (t > (if (fase == 0) PrimaDelFischio.STELLE else PrimaDelFischio.ALLENATORE)) LaunchedEffect(fase) { avanti() }
    AscoltaController(tutto = true) { b, giu -> if (giu && b == it.androcalcio.engine.Comandi.Tasto.A) avanti(); true }
    androidx.compose.runtime.DisposableEffect(moderno) { if (moderno) StilePartita.scenaSopra++; onDispose { if (moderno) StilePartita.scenaSopra-- } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0A1440), Color(0xFF05070F)))).clickable { avanti() }) {
        if (moderno) Scena(info, casa, ospite, fase, t, dritto)
        val k = ((t - 0.3f) / 0.4f).coerceIn(0f, 1f)
        if (fase == 0) {
            Titolone("LE STELLE", if (dritto) 30 else 24, Modifier.align(Alignment.TopCenter).padding(top = if (dritto) 40.dp else 10.dp))
            Text("VS", Modifier.align(Alignment.Center).alpha(k), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
            Row(Modifier.align(if (dritto || moderno) Alignment.BottomCenter else Alignment.Center).fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = if (dritto) 56.dp else 26.dp).alpha(k),
                horizontalArrangement = Arrangement.SpaceBetween) {
                casa?.let { CartaStella(it, m.home, Modifier.weight(1f, fill = false), k) }
                Spacer(Modifier.width(10.dp))
                ospite?.let { CartaStella(it, m.away, Modifier.weight(1f, fill = false), k) }
            }
        } else {
            val h = fase == 1
            Titolone("GLI ALLENATORI", if (dritto) 26 else 22, Modifier.align(Alignment.TopCenter).padding(top = if (dritto) 40.dp else 10.dp))
            CartaAllenatore(if (h) m.home else m.away, if (h) info.pre.allenatoreCasa else info.pre.allenatoreOspiti, if (h) info.pre.stileCasa else info.pre.stileOspiti,
                if (h) info.pre.casa else info.pre.ospiti,
                Modifier.align(if (dritto) Alignment.BottomCenter else if (moderno) Alignment.CenterEnd else Alignment.Center)
                    .padding(bottom = if (dritto) 60.dp else 0.dp, end = if (dritto || !moderno) 0.dp else 30.dp).alpha(k))
        }
        Text("Tocca per continuare", Modifier.align(Alignment.BottomCenter).padding(bottom = if (dritto) 18.dp else 5.dp), color = Color(0xFFDDDDDD), fontSize = 12.sp)
    }
}

@Composable
private fun Scena(info: AndrocalcioViewModel.LiveInfo, casa: Player?, ospite: Player?, fase: Int, t: Float, dritto: Boolean) {
    val m = info.m; val mappa = LocalAvatarModificati.current
    val v = remember(m, mappa) { Vestiti(m.home, m.away, mappa) }
    val hud = remember(m) { Hud3D(m.home, m.away, 0, 0, "", "", stemmi = false) }
    // sempre le stesse persone: chi non serve aspetta fuori dallo stadio, così il motore non ricarica la formazione
    val stelle = listOf(true, false).map { c ->
        val p = PrimaDelFischio.posto(c, dritto)
        v.omino(if (c) casa else ospite, 0, c, if (fase == 0) qx(p[0]) else FUORI, qy(p[1]), PrimaDelFischio.gesto(c, t), (t * 0.22f + if (c) 0f else 0.4f) % 1f, Intro83K.angolo(p[2], p[3]))
    }
    val panchine = listOf(true, false).flatMap { c ->
        val qui = fase == (if (c) 1 else 2); val a = PrimaDelFischio.allenatore(c); val id0 = if (c) -1000L else -1020L
        val tuta = if (c) Color(0xFF2448B8) else Color(0xFF2B2B33); val centro = it.androcalcio.engine.Panchina.centro(c)
        val maglia = (if (c) v.colori.first else v.colori.second).first
        fun chi(id: Long, x: Float, z: Float, col: Color, pelle: Long, mossa: String?, k: Float, seduto: Boolean = false) =
            Omino3D(if (qui) qx(x) else FUORI, qy(z), col, Color.White, col, Color(pelle), Color(if (id == -1000L) 0xFFB4B6C0 else 0xFF2A1F14), c, id = id, scarpe = Color.White,
                mossa = mossa, mossaK = k, seduto = seduto, verso = Intro83K.angolo(0f, 1f))
        listOf(chi(id0, a[0], a[1], tuta, 0xFFEFB58E, if (t < 2.8f) "conserte" else if (c) "indica" else "applauso", (t * (if (t < 2.8f) 0.22f else 0.7f)) % 1f)) +
            (0 until it.androcalcio.engine.Panchina.SEDUTI).map { i -> chi(id0 - 1 - i, centro - 2.6f + i * 1.3f, -36.35f, maglia, listOf(0xFFF1C9A0, 0xFFC68B5E, 0xFF8D5A3B)[i % 3], null, 0f, true) }
    }
    Campo3D(stelle + panchine, Offset(FUORI, 0.5f), qx(if (fase == 0) 0f else it.androcalcio.engine.Panchina.centro(fase == 1) + 0.6f), qy(if (fase == 0) -9.0f else -34.4f), 0f,
        Modifier.fillMaxSize(), riempi = true, hud = hud, proporzioniIss = false, sera = true, guardano = false,
        cinepresa = if (fase == 0) PrimaDelFischio.cineStelle(t, dritto) else PrimaDelFischio.cineAllenatore(fase == 1, t, dritto))
}

/** Scheda della stella: disegno nostro coi colori del club. */
@Composable
private fun CartaStella(p: Player, squadra: Team, modifier: Modifier, k: Float) {
    val c1 = Color(squadra.colorPrimary); val forma = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
    Column(modifier.widthIn(max = 210.dp).scale(1.15f - 0.15f * k).background(Brush.verticalGradient(listOf(Color(0xF2141A33), c1.copy(alpha = 0.92f), Color(0xF20A0E1E))), forma)
        .border(2.dp, Oro, forma).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${p.overall}", color = Oro, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Avatar(p.name, 46.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) { Crest(squadra, 24.dp); FlagBox(p.nationality, Modifier.width(22.dp).height(15.dp)) }
        }
        androidx.compose.material3.Text(p.name.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val voci = if (p.role == "P") listOf("Parate" to p.gm, "Qualità" to p.qu, "Velocità" to p.ve) else if (p.role == "D") listOf("Entrate" to p.en, "Passaggio" to p.pa, "Velocità" to p.ve)
            else listOf("Tiro" to p.ti, "Dribbling" to p.dr, "Velocità" to p.ve)
        voci.forEach { (n, x) ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(n, Modifier.width(66.dp), color = Color(0xFFE0E4F4), fontSize = 11.sp, maxLines = 1)
                Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x44FFFFFF))) { Box(Modifier.fillMaxHeight().fillMaxWidth((x / 99f * k).coerceIn(0.02f, 1f)).background(Oro)) }
                Text(" $x", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Scheda dell'allenatore: ultime cinque, posizione, fama. */
@Composable
private fun CartaAllenatore(squadra: Team, nome: String, stile: String, d: AndrocalcioViewModel.Momento, modifier: Modifier) {
    val c1 = Color(squadra.colorPrimary); val forma = CutCornerShape(topStart = 20.dp, bottomEnd = 20.dp)
    Column(modifier.width(300.dp).background(Brush.verticalGradient(listOf(Color(0xF2141A33), c1.copy(alpha = 0.90f), Color(0xF20A0E1E))), forma).border(2.dp, Oro, forma).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Crest(squadra, 38.dp)
            Column {
                androidx.compose.material3.Text(nome.uppercase(), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                androidx.compose.material3.Text(squadra.name, color = Color(0xFFE0E4F4), fontSize = 13.sp)
                if (stile.isNotBlank()) Text(stile, color = Color(0xFFE0E4F4), fontSize = 12.sp)
            }
        }
        Riga("Ultime 5 partite") {
            if (d.ultime.isEmpty()) Text("Nessuna ancora", color = Color.White, fontSize = 13.sp)
            else Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { d.ultime.forEach { e ->
                Box(Modifier.size(24.dp).background(when (e) { 'V' -> Color(0xFF2E9E57); 'N' -> Color(0xFF8A93A6); else -> Color(0xFFC83A3A) }, RoundedCornerShape(5.dp)), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.Text(if (Lingua.inglese) (when (e) { 'V' -> "W"; 'N' -> "D"; else -> "L" }) else "$e", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black) } } }
        }
        Riga("Posizione in campionato") { androidx.compose.material3.Text(if (d.posizione > 0) "${d.posizione}° ${if (Lingua.inglese) "of" else "su"} ${d.squadre}" else "–", color = Oro, fontSize = 18.sp, fontWeight = FontWeight.Black) }
        Riga("Fama") {
            val s = PrimaDelFischio.stelleFama(d.fama)
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Text("★".repeat(s.toInt()) + (if (s % 1f > 0f) "½" else ""), color = Oro, fontSize = 16.sp)
                androidx.compose.material3.Text("  ${d.fama}/100", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Riga(nome: String, valore: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(nome, Modifier.weight(1f), color = Color(0xFFE0E4F4), fontSize = 12.sp, fontWeight = FontWeight.Bold); valore()
    }
}
