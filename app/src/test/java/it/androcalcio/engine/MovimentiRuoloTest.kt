package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class MovimentiRuoloTest {
    private fun uomo(id: Long, ruolo: String, pos: String, v: Int = 70, titolare: Boolean = true) = Player(id = id, teamId = 1, name = "G$id", role = ruolo, age = 25, overall = v, morale = 60,
        salary = 0, nationality = "Italia", pos = pos, ve = v, re = v, ag = v, qu = v, gm = v, en = v, pa = v, dr = v, fi = v, ti = v, starter = titolare)
    private val f = Formation.F442
    private val codici = listOf("P" to "POR", "D" to "TS", "D" to "DC", "D" to "DC", "D" to "TD", "C" to "FS", "C" to "INT", "C" to "INT", "C" to "FD", "A" to "ES", "A" to "CA")
    private val xi = codici.mapIndexed { i, (r, c) -> uomo(i + 1L, r, c) }
    private fun sq(s: StileTattico, u: List<Player> = xi, piano: PianoTattico = s.pianoCompleto()) = Interpretazione.squadra(piano,
        Interpretazione.idee(piano, s.pressing, s.linea, s.ampiezza, s.fasce, s.ritmo, Mentality.EQUILIBRATA, false), u, f, emptyMap()).perfetta()
    private fun pos(s: StileTattico, fase: Lavagna.Fase, u: List<Player> = xi, piano: PianoTattico = s.pianoCompleto()) =
        Lavagna.posizioni(f, Cervello.Tattica.di(s.pressing, s.linea, s.ampiezza, Mentality.EQUILIBRATA), fase, null, sq(s, u, piano))
    private fun con(i: Int, compito: String) = xi.mapIndexed { k, p -> if (k == i) p.copy(compito = compito) else p }
    private val A = Lavagna.Fase.ATTACCO; private val D = Lavagna.Fase.DIFESA

    @Test fun ogniCompitoHaRuoliVeri() {
        assertEquals(Compiti.TUTTI.size, Compiti.TUTTI.map { it.codice }.toSet().size)
        listOf("TD", "TS", "DC", "CS", "CD", "MED", "REG", "INT", "MP", "ES", "CA", "FD", "FS", "AD", "AS").forEach { assertTrue(it, Compiti.perRuolo(it).isNotEmpty()) }
        StileTattico.values().forEach { s -> TacticalRoles.NAMES.keys.forEach { r -> val c = MovimentiRuolo.daStile(s, r, true); if (c.isNotEmpty()) assertTrue("$s $r $c", r in Compiti.trova(c)!!.ruoli) } }
    }

    @Test fun sulleFasceTerziniEAliSiMuovono() {
        // palla a sinistra nella trequarti (by 0,3): sale il terzino sinistro, il destro copre
        val fasce = pos(StileTattico.GIOCO_SULLE_FASCE, A); val rasa = pos(StileTattico.TABULA_RASA, A); val chiuso = pos(StileTattico.PARCHEGGIA_AUTOBUS, A)
        println("terzino sx fasce %.0f m, rasa %.0f m, blocco %.0f m; terzino dx fasce %.0f m".format(fasce[1].first * 105, rasa[1].first * 105, chiuso[1].first * 105, fasce[4].first * 105))
        assertTrue(fasce[1].first > rasa[1].first + 0.08f); assertTrue(chiuso[1].first < rasa[1].first); assertTrue(fasce[1].first > fasce[4].first + 0.05f)
        assertTrue("terzino e ala non si pestano i piedi", hypot((fasce[1].first - fasce[5].first) * 105, (fasce[1].second - fasce[5].second) * 68) > 6f)
        assertTrue("anche la seconda punta ha un movimento", MovimentiRuolo.posti(StileTattico.GIOCO_SULLE_FASCE.pianoCompleto(), xi, f)[9].compito.isNotEmpty())
        assertTrue("ali larghe", fasce[5].second < rasa[5].second - 0.03f && fasce[8].second > rasa[8].second + 0.03f)
    }

    @Test fun compitiDiversiMovimentiDiversi() {
        val s = StileTattico.EQUILIBRIO
        val ala = pos(s, A, con(8, "ala")); val dentro = pos(s, A, con(8, "ala_introversa"))
        assertTrue("l'ala introversa taglia dentro", dentro[8].second < ala[8].second - 0.12f)
        val spinta = pos(s, A, con(1, "terzino_di_spinta")); val basso = pos(s, A, con(1, "terzino_trattenuto"))
        assertTrue(spinta[1].first > basso[1].first + 0.12f)
        val falso = pos(s, A, con(10, "falso_nove_false_nine")); val area = pos(s, A, con(10, "trequartista_poacher")); assertTrue(area[10].first > falso[10].first + 0.08f)
        assertTrue("resta alto", pos(s, D, con(10, "attaccante_centrale_uscita"))[10].first > pos(s, D, con(10, "attaccante_centrale_che_segue"))[10].first + 0.1f)
    }

    @Test fun leIstruzioniAlSingoloSiVedono() {
        val s = StileTattico.GIOCO_SULLE_FASCE; val b = s.pianoCompleto()
        val fermo = pos(s, A, piano = b.conIstruzione(2, IstrGiocatore.RESTA_IN_POSIZIONE)); val su = pos(s, A, piano = b.conIstruzione(2, IstrGiocatore.PIU_SORTITE))
        assertTrue(su[1].first > fermo[1].first + 0.06f)
        val r1 = java.util.Random(3); val r2 = java.util.Random(3)
        fun durata(r: java.util.Random, i: IstrGiocatore) = Interpretazione.squadra(b.conIstruzione(7, i), Interpretazione.Idee(), xi, f, emptyMap()).let { q -> (1..500).map { Interpretazione.scelta(r, 0.5f, 0.5f, true, q, 1f, false, 6).durata }.average() }
        assertTrue(durata(r1, IstrGiocatore.DRIBBLA_DI_PIU) > durata(r2, IstrGiocatore.DRIBBLA_DI_MENO) * 2)
    }

    @Test fun aUomoSiSegueIlProprioAvversario() {
        val loro = codici.mapIndexed { i, (r, c) -> uomo(101L + i, r, c) }
        fun distanza(ist: Istruzioni.Dati): Float {
            val piano = StileTattico.EQUILIBRIO.pianoCompleto(); val q = Interpretazione.squadra(piano, Interpretazione.Idee(), xi, f, xi.flatMap { a -> xi.map { Intesa.coppia(a.id, it.id) to 90 } }.toMap(), ist, loro)
            val x = FloatArray(22) { i -> f.coords()[i % 11].first.let { if (i < 11) it else 0.75f - it } }; val y = FloatArray(22) { i -> f.coords()[i % 11].second }
            val rep = IntArray(22); Cervello.reparti(f.lines).forEachIndexed { i, v -> rep[i] = v; rep[11 + i] = v }
            Interpretazione.applica(x, y, rep, 0.45f, 0.8f, -1f, q, null, 0f)
            Comportamenti.applica(x, y, x.copyOf(), y.copyOf(), rep, 0.45f, 0.8f, -1f, Comportamenti.Azione(), FloatArray(22) { 0.7f })
            MovimentiRuolo.marcaAUomo(x, y, -1f, q, null)
            return hypot(x[3] - x[11 + 9], y[3] - y[11 + 9])
        }
        val libero = distanza(Istruzioni.Dati()); val uomo = distanza(Istruzioni.Dati(marca = mapOf(4L to 110L)))
        println("distanza dall'uomo: libero $libero, a uomo $uomo"); assertTrue(uomo < 0.1f && uomo < libero * 0.6f)
    }

    @Test fun gliOspitiSonoLoSpecchio() {
        val q = sq(StileTattico.GIOCO_SULLE_FASCE); val rep = IntArray(22); Cervello.reparti(f.lines).forEachIndexed { i, v -> rep[i] = v; rep[11 + i] = v }
        val x = FloatArray(22) { i -> f.coords()[i % 11].first.let { if (i < 11) it + 0.2f else 1f - it } }; val y = FloatArray(22) { i -> f.coords()[i % 11].second.let { if (i < 11) it else 1f - it } }
        val x2 = FloatArray(22) { 1f - x[(it + 11) % 22] }; val y2 = FloatArray(22) { 1f - y[(it + 11) % 22] }
        Interpretazione.applica(x, y, rep, 0.7f, 0.3f, 1f, q, null, 0f); Interpretazione.applica(x2, y2, rep, 0.3f, 0.7f, -1f, null, q, 0f)
        for (i in 0..10) { assertEquals(x[i], 1f - x2[11 + i], 1e-3f); assertEquals(y[i], 1f - y2[11 + i], 1e-3f) }
        for (i in 0..21) assertTrue(x[i] in 0f..1f && y[i] in 0f..1f)
    }

    /** Il caso di Marco (25/12): undici da 3-4-3, modulo 4-4-2; Parker (ala) finiva in difesa con Santini (centrale) in panchina. */
    @Test fun parkerEsceSantiniEntra() {
        val tit = listOf(uomo(1, "P", "POR"), uomo(2, "D", "TS"), uomo(3, "D", "DC"), uomo(4, "D", "TD"), uomo(5, "C", "FS"), uomo(6, "C", "INT"), uomo(7, "C", "INT"), uomo(8, "C", "REG"),
            uomo(9, "A", "CA", 80), uomo(10, "A", "CA", 85), uomo(11, "A", "AD", 60).copy(name = "Parker"))
        val santini = uomo(12, "D", "DC", 68, false).copy(name = "Santini"); val panca = listOf(santini, uomo(13, "D", "TS", 68, false), uomo(14, "A", "CA", 70, false), uomo(15, "P", "POR", 60, false))
        val c = Lineup.cambiProposti(tit + panca, f)
        println(c.map { "${it.esce.name} -> ${it.entra.name} (${it.codice})" })
        assertEquals(1, c.size); assertEquals("Santini", c[0].entra.name); assertEquals("Parker", c[0].esce.name)
        assertTrue(Lineup.cambiProposti(xi + panca, f).isEmpty())
    }

    /** Tutta la catena della partita vera: cervello, tattica, comportamenti. Il movimento chiesto deve restare alla fine. */
    @Test fun iMovimentiRestanoFinoInFondo() {
        fun catena(s: StileTattico, u: List<Player>, bx: Float, by: Float, spinta: Float): Pair<FloatArray, FloatArray> {
            val t = Cervello.Tattica.di(s.pressing, s.linea, s.ampiezza, Mentality.EQUILIBRATA); val q = sq(s, u); val c = f.coords()
            val att = if (spinta > 0) 1f else 0f
            val x = FloatArray(22) { i -> val (p, _) = c[i % 11]; if (i < 11) p + (0.04f + 0.35f * p) * att + (bx - 0.5f) * 0.3f else 1f - p + (bx - 0.5f) * 0.3f }
            val y = FloatArray(22) { i -> c[i % 11].second.let { v -> if (i < 11) v else 1f - v } }
            val rep = IntArray(22); Cervello.reparti(f.lines).forEachIndexed { i, v -> rep[i] = v; rep[11 + i] = v }
            val px = x.copyOf(); val py = y.copyOf()
            Cervello.applica(x, y, rep, bx, by, spinta, tatCasa = t); Interpretazione.applica(x, y, rep, bx, by, spinta, q, null, 0f)
            Comportamenti.applica(x, y, px, py, rep, bx, by, spinta, Comportamenti.Azione(), FloatArray(22) { 0.7f }, t); return x to y
        }
        val s = StileTattico.EQUILIBRIO
        val su = catena(s, con(1, "terzino_di_spinta"), 0.72f, 0.25f, 1f); val giu = catena(s, con(1, "terzino_trattenuto"), 0.72f, 0.25f, 1f)
        val ala = catena(s, con(8, "ala"), 0.78f, 0.4f, 1f); val dentro = catena(s, con(8, "ala_introversa"), 0.78f, 0.4f, 1f)
        val alto = catena(s, con(10, "attaccante_centrale_uscita"), 0.25f, 0.4f, -1f); val torna = catena(s, con(10, "attaccante_centrale_che_segue"), 0.25f, 0.4f, -1f)
        println("catena: terzino spinta %.0f m, trattenuto %.0f m; ala y %.0f m, introversa %.0f m; punta alta %.0f m, che segue %.0f m".format(su.first[1] * 105, giu.first[1] * 105, ala.second[8] * 68, dentro.second[8] * 68, alto.first[10] * 105, torna.first[10] * 105))
        assertTrue(su.first[1] > giu.first[1] + 0.08f); assertTrue(dentro.second[8] < ala.second[8] - 0.08f); assertTrue(alto.first[10] > torna.first[10] + 0.06f)
    }
}
