package it.androcalcio.engine

import java.util.zip.Inflater
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Giocatori nuovi (23/12): figure già disegnate col motore dell'intro (strumenti/giocatori_hd), corsa ed esultanza.
 * Il file assets/giocatori.bin non contiene colori ma indici: materiale e tono di ogni punto e, sulla maglia, il punto
 * del tessuto. Qui si leggono e si colorano con pelle, capelli, divisa e numero di ogni giocatore. Solo calcoli.
 */
class FigureHD(private val dati: ByteArray) {
    /** Un movimento visto da un'inclinazione: [ppm] pixel per metro, [n] fotogrammi, [dir] direzioni. */
    class Voce(val nome: String, val elev: Int, val ppm: Int, val n: Int, val dir: Int, val inizi: IntArray)

    /** Figura aperta: [p] materiale*8+tono, [u] e [v] punto della maglia; ([ax], [ay]) = punto a terra. */
    class Figura(val w: Int, val h: Int, val ax: Int, val ay: Int, val p: ByteArray, val u: ByteArray, val v: ByteArray)

    private val voci = HashMap<String, MutableList<Voce>>()
    private val base: Int

    init {
        require(dati.size > 6 && dati[0] == 'G'.code.toByte() && dati[1] == 'H'.code.toByte() && dati[2] == 'D'.code.toByte()) { "giocatori.bin non valido" }
        var i = 4
        fun b() = dati[i++].toInt() and 255
        fun i32() = b() or (b() shl 8) or (b() shl 16) or (b() shl 24)
        val quante = b() or (b() shl 8)
        repeat(quante) {
            val l = b(); val nome = String(dati, i, l, Charsets.US_ASCII); i += l
            val e = b(); val ppm = b(); val n = b(); val d = b()
            voci.getOrPut(nome) { ArrayList() } += Voce(nome, e, ppm, n, d, IntArray(n * d + 1) { i32() })
        }
        base = i
    }

    val nomi: Set<String> get() = voci.keys

    /** Il movimento [nome] disegnato con l'inclinazione più vicina a [elev] gradi. */
    fun voce(nome: String, elev: Float): Voce? = voci[nome]?.minByOrNull { abs(it.elev - elev) }

    /** Apre la figura: fotogramma [f], direzione [d], [taglio] di capelli (0 rasato, 1 corto, 2 lungo, 3 ricci, 4 cresta). */
    fun apri(vo: Voce, f: Int, d: Int, taglio: Int): Figura {
        val k = (f % vo.n) * vo.dir + d % vo.dir
        val inf = Inflater(true)
        try {
            inf.setInput(dati, base + vo.inizi[k], vo.inizi[k + 1] - vo.inizi[k])
            val t = ByteArray(10); leggi(inf, t, 10)
            fun u(j: Int) = t[j].toInt() and 255
            fun s(j: Int) = (u(j) or (t[j + 1].toInt() shl 8)).toShort().toInt()
            val w = u(0); val h = u(1); val fx = u(6); val fy = u(7); val fw = u(8); val fh = u(9)
            val piani = Array(3) { ByteArray(w * h).also { a -> leggi(inf, a, a.size) } }
            if (taglio > 0) {
                val z = ByteArray(fw * fh * 3)
                repeat(taglio) { leggi(inf, z, z.size) }
                for (c in 0 until 3) for (y in 0 until fh) for (x in 0 until fw) {
                    val q = (fy + y) * w + fx + x
                    piani[c][q] = (piani[c][q].toInt() xor z[(c * fh + y) * fw + x].toInt()).toByte()
                }
            }
            return Figura(w, h, s(2), s(4), piani[0], piani[1], piani[2])
        } finally { inf.end() }
    }

    private fun leggi(inf: Inflater, a: ByteArray, n: Int) {
        var i = 0
        while (i < n) { val r = inf.inflate(a, i, n - i); check(r > 0) { "figura interrotta" }; i += r }
    }

    /** Come è vestito e com'è fatto un giocatore: colori 0xRRGGBB. [barba] -1 = senza. [sporco] 0..3 = fango addosso. */
    data class Tinta(
        val pelle: Int, val capelli: Int, val barba: Int, val c1: Int, val c2: Int, val c3: Int, val stile: Maglie.Stile,
        val manica: Int, val calzoncini: Int, val scarpe: Int, val guanti: Int, val portiere: Boolean,
        val num: Int, val colNum: Int, val sporco: Int = 0,
    )

    /** Tavolozza pronta di un giocatore: colori dei materiali e disegno della maglia. */
    class Vestito(val tinta: Tinta) {
        internal val colori = IntArray(256)
        internal val stoffa = IntArray(STOFFE * 8)
        internal val maglia = ByteArray(LATO * LATO * 2)   // davanti, poi dietro (col numero)

        init {
            val t = tinta
            fun sporca(c: Int, k: Float) = misto(c, 0x6B4A28, k * t.sporco / 3f)
            val calze = sporca(t.c1, 0.7f)
            val m = mapOf(
                PELLE to t.pelle, BARBA to (if (t.barba >= 0) misto(t.pelle, t.barba, 0.55f) else t.pelle), RASATO to misto(t.pelle, t.capelli, 0.6f),
                CAPELLI to t.capelli, 6 to 0xFFFFFF, 7 to 0x20150F, 8 to 0x3A1F1C, 9 to 0x4A0F18, 10 to 0xFFFFFF, 11 to 0xC8505A,
                12 to misto(t.pelle, 0x7A2A2A, 0.45f), MANICA to t.manica, 15 to t.c3, 16 to sporca(t.calzoncini, 0.45f), 17 to calze,
                18 to misto(calze, 0xFFFFFF, 0.6f), 19 to t.scarpe, 20 to 0xEEF0F4, 21 to (if (t.portiere) t.guanti else t.pelle), 22 to (if (t.portiere) t.c1 else sporca(t.pelle, 0.3f)))
            for ((i, c) in m) toni(c, colori, i * 8)
            for (i in 8 until 16) colori[i] = BORDO
            val st = intArrayOf(t.c1, t.c2, t.c3, t.colNum) + IntArray(STOFFE - 4) { misto(t.c1, t.c2, 0.9f * it / (STOFFE - 5f)) }
            for (i in 0 until STOFFE) toni(st[i], stoffa, i * 8)
            tessi()
        }

        private fun tessi() {
            val forme = Maglie.motivo(tinta.stile)
            for (y in 0 until LATO) for (x in 0 until LATO) {
                // il disegno va dalla spalla sinistra del giocatore (0) alla destra (1); le figure hanno la sinistra a 63
                val u = 1f - (x + 0.5f) / LATO; val v = (y + 0.5f) / LATO
                var c = if (tinta.stile == Maglie.Stile.SFUMATO) 4 + (v * (STOFFE - 4)).toInt().coerceAtMost(STOFFE - 5) else 0
                for (f in forme) if (dentro(f.uv, u, v)) c = if (f.colore == 3) 2 else 1
                maglia[y * LATO + x] = c.toByte(); maglia[(LATO + y) * LATO + x] = c.toByte()
            }
            if (tinta.num <= 0) return
            val s = tinta.num.toString().takeLast(2)
            val col = s.length * 6 - 1; val largo = if (s.length == 1) 0.40f else 0.74f
            fun acceso(c: Int, r: Int): Boolean = c in 0 until col && r in 0 until 7 && c % 6 < 5 && CIFRE[s[c / 6] - '0'][r][c % 6] == '#'
            for (y in 0 until LATO) for (x in 0 until LATO) {
                val u = 1f - (x + 0.5f) / LATO; val v = (y + 0.5f) / LATO
                val c = kotlin.math.floor((u - 0.5f + largo / 2) / largo * col).toInt(); val r = kotlin.math.floor((v - 0.20f) / 0.44f * 7).toInt()
                val q = (LATO + y) * LATO + x
                if (acceso(c, r)) maglia[q] = 3
                else if (tinta.stile != Maglie.Stile.TINTA && (-1..1).any { a -> (-1..1).any { b -> acceso(c + a, r + b) } }) maglia[q] = 0   // il numero si legge anche sulle righe
            }
        }
    }

    companion object {
        const val PELLE = 2; const val BARBA = 3; const val RASATO = 4; const val CAPELLI = 5; const val BUSTO = 13; const val MANICA = 14
        private const val LATO = 64
        private const val STOFFE = 12
        private const val BORDO = 0xFF100C20.toInt()

        private val CIFRE = listOf(
            listOf(".###.", "##.##", "##.##", "##.##", "##.##", "##.##", ".###."), listOf("..##.", ".###.", "..##.", "..##.", "..##.", "..##.", ".####"),
            listOf("####.", "...##", "...##", ".###.", "##...", "##...", "#####"), listOf("####.", "...##", "...##", ".###.", "...##", "...##", "####."),
            listOf("##.##", "##.##", "##.##", "#####", "...##", "...##", "...##"), listOf("#####", "##...", "####.", "...##", "...##", "...##", "####."),
            listOf(".###.", "##...", "####.", "##.##", "##.##", "##.##", ".###."), listOf("#####", "...##", "...##", "..##.", "..##.", ".##..", ".##.."),
            listOf(".###.", "##.##", "##.##", ".###.", "##.##", "##.##", ".###."), listOf(".###.", "##.##", "##.##", ".####", "...##", "...##", ".###."))

        fun misto(a: Int, b: Int, k: Float): Int {
            val q = k.coerceIn(0f, 1f)
            fun c(s: Int): Int { val x = (a shr s) and 255; val y = (b shr s) and 255; return (x + (y - x) * q + 0.5f).toInt() shl s }
            return c(16) or c(8) or c(0)
        }

        private val SCURO = floatArrayOf(0.24f, 0.20f, 0.36f); private val AGG = floatArrayOf(0.02f, 0.015f, 0.07f); private val LUCE = floatArrayOf(1f, 0.97f, 0.82f)

        /** Sette toni di un colore, dall'ombra violacea alla luce calda (come `ramp` del motore dell'intro); l'ottavo è la linea interna. */
        fun toni(rgb: Int, out: IntArray, da: Int) {
            // sui colori scuri (capelli neri, scarpini) la luce è più debole, altrimenti diventano grigi
            val forza = 0.62f * (0.30f + 0.70f * max((rgb shr 16) and 255, max((rgb shr 8) and 255, rgb and 255)) / 255f)
            for (i in 0 until 8) {
                val k = if (i == 7) 1f / 6f else i / 6f
                var r = 0xFF
                for (c in 0 until 3) {
                    val x = ((rgb shr (16 - 8 * c)) and 255) / 255f
                    var y = if (k < 0.6f) { val q = k / 0.6f; (x * SCURO[c] + AGG[c]) * (1 - q) + x * q } else { val q = (k - 0.6f) / 0.4f; x + (LUCE[c] - x) * forza * q }
                    if (i == 7) y *= 0.6f
                    r = (r shl 8) or (min(1f, max(0f, y)) * 255f + 0.5f).toInt()
                }
                out[da + i] = r
            }
        }

        /** Punto dentro un poligono dato come coppie u, v. */
        private fun dentro(p: FloatArray, x: Float, y: Float): Boolean {
            var d = false; var j = p.size - 2; var i = 0
            while (i < p.size) {
                if ((p[i + 1] > y) != (p[j + 1] > y) && x < (p[j] - p[i]) * (y - p[i + 1]) / (p[j + 1] - p[i + 1]) + p[i]) d = !d
                j = i; i += 2
            }
            return d
        }

        /** Colora la figura: un colore ARGB per punto, 0 = trasparente. */
        fun colora(f: Figura, vest: Vestito): IntArray {
            val out = IntArray(f.w * f.h)
            for (i in out.indices) {
                val p = f.p[i].toInt() and 255
                if (p < 8) continue
                out[i] = if (p shr 3 == BUSTO) {
                    val u = f.u[i].toInt()
                    vest.stoffa[vest.maglia[(if (u and 64 != 0) LATO * LATO else 0) + (f.v[i].toInt() and 63) * LATO + (u and 63)] * 8 + (p and 7)]
                } else vest.colori[p]
            }
            return out
        }

        /** Metà grandezza (media di 4 punti), per i giocatori lontani: niente puntini che tremolano. */
        fun meta(c: IntArray, w: Int, h: Int): IntArray {
            val w2 = (w + 1) / 2; val h2 = (h + 1) / 2
            return IntArray(w2 * h2) { k ->
                var a = 0; var r = 0; var g = 0; var b = 0
                for (dy in 0..1) for (dx in 0..1) {
                    val x = k % w2 * 2 + dx; val y = k / w2 * 2 + dy
                    if (x < w && y < h) { val q = c[y * w + x]; if (q != 0) { a++; r += (q shr 16) and 255; g += (q shr 8) and 255; b += q and 255 } }
                }
                if (a == 0) 0 else ((a * 255 / 4) shl 24) or ((r / a) shl 16) or ((g / a) shl 8) or (b / a)
            }
        }

        // ---- Quale movimento ----
        /** Movimento e punto del ciclo (0..1); [salto] metri da terra; [giro] radianti in più; [viso] = si gira verso la telecamera. */
        data class Mossa(val nome: String, val k: Float, val salto: Float = 0f, val giro: Float = 0f, val viso: Boolean = false)

        private fun parte(x: Float) = x - kotlin.math.floor(x)

        /**
         * Movimento da mostrare. [vel] m/s, [ciclo] = punto del passo (0..1), [tempo] secondi di vita, [id] del giocatore,
         * [pronto] = portiere o difensore in attesa. null = lo disegna ancora la figura vecchia (feriti, medici).
         */
        fun mossa(pose: Esultanza.Pose, vel: Float, ciclo: Float, tempo: Float, id: Long, pronto: Boolean, braccia: Boolean = false): Mossa? {
            val c = parte(ciclo); val pari = id % 2 == 0L; val sfasa = (id % 7) * 0.143f; val t = pose.t; val alza = pose.dy * 1.83f
            fun passo() = if (vel < 2.4f) Mossa("cammina", c) else Mossa("corre", c)
            fun inFesta() = Mossa("su", parte(tempo * 1.2f + sfasa), alza, viso = true)
            return when (pose.gesto) {
                Esultanza.Gesto.NESSUNO -> when {
                    // Gol subito: ognuno a modo suo (le figure retroHD hanno meno gesti di 83Kfake)
                    pose.reazione != null -> if (vel > 0.8f) passo() else when (pose.reazione) {
                        ReazioneGol.Modo.CAPELLI, ReazioneGol.Modo.PIEGATO -> Mossa("deluso1", parte(tempo * 0.3f + sfasa))
                        ReazioneGol.Modo.FIANCHI, ReazioneGol.Modo.CONSOLA -> Mossa("deluso2", parte(tempo * 0.3f + sfasa))
                        ReazioneGol.Modo.GINOCCHIA, ReazioneGol.Modo.SEDUTO -> Mossa("ginocchia", 0.05f)
                        ReazioneGol.Modo.RABBIA, ReazioneGol.Modo.PROTESTA -> Mossa("urlo", parte(tempo * 1.4f + sfasa))
                        ReazioneGol.Modo.APPLAUSO, ReazioneGol.Modo.INCITA, ReazioneGol.Modo.INDICA -> Mossa("su", parte(tempo * 0.9f + sfasa))
                    }
                    pose == Esultanza.DELUSO -> if (vel > 0.8f) passo() else Mossa(if (pari) "deluso1" else "deluso2", parte(tempo * 0.3f + sfasa))
                    braccia || (pose.dy > 0.02f && pose.rot == 0f) -> inFesta()
                    pose != Esultanza.Pose.FERMA -> null
                    vel < (if (pronto) 0.9f else 0.35f) -> if (pronto) Mossa("pronto", parte(tempo * 0.8f + sfasa)) else Mossa("fermo", parte(tempo * 0.3f + sfasa))
                    else -> passo()
                }
                Esultanza.Gesto.BRACCIA -> if (vel > 1.5f) Mossa(if (pose.aereo) "aereo" else if (pari) "corre_su" else "corre_pugno", c) else if (pose.aereo) Mossa("aereo", c) else inFesta()
                Esultanza.Gesto.SALTO -> Mossa("salto", parte(2.6f * t), alza, viso = true)
                Esultanza.Gesto.CAPRIOLA -> Mossa("capriola", (pose.rot / 360f).coerceIn(0f, 0.999f), alza * 0.6f)
                Esultanza.Gesto.GIRO -> Mossa("su", parte(t * 1.2f), 0f, giro = (2 * Math.PI * parte(t)).toFloat())
                Esultanza.Gesto.GINOCCHIA -> Mossa("ginocchia", parte(t * 1.3f), viso = vel < 1f)
                Esultanza.Gesto.SDRAIATO -> if (t < 0.35f) inFesta() else Mossa("disteso", parte(t * 0.9f))
                Esultanza.Gesto.PESCE -> Mossa("disteso", parte(t * 1.8f), alza)
                Esultanza.Gesto.TREMA -> Mossa("urlo", parte(t * 2f), viso = true)
                Esultanza.Gesto.DONDOLA -> Mossa("culla", parte(t * 0.9f), viso = true)
                Esultanza.Gesto.ROBOT -> Mossa("robot", ((t * 3f).toInt() % 4 + 0.1f) / 4f, viso = true)
                Esultanza.Gesto.GALLINA -> Mossa("gallina", parte(t * 1.5f + sfasa), viso = true)
            }
        }

        /** Punto del calcio (0..1, la palla parte a 0,6): rilevato dal campo ([forzato] = false) si vede solo dal tocco in poi; nella scena del tiro il tocco è a 0,43. */
        fun puntoCalcio(t: Float, forzato: Boolean): Float = when {
            !forzato -> 0.58f + 0.42f * t
            t < 0.43f -> t / 0.43f * 0.6f
            else -> 0.6f + (t - 0.43f) / 0.57f * 0.4f
        }

        /** Tiro o passaggio al punto [t] del gesto: pochi fotogrammi prima del tocco, tanti dopo (come `tempo` in strumenti/giocatori_hd/pose.py). */
        fun calcio(tiro: Boolean, t: Float): Mossa {
            val n = if (tiro) 14 else 10; val prima = if (tiro) 5 else 3
            val f = if (t < 0.6f) (t / 0.6f * prima).toInt().coerceIn(0, prima - 1) else prima + ((t - 0.6f) / 0.4f * (n - prima)).toInt().coerceIn(0, n - 1 - prima)
            return Mossa(if (tiro) "tiro" else "passa", (f + 0.5f) / n)
        }

        /** Taglio delle figure dal taglio della scheda del giocatore ([AvatarGen]); senza scheda, uno a caso ma sempre uguale. */
        fun taglio(scheda: Int?, id: Long): Int = if (scheda == null) (abs(id * 7) % 5).toInt() else TAGLI.getOrElse(scheda) { 1 }
        /** Un valore per ogni voce "Taglio" della scheda, nello stesso ordine. */
        private val TAGLI = intArrayOf(1, 4, 0, 0, 1, 4, 3, 2, 3, 1, 1, 1, 3, 0, 2, 1, 1, 2, 2, 3, 1, 1, 0, 0, 2, 3, 1, 2, 3, 2, 4)
    }
}
