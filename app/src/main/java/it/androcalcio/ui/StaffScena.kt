package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import it.androcalcio.engine.DisegniHd
import it.androcalcio.engine.StaffMomenti

/** Membro dello staff in pixel HD 24x34: stessa sagoma del presidente, ma camice bianco (medico) o giacca verde e capelli castani (osservatore). */
@Composable
fun StaffPixel(chi: StaffMomenti.Chi, modifier: Modifier = Modifier.size(72.dp, 102.dp)) {
    val medico = chi == StaffMomenti.Chi.MEDICO
    Canvas(modifier) {
        val px = size.width / DisegniHd.LARGO
        DisegniHd.PRESIDENTE.forEachIndexed { y, riga ->
            riga.forEachIndexed { x, c ->
                val col = when (c) {
                    'H' -> if (medico) Color(0xFF6B4A2B) else Color(0xFF2B1B10)
                    'S' -> Color(0xFFE8B98F); 's' -> Color(0xFFC99A70)
                    'A' -> if (medico) Color(0xFFF2F5F7) else Color(0xFF2E6B3A)
                    'a' -> if (medico) Color(0xFFC9D2D8) else Color(0xFF1F4A28)
                    'W' -> if (medico) Color(0xFF9CC9E8) else Color.White
                    'T' -> if (medico) Color(0xFFD62828) else Color(0xFFFFD21F)   // croce rossa / sciarpa gialla
                    'G' -> Color(0xFF3A3A3A); 'E' -> Color.White; 'M' -> Color(0xFF8A4B3A)
                    'K' -> Color(0xFF2B1B10); else -> null
                }
                if (col != null) drawRect(col, Offset(x * px, y * px), Size(px + 0.5f, px + 0.5f))
            }
        }
    }
}

/** Finestra a comparsa dello staff: stessa grafica del presidente, titolo e ruolo di chi parla. */
@Composable
fun StaffMomentoDialog(m: StaffMomenti.Messaggio, onChiudi: () -> Unit) {
    Dialog(onDismissRequest = onChiudi) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF14307A))
                .border(2.dp, Color(0xFFFFD21F), RoundedCornerShape(8.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(m.chi.titolo.uppercase(), color = Color(0xFFFFD21F), fontWeight = FontWeight.Black, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                StaffPixel(m.chi)
                Column(Modifier.weight(1f)) {
                    Text("${m.nome} · ${m.ruolo}", color = Color(0xFFB8C7F0), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("“${m.testo}”", color = Color.White, fontSize = 14.sp)
                }
            }
            Text("OK", Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFD21F)).clickable(onClick = onChiudi)
                .padding(horizontal = 22.dp, vertical = 8.dp), color = Color(0xFF14307A), fontWeight = FontWeight.Black,
                fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}
