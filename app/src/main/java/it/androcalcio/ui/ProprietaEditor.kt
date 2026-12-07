package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.RoseFisse
import it.androcalcio.data.Team
import it.androcalcio.engine.Proprieta
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.theme.AC

/** Finestra "Proprietà" (lavoro 7): tipo di proprietario e sei parametri 0..100 di una società. */
@Composable
fun ProprietaEditDialog(team: Team, vm: AndrocalcioViewModel, onClose: () -> Unit) {
    var dati by remember(team.id) { mutableStateOf<Proprieta.Dati?>(null) }
    LaunchedEffect(team.id) { dati = vm.proprieta(team) }
    val d = dati
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Proprietà · ${team.name}") },
        text = {
            if (d == null) Text("Caricamento…", color = AC.TextDim)
            else Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tipo di proprietario", fontWeight = FontWeight.Bold)
                Proprieta.Tipo.values().forEach { t ->
                    PcChip(selected = d.tipo == t, onClick = { dati = d.copy(tipo = t) }, label = { Text(t.nome, fontSize = 12.sp) })
                }
                Text(d.tipo.descrizione, color = AC.TextDim, fontSize = 12.sp)
                Parametro("Ricchezza", d.ricchezza,
                    "Fondi ×${"%.1f".format(Proprieta.fattoreFondi(d.ricchezza))}, bonus premio ×${"%.1f".format(Proprieta.fattoreBonus(d.ricchezza))}") {
                    dati = d.copy(ricchezza = it)
                }
                Parametro("Pazienza", d.pazienza, "Esonero se la fiducia scende sotto ${Proprieta.sogliaEsonero(d.pazienza)}") {
                    dati = d.copy(pazienza = it)
                }
                Parametro("Ambizione", d.ambizione, "Obiettivo spostato del ${"%+d".format(((d.ambizione - 50) * 0.3).toInt())}% delle squadre") {
                    dati = d.copy(ambizione = it)
                }
                Parametro("Attenzione ai conti", d.conti, "(non ancora attivo)") { dati = d.copy(conti = it) }
                Parametro("Spinta sul vivaio", d.vivaio, "(non ancora attivo)") { dati = d.copy(vivaio = it) }
                Parametro("Affidabilità dei pagamenti", d.affidabilita,
                    "Versa il ${(Proprieta.quotaPagata(d.affidabilita) * 100).toInt()}% dei fondi accettati") {
                    dati = d.copy(affidabilita = it)
                }
                TextButton(onClick = { dati = Proprieta.iniziale(team.id, RoseFisse.ricchezza(team.name)) }) { Text("Valori di partenza") }
            }
        },
        confirmButton = {
            PcAction(onClick = { dati?.let { vm.salvaProprietaEd(team.id, it) }; onClose() }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Annulla") } }
    )
}

@Composable
private fun Parametro(nome: String, valore: Int, effetto: String, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text("$nome: $valore", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Slider(value = valore.toFloat(), onValueChange = { onChange(it.toInt().coerceIn(0, 100)) }, valueRange = 0f..100f)
        Text(effetto, color = AC.TextDim, fontSize = 11.sp)
    }
}
