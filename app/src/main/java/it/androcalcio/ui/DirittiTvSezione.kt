package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.engine.DirittiTv
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Diritti TV e streaming: i contratti della stagione e le offerte ricevute. */
@Composable
fun DirittiTvSezione(u: AndrocalcioViewModel.TvUi, onFirma: (String) -> Unit, onTratta: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle("Diritti TV e streaming")
        Text("Un contratto TV e uno streaming per stagione. Prendono il posto dei diritti TV di fine stagione. Se non firmi, resta tutto come prima.",
            color = AC.TextDim, fontSize = 11.sp)
        DirittiTv.Tipo.values().forEach { tipo ->
            val c = u.contratti.firstOrNull { it.tipo == tipo }
            val offerte = u.offerte.filter { it.tipo == tipo }
            Text(tipo.nome, color = AC.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (c != null) PaperPanel(Modifier.fillMaxWidth()) {
                Riga(c.nome)
                Text("Contratto firmato: ${money(c.totale)} · pagati ${money(c.pagato)}", color = AC.PaperText, fontSize = 12.sp)
                if (c.orario != DirittiTv.Orario.NESSUNO) Text("Orario in casa: ${c.orario.testo}", color = AC.PaperText, fontSize = 12.sp)
            } else if (offerte.isEmpty()) Text("Nessuna offerta rimasta in questa stagione.", color = AC.TextDim, fontSize = 12.sp)
            else offerte.forEach { o ->
                PaperPanel(Modifier.fillMaxWidth()) {
                    Riga(o.nome)
                    Text("${money(o.totale)} · ${money(o.totale / u.mesi.coerceAtLeast(1))} al mese per ${u.mesi} mesi", color = AC.PaperText, fontSize = 12.sp)
                    Text((if (o.orario != DirittiTv.Orario.NESSUNO) "Orario: ${o.orario.testo} · " else "") +
                        "tifosi ${segno(o.tifosi)} · popolarità ${segno(o.pop)}", color = AC.PaperText, fontSize = 11.sp)
                    PcButton("FIRMA", { onFirma(o.nome) }, Modifier.fillMaxWidth(), compatto = true, main = true)
                    if (!o.trattata) PcButton("CHIEDI DI PIÙ (possono ritirarsi)", { onTratta(o.nome) }, Modifier.fillMaxWidth(), compatto = true)
                }
            }
        }
    }
}

private fun segno(v: Int) = if (v > 0) "+$v" else "$v"

@Composable
private fun Riga(nome: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LogoInventato(nome, 30.dp)
        Text(nome, color = AC.PaperText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
