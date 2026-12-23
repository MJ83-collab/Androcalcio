package it.androcalcio.engine

/**
 * Omini del falso 3D con il volto della scheda (lavoro 11, passo 3): taglio, barba, occhiali, fascia, orecchino,
 * corporatura (dal peso), scarpini, guanti e maglia del portiere. Solo dati e calcoli, nessuna grafica.
 * Le forme vengono da strumenti/volti_hd (disegni approvati). Riga 0 = prima riga di [Falso3D.PASSI];
 * i tagli alti salgono fino a [SOPRA] righe più su. Una riga di 12 caratteri è mezza riga: l'altra è speculare.
 * Lettere in più rispetto a PASSI: b barba (d in ombra), z barba incolta, G montatura, V visore, F fascia,
 * O orecchino, W guanto (w in ombra).
 */
object OminiVolto {
    const val SOPRA = 3

    /** Aspetto di un giocatore in campo. Gli indici sono quelli di [AvatarGen]. */
    data class Aspetto(
        val taglio: Int = 0, val barba: Int = 0, val occhiali: Int = 0, val fascia: Int = 0,
        val orecchino: Boolean = false, val corporatura: Int = NORMALE, val portiere: Boolean = false,
    )

    const val SNELLO = 0
    const val NORMALE = 1
    const val ROBUSTO = 2

    fun aspetto(sp: AvatarGen.Spec, corporatura: Int, portiere: Boolean) = Aspetto(
        taglio = sp[AvatarGen.TAGLIO], barba = sp[AvatarGen.BARBA], occhiali = sp[AvatarGen.OCCHIALI],
        fascia = sp[AvatarGen.FASCIA], orecchino = sp[AvatarGen.ORECCHINO] == 1,
        corporatura = corporatura, portiere = portiere,
    )

    private val TAGLI: List<Map<Int, String>> = listOf(
        mapOf(0 to "........HHHH", 1 to ".......HHHHHHHHHHH......", 2 to "......HHHHHH", 3 to "......HHHHhhhhh.hH......", 4 to "......HHh.........h....."),
        mapOf(-2 to "......H..H..H..H..H.....", -1 to "......HH.HH.HH.HH.HH....", 0 to "......HHHHHH", 1 to ".......HHHHH", 2 to "......HHHHHH", 3 to "......HHhhhh"),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......hhhhhh"),
        emptyMap(),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......HHHHHH", 3 to "......HHHHHH", 4 to "......HH.HHh", 5 to ".....HH.....", 6 to ".....H......"),
        mapOf(-3 to "..........HH", -2 to "..........HH", -1 to "..........HH", 0 to "........hhHH", 1 to ".......hhhHH", 2 to "......hh..HH", 3 to "..........hh"),
        mapOf(-3 to ".......HHHHH", -2 to ".....HHHHHHH", -1 to "....HHHHHHHH", 0 to "...HHHHHHHHH", 1 to "...HHHHHHHHH", 2 to "...HHHHHHHHH", 3 to "...HHHHhhhhh", 4 to "...HHHh.....", 5 to "...HHH......", 6 to "....HH......"),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......HHHHHH", 3 to ".....HHHhhhh", 4 to ".....HH.....", 5 to ".....HH.....", 6 to ".....HH.....", 7 to ".....HH.....", 8 to ".....HH.....", 9 to ".....HHh....", 10 to ".....HHH....", 11 to ".....hh....."),
        mapOf(-1 to ".......HH.HH", 0 to "......HHHHHH", 1 to ".....HHhHHhH", 2 to ".....HHHHHHH", 3 to "......h.h.h."),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......HHHHHh", 3 to "......HHHHh.", 4 to "......HHh...", 5 to "......H....."),
        mapOf(-3 to "........HHHHHH..........", -2 to ".......HHHHHHHHH........", -1 to ".......HHHHH", 0 to "......HHHHHH", 1 to "......HHHhhh", 2 to "......HH...."),
        mapOf(0 to "........HHHH", 1 to "......HHHHHH", 2 to ".....HHHHHHH", 3 to ".....HHHHHHH", 4 to ".....HHhhhhh", 5 to ".....HH....."),
        mapOf(0 to "........HHHH", 1 to ".......HhHhH", 2 to "......HhHhHh", 3 to "......hH....", 4 to ".....HH.....", 5 to ".....hh.....", 6 to ".....HH.....", 7 to ".....hh.....", 8 to ".....HH.....", 9 to ".....hh....."),
        mapOf(1 to ".......H....", 2 to "......HH....", 3 to "......HH....", 4 to "......HH....", 5 to "......H....."),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......HHHHHH", 3 to "......HHhhhhhhhhHHhh....", 4 to "..................HHH...", 5 to "..................HHH...", 6 to "..................HHH...", 7 to "...................HH...", 8 to "...................H...."),
        mapOf(-3 to "..........HH", -2 to ".........HHH", -1 to "..........hh", 0 to "........HHHH", 1 to ".......HHHHH", 2 to "......hhhhhh"),
        mapOf(-2 to ".........HHH", -1 to "........HHHH", 0 to ".......HHHHH", 1 to ".......HHHHH", 2 to "......hhhhhh", 3 to "......h....."),
        mapOf(-1 to ".......HhHhH", 0 to "......hHhHhH", 1 to ".....HhHhHhH", 2 to ".....HhHhHhH", 3 to "....H.hh....", 4 to "....H.H.....", 5 to "....h.H.....", 6 to "....H.h.....", 7 to "....H.H.....", 8 to "....h.H.....", 9 to "....H.h.....", 10 to "....H......."),
        mapOf(0 to "........HHHH", 1 to ".......HHHHH", 2 to "......HHHHHH", 3 to "......HHhhhh", 4 to "......H.....", 7 to ".....H......", 8 to ".....HH.....", 9 to ".....HHH....", 10 to ".....HHHH...", 11 to "......hh...."),
        mapOf(-1 to "........HHHH", 0 to "......HHHHHH", 1 to ".....HHHHHHH", 2 to ".....HHHHHHH", 3 to ".....HHhhhhh", 4 to ".....H......"),
        mapOf(-1 to "........HHHH", 0 to ".......HHHHH", 1 to ".......HHHHH", 2 to "......hhhhhh", 3 to "......h....."),
        mapOf(-1 to "........HHHH", 0 to "......HHhHHhHHhHHH......", 1 to "......HhHHhH", 2 to "......hH....", 3 to "......H.....", 4 to "......H....."),
        mapOf(2 to ".......h....", 3 to "......HH....", 4 to "......HHh...", 5 to "......HH....", 6 to "......h....."),
        mapOf(1 to ".........HHH", 2 to "........HHHH", 3 to "........hHHH"),
        mapOf(-1 to ".......HHHHH", 0 to "......HHhHHH", 1 to ".....HHHHhHH", 2 to ".....HHhhhhh", 3 to ".....HH.....", 4 to "....HHh.....", 5 to ".....HH.....", 6 to "....hHH.....", 7 to "....HH......", 8 to ".....HH.....", 9 to "....HHh.....", 10 to "....HH......", 11 to ".....h......"),
        mapOf(-2 to "......H..H.H", -1 to ".....HHhHHhH", 0 to ".....hHhHHhH", 1 to "....HHHHHHHH", 2 to "....H.h.h.h.", 3 to "....h.H.....", 4 to "....H.h.....", 5 to "....h......."),
        mapOf(-1 to ".......HH.HHH.HH........", 0 to "......HHHHHH", 1 to ".....HHhHHhHHhHHHHH.....", 2 to ".....HHHHHHH", 3 to "......HHhhhh", 4 to "......H.....", 5 to "..................H.....", 6 to "..................Hh....", 7 to "...................H....", 8 to "...................HH...", 9 to "...................hH...", 10 to "...................H....", 11 to "...................h...."),
        mapOf(-3 to ".....H.HHHHH", -2 to "...HHHHHHHHH", -1 to "..HHHhHHHhHH", 0 to "..HHHHHHHHHH", 1 to ".HHhHHHHHHHH", 2 to ".HHHHHhhhhhh", 3 to ".HhHHH......", 4 to ".HHHH.......", 5 to "..HHH.......", 6 to ".HHhH.......", 7 to "..HH........", 8 to "...H........"),
        mapOf(-2 to "......HH.HHH", -1 to ".....HHHHHHH", 0 to "....HHhHHHhH", 1 to "....HHHHHHHH", 2 to "....HhHhhhhh", 3 to "....HHH.....", 4 to "....HHH.....", 5 to ".....HH.....", 6 to "....HH......"),
        mapOf(-1 to ".......H.H.H", 0 to "......HhHhHh", 1 to ".....HhHhHhH", 2 to ".....hH.....", 3 to "....HH......", 4 to "....hh......", 5 to "....HH......", 6 to "....hh......", 7 to "....HH......", 8 to "....hh......", 9 to "....HH......", 10 to "....hh......", 11 to "....HH......"),
        mapOf(-3 to "...........H", -2 to "..........HH", -1 to ".........HHH", 0 to ".........HHH", 1 to "........hHHH", 2 to ".......hhhHH", 3 to "......h...hh"),
    )
    private val BARBE: List<Map<Int, String>> = listOf(
        emptyMap(),
        mapOf(7 to ".........dbb"),
        mapOf(9 to "..........bb", 10 to "...........b"),
        mapOf(6 to "......b.....", 7 to "......bb.dbb", 8 to "......bbbbss", 9 to ".......bbbbb", 10 to ".........bbb"),
        mapOf(6 to "......bb....", 7 to "......bbbdbb", 8 to "......bbbbss", 9 to "......bbbbbb", 10 to ".......bbbbb", 11 to ".........bbb", 12 to "..........bb"),
        mapOf(4 to "......b.....", 5 to "......b.....", 6 to "......b.....", 7 to "......b....."),
        mapOf(9 to "...........b"),
        mapOf(7 to ".......b.dbb", 8 to ".......bb...", 9 to ".......b...."),
        mapOf(4 to "......b.....", 5 to "......b.....", 6 to "......b.....", 7 to "......bb....", 8 to "......bb....", 9 to ".......bbbbb"),
        mapOf(7 to "......zz.zzz", 8 to "......zzz...", 9 to ".......zzzzz"),
    )
    private val OCCHIALI: List<Map<Int, String>> = listOf(
        emptyMap(),
        mapOf(5 to "......GGGGGG", 6 to ".......GG..."),
        mapOf(4 to ".......GG...", 5 to "......G..GGG", 6 to ".......GG..."),
        mapOf(4 to "......GGGG..", 5 to "......G..GGG", 6 to "......GGGG.."),
        mapOf(5 to "......VVVVVV", 6 to "......VVVVVV"),
    )
    private val FASCIA: Map<Int, String> = mapOf(3 to "......FFFFFF")
    private val ORECCHINO: Map<Int, String> = mapOf(7 to ".....O..................")

    /** Testa senza capelli: sostituisce le prime righe di PASSI. */
    private val CALVA = listOf("........SSSS", ".......SSSSS", "......SSSSSS", "......SSSSSS", "......SSSSSS")

    private fun intera(r: String) = if (r.length * 2 == Falso3D.PIXEL_LARGO) r + r.reversed() else r

    /** Righe del corpo che cambiano larghezza con la corporatura: dalle spalle ai calzettoni, non le scarpe. */
    private val CORPO = 11..31
    private const val TAGLIO_LARGHEZZA = 7

    /** Allarga o stringe di un pixel per lato, senza toccare il numero al centro. */
    private fun corpo(riga: String, corporatura: Int): String {
        if (corporatura == NORMALE) return riga
        fun mezza(m: String) =
            if (corporatura == ROBUSTO) m.substring(1, TAGLIO_LARGHEZZA + 1) + m.substring(TAGLIO_LARGHEZZA)
            else "." + m.substring(0, TAGLIO_LARGHEZZA) + m.substring(TAGLIO_LARGHEZZA + 1)
        val meta = riga.length / 2
        return mezza(riga.substring(0, meta)) + mezza(riga.substring(meta).reversed()).reversed()
    }

    /** Righe e colonne delle mani. */
    private val MANI = 19..21
    private fun braccio(colonna: Int) = colonna < 6 || colonna > 17

    /** Il disegno completo (24 x 37) di un passo. */
    fun disegno(a: Aspetto, passo: Int): List<String> {
        val vuota = ".".repeat(Falso3D.PIXEL_LARGO)
        val g = MutableList(SOPRA) { vuota.toCharArray() }
        Falso3D.PASSI[passo].forEachIndexed { i, riga ->
            var r = if (i < CALVA.size) intera(CALVA[i]) else riga
            if (i in CORPO) r = corpo(r, a.corporatura)
            val c = r.toCharArray()
            if (a.portiere && i in MANI) for (x in c.indices) if (braccio(x)) {
                if (c[x] == 'S') c[x] = 'W' else if (c[x] == 's') c[x] = 'w'
            }
            g.add(c)
        }
        fun metti(strato: Map<Int, String>) {
            for ((y, mezza) in strato) intera(mezza).forEachIndexed { x, ch -> if (ch != '.') g[y + SOPRA][x] = ch }
        }
        metti(BARBE.getOrElse(a.barba) { emptyMap() })
        metti(TAGLI.getOrElse(a.taglio) { emptyMap() })
        if (a.fascia > 0) metti(FASCIA)
        if (a.orecchino) metti(ORECCHINO)
        metti(OCCHIALI.getOrElse(a.occhiali) { emptyMap() })
        return g.map { String(it) }
    }

    private val pronti = HashMap<Aspetto, List<List<Falso3D.Tratto>>>()

    /** I tratti dei due passi, calcolati una volta per aspetto. La riga 0 sta [SOPRA] righe sopra l'omino. */
    fun tratti(a: Aspetto): List<List<Falso3D.Tratto>> =
        pronti.getOrPut(a) { Falso3D.PASSI.indices.map { Falso3D.tratti(disegno(a, it)) } }

    // ---- Colori ----
    private val SCARPINI = listOf(0xFF111111, 0xFFF5F5F5, 0xFFFFD600, 0xFFE91E8C, 0xFF29B6F6, 0xFFD32F2F, 0xFF2E7D32, 0xFFFF8A00)
    private val GUANTI = listOf(0xFFF5F5F5, 0xFF1B1B1B, 0xFFFF8A00, 0xFF29B6F6, 0xFFFFD600, 0xFF2E7D32, 0xFFD32F2F)
    fun coloreScarpini(i: Int): Long = SCARPINI[Math.floorMod(i, SCARPINI.size)]
    fun coloreGuanti(i: Int): Long = GUANTI[Math.floorMod(i, GUANTI.size)]

    /** Maglie possibili del portiere. */
    val MAGLIE_PORTIERE = listOf(0xFFF4D03F, 0xFF7CD957, 0xFFFF8A00, 0xFFE91E8C, 0xFF4FC3F7, 0xFF7E57C2, 0xFF9E9E9E)

    private fun distanza(a: Long, b: Long): Int = listOf(16, 8, 0).sumOf { s ->
        kotlin.math.abs(((a shr s) and 0xFF).toInt() - ((b shr s) and 0xFF).toInt())
    }

    private const val TROPPO_SIMILE = 120

    /**
     * Maglia del portiere: un colore fisso per squadra (dal nome), diverso dalle maglie in campo.
     * [occupati] = colori da evitare; se il colore della squadra è troppo simile si passa al successivo.
     */
    fun magliaPortiere(squadra: String, occupati: List<Long>): Long {
        val n = MAGLIE_PORTIERE.size
        val inizio = Math.floorMod(squadra.hashCode(), n)
        val giro = (0 until n).map { MAGLIE_PORTIERE[(inizio + it) % n] }
        return giro.firstOrNull { c -> occupati.all { distanza(c, it) > TROPPO_SIMILE } }
            ?: giro.maxByOrNull { c -> occupati.minOfOrNull { distanza(c, it) } ?: 0 }!!
    }
}
