package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FigureHDTest {
    private val fig = FigureHD(File("src/main/assets/giocatori.bin").readBytes())
    private val tinta = FigureHD.Tinta(0xE0A078, 0x222222, -1, 0xC81E32, 0x1020E0, 0xFFFFFF, Maglie.Stile.STRISCE, 0xC81E32, 0xFFFFFF, 0x111111, 0xFFFFFF, false, 10, 0xFFE000)

    @Test fun ogniMossaHaLaSuaFigura() {
        val gesti = Esultanza.Gesto.values().flatMap { g -> (0..40).map { Esultanza.pose(g, it * 0.1f) } } + Esultanza.DELUSO
        for (p in gesti) for (v in listOf(0f, 1f, 2f, 7f)) for (id in 1L..4L) {
            val m = FigureHD.mossa(p, v, -0.3f, 3.7f, id, id > 2)
            assertNotNull("$p", m)
            assertTrue(m!!.k in 0f..1f)
            for (e in listOf(10f, 28f, 48f, 70f)) assertNotNull("${m.nome} $e", fig.voce(m.nome, e))
        }
        assertNull(FigureHD.mossa(Esultanza.Pose(rot = 90f, sy = 0.6f), 0f, 0f, 0f, 1L, false))   // ferito a terra: figura vecchia
    }

    @Test fun tutteLeFigureSiAprono() {
        for (n in fig.nomi) for (e in listOf(10f, 28f, 48f)) {
            val v = fig.voce(n, e)!!
            for (f in 0 until v.n) for (d in 0 until v.dir) for (t in intArrayOf(0, 4)) {
                val a = fig.apri(v, f, d, t)
                assertTrue(a.p.count { it.toInt() != 0 } > a.w * a.h / 8)
                assertTrue(a.p.all { (it.toInt() and 255) shr 3 <= 22 })
            }
        }
    }

    @Test fun coloriENumero() {
        val v = fig.voce("fermo", 10f)!!
        fun gialli(dir: Int, num: Int): Int { val a = fig.apri(v, 0, dir, 1); val c = FigureHD.colora(a, FigureHD.Vestito(tinta.copy(num = num)))
            return c.count { val r = (it shr 16) and 255; val g = (it shr 8) and 255; val b = it and 255; r > 180 && g > 160 && b < 60 } }
        assertTrue(gialli(8, 10) > 30)            // di schiena si legge il numero
        assertEquals(0, gialli(0, 10))            // davanti no
        assertEquals(0, gialli(8, 0))             // senza numero
    }

    @Test fun corsaSecondoLaVelocita() {
        fun n(v: Float) = FigureHD.mossa(Esultanza.Pose.FERMA, v, 0f, 0f, 1L, false)!!.nome
        assertEquals("fermo", n(0f)); assertEquals("cammina", n(1.5f)); assertEquals("corre", n(6f))
        assertEquals("pronto", FigureHD.mossa(Esultanza.Pose.FERMA, 0f, 0f, 0f, 1L, true)!!.nome)
    }

    @Test fun tiroEPassaggio() {
        for (tiro in listOf(true, false)) {
            val v = fig.voce(if (tiro) "tiro" else "passa", 48f)!!
            val visti = (0..100).map { val m = FigureHD.calcio(tiro, it / 100f); (m.k * v.n).toInt() }
            assertEquals((0 until v.n).toList(), visti.distinct())     // tutti i fotogrammi, in ordine
            assertEquals(if (tiro) 5 else 3, visti[61])                 // il tocco è a 0,6
        }
        assertEquals(0.6f, FigureHD.puntoCalcio(0.43f, true), 0.001f)
        assertTrue(FigureHD.puntoCalcio(0f, false) > 0.55f)
    }

    @Test fun braccioAdAeroplano() {
        assertTrue(Esultanza.poseMarcatoreFasi(Esultanza.Tipo.AEROPLANO, 1f).aereo)
        assertFalse(Esultanza.poseMarcatoreFasi(Esultanza.Tipo.ISS_PUGNO, 1f).aereo)
    }

    @Test fun metaGrandezzaTieneITrasparenti() {
        val c = FigureHD.meta(intArrayOf(0, 0, 0, -1, 0, 0, 0, -1, 0), 3, 3)
        assertEquals(4, c.size); assertEquals(0, c[1] ushr 24); assertEquals(63, c[2] ushr 24)
    }

    @Test fun tagliDellaScheda() {
        for (i in 0..30) assertTrue(FigureHD.taglio(i, 1L) in 0..4)
        assertEquals(0, FigureHD.taglio(3, 1L)); assertEquals(3, FigureHD.taglio(6, 1L)); assertEquals(2, FigureHD.taglio(7, 1L))
    }
}
