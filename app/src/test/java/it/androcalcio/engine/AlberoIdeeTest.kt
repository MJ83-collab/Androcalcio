package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlberoIdeeTest {
    @Test fun ogniIdeaHaUnPostoSoloNellAlbero() {
        for (r in IdeeStaff.Ruolo.values()) {
            val nodi = AlberoIdee.rami(r).flatMap { it.radice.tutti() }.map { it.id }
            assertEquals("$r", IdeeStaff.di(r).filter { it.tipo != IdeeStaff.Tipo.EVENTO }.map { it.id }.sorted(), nodi.sorted())
            assertTrue("$r troppo largo", AlberoIdee.rami(r).all { it.radice.foglie <= 4 && it.radice.altezza in 2..4 })
            for (ramo in AlberoIdee.rami(r)) { val p = AlberoIdee.disponi(ramo)
                assertEquals(ramo.radice.tutti().size, p.size)
                for (g in p.groupBy { it.riga }.values) g.zipWithNext { a, b -> assertTrue("${ramo.nome} ${a.id} ${b.id}", b.x - a.x > 0.99f / ramo.radice.foglie) } }
        }
    }

    @Test fun siAprePassoDopoPasso() {
        var s = IdeeStaff.Stato()
        assertTrue(AlberoIdee.aperta("VI9", s)); assertFalse(AlberoIdee.aperta("VI10", s)); assertFalse(AlberoIdee.aperta("VI12", s))
        s = s.copy(servizi = setOf("VI9")); assertTrue(AlberoIdee.aperta("VI10", s)); assertTrue(AlberoIdee.aperta("VI11", s)); assertFalse(AlberoIdee.aperta("VI12", s))
        s = s.copy(provate = AlberoIdee.provate(s), servizi = emptySet()); assertTrue("sospeso, ma resta aperto", AlberoIdee.aperta("VI10", s))
        assertTrue("sotto una scheda", AlberoIdee.aperta("VI18", s)); assertTrue(AlberoIdee.aperta("VI17", s))
        // carriera vecchia: quello che era attivo in fondo al ramo resta usabile
        val v = IdeeStaff.Stato(strutture = setOf("G9"), scelte = mapOf("G1" to 2, "G2" to 0)); assertTrue(AlberoIdee.aperta("G9", v)); assertFalse(AlberoIdee.aperta("G8", v))
        assertEquals(setOf("G9", "G1"), AlberoIdee.provate(v))
    }

    @Test fun ogniIdeaHaIlSuoDisegno() {
        assertEquals(IdeeStaff.TUTTE.size, DisegniIdee.quanti)
        val visti = HashMap<Pair<String, String>, String>()
        for (i in IdeeStaff.TUTTE) { val d = DisegniIdee.di(i.id); assertTrue(i.id, d != null); assertTrue("${i.id} uguale a ${visti[d]}", visti.put(d!!, i.id) == null)
            assertTrue(DisegniIdee.forme(d.first).isNotEmpty() && DisegniIdee.forme(d.second).isNotEmpty()) }
        for (n in DisegniIdee.SEGNI.keys) for (f in DisegniIdee.forme(n)) assertEquals(n, mapOf('c' to 3, 'o' to 4, 'r' to 5)[f.tipo] ?: 0, f.misure.size)
    }
}
