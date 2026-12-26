package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel.TifoStato
import it.androcalcio.data.Team
import it.androcalcio.engine.Gemellaggi
import it.androcalcio.engine.Tifoserie
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PaginaScorrevole
import it.androcalcio.ui.components.Pagine
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private fun data(giorno: Long): String = runCatching { LocalDate.ofEpochDay(giorno).format(FORMATO_DATA) }.getOrDefault("")

/** Schermata Tifoserie (da Dirigenza), a pagine: curva e umore, gemellaggi, rivalità, coreografie, storie della curva. */
@Composable
fun TifoserieScreen(t: TifoStato, onProponi: (Team) -> Unit = {}, onSciogli: (String) -> Unit = {}, onAmichevole: () -> Unit = {}) {
    Pagine(listOf("Curva", "Gemellaggi", "Rivalità", "Coreografie", "Cori e scioperi", "Mercato")) { pagina -> PaginaScorrevole {
        when (pagina) {
            0 -> {
                SectionTitle("Curva e umore")
                Riquadro {
                    Text(t.curva, color = AC.Text, fontWeight = FontWeight.Bold)
                    Text("Umore: ${t.umore}/100 · ${Tifoserie.statoUmore(t.umore, t.sciopero)}", color = AC.Text)
                    Text("Passione: ${t.passione}/99 · vittorie di fila: ${t.serie}", color = AC.TextDim, fontSize = 12.sp)
                    Text("Sotto ${Tifoserie.SOGLIA_CONTESTAZIONE} la curva contesta dopo una sconfitta; sotto ${Tifoserie.SOGLIA_SCIOPERO} sciopera.",
                        color = AC.TextDim, fontSize = 11.sp)
                }
            }
            1 -> PaginaGemellaggi(t, onProponi, onSciogli, onAmichevole)
            2 -> {
                SectionTitle("Rivalità")
                Riquadro {
                    val r = t.rivaleAttuale
                    Text(if (r == null) "Nessuna rivale al momento." else "Rivale attuale: ${r.first} (intensità ${r.second})", color = AC.Text, fontWeight = FontWeight.Bold)
                    if (t.rivali.isEmpty()) Text("Le rivalità nascono dagli incontri: partite equilibrate e con molti gol pesano di più.", color = AC.TextDim, fontSize = 11.sp)
                    t.rivali.forEach { Text("${it.first}: ${it.second} punti", color = AC.TextDim, fontSize = 12.sp) }
                }
            }
            3 -> {
                SectionTitle("Storico coreografie (in casa)")
                Elenco(t.storico.map { "${data(it.giorno)} · ${it.testo} (qualità ${it.qualita})" }, "Ancora nessuna coreografia in casa.")
            }
            4 -> {
                val coriContest = t.eventi.filter { it.qualita == Tifoserie.EV_CORO || it.qualita == Tifoserie.EV_CONTESTAZIONE }
                SectionTitle("Contestazioni e cori")
                Elenco(coriContest.map { "${data(it.giorno)} · ${it.testo}" }, "Nessun coro o contestazione finora.")
                SectionTitle("Scioperi")
                Riquadro {
                    Text(if (t.sciopero > 0) "Sciopero in corso: ancora ${t.sciopero} giornate in casa (incasso dimezzato, niente spinta)." else "Nessuno sciopero in corso.",
                        color = AC.Text, fontWeight = FontWeight.Bold)
                }
                Elenco(t.eventi.filter { it.qualita == Tifoserie.EV_SCIOPERO }.map { "${data(it.giorno)} · ${it.testo}" }, "Nessuno sciopero proclamato finora.")
            }
            else -> {
                SectionTitle("Reazioni al mercato")
                Elenco(t.eventi.filter { it.qualita == Tifoserie.EV_MERCATO }.map { "${data(it.giorno)} · ${it.testo}" }, "La curva non ha ancora reagito a cessioni o acquisti.")
            }
        }
    } }
}

/** Gemellaggi (26/12, richiesta di Marco): le squadre amiche e le proposte alle altre curve. */
@Composable
private fun PaginaGemellaggi(t: TifoStato, onProponi: (Team) -> Unit, onSciogli: (String) -> Unit, onAmichevole: () -> Unit) {
    var daSciogliere by remember { mutableStateOf<String?>(null) }
    var nazione by rememberSaveable { mutableStateOf("") }
    var serie by rememberSaveable { mutableStateOf("") }
    daSciogliere?.let { n ->
        AlertDialog(onDismissRequest = { daSciogliere = null }, title = { Text("Sciogliere il gemellaggio?") },
            text = { Text("La curva perde un'amica: umore ${Gemellaggi.UMORE_ROTTO}. Per riprovare con $n dovrai aspettare ${Gemellaggi.ATTESA} giorni.") },
            confirmButton = { TextButton(onClick = { onSciogli(n); daSciogliere = null }) { Text("Sciogli") } },
            dismissButton = { TextButton(onClick = { daSciogliere = null }) { Text("Annulla") } })
    }
    SectionTitle("Squadre gemellate (${t.amiche.size})")
    if (t.amiche.isEmpty()) Riquadro { Text("Nessun gemellaggio: proponilo a un'altra curva qui sotto.", color = AC.TextDim, fontSize = 12.sp) }
    t.amiche.forEach { n ->
        Riquadro {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🤝 $n", Modifier.weight(1f), color = AC.Text, fontWeight = FontWeight.Bold)
                PcButton("Sciogli", { daSciogliere = n }, compatto = true)
            }
        }
    }
    if (t.amiche.isNotEmpty()) PcButton("Fissa la festa del gemellaggio (amichevole)", onAmichevole, Modifier.fillMaxWidth())
    Text("In partita le due curve cantano insieme: più morale e nessuna contestazione. L'amichevole è sempre accettata e rende di più. Sul mercato il club chiede il ${Gemellaggi.SCONTO_MERCATO}% in meno.",
        color = AC.TextDim, fontSize = 11.sp)

    var tutti by rememberSaveable { mutableStateOf(false) }
    PcButton(if (tutti) "Nascondi l'elenco" else "Tutti i gemellaggi veri (${Gemellaggi.quantiStorici})", { tutti = !tutti }, Modifier.fillMaxWidth())
    if (tutti) PaperPanel(Modifier.fillMaxWidth()) {
        Gemellaggi.elenco().forEachIndexed { i, (squadra, amiche) ->
            PaperRow(i) {
                Text(squadra, Modifier.weight(0.42f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(amiche.joinToString(" · "), Modifier.weight(0.58f), color = AC.ColBlue, fontSize = 12.sp)
            }
        }
    }

    SectionTitle("Proponi un gemellaggio")
    if (t.nuoveAmiche >= Gemellaggi.MAX) { Text("Avete già ${Gemellaggi.MAX} gemellaggi nuovi: per farne un altro sciogline uno.", color = AC.TextDim, fontSize = 12.sp); return }
    val nazioni = t.proposte.map { it.squadra.nazione }.distinct()
    val nat = if (nazione in nazioni) nazione else nazioni.firstOrNull() ?: return
    val leghe = t.proposte.filter { it.squadra.nazione == nat }.map { it.squadra.campionato }.distinct()
    val lega = if (serie in leghe) serie else leghe.first()
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(nazioni) { n -> PcChip(selected = n == nat, onClick = { nazione = n; serie = "" }, label = { Text(n) }) } }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(leghe) { l -> PcChip(selected = l == lega, onClick = { serie = l }, label = { Text(l) }) } }
    PaperPanel(Modifier.fillMaxWidth()) {
        t.proposte.filter { it.squadra.nazione == nat && it.squadra.campionato == lega }.forEachIndexed { i, p ->
            PaperRow(i) {
                Text(p.squadra.name, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(if (p.attesa > 0) "tra ${p.attesa} giorni" else "sì al ${p.probabilita}%", color = if (p.attesa > 0) AC.PaperLine else if (p.probabilita >= 50) AC.ColGreen else AC.ColOrange, fontSize = 11.sp)
                if (p.attesa == 0) Box(Modifier.padding(start = 8.dp)) { PcButton("Proponi", { onProponi(p.squadra) }, compatto = true) }
            }
        }
    }
}

@Composable
private fun Riquadro(content: @Composable () -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { content() } }
}

@Composable
private fun Elenco(righe: List<String>, vuoto: String) {
    Riquadro {
        if (righe.isEmpty()) Text(vuoto, color = AC.TextDim, fontSize = 12.sp)
        righe.take(10).forEach { Text(it, color = AC.Text, fontSize = 12.sp) }
    }
}
