package it.androcalcio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.*

class ProvaSchermate : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        fun team(i: Long, n: String, a: Long, c: Long) = Team(i, n, n.take(3).uppercase(), a, c, 1, 20000, 20, "Osso Duro", "Italia", "Serie C")
        val nomi = listOf("Bene", "Bresciani", "Pellegrino", "Parker", "Calabrese", "Jannino", "Santoro", "Fumagalli", "Raimondi", "Colella", "Vieri")
        val ruoli = listOf("P" to "POR", "D" to "TS", "D" to "DC", "D" to "DC", "D" to "TD", "C" to "FS", "C" to "INT", "C" to "INT", "C" to "FD", "A" to "CA", "A" to "CA")
        val naz = listOf("Italia", "Francia", "Belgio", "Portogallo", "Italia")
        fun rosa(t: Long) = nomi.mapIndexed { i, n -> val v = 66 + (i * 7 + t.toInt() * 5) % 26
            Player(id = t * 100 + i, teamId = t, name = (if (t == 1L) "Marco " else "Ugo ") + n, role = ruoli[i].first, age = 25, overall = v, morale = 60, salary = 0, nationality = naz[i % 5], ve = v, re = v, ag = v, qu = v, gm = v, en = v, pa = v, dr = v, fi = v, ti = v,
                pos = ruoli[i].second, condition = 62 + (i * 9) % 38) }
        val m = LiveMatch(team(1, "Valce", 0xFF14803C, 0xFF111111), rosa(1), team(2, "Alessandria", 0xFFB01828, 0xFFE06020), rosa(2), Formation.F442, Formation.F451, 60, 60, null, null, emptyList(), emptyList(),
            manualHome = true, homePiano = StileTattico.TIKI_TAKA.pianoCompleto())
        val info = AndrocalcioViewModel.LiveInfo(m, pre = AndrocalcioViewModel.PrePartita("Marco Jannino", "Ugo Neri", "", "Attacco", "Stadio Valce", 20000))
        setContent { androidx.compose.foundation.layout.Row { it.androcalcio.ui.SideMenu(it.androcalcio.ui.Screen.HOME) {}; it.androcalcio.ui.SideMenu(it.androcalcio.ui.Screen.CAMPIONATI) {}; it.androcalcio.ui.SideMenu(it.androcalcio.ui.Screen.SOCIETA) {} } }
    }
}
