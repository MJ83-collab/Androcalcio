package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.androcalcio.engine.GuidaGioco
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** C6: guida del gioco. Una sezione per voce di [GuidaGioco], da aprire con un tocco. */
@Composable
fun GuidaScreen() {
    var aperta by rememberSaveable { mutableStateOf(-1) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        SectionTitle("Guida del gioco")
        it.androcalcio.ui.components.BiagioCard("Ciao, sono Biagio: metà guida, metà problema. Tocca una voce e te la spiego. Se non capisci, dà la colpa al vice: io faccio così.", null)
        Text("Tocca una sezione per aprirla. Ultimo aggiornamento: ${GuidaGioco.VERSIONE_GUIDA}.", color = AC.Text,
            modifier = Modifier.padding(8.dp))
        GuidaGioco.VOCI.forEachIndexed { i, v ->
            PaperPanel(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { aperta = if (aperta == i) -1 else i }) {
                Text((if (aperta == i) "▼ " else "▶ ") + v.titolo, color = AC.PaperText, modifier = Modifier.padding(vertical = 4.dp))
                Text(v.serve, color = AC.PaperText, modifier = Modifier.padding(bottom = 2.dp))
                if (aperta == i) {
                    v.punti.forEach { Text("• $it", color = AC.PaperText, modifier = Modifier.padding(vertical = 3.dp)) }
                    Text("Voce aggiornata il ${v.agg}", color = AC.PaperText, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
