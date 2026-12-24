package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import it.androcalcio.data.Team
import it.androcalcio.engine.Esultanza
import it.androcalcio.engine.Festa
import it.androcalcio.engine.Pubblico
import it.androcalcio.engine.Tifo
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.SpettacoloVista
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.TifoVista

/** Festa scudetto (22/12): la squadra fa il giro di campo sotto la curva, tra fumogeni, telone e coriandoli. */
@Composable
fun FestaScudetto(squadra: Team, titolo: String, stagione: String, onFine: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val zero = withFrameNanos { it }; while (true) withFrameNanos { ns -> t = (ns - zero) / 1e9f } }
    val c1 = Color(squadra.colorPrimary.toInt()); val c2 = Color(squadra.colorSecondary.toInt())
    val inizio = remember { System.nanoTime() }
    val coreo = when ((t / 7f).toInt() % 3) { 0 -> Pubblico.Coreo.FUMO_E_TORCE; 1 -> Pubblico.Coreo.BANDIERA_GIGANTE; else -> Pubblico.Coreo.CORIANDOLI }
    val tifo = TifoVista(Tifo.Gesto.SALTANO, Tifo.Gesto.SALTANO, inizio, 3600f, 1f, c1 to c2, c1 to c2,
        SpettacoloVista(coreo, squadra.id, "", squadra.name, "CAMP", "IONI", 1, 0, 90, listOf("Pizzeria Vesuvio", "Officina Saetta", "Gelateria Polare"), inglese = Lingua.inglese))
    val pelli = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B), Color(0xFFE8B98F))
    val capelli = listOf(Color(0xFF3A2A1A), Color(0xFF111111), Color(0xFFC9A04A), Color(0xFF5A3A1A))
    val omini = (0 until 11).map { i ->
        val p = Festa.giro(t, i)
        Omino3D(p.x, p.y, if (i == 5) Color(0xFF2E7D32) else c1, c2, Color.White, pelli[i % 4], capelli[(i * 3) % 4], casa = true, id = 500L + i, num = i + 1,
            ruolo = "", braccia = Festa.braccia(t, i), pose = if (Festa.salta(t, i)) Esultanza.Pose(dy = 0.18f * kotlin.math.abs(kotlin.math.sin(t * 7f + i))) else Esultanza.Pose.FERMA)
    }
    val capo = Festa.giro(t, 0)
    Dialog(onDismissRequest = onFine, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Campo3D(omini, Offset(-0.2f, -0.2f), capo.x, capo.y, 0f, Modifier.fillMaxSize(), riempi = true, proporzioniIss = false,
                sera = true, tifo = tifo, telecamera = Telecamera.Tipo.TV,
                // 24/12: anche la festa segue lo stile scelto; in 83Kfake la telecamera corre davanti alla squadra
                hud = if (StilePartita.in83K) it.androcalcio.ui.components.Hud3D(squadra, squadra, 0, 0, "", "") else null,
                cinepresa = if (StilePartita.in83K) { val x = capo.x * 105f - 52.5f; val z = 34f - capo.y * 68f; floatArrayOf(x + 3f, 1.6f, z + 8f, x - 1f, 1.3f, z, 42f) } else null)
            Canvas(Modifier.fillMaxSize()) {   // coriandoli davanti a tutto
                for (k in 0 until 90) {
                    val v = (t * 0.16f + k * 0.0731f) % 1f
                    val x = ((k * 61) % 97) / 97f * size.width + kotlin.math.sin(t * 2f + k) * 14f
                    drawRect(when (k % 4) { 0 -> c1; 1 -> c2; 2 -> Color(0xFFFFE23D); else -> Color.White }, Offset(x, v * size.height),
                        Size(9f, 9f * (0.35f + 0.65f * kotlin.math.abs(kotlin.math.sin(t * 5f + k)))))
                }
            }
            Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().background(Color(0xB3000000)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Titolo("CAMPIONI!", Color(0xFFFFD600), -3f, 40)
                Text("${squadra.name} · $titolo · $stagione", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PcAction(onClick = onFine, modifier = Modifier.fillMaxWidth()) { Text("AVANTI") }
            }
        }
    }
}
