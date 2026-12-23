package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Meteo
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.theme.AC

/** Previsioni del meteo per la prossima partita, con gli effetti e il consiglio del vice (stile FM). */
@Composable
fun PrevisioniMeteo(c: Meteo.Condizioni?, partita: String = "", modifier: Modifier = Modifier) {
    if (c == null) return
    PaperPanel(modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("PREVISIONI PER LA PROSSIMA PARTITA", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
            if (partita.isNotEmpty()) Text(partita, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.PaperText)
            Text(Meteo.titoloPrevisione(c), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
            Meteo.previsioneCambio(c)?.let { Text(it, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.ColOrange) }
            val effetti = Meteo.effettiInBreve(Meteo.effetti(c.tempo, c.campo))
            if (effetti.isNotEmpty()) Text("Effetti: " + effetti.joinToString(" · "), fontSize = 12.sp, color = AC.PaperText)
            Text("Il vice: " + Meteo.consiglio(c), fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        }
    }
}
