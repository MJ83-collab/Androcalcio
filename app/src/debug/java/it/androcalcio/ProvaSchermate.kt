package it.androcalcio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import it.androcalcio.data.Player
import it.androcalcio.engine.*
import it.androcalcio.ui.*

class ProvaSchermate : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val v = intent.getIntExtra("v", 0)
        val nomi = listOf("Bene", "Bresciani", "Pellegrino", "Calabrese", "Jannino", "Santoro", "Fumagalli", "Raimondi", "Colella", "Vieri", "Parker", "Santini", "Luca", "Melis")
        val ruoli = listOf("P" to "POR", "D" to "TS", "D" to "DC", "D" to "TD", "C" to "FS", "C" to "INT", "C" to "INT", "C" to "REG", "A" to "CA", "A" to "CA", "A" to "AD", "D" to "DC", "D" to "TS", "P" to "POR")
        val rosa = nomi.mapIndexed { i, n -> val o = if (n == "Parker") 58 else 66 + (i * 7) % 26
            Player(id = 100L + i, teamId = 1, name = "Marco $n", role = ruoli[i].first, age = 25, overall = o, morale = 60, salary = 0, nationality = "Italia", ve = o, re = o, ag = o, qu = o, gm = o, en = o, pa = o, dr = o, fi = o, ti = o,
                pos = ruoli[i].second, condition = 90, starter = i < 11) }
        val giusta = rosa.map { it.copy(starter = it.id != 110L && (it.starter || it.id == 111L)) }
        val s = if (v == 3) StileTattico.GEGENPRESS else StileTattico.GIOCO_SULLE_FASCE
        setContent {
            var piano by remember { mutableStateOf(s.pianoCompleto()) }
            val ps = if (v == 0) rosa else giusta
            TatticaFmScreen(ps, Formation.F442, {}, piano, { piano = it }, {}, s.pressing, {}, s.linea, {}, s.ampiezza, {}, s.fasce, {}, s.schema, {}, false, {}, { _, _ -> }, { _, _ -> }, { _, _ -> })
            if (v == 0) DomandaCambi(Lineup.cambiProposti(rosa, Formation.F442), Formation.F442) {}
            if (v == 2) { val xi = Lineup.perPosti(ps.filter { it.starter }, Formation.F442)
                LavagnaDialog(Formation.F442, Cervello.Tattica.di(s.pressing, s.linea, s.ampiezza, Mentality.EQUILIBRATA), xi.map { it.numero },
                    squadra = Interpretazione.squadra(piano, Interpretazione.idee(piano, s.pressing, s.linea, s.ampiezza, s.fasce, s.ritmo, Mentality.EQUILIBRATA, false), xi, Formation.F442, emptyMap()).perfetta()) {} }
        }
    }
}
