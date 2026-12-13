package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lavoro 97: foto delle classifiche finali e controllo alla stagione dopo. */
class ArchivioClassificheTest {
    private val r = ArchivioClassifiche.Riga(7, "Valce", 90, 38)
    private val foto = ArchivioClassifiche.Foto(7, "Italia", "Serie B", 38, 1,
        mapOf("Italia|Serie B" to listOf(r, ArchivioClassifiche.Riga(3, "Padova, FC", 70, 38)),
            "Italia|Serie A" to listOf(ArchivioClassifiche.Riga(1, "Inter NA", 88, 38))))

    @Test fun encodeDecode() {
        val d = ArchivioClassifiche.decode(ArchivioClassifiche.encode(foto))!!
        assertEquals(foto, d)
        assertEquals(1, d.pos)
        assertNull(ArchivioClassifiche.decode(null))
        assertNull(ArchivioClassifiche.decode("x"))
    }

    @Test fun controllo() {
        // tutto giusto: campione e promosso
        assertNull(ArchivioClassifiche.controlla(foto, "2027/28", "Valce", "Serie A", false))
        // il caso di Marco: primo, ma l'albo dice Padova e la squadra resta in B
        val m = ArchivioClassifiche.controlla(foto, "2027/28", "Padova, FC", "Serie B", false)
        assertNotNull(m)
        assertTrue(m!!.contains("Padova, FC") && m.contains("Sei rimasto in Serie B"))
        // non primo: nessun avviso
        val secondo = foto.copy(mioId = 3, posVista = 2)
        assertNull(ArchivioClassifiche.controlla(secondo, "2027/28", "Valce", "Serie B", false))
        // massima serie: restare è normale
        assertNull(ArchivioClassifiche.controlla(foto.copy(campionato = "Serie A", leghe = mapOf("Italia|Serie A" to listOf(r))), "2027/28", "Valce", "Serie A", true))
    }
}
