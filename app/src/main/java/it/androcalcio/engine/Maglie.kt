package it.androcalcio.engine

import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

/**
 * Maglie legate allo sponsor tecnico (v0.7).
 *
 * - 8 marchi di fantasia, ognuno con i suoi stili e un dettaglio di firma.
 * - Tre divise: casa (colori del club), trasferta e terza.
 * - A ogni stagione si possono tenere o cambiare, una volta sola; con un nuovo marchio si cambiano per forza.
 * - Le proposte sono sempre tre, tra cui scegliere.
 * - Merchandising: vendite secondo tifosi, risultati, giocatori famosi, novità, bellezza, negozi e prezzo.
 *
 * Stato: "maglie" (divisa attuale), "maglie_stagione" (stagione della scelta), "maglie_novita" (stagione del cambio),
 * "maglie_proposte" (proposte della stagione), "maglie_prezzo" (prezzo in euro, 0 = standard).
 */
object Maglie {
    const val KEY = "maglie"
    const val KEY_STAGIONE = "maglie_stagione"
    const val KEY_NOVITA = "maglie_novita"
    const val KEY_PROPOSTE = "maglie_proposte"
    const val KEY_PREZZO = "maglie_prezzo"

    enum class Stile(val nome: String, val pregio: Int) {
        TINTA("Tinta unita", 0), STRISCE("Strisce verticali", 8), STRISCE_LARGHE("Bande larghe", 6),
        CERCHI("Strisce orizzontali", 6), META("Metà e metà", 5), BANDA("Banda diagonale", 9),
        SPALLE("Spalle a contrasto", 4), FASCIA("Fascia sul petto", 5), GESSATO("Gessato", 7),
        QUARTI("Quarti", 4), SFUMATO("Sfumato", 3), CHEVRON("Chevron", 6), CROCE("Croce", 5), MANICHE("Maniche a contrasto", 3),
        // 09/12 (Marco: "almeno 30 trame con varie combinazioni")
        RIGHINE("Righine verticali", 6), RIGHINE_ORIZZ("Righine orizzontali", 5), CENTRALE("Banda centrale", 6),
        FIANCHI("Fianchi a contrasto", 4), TRE_BANDE("Tre bande a due colori", 7), TRICOLORE("Tricolore verticale", 8),
        TRE_FASCE("Tre fasce orizzontali", 7), ANELLO("Anello largo", 5), FASCIA_BASSA("Fascia in vita", 3),
        DOPPIA_FASCIA("Doppia fascia", 6), BANDA_INVERSA("Banda diagonale inversa", 9), DOPPIA_BANDA("Doppia diagonale", 8),
        SCACCHI("Scacchi", 9), PETTO("Petto a contrasto", 4), CROCE_X("Croce di Sant'Andrea", 7), V_PETTO("V sul petto", 7),
        BORDI("Bordi a contrasto", 3), FRECCIA("Freccia in avanti", 6)
    }

    /** Pezzo di un motivo: [colore] 2 = secondo colore, 3 = terzo; [uv] coppie (u da sinistra a destra, v dall'alto in basso), 0..1. */
    class Forma(val colore: Int, val uv: FloatArray)

    /** Il disegno di ogni stile come forme in coordinate 0..1, lo stesso per l'anteprima e per i giocatori in campo. TINTA e SFUMATO: vuoto. */
    fun motivo(st: Stile): List<Forma> {
        fun r(c: Int, u0: Float, u1: Float, v0: Float, v1: Float) = Forma(c, floatArrayOf(u0, v0, u1, v0, u1, v1, u0, v1))
        fun f(c: Int, vararg p: Float) = Forma(c, p)
        fun ripeti(passo: Float, larg: Float, da: Float, vert: Boolean, c: Int = 2): List<Forma> {
            val out = ArrayList<Forma>(); var t = da
            while (t < 1f) { out += if (vert) r(c, t, minOf(1f, t + larg), 0f, 1f) else r(c, 0f, 1f, t, minOf(1f, t + larg)); t += passo }
            return out
        }
        return when (st) {
            Stile.TINTA, Stile.SFUMATO -> emptyList()
            Stile.STRISCE -> ripeti(0.2f, 0.1f, 0.05f, true)
            Stile.STRISCE_LARGHE -> listOf(r(2, 0.12f, 0.36f, 0f, 1f), r(2, 0.64f, 0.88f, 0f, 1f))
            Stile.CERCHI -> ripeti(0.25f, 0.12f, 0.1f, false)
            Stile.META -> listOf(r(2, 0.5f, 1f, 0f, 1f))
            Stile.BANDA -> listOf(f(2, 0.05f, 0f, 0.35f, 0f, 0.95f, 1f, 0.65f, 1f))
            Stile.SPALLE -> listOf(r(2, 0f, 1f, 0f, 0.22f))
            Stile.FASCIA -> listOf(r(2, 0f, 1f, 0.3f, 0.5f))
            Stile.GESSATO -> ripeti(0.12f, 0.025f, 0.08f, true)
            Stile.QUARTI -> listOf(r(2, 0.5f, 1f, 0f, 0.5f), r(2, 0f, 0.5f, 0.5f, 1f))
            Stile.CHEVRON -> listOf(f(2, 0f, 0.25f, 0.5f, 0.48f, 1f, 0.25f, 1f, 0.4f, 0.5f, 0.63f, 0f, 0.4f))
            Stile.CROCE -> listOf(r(2, 0.42f, 0.58f, 0f, 1f), r(2, 0f, 1f, 0.28f, 0.42f))
            Stile.MANICHE -> emptyList()
            Stile.RIGHINE -> ripeti(0.1f, 0.04f, 0.03f, true)
            Stile.RIGHINE_ORIZZ -> ripeti(0.12f, 0.045f, 0.05f, false)
            Stile.CENTRALE -> listOf(r(2, 0.36f, 0.64f, 0f, 1f))
            Stile.FIANCHI -> listOf(r(2, 0f, 0.17f, 0f, 1f), r(2, 0.83f, 1f, 0f, 1f))
            Stile.TRE_BANDE -> listOf(r(2, 0.1f, 0.26f, 0f, 1f), r(3, 0.42f, 0.58f, 0f, 1f), r(2, 0.74f, 0.9f, 0f, 1f))
            Stile.TRICOLORE -> listOf(r(2, 0.333f, 0.667f, 0f, 1f), r(3, 0.667f, 1f, 0f, 1f))
            Stile.TRE_FASCE -> listOf(r(2, 0f, 1f, 0.333f, 0.667f), r(3, 0f, 1f, 0.667f, 1f))
            Stile.ANELLO -> listOf(r(2, 0f, 1f, 0.38f, 0.62f))
            Stile.FASCIA_BASSA -> listOf(r(2, 0f, 1f, 0.78f, 0.92f))
            Stile.DOPPIA_FASCIA -> listOf(r(2, 0f, 1f, 0.3f, 0.4f), r(3, 0f, 1f, 0.46f, 0.56f))
            Stile.BANDA_INVERSA -> listOf(f(2, 0.65f, 0f, 0.95f, 0f, 0.35f, 1f, 0.05f, 1f))
            Stile.DOPPIA_BANDA -> listOf(f(2, -0.1f, 0f, 0.12f, 0f, 0.62f, 1f, 0.4f, 1f), f(3, 0.3f, 0f, 0.52f, 0f, 1.02f, 1f, 0.8f, 1f))
            Stile.SCACCHI -> (0 until 5).flatMap { i -> (0 until 5).filter { j -> (i + j) % 2 == 0 }.map { j -> r(2, i / 5f, (i + 1) / 5f, j / 5f, (j + 1) / 5f) } }
            Stile.PETTO -> listOf(r(2, 0f, 1f, 0f, 0.45f))
            Stile.CROCE_X -> listOf(f(2, 0f, 0f, 0.14f, 0f, 1f, 0.86f, 1f, 1f, 0.86f, 1f, 0f, 0.14f),
                f(2, 0.86f, 0f, 1f, 0f, 1f, 0.14f, 0.14f, 1f, 0f, 1f, 0f, 0.86f))
            Stile.V_PETTO -> listOf(f(2, 0f, 0f, 0.15f, 0f, 0.5f, 0.42f, 0.85f, 0f, 1f, 0f, 0.5f, 0.6f))
            Stile.BORDI -> listOf(r(2, 0f, 0.06f, 0f, 1f), r(2, 0.94f, 1f, 0f, 1f), r(2, 0f, 1f, 0.92f, 1f))
            Stile.FRECCIA -> listOf(f(2, 0f, 0.55f, 0.5f, 0.3f, 1f, 0.55f, 1f, 0.7f, 0.5f, 0.45f, 0f, 0.7f), r(3, 0.45f, 0.55f, 0.6f, 1f))
        }
    }

    enum class Colletto(val nome: String) { GIRO("Girocollo"), V("Collo a V"), POLO("Colletto polo") }

    /** Marchio tecnico: stili della casa, colletti preferiti e dettaglio di firma (bordino sulle maniche). */
    data class Marchio(val nome: String, val motto: String, val stili: List<Stile>, val colletti: List<Colletto>, val bordino: Boolean)

    val MARCHI = listOf(
        Marchio("Fulmia", "Linee veloci, tagli diagonali", listOf(Stile.BANDA, Stile.CHEVRON, Stile.SFUMATO, Stile.TINTA, Stile.BANDA_INVERSA, Stile.DOPPIA_BANDA, Stile.FRECCIA, Stile.V_PETTO), listOf(Colletto.V, Colletto.GIRO), true),
        Marchio("Korvo", "Sobrietà nordica", listOf(Stile.TINTA, Stile.SPALLE, Stile.FASCIA, Stile.CROCE, Stile.CROCE_X, Stile.BORDI, Stile.FASCIA_BASSA, Stile.PETTO), listOf(Colletto.GIRO), false),
        Marchio("Ardena", "Tradizione italiana", listOf(Stile.STRISCE, Stile.GESSATO, Stile.TINTA, Stile.MANICHE, Stile.RIGHINE, Stile.TRICOLORE, Stile.CENTRALE, Stile.TRE_BANDE), listOf(Colletto.POLO, Colletto.V), true),
        Marchio("Taurex", "Forza e contrasto", listOf(Stile.META, Stile.QUARTI, Stile.STRISCE_LARGHE, Stile.BANDA, Stile.SCACCHI, Stile.CENTRALE, Stile.FIANCHI, Stile.DOPPIA_BANDA), listOf(Colletto.V, Colletto.GIRO), false),
        Marchio("Velka", "Tecnica e leggerezza", listOf(Stile.SFUMATO, Stile.FASCIA, Stile.TINTA, Stile.CHEVRON, Stile.V_PETTO, Stile.FIANCHI, Stile.DOPPIA_FASCIA, Stile.FRECCIA), listOf(Colletto.GIRO, Colletto.V), true),
        Marchio("Montano Sport", "Il fascino del vintage", listOf(Stile.CERCHI, Stile.STRISCE, Stile.CROCE, Stile.MANICHE, Stile.RIGHINE_ORIZZ, Stile.ANELLO, Stile.TRE_FASCE, Stile.SCACCHI), listOf(Colletto.POLO), true),
        Marchio("Zefiro", "Colori di mare", listOf(Stile.CERCHI, Stile.SFUMATO, Stile.SPALLE, Stile.TINTA, Stile.ANELLO, Stile.RIGHINE_ORIZZ, Stile.DOPPIA_FASCIA, Stile.TRE_FASCE), listOf(Colletto.GIRO, Colletto.POLO), false),
        Marchio("Gryp", "Grafica di strada", listOf(Stile.QUARTI, Stile.CHEVRON, Stile.META, Stile.GESSATO, Stile.CROCE_X, Stile.BANDA_INVERSA, Stile.TRICOLORE, Stile.BORDI), listOf(Colletto.V), true)
    )

    /** Senza sponsor tecnico le maglie le fa il club: pochi stili, nessun dettaglio. */
    val CLUB = Marchio("Produzione del club", "Semplice e onesta", listOf(Stile.TINTA, Stile.STRISCE, Stile.SPALLE, Stile.ANELLO, Stile.CENTRALE, Stile.FASCIA_BASSA), listOf(Colletto.GIRO), false)

    /** Marchio di uno sponsor tecnico: se il nome non è uno degli 8 (salvataggi vecchi) se ne sceglie uno fisso dal nome. */
    fun marchioDi(nomeSponsor: String?): Marchio {
        if (nomeSponsor.isNullOrBlank()) return CLUB
        return MARCHI.firstOrNull { it.nome == nomeSponsor } ?: MARCHI[Math.floorMod(nomeSponsor.hashCode(), MARCHI.size)]
    }

    // ---------------------------------------------------------------------------------------------
    // Divise
    // ---------------------------------------------------------------------------------------------

    data class Kit(val stile: Stile, val c1: Long, val c2: Long, val c3: Long, val colletto: Colletto, val bordino: Boolean) {
        fun encode() = listOf(stile.name, c1.toString(16), c2.toString(16), c3.toString(16), colletto.name, if (bordino) "1" else "0").joinToString(",")
        companion object {
            fun decode(s: String): Kit? {
                val p = s.split(",")
                if (p.size < 6) return null
                return Kit(
                    Stile.values().firstOrNull { it.name == p[0] } ?: return null,
                    p[1].toLongOrNull(16) ?: return null, p[2].toLongOrNull(16) ?: return null, p[3].toLongOrNull(16) ?: return null,
                    Colletto.values().firstOrNull { it.name == p[4] } ?: Colletto.GIRO, p[5] == "1"
                )
            }
        }
    }

    data class Divisa(val marchio: String, val casa: Kit, val trasferta: Kit, val terza: Kit) {
        val kit get() = listOf(casa, trasferta, terza)
        fun encode() = marchio + "#" + kit.joinToString("#") { it.encode() }
        companion object {
            fun decode(s: String?): Divisa? {
                val p = s.orEmpty().split("#")
                if (p.size < 4) return null
                return Divisa(p[0], Kit.decode(p[1]) ?: return null, Kit.decode(p[2]) ?: return null, Kit.decode(p[3]) ?: return null)
            }
        }
    }

    fun encodeProposte(l: List<Divisa>) = l.joinToString("§") { it.encode() }
    fun decodeProposte(s: String?): List<Divisa> = s.orEmpty().split("§").mapNotNull { Divisa.decode(it) }

    /** Colori per trasferta e terza. */
    val PALETTE = listOf(
        "Bianco" to 0xFFF5F5F5L, "Nero" to 0xFF1A1A1AL, "Blu notte" to 0xFF14215CL, "Rosso" to 0xFFC62828L,
        "Giallo" to 0xFFF9D71CL, "Verde" to 0xFF2E7D32L, "Celeste" to 0xFF6EC6F0L, "Arancio" to 0xFFEF6C00L,
        "Viola" to 0xFF6A1B9AL, "Grigio" to 0xFF8A8F98L, "Oro" to 0xFFC9A227L, "Granata" to 0xFF7B1F2EL,
        "Turchese" to 0xFF00A0A0L, "Rosa" to 0xFFE48FB5L
    )

    private fun lum(c: Long): Double {
        val r = (c shr 16 and 0xFF) / 255.0; val g = (c shr 8 and 0xFF) / 255.0; val b = (c and 0xFF) / 255.0
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /** Due colori si distinguono in campo (usato per scegliere la maglia degli ospiti). */
    fun siDistinguono(a: Long, b: Long) = diversi(a and 0xFFFFFFFFL, b and 0xFFFFFFFFL)

    /**
     * 16/12: colori in campo dalle maglie (editor o divisa della tua squadra). La casa veste la prima maglia;
     * gli ospiti la prima tra casa, trasferta e terza che si distingue dalla maglia di casa. Null = colori del club.
     */
    fun coloriInCampo(casa: Divisa?, ospiti: Divisa?, colCasa: Long): Pair<Pair<Long, Long>?, Pair<Long, Long>?> {
        val (h, a) = kitInCampo(casa, ospiti, colCasa)
        return h?.let { it.c1 to it.c2 } to a?.let { it.c1 to it.c2 }
    }

    /** Come [coloriInCampo], ma con tutta la maglia: strisce, bande e terzo colore si vedono addosso ai giocatori (23/12). */
    fun kitInCampo(casa: Divisa?, ospiti: Divisa?, colCasa: Long): Pair<Kit?, Kit?> {
        val riferimento = casa?.casa?.c1 ?: colCasa
        return casa?.casa to ospiti?.kit?.firstOrNull { siDistinguono(it.c1, riferimento) }
    }

    private fun diversi(a: Long, b: Long) = abs(lum(a) - lum(b)) > 0.18 || tinta(a) != tinta(b)

    /** Tonalità grossolana (0..5) o -1 per i grigi: serve solo a dire se due colori sono "dello stesso tipo". */
    private fun tinta(c: Long): Int {
        val r = (c shr 16 and 0xFF); val g = (c shr 8 and 0xFF); val b = (c and 0xFF)
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b)
        if (mx - mn < 40) return -1
        return when (mx) { r -> if (g > b + 60) 1 else 0; g -> if (b > r + 40) 3 else 2; else -> if (r > g + 40) 5 else 4 }
    }

    private fun contrasto(base: Long): Long = if (lum(base) > 0.55) 0xFF1A1A1AL else 0xFFF5F5F5L

    private fun kit(m: Marchio, stile: Stile, c1: Long, c2: Long, c3: Long, rng: Random) =
        Kit(stile, c1 or 0xFF000000L, c2 or 0xFF000000L, c3 or 0xFF000000L, m.colletti.random(rng), m.bordino)

    /**
     * Una divisa completa: casa con i colori del club; trasferta chiara o scura in contrasto con la casa;
     * terza di un colore della palette diverso dalle altre due.
     */
    fun genera(m: Marchio, colore1: Long, colore2: Long, rng: Random): Divisa {
        val c1 = colore1 and 0xFFFFFFFFL; val c2 = colore2 and 0xFFFFFFFFL
        val casa = kit(m, m.stili.random(rng), c1, if (diversi(c1, c2)) c2 else contrasto(c1), if (rng.nextBoolean()) c2 else contrasto(c1), rng)
        // Trasferta: il secondo colore del club come base se si distingue dal primo, altrimenti bianco o nero
        val baseT = if (diversi(c1, c2) && rng.nextInt(100) < 55) c2 else if (lum(c1) > 0.5) 0xFF1A1A1AL else 0xFFF5F5F5L
        val trasferta = kit(m, m.stili.random(rng), baseT, if (diversi(baseT, c1)) c1 else contrasto(baseT), c1, rng)
        val usati = listOf(c1, c2, baseT)
        val opzioni = PALETTE.map { it.second }.filter { p -> usati.all { diversi(it, p) } }.ifEmpty { PALETTE.map { it.second } }
        val baseX = opzioni.random(rng)
        val secondo = listOf(c1, c2, contrasto(baseX)).firstOrNull { diversi(it, baseX) } ?: contrasto(baseX)
        val terza = kit(m, m.stili.random(rng), baseX, secondo, contrasto(baseX), rng)
        return Divisa(m.nome, casa, trasferta, terza)
    }

    /** Tre proposte del marchio, sempre le stesse per stagione e squadra. */
    fun proposte(m: Marchio, colore1: Long, colore2: Long, seme: Long): List<Divisa> {
        val rng = Random(seme)
        val out = ArrayList<Divisa>()
        repeat(12) {
            if (out.size < 3) {
                val d = genera(m, colore1, colore2, rng)
                if (out.none { it.casa.stile == d.casa.stile && it.terza.c1 == d.terza.c1 }) out += d
            }
        }
        while (out.size < 3) out += genera(m, colore1, colore2, rng)
        return out
    }

    fun seme(teamId: Long, stagione: String, marchio: String) = teamId * 31 + stagione.hashCode() * 7L + marchio.hashCode()

    // ---------------------------------------------------------------------------------------------
    // Bellezza
    // ---------------------------------------------------------------------------------------------

    /** Bellezza di una maglia, 0..100: contrasto leggibile, pregio dello stile, dettagli. */
    fun bellezza(k: Kit): Int {
        val diff = abs(lum(k.c1) - lum(k.c2))
        val contr = when {
            diff < 0.08 && tinta(k.c1) == tinta(k.c2) -> 5      // colori quasi uguali: si legge male
            diff > 0.6 -> 22
            else -> 14 + (diff * 15).toInt()
        }
        val stile = 30 + k.stile.pregio * 3
        val det = (if (k.bordino) 6 else 0) + (if (k.colletto == Colletto.POLO) 4 else 0)
        return (stile + contr + det).coerceIn(0, 100)
    }

    // ---- 16/12 (Marco): bellezza che parte bassa e sale con studio grafico, sponsor tecnico e addetto marketing ----
    const val KEY_STUDIO = "maglie_studio"         // punti dello studio grafico pagato nell'editor (0..60)
    const val KEY_CLUB = "maglie_club"             // maglie modificate nell'Editor dati: teamId=divisa codificata, separate da '¦'
    const val STUDIO_MAX = 60
    const val STUDIO_PASSO = 8

    /** Prestigio del marchio tecnico (0 senza sponsor, 8..25): i marchi più prestigiosi fanno maglie più belle. */
    fun prestigio(m: Marchio): Int = if (m == CLUB) 0 else 8 + Math.floorMod(m.nome.hashCode(), 18)

    /** Qualità della produzione 0..100: studio grafico + prestigio del marchio + addetto marketing (livello 0..3). */
    fun qualita(studio: Int, marchio: Marchio, marketing: Int): Int =
        (8 + studio.coerceIn(0, STUDIO_MAX) + prestigio(marchio) + marketing.coerceIn(0, 3) * 5).coerceIn(0, 100)

    /** Bellezza vera: il disegno conta, ma con poca qualità (inizio carriera) resta sulle 1-2 stelle. */
    fun bellezzaEffettiva(d: Divisa, qualita: Int): Int = (bellezza(d) * (0.35 + 0.65 * qualita.coerceIn(0, 100) / 100.0)).toInt().coerceIn(0, 100)

    /** Costo di una commissione allo studio grafico: sale con la divisione e con i punti già raggiunti. */
    fun costoStudio(scala: Double, studio: Int): Long = ((150_000L + studio * 10_000L) * scala).toLong() / 10_000L * 10_000L

    fun decodeClub(s: String?): Map<Long, Divisa> = s.orEmpty().split("¦").mapNotNull { r ->
        val i = r.indexOf('='); if (i <= 0) return@mapNotNull null
        val id = r.substring(0, i).toLongOrNull() ?: return@mapNotNull null
        Divisa.decode(r.substring(i + 1))?.let { id to it }
    }.toMap()
    fun encodeClub(m: Map<Long, Divisa>) = m.entries.joinToString("¦") { "${it.key}=${it.value.encode()}" }

    /** Bellezza della divisa: conta di più la maglia di casa. */
    fun bellezza(d: Divisa): Int = (bellezza(d.casa) * 0.5 + bellezza(d.trasferta) * 0.3 + bellezza(d.terza) * 0.2).toInt()

    fun stelle(b: Int) = (b / 20).coerceIn(1, 5)

    /** Mezze stelle da 1 a 10 (2 = una stella intera): una mezza stella ogni 10 punti di bellezza. */
    fun mezzeStelle(b: Int) = (b / 10).coerceIn(1, 10)

    // ---------------------------------------------------------------------------------------------
    // Merchandising
    // ---------------------------------------------------------------------------------------------

    /** Prezzo standard di una maglia in euro, secondo la serie (0 = massima). */
    fun prezzoStandard(divisione: Int): Int = when (divisione) { 0 -> 90; 1 -> 65; 2 -> 50; else -> 45 }

    const val PREZZO_MIN = 20
    const val PREZZO_MAX = 200

    /** Costo di produzione: 45% del prezzo standard. Il resto è il margine del club. */
    fun costo(divisione: Int) = prezzoStandard(divisione) * 0.45

    /** Sensibilità al prezzo: in Serie A i tifosi pagano di più, nelle serie minori un prezzo alto svuota i negozi. */
    fun elasticita(divisione: Int) = when (divisione) { 0 -> 1.6; 1 -> 2.0; else -> 2.6 }

    data class Fattori(val tifosi: Double, val risultati: Double, val famosi: Double, val novita: Double,
                       val bellezza: Double, val negozi: Double, val prezzo: Double) {
        val totale get() = tifosi * risultati * famosi * novita * bellezza * negozi * prezzo
    }

    data class Vendite(val maglie: Int, val prezzo: Int, val ricavo: Long, val fattori: Fattori)

    /**
     * Vendite di una stagione. Con valori medi (tifosi 50, metà classifica, nessun campione, maglia già vista,
     * bellezza 50, nessun negozio) e prezzo standard il margine è uguale al vecchio merchandising (25.000 € ogni 1.000 posti).
     * [frac] = 1 per la prima in classifica, 0 per l'ultima. [famosi] = giocatori 84+. [novita] = maglie nuove quest'anno.
     */
    fun vendite(capienza: Int, divisione: Int, prezzo: Int, tifosi: Int, frac: Double, famosi: Int, novita: Boolean,
                bellezza: Int, negozi: Int, sito: Int): Vendite {
        val std = prezzoStandard(divisione)
        val p = (if (prezzo <= 0) std else prezzo).coerceIn(PREZZO_MIN, PREZZO_MAX)
        val f = Fattori(
            tifosi = 0.7 + 0.6 * tifosi.coerceIn(0, 100) / 100.0,
            risultati = 0.8 + 0.4 * frac.coerceIn(0.0, 1.0),
            famosi = 1.0 + 0.08 * famosi.coerceIn(0, 4),
            novita = if (novita) 1.2 else 1.0,
            bellezza = 0.85 + 0.3 * bellezza.coerceIn(0, 100) / 100.0,
            negozi = 1.0 + 0.05 * negozi.coerceIn(0, 4) + 0.08 * sito.coerceIn(0, 3),
            prezzo = (std.toDouble() / p).pow(elasticita(divisione))
        )
        val margineStd = std - costo(divisione)
        val base = Sponsorship.merch(capienza) / margineStd          // maglie vendute a prezzo standard e fattori medi
        val maglie = (base * f.totale).toInt().coerceAtLeast(0)
        val ricavo = (maglie * (p - costo(divisione))).toLong()
        return Vendite(maglie, p, ricavo / 1_000L * 1_000L, f)
    }
}
