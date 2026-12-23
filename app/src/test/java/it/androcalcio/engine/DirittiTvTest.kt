package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DirittiTvTest {
    @Test fun offerteECodifica() {
        val o = DirittiTv.offerte(7_000_000, 10, Random(1))
        assertEquals(3, o.count { it.tipo == DirittiTv.Tipo.TV })
        assertEquals(2, o.count { it.tipo == DirittiTv.Tipo.STREAMING })
        assertTrue(o.all { it.totale in 800_000..8_000_000 })
        assertEquals(o, DirittiTv.decodeOfferte(DirittiTv.encodeOfferte("2026/27", o), "2026/27"))
        assertNull(DirittiTv.decodeOfferte(DirittiTv.encodeOfferte("2026/27", o), "2027/28"))
    }

    @Test fun mesiEQuota() {
        assertEquals(10, DirittiTv.mesiRimasti(7))
        assertEquals(10, DirittiTv.mesiRimasti(8))
        assertEquals(5, DirittiTv.mesiRimasti(1))
        assertEquals(1, DirittiTv.mesiRimasti(5))
        val c = DirittiTv.Contratto("2026/27", DirittiTv.Tipo.TV, "TeleCampo", 4_000_000, DirittiTv.Orario.SABATO_SERA, 5)
        assertEquals(2_000_000L, DirittiTv.daTogliere(5_000_000, listOf(c)))
        assertEquals(listOf(c), DirittiTv.decodeContratti(DirittiTv.encodeContratti(listOf(c))))
    }
}
