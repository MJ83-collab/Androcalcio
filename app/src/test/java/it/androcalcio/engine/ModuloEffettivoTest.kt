package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import it.androcalcio.data.Player

class ModuloEffettivoTest {
    private val f442 = listOf("POR", "TS", "DC", "DC", "TD", "FS", "INT", "INT", "FD", "ES", "CA")

    @Test fun moduloGiustoSiRiconosce() {
        assertEquals("4-4-2", ModuloEffettivo.nome(f442, Formation.F442))
    }

    @Test fun centrocampistaInAttaccoDiventaQuattroTreTre() {
        val r = f442.toMutableList(); r[8] = "AD"      // un esterno diventa ala
        assertEquals("4-3-3", ModuloEffettivo.nome(r, Formation.F442))
    }

    @Test fun lineeStraneSonoPersonalizzata() {
        val r = f442.toMutableList(); r[1] = "DC"; r[2] = "DC"; r[3] = "DC"; r[4] = "DC"
        r[5] = "MED"; for (i in 6..10) r[i] = "CA"      // 4-1-5: nessun modulo ha queste linee
        assertEquals("Personalizzata 4-1-5", ModuloEffettivo.nome(r, Formation.F442))
    }

    @Test fun undiciIncompletoRestaIlModuloScelto() {
        assertEquals("4-4-2", ModuloEffettivo.nome(f442.take(6), Formation.F442))
    }

    // --- Lavoro 13: il motore usa lo schieramento vero ---
    private var id = 0L
    private fun gioc(ruolo: String, pos: String, partita: String = "") = Player(id = ++id, teamId = 1, name = "G$id", role = ruolo,
        age = 25, overall = 70, morale = 50, salary = 1, nationality = "Italia", pos = pos, ruoloPartita = partita)
    private fun undici(f: Formation) = f.postiCompleti().map { c ->
        val r = when (ModuloEffettivo.linea(c)) { null -> "P"; 'D' -> "D"; 'A' -> "A"; else -> "C" }
        gioc(r, c)
    }

    @Test fun ogniModuloTieneISuoiValori() {
        for (f in Formation.values()) {
            val m = ModuloEffettivo.modificatori(undici(f), f)
            assertEquals(f.label, ModuloEffettivo.Mod(f.atkMod, f.midMod, f.defMod), m)
        }
    }

    @Test fun difensoreSpostatoInAttaccoContaInAttacco() {
        val p = gioc("D", "DC", "CA")
        assertEquals("A", ModuloEffettivo.lineaPartita(p))
        assertEquals("D", ModuloEffettivo.lineaPartita(gioc("D", "DC")))
        assertEquals("P", ModuloEffettivo.lineaPartita(gioc("P", "POR")))
        assertEquals("C", ModuloEffettivo.lineaPartita(gioc("C", "")))   // codice mancante: ruolo naturale
    }

    @Test fun personalizzataOffensivaAttaccaDiPiuEDifendeDiMeno() {
        val xi = undici(Formation.F442).toMutableList()
        xi[1] = xi[1].copy(ruoloPartita = "CA"); xi[5] = xi[5].copy(ruoloPartita = "CA")   // 3-3-4
        val m = ModuloEffettivo.modificatori(xi, Formation.F442)
        assertTrue(m.atk > 1.05); assertTrue(m.def < 0.95)
        val r = MatchEngine.ratings(xi, Formation.F442, 50)
        val base = MatchEngine.ratings(undici(Formation.F442), Formation.F442, 50)
        assertTrue(r.def < base.def)
    }

    @Test fun limitiDelModuloLibero() {
        val m = ModuloEffettivo.calcola(1, 1, 8)
        assertEquals(1.15, m.atk, 1e-9); assertEquals(0.85, m.def, 1e-9); assertTrue(m.mid < 0.9)
    }

    @Test fun espulsioneTieneIlModuloScelto() {
        val xi = undici(Formation.F433).dropLast(1)   // in 10
        assertEquals(ModuloEffettivo.Mod(Formation.F433.atkMod, Formation.F433.midMod, Formation.F433.defMod),
            ModuloEffettivo.modificatori(xi, Formation.F433))
    }
}
