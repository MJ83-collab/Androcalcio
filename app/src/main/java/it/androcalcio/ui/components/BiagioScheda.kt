package it.androcalcio.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.R
import it.androcalcio.engine.Biagio

/** Quello che Biagio dice oggi in Home (null = non ancora pronto). */
val LocalParoleBiagio = compositionLocalOf<AndrocalcioViewModel.ParoleBiagio?> { null }

@Composable
fun RitrattoBiagio(lato: Dp) {
    Image(painterResource(if (it.androcalcio.ui.Cappellino.addosso) R.drawable.biagio_ritratto else R.drawable.biagio_ritratto_b), "Biagio", contentScale = ContentScale.Crop,
        modifier = Modifier.size(lato).clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFF7FD36A), Color(0xFF2E7D32))))
            .border(2.dp, Color(0xFFFFD21F), CircleShape))
}

/** Fumetto di Biagio: ritratto a sinistra, battuta a destra. [amicizia] null = senza riga del rapporto. */
@Composable
fun BiagioCard(testo: String, amicizia: Int?) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFF8E1)).border(2.dp, Color(0xFF6B3E1E), RoundedCornerShape(8.dp)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RitrattoBiagio(68.dp)
        Column(Modifier.weight(1f)) {
            Text("BIAGIO DICE", color = Color(0xFF6B3E1E), fontSize = 11.sp, fontWeight = FontWeight.Black)
            Text(testo, color = Color(0xFF1C1C1C), fontSize = 14.sp)
            if (amicizia != null) Text("Amicizia $amicizia/100 · ${Biagio.rapporto(amicizia)}", color = Color(0xFF7A5A3A), fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

/** Biagio che chiacchiera: parte da [prima] (null = una battuta a caso), a ogni tocco ne dice un'altra e non si ripete finché non le ha dette tutte. */
@Composable
fun BiagioParla(prima: String?, amicizia: Int?) {
    var battuta by androidx.compose.runtime.saveable.rememberSaveable(prima) { androidx.compose.runtime.mutableStateOf(prima ?: it.androcalcio.engine.BiagioBattute.mazzo.pesca()) }
    Column(Modifier.fillMaxWidth().clickable { battuta = it.androcalcio.engine.BiagioBattute.mazzo.pesca() }, horizontalAlignment = Alignment.CenterHorizontally) {
        BiagioCard(battuta, amicizia)
        Text("Tocca Biagio: ne ha un'altra", color = Color(0xFFB9A58A), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

/** Testo di un guaio di Biagio dentro la finestra delle scelte. */
@Composable
fun BiagioRacconta(testo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RitrattoBiagio(112.dp)
        Text(testo)
        Text("Le tue scelte hanno conseguenze, anche più avanti. E Biagio se le ricorda.", fontSize = 11.sp)
    }
}
