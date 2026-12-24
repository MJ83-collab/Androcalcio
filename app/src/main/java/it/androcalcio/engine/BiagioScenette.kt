package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Le trenta scenette di Biagio (23/12, richieste di Marco): dieci con l'addetto alla sicurezza e il guinzaglio arancione,
 * venti con la sua ossessione, la pallina da tennis: la vuole, la nasconde, ci parla, litiga con se stesso per lei.
 * Ogni copione è fatto di posti e secondi: chi disegna calcola da solo passo, direzione e guinzaglio.
 * Metri lungo la linea laterale (x) e verso fuori campo (y).
 */
object BiagioScenette {
    /** Come sta il guinzaglio: trascinato per terra, teso fra Biagio e l'uomo, in mano all'uomo senza cane, avvolto attorno alle gambe. */
    enum class Guinzaglio { STRASCICO, TESO, IN_MANO, AVVOLTO }
    enum class Cosa { CAPPELLO, PANINO, PALLINA, LIMONE }
    /** Chi è l'uomo della scenetta: cambia solo il vestito. */
    enum class Veste { SICUREZZA, QUARTO_UOMO, MISTER, RACCATTAPALLE, FOTOGRAFO }
    /** [bocca]: la cosa ce l'ha Biagio; altrimenti l'uomo, oppure per terra se [aTerra]. */
    data class Oggetto(val cosa: Cosa, val x: Float, val y: Float, val z: Float,
                       /** Uomo che ce l'ha in mano (-1 = nessuno): chi disegna la mette nella mano vera, che si muove col passo. */
                       val mano: Int = -1,
                       /** Ce l'ha Biagio in bocca: chi disegna la mette nel muso vero (24/12: prima restava a mezz'aria). */
                       val bocca: Boolean = false,
                       /** Rimbalza fra la mano dell'uomo e l'erba: [z] va da 0 (a terra) a 1 (in mano). */
                       val palleggio: Boolean = false)
    data class Uomo(val x: Float, val y: Float, val gesto: Animazioni.Gesto? = null, val t: Float = 0f, val cappello: Boolean = true, val veste: Veste = Veste.SICUREZZA)
    data class Attimo(val x: Float, val y: Float, val mossa: String, val k: Float, val verso: Int, val uomini: List<Uomo>,
                      val guinzaglio: Guinzaglio?, val oggetti: List<Oggetto>, val battuta: String?, val parla: Int = 0)

    private class Posa(val da: Float, val a: Float, val mossa: String)
    private class Gesto(val da: Float, val a: Float, val chi: Int, val gesto: Animazioni.Gesto, val fermo: Float = -1f)
    private class Laccio(val da: Float, val a: Float, val come: Guinzaglio)
    private class Roba(val da: Float, val a: Float, val cosa: Cosa, val dove: Int)      // -1 in bocca a Biagio, 0 all'uomo, 1 a terra
    private class Voce(val da: Float, val a: Float, val testo: String, val chi: Int = 0)      // chi parla: 0 Biagio, 1 l'uomo, 2 la pallina
    /** Cosa che si muove da sola (lanciata, rotola, rimbalza): (secondo, x, y, altezza)... */
    private class Via(val da: Float, val a: Float, val cosa: Cosa, val strada: FloatArray, val palleggio: Boolean = false)
    private class Copione(val durata: Float, val cane: FloatArray, val uomini: List<FloatArray>, val pose: List<Posa> = emptyList(), val gesti: List<Gesto> = emptyList(),
                          val lacci: List<Laccio> = emptyList(), val roba: List<Roba> = emptyList(), val voci: List<Voce> = emptyList(), val guarda: Int = 0,
                          val vie: List<Via> = emptyList(), val vesti: List<Veste> = emptyList())

    private fun f(vararg n: Number) = FloatArray(n.size) { n[it].toFloat() }

    /** Posto al secondo [t] in una lista (secondo, x, y); fra un punto e l'altro si va dritti. */
    private fun posto(p: FloatArray, t: Float, asse: Int): Float {
        val n = p.size / 3
        if (t <= p[0]) return p[1 + asse]
        for (i in 1 until n) if (t < p[i * 3]) { val a = (i - 1) * 3; val b = i * 3; val q = (t - p[a]) / (p[b] - p[a]); return p[a + 1 + asse] + (p[b + 1 + asse] - p[a + 1 + asse]) * q }
        return p[(n - 1) * 3 + 1 + asse]
    }

    /** Lancio ad arco da (x0) a (x1) alto [h], in 8 punti; [y] è la distanza dalla linea. */
    private fun arco(t0: Float, x0: Float, z0: Float, t1: Float, x1: Float, z1: Float, h: Float, y: Float): List<Float> =
        (0..8).flatMap { i -> val q = i / 8f; listOf(t0 + (t1 - t0) * q, x0 + (x1 - x0) * q, y, z0 + (z1 - z0) * q + 4f * h * q * (1f - q)) }
    private fun lungo(p: FloatArray, t: Float, asse: Int): Float {
        val n = p.size / 4
        if (t <= p[0]) return p[1 + asse]
        for (i in 1 until n) if (t < p[i * 4]) { val a = (i - 1) * 4; val b = i * 4; val q = (t - p[a]) / (p[b] - p[a]); return p[a + 1 + asse] + (p[b + 1 + asse] - p[a + 1 + asse]) * q }
        return p[(n - 1) * 4 + 1 + asse]
    }

    /** Biagio corre in tondo attorno all'uomo fermo in ([cx], [cy]). */
    private fun giri(da: Float, quanti: Float, cx: Float, cy: Float, r: Float, durata: Float): List<Float> {
        val out = ArrayList<Float>(); val n = (quanti * 16).toInt()
        for (i in 0..n) { val a = PI + 2 * PI * quanti * i / n; out += da + durata * i / n; out += cx + r * cos(a).toFloat(); out += cy + r * 0.8f * sin(a).toFloat() }
        return out
    }

    private const val PASSA = 0.25f
    private val S = Animazioni.Gesto.SCIVOLATA
    private val P = Animazioni.Gesto.PROTESTA
    private val C = Animazioni.Gesto.INCIAMPO
    private val G = Guinzaglio.IN_MANO

    private val COPIONI: Map<Biagio.Scena, Copione> = mapOf(
        // 1. L'addetto lo insegue col guinzaglio in mano. Biagio lo aspetta seduto, poi gli passa accanto
        Biagio.Scena.GUINZAGLIO_IN_MANO to Copione(11f, f(0, -14, 0, 4, 16, 0, 6, 16, 0, 6.3, 14.5, 1.3, 9.8, -10, 1.3, 11, -19, 0.4),
            listOf(f(0, -19, 0.2, 5.6, 12.6, 0.2, 6.6, 16.4, 0.2, 7.6, 16.4, 0.2, 11, -3, 0.4)),
            listOf(Posa(4f, 6f, "seduto")), listOf(Gesto(5.8f, 7.4f, 0, S)), listOf(Laccio(0f, 11f, G)), voci = listOf(Voce(4.2f, 5.9f, "ARRIVI O NO?"), Voce(7.4f, 9.4f, "TIENILO TU!"))),
        // 2. Scappa col guinzaglio attaccato: l'addetto si tuffa due volte e abbraccia l'erba
        Biagio.Scena.GUINZAGLIO_AL_COLLO to Copione(10.5f, f(0, -14, 0, 3.4, 9, 0.2, 4.2, 10.5, 1.5, 7.2, -10, 0.3, 8, -11.5, 0.8, 10.5, -30, 0.4),
            listOf(f(0, -17.4, 0.4, 2.8, 0.6, 0.4, 3.8, 6.6, 0.4, 4.8, 6.6, 0.4, 7, -5, 0.4, 7.8, -9, 0.4, 10.5, -9, 0.4)),
            listOf(Posa(3.5f, 4.1f, "gioca"), Posa(7.3f, 7.9f, "gioca")), listOf(Gesto(2.9f, 4.6f, 0, S), Gesto(7f, 8.6f, 0, S), Gesto(9f, 10.4f, 0, P)),
            listOf(Laccio(0f, 10.5f, Guinzaglio.STRASCICO)), voci = listOf(Voce(3.4f, 5f, "QUASI..."), Voce(7.5f, 9.2f, "RIQUASI!"))),
        // 3. A metà inseguimento si invertono le parti: adesso scappa l'uomo
        Biagio.Scena.ADESSO_SCAPPI_TU to Copione(11f, f(0, -12, 0, 3.2, 10, 0, 4.8, 10, 0, 10.4, -28, 0.2, 11, -32, 0.2),
            listOf(f(0, -16.5, 0.3, 3.4, 4.8, 0.3, 4.9, 4.8, 0.3, 11, -36, 0.3)),
            listOf(Posa(3.2f, 4.8f, "gioca")), listOf(Gesto(3.8f, 4.9f, 0, P)), listOf(Laccio(0f, 11f, Guinzaglio.STRASCICO)), voci = listOf(Voce(3.4f, 4.8f, "ORA TOCCA A ME"), Voce(5.6f, 7.8f, "TORNA QUI!"))),
        // 4. Tiro alla fune: vince Biagio, e l'uomo fa sci d'erba
        Biagio.Scena.TIRO_ALLA_FUNE to Copione(10f, f(0, -1, 0.2, 1, 0.2, 0.2, 1.8, -0.6, 0.2, 2.8, 0.8, 0.2, 3.5, 0.1, 0.2, 4.2, 1.6, 0.2, 9.4, 36, 0.2, 10, 40.5, 0.2),
            listOf(f(0, -3, 0.2, 1, -2.2, 0.2, 1.8, -3, 0.2, 2.8, -1.6, 0.2, 3.5, -2.3, 0.2, 4.2, -0.8, 0.2, 8.6, 28, 0.2, 9.2, 29.5, 0.2, 10, 29.5, 0.2)),
            emptyList(), listOf(Gesto(4.3f, 9.2f, 0, S, 0.55f)), listOf(Laccio(0f, 8.6f, Guinzaglio.TESO), Laccio(8.6f, 10f, Guinzaglio.STRASCICO)), voci = listOf(Voce(1f, 3.4f, "OOOH... ISSA!"), Voce(4.8f, 7.4f, "SCI D'ERBA!"))),
        // 5. Gli gira intorno finché lo impacchetta
        Biagio.Scena.PACCO_REGALO to Copione(10f, (listOf(0f, -6f, 1f, 1.2f, 1.6f, 1f) + giri(1.4f, 3f, 3f, 1f, 1.4f, 4.2f) + listOf(6.4f, 0.2f, 0.4f, 8.2f, 0.2f, 0.4f, 10f, -12f, 0.4f)).toFloatArray(),
            listOf(f(0, 3, 1, 10, 3, 1)), listOf(Posa(6.4f, 8.2f, "seduto")), listOf(Gesto(2f, 3.6f, 0, P), Gesto(5.7f, 9.9f, 0, C, 0.62f)),
            listOf(Laccio(0f, 1.6f, Guinzaglio.TESO), Laccio(1.6f, 10f, Guinzaglio.AVVOLTO)), voci = listOf(Voce(2f, 4.6f, "GIRO GIRO TONDO"), Voce(6.4f, 8.2f, "PACCO REGALO!")), guarda = 1),
        // 6. Gli ruba il cappellino; glielo posa davanti; glielo ruba di nuovo
        Biagio.Scena.LADRO_DI_CAPPELLI to Copione(11f, f(0, -14, 0.2, 3.4, 8, 0.2, 4, 10, 0.6, 5.4, 11.6, 0.6, 6, 10.2, 0.5, 6.4, 10.2, 0.5, 6.7, 12, 0.7, 11, 42, 0.4),
            listOf(f(0, -18, 0.3, 4.6, 7.8, 0.3, 5.6, 9.2, 0.3, 7.4, 9.2, 0.3, 11, 27, 0.3)),
            listOf(Posa(4.2f, 5.4f, "seduto"), Posa(6f, 6.4f, "annusa")), listOf(Gesto(6.5f, 7.6f, 0, P)), emptyList(),
            listOf(Roba(0f, 4f, Cosa.CAPPELLO, -1), Roba(4f, 6.3f, Cosa.CAPPELLO, 1), Roba(6.3f, 11f, Cosa.CAPPELLO, -1)), listOf(Voce(4.2f, 5.6f, "PACE? TIENI"), Voce(6.7f, 8.8f, "CI HAI CREDUTO!"))),
        // 7. L'uomo prova a corromperlo con un panino. Affare fatto: panino sì, guinzaglio no
        Biagio.Scena.IL_PANINO to Copione(10f, f(0, -9, 0.2, 2, 0, 0.2, 4.6, 0, 0.2, 5, 1.7, 0.2, 5.4, 0.2, 0.8, 9.4, -28, 0.6, 10, -32, 0.6),
            listOf(f(0, 2.4, 0.2, 5.8, 2.4, 0.2, 10, -17, 0.3)), listOf(Posa(2f, 4.6f, "seduto")), listOf(Gesto(5.2f, 6.1f, 0, P)), listOf(Laccio(0f, 10f, G)),
            listOf(Roba(0f, 4.9f, Cosa.PANINO, 0), Roba(4.9f, 10f, Cosa.PANINO, -1)), listOf(Voce(2.2f, 4.4f, "È PROSCIUTTO?"), Voce(5.6f, 7.8f, "AFFARE FATTO!")), guarda = 1),
        // 8. Fa il bravo, seduto. L'uomo si avvicina in punta di piedi... e abbraccia il vuoto
        Biagio.Scena.FINTO_BRAVO to Copione(11.5f, f(0, 0, 0.3, 5.2, 0, 0.3, 5.5, 1.8, 0.9, 6.2, 3.2, 0.3, 7.2, 0.6, 1.5, 7.8, -2.4, 0.5, 10, -2.4, 0.5, 11.5, -14, 0.5),
            listOf(f(0, -9, 0.3, 5, -2, 0.3, 5.9, 1, 0.3, 11.5, 1, 0.3)), listOf(Posa(0f, 5.2f, "seduto"), Posa(7.8f, 10f, "seduto")), listOf(Gesto(5.1f, 7.4f, 0, S), Gesto(8.6f, 9.9f, 0, P)),
            listOf(Laccio(0f, 11.5f, G)), voci = listOf(Voce(1.4f, 4.6f, "IO? UN ANGELO"), Voce(7.9f, 9.9f, "HAI PERSO QUALCOSA?"))),
        // 9. Due addetti lo chiudono in mezzo. Lui si sposta di un passo
        Biagio.Scena.TENAGLIA to Copione(9.5f, f(0, 0, 0.3, 3, 0, 0.3, 3.3, 0, 1.7, 6.2, 0, 1.7, 9.5, 24, 0.6),
            listOf(f(0, -17, 0.3, 3.4, -0.5, 0.3, 4, -1.1, 0.3, 9.5, -1.1, 0.3), f(0, 17, 0.3, 3.4, 0.5, 0.3, 4, 1.1, 0.3, 9.5, 1.1, 0.3)),
            listOf(Posa(0f, 3f, "annusa"), Posa(3.3f, 6.2f, "seduto")), listOf(Gesto(3.4f, 9.4f, 0, C, 0.6f), Gesto(3.45f, 9.4f, 1, C, 0.6f)), listOf(Laccio(0f, 3.4f, G)),
            voci = listOf(Voce(1f, 2.8f, "CHE BUON ODORE"), Voce(3.9f, 6f, "FALLO TATTICO!"))),
        // 10. L'uomo parla alla radio, impettito. Biagio lo scambia per una bandierina
        Biagio.Scena.LA_SCARPA to Copione(11f, f(0, -10, 0.4, 2.6, -0.45, 0.4, 7.2, -0.45, 0.4, 7.8, -4, 0.8, 11, -28, 0.5),
            listOf(f(0, 0, 0.3, 8, 0, 0.3, 11, -15, 0.3)), listOf(Posa(2.6f, 3.8f, "annusa"), Posa(3.8f, 7.2f, "pipi")), listOf(Gesto(6.9f, 8f, 0, P)), listOf(Laccio(0f, 11f, G)),
            voci = listOf(Voce(0.8f, 3.4f, "TUTTO SOTTO CONTROLLO", 1), Voce(4.4f, 6.6f, "PIOVE?", 1)), guarda = 1),
        // ---- L'ossessione: la pallina da tennis ----
        // 11. Riportarla? Mai
        Biagio.Scena.RIPORTARLA_MAI to Copione(10f, f(0, -2, 0.3, 1.6, -2, 0.3, 4, 15, 0.3, 5.4, 15, 0.3, 7.4, 1.5, 0.3, 8.4, 1.5, 0.3, 10, 14, 0.8), listOf(f(0, 0, 0.3, 10, 0, 0.3)),
            listOf(Posa(0f, 1.6f, "seduto"), Posa(4f, 5.4f, "gioca"), Posa(7.4f, 8.4f, "seduto")), listOf(Gesto(1.2f, 1.6f, 0, Animazioni.Gesto.PASSAGGIO), Gesto(8.2f, 9.6f, 0, P)),
            roba = listOf(Roba(0f, 1.4f, Cosa.PALLINA, 0), Roba(4f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(0.2f, 1.4f, "TIRA TIRA TIRA"), Voce(4.2f, 5.6f, "È MIA. TUTTA MIA"), Voce(7.4f, 9.2f, "RIPORTARLA? MAI")), guarda = 1,
            vie = listOf(Via(1.4f, 4f, Cosa.PALLINA, (arco(1.4f, 0.4f, 0.8f, 2.6f, 11f, 0.06f, 2.2f, 0.3f) + arco(2.6f, 11f, 0.06f, 3.2f, 14f, 0.06f, 0.5f, 0.3f).drop(4) + listOf(4f, 15.4f, 0.3f, 0.06f)).toFloatArray()))),
        // 12. Il finto lancio. Biagio ci casca una volta sola
        Biagio.Scena.FINTO_LANCIO to Copione(10f, f(0, -1.6, 0.3, 1.4, -1.6, 0.3, 2.5, -9, 0.3, 4.2, -9, 0.3, 5.6, -1.2, 0.3, 6.2, 0.2, 0.3, 6.6, 1.6, 0.9, 10, 25, 0.6), listOf(f(0, 0.6, 0.3, 7, 0.6, 0.3, 10, 15, 0.4)),
            listOf(Posa(0f, 1.4f, "seduto"), Posa(2.5f, 4.2f, "annusa")), listOf(Gesto(1.1f, 1.5f, 0, Animazioni.Gesto.PASSAGGIO), Gesto(6.2f, 7f, 0, P)),
            roba = listOf(Roba(0f, 6.1f, Cosa.PALLINA, 0), Roba(6.1f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(2.6f, 4.2f, "DOV'È? DOV'È?!"), Voce(4.4f, 5.8f, "HAI RISO DI NOI"), Voce(6.4f, 8.4f, "ORA RIDIAMO NOI")), guarda = 1),
        // 13. Due palline e una bocca sola
        Biagio.Scena.DUE_PALLINE to Copione(10.5f, f(0, -9, 0.4, 1.6, 0, 0.4, 2.6, 0, 0.4, 3.4, 5, 0.4, 4.4, 5, 0.4, 5.2, 0, 0.4, 6.2, 0, 0.4, 7, 4.2, 0.4, 10.5, 4.2, 0.4), emptyList(),
            listOf(Posa(1.6f, 2.6f, "gioca"), Posa(3.4f, 4.4f, "gioca"), Posa(5.2f, 6.2f, "gioca"), Posa(7f, 10.5f, "seduto")),
            roba = listOf(Roba(1.8f, 3.6f, Cosa.PALLINA, -1), Roba(3.8f, 5.4f, Cosa.PALLINA, -1)), voci = listOf(Voce(1.8f, 3.2f, "PRESA!"), Voce(3.5f, 5f, "NO ASPETTA. QUESTA!"), Voce(5.3f, 6.8f, "NO. QUELLA!"), Voce(7.6f, 10f, "MI SERVE UN'ALTRA BOCCA")),
            vie = listOf(Via(0f, 1.8f, Cosa.PALLINA, f(0, 0.45, 0.4, 0.06)), Via(3.6f, 10.5f, Cosa.PALLINA, f(0, 4.7, 0.4, 0.06)), Via(0f, 3.8f, Cosa.PALLINA, f(0, 5.5, 0.4, 0.06)), Via(5.4f, 10.5f, Cosa.PALLINA, f(0, -0.4, 0.4, 0.06)))),
        // 14. Fa la guardia al suo tesoro. Nessuno si avvicini
        Biagio.Scena.GUARDIA_AL_TESORO to Copione(10f, f(0, 2, 0.4, 4.8, 2, 0.4, 5.1, 3, 0.4, 6.4, 3, 0.4, 7, 2, 0.4, 10, 2, 0.4), listOf(f(0, 15, 0.3, 4.6, 4.6, 0.3, 5.3, 4.6, 0.3, 8.6, 24, 0.3, 10, 30, 0.3)),
            listOf(Posa(0f, 4.8f, "seduto"), Posa(5.1f, 6.4f, "gioca"), Posa(7f, 10f, "seduto")), listOf(Gesto(4.7f, 5.4f, 0, P)), lacci = listOf(Laccio(0f, 10f, G)),
            voci = listOf(Voce(1f, 2.6f, "LA VOGLIONO"), Voce(3f, 4.6f, "NON L'AVRANNO"), Voce(5.1f, 6.8f, "GIÙ LE ZAMPE!"), Voce(7.4f, 9.6f, "TRANQUILLA. SONO QUI")), guarda = 1, vie = listOf(Via(0f, 10f, Cosa.PALLINA, f(0, 1.45, 0.45, 0.06)))),
        // 15. Dichiarazione d'amore. Lei risponde (o così pare a lui)
        Biagio.Scena.DICHIARAZIONE to Copione(11f, f(0, -8, 0.4, 1.4, 1, 0.4, 9.6, 1, 0.4, 11, 10, 0.4), emptyList(), listOf(Posa(1.4f, 4.6f, "gioca"), Posa(4.6f, 9.2f, "seduto")),
            roba = listOf(Roba(9.2f, 11f, Cosa.PALLINA, -1)), voci = listOf(Voce(1.6f, 3.2f, "SEI COSÌ TONDA"), Voce(3.4f, 4.8f, "LO SO", 2), Voce(5f, 6.6f, "SPOSAMI"), Voce(6.8f, 8.2f, "SIAMO GIÀ SPOSATI", 2), Voce(8.4f, 10.4f, "È VERO!")),
            vie = listOf(Via(0f, 9.2f, Cosa.PALLINA, f(0, 1.6, 0.4, 0.06)))),
        // 16. La nasconde così bene che non la trova più
        Biagio.Scena.NASCONDIGLIO_PERFETTO to Copione(11f, f(0, -8, 0.4, 1.6, 0, 0.4, 3.6, 0, 0.4, 4.4, 4, 0.4, 5.2, 4, 0.4, 6, 8, 0.8, 6.8, 8, 0.8, 7.8, -3, 0.6, 8.8, -3, 0.6, 11, 12, 0.4), emptyList(),
            listOf(Posa(1.6f, 3.6f, "annusa"), Posa(4.4f, 5.2f, "annusa"), Posa(6f, 6.8f, "annusa"), Posa(7.8f, 8.8f, "seduto")),
            roba = listOf(Roba(0f, 2.4f, Cosa.PALLINA, -1)), voci = listOf(Voce(1.8f, 3.8f, "QUI NESSUNO LA TROVA"), Voce(4.5f, 5.9f, "ERA QUI..."), Voce(6.1f, 7.4f, "O FORSE QUI..."), Voce(7.9f, 9.8f, "NEANCHE IO LA TROVO"))),
        // 17. Baratto: il cappello dell'addetto in cambio della pallina. Poi si riprende anche il cappello
        Biagio.Scena.IL_BARATTO to Copione(10.5f, f(0, -10, 0.3, 2, 0, 0.3, 4.4, 0, 0.3, 5, 1.8, 0.3, 5.6, 0.6, 0.8, 6.4, 0.6, 0.8, 7, 2, 0.8, 10.5, 27, 0.6), listOf(f(0, 2.6, 0.3, 7.6, 2.6, 0.3, 10.5, 17, 0.4)),
            listOf(Posa(2f, 4.4f, "seduto"), Posa(5.6f, 6.4f, "seduto")), listOf(Gesto(6.9f, 8f, 0, P)), roba = listOf(Roba(0f, 2.6f, Cosa.CAPPELLO, -1), Roba(2.6f, 7f, Cosa.CAPPELLO, 1), Roba(7f, 10.5f, Cosa.CAPPELLO, -1), Roba(0f, 4.9f, Cosa.PALLINA, 0), Roba(4.9f, 10.5f, Cosa.PALLINA, -1)),
            voci = listOf(Voce(2.2f, 4.2f, "CAPPELLO PER PALLINA"), Voce(5f, 6.4f, "AFFARE FATTO"), Voce(7f, 9f, "ANZI. TUTTO MIO")), guarda = 1),
        // 18. L'esca: la pallina legata a uno spago. Trappola riconosciuta, ma troppo bella
        Biagio.Scena.L_ESCA to Copione(11f, f(0, -4, 0.3, 1.4, -4, 0.3, 5.6, 6, 0.3, 6.4, 6, 0.3, 6.7, 7.6, 0.3, 11, -20, 0.6), listOf(f(0, 2, 0.3, 1, 2, 0.3, 5.6, 12.6, 0.3, 7.2, 12.6, 0.3, 11, -6, 0.3)),
            listOf(Posa(0f, 1.4f, "seduto"), Posa(5.6f, 6.4f, "gioca")), listOf(Gesto(6.6f, 7.6f, 0, P)), roba = listOf(Roba(6.7f, 11f, Cosa.PALLINA, -1)),
            voci = listOf(Voce(0.2f, 1.8f, "UNA PALLINA CHE CAMMINA"), Voce(2.4f, 4.4f, "È UNA TRAPPOLA"), Voce(4.6f, 6.4f, "UNA BELLISSIMA TRAPPOLA"), Voce(7f, 9f, "GRAZIE E ARRIVEDERCI")), guarda = 1,
            vie = listOf(Via(0f, 6.7f, Cosa.PALLINA, f(0, -2.4, 0.3, 0.06, 1, -2.4, 0.3, 0.06, 5.6, 7.9, 0.3, 0.06)))),
        // 19. La spinge col naso ogni volta che sta per prenderla
        Biagio.Scena.VIENI_DA_PAPA to Copione(10f, f(0, -12, 0.3, 2, -1.2, 0.3, 2.4, -1.2, 0.3, 3.8, 5, 0.6, 4.2, 5, 0.6, 5.6, 11, 0.3, 6, 11, 0.3, 7.6, 3.6, 0.7, 10, 3.6, 0.7), emptyList(), listOf(Posa(7.6f, 10f, "seduto")),
            roba = listOf(Roba(7.7f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(0.6f, 2f, "VIENI DA PAPÀ"), Voce(2.6f, 4f, "NON SCAPPARE"), Voce(4.4f, 6f, "PERCHÉ FAI COSÌ?"), Voce(7.8f, 9.8f, "TI PERDONO")),
            vie = listOf(Via(0f, 7.7f, Cosa.PALLINA, f(0, -0.6, 0.3, 0.06, 2, -0.6, 0.3, 0.06, 3.2, 5.6, 0.6, 0.06, 3.8, 5.6, 0.6, 0.06, 5, 11.6, 0.3, 0.06, 5.6, 11.6, 0.3, 0.06, 7.2, 3.2, 0.7, 0.06)))),
        // 20. Ipnotizzato dai rimbalzi
        Biagio.Scena.IPNOSI to Copione(10f, f(0, -8, 0.4, 1.4, 0.6, 0.4, 8, 0.6, 0.4, 8.2, 1.8, 0.4, 10, 14, 0.4), listOf(f(0, 3, 0.3, 10, 3, 0.3)), listOf(Posa(1.4f, 8f, "seduto")), listOf(Gesto(8.2f, 9.8f, 0, P)),
            roba = listOf(Roba(8.1f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(1.6f, 3.2f, "SU... GIÙ..."), Voce(3.4f, 5f, "SU... GIÙ..."), Voce(5.4f, 7f, "FARÒ TUTTO QUELLO CHE VUOI"), Voce(8.2f, 9.8f, "SCHERZAVO!")), guarda = 1,
            vie = listOf(Via(0f, 8.1f, Cosa.PALLINA, f(0, 2.72, 0.3, 1), palleggio = true))),
        // 21. Il raccattapalle porta il pallone sbagliato. Cioè quello giusto
        Biagio.Scena.RACCATTAPALLE_DELL_ANNO to Copione(10f, f(0, 0, 0.4, 3, 0, 0.4, 3.5, 1.6, 0.4, 4.6, 1.6, 0.4, 5, 0.4, 0.4, 6.6, 0.4, 0.4, 10, -24, 0.4), listOf(f(0, 14, 0.4, 2.8, 2.6, 0.4, 6, 2.6, 0.4, 10, -13, 0.5)),
            listOf(Posa(0f, 3f, "seduto"), Posa(3.5f, 4.6f, "gioca"), Posa(5f, 6.6f, "seduto")), roba = listOf(Roba(0f, 3.5f, Cosa.PALLINA, 0), Roba(3.5f, 10f, Cosa.PALLINA, -1)),
            voci = listOf(Voce(0.8f, 2.6f, "ECCO IL PALLONE!", 1), Voce(3.6f, 4.8f, "SEI ASSUNTO"), Voce(5f, 6.6f, "STIPENDIO: ZERO"), Voce(7f, 9f, "MA SERVE LÌ!", 1)), guarda = 1, vesti = listOf(Veste.RACCATTAPALLE)),
        // 22. Il Mister gliela sequestra. Biagio lo segue passo passo, senza battere ciglio
        Biagio.Scena.TI_VEDO_MISTER to Copione(11f, f(0, -6, 0.4, 1.6, -6, 0.4, 3, -3.4, 0.4, 4.4, -3.4, 0.4, 5.8, -0.4, 0.4, 7.2, -0.4, 0.4, 7.6, 1, 0.4, 11, 22, 0.8), listOf(f(0, -4, 0.3, 1.4, -4, 0.3, 2.8, -1.2, 0.3, 4.2, -1.2, 0.3, 5.6, 1.8, 0.3, 11, 1.8, 0.3)),
            listOf(Posa(0f, 1.6f, "seduto"), Posa(3f, 4.4f, "seduto"), Posa(5.8f, 7.2f, "seduto")), listOf(Gesto(7.6f, 9f, 0, P)), roba = listOf(Roba(0f, 7.6f, Cosa.PALLINA, 0), Roba(7.6f, 11f, Cosa.PALLINA, -1)),
            voci = listOf(Voce(0.2f, 1.6f, "SEQUESTRATA!", 1), Voce(3f, 4.4f, "TI VEDO"), Voce(5.8f, 7.2f, "TI VEDO ANCORA"), Voce(7.8f, 9.8f, "DISTRATTO!")), guarda = 1, vesti = listOf(Veste.MISTER)),
        // 23. Furto con destrezza al quarto uomo
        Biagio.Scena.FURTO_CON_DESTREZZA to Copione(10f, f(0, -9, 0.4, 3.6, -0.7, 0.4, 4.8, -0.7, 0.4, 7.4, -8, 0.4, 8.4, -8, 0.4, 10, -22, 0.4), listOf(f(0, 0.4, 0.3, 10, 0.4, 0.3)), listOf(Posa(3.6f, 4.8f, "annusa"), Posa(7.4f, 8.4f, "gioca")), listOf(Gesto(7f, 9f, 0, P)),
            roba = listOf(Roba(0f, 4.4f, Cosa.PALLINA, 0), Roba(4.4f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(1f, 2.8f, "PASSO FELPATO..."), Voce(3.6f, 5f, "PERMESSO. SCUSI"), Voce(7f, 9f, "RECUPERO: 1 PALLINA")), vesti = listOf(Veste.QUARTO_UOMO)),
        // 24. Le due voci di Biagio litigano davanti alla pallina
        Biagio.Scena.LE_DUE_VOCI to Copione(11f, f(0, -8, 0.4, 1.2, 1, 0.4, 9.6, 1, 0.4, 11, 11, 0.4), emptyList(), listOf(Posa(1.2f, 8f, "specchio"), Posa(8f, 9.6f, "seduto")), roba = listOf(Roba(9.4f, 11f, Cosa.PALLINA, -1)),
            voci = listOf(Voce(1.2f, 2.8f, "RESTITUIAMOLA"), Voce(2.9f, 4.5f, "MAI!"), Voce(4.6f, 6.2f, "SIAMO CANI ONESTI"), Voce(6.3f, 7.9f, "SIAMO CANI RICCHI"), Voce(8.2f, 10.2f, "DECISO: È NOSTRA")), vie = listOf(Via(0f, 9.4f, Cosa.PALLINA, f(0, 1.0, 0.62, 0.06)))),
        // 25. Gialla, tonda, profumata. Era un limone
        Biagio.Scena.IL_LIMONE to Copione(10f, f(0, -2, 0.3, 1.4, -2, 0.3, 3.2, 9, 0.3, 4.4, 9, 0.3, 5, 6.6, 0.6, 6.2, 6.6, 0.6, 7.6, 1.6, 0.3, 10, -16, 0.4), listOf(f(0, 0, 0.3, 7.4, 0, 0.3, 10, -22, 0.3)), listOf(Posa(0f, 1.4f, "seduto"), Posa(3.2f, 4.4f, "gioca"), Posa(5f, 6.2f, "seduto")),
            listOf(Gesto(1.1f, 1.5f, 0, Animazioni.Gesto.PASSAGGIO)), roba = listOf(Roba(0f, 1.3f, Cosa.LIMONE, 0), Roba(3.2f, 4.4f, Cosa.LIMONE, -1)), voci = listOf(Voce(0.2f, 1.4f, "GIALLA! È LEI!"), Voce(3.2f, 4.4f, "PRESA! MMM..."), Voce(4.6f, 6.4f, "MA È UN LIMONE!"), Voce(7f, 9f, "QUESTA LA PAGHI")), guarda = 1,
            vie = listOf(Via(1.3f, 3.2f, Cosa.LIMONE, (arco(1.3f, 0.4f, 0.8f, 2.4f, 8f, 0.06f, 1.8f, 0.3f) + listOf(3.2f, 9.4f, 0.3f, 0.06f)).toFloatArray()), Via(4.4f, 10f, Cosa.LIMONE, f(4.4, 9.4, 0.3, 0.5, 4.8, 10.6, 0.3, 0.06)))),
        // 26. Insegue l'addetto finché quello non molla la pallina. Poi non gli interessa più nulla di lui
        Biagio.Scena.TU_SEI_LIBERO to Copione(10f, f(0, -15, 0.3, 3.4, 11, 0.3, 4.6, 2, 0.6, 7.2, 2, 0.6, 10, -20, 0.6), listOf(f(0, -11, 0.3, 3.6, 13.6, 0.3, 5, 18, 0.3, 10, 18, 0.3)), listOf(Posa(4.6f, 7.2f, "seduto")), listOf(Gesto(5.4f, 7f, 0, P)),
            roba = listOf(Roba(0f, 2.8f, Cosa.PALLINA, 0), Roba(4.6f, 10f, Cosa.PALLINA, -1)), voci = listOf(Voce(0.8f, 2.6f, "AIUTO!", 1), Voce(3f, 4.4f, "LEI! CORRO DA LEI"), Voce(5f, 7f, "TU SEI LIBERO")), vie = listOf(Via(2.8f, 4.6f, Cosa.PALLINA, arco(2.8f, 9f, 0.95f, 4.4f, 1.6f, 0.06f, 1.6f, 0.6f).toFloatArray()))),
        // 27. Il rigore di naso: portiere spiazzato
        Biagio.Scena.RIGORE_DI_NASO to Copione(10f, f(0, 0.4, 0.4, 1.4, 0.4, 0.4, 2.6, -5, 0.4, 3.8, -5, 0.4, 4.9, 0.5, 0.4, 5.3, 1.4, 0.4, 7.4, 1.4, 0.4, 10, 20, 0.4), listOf(f(0, 11, 0.4, 5, 11, 0.4, 5.6, 9.6, 0.4, 10, 9.6, 0.4)),
            listOf(Posa(0f, 1.4f, "annusa"), Posa(2.6f, 3.8f, "seduto"), Posa(5.3f, 7.4f, "gioca")), listOf(Gesto(5f, 7.4f, 0, S), Gesto(7.8f, 9.6f, 0, P)), voci = listOf(Voce(0.2f, 1.6f, "SUL DISCHETTO..."), Voce(2.6f, 4f, "SILENZIO"), Voce(5.6f, 7.4f, "GOOOL! SOTTO IL SETTE")), guarda = 1,
            vie = listOf(Via(0f, 10f, Cosa.PALLINA, f(0, 0.95, 0.4, 0.06, 4.9, 0.95, 0.4, 0.06, 5.5, 9, 0.9, 0.5, 6.2, 16, 1.2, 0.06, 7, 19, 1.2, 0.06)))),
        // 28. Servizio fotografico: lui, lei e il profilo migliore
        Biagio.Scena.SERVIZIO_FOTOGRAFICO to Copione(10.5f, f(0, -8, 0.3, 1.6, 0, 0.3, 7.6, 0, 0.3, 8.2, 2.4, 0.3, 10.5, 18, 0.6), listOf(f(0, 4, 0.3, 8, 4, 0.3, 10.5, 15, 0.4)), listOf(Posa(1.6f, 3.4f, "seduto"), Posa(3.4f, 5.2f, "gioca"), Posa(5.2f, 7.6f, "seduto")), listOf(Gesto(8.1f, 9f, 0, P)),
            roba = listOf(Roba(0f, 10.5f, Cosa.PALLINA, -1), Roba(8.2f, 10.5f, Cosa.CAPPELLO, -1)), voci = listOf(Voce(1.7f, 3.3f, "IL PROFILO BUONO"), Voce(3.5f, 5.1f, "LEI È FOTOGENICA"), Voce(5.4f, 7.4f, "LE FOTO COSTANO"), Voce(8.3f, 10f, "PRENDO IL CAPPELLO")), vesti = listOf(Veste.FOTOGRAFO)),
        // 29. Sfila scortato come un presidente
        Biagio.Scena.LA_SCORTA to Copione(11f, f(0, -12, 0.5, 5, -1, 0.5, 6.8, -1, 0.5, 11, 9, 0.5), listOf(f(0, -10.4, 0.3, 5, 0.6, 0.3, 6.8, 0.6, 0.3, 11, 10.6, 0.3), f(0, -13.8, 0.3, 5, -2.8, 0.3, 6.8, -2.8, 0.3, 11, 7.2, 0.3)), listOf(Posa(5f, 6.8f, "seduto")),
            roba = listOf(Roba(0f, 11f, Cosa.PALLINA, -1)), voci = listOf(Voce(1f, 3f, "FATE LARGO"), Voce(3.2f, 4.8f, "TRASPORTO VALORI"), Voce(5f, 6.8f, "NIENTE AUTOGRAFI"), Voce(7.4f, 9.6f, "LA PALLINA NON PARLA"))),
        // 30. Sembra che dorma. Provaci
        Biagio.Scena.NON_CI_PROVARE to Copione(11f, f(0, 1, 0.4, 11, 1, 0.4), listOf(f(0, 12, 0.3, 4.6, 2.9, 0.3, 6, 2.9, 0.3, 7.4, 5.6, 0.3, 8.6, 5.6, 0.3, 9.6, 3.6, 0.3, 10, 3.6, 0.3, 11, 9, 0.3)), listOf(Posa(0f, 11f, "seduto")),
            voci = listOf(Voce(0.6f, 2.4f, "ZZZ..."), Voce(2.8f, 4.4f, "ZZZ... LA MIA..."), Voce(4.7f, 6.4f, "NON CI PROVARE"), Voce(7f, 8.6f, "ZZZ..."), Voce(9.5f, 11f, "TI HO SENTITO")), vie = listOf(Via(0f, 11f, Cosa.PALLINA, f(0, 1.5, 0.45, 0.06)))))


    val TUTTE: List<Biagio.Scena> = COPIONI.keys.toList()
    fun durata(s: Biagio.Scena): Float? = COPIONI[s]?.durata
    /** Le battute, per i controlli e per le traduzioni. */
    fun battute(s: Biagio.Scena): List<String> = COPIONI[s]?.voci?.map { it.testo } ?: emptyList()

    /** Palleggio da fermo: cade dalla mano, tocca l'erba e torna su (0 a terra, 1 in mano); mai ferma a mezz'aria. */
    fun rimbalzo(t: Float): Float { val q = (t / 0.86f) % 1f; val c = if (q < 0.5f) q / 0.5f else (1f - q) / 0.5f; return 1f - c * c }

    /** Ingombro ovale attorno a un uomo: Biagio viene spostato di lato quanto basta, con continuità lungo x. */
    fun scansa(x: Float, y: Float, ux: Float, uy: Float): Float {
        val q = (x - ux) / 1.05f
        if (abs(q) >= 1f) return y
        val serve = 0.66f * kotlin.math.sqrt(1f - q * q)
        val dy = y - uy
        if (abs(dy) >= serve) return y
        return uy + if (dy < -0.2f) -serve else serve
    }

    fun attimo(s: Biagio.Scena, t: Float): Attimo? {
        val c = COPIONI[s] ?: return null
        if (t < 0f || t >= c.durata) return null
        val x = posto(c.cane, t, 0); val h = 0.05f
        // 24/12: Biagio gira intorno alle persone, non le attraversa (tranne nella scenetta della scarpa)
        var y = posto(c.cane, t, 1)
        if (s != Biagio.Scena.LA_SCARPA) c.uomini.forEach { u -> y = scansa(x, y, posto(u, t, 0), posto(u, t, 1)) }
        val dx = (posto(c.cane, t + h, 0) - posto(c.cane, t - h, 0)) / (2 * h); val dy = (posto(c.cane, t + h, 1) - posto(c.cane, t - h, 1)) / (2 * h)
        val v = kotlin.math.hypot(dx, dy); val ferma = c.pose.firstOrNull { t >= it.da && t < it.a }
        fun p(q: Float) = q - kotlin.math.floor(q)
        val uomini = c.uomini.mapIndexed { i, u ->
            val g = c.gesti.firstOrNull { it.chi == i && t >= it.da && t < it.a }
            val cosa = c.roba.any { it.cosa == Cosa.CAPPELLO }
            Uomo(posto(u, t, 0), posto(u, t, 1), g?.gesto, if (g == null) 0f else { val q = ((t - g.da) / g.gesto.durata).coerceIn(0f, 1f); if (g.fermo >= 0f) kotlin.math.min(q, g.fermo) else if (g.gesto == P) p((t - g.da) / g.gesto.durata) else q }, cappello = !cosa, veste = c.vesti.getOrElse(i) { Veste.SICUREZZA })
        }
        val versoUomo = if ((uomini.firstOrNull()?.x ?: (x + 1f)) >= x) 1 else -1
        val verso = when { ferma == null -> if (dx >= 0f) 1 else -1; ferma.mossa == "gioca" -> versoUomo; ferma.mossa == "seduto" -> if (c.guarda == 1) versoUomo else 0; ferma.mossa == "specchio" -> if (((t - ferma.da) / 1.7f).toInt() % 2 == 0) 1 else -1; else -> 1 }
        val (mossa, k) = when {
            ferma != null -> (if (ferma.mossa == "specchio") "gioca" else ferma.mossa) to p((t - ferma.da) * when (ferma.mossa) { "gioca" -> 1.6f; "pipi" -> 0.5f; "seduto" -> 0.4f; else -> 1f })
            v > 4.2f -> "galoppa" to p(t * 2.5f); v > 0.3f -> "trotta" to p(t * 2f); else -> "fermo" to p(t * 0.5f)
        }
        val og0 = c.roba.filter { t >= it.da && t < it.a }.map { r -> when (r.dove) {
            -1 -> Oggetto(r.cosa, x + (if (verso == 0) 0.12f else verso * 0.42f), y, if (ferma?.mossa == "seduto") 0.56f else 0.52f, bocca = true)
            0 -> Oggetto(r.cosa, uomini[0].x + (if (x < uomini[0].x) -0.22f else 0.22f), uomini[0].y, 0.93f, 0)
            else -> Oggetto(r.cosa, posto(c.cane, r.da, 0), posto(c.cane, r.da, 1), 0.06f) } } +
            c.vie.filter { t >= it.da && t < it.a }.map { v -> if (v.palleggio) Oggetto(v.cosa, lungo(v.strada, t, 0), lungo(v.strada, t, 1), rimbalzo(t), 0, palleggio = true) else Oggetto(v.cosa, lungo(v.strada, t, 0), lungo(v.strada, t, 1), lungo(v.strada, t, 2).coerceAtLeast(0.06f)) }
        // Passaggio di mano: dalla mano alla bocca (o al volo) ci mette un quarto di secondo, non sparisce da una parte per comparire dall'altra
        val og = og0.map { o ->
            val r = c.roba.firstOrNull { it.cosa == o.cosa && t >= it.da && t < it.a } ?: return@map o
            if (r.dove == 0 || t - r.da >= PASSA) return@map o
            val p = c.roba.firstOrNull { it.cosa == o.cosa && it.dove == 0 && abs(it.a - r.da) < 0.05f && uomini.isNotEmpty() } ?: return@map o
            val q = (t - r.da) / PASSA; val lx = uomini[0].x + (if (x < uomini[0].x) -0.22f else 0.22f)
            Oggetto(p.cosa, lx + (o.x - lx) * q, uomini[0].y + (o.y - uomini[0].y) * q, 0.93f + (o.z - 0.93f) * q)
        }
        val voce = c.voci.firstOrNull { t >= it.da && t < it.a }
        return Attimo(x, y, mossa, k, verso, uomini, c.lacci.firstOrNull { t >= it.da && t < it.a }?.come, og, voce?.testo, voce?.chi ?: 0)
    }

    /**
     * I punti del guinzaglio, dal collare in poi (x, y, altezza). La lunghezza resta sempre credibile.
     * [t] fa ondeggiare la corda trascinata.
     */
    fun corda(a: Attimo, t: Float): List<Triple<Float, Float, Float>> {
        val v = if (a.verso == 0) 1 else a.verso; val collo = Triple(a.x + v * 0.18f, a.y, 0.46f)
        val u = a.uomini.firstOrNull() ?: Uomo(a.x - 1f, a.y); val giu = u.gesto == S || u.gesto == C; val mano = Triple(u.x + (if (a.x < u.x) -0.28f else 0.28f), u.y, if (giu) 0.35f else 0.95f)
        return when (a.guinzaglio) {
            null -> emptyList()
            Guinzaglio.STRASCICO -> List(9) { i -> val q = i / 8f; if (i == 0) collo else Triple(collo.first - v * (0.15f + 1.5f * q), collo.second + 0.16f * q * sin(t * 11f - q * 7f), 0.46f * (1f - q * 2.6f).coerceAtLeast(0f) + 0.03f) }
            Guinzaglio.TESO -> List(7) { i -> val q = i / 6f; Triple(collo.first + (mano.first - collo.first) * q, collo.second + (mano.second - collo.second) * q, collo.third + (mano.third - collo.third) * q - 0.10f * sin(q * PI.toFloat())) }
            Guinzaglio.IN_MANO -> List(9) { i -> val q = i / 8f; val o = sin(t * 8f) * 0.10f; Triple(mano.first + (0.16f * sin(q * 2f * PI.toFloat()) + o * q), mano.second, mano.third - 0.62f * sin(q * PI.toFloat()) * (if (giu) 0.4f else 1f)) }
            Guinzaglio.AVVOLTO -> List(26) { i -> val q = i / 25f; val an = q * 6f * PI.toFloat(); Triple(u.x + 0.27f * cos(an), u.y + 0.20f * sin(an), if (giu) 0.12f + 0.16f * abs(sin(an)) else 0.25f + 0.75f * q) }
        }
    }
}
