package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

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
        val r = f442.toMutableList(); r[1] = "DC"; r[2] = "DC"; r[3] = "DC"; r[4] = "DC"; r[5] = "CA"; r[6] = "CA"
        assertEquals("Personalizzata 4-2-4", ModuloEffettivo.nome(r, Formation.F442))
    }

    @Test fun undiciIncompletoRestaIlModuloScelto() {
        assertEquals("4-4-2", ModuloEffettivo.nome(f442.take(6), Formation.F442))
    }
}
