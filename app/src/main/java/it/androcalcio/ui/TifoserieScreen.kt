package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel.TifoStato
import it.androcalcio.engine.Tifoserie
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.theme.AC
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private fun data(giorno: Long): String = runCatching { LocalDate.ofEpochDay(giorno).format(FORMATO_DATA) }.getOrDefault("")

/** Schermata Tifoserie (da Dirigenza): curva e umore, rivalità, storico coreografie, contestazioni e cori, scioperi, mercato. */
@Composable
fun TifoserieScreen(t: TifoStato) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionTitle("Curva e umore")
        Riquadro {
            Text(t.curva, color = AC.Text, fontWeight = FontWeight.Bold)
            Text("Umore: ${t.umore}/100 · ${Tifoserie.statoUmore(t.umore, t.sciopero)}", color = AC.Text)
            Text("Passione: ${t.passione}/99 · vittorie di fila: ${t.serie}", color = AC.TextDim, fontSize = 12.sp)
            Text("Sotto ${Tifoserie.SOGLIA_CONTESTAZIONE} la curva contesta dopo una sconfitta; sotto ${Tifoserie.SOGLIA_SCIOPERO} sciopera.",
                color = AC.TextDim, fontSize = 11.sp)
        }

        SectionTitle("Rivalità")
        Riquadro {
            val r = t.rivaleAttuale
            Text(if (r == null) "Nessuna rivale al momento." else "Rivale attuale: ${r.first} (intensità ${r.second})", color = AC.Text, fontWeight = FontWeight.Bold)
            if (t.rivali.isEmpty()) Text("Le rivalità nascono dagli incontri: partite equilibrate e con molti gol pesano di più.", color = AC.TextDim, fontSize = 11.sp)
            t.rivali.forEach { Text("${it.first}: ${it.second} punti", color = AC.TextDim, fontSize = 12.sp) }
        }

        SectionTitle("Storico coreografie (in casa)")
        Elenco(t.storico.map { "${data(it.giorno)} · ${it.testo} (qualità ${it.qualita})" }, "Ancora nessuna coreografia in casa.")

        val coriContest = t.eventi.filter { it.qualita == Tifoserie.EV_CORO || it.qualita == Tifoserie.EV_CONTESTAZIONE }
        SectionTitle("Contestazioni e cori")
        Elenco(coriContest.map { "${data(it.giorno)} · ${it.testo}" }, "Nessun coro o contestazione finora.")

        SectionTitle("Scioperi")
        Riquadro {
            Text(if (t.sciopero > 0) "Sciopero in corso: ancora ${t.sciopero} giornate in casa (incasso dimezzato, niente spinta)." else "Nessuno sciopero in corso.",
                color = AC.Text, fontWeight = FontWeight.Bold)
        }
        Elenco(t.eventi.filter { it.qualita == Tifoserie.EV_SCIOPERO }.map { "${data(it.giorno)} · ${it.testo}" }, "Nessuno sciopero proclamato finora.")

        SectionTitle("Reazioni al mercato")
        Elenco(t.eventi.filter { it.qualita == Tifoserie.EV_MERCATO }.map { "${data(it.giorno)} · ${it.testo}" }, "La curva non ha ancora reagito a cessioni o acquisti.")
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
