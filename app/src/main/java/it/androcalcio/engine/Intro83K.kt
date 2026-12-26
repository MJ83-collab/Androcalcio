package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Regia dell'intro nello stile 83Kfake (24/12, richiesta di Marco) e dell'ingresso in campo: chi sta dove, che mossa fa, dove va la palla,
 * da dove si guarda. Solo conti: disegna `ui/components/Campo83K`. I tempi sono quelli della musica dei due filmati (gol o fuori).
 * Metri dal centro del campo: x verso la porta di destra, z verso la tribuna vicina, y in alto.
 */
object Intro83K {
    /** [chi] 0..5 casa (0 = l'eroe), 6..10 ospiti (6 = portiere), 20 il Mister. [mossa] null = cammina o corre da solo. [verso] (dx, dz) dove guarda. */
    class Attore(val chi: Int, val x: Float, val z: Float, val vx: Float, val vz: Float, val mossa: String, val k: Float = 0f, val salto: Float = 0f)
    class Quadro(val attori: List<Attore>, val palla: FloatArray, val cine: FloatArray, val arbitro: Pair<Float, Float> = -8f to -20f,
                 /** Biagio: x, z, mossa, k (null = non c'è). */
                 val biagio: Attore? = null, val scritta: String? = null,
                 /** L'arbitro porta il pallone sotto il braccio; gli occhi di tutti seguono la palla. */
                 val portaPalla: Boolean = false, val guardano: Boolean = true)

    const val MISTER = 20
    /** Il titolo compare qui; dopo la scena resta viva. */
    fun titolo(gol: Boolean) = if (gol) 16.0f else 16.4f
    /** Piede sul pallone nella rovesciata. */
    fun tocco(gol: Boolean) = if (gol) 11.45f else 12.0f

    private fun liscio(q: Float): Float { val x = q.coerceIn(0f, 1f); return x * x * (3f - 2f * x) }
    private fun mix(a: Float, b: Float, k: Float) = a + (b - a) * k
    private fun ciclo(v: Float) = v - kotlin.math.floor(v)
    private fun andatura(v: Float) = if (v < 0.3f) "fermo" else if (v < 2.4f) "cammina" else if (v < 4.6f) "corsetta" else "corre"
    /** Angolo del corpo come lo usa il campo (0 = verso la porta di destra). */
    fun angolo(vx: Float, vz: Float) = atan2(-vz, vx)

    /** Parabola di un pallone da a a b in [d] secondi, con gravità vera. */
    private fun volo(a: FloatArray, b: FloatArray, d: Float, t: Float): FloatArray {
        val q = (t / d).coerceIn(0f, 1f); val s = q * d
        val vy = (b[1] - a[1]) / d + 4.9f * d
        return floatArrayOf(mix(a[0], b[0], q), max(0.11f, a[1] + vy * s - 4.9f * s * s), mix(a[2], b[2], q))
    }

    /** Dove sta il piede dell'eroe quando colpisce (la palla ci deve arrivare davvero). */
    private const val EX = 42.5f; private const val EZ = 1.0f
    private val PIEDE = floatArrayOf(EX - 0.08f, 2.13f, EZ + 0.18f)

    fun quadro(t: Float, gol: Boolean): Quadro {
        val to = tocco(gol); val festa = if (gol) 13.0f else 13.4f; val replay = 14.5f; val fine = titolo(gol)
        return when {
            t < 4.0f -> ingresso(t)
            t < 8.6f -> fuga(t - 4.0f)
            t < to + 0.32f -> rovesciata(t - to, gol, 0)
            t < festa -> rovesciata(t - to, gol, 1)
            t < (if (gol) replay else fine) -> dopo(t - festa, gol)
            t < fine -> rovesciata(-0.45f + (t - replay) * 0.55f, gol, 2)
            else -> finale(t - fine, gol)
        }
    }

    // --- le squadre entrano, l'arbitro davanti col pallone
    private fun ingresso(t: Float): Quadro {
        val v = 1.35f; val z = -9f + v * t; val l = ArrayList<Attore>()
        for (i in 0 until 6) l += Attore(i, -(1.05f + 0.62f * i), z - 0.55f - 0.95f * i, 0f, 1f, "cammina")
        for (i in 0 until 5) l += Attore(6 + i, 1.05f + 0.62f * i, z - 0.55f - 0.95f * i, 0f, 1f, "cammina")
        l += Attore(MISTER, -11f, -30f, 0f, 1f, "applauso", ciclo(t * 0.9f))
        val k = liscio(t / 4f)
        return Quadro(l, floatArrayOf(0.20f, 0.95f, z + 0.27f), floatArrayOf(-2.4f + 2.7f * k, 0.55f + 0.55f * k, z + 4.4f + 1.4f * (1 - k), 0.05f * k, 1.35f, z - 0.6f, 42f), 0f to z,
            scritta = if (t in 0.5f..3.6f) "MARCO JANNINO" else null, portaPalla = true, guardano = false)
    }

    // --- fuga sulla fascia: finta, scivolata saltata di lato, pallone spinto avanti e rincorso
    private fun fuga(t: Float): Quadro {
        val v = 7.0f; val x = 6f + v * t
        val scarto = liscio((t - 1.35f) / 0.35f) * (1f - liscio((t - 2.1f) / 0.6f))
        val z = 20f - 1.7f * scarto - 5f * liscio((t - 3f) / 1.6f)
        val dz = (20f - 1.7f * (liscio((t + 0.05f - 1.35f) / 0.35f) * (1f - liscio((t + 0.05f - 2.1f) / 0.6f))) - 5f * liscio((t + 0.05f - 3f) / 1.6f) - z) / 0.05f
        val passo = ciclo(t / 0.62f)                                        // ogni 62 centesimi un tocco
        val spinta = 0.45f + 0.75f * sin(PI.toFloat() * passo)
        val l = ArrayList<Attore>()
        l += Attore(0, x, z, v, dz, "corre")
        l += Attore(1, x - 3.2f, 11f, 1f, 0f, "corre"); l += Attore(2, x + 4.5f - t * 0.3f, 4f, 1f, 0f, "corre")
        l += Attore(3, x - 9f, 15f, 1f, 0f, "corsetta"); l += Attore(4, x - 7f, -2f, 1f, 0f, "corsetta"); l += Attore(5, x - 12f, 6f, 1f, 0f, "corsetta")
        l += Attore(6, 50.5f, 1.5f, -1f, 0.2f, "pronto", ciclo(t * 0.8f))
        // il difensore arriva di fronte e si butta: scivola dove l'eroe stava per passare
        val ts = t - 1.25f; val xs = 6f + v * 1.75f + 1.3f
        l += if (ts < 0f) Attore(7, xs - ts * 5.6f, 20.2f, -1f, 0f, "corre") else { val e = 1f - (1f - min(1f, ts / 1.1f)).let { it * it }; Attore(7, xs - 2.7f * e, 20.2f, -1f, 0f, "scivolata", min(0.99f, ts / 1.7f)) }
        l += Attore(8, x - 2.4f + t * 0.25f, 17.2f - 2.2f * liscio((t - 2.6f) / 1.5f), v, -0.4f, "corre"); l += Attore(9, x + 6f, 7f, 1f, 0.2f, "corre"); l += Attore(10, x + 1.5f, 0f, 1f, 0f, "corre")
        l += Attore(MISTER, 2f, -36f, 0f, 1f, "incita", ciclo(t))
        return Quadro(l, floatArrayOf(x + spinta, 0.12f, z + 0.10f + dz * 0.02f), floatArrayOf(x + 3.6f - 0.7f * t, 0.85f, z + 6.6f - 0.5f * t, x + 0.5f, 1.05f, z - 0.6f, 40f), x - 12f to 8f)
    }

    // --- cross e rovesciata. [t] = secondi dal tocco; [vista] 0 di lato, 1 da dietro la porta, 2 replay
    private fun rovesciata(t: Float, gol: Boolean, vista: Int): Quadro {
        val durata = 1.25f; val contatto = 0.53f
        val kr = contatto + t / durata
        // prima dello stacco: legge il cross, arretra di due metri a piccoli passi con gli occhi sul pallone, si pianta (24/12)
        val stacco = -contatto * durata
        val l = ArrayList<Attore>()
        // l'eroe da' le spalle alla porta, aspetta il cross e si alza
        if (t < stacco) { val s = stacco - t; val via = liscio((s - 0.25f) / 1.5f)
            l += Attore(0, EX - 1.9f * via, EZ + 0.7f * via, -1f, 0.55f * via, "vigile", ciclo(t * 0.6f + 3f)) }
        else l += Attore(0, EX, EZ, -1f, 0f, "rovesciata", kr.coerceIn(0f, 0.99f))
        l += Attore(1, 36.5f, -7f, 1f, 0.6f, "vigile", ciclo(t * 0.7f + 3f)); l += Attore(2, 38f, 8f, 1f, -0.7f, "vigile", ciclo(t * 0.9f + 3f))
        l += Attore(3, 30f, -2f, 1f, 0f, "vigile", ciclo(t + 3f)); l += Attore(4, 43f, -27f, -0.2f, 1f, "fermo", ciclo(t + 3f)); l += Attore(5, 27f, 12f, 1f, 0f, "vigile", ciclo(t + 3f))
        // portiere: sulla linea, poi in volo verso l'angolo (piu' tardi della palla)
        val tp = t - 0.14f; val meta = floatArrayOf(52.5f, if (gol) 1.95f else 3.6f, if (gol) -2.75f else -3.2f)
        l += if (tp < 0f) Attore(6, 51.3f, 0.1f, -1f, 0f, "pronto", ciclo(t * 0.8f + 2f)) else Attore(6, 51.3f, 0.1f - 2.1f * liscio(tp / 0.75f), -1f, 0f, "tuffoaD", min(0.99f, tp / Portieri.Mossa.TUFFO.durata))
        val guarda = if (t < 0.1f) "vigile" else if (gol) "capelli" else "fermo"
        l += Attore(7, 44.6f, 2.1f, -1f, -0.4f, guarda, ciclo(t * 0.4f + 2f)); l += Attore(8, 40.6f, -2.4f, 1f, 0.8f, guarda, ciclo(t * 0.4f + 3f))
        l += Attore(9, 45.5f, -5.5f, -1f, 0.5f, guarda, ciclo(t * 0.4f + 4f)); l += Attore(10, 37.5f, 4.5f, 1f, -0.4f, guarda, ciclo(t * 0.4f + 5f))
        l += Attore(MISTER, 9f, -36f, 1f, 0.6f, "piegato", ciclo(t + 3f))
        val tv = if (gol) 0.55f else 0.60f
        val palla = when {
            t < 0f -> volo(floatArrayOf(43.2f, 0.12f, -26.6f), PIEDE, 1.9f, t + 1.9f)
            t < tv -> { val q = t / tv; floatArrayOf(mix(PIEDE[0], meta[0], q), mix(PIEDE[1], meta[1], q) + 0.25f * sin(PI.toFloat() * q), mix(PIEDE[2], meta[2], q)) }
            gol -> { val s = t - tv; val q = liscio(s / 0.16f); floatArrayOf(52.5f + 1.55f * q, max(0.12f, meta[1] - 4.2f * max(0f, s - 0.05f) * max(0f, s - 0.05f)), meta[2] + 0.2f * q) }
            else -> { val s = t - tv; floatArrayOf(52.5f + 17f * s, meta[1] + 2.2f * s - 4.9f * s * s, meta[2] - 4f * s) }
        }
        val cine = when (vista) {
            0 -> floatArrayOf(39.6f + 0.35f * (t + 1.6f), 1.15f, 8.6f - 0.5f * (t + 1.6f), 43.2f, 1.75f, 0.2f, 38f)
            1 -> floatArrayOf(57.6f, 1.9f, -6.2f, 47.5f, 1.45f, -0.6f, 44f)
            else -> floatArrayOf(45.4f, 0.7f, 6.4f, 42.7f, 1.55f, EZ, 40f)
        }
        return Quadro(l, palla, cine, 33f to 14f, scritta = if (vista == 2) "REPLAY" else if (vista == 1 && t > tv - 0.05f) (if (gol) "GOOOL!" else "FUORI!") else null)
    }

    // --- esultanza sotto la curva col Mister, oppure mani nei capelli
    private fun dopo(t: Float, gol: Boolean): Quadro {
        val l = ArrayList<Attore>(); val z = -20f
        if (gol) {
            val c = liscio(t / 0.7f)
            l += Attore(0, 0f, z - 2.6f + 2.6f * c, 0f, 1f, "ginocchia", ciclo(t * 1.2f))
            for (i in 1..5) l += Attore(i, floatArrayOf(-2.15f, 1.35f, -3.25f, 2.5f, 3.7f)[i - 1], z - 1.0f - 0.35f * (i / 3) , -0.05f * (i - 3), 1f, if (i % 2 == 0) "su" else "urlo", ciclo(t * 1.2f + i * 0.23f))
            l += Attore(MISTER, -1.05f, z - 1.2f, 0.1f, 1f, "su", ciclo(t * 1.3f))
        } else {
            l += Attore(0, 1.0f, z - 0.2f, 0.1f, 1f, "deluso1", ciclo(t * 0.3f))
            l += Attore(1, 2.4f, z - 1.4f, -0.3f, 1f, "capelli", ciclo(t * 0.4f)); l += Attore(2, -2.6f, z - 1.2f, 0.3f, 1f, "piegato", ciclo(t * 0.3f)); l += Attore(3, 4f, z - 2.4f, 0f, 1f, "fianchi", ciclo(t * 0.3f))
            l += Attore(4, -4f, z - 2.2f, 0f, 1f, "deluso2", ciclo(t * 0.3f)); l += Attore(5, 5.6f, z - 3.4f, 0f, 1f, "fianchi", ciclo(t * 0.4f))
            l += Attore(MISTER, -0.7f, z, 0.1f, 1f, "rabbia", ciclo(t * 0.9f))
        }
        for (i in 0 until 5) l += Attore(6 + i, 14f + i * 2.5f, z + 9f, 1f, 0f, "fermo")
        return Quadro(l, floatArrayOf(20f, 0.12f, z), floatArrayOf(0.5f - 0.25f * t, 1.0f, z + 5.4f - 0.35f * t, 0f, if (gol) 1.25f else 1.35f, z - 0.6f, 42f), 24f to z,
            scritta = if (gol) "GOOOL!" else if (t < 1.4f) "NOOO!" else "MIA NONNA LA METTEVA!")
    }

    /**
     * Il Mister sul titolo (24/12: prima ripeteva sempre lo stesso gesto): quasi sempre guarda, a braccia conserte o con le mani sui fianchi;
     * ogni tanto fa un gesto, mai due volte di fila lo stesso, e poi torna calmo. Restituisce mossa e punto della mossa.
     */
    fun mister(t: Float, gol: Boolean): Pair<String, Float> {
        val calmi = listOf("conserte", "fianchi", "vigile"); val gesti = if (gol) listOf("applauso", "pugno", "indica", "su") else listOf("indica", "capelli", "calma", "rabbia")
        var da = 0f; var n = 0
        while (true) {
            val calma = n % 2 == 1                                    // appena arriva il titolo fa un gesto, poi si calma
            val durata = if (calma) 4.2f + 1.3f * ((n * 7) % 4) else 1.9f + 0.4f * (n / 2 % 3)
            if (t < da + durata) { val s = t - da
                return if (calma) calmi[(n / 2) % 3] to ciclo(0.2f * n + s * 0.17f) else gesti[(n / 2 * 3) % 4] to ciclo(s * 0.62f) }
            da += durata; n++
        }
    }

    // --- titolo: l'eroe e un avversario si contendono la palla, il Mister dietro, Biagio seduto davanti
    private fun finale(t: Float, gol: Boolean): Quadro {
        val l = ArrayList<Attore>(); val z = -6f
        l += Attore(0, -0.92f, z, 0.25f, 1f, if (gol) "pugno" else "fianchi", ciclo(t * (if (gol) 0.55f else 0.35f)))
        l += Attore(7, 1.08f, z - 0.25f, -0.25f, 1f, if (gol) "conserte" else "indica", ciclo(t * (if (gol) 0.22f else 0.8f)))
        val (gesto, fase) = mister(t, gol); l += Attore(MISTER, 0.05f, z - 1.15f, 0f, 1f, gesto, fase)
        for (i in listOf(1, 2, 3, 4, 5, 6, 8, 9, 10)) l += Attore(i, -30f + i * 6f, z - 44f + 20f, 0f, 1f, "fermo", ciclo(t * 0.3f + i * 0.1f))
        val giro = 0.35f * sin(t * 0.35f)
        return Quadro(l.sortedBy { it.chi }, floatArrayOf(-0.42f, 0.12f, z + 0.75f), floatArrayOf(giro, 1.05f, z + 6.4f, 0f, 2.05f, z, 41f), 26f to z - 20f,
            Attore(0, 0.36f, z + 1.0f, 0f, 1f, "seduto", ciclo(t * 0.4f)), guardano = false)
    }

    // ---- Ingresso in campo prima della partita
    const val INGRESSO = 9.5f
    private const val PASSO = 2.5f

    /** Posto di un giocatore ([i] 0..10, [casa]) ai secondi [t]: esce in fila dal lato delle panchine e si schiera guardando la telecamera. Restituisce x, z, verso x, verso z, velocità. */
    fun schieramento(i: Int, casa: Boolean, t: Float): FloatArray {
        val s = if (casa) -1f else 1f
        val x0 = s * 0.75f; val z0 = -22.5f - 1.25f * i
        val x1 = s * (1.1f + (10 - i) * 0.88f); val z1 = -13f
        val d = hypot(x1 - x0, z1 - z0); val fatti = min(d, t * PASSO); val q = fatti / d
        val fermo = fatti >= d
        return floatArrayOf(mix(x0, x1, q), mix(z0, z1, q), if (fermo) 0f else (x1 - x0) / d, if (fermo) 1f else (z1 - z0) / d, if (fermo) 0f else PASSO)
    }

    fun cineIngresso(t: Float): FloatArray {
        val k = liscio(t / 7.5f)
        return floatArrayOf(-7f + 7f * k, 1.3f + 2.4f * k, -9.5f + 8.5f * k, 0f, 1.2f + 0.2f * k, -20f + 6.5f * k, 40f)
    }
    fun mossaPer(v: Float) = andatura(v)

    // ---- Foto di squadra prima del fischio: cinque davanti con le mani sulle ginocchia, sei dietro, il portiere di lato
    const val FOTO = 3.8f
    /** Lo scatto (lampo bianco). */
    const val SCATTO = 1.9f
    /** [i] 0..10, il portiere per ultimo (10): x, z, mossa. Davanti cinque abbracciati (ai lati la mano sul ginocchio), dietro gli altri negli spazi. */
    fun postoFoto(i: Int): Attore = if (i < 5) Attore(i, -1.44f + 0.72f * i, -12.1f, 0f, 1f, if (i == 0) "foto_giuD" else if (i == 4) "foto_giuS" else "foto_giu", 0f)
        else if (i < 10) Attore(i, -1.08f + 0.72f * (i - 5), -12.85f, 0f, 1f, "foto_su", 0f) else Attore(i, -1.80f, -12.85f, 0f, 1f, "foto_su", 0f)
    fun cineFoto(t: Float, dritto: Boolean) = if (dritto) floatArrayOf(-0.05f, 0.95f, -4.7f - 0.10f * t, -0.05f, 1.22f, -12.4f, 40f) else floatArrayOf(-0.05f, 0.85f, -8.3f - 0.08f * t, -0.05f, 1.02f, -12.4f, 38f)

    /** Migliore in campo: lui in primo piano a braccia conserte, la scheda gli sta accanto (telefono steso) o sotto (dritto). */
    fun cineMigliore(t: Float, dritto: Boolean): FloatArray { val k = liscio(t / 2.2f)
        return if (dritto) floatArrayOf(0.5f - 0.5f * k, 1.25f, -5.0f - 0.35f * (1 - k), 0f, 0.62f, -9.6f, 37f) else floatArrayOf(-0.9f + 0.4f * k, 1.15f, -5.3f - 0.5f * (1 - k), -0.60f, 1.10f, -9.6f, 34f) }
}

/**
 * Prima del fischio (26/12, richiesta di Marco): dopo la foto di squadra le due stelle a confronto, poi i due allenatori davanti alla loro panchina.
 * Solo conti: disegna ui/ScenePresentazione. Stesse coordinate di [Intro83K].
 */
object PrimaDelFischio {
    const val STELLE = 7f
    const val ALLENATORE = 5.5f
    private fun liscio(q: Float): Float { val x = q.coerceIn(0f, 1f); return x * x * (3f - 2f * x) }

    /** Posto della stella ([casa] a sinistra): x, z, verso x, verso z. Col telefono dritto stanno più vicine. */
    fun posto(casa: Boolean, dritto: Boolean): FloatArray { val s = if (casa) -1f else 1f; return floatArrayOf(s * (if (dritto) 0.62f else 1.25f), -9.6f, -s * 0.16f, 1f) }
    /** Gesto della stella: braccia conserte, poi le mani sui fianchi. */
    fun gesto(casa: Boolean, t: Float): String = if ((t > 3.6f) == casa) "fianchi" else "conserte"
    fun cineStelle(t: Float, dritto: Boolean): FloatArray { val k = liscio(t / 2.6f)
        return if (dritto) floatArrayOf(0.5f - 0.5f * k, 1.15f, -4.7f - 0.45f * (1f - k), 0f, 0.74f, -9.6f, 37f)
        else floatArrayOf(-0.8f + 0.8f * k, 1.05f, -4.9f - 0.6f * (1f - k), 0f, 1.02f, -9.6f, 36f) }

    /** L'allenatore sta davanti alla sua panchina, sul bordo dell'area tecnica: x, z. */
    fun allenatore(casa: Boolean): FloatArray = floatArrayOf(Panchina.centro(casa) - 0.35f, -34.75f)
    fun cineAllenatore(casa: Boolean, t: Float, dritto: Boolean): FloatArray { val c = Panchina.centro(casa); val k = liscio(t / 3f); val v = if (casa) 1f else -1f
        return if (dritto) floatArrayOf(c + v * (0.9f - 0.6f * k), 1.45f, -30.1f, c, 0.80f, -35f, 36f)
        else floatArrayOf(c + v * (1.7f - 0.9f * k), 1.40f, -30.6f, c + 1.05f, 1.12f, -35f, 36f) }

    /** La stella: il più forte fra chi gioca; a parità chi segna di più, poi il capitano del gruppo (il più anziano). Il portiere solo se nettamente migliore. */
    fun stella(xi: List<it.androcalcio.data.Player>): it.androcalcio.data.Player? =
        xi.maxWithOrNull(compareBy<it.androcalcio.data.Player> { it.overall - (if (it.role == "P") 3 else 0) }.thenBy { it.fi }.thenBy { it.age })

    /** Stelle di fama da 0 a 5, a mezze stelle. */
    fun stelleFama(fama: Int): Float = Math.round(fama.coerceIn(0, 100) / 10f) / 2f
}
