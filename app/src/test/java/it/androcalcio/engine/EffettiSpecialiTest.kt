package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EffettiSpecialiTest {
    private val Fx = EffettiSpeciali.Fx.values()
    private fun tiro(daX: Float, esito: ScenaTiro.Esito = ScenaTiro.Esito.GOL, tipo: TipoGol.Tipo = TipoGol.Tipo.RASOTERRA, volo: Float = 0.8f, id: Long = 9L, aY: Float = 0.53f, alto: Boolean = false) =
        ScenaTiro.Tiro(true, esito, daX, 0.5f, if (esito == ScenaTiro.Esito.PARATA) 0.945f else 1.01f, aY, 0f, volo, id, alto, tipo, portiere = if (id % 2 == 1L) Portieri.Dati(95, 95) else Portieri.Dati(25, 60))

    @Test fun quarantunoEffettiPiuLeStranezze() {
        assertEquals(41, EffettiSpeciali.NORMALI.size); assertTrue(Fx.count { it.assurdo } >= 10)
        assertEquals(Fx.size, Fx.map { it.nome }.toSet().size)
    }

    @Test fun laPallaPrendeFuocoSoloDaLontano() {
        assertEquals(EffettiSpeciali.Fx.FUOCO, EffettiSpeciali.sciaDi(tiro(0.75f), false, false))
        assertNull(EffettiSpeciali.sciaDi(tiro(0.92f), false, false))
        assertEquals(EffettiSpeciali.Fx.GHIACCIO, EffettiSpeciali.sciaDi(tiro(0.75f), true, false))
        assertEquals(EffettiSpeciali.Fx.STELLE, EffettiSpeciali.sciaDi(tiro(0.9f, tipo = TipoGol.Tipo.ROVESCIATA), false, false))
    }

    /** Una partita di prova con tutte le situazioni: ogni effetto si vede almeno una volta e non restano mai troppe particelle. */
    @Test fun siVedonoTutti() {
        val visti = HashSet<EffettiSpeciali.Fx>()
        fun gira(sec: Float, hz: Float = 60f, assurda: Boolean = false, livello: Int = 2, f: (Float) -> EffettiSpeciali.Scena): Int {
            val m = EffettiSpeciali.Memoria(5); var t = 0f; var massimo = 0
            while (t < sec) { EffettiSpeciali.passo(m, f(t)); massimo = maxOf(massimo, m.vive.size); val g = EffettiSpeciali.messaggio(m, f(t)); assertTrue(g, !g.contains("NaN") && (g.isEmpty() || g.split(",").size % 7 == 0)); t += 1f / hz }
            visti += m.visti; assertTrue("$massimo", massimo <= 262); return massimo
        }
        fun sc(t: Float, x: Tiro? = null, bx: Float = 50f, by: Float = 34f, bz: Float = 0f, uomini: List<EffettiSpeciali.Uomo> = emptyList(), fermo: String? = null, gesto: Arbitri.Gesto = Arbitri.Gesto.NESSUNO,
               festa: EffettiSpeciali.Festa? = null, pioggia: Boolean = false, neve: Boolean = false, vento: Vento.Stato = Vento.CALMO, piazzato: Boolean = false, cure: Pair<Float, Float>? = null, assurda: Boolean = false, hz: Float = 60f) =
            EffettiSpeciali.Scena(1f / hz, bx, by, bz, uomini, x?.t, fermo, gesto, 52f to 30f, festa, pioggia, neve, vento, piazzato, false, cure, assurda = assurda)
        val T = TipoGol.Tipo.values().toList(); val E = ScenaTiro.Esito.values().toList()
        for (tipo in T) for (e in E) for (da in listOf(0.72f, 0.88f)) for (neve in listOf(false, true)) for (id in 1L..12L) {
            val t0 = tiro(da, e, tipo, if (da > 0.8f) 0.42f else 0.8f, id * 13L, if (e == ScenaTiro.Esito.FUORI) 0.57f else 0.5f + 0.004f * id, id % 2 == 0L)
            gira(1.2f) { t -> val k = (t / t0.volo).coerceAtMost(1f); sc(t, Tiro(t0.copy(t = t)), (t0.daX + (t0.aX - t0.daX) * k) * 105f, (0.5f + (t0.aY - 0.5f) * k) * 68f, 0.6f, neve = neve, piazzato = tipo == TipoGol.Tipo.DA_FUORI) }
        }
        for (pioggia in listOf(false, true)) for (g in Animazioni.Gesto.values()) gira(1f) { t -> sc(t, bx = 50f + 14f * t, pioggia = pioggia, neve = !pioggia && g.ordinal % 2 == 0,
            uomini = listOf(EffettiSpeciali.Uomo(3, 50f + (if (t < 0.7f) 9f * t else 6.3f), 34f, true, false, if (t > 0.3f) g else Animazioni.Gesto.NESSUNO, aTerra = g == Animazioni.Gesto.SCIVOLATA))) }
        gira(2f) { t -> sc(t, bx = 20f + 16f * t, bz = 4f, uomini = listOf(EffettiSpeciali.Uomo(3, 20f + 9f * t.coerceAtMost(1.2f), 34f, true, false, Animazioni.Gesto.NESSUNO)), vento = Vento.Stato(2, 1f, 0.3f)) }
        gira(2f) { t -> sc(t, bx = 50f + 8f * t, uomini = listOf(EffettiSpeciali.Uomo(3, 49.6f + 8f * t, 34f, true, false, Animazioni.Gesto.NESSUNO))) }
        gira(7f) { t -> sc(t, festa = EffettiSpeciali.Festa(90f, 20f, t, true, true, 3, true)) }
        for (g in Arbitri.Gesto.values()) gira(1f) { t -> sc(t, fermo = "VAR · L'ARBITRO", gesto = if (t > 0.2f) g else Arbitri.Gesto.NESSUNO, cure = 40f to 30f) }
        assertEquals(emptySet<EffettiSpeciali.Fx>(), EffettiSpeciali.NORMALI.toSet() - visti)
        // Modalità Testoni: due minuti di gioco
        val gesti = listOf(Animazioni.Gesto.INCIAMPO, Animazioni.Gesto.PROTESTA, Animazioni.Gesto.CONTRASTO, Animazioni.Gesto.NESSUNO)
        gira(120f, assurda = true) { t -> val x = if (t % 9f < 1.5f) Tiro(tiro(0.9f, E[(t / 9f).toInt() % 3], volo = 0.6f, id = 3, aY = 0.56f).copy(t = t % 9f)) else null
            sc(t, x, assurda = true, fermo = if (t % 20f > 17f) "FALLO" else null, uomini = (3L..8L).map { i -> EffettiSpeciali.Uomo(i, 48f + i, 33f, i % 2 == 0L, false, gesti[((t / 2f).toInt() + i.toInt()) % 4]) }) }
        assertEquals(emptySet<EffettiSpeciali.Fx>(), Fx.toSet() - visti)
    }
    private class Tiro(val t: ScenaTiro.Tiro)

    @Test fun senzaTestoniTornaTuttoNormale() {
        val m = EffettiSpeciali.Memoria(2); val u = listOf(EffettiSpeciali.Uomo(3, 50f, 34f, true, false, Animazioni.Gesto.NESSUNO))
        repeat(60 * 40) { EffettiSpeciali.passo(m, EffettiSpeciali.Scena(1f / 60f, 50f, 34f, 0f, u, assurda = true)) }
        EffettiSpeciali.passo(m, EffettiSpeciali.Scena(1f / 60f, 50f, 34f, 0f, u))
        assertTrue(m.corpi.isEmpty() && m.teste.isEmpty() && m.palla == -1 && m.pallaGrande == 1f)
    }
}
