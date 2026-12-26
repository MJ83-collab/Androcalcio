package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.androcalcio.engine.GuidaGioco
import it.androcalcio.ui.components.PaginaScorrevole
import it.androcalcio.ui.components.Pagine
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** C6: guida del gioco. Dal 26/12 si sfoglia come un libro: prima l'indice, poi una pagina per ogni voce di [GuidaGioco]. */
@Composable
fun GuidaScreen() {
    val salta = remember { mutableIntStateOf(-1) }
    val titoli = remember { listOf("Indice") + GuidaGioco.VOCI.map { it.titolo } }
    Pagine(titoli, salta = salta) { pagina -> PaginaScorrevole {
        if (pagina == 0) {
            SectionTitle("Guida del gioco")
            it.androcalcio.ui.components.BiagioCard("Ciao, sono Biagio: metà guida, metà problema. Tocca una voce e te la spiego. Se non capisci, dà la colpa al vice: io faccio così.", null)
            Text("Tocca una voce per aprirla, o sfoglia le pagine. Ultimo aggiornamento: ${GuidaGioco.VERSIONE_GUIDA}.", color = AC.Text, modifier = Modifier.padding(8.dp))
            GuidaGioco.VOCI.forEachIndexed { i, v ->
                PaperPanel(Modifier.fillMaxWidth().clickable { salta.intValue = i + 1 }) {
                    Text("▶ " + v.titolo, color = AC.PaperText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    Text(v.serve, color = AC.PaperText, modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 5.dp))
                }
            }
        } else GuidaGioco.VOCI.getOrNull(pagina - 1)?.let { v ->
            SectionTitle(v.titolo)
            PaperPanel(Modifier.fillMaxWidth()) {
                Text(v.serve, color = AC.PaperText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                v.punti.forEach { Text("• $it", color = AC.PaperText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)) }
                Text("Voce aggiornata il ${v.agg}", color = AC.PaperText, modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 6.dp))
            }
        }
    } }
}
