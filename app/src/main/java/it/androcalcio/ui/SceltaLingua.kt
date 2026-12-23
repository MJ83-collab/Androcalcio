package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.Text

/** Bandiera italiana (tricolore) disegnata a mano. */
@Composable
fun BandieraItalia(larghezza: Dp = 36.dp, altezza: Dp = 24.dp) {
    Canvas(Modifier.size(larghezza, altezza).border(1.dp, Color.Black.copy(alpha = 0.6f))) {
        val w = size.width / 3f
        drawRect(Color(0xFF009246), Offset(0f, 0f), Size(w + 1f, size.height))
        drawRect(Color.White, Offset(w, 0f), Size(w + 1f, size.height))
        drawRect(Color(0xFFCE2B37), Offset(2 * w, 0f), Size(w + 1f, size.height))
    }
}

/** Bandiera inglese (Union Jack semplificata). */
@Composable
fun BandieraInglese(larghezza: Dp = 36.dp, altezza: Dp = 24.dp) {
    Canvas(Modifier.size(larghezza, altezza).border(1.dp, Color.Black.copy(alpha = 0.6f))) { unionJack() }
}

private fun DrawScope.unionJack() {
    val blu = Color(0xFF012169); val rosso = Color(0xFFC8102E)
    drawRect(blu)
    val a = Offset(0f, 0f); val b = Offset(size.width, size.height); val c = Offset(size.width, 0f); val d = Offset(0f, size.height)
    drawLine(Color.White, a, b, size.height * 0.22f); drawLine(Color.White, c, d, size.height * 0.22f)
    drawLine(rosso, a, b, size.height * 0.08f); drawLine(rosso, c, d, size.height * 0.08f)
    drawRect(Color.White, Offset(size.width * 0.40f, 0f), Size(size.width * 0.20f, size.height))
    drawRect(Color.White, Offset(0f, size.height * 0.35f), Size(size.width, size.height * 0.30f))
    drawRect(rosso, Offset(size.width * 0.44f, 0f), Size(size.width * 0.12f, size.height))
    drawRect(rosso, Offset(0f, size.height * 0.41f), Size(size.width, size.height * 0.18f))
}

/** Schermata della scelta della lingua, la prima volta che si apre l'app. */
@Composable
fun SceltaLingua(onFatto: () -> Unit) {
    val ctx = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Titolo nelle due lingue: qui il testo non passa dal traduttore
            androidx.compose.material3.Text("LINGUA · LANGUAGE", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            PcAction(onClick = { Lingua.imposta(ctx, false); onFatto() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    BandieraItalia(48.dp, 32.dp)
                    androidx.compose.material3.Text("ITALIANO", fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
            PcAction(onClick = { Lingua.imposta(ctx, true); onFatto() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    BandieraInglese(48.dp, 32.dp)
                    androidx.compose.material3.Text("ENGLISH", fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
