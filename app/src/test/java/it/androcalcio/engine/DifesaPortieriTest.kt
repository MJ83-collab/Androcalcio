package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class DifesaPortieriTest {
    private fun tiro(esito: ScenaTiro.Esito, aY: Float, volo: Float = 0.45f, alto: Boolean = false, id: Long = 5, d: Portieri.Dati = Portieri.Dati(80, 80)) =
        ScenaTiro.Tiro(true, esito, 0.85f, 0.42f, if (esito == ScenaTiro.Esito.PARATA) 0.945f else 1.012f, aY, 0f, volo, id, alto, portiere = d)

    @Test fun ilPortiereNonSaltaMaiDaUnPostoAllAltro() {
        for (e in ScenaTiro.Esito.values()) for (y in listOf(0.45f, 0.49f, 0.505f, 0.53f, 0.55f)) for (alto in listOf(false, true)) for (id in 1L..12L) {
            val t0 = tiro(e, y, alto = alto, id = id); var p = Portieri.posizione(t0); var s = 0f; var t = 0f
            while (t < ScenaTiro.DURATA) {
                val q = Portieri.posizione(t0.copy(t = t)); val v = abs(q.second - p.second) * Falso3D.LARGHEZZA * 60f
                assertTrue("$e $y $id a $t: ${v} m/s", v < 13f)
                Portieri.secondi(t0.copy(t = t))?.let { assertTrue(it >= s - 1e-4f); s = it }
                p = q; t += 1 / 60f
            }
            assertNull(Portieri.secondi(t0.copy(t = 3.3f)))
        }
    }

    @Test fun sullaParataLeManiArrivanoSullaPalla() {
        for (y in listOf(0.45f, 0.47f, 0.54f, 0.55f)) for (id in 1L..20L) {
            val t = tiro(ScenaTiro.Esito.PARATA, y, id = id).let { it.copy(aY = Portieri.raggiungibile(it)) }.let { it.copy(t = it.volo) }; val m = Portieri.mossa(t)
            val mani = Portieri.posizione(t).second + Portieri.lato(t) * m.reach / Falso3D.LARGHEZZA
            if (m.lati && Portieri.lontano(t) > m.reach) assertEquals("$m", t.aY, mani, 0.004f)
        }
    }

    @Test fun riflessiEParataContano() {
        assertTrue(Portieri.ritardo(95) < Portieri.ritardo(30) - 0.05f)
        fun prese(d: Portieri.Dati) = (1L..200L).count { Portieri.trattiene(tiro(ScenaTiro.Esito.PARATA, 0.545f, id = it, d = d)) }
        assertTrue("${prese(Portieri.Dati(90, 90))} contro ${prese(Portieri.Dati(35, 35))}", prese(Portieri.Dati(90, 90)) > prese(Portieri.Dati(35, 35)) * 1.5)
    }

    @Test fun chiPressaStaFraPallaEPorta() {
        val m = Difesa.distanzaMarcatura(Duelli.Atleta(en = 60, ag = 60))
        val (x, y) = Difesa.postoPressa(0.6f, 0.3f, false, m)
        assertTrue(x > 0.6f && y > 0.3f); assertEquals(m, Difesa.metri(x, y, 0.6f, 0.3f), 0.01f)
        assertTrue(Difesa.distanzaMarcatura(Duelli.Atleta(en = 90, ag = 95)) < Difesa.distanzaMarcatura(Duelli.Atleta(en = 40, ag = 20)) - 0.6f)
        val pos = List(22) { 0.1f + 0.03f * it to 0.5f }
        assertEquals(17, Difesa.chiPressa(pos, 11..21, 0.61f, 0.5f, -1, emptySet()))
        assertEquals(-1, Difesa.chiPressa(pos, 11..21, 0.61f, 0.5f, -1, (11..21).toSet()))
    }

    @Test fun sulTiroIDifensoriSiButtanoMaNonToccanoLaPalla() {
        val pos = List(22) { 0.1f to 0.1f }.toMutableList(); pos[13] = 0.88f to 0.505f; pos[14] = 0.90f to 0.53f; pos[15] = 0.5f to 0.9f
        val r = Difesa.sulTiro(pos, 11..21, { Duelli.Atleta(en = 80, ag = 80) }, 0.84f, 0.5f, 0.99f, 0.5f, 0.4f, false)
        assertEquals(setOf(13, 14), r.map { it.chi }.toSet())
        assertEquals(Difesa.Azione.MURO, r.first { it.chi == 13 }.azione); assertEquals(Difesa.Azione.SCIVOLATA, r.first { it.chi == 14 }.azione)
        assertEquals(setOf(Difesa.Azione.STACCO), Difesa.sulTiro(pos, 11..21, { Duelli.Atleta() }, 0.84f, 0.5f, 0.99f, 0.5f, 0.4f, true).map { it.azione }.toSet())
    }

    @Test fun leccataDopoLIntro() {
        val r = kotlin.random.Random(4); var u = -1; val viste = mutableSetOf<Int>()
        repeat(400) { val k = Leccata.scegli(u, r); assertTrue(k != u && k in BiagioScenette.TUTTE.indices); u = k; viste += k }
        assertEquals(BiagioScenette.TUTTE.size, viste.size)
        assertEquals(0, Leccata.figura(0f)); assertEquals(Leccata.FIGURE - 1, Leccata.figura(Leccata.DURATA)); assertEquals(0f, Leccata.visibile(Leccata.DURATA), 0f)
    }

    @Test fun cadutaIntera() {
        for (d in listOf(1.6f, 2.8f)) { var p = -1f; var t = 0f; while (t < d) { val k = Difesa.puntoCaduta(t, d); assertTrue(k in 0f..1f); assertTrue("$d $t", k > p - 0.06f); p = k; t += 1 / 60f }; assertTrue(p > 0.9f) }
    }

    @Test fun arbitriSempreGliStessi() {
        assertEquals(12, Disciplina.ARBITRI.map { it.nome }.toSet().size)
        assertEquals(24, Disciplina.ARBITRI.sumOf { it.severita }); assertEquals(24, Disciplina.ARBITRI.sumOf { it.capacita })
        for (k in 1..40) { val a = Disciplina.arbitro(k, 7); assertEquals(a, Disciplina.ARBITRI.first { it.nome == a.nome }) }
        fun fischi(dist: Float, v: Int) = (0 until 1000).count { Contrasto.verdetto(2, 2, 1f, it / 1000f, 0.5f, v, dist) == Contrasto.Verdetto.FISCHIA }
        assertTrue(fischi(35f, 2) < fischi(15f, 2))
        assertTrue(Arbitri.corsa(3, false) > Arbitri.corsa(1, false))
    }

    private fun uomo(id: Long, nome: String, morale: Int, ruolo: String = "C") = Player(id = id, teamId = 1, name = nome, role = ruolo, age = 26, overall = 70, morale = morale, salary = 1000, nationality = "IT")
    private fun mente(v: Int) = IntArray(Mente.N) { v }

    @Test fun carattereEMoraleDecidonoLaReazione() {
        val forti = (1L..60L).map { ReazioneGol.modo(uomo(it, "Rossi $it", 90), mente(85), false, 1, 3) }; val deboli = (1L..60L).map { ReazioneGol.modo(uomo(it, "Rossi $it", 15), mente(20), false, 3, 3) }
        assertTrue(forti.count { it.su } > 50); assertTrue(deboli.count { it.su } < 5)
        assertTrue(forti.toSet().size >= 3 && deboli.toSet().size >= 3)
        for (m in ReazioneGol.Modo.values()) assertTrue(m.mossa, m.mossa in Scena83K.MOSSE)
        for (a in Difesa.Azione.values()) assertTrue(a.nome, a.nome in Scena83K.MOSSE)
        for (m in Portieri.Mossa.values()) if (m.lati) { assertTrue(m.nome + "S" in Scena83K.MOSSE); assertTrue(m.nome + "D" in Scena83K.MOSSE) } else assertTrue(m.nome in Scena83K.MOSSE)
        for (g in Arbitri.Gesto.values()) Scena83K.arbitro(g)?.let { assertTrue(it in Scena83K.MOSSE) }
    }

    @Test fun laPanchinaScuoteLaSquadra() {
        val xi = (1L..11L).map { uomo(it, "Bianchi $it", 50) }; val m = { _: Player -> mente(50) }
        val senza = ReazioneGol.scossa(xi, m, 1, 30, 30); val con = ReazioneGol.scossa(xi, m, 1, 90, 90)
        assertTrue(con > senza); assertTrue(ReazioneGol.sprono(-0.8, 70) > -0.3)
        assertTrue(ReazioneGol.scossa(xi, m, 4, 50, 50) < ReazioneGol.scossa(xi, m, 1, 50, 50))
        assertEquals(1.0, ReazioneGol.attacco(1.0, 13), 0.0); assertEquals(1.0, ReazioneGol.subito(-1.0, -1), 0.0)
        assertTrue(ReazioneGol.attacco(1.0, 0) in 1.08..1.1); assertTrue(ReazioneGol.attacco(-1.0, 0) in 0.90..0.92)
        val media = (0 until 300).map { k -> ReazioneGol.scossa((1L..11L).map { uomo(it + k * 20, "N$k-$it", 60) }, { p -> Mente.base(p) }, 1, 50, 50) }.average()
        assertTrue("la squadra media non deve guadagnarci ne' perderci: $media", abs(media) < 0.15)
    }

    @Test fun laPallinaStaInMano() {
        for (n in listOf("fermo", "cammina", "corre", "tiro")) for (k in listOf(0f, 0.5f, 0.99f)) { val h = Mani.destra(n, k); assertTrue(h[1] in 0.8f..1.5f && h[0] < 0f) }
        var inMano = 0
        for (s in BiagioScenette.TUTTE) { var t = 0f; while (t < s.durata) { BiagioScenette.attimo(s, t)!!.let { a -> a.oggetti.filter { it.mano >= 0 }.forEach { o -> inMano++; assertTrue(o.mano < a.uomini.size) } }; t += 0.1f } }
        assertTrue(inMano > 100); assertNotNull(Mani.destra("boh", 0f)); assertFalse(Panchina.viceInPiedi(5f, true)); assertTrue(Panchina.viceInPiedi(5f, false))
        assertEquals(Panchina.Umore.DISPERATO, Panchina.umore(0f, true, 1f, false, true, 50)); assertEquals(Panchina.Umore.SPRONA, Panchina.umore(0f, true, 6f, false, true, 50))
    }
}
