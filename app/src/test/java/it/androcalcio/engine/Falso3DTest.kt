package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class Falso3DTest {
    private val eps = 0.01f

    @Test
    fun centroDelCampoInOrigine() {
        val p = Falso3D.proj(0.5f, 0.5f)
        assertEquals(0f, p.x, eps); assertEquals(0f, p.y, eps)
    }

    @Test
    fun rotazioneDi40GradiESchiacciamento() {
        // Porta destra: 52,5 m sull'asse lungo, ruotata di 40° e schiacciata al 60% in verticale
        val p = Falso3D.proj(1f, 0.5f)
        val r = Math.toRadians(40.0)
        assertEquals((52.5 * Math.cos(r)).toFloat(), p.x, eps)
        assertEquals((52.5 * Math.sin(r) * 0.6).toFloat(), p.y, eps)
    }

    @Test
    fun quotaAlzaLaPalla() {
        val a = Falso3D.proj(0.3f, 0.7f)
        val b = Falso3D.proj(0.3f, 0.7f, quota = 2f)
        assertEquals(a.x, b.x, eps); assertEquals(a.y - 2f, b.y, eps)
    }

    @Test
    fun telecameraSiAvvicinaAllaPalla() {
        val t = Falso3D.Telecamera(40f, 25f)
        t.salta(0.5f, 0.5f)
        val prima = hypot(t.centro.x - Falso3D.proj(0.6f, 0.5f).x, t.centro.y - Falso3D.proj(0.6f, 0.5f).y)
        t.segui(0.6f, 0.5f)
        val dopo = hypot(t.centro.x - Falso3D.proj(0.6f, 0.5f).x, t.centro.y - Falso3D.proj(0.6f, 0.5f).y)
        assertTrue(dopo < prima)
        repeat(200) { t.segui(0.6f, 0.5f) }
        assertEquals(Falso3D.proj(0.6f, 0.5f).x, t.centro.x, 0.05f)
    }

    @Test
    fun telecameraNonEsceDalCampo() {
        val t = Falso3D.Telecamera(40f, 25f)
        val l = Falso3D.limiti()
        listOf(0f to 0f, 1f to 1f, 0f to 1f, 1f to 0f).forEach { (x, y) ->
            t.salta(x, y)
            assertTrue(t.centro.x - 20f >= l[0] - eps && t.centro.x + 20f <= l[2] + eps)
            assertTrue(t.centro.y - 12.5f >= l[1] - eps && t.centro.y + 12.5f <= l[3] + eps)
        }
    }

    @Test
    fun vistaPiuGrandeDelCampoRestaAlCentro() {
        val t = Falso3D.Telecamera(500f, 500f)
        t.salta(0f, 0f)
        val l = Falso3D.limiti()
        assertTrue(abs(t.centro.x - (l[0] + l[2]) / 2) < eps)
    }

    @Test
    fun ominiHdVentiquattroPerTrentaquattro() {
        assertEquals(24, Falso3D.PIXEL_LARGO)
        assertEquals(34, Falso3D.PIXEL_ALTO)
        assertEquals(2, Falso3D.PASSI.size)
        Falso3D.PASSI.forEach { f ->
            assertEquals(Falso3D.PIXEL_ALTO, f.size)
            f.forEach { r -> assertEquals(r, Falso3D.PIXEL_LARGO, r.length); assertTrue(r.all { it in ".HhSsEMmNCcKB" }) }
        }
    }

    @Test
    fun trattiRicompongonoIlDisegno() {
        Falso3D.PASSI.forEachIndexed { i, f ->
            val g = f.map { CharArray(it.length) { '.' } }
            Falso3D.TRATTI[i].forEach { t -> for (c in t.colonna until t.colonna + t.lungo) g[t.riga][c] = t.tipo }
            assertEquals(f, g.map { String(it) })
        }
    }

    @Test
    fun passoCambiaCamminando() {
        val a = Falso3D.passo(0.5f, 0.5f)
        assertTrue(a in 0..1)
        assertTrue((0..20).map { Falso3D.passo(0.5f + it * 0.005f, 0.5f) }.toSet().size == 2)
    }

    private fun ev(t: EventType, testo: String = "", id: Long = 0) = MatchEvent(10, t, true, testo, 0.5f, 0.5f, id)

    @Test
    fun scritteInItaliano() {
        assertEquals(listOf("GOL!"), Falso3D.scritta(ev(EventType.GOAL, "Gol su Punizione! X")))
        assertEquals(listOf("FALLO", "AMMONITO"), Falso3D.scritta(ev(EventType.YELLOW)))
        assertEquals(listOf("FALLO", "ESPULSO"), Falso3D.scritta(ev(EventType.RED)))
        assertEquals(listOf("FALLO"), Falso3D.scritta(ev(EventType.SAVE, "Punizione di X, para il portiere")))
        assertEquals(listOf("FALLO"), Falso3D.scritta(ev(EventType.MISS, "Rigore di X, fuori")))
        assertEquals(null, Falso3D.scritta(ev(EventType.MISS, "Calcio d'angolo di X, fuori")))
        assertEquals(null, Falso3D.scritta(ev(EventType.SAVE, "Tiro di X")))
    }

    @Test
    fun cartelliniContati() {
        val c = Falso3D.cartellini(listOf(ev(EventType.YELLOW, id = 1), ev(EventType.YELLOW, id = 2),
            ev(EventType.YELLOW, id = 2), ev(EventType.RED, id = 3), ev(EventType.GOAL, id = 4)))
        assertEquals(mapOf(1L to 1, 2L to 2, 3L to 2), c)
    }

    @Test
    fun palloneAlCentroDellaVista() {
        val t = Falso3D.Telecamera(40f, 25f)
        t.salta(0.5f, 0.5f)
        val v = t.aVista(Falso3D.proj(0.5f, 0.5f))
        assertEquals(20f, v.x, eps); assertEquals(12.5f, v.y, eps)
    }
}
