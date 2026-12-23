package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OminiVoltoTest {
    private val lettere = ".HhSsEMmNCcKBbdzGVFOWw"
    private val alto = Falso3D.PIXEL_ALTO + OminiVolto.SOPRA

    private fun controlla(a: OminiVolto.Aspetto) {
        Falso3D.PASSI.indices.forEach { p ->
            val d = OminiVolto.disegno(a, p)
            assertEquals(alto, d.size)
            d.forEach { r -> assertEquals(r, Falso3D.PIXEL_LARGO, r.length); assertTrue(r, r.all { it in lettere }) }
        }
    }

    @Test
    fun tutteLeVociDellEditorSiDisegnano() {
        fun n(campo: Int) = AvatarGen.CAMPI[campo].n
        (0 until n(AvatarGen.TAGLIO)).forEach { controlla(OminiVolto.Aspetto(taglio = it)) }
        (0 until n(AvatarGen.BARBA)).forEach { controlla(OminiVolto.Aspetto(barba = it)) }
        (0 until n(AvatarGen.OCCHIALI)).forEach { controlla(OminiVolto.Aspetto(occhiali = it)) }
        for (c in 0..2) controlla(OminiVolto.Aspetto(corporatura = c, portiere = true, fascia = 1, orecchino = true))
    }

    @Test
    fun tagliEBarbeSonoDiversiTraLoro() {
        val tagli = (0 until AvatarGen.CAMPI[AvatarGen.TAGLIO].n).map { OminiVolto.disegno(OminiVolto.Aspetto(taglio = it), 0) }
        assertEquals(tagli.size, tagli.toSet().size)
        val barbe = (0 until AvatarGen.CAMPI[AvatarGen.BARBA].n).map { OminiVolto.disegno(OminiVolto.Aspetto(barba = it), 0) }
        assertEquals(barbe.size, barbe.toSet().size)
    }

    @Test
    fun corporaturaCambiaLaLarghezzaENonIlNumero() {
        fun d(c: Int) = OminiVolto.disegno(OminiVolto.Aspetto(corporatura = c), 0)
        fun pieni(c: Int) = d(c).sumOf { r -> r.count { it != '.' } }
        assertTrue(pieni(OminiVolto.SNELLO) < pieni(OminiVolto.NORMALE))
        assertTrue(pieni(OminiVolto.NORMALE) < pieni(OminiVolto.ROBUSTO))
        for (c in 0..2) assertEquals(16, d(c).sumOf { r -> r.count { it == 'N' } })
    }

    @Test
    fun soloIlPortiereHaIGuanti() {
        fun guanti(p: Boolean) = OminiVolto.disegno(OminiVolto.Aspetto(portiere = p), 0).sumOf { r -> r.count { it == 'W' || it == 'w' } }
        assertEquals(0, guanti(false))
        assertTrue(guanti(true) > 0)
    }

    @Test
    fun portiereConColoreFissoEDiversoDalleMaglie() {
        val c = OminiVolto.magliaPortiere("Squadra A", emptyList())
        assertEquals(c, OminiVolto.magliaPortiere("Squadra A", emptyList()))
        assertNotEquals(c, OminiVolto.magliaPortiere("Squadra A", listOf(c)))
    }

    @Test
    fun coloriPerOgniVoceDiScarpiniEGuanti() {
        val s = (0 until AvatarGen.CAMPI[AvatarGen.SCARPINI].n).map { OminiVolto.coloreScarpini(it) }
        val g = (0 until AvatarGen.CAMPI[AvatarGen.GUANTI].n).map { OminiVolto.coloreGuanti(it) }
        assertEquals(s.size, s.toSet().size); assertEquals(g.size, g.toSet().size)
    }
}
