package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** Un ruolo dello staff: cosa influenza, bonus e malus (08/12, richiesta di Marco). Coerente con Staffing.effetti. */
internal data class VoceLegenda(val ruolo: String, val influenza: String, val bonus: List<String>, val malus: List<String>)

internal object LegendaStaff {
    const val TITOLO_PULSANTE = "📖 Legenda: bonus e malus di ogni ruolo"
    val REGOLE = listOf(
        "Più stelle = più bravo = più caro. 5 stelle sono abilità 95-100.",
        "Da 55 (3 stelle e mezza) in su c'è il bonus. Da 45 a 54 l'effetto è nullo. Sotto 45 c'è il malus.",
        "Un posto vacante conta come abilità 40: dà un malus. Lo stipendio si paga a fine stagione.",
        "Il Corso di formazione fa salire l'abilità di chi è già in staff."
    )
    val VOCI: List<VoceLegenda> = listOf(
    VoceLegenda("Allenatore", "Rendimento della squadra in partita (per le squadre guidate dal computer).",
        listOf("Con abilità da 55 in su il rendimento sale, fino a +10% a 5 stelle."),
        listOf("Con abilità sotto 45 il rendimento cala, fino a -10%.")),
    VoceLegenda("Allenatore in seconda", "Consigli tattici, undici consigliato, squadra B e amichevoli.",
        listOf("Consigli su avversario e undici più affidabili.", "Applica l'undici e la tattica consigliati."),
        listOf("Consigli incerti: undici e avversario meno precisi.")),
    VoceLegenda("Allenatore delle giovanili", "Vivaio: potenziale e giudizi sui giovani.",
        listOf("Giovani con potenziale più alto e giudizi più precisi."),
        listOf("Giudizi sui giovani meno precisi.")),
    VoceLegenda("Preparatore atletico · Morale e parametri", "Morale della rosa, parametri generali e recupero di condizione di chi non gioca.",
        listOf("Morale e parametri migliori.", "Chi non gioca recupera più condizione dopo la partita."),
        listOf("Morale in calo e recupero più lento.")),
    VoceLegenda("Preparatore atletico · Forma", "Forma dei giocatori.",
        listOf("Forma più stabile e alta."),
        listOf("Forma instabile.")),
    VoceLegenda("Preparatore atletico · Portieri, Difensori, Centrocampisti, Attaccanti", "Crescita dei giocatori di quel ruolo con il piano di allenamento.",
        listOf("Allenamento del ruolo: crescita più rapida."),
        listOf("Allenamento del ruolo: crescita più lenta.")),
    VoceLegenda("Fisioterapista · Recupero", "Durata degli infortuni.",
        listOf("Fino a 14 giorni di recupero in meno a 5 stelle."),
        listOf("Recupero più lungo.")),
    VoceLegenda("Fisioterapista · Prevenzione", "Rischio di nuovi infortuni dopo ogni partita.",
        listOf("Rischio infortuni ridotto fino a circa la metà a 5 stelle."),
        listOf("Rischio infortuni aumentato fino a circa la metà in più.")),
    VoceLegenda("Giardiniere e tuttofare", "Manto erboso e piccoli lavori dello stadio.",
        listOf("Prato curato: meno infortuni muscolari e campo sempre in ordine.", "Fa anche piccoli lavori: lampadine, porte, spogliatoi (e il caffè).", "Se lo deleghi, sceglie lui la cura del prato."),
        listOf("Prato rovinato: più infortuni muscolari, buche e zolle che saltano.")),
    VoceLegenda("Analista video", "Report sull'avversario prima della partita.",
        listOf("Report più ricco e preciso."),
        listOf("Report scarno e poco affidabile.")),
    VoceLegenda("Psicologo", "Problemi di morale e carattere della rosa.",
        listOf("Vede da 2 a 8 problemi della rosa, più sono le stelle più ne vede.", "Sedute riuscite fino all'85% a 5 stelle.", "Con abilità da 55 in su recupera il morale ogni giornata a chi è giù."),
        listOf("Pareri approssimativi e sedute spesso a vuoto.")),
    VoceLegenda("Allenatori dei fondamentali (6)", "Crescita di un fondamentale: passaggio, tiro e gli altri.",
        listOf("Ognuno segue un giocatore ogni 2 mezze stelle (5 giocatori a 5 stelle).", "I seguiti crescono il 50% in più in quel fondamentale."),
        listOf("Sotto 1 stella non può seguire nessun giocatore.")),
    VoceLegenda("Osservatori (fino a 5)", "Ricerca di giocatori svincolati nel mondo.",
        listOf("Li mandi in un'area: al rientro portano giocatori nel Mercato.", "Più sono bravi, più giocatori portano (da 3 a 5 a missione)."),
        listOf("Nessun malus diretto: costano lo stipendio."))
    )
}

@Composable
fun LegendaStaffDialog(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Legenda dello staff") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Come si leggono le stelle", style = MaterialTheme.typography.titleSmall)
                LegendaStaff.REGOLE.forEach { Text(it, color = AC.TextDim, style = MaterialTheme.typography.bodySmall) }
                LegendaStaff.VOCI.forEach { v ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(AC.Surface).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(v.ruolo, style = MaterialTheme.typography.titleSmall)
                        Text("Cosa influenza: ${v.influenza}", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                        v.bonus.forEach { Text("+ $it", color = AC.Ok, style = MaterialTheme.typography.bodySmall) }
                        v.malus.forEach { Text("− $it", color = AC.Danger, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Chiudi") } }
    )
}
