package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Comandi
import it.androcalcio.engine.Comandi.Tasto
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC
import kotlinx.coroutines.delay

/** Colori dei tasti come sul controller Xbox. */
internal fun coloreTasto(t: Tasto): Color = when (t) { Tasto.A -> Color(0xFF2F9E44); Tasto.B -> Color(0xFFE03131); Tasto.X -> Color(0xFF1C7ED6); Tasto.Y -> Color(0xFFE8A200); else -> Color(0xFF343A46) }

@Composable
internal fun TastoDisegnato(t: Tasto, piccolo: Boolean = false) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(coloreTasto(t)).defaultMinSize(minWidth = if (piccolo) 22.dp else 30.dp).padding(horizontal = 7.dp, vertical = if (piccolo) 2.dp else 5.dp), contentAlignment = Alignment.Center) {
        Text(t.nome, color = Color.White, fontSize = if (piccolo) 10.sp else 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

@Composable
internal fun ComboDisegnata(c: Comandi.Combo, piccolo: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        c.mod?.let { TastoDisegnato(it, piccolo); Text("+", color = if (piccolo) Color.White else AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Black) }
        TastoDisegnato(c.tasto, piccolo)
    }
}

/** Guida ai comandi del controller (25/12, richiesta di Marco): si legge, si prova e si cambia. Di partenza sono quelli di FC 27 su Xbox. */
@Composable
fun ComandiScreen() {
    val ctx = LocalContext.current
    var scelta by remember { mutableStateOf<Comandi.Azione?>(null) }
    var collegati by remember { mutableStateOf(Controller.collegati()) }
    var visto by remember { mutableStateOf<Tasto?>(null) }
    LaunchedEffect(Unit) { while (true) { delay(1500); collegati = Controller.collegati() } }
    val mappa = Controller.mappa
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle("Comandi del controller")
        PaperPanel(Modifier.fillMaxWidth()) {
            if (collegati.isEmpty()) {
                Text("Nessun controller collegato.", color = AC.PaperText, fontWeight = FontWeight.Black)
                Text("1. Apri Impostazioni › Bluetooth sul telefono.", color = AC.PaperText, fontSize = 13.sp)
                Text("2. Xbox: accendilo e tieni premuto il tasto di abbinamento in alto, finché il logo lampeggia veloce.", color = AC.PaperText, fontSize = 13.sp)
                Text("3. Luna: tieni premuti Azione e B per 3 secondi, finché la luce bianca lampeggia.", color = AC.PaperText, fontSize = 13.sp)
                Text("4. Scegli il controller nell'elenco del telefono e torna qui.", color = AC.PaperText, fontSize = 13.sp)
            } else {
                Text("Collegato:", color = AC.PaperText, fontSize = 13.sp)
                collegati.forEach { androidx.compose.material3.Text("🎮 $it", color = AC.PaperText, fontWeight = FontWeight.Black) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Prova un tasto:", color = AC.PaperText, fontSize = 13.sp); visto?.let { TastoDisegnato(it) }
                }
            }
        }
        PaperPanel(Modifier.fillMaxWidth()) {
            Text("Come si usa", color = AC.PaperText, fontWeight = FontWeight.Black)
            Text("Leva sinistra: muovi il giocatore. In attacco dà anche la direzione a passaggi e tiri.", color = AC.PaperText, fontSize = 13.sp)
            Text("Leva destra: in difesa cambia giocatore verso quella direzione.", color = AC.PaperText, fontSize = 13.sp)
            Text("Nei menu: croce o leva per spostarti, A per scegliere, B per tornare indietro.", color = AC.PaperText, fontSize = 13.sp)
            Text("Per cambiare un comando tocca la sua riga e premi il tasto nuovo. Per una combinazione tieni premuto il primo tasto e premi il secondo.", color = AC.PaperText, fontSize = 13.sp)
        }
        for (f in Comandi.Fase.values()) {
            SectionTitle(f.nome)
            for (a in Comandi.Azione.values().filter { it.fase == f }) {
                PaperPanel(Modifier.fillMaxWidth().clickable { scelta = a }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(a.nome, color = AC.PaperText, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            Text(a.spiega, color = AC.PaperDim, fontSize = 12.sp)
                        }
                        ComboDisegnata(mappa.getValue(a))
                    }
                }
            }
        }
        PcButton("Rimetti i comandi di FC 27", { Controller.imposta(ctx, Comandi.FC27) }, Modifier.fillMaxWidth(), enabled = mappa != Comandi.FC27)
        Text("Schema Classic di EA SPORTS FC 27 per Xbox, per le azioni che ci sono in Androcalcio. Gioco indipendente, non collegato a EA o Microsoft.", color = AC.TextDim, fontSize = 11.sp, modifier = Modifier.padding(6.dp))
    }
    if (scelta == null) AscoltaController { t, giu -> if (giu) visto = t; false }
    scelta?.let { a -> ScegliTasto(a) { c -> scelta = null; if (c != null) Controller.imposta(ctx, Comandi.cambia(Controller.mappa, a, c)) } }
}

/** Aspetta il tasto nuovo: vale quando si rilascia, così una combinazione si riconosce (primo tasto tenuto, secondo premuto). */
@Composable
private fun ScegliTasto(a: Comandi.Azione, fine: (Comandi.Combo?) -> Unit) {
    val premuti = remember(a) { ArrayList<Tasto>() }
    androidx.compose.ui.window.Dialog(onDismissRequest = { fine(null) }) {
        AgganciaFinestra()
        AscoltaController(tutto = true) { t, giu ->
            if (giu) { if (t !in premuti) premuti += t } else if (t in premuti) { val n = premuti.toList(); premuti.clear(); fine(if (n.size >= 2) Comandi.Combo(n[n.size - 1], n[n.size - 2]) else Comandi.Combo(n[0])) }
            true
        }
        PaperPanel(Modifier.fillMaxWidth()) {
            Text(a.nome, color = AC.PaperText, fontWeight = FontWeight.Black, fontSize = 18.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Adesso:", color = AC.PaperText); ComboDisegnata(Controller.mappa.getValue(a)) }
            Text("Premi il tasto nuovo sul controller.", color = AC.PaperText, modifier = Modifier.padding(vertical = 8.dp))
            Text("Se è già usato, i due comandi si scambiano.", color = AC.PaperDim, fontSize = 12.sp)
            PcButton("Annulla", { fine(null) }, Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    }
}

/** Dentro un Dialog: tasti e leve arrivano alla sua finestra, non all'attività. */
@Composable
internal fun AgganciaFinestra() {
    val vista = androidx.compose.ui.platform.LocalView.current
    val w = (vista.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
    androidx.compose.runtime.DisposableEffect(w) {
        val prima = w?.callback
        if (w != null && prima != null) w.callback = Controller.Finestra(prima)
        onDispose { if (w != null && prima != null) w.callback = prima }
    }
}
