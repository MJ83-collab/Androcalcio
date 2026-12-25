package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Effetti speciali della partita 3D (Marco, 24/12): palla di fuoco e altri quaranta, più le stranezze della Modalità Testoni.
 * SOLO da vedere: guardano la partita e non la cambiano mai. Un solo motore di particelle per i due stili: 83Kfake le disegna
 * nella scena 3D (assets/k83/partita.js), retroHD sul campo a pixel (ui/components/EffettiVista).
 * Metri: x 0..105, y 0..68 (cresce allontanandosi da chi guarda), z da terra. Tempi in secondi.
 */
object EffettiSpeciali {
    /** Tutti gli effetti, con la frase della Guida. [assurdo] = solo in Modalità Testoni. */
    enum class Fx(val nome: String, val quando: String, val assurdo: Boolean = false) {
        // scie della palla
        FUOCO("Palla di fuoco", "tiro da almeno 20 metri"), GHIACCIO("Cometa di ghiaccio", "tiro da lontano con la neve"),
        FULMINE("Fulmine", "tiro violentissimo da vicino"), ARCOBALENO("Arcobaleno", "tiro a giro"), FANTASMA("Palla fantasma", "pallonetto e cucchiaio"),
        TORNADO("Tornado", "gol olimpico dalla bandierina"), STELLE("Scia di stelle", "rovesciata e sforbiciata"), TRICOLORE("Scia tricolore", "punizione diretta"),
        SPRUZZI_PALLA("Palla bagnata", "passaggio forte con la pioggia"), NEVE_PALLA("Palla di neve", "palla che corre sulla neve"),
        FOGLIE("Foglie al vento", "quando il vento è forte"), SCIA_LANCIO("Scia da aereo", "lancio lungo e alto"),
        // piedi e contrasti
        BOTTO("Botto", "ogni tiro in porta"), ZOLLE("Zolle in aria", "scivolata"), SCHIZZI("Ventaglio d'acqua", "scivolata sotto la pioggia"),
        SCINTILLE("Scintille", "contrasto e spallata"), STELLINE("Stelline in testa", "duello aereo"), UCCELLINI("Uccellini", "giocatore a terra"),
        POLVERE("Polvere di corsa", "scatto a tutta velocità"), VELOCITA("Linee di velocità", "scatto con la palla al piede"), FRENATA("Frenata", "inchiodata improvvisa"),
        MAGIA("Polvere di fata", "doppio passo e veronica"), TACCO("Tacco magico", "colpo di tacco"),
        // portieri
        GUANTI("Guantoni d'oro", "parata trattenuta"), MURO("Muro di luce", "respinta di pugno"), CALAMITA("Guanti calamita", "presa sicura"),
        RESPINTA("Scintille di guanto", "tiro deviato"), SOFFIO("Fuori di un soffio", "tiro fuori di poco"),
        // gol
        RETE("Rete elettrica", "palla in rete"), CORIANDOLI("Coriandoli dai pali", "gol"), FUOCHI("Fuochi d'artificio", "gol"), FUMOGENI("Fumo dalle bandierine", "gol della squadra di casa"),
        CUORI("Cuori", "esultanza"), ORME("Orme d'oro", "corsa di chi ha segnato"), TERREMOTO("Terremoto", "scivolata in ginocchio"), MONETE("Pioggia di monete", "gol su rigore"),
        CAPPELLI("Cappelli in aria", "tripletta"),
        // arbitro e soste
        FISCHIO("Fischio sonoro", "fischio dell'arbitro"), CARTELLINO("Cartellino lucente", "giallo e rosso"), PIXEL_VAR("Pixel del VAR", "revisione al monitor"), CURE("Croci verdi", "cure dei medici"),
        // Modalità Testoni
        ONOMATOPEE("SBAM! BOING!", "tiri, contrasti e cadute", true), FUMO_ORECCHIE("Fumo dalle orecchie", "chi protesta o sbaglia il tiro", true), PALLONCINO("Testa a palloncino", "chi subisce un fallo", true),
        PALLA_PAZZA("Palla pazza", "ogni tanto diventa anguria, gallina, pizza o gigante", true), GIGANTI("Giganti e nanetti", "ogni tanto uno cresce o si rimpicciolisce", true),
        INVASIONE("Invasione", "mucche, galline e dinosauri a bordo campo", true), UFO("Disco volante", "gioco fermo", true), PIOGGIA_PAZZA("Pioggia di cibo", "gol", true),
        PIUME("Piume", "chi viene steso", true), RAZZO("Palla a razzo", "ogni tiro", true), ARBITRO_MINI("Arbitro tascabile", "sempre", true)
    }
    val NORMALI = Fx.values().filter { !it.assurdo }

    // Forme delle particelle; da [SIMBOLO] in su è un simbolo di [SIMBOLI]
    const val LUCE = 0; const val FUMO = 1; const val QUADRO = 2; const val ANELLO_TERRA = 3; const val ANELLO = 4; const val LINEA = 5; const val SIMBOLO = 10
    val SIMBOLI = listOf("⭐", "💫", "🐦", "❤️", "🪙", "🎩", "🎵", "➕", "🍂", "❄️", "✨", "🧲", "😱", "👻",
        "🍕", "🍝", "🍉", "🐔", "🐄", "🦖", "🛸", "🚀", "🍍", "🧀", "SBAM!", "BOING!", "PAM!", "OLÉ!", "UFFA!", "PATAPUM!", "FIUUU!", "🪶", "🦆", "🍩")
    fun simbolo(s: String) = SIMBOLO + SIMBOLI.indexOf(s)

    class Particella(var x: Float, var y: Float, var z: Float, var vx: Float, var vy: Float, var vz: Float, val vita: Float, val dim: Float, val cresce: Float,
                     val colore: Int, val fine: Int, val forma: Int, val peso: Float = 0f, val freno: Float = 0f, val alfa: Float = 1f, val fx: Fx) {
        var eta = 0f
        val k get() = (eta / vita).coerceIn(0f, 1f)
        val misura get() = (dim + cresce * eta).coerceAtLeast(0.01f)
        /** Trasparenza: compare in un attimo e sfuma alla fine. */
        val a get() = alfa * (if (k < 0.08f) k / 0.08f else if (forma >= SIMBOLO) (if (k < 0.75f) 1f else (1f - k) / 0.25f) else 1f - k)
        val tinta: Int get() = (canale(16) shl 16) or (canale(8) shl 8) or canale(0)
        private fun canale(s: Int): Int { val a = (colore shr s) and 255; val b = (fine shr s) and 255; return (a + (b - a) * k).toInt() }
    }

    /** Un uomo in campo (metri). [g] gesto in corso, [t] suo avanzamento. */
    class Uomo(val id: Long, val x: Float, val y: Float, val casa: Boolean, val portiere: Boolean, val g: Animazioni.Gesto, val aTerra: Boolean = false)

    /** Quello che gli effetti guardano a ogni fotogramma. */
    class Scena(val dt: Float, val bx: Float, val by: Float, val bz: Float, val uomini: List<Uomo>, val tiro: ScenaTiro.Tiro? = null, val fermo: String? = null,
                val gesto: Arbitri.Gesto = Arbitri.Gesto.NESSUNO, val arbitro: Pair<Float, Float> = 52f to 34f, val festa: Festa? = null,
                val pioggia: Boolean = false, val neve: Boolean = false, val vento: Vento.Stato = Vento.CALMO, val piazzato: Boolean = false, val inMano: Boolean = false,
                val cure: Pair<Float, Float>? = null, val casa: Pair<Int, Int> = 0xC4182C to 0xFFFFFF, val assurda: Boolean = false, val livello: Int = 2)
    /** Esultanza: dove e chi, da quanti secondi, [casa] ha segnato, [inGinocchio] scivola, [gol] segnati da lui in partita, [rigore]. */
    class Festa(val x: Float, val y: Float, val t: Float, val casa: Boolean, val inGinocchio: Boolean = false, val gol: Int = 1, val rigore: Boolean = false)

    class Memoria(seme: Int = Random.nextInt()) {
        val vive = ArrayList<Particella>()
        internal val r = Random(seme)
        internal var bx = Float.NaN; internal var by = 0f; internal var bz = 0f; internal var vPalla = 0f
        internal val gesti = HashMap<Long, Animazioni.Gesto>(); internal val pos = HashMap<Long, FloatArray>()   // x, y, velocità, velocità lenta
        internal var tiro: String? = null; internal var arrivato = false; var scia: Fx? = null; internal set
        internal var gestoArb = Arbitri.Gesto.NESSUNO; internal var fermo: String? = null; internal var festaT = -1f
        internal val resto = HashMap<Fx, Float>(); internal var ora = 0f; internal val ultimo = HashMap<Fx, Float>()
        /** Effetti visti finora (per le prove). */
        val visti = HashSet<Fx>()
        // ---- Modalità Testoni: stato delle stranezze
        /** Simbolo al posto della palla (-1 = palla vera) e sua grandezza. */
        var palla = -1; internal set
        var pallaGrande = 1f; internal set
        internal var pallaFino = 0f; internal var prossimaPalla = 6f
        /** id -> grandezza del corpo; id -> grandezza in più della testa. */
        val corpi = HashMap<Long, Float>(); val teste = HashMap<Long, Float>()
        internal var gigante = 0L; internal var giganteMeta = 1f; internal var giganteFino = 0f; internal var prossimoGigante = 10f
        internal val gonfie = HashMap<Long, Float>()
        internal var nx = -99f; internal var ny = 0f; internal var nz = 0f
        internal var ospite = -1; internal var ospiteX = 0f; internal var ospiteV = 0f; internal var ospiteY = 0f; internal var prossimoOspite = 14f
        internal var ufoT = -1f
        /** Verso della palla (per le linee di velocità). */
        var versoX = 1f; internal set
        var versoY = 0f; internal set
        fun azzera() { vive.clear(); pos.clear(); gesti.clear(); bx = Float.NaN; tiro = null; scia = null; festaT = -1f; corpi.clear(); teste.clear(); gonfie.clear(); palla = -1; pallaGrande = 1f; ufoT = -1f; ospite = -1 }
    }

    private const val PI2 = 2f * PI.toFloat()
    private val TETTO = intArrayOf(70, 150, 240)
    private val IRIDE = intArrayOf(0xFF3B30, 0xFF9500, 0xFFE620, 0x34C759, 0x2AA8FF, 0x5856D6, 0xAF52DE)
    private val FESTA = intArrayOf(0xFF3B30, 0xFFE620, 0x34C759, 0x2AA8FF, 0xFF5FC8, 0xFFFFFF)

    /** Quale scia prende un tiro (null = nessuna): conta com'è il tiro, non chi vince. */
    fun sciaDi(t: ScenaTiro.Tiro, neve: Boolean, piazzato: Boolean, assurda: Boolean = false): Fx? {
        val metri = hypot((t.aX - t.daX) * Falso3D.LUNGHEZZA, (t.aY - t.daY) * Falso3D.LARGHEZZA)
        val v = metri / t.volo.coerceAtLeast(0.05f)
        return when {
            t.tipo == TipoGol.Tipo.ROVESCIATA || t.tipo == TipoGol.Tipo.SFORBICIATA -> Fx.STELLE
            t.tipo == TipoGol.Tipo.OLIMPICO -> Fx.TORNADO
            t.tipo == TipoGol.Tipo.PALLONETTO || t.tipo == TipoGol.Tipo.DA_CENTROCAMPO || t.tipo == TipoGol.Tipo.CUCCHIAIO -> Fx.FANTASMA
            t.tipo == TipoGol.Tipo.A_GIRO -> Fx.ARCOBALENO
            neve && metri > 16f -> Fx.GHIACCIO
            piazzato && metri > 15f -> Fx.TRICOLORE
            metri >= 20f -> Fx.FUOCO
            assurda -> Fx.RAZZO
            v >= 26f -> Fx.FULMINE
            else -> null
        }
    }

    private fun nastro(m: Memoria, s: Scena, bz: Float, f: (Float, Float, Float, Float) -> Unit) {
        val l = kotlin.math.sqrt((s.bx - m.nx) * (s.bx - m.nx) + (s.by - m.ny) * (s.by - m.ny) + (bz - m.nz) * (bz - m.nz))
        if (l < 3f) f((s.bx + m.nx) / 2f, (s.by + m.ny) / 2f, (bz + m.nz) / 2f, l * 0.95f)
        m.nx = s.bx; m.ny = s.by; m.nz = bz
    }

    /** Un fotogramma: fa nascere, muove e toglie le particelle. */
    fun passo(m: Memoria, s: Scena) {
        val dt = s.dt.coerceIn(0f, 0.05f); if (dt <= 0f) return
        m.ora += dt; val r = m.r; val tetto = TETTO[s.livello.coerceIn(0, 2)]
        fun caso(a: Float) = (r.nextFloat() - 0.5f) * 2f * a
        fun nasce(fx: Fx, x: Float, y: Float, z: Float, vx: Float, vy: Float, vz: Float, vita: Float, dim: Float, cresce: Float, c: Int, f: Int, forma: Int, peso: Float = 0f, freno: Float = 0f, alfa: Float = 1f) {
            if (m.vive.size < tetto) { m.vive += Particella(x, y, z, vx, vy, vz, vita * (0.8f + 0.4f * r.nextFloat()), dim, cresce, c, f, forma, peso, freno, alfa, fx); m.visti += fx }
        }
        /** Quante ne nascono in questo fotogramma a [n] al secondo: uguale a 60 e a 120 Hz. */
        fun quante(fx: Fx, n: Float): Int { val q = (m.resto[fx] ?: 0f) + n * dt * (if (s.livello == 0) 0.4f else 1f); val i = q.toInt(); m.resto[fx] = q - i; return i }
        fun ogni(fx: Fx, sec: Float): Boolean = (m.ora - (m.ultimo[fx] ?: -99f) >= sec).also { if (it) m.ultimo[fx] = m.ora }
        fun simb(fx: Fx, t: String, x: Float, y: Float, z: Float, dim: Float, vita: Float, vx: Float = 0f, vy: Float = 0f, vz: Float = 0f, peso: Float = 0f, cresce: Float = 0f) = nasce(fx, x, y, z, vx, vy, vz, vita, dim, cresce, 0xFFFFFF, 0xFFFFFF, simbolo(t), peso)
        fun raggi(fx: Fx, n: Int, x: Float, y: Float, z: Float, v: Float, vita: Float, dim: Float, c: Int, f: Int, forma: Int = LUCE, peso: Float = 6f) = repeat(n) { val a = r.nextFloat() * PI2; val su = r.nextFloat(); nasce(fx, x, y, z, cos(a) * v * (0.4f + 0.6f * r.nextFloat()), sin(a) * v * (0.4f + 0.6f * r.nextFloat()), v * su, vita, dim, 0f, c, f, forma, peso) }
        fun anello(fx: Fx, x: Float, y: Float, z: Float, da: Float, v: Float, vita: Float, c: Int, terra: Boolean = false, alfa: Float = 0.9f) = nasce(fx, x, y, z, 0f, 0f, 0f, vita, da, v, c, c, if (terra) ANELLO_TERRA else ANELLO, alfa = alfa)

        // ---- velocità della palla e dei giocatori
        val bz = s.bz + 0.11f
        val primo = m.bx.isNaN(); val salto = !primo && hypot(s.bx - m.bx, s.by - m.by) > 5f
        val px = if (primo || salto) s.bx else m.bx; val py = if (primo || salto) s.by else m.by; val pz = if (primo || salto) bz else m.bz
        val v = hypot(s.bx - px, s.by - py) / dt; m.vPalla += (v - m.vPalla) * (1f - Math.pow(0.7, dt * 60.0).toFloat())
        if (v > 0.5f && !primo && !salto) { m.versoX = (s.bx - px) / (v * dt); m.versoY = (s.by - py) / (v * dt) }
        /** Lungo il pezzo di strada fatto dalla palla: scia continua anche quando corre. */
        fun lungo(n: Int, f: (Float, Float, Float) -> Unit) = repeat(n) { val q = r.nextFloat(); f(px + (s.bx - px) * q, py + (s.by - py) * q, pz + (bz - pz) * q) }

        // ---- tiri
        val t = s.tiro
        if (t != null && t.t >= 0f) {
            val chiave = "${t.tiratoreId}/${t.daX}/${t.daY}/${t.aY}"
            if (m.tiro != chiave) {
                m.tiro = chiave; m.arrivato = false; m.scia = sciaDi(t, s.neve, s.piazzato, s.assurda)
                val x = t.daX * Falso3D.LUNGHEZZA; val y = t.daY * Falso3D.LARGHEZZA
                anello(Fx.BOTTO, x, y, 0.05f, 0.25f, 4f, 0.32f, 0xFFF3C0, terra = true); raggi(Fx.BOTTO, 8, x, y, bz, 5f, 0.35f, 0.10f, 0xFFF6D0, 0xFFA020)
                if (t.tipo == TipoGol.Tipo.TACCO) { raggi(Fx.TACCO, 8, x, y, 0.4f, 2.5f, 0.8f, 0.22f, 0xC060FF, 0x4020A0, FUMO, 0f); simb(Fx.TACCO, "✨", x, y, 1.2f, 0.7f, 0.9f, vz = 0.8f) }
                if (s.assurda) simb(Fx.ONOMATOPEE, if (r.nextBoolean()) "SBAM!" else "PATAPUM!", x, y, 2.6f, 1.5f, 1.0f, vz = 0.6f, cresce = 0.8f)
            }
            if (t.t < t.volo) when (m.scia) {
                Fx.FUOCO, Fx.RAZZO -> { val fx = m.scia!!
                    lungo(quante(fx, 130f)) { x, y, z -> nasce(fx, x + caso(0.08f), y + caso(0.08f), z + caso(0.08f), caso(0.7f), caso(0.7f), 0.8f + r.nextFloat(), 0.34f, 0.42f, -0.5f, 0xFFE070, 0xE02800, LUCE) }
                    lungo(quante(Fx.BOTTO, 30f)) { x, y, z -> nasce(fx, x, y, z, caso(0.4f), caso(0.4f), 0.9f, 0.9f, 0.25f, 0.9f, 0x55504C, 0x1C1C1C, FUMO, alfa = 0.45f) }
                    if (fx == Fx.RAZZO && ogni(Fx.RAZZO, 0.10f)) simb(fx, "🚀", s.bx, s.by, bz + 0.1f, 0.6f, 0.12f) }
                Fx.GHIACCIO -> { lungo(quante(Fx.GHIACCIO, 90f)) { x, y, z -> nasce(Fx.GHIACCIO, x, y, z, caso(0.5f), caso(0.5f), caso(0.4f), 0.6f, 0.34f, -0.3f, 0xD8F6FF, 0x2070E0, LUCE) }; if (ogni(Fx.GHIACCIO, 0.05f)) simb(Fx.GHIACCIO, "❄️", s.bx, s.by, bz, 0.35f, 0.9f, caso(0.6f), caso(0.6f), 0.4f, 1.5f) }
                Fx.FULMINE -> lungo(quante(Fx.FULMINE, 120f)) { x, y, z -> nasce(Fx.FULMINE, x + caso(0.28f), y + caso(0.28f), z + caso(0.28f), 0f, 0f, 0f, 0.16f, 0.16f, 0f, 0xFFFFE0, 0x60A0FF, LUCE) }
                // nastri continui: un tratto ogni sessantesimo di secondo, lungo quanto la strada fatta dalla palla
                Fx.ARCOBALENO -> if (ogni(Fx.ARCOBALENO, 0.0155f)) nastro(m, s, bz) { x, y, z, l -> for (i in 0..6) nasce(Fx.ARCOBALENO, x, y, z + (3 - i) * 0.075f, 0f, 0f, 0f, 0.5f, l, 0f, IRIDE[i], IRIDE[i], LINEA) }
                Fx.FANTASMA -> { if (ogni(Fx.FANTASMA, 0.08f)) nasce(Fx.FANTASMA, s.bx, s.by, bz, 0f, 0f, 0.1f, 0.9f, 0.26f, 0.15f, 0xE8F0FF, 0x90A0D0, FUMO, alfa = 0.7f); if (t.t < 0.05f && ogni(Fx.SOFFIO, 1f)) simb(Fx.FANTASMA, "👻", s.bx, s.by, bz + 0.6f, 0.8f, 1.3f, vz = 0.7f) }
                Fx.TORNADO -> repeat(quante(Fx.TORNADO, 110f)) { val a = r.nextFloat() * PI2; val g = 0.3f + 0.5f * r.nextFloat(); nasce(Fx.TORNADO, s.bx + cos(a) * g, s.by + sin(a) * g * 0.4f, bz + sin(a) * g, -sin(a) * 3f, 0f, cos(a) * 3f, 0.5f, 0.18f, 0.2f, 0xD8E8F0, 0x8098A8, FUMO, alfa = 0.6f) }
                Fx.STELLE -> { lungo(quante(Fx.STELLE, 50f)) { x, y, z -> nasce(Fx.STELLE, x, y, z, caso(0.5f), caso(0.5f), caso(0.5f), 0.7f, 0.16f, 0f, 0xFFF4B0, 0xFFB020, LUCE) }; if (ogni(Fx.STELLE, 0.06f)) simb(Fx.STELLE, "⭐", s.bx, s.by, bz, 0.36f, 0.9f, caso(0.8f), caso(0.8f), 0.6f, 2.5f) }
                Fx.TRICOLORE -> if (ogni(Fx.TRICOLORE, 0.0155f)) nastro(m, s, bz) { x, y, z, l -> for (i in 0..5) { val c = intArrayOf(0x20B850, 0xFFFFFF, 0xF02030)[i / 2]; nasce(Fx.TRICOLORE, x, y, z + (2.5f - i) * 0.075f, 0f, 0f, 0f, 0.65f, l, 0f, c, c, LINEA) } }
                else -> {}
            } else if (!m.arrivato) {
                m.arrivato = true; val x = s.bx; val y = s.by
                when (t.esito) {
                    ScenaTiro.Esito.GOL -> { raggi(Fx.RETE, 26, x, y, bz, 3.5f, 0.6f, 0.13f, 0xD0F4FF, 0x3060FF, LUCE, 1f)
                        for (palo in listOf(-1f, 1f)) repeat(18) { nasce(Fx.CORIANDOLI, if (t.casa) 104.5f else 0.5f, 34f + palo * 3.7f, 2.4f, caso(2.5f), caso(1.6f), 4f + 4f * r.nextFloat(), 2.4f, 0.13f, 0f, FESTA[r.nextInt(6)], FESTA[r.nextInt(6)], QUADRO, 3.2f, 0.9f) }
                        if (s.assurda) repeat(14) { simb(Fx.PIOGGIA_PAZZA, listOf("🍕", "🍝", "🧀", "🍩", "🍍").random(r), x + caso(9f), y + caso(6f), 8f + 5f * r.nextFloat(), 0.8f, 2.6f, caso(0.5f), caso(0.5f), 0f, 3.5f) } }
                    ScenaTiro.Esito.PARATA -> if (t.tiratoreId != 0L) when {
                        Portieri.trattiene(t) && Portieri.mossa(t) == Portieri.Mossa.PRESA -> { for (i in 0..2) anello(Fx.CALAMITA, x, y, bz, 1.5f - 0.3f * i, -2.4f, 0.5f, 0x60C0FF); simb(Fx.CALAMITA, "🧲", x, y, bz + 1.0f, 0.7f, 1.0f, vz = 0.3f) }
                        Portieri.trattiene(t) -> { raggi(Fx.GUANTI, 18, x, y, bz, 3f, 0.7f, 0.18f, 0xFFF0A0, 0xFFB000, LUCE, 1.5f); anello(Fx.GUANTI, x, y, bz, 0.3f, 4f, 0.4f, 0xFFD840) }
                        Portieri.mossa(t) == Portieri.Mossa.PUGNI -> for (i in 0..2) anello(Fx.MURO, x, y, bz, 0.3f + 0.5f * i, 5f, 0.5f, 0x80E0FF)
                        else -> { raggi(Fx.RESPINTA, 16, x, y, bz, 5f, 0.45f, 0.11f, 0xFFFFFF, 0x40D0FF); if (s.assurda) simb(Fx.ONOMATOPEE, "BOING!", x, y, 2.4f, 1.4f, 1f, vz = 0.5f, cresce = 0.7f) }
                    }
                    ScenaTiro.Esito.FUORI -> { if (abs(t.aY - 0.5f) * Falso3D.LARGHEZZA < 5.6f) { repeat(12) { nasce(Fx.SOFFIO, x, y + caso(0.4f), bz + caso(0.4f), (if (t.casa) 1f else -1f) * (3f + 4f * r.nextFloat()), caso(0.6f), caso(0.3f), 0.5f, 0.25f, 0.6f, 0xFFFFFF, 0xB0C8E0, FUMO, alfa = 0.5f) }; simb(Fx.SOFFIO, "😱", x, y, bz + 1.4f, 0.9f, 1.2f, vz = 0.4f); if (s.assurda) simb(Fx.ONOMATOPEE, "FIUUU!", x, y, 3.2f, 1.3f, 1.2f, vz = 0.4f) }
                        if (s.assurda) m.gonfie[-t.tiratoreId] = 2.2f }
                }
            }
        } else if (t == null) { m.tiro = null; m.scia = null }

        // ---- palla in gioco
        val inTiro = t != null && t.t >= 0f && t.t < t.volo
        if (!inTiro && !s.inMano && s.fermo == null) {
            if (s.pioggia && s.bz < 0.25f && m.vPalla > 9f) lungo(quante(Fx.SPRUZZI_PALLA, 45f)) { x, y, _ -> nasce(Fx.SPRUZZI_PALLA, x, y, 0.08f, caso(1f), caso(1f), 1.6f + r.nextFloat(), 0.4f, 0.07f, 0f, 0xE8F6FF, 0x90C0E0, LUCE, 7f, alfa = 0.7f) }
            if (s.neve && s.bz < 0.25f && m.vPalla > 4f) lungo(quante(Fx.NEVE_PALLA, 40f)) { x, y, _ -> nasce(Fx.NEVE_PALLA, x, y, 0.08f, caso(0.8f), caso(0.8f), 1f + r.nextFloat(), 0.6f, 0.13f, 0.1f, 0xFFFFFF, 0xD8E4F0, FUMO, 4f, alfa = 0.9f) }
            if (s.bz > 2.4f && m.vPalla > 12f) lungo(quante(Fx.SCIA_LANCIO, 34f)) { x, y, z -> nasce(Fx.SCIA_LANCIO, x, y, z, 0f, 0f, 0f, 1.0f, 0.13f, 0.18f, 0xFFFFFF, 0xC8D8E8, FUMO, alfa = 0.4f) }
        }
        if (s.vento.forza >= 2 && s.livello > 0) repeat(quante(Fx.FOGLIE, 5f)) { val l = hypot(s.vento.lungo, s.vento.largo).coerceAtLeast(0.01f)
            simb(Fx.FOGLIE, "🍂", s.bx - s.vento.lungo / l * 12f + caso(9f), s.by - s.vento.largo / l * 9f + caso(7f), 0.4f + 2.5f * r.nextFloat(), 0.32f, 2.6f, s.vento.lungo / l * 6f, s.vento.largo / l * 6f, caso(0.6f)) }

        // ---- giocatori: gesti appena cominciati, scatti, frenate
        for (u in s.uomini) {
            val p = m.pos.getOrPut(u.id) { floatArrayOf(u.x, u.y, 0f, 0f) }
            val passo = hypot(u.x - p[0], u.y - p[1]); val vu = if (passo > 2f) 0f else passo / dt
            p[2] += (vu - p[2]) * (1f - Math.pow(0.78, dt * 60.0).toFloat()); p[3] += (p[2] - p[3]) * (1f - Math.pow(0.95, dt * 60.0).toFloat())
            val dx = if (passo > 0.001f && passo < 2f) (u.x - p[0]) / passo else 0f; val dy = if (passo > 0.001f && passo < 2f) (u.y - p[1]) / passo else 0f
            p[0] = u.x; p[1] = u.y
            val prima = m.gesti.put(u.id, u.g); val vicinoPalla = hypot(u.x - s.bx, u.y - s.by) < 25f
            if (!vicinoPalla) continue
            if (u.g != prima) when (u.g) {
                Animazioni.Gesto.SCIVOLATA -> if (s.pioggia) repeat(22) { nasce(Fx.SCHIZZI, u.x, u.y, 0.1f, dx * 3f + caso(2.5f), dy * 3f + caso(2.5f), 2f + 2.5f * r.nextFloat(), 0.7f, 0.11f, 0f, 0xE8F6FF, 0x80B8E0, LUCE, 8f, alfa = 0.8f) }
                    else repeat(16) { nasce(Fx.ZOLLE, u.x, u.y, 0.1f, dx * 2.5f + caso(2f), dy * 2.5f + caso(2f), 1.5f + 2.5f * r.nextFloat(), 0.8f, 0.10f, 0f, if (it % 3 == 0) 0x6B4A28 else 0x3C7A2A, 0x3A2A18, QUADRO, 8f) }
                Animazioni.Gesto.CONTRASTO, Animazioni.Gesto.SPALLATA -> { raggi(Fx.SCINTILLE, 12, u.x + dx * 0.5f, u.y + dy * 0.5f, if (u.g == Animazioni.Gesto.SPALLATA) 1.3f else 0.4f, 4f, 0.4f, 0.10f, 0xFFF8D0, 0xFF9020); if (s.assurda && ogni(Fx.ONOMATOPEE, 0.8f)) simb(Fx.ONOMATOPEE, "PAM!", u.x, u.y, 2.5f, 1.3f, 0.9f, vz = 0.5f, cresce = 0.6f) }
                Animazioni.Gesto.TESTA -> for (i in 0 until 4) { val a = i * PI2 / 4; simb(Fx.STELLINE, "💫", u.x + 0.5f * cos(a), u.y + 0.3f * sin(a), 2.4f, 0.34f, 1.0f, -sin(a) * 0.9f, cos(a) * 0.5f) }
                Animazioni.Gesto.DOPPIO_PASSO, Animazioni.Gesto.VERONICA -> { for (i in 0 until 10) nasce(Fx.MAGIA, u.x + caso(0.5f), u.y + caso(0.4f), 0.2f + r.nextFloat(), caso(0.5f), caso(0.5f), 0.9f, 0.9f, 0.14f, 0f, 0xFFE8FF, 0xFF60D0, LUCE); simb(Fx.MAGIA, "✨", u.x, u.y, 2.2f, 0.6f, 1f, vz = 0.5f); if (s.assurda) simb(Fx.ONOMATOPEE, "OLÉ!", u.x, u.y, 2.9f, 1.2f, 1.1f, vz = 0.5f) }
                Animazioni.Gesto.INCIAMPO -> if (s.assurda) { m.gonfie[u.id] = 2.4f; for (i in 0 until 9) simb(Fx.PIUME, "🪶", u.x, u.y, 0.8f, 0.4f, 1.8f, caso(1.8f), caso(1.8f), 2.2f, 2.2f) }
                Animazioni.Gesto.PROTESTA -> if (s.assurda) m.gonfie[-u.id] = 2f
                else -> {}
            }
            // chi si trova a terra vede gli uccellini
            if (u.aTerra || (u.g == Animazioni.Gesto.INCIAMPO && prima == u.g)) {
                if (prima != u.g && s.assurda && u.aTerra && m.gonfie[u.id] == null) m.gonfie[u.id] = 2.4f
                if (ogni(Fx.UCCELLINI, 0.38f)) { val a = m.ora * 5f; simb(Fx.UCCELLINI, "🐦", u.x + 0.6f * cos(a), u.y + 0.4f * sin(a), 0.95f, 0.3f, 1.1f, -sin(a) * 1.5f, cos(a) * 1.0f) }
            }
            if (s.festa == null && s.fermo == null) {
                if (p[2] > 7.6f && !s.pioggia && !s.neve) { if (r.nextFloat() < dt * 9f) nasce(Fx.POLVERE, u.x, u.y, 0.06f, -dx * 0.6f + caso(0.3f), -dy * 0.6f + caso(0.3f), 0.5f, 0.6f, 0.16f, 0.5f, 0xB8A880, 0x8C8868, FUMO, alfa = 0.32f) }
                if (p[2] > 7.2f && hypot(u.x - s.bx, u.y - s.by) < 1.6f) repeat(quante(Fx.VELOCITA, 26f)) { nasce(Fx.VELOCITA, u.x - dx * 0.5f + caso(0.35f), u.y - dy * 0.5f + caso(0.35f), 0.3f + 1.4f * r.nextFloat(), -dx * 3f, -dy * 3f, 0f, 0.28f, 0.42f, 0f, 0xFFFFFF, 0xC0D8FF, LINEA, alfa = 0.45f) }
                if (p[3] > 5.2f && p[2] < 2.2f && ogni(Fx.FRENATA, 0.5f)) repeat(8) { nasce(Fx.FRENATA, u.x, u.y, 0.06f, dx * 1.5f + caso(1f), dy * 1.5f + caso(1f), 0.8f * r.nextFloat(), 0.6f, 0.18f, 0.5f, 0xC8B890, 0x807858, FUMO, alfa = 0.45f) }
            }
        }

        // ---- festa del gol
        s.festa?.let { f ->
            if (m.festaT < 0f || f.t < m.festaT) {
                if (f.gol >= 3) repeat(12) { simb(Fx.CAPPELLI, "🎩", f.x + caso(5f), f.y + caso(3f), 7f + 4f * r.nextFloat(), 0.7f, 2.8f, caso(0.4f), caso(0.4f), 0f, 3f) }
                if (f.rigore) repeat(16) { simb(Fx.MONETE, "🪙", f.x + caso(4f), f.y + caso(2.5f), 6f + 5f * r.nextFloat(), 0.42f, 2.4f, caso(0.5f), caso(0.5f), 0f, 5f) }
            }
            if (f.t < 6.5f && ogni(Fx.FUOCHI, 0.75f)) { val x = f.x + caso(16f); val y = 74f + 10f * r.nextFloat(); val z = 15f + 7f * r.nextFloat(); val c = FESTA[r.nextInt(5)]
                repeat(if (s.livello == 2) 30 else 16) { val a = r.nextFloat() * PI2; val b = r.nextFloat() * PI.toFloat() - PI.toFloat() / 2; nasce(Fx.FUOCHI, x, y, z, cos(a) * cos(b) * 7f, sin(a) * cos(b) * 3f, sin(b) * 7f, 1.3f, 0.42f, 0f, 0xFFFFFF, c, LUCE, 2.2f, 1.2f) } }
            if (f.casa && f.t < 6f) for (ax in listOf(0.6f, 104.4f)) for (ay in listOf(0.6f, 67.4f)) if (r.nextFloat() < dt * 7f) nasce(Fx.FUMOGENI, ax, ay, 0.4f, caso(0.5f), caso(0.5f), 1.4f, 2.4f, 0.6f, 0.9f, if (r.nextBoolean()) s.casa.first else s.casa.second, s.casa.first, FUMO, alfa = 0.55f)
            if (f.t in 1.2f..6.5f && ogni(Fx.CUORI, 0.34f)) simb(Fx.CUORI, "❤️", f.x + caso(0.7f), f.y + caso(0.4f), 1.9f, 0.36f, 1.5f, caso(0.3f), 0f, 0.9f)
            if (f.t < 5f && ogni(Fx.ORME, 0.16f)) nasce(Fx.ORME, f.x + caso(0.1f), f.y + caso(0.1f), 0.03f, 0f, 0f, 0f, 2.6f, 0.30f, 0f, 0xFFD840, 0xC08000, ANELLO_TERRA, alfa = 0.8f)
            if (f.inGinocchio && f.t > 1.5f && f.t < 5f && ogni(Fx.TERREMOTO, 0.6f)) { anello(Fx.TERREMOTO, f.x, f.y, 0.04f, 0.4f, 9f, 0.7f, 0xFFE0A0, terra = true); repeat(8) { nasce(Fx.TERREMOTO, f.x + caso(0.8f), f.y + caso(0.6f), 0.05f, caso(1f), caso(1f), 2f, 0.6f, 0.1f, 0f, 0x6B4A28, 0x3C7A2A, QUADRO, 8f) } }
        }
        m.festaT = s.festa?.t ?: -1f

        // ---- arbitro, VAR, medici
        val (ax, ay) = s.arbitro
        if (s.gesto != m.gestoArb) when (s.gesto) {
            Arbitri.Gesto.FISCHIO -> { for (i in 0..2) anello(Fx.FISCHIO, ax, ay, 1.7f, 0.2f + 0.35f * i, 2.6f, 0.7f, 0xFFFFFF, alfa = 0.7f); simb(Fx.FISCHIO, "🎵", ax + 0.5f, ay, 2.2f, 0.5f, 1.2f, vx = 0.4f, vz = 0.7f) }
            Arbitri.Gesto.GIALLO, Arbitri.Gesto.ROSSO -> { val c = if (s.gesto == Arbitri.Gesto.GIALLO) 0xFFE620 else 0xFF2818; raggi(Fx.CARTELLINO, 22, ax, ay, 2.35f, 2.6f, 0.9f, 0.16f, 0xFFFFFF, c, LUCE, 0f); anello(Fx.CARTELLINO, ax, ay, 2.35f, 0.2f, 1.6f, 0.6f, c) }
            else -> {}
        }
        m.gestoArb = s.gesto
        if (s.fermo?.startsWith("VAR") == true) repeat(quante(Fx.PIXEL_VAR, 26f)) { nasce(Fx.PIXEL_VAR, ax + caso(1.2f), ay + caso(0.8f), 0.1f, 0f, 0f, 1.6f, 1.4f, 0.12f, 0f, 0x60FF90, 0x108040, QUADRO) }
        s.cure?.let { (x, y) -> if (ogni(Fx.CURE, 0.35f)) nasce(Fx.CURE, x + caso(0.7f), y + caso(0.4f), 0.5f, 0f, 0f, 0.8f, 1.5f, 0.3f, 0f, 0xFFFFFF, 0xFFFFFF, simbolo("➕")) }

        if (s.assurda) assurdita(m, s, dt, ::caso, ::simb) else if (m.corpi.isNotEmpty() || m.teste.isNotEmpty() || m.palla >= 0) { m.corpi.clear(); m.teste.clear(); m.gonfie.clear(); m.palla = -1; m.pallaGrande = 1f; m.ospite = -1; m.ufoT = -1f }

        // ---- vita delle particelle
        val it = m.vive.iterator()
        while (it.hasNext()) { val q = it.next(); q.eta += dt; if (q.eta >= q.vita) { it.remove(); continue }
            q.vz -= q.peso * dt; if (q.freno > 0f) { val f = Math.pow((1f / (1f + q.freno)).toDouble(), dt.toDouble()).toFloat(); q.vx *= f; q.vy *= f }
            q.x += q.vx * dt; q.y += q.vy * dt; q.z += q.vz * dt
            if (q.z < 0.03f) { q.z = 0.03f; q.vz = if (q.forma >= SIMBOLO) -q.vz * 0.35f else 0f; q.vx *= 0.8f; q.vy *= 0.8f } }
        m.bx = s.bx; m.by = s.by; m.bz = bz; m.fermo = s.fermo
    }

    /** Modalità Testoni: palla che cambia forma, giganti, teste che si gonfiano, ospiti a bordo campo, disco volante. */
    private fun assurdita(m: Memoria, s: Scena, dt: Float, caso: (Float) -> Float, simb: (Fx, String, Float, Float, Float, Float, Float, Float, Float, Float, Float, Float) -> Unit) {
        val r = m.r; val liscio = 1f - Math.pow(0.90, dt * 60.0).toFloat()
        // palla pazza: per qualche secondo è un'altra cosa, o è enorme
        if (m.ora > m.pallaFino && m.palla >= 0) m.palla = -1
        if (m.ora > m.prossimaPalla && s.fermo == null) { m.visti += Fx.PALLA_PAZZA; m.pallaFino = m.ora + 7f; m.prossimaPalla = m.ora + 16f + 10f * r.nextFloat()
            m.palla = if (r.nextInt(3) == 0) -1 else SIMBOLI.indexOf(listOf("🍉", "🐔", "🍕", "🦆", "🍩").random(r)); simb(Fx.PALLA_PAZZA, "✨", s.bx, s.by, 0.8f, 0.8f, 0.8f, 0f, 0f, 0.5f, 0f, 0f) }
        m.pallaGrande += ((if (m.ora < m.pallaFino) (if (m.palla < 0) 3.0f else 2.2f) else 1f) - m.pallaGrande) * liscio
        // un giocatore diventa gigante o nanetto
        if (m.gigante != 0L && m.ora > m.giganteFino) m.giganteMeta = 1f
        if (m.ora > m.prossimoGigante && s.uomini.isNotEmpty()) { m.corpi.remove(m.gigante); m.gigante = s.uomini.filter { hypot(it.x - s.bx, it.y - s.by) < 18f && !it.portiere }.ifEmpty { s.uomini }.random(r).id
            m.giganteMeta = if (r.nextBoolean()) 1.55f else 0.55f; m.giganteFino = m.ora + 9f; m.prossimoGigante = m.ora + 15f + 8f * r.nextFloat(); m.visti += Fx.GIGANTI }
        if (m.gigante != 0L) m.corpi[m.gigante] = (m.corpi[m.gigante] ?: 1f).let { it + (m.giganteMeta - it) * liscio }
        // teste: palloncino (id) e fumo dalle orecchie (-id)
        val g = m.gonfie.entries.iterator()
        while (g.hasNext()) { val e = g.next(); e.setValue(e.value - dt); val id = abs(e.key); val u = s.uomini.firstOrNull { it.id == id }
            if (e.value <= 0f || u == null) { m.teste.remove(id); g.remove(); continue }
            if (e.key > 0) { m.visti += Fx.PALLONCINO; val k = (e.value / 2.4f); m.teste[id] = 1f + 1.1f * sin(PI.toFloat() * k.coerceIn(0f, 1f)) + 0.08f * sin(m.ora * 30f) * k }
            else if (r.nextFloat() < dt * 26f) { m.visti += Fx.FUMO_ORECCHIE; val l = if (r.nextBoolean()) 1f else -1f
                if (m.vive.size < 260) m.vive += Particella(u.x + l * 0.25f, u.y, 1.95f, l * 1.3f, 0f, 0.8f, 0.7f, 0.14f, 0.5f, 0xFFFFFF, 0xD0D0D0, FUMO, alfa = 0.8f, fx = Fx.FUMO_ORECCHIE)
                if (r.nextInt(14) == 0) simb(Fx.ONOMATOPEE, "UFFA!", u.x, u.y, 3.0f, 1.0f, 1.0f, 0f, 0f, 0.5f, 0f, 0.4f) } }
        // ospiti che attraversano a bordo campo, dal lato lontano
        if (m.ospite < 0 && m.ora > m.prossimoOspite) { m.ospite = SIMBOLI.indexOf(listOf("🐄", "🐔", "🦖", "🦆").random(r)); val l = if (r.nextBoolean()) 1f else -1f; m.ospiteX = s.bx - l * 24f; m.ospiteV = l * 5.5f; m.ospiteY = 66.5f; m.visti += Fx.INVASIONE }
        if (m.ospite >= 0) { m.ospiteX += m.ospiteV * dt; if (abs(m.ospiteX - s.bx) > 34f && (m.ospiteX - s.bx) * m.ospiteV > 0f || m.ospiteX < -8f || m.ospiteX > 113f) { m.ospite = -1; m.prossimoOspite = m.ora + 18f + 14f * r.nextFloat() } }
        // disco volante durante le soste
        if (s.fermo != null && m.fermo == null && r.nextInt(3) == 0 || m.ufoT >= 0f && m.ufoT < 7f) { m.ufoT = if (m.ufoT < 0f) 0f else m.ufoT + dt; m.visti += Fx.UFO } else m.ufoT = -1f
        m.visti += Fx.ARBITRO_MINI
    }

    /** Figure che stanno nella scena finché durano (ospiti e disco volante): x, y, z del centro, grandezza, simbolo. */
    fun figure(m: Memoria, s: Scena): List<FloatArray> {
        val l = ArrayList<FloatArray>(2)
        if (m.ospite >= 0) l += floatArrayOf(m.ospiteX, m.ospiteY, 1.0f + 0.22f * abs(sin(m.ora * 9f)), if (SIMBOLI[m.ospite] == "🦖") 4.2f else 2.0f, (SIMBOLO + m.ospite).toFloat())
        if (m.ufoT >= 0f) { val k = (m.ufoT / 7f).coerceIn(0f, 1f); val scende = sin(PI.toFloat() * k); l += floatArrayOf(s.bx - 14f + 28f * k, s.by + 6f, 13f - 6.5f * scende + 0.3f * sin(m.ora * 4f), 3.4f, simbolo("🛸").toFloat()) }
        return l
    }
    /** Testa in Modalità Testoni e corpo dell'arbitro. */
    const val TESTONE = 2.05f
    const val ARBITRO = 0.62f

    /** Messaggio per 83Kfake: per ogni particella x, y, z, grandezza (cm), colore, trasparenza 0..255, forma. */
    fun messaggio(m: Memoria, s: Scena): String = buildString(m.vive.size * 34 + 40) {
        fun n(x: Float, y: Float, z: Float, d: Float, c: Int, a: Float, f: Int) { if (isNotEmpty()) append(','); append((x * 100).toInt()).append(',').append((y * 100).toInt()).append(',').append((z * 100).toInt()).append(',').append((d * 100).toInt()).append(',').append(c).append(',').append((a * 255).toInt().coerceIn(0, 255)).append(',').append(f) }
        for (q in m.vive) n(q.x, q.y, q.z, q.misura, q.tinta, q.a, q.forma)
        for (f in figure(m, s)) n(f[0], f[1], f[2], f[3], 0xFFFFFF, 1f, f[4].toInt())
        if (m.palla >= 0) n(s.bx, s.by, s.bz + 0.13f * m.pallaGrande, 0.30f * m.pallaGrande, 0xFFFFFF, 1f, SIMBOLO + m.palla)
    }
}
