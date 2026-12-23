package it.androcalcio.engine

import org.junit.Assert.assertTrue
import org.junit.Test

class MaglieTrameTest {
    @Test fun almenoTrentaTrame() = assertTrue(Maglie.Stile.values().size >= 30)

    @Test fun ogniTramaHaUnDisegnoValido() {
        Maglie.Stile.values().forEach { st ->
            val m = Maglie.motivo(st)
            if (st != Maglie.Stile.TINTA && st != Maglie.Stile.SFUMATO && st != Maglie.Stile.MANICHE) assertTrue(st.name, m.isNotEmpty())
            m.forEach { f -> assertTrue(st.name, f.uv.size >= 6 && f.uv.size % 2 == 0 && f.colore in 2..3) }
        }
    }

    @Test fun tutteLeTrameNuoveSonoInUnMarchio() {
        val usate = (Maglie.MARCHI + Maglie.CLUB).flatMap { it.stili }.toSet()
        Maglie.Stile.values().forEach { assertTrue(it.name, it in usate) }
    }
}
