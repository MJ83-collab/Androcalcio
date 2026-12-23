package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Spettacolo
import it.androcalcio.engine.SpotMarketing
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.spotSchermo
import it.androcalcio.ui.theme.AC

/** Marketing (22/12): scegli slogan e animazione degli spot dei tuoi sponsor sui megaschermi, con l'anteprima. */
@Composable
fun SezioneSpot(sponsor: List<String>, scelte: Map<String, SpotMarketing.Scelta>, onScelta: (String, SpotMarketing.Scelta) -> Unit) {
    SectionTitle("Spot sui megaschermi")
    if (sponsor.isEmpty()) { Text("Firma uno sponsor o un cartellone: il suo spot passerà sui megaschermi dello stadio.", color = AC.TextDim, fontSize = 12.sp); return }
    var quale by rememberSaveable { mutableStateOf(sponsor.first()) }
    val nome = if (quale in sponsor) quale else sponsor.first()
    val sc = SpotMarketing.di(scelte, nome)
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(nome, sc) { val zero = withFrameNanos { it }; while (true) withFrameNanos { ns -> t = (ns - zero) / 1e9f } }
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                sponsor.forEach { n -> PcChip(selected = n == nome, onClick = { quale = n }, label = { Text(n, fontSize = 12.sp) }) }
            }
            Canvas(Modifier.fillMaxWidth().aspectRatio(280f / 144f).clipToBounds()) {
                val k = size.width / 280f
                drawContext.canvas.save(); drawContext.canvas.scale(k, k)
                spotSchermo(nome, sc, Spettacolo.dentro(t.toDouble()), Lingua.inglese)
                drawContext.canvas.restore()
            }
            Text("Animazione", color = AC.TextDim, fontSize = 12.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SpotMarketing.Stile.values().forEach { s -> PcChip(selected = sc.stile == s, onClick = { onScelta(nome, sc.copy(stile = s)) }, label = { Text(s.nome, fontSize = 12.sp) }) }
            }
            Text("Slogan", color = AC.TextDim, fontSize = 12.sp)
            Spettacolo.SLOGAN.forEachIndexed { i, s ->
                PcChip(selected = sc.slogan == i, onClick = { onScelta(nome, sc.copy(slogan = i)) }, label = { Text(s, fontSize = 12.sp) })
            }
        }
    }
}
