package it.androcalcio.ui.components

import it.androcalcio.engine.CoppeEuropee
import org.junit.Assert.assertEquals
import org.junit.Test

class TrofeiTest {
    @Test fun coppaSudamericanaHaIlSuoTrofeo() {
        // Albo d'oro: il nome della coppa sudamericana non va confuso con quella europea
        assertEquals(TipoTrofeo.SUD, trofeoDa(CoppeEuropee.Coppa.SUD.nome))
        assertEquals(TipoTrofeo.CAMPIONI, trofeoDa(CoppeEuropee.Coppa.CAMPIONI.nome))
        assertEquals(TipoTrofeo.EUROPA, trofeoDa(CoppeEuropee.Coppa.EUROPA.nome))
    }
}
