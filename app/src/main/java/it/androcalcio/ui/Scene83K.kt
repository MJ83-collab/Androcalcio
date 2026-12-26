package it.androcalcio.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.AvatarGen
import it.androcalcio.engine.Fisico
import it.androcalcio.engine.Intro83K
import it.androcalcio.engine.OminiVolto
import it.androcalcio.ui.components.Avatar
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.FlagBox
import it.androcalcio.ui.components.Hud3D
import it.androcalcio.ui.components.LocalAvatarModificati
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.QUOTA_MAX
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.coloreBarba
import it.androcalcio.ui.components.coloriPersona

private fun px(x: Float) = (x + 52.5f) / 105f
private fun py(z: Float) = (34f - z) / 68f
/** Fuori dallo stadio: chi non serve in questa scena. */
private const val VIA = -0.9f
private val PELLI = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B), Color(0xFFE8B98F))
private val CAPELLI = listOf(Color(0xFF3A2A1A), Color(0xFF111111), Color(0xFFC9A04A), Color(0xFF5A3A1A))

/** Secondi della scena; fermo finché lo stadio si prepara. Riparte da zero quando cambia [chiave]. */
@Composable
internal fun secondiScena(chiave: Any): Float = secondi(chiave)

@Composable
private fun secondi(chiave: Any): Float {
    var t by remember(chiave) { mutableFloatStateOf(0f) }
    LaunchedEffect(chiave) {
        var prima = 0L
        while (true) withFrameNanos { ns -> if (prima != 0L && !StilePartita.prepara) t += ((ns - prima) / 1e9f).coerceIn(0f, 0.1f); prima = ns }
    }
    return t
}

/** Un giocatore vero (volto, pelle, capelli, numero, divisa della partita) messo in una scena. */
internal class Vestiti(val casa: Team, val ospiti: Team, val mappa: Map<String, AvatarGen.Spec>) {
    val colori = maglie(casa, ospiti)
    val portieri = OminiVolto.magliaPortiere(casa.name, listOf(colori.first.first.argb(), colori.second.first.argb())).let { a ->
        Color(a) to Color(OminiVolto.magliaPortiere(ospiti.name, listOf(colori.first.first.argb(), colori.second.first.argb(), a))) }

    fun omino(p: Player?, i: Int, diCasa: Boolean, x: Float, y: Float, mossa: String, k: Float, verso: Float): Omino3D {
        val m = if (diCasa) colori.first else colori.second; val portiere = if (p != null) p.role == "P" else i == 10
        val kit = if (portiere) null else MaglieInCampo.kit[(if (diCasa) casa else ospiti).id]?.takeIf { Color(it.c1) == m.first }
        val prima = if (portiere) (if (diCasa) portieri.first else portieri.second) else m.first
        val id = (if (diCasa) 100L else 120L) + i
        if (p == null) return Omino3D(x, y, prima, if (portiere) Color(0xFF111111) else m.second, m.second, PELLI[(i + (if (diCasa) 0 else 1)) % 4], CAPELLI[(i * 3 + (if (diCasa) 0 else 1)) % 4], casa = diCasa, id = id,
            ruolo = if (portiere) "P" else "", num = if (portiere) 1 else i + 2, kit = kit, mossa = mossa, mossaK = k, verso = verso)
        val volto = AvatarGen.specDi(p.name, mappa); val (capelli, pelle) = coloriPersona(p.name, mappa)
        return Omino3D(x, y, prima, if (portiere) Color(0xFF111111) else m.second, m.second, pelle, capelli, casa = diCasa, id = id, nome = p.name.substringAfterLast(' '), ruolo = p.role,
            num = if (p.numero > 0) p.numero else i + 1, kit = kit, aspetto = OminiVolto.aspetto(volto, Fisico.corporatura(p), portiere), barba = coloreBarba(volto),
            scarpe = Color(OminiVolto.coloreScarpini(volto[AvatarGen.SCARPINI])), mossa = mossa, mossaK = k, verso = verso)
    }
}

/** I giocatori con il portiere in fondo (posto 10): così sta di lato nella foto e chiude la fila all'ingresso. */
private fun ordine(u: List<Player>): List<Player?> = if (u.size < 11) List(11) { null } else (u.filter { it.role != "P" } + u.filter { it.role == "P" }).take(11)

/** Ingresso ([fase] 0) e foto di squadra (1 casa, 2 ospiti) nello stile 83Kfake: stesse divise e stessi volti della partita. */
@Composable
internal fun Ingresso83K(casa: Team, ospiti: Team, undiciCasa: List<Player>, undiciOspiti: List<Player>, fase: Int, modifier: Modifier) {
    val t = secondi(fase); val mappa = LocalAvatarModificati.current
    val dritto = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val v = remember(casa.id, ospiti.id, mappa) { Vestiti(casa, ospiti, mappa) }
    val rose = remember(undiciCasa, undiciOspiti) { ordine(undiciCasa) to ordine(undiciOspiti) }
    val davanti = Intro83K.angolo(0f, 1f)
    val seme = remember { kotlin.random.Random.nextInt(1_000_000) }           // 26/12: ogni partita una foto diversa
    val posti = remember(seme, fase) { it.androcalcio.engine.FotoSquadra.posti(seme, fase == 1) }
    val omini = listOf(true, false).flatMap { c -> (0 until 11).map { i ->
        val p = (if (c) rose.first else rose.second)[i]
        if (fase == 0) { val s = Intro83K.schieramento(i, c, t); v.omino(p, i, c, px(s[0]), py(s[1]), Intro83K.mossaPer(s[4]), (t * 0.3f + i * 0.09f) % 1f, Intro83K.angolo(s[2], s[3])) }
        else if (c == (fase == 1)) { val s = posti[i]; v.omino(p, i, c, px(s.x), py(s.z), s.mossa, (t * 0.22f + i * 0.13f) % 1f, davanti) }
        else v.omino(p, i, c, VIA, 0.5f, "fermo", 0f, davanti)
    } }
    val hud = remember(casa.id, ospiti.id) { Hud3D(casa, ospiti, 0, 0, "", "", stemmi = false) }
    val z = (-20.5f + 2.5f * t).coerceAtMost(-12.2f)      // l'arbitro cammina davanti alle due file, col pallone
    Box(modifier) {
        Campo3D(omini, if (fase == 0) Offset(0.5f, py(z)) else Offset(VIA, 0.5f), px(if (fase == 0) 0.2f else 0.02f), py(if (fase == 0) z + 0.30f else -11.45f), if (fase == 0) 0.80f / QUOTA_MAX else 0f,
            Modifier.fillMaxSize(), riempi = true, hud = hud, proporzioniIss = false, sera = true, tiene = if (fase == 0) -999L else 0L, guardano = false, cinepresa = if (fase == 0) Intro83K.cineIngresso(t) else Intro83K.cineFoto(t, dritto, it.androcalcio.engine.FotoSquadra.centro(posti)))
        // lampo dello scatto
        if (fase > 0 && t > Intro83K.SCATTO) { val k = 1f - (t - Intro83K.SCATTO) / 0.45f; if (k > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.9f * k))) }
    }
}

/**
 * Migliore in campo (24/12, richiesta di Marco): a fine partita il giocatore col voto più alto, davanti alla curva,
 * con la sua scheda. In retroHD c'è la scheda senza la scena 3D. Dopo qualche secondo, o con un tocco, si passa ai voti.
 */
@Composable
fun MiglioreInCampo(rep: it.androcalcio.engine.MatchReport, onFine: () -> Unit) {
    val fine by androidx.compose.runtime.rememberUpdatedState(onFine)
    val scelto = remember(rep) { it.androcalcio.engine.Migliore.di(rep) }
    if (scelto == null) { LaunchedEffect(Unit) { fine() }; return }
    val moderno = StilePartita.in83K; val t = secondi("premio"); val mappa = LocalAvatarModificati.current
    val dritto = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val squadra = if (scelto.casa) rep.home else rep.away
    if (t > 9f) LaunchedEffect(Unit) { fine() }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0A1440), Color(0xFF05070F)))).clickable { fine() }) {
        if (moderno) {
            val v = remember(rep, mappa) { Vestiti(rep.home, rep.away, mappa) }
            val altri = remember(rep) { (if (scelto.casa) rep.homeXI else rep.awayXI).filter { it.id != scelto.giocatore.id && it.role != "P" }.take(3) }
            val hud = remember(rep) { Hud3D(rep.home, rep.away, rep.homeGoals, rep.awayGoals, "", "", stemmi = false) }
            val davanti = Intro83K.angolo(0.10f, 1f)
            val omini = listOf(v.omino(scelto.giocatore, 0, scelto.casa, px(0f), py(-9.6f), if (t < 2.4f) "pugno" else "fianchi", (t * (if (t < 2.4f) 0.55f else 0.22f)) % 1f, davanti)) +
                // tre compagni sullo sfondo, che tornano verso la panchina applaudendo
                altri.mapIndexed { i, p -> v.omino(p, i + 1, scelto.casa, px(-3.4f + i * 3.1f + (if (i == 1) 3.2f else 0f) + 0.25f * t), py(-19f - i * 2.2f), if (i == 1) "applauso" else "cammina", (t * 0.8f + i * 0.3f) % 1f, if (i == 1) davanti else 0f) }
            Campo3D(omini, Offset(VIA, 0.5f), px(0.55f), py(-9.0f), 0f, Modifier.fillMaxSize(), riempi = true, hud = hud, proporzioniIss = false, sera = true, guardano = false, cinepresa = Intro83K.cineMigliore(t, dritto))
        }
        val k = ((t - 0.5f) / 0.35f).coerceIn(0f, 1f)
        Titolone("MIGLIORE IN CAMPO", if (dritto) 27 else 24, Modifier.align(Alignment.TopCenter).padding(top = if (dritto) 40.dp else 14.dp))
        Scheda(scelto, squadra, Modifier.align(if (!moderno) Alignment.Center else if (dritto) Alignment.BottomCenter else Alignment.CenterStart)
            .padding(start = if (dritto || !moderno) 0.dp else 48.dp, bottom = if (dritto && moderno) 60.dp else 0.dp).alpha(k).scale(1.25f - 0.25f * k))
        Text("Tocca per continuare", Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp), color = Color(0xFFDDDDDD), fontSize = 12.sp)
    }
}

/** La scheda del premiato: disegno nostro, coi colori del club. */
@Composable
private fun Scheda(s: it.androcalcio.engine.Migliore.Scelto, squadra: Team, modifier: Modifier) {
    val c1 = Color(squadra.colorPrimary); val oro = Color(0xFFFFD54A); val forma = CutCornerShape(topStart = 22.dp, bottomEnd = 22.dp); val p = s.giocatore
    Column(modifier.width(250.dp).background(Brush.verticalGradient(listOf(Color(0xF2141A33), c1.copy(alpha = 0.95f), Color(0xF20A0E1E))), forma).border(3.dp, oro, forma).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${p.overall}", color = oro, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text(when (p.role) { "P" -> "POR"; "D" -> "DIF"; "C" -> "CEN"; else -> "ATT" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Avatar(p.name, 92.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) { Crest(squadra, 34.dp); FlagBox(p.nationality, Modifier.width(30.dp).height(20.dp)) }
        }
        androidx.compose.material3.Text(p.name.uppercase(), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        androidx.compose.material3.Text(squadra.name, color = Color(0xFFE0E4F4), fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Voto", color = Color.White, fontSize = 14.sp); Text("%.1f".format(s.voto), color = oro, fontSize = 26.sp, fontWeight = FontWeight.Black)
            if (s.gol > 0) Text("⚽ ${s.gol}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (s.assist > 0) Text("👟 ${s.assist}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
