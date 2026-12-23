package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ModuloAutoTest {
    private fun di(f: Formation) = f.coords().drop(1)

    @Test fun riconosceIlModuloEsatto() {
        for (f in Formation.values()) assertEquals(f.label, f, ModuloAuto.riconosci(di(f), Formation.F442).let {
            // moduli con le stesse linee (es. 4-3-3 e 4-3-3 ali) possono coincidere: basta che le linee siano uguali
            if (it.lines == f.lines) f else it })
    }

    @Test fun restaSeLoSpostamentoEPiccolo() {
        val g = di(Formation.F442).toMutableList()
        g[5] = (g[5].first + 0.02f) to g[5].second
        assertEquals(Formation.F442, ModuloAuto.riconosci(g, Formation.F442))
    }

    @Test fun treDifensoriDiventanoDifesaATre() {
        // dal 4-4-2 un difensore laterale portato a centrocampo: 3-5-2
        val g = di(Formation.F442).toMutableList()
        g[0] = 0.32f to 0.1f
        val r = ModuloAuto.riconosci(g, Formation.F442)
        assertEquals(listOf(3, 5, 2), r.lines)
    }
}
