package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Stile di partita "83Kfake" (23/12): 3D moderno. Qui solo i conti: quale mossa mostrare e i messaggi da mandare al
 * motore grafico (assets/k83/partita.js), che disegna. Il gioco non cambia: posizioni e gesti sono quelli di sempre.
 */
object Scena83K {
    /** Domanda che il gioco fa al motore: "stato|fps|righe". Provata anche nel browser da strumenti/partita_3d/prova_avvio.py. */
    const val DOMANDA = "window.K83?K83.misura():''"

    /** Stesso ordine di assets/k83/pose.json (lo controlla Scena83KTest). */
    val MOSSE = listOf("fermo", "cammina", "corre", "pronto", "tiro", "passa", "su", "salto", "corre_su", "corre_pugno", "aereo", "ginocchia",
        "capriola", "disteso", "culla", "robot", "gallina", "urlo", "deluso1", "deluso2", "tuffoS", "tuffoD", "scivolata", "caduta", "testa", "presa",
        "contrasto", "spallata", "protesta", "rovesciata", "tuffo_testa", "tacco", "controllo", "petto", "corsetta", "volee", "doppio_passo", "veronica",
        "tuffoaS", "tuffoaD", "unamanoS", "unamanoD", "riflessoS", "riflessoD", "pugni", "guardia", "addosso", "affondo", "muro",
        "fischio", "punizione", "cartellino", "vantaggio", "calma", "capelli", "fianchi", "piegato", "rabbia", "applauso", "incita", "indica", "consola", "seduto_gol",
        "c_fermo", "c_trotta", "c_galoppa", "c_pipi", "c_seduto", "c_gioca", "c_annusa", "panchina", "conserte", "foto_su", "foto_giu",
        "vigile", "pugno", "cura", "ferito", "barellato", "tiene", "foto_giuS", "foto_giuD",
        "foto_ginS", "foto_ginD", "foto_ginA", "foto_ginAS", "foto_ginAD", "foto_ginP", "foto_acc", "foto_abb", "foto_abbS", "foto_abbD", "foto_sch", "foto_fia", "foto_pug", "foto_spa")
    private val INDICE = MOSSE.withIndex().associate { it.value to it.index }
    fun indice(nome: String): Int = INDICE[nome] ?: 0

    /** Punto (0..1) del tuffo intero ai secondi [t]: spinta, volo, caduta, scivolata, in ginocchio, in piedi (null = finito). */
    fun puntoTuffo(t: Float): Float? = (t / Portieri.Mossa.TUFFO.durata).coerceAtLeast(0f).takeIf { it < 1f }

    /** Nome della mossa con il lato giusto (S o D) per chi guarda verso [ang] e si butta verso [lato] (+1 = y più grandi). */
    fun conLato(nome: String, lato: Float, ang: Float): String = nome + if (lato * cos(ang) >= 0f) "S" else "D"

    /** Gesto dell'arbitro come mossa. */
    fun arbitro(g: Arbitri.Gesto): String? = when (g) {
        Arbitri.Gesto.NESSUNO, Arbitri.Gesto.VAR -> null; Arbitri.Gesto.FISCHIO -> "fischio"; Arbitri.Gesto.PUNIZIONE -> "punizione"
        Arbitri.Gesto.GIALLO, Arbitri.Gesto.ROSSO -> "cartellino"; Arbitri.Gesto.VANTAGGIO -> "vantaggio"; Arbitri.Gesto.CALMA -> "calma"
    }

    /**
     * Mossa di un gesto. [t] = avanzamento 0..1 (nel tuffo: secondi), [forzato] = deciso dalla scena, [lato] = verso del gesto
     * lungo la larghezza del campo, [ang] = direzione del corpo. null = nessun gesto: decide [FigureHD.mossa].
     */
    fun gesto(g: Animazioni.Gesto, t: Float, forzato: Boolean, lato: Float, ang: Float): FigureHD.Companion.Mossa? {
        val k = t.coerceIn(0f, 1f)
        fun m(n: String, q: Float = k) = FigureHD.Companion.Mossa(n, q)
        return when (g) {
            Animazioni.Gesto.NESSUNO -> null
            Animazioni.Gesto.CALCIO -> m("tiro", FigureHD.puntoCalcio(k, forzato))
            Animazioni.Gesto.VOLEE -> m("volee", FigureHD.puntoCalcio(k, forzato))
            Animazioni.Gesto.DOPPIO_PASSO -> m("doppio_passo")
            Animazioni.Gesto.VERONICA -> m("veronica")
            Animazioni.Gesto.PASSAGGIO -> m("passa", FigureHD.puntoCalcio(k, forzato))
            Animazioni.Gesto.TUFFO -> puntoTuffo(if (forzato) t else t * g.durata)?.let { m(if (lato * cos(ang) >= 0f) "tuffoS" else "tuffoD", it) }
            Animazioni.Gesto.SCIVOLATA -> m("scivolata")
            Animazioni.Gesto.INCIAMPO -> m("caduta")
            Animazioni.Gesto.TESTA -> m("testa", puntoTocco(k, forzato, 0.56f))
            Animazioni.Gesto.PRESA -> m("presa")
            Animazioni.Gesto.CONTRASTO -> m("contrasto")
            Animazioni.Gesto.SPALLATA -> m("spallata")
            Animazioni.Gesto.CONTROLLO -> m(if (!forzato && lato < 0f) "petto" else "controllo")
            Animazioni.Gesto.ROVESCIATA, Animazioni.Gesto.SFORBICIATA -> m("rovesciata", puntoTocco(k, forzato, 0.53f))
            Animazioni.Gesto.TUFFO_TESTA -> m("tuffo_testa", puntoTocco(k, forzato, 0.42f))
            Animazioni.Gesto.TACCO -> m("tacco")
            Animazioni.Gesto.PROTESTA -> m("protesta")
            Animazioni.Gesto.AFFONDO -> m("affondo")
            Animazioni.Gesto.MURO -> m("muro")
        }
    }

    const val CINEPRESA = 8

    /**
     * Gesti al volo: nel gioco il tocco è al punto 0,375 del gesto imposto; nella mossa disegnata è al punto [tocco].
     * Prima i due tempi non combaciavano e il piede arrivava dopo la palla (24/12). Gesto non imposto = nasce al tocco.
     */
    fun puntoTocco(k: Float, forzato: Boolean, tocco: Float): Float =
        if (!forzato) tocco + (1f - tocco) * k else if (k < 0.375f) k / 0.375f * tocco else tocco + (k - 0.375f) / 0.625f * (1f - tocco)

    /** Modalità Testoni: grandezza delle teste e della palla, [nascondi] la palla vera (al suo posto c'è un simbolo), (posto nell'elenco, corpo, testa) di chi è diverso. */
    class Pazzie(val testa: Float, val palla: Float, val nascondi: Boolean, val uomini: List<Triple<Int, Float, Float>>)

    /** Barella: centro (x, y 0..1), [z] metri da terra, [ang] radianti, posti dei due medici nell'elenco, [portata] a mano. */
    class Barella(val x: Float, val y: Float, val z: Float, val ang: Float, val primo: Int, val secondo: Int, val portata: Boolean)

    // ---- Messaggi per il motore grafico ----
    /** Un uomo in campo adesso: posizione 0..1, [salto] metri, [ang] radianti (0 = verso la porta di destra). */
    class Uomo(val x: Float, val y: Float, val salto: Float, val ang: Float, val mossa: String, val k: Float)
    class Cane(val x: Float, val y: Float, val versoX: Float, val mossa: String, val k: Float, val pallina: Triple<Float, Float, Float>?,
               /** Scenette (23/12): guinzaglio (x, y 0..1, metri da terra), cose (0 cappello, 1 panino, 2 pallina, 3 limone), fumetto e dove sta. */
               val corda: List<Triple<Float, Float, Float>> = emptyList(), val cose: List<Pair<Int, Triple<Float, Float, Float>>> = emptyList(),
               val battuta: String? = null, val parla: Triple<Float, Float, Float>? = null, val cappello: Boolean = true)

    private fun cx(x: Float) = (x * Falso3D.LUNGHEZZA * 100f).roundToInt()
    /** Uomini al decimo di centimetro (26/12): col centimetro intero, a 60 fotogrammi al secondo, il passo tremava. */
    private fun fine(v: Float, lato: Float): String { val q = (v * lato * 1000f).roundToInt(); return if (q % 10 == 0) (q / 10).toString() else (if (q < 0) "-" else "") + kotlin.math.abs(q / 10) + "." + kotlin.math.abs(q % 10) }
    private fun cy(y: Float) = (y * Falso3D.LARGHEZZA * 100f).roundToInt()

    /** Fotogramma: solo numeri interi (centimetri, millesimi). [camera] 0 ISS, 1 TV, 2 alta, 3 dietro, 4 vicina, 5 piazzato, 6 esultanza, 7 curva. */
    fun stato(bx: Float, by: Float, quotaM: Float, camera: Int, festa: Boolean, fuoco: Pair<Float, Float>, versoDestra: Boolean,
              portatore: Int, uomini: List<Uomo>, cane: Cane?, carta: List<Pair<Int, Triple<Float, Float, Float>>> = emptyList(),
              /** Inquadratura scritta dalla scena (camera 8): occhio x, y, z, mira x, y, z in metri dal centro del campo (z verso chi guarda), apertura in gradi. */
              cine: FloatArray? = null,
              /** Chi ha la palla fra le mani ([tiene] = posto nell'elenco, -1 nessuno; [come] 1 al petto, 2 sotto il braccio), se gli occhi seguono la palla, barella. */
              tiene: Int = -1, come: Int = 0, occhi: Boolean = true, barella: Barella? = null, pazzie: Pazzie? = null): String = buildString(uomini.size * 28 + 80) {
        append(cx(bx)).append(',').append(cy(by)).append(',').append((quotaM * 100f).roundToInt()).append(',').append(camera).append(',').append(if (festa) 1 else 0)
        append(',').append(cx(fuoco.first)).append(',').append(cy(fuoco.second)).append(',').append(if (versoDestra) 1 else -1).append(',').append(portatore)
        append(',').append(uomini.size)
        for (u in uomini) {
            append(',').append(fine(u.x, Falso3D.LUNGHEZZA)).append(',').append(fine(u.y, Falso3D.LARGHEZZA)).append(',').append((u.salto * 100f).roundToInt())
            append(',').append((u.ang * 1000f).roundToInt()).append(',').append(indice(u.mossa)).append(',').append((u.k * 1000f).roundToInt())
        }
        if (cane == null) { append(",0,0,0,").append(carta.size); carta.forEach { append(',').append(it.first).append(',').append(cx(it.second.first)).append(',').append(cy(it.second.second)).append(',').append((it.second.third * 100f).roundToInt()) }; append(",\"\",0,0,0") } else {
            val yaw = if (cane.versoX == 0f) 0.25f else (PI / 2).toFloat() * (if (cane.versoX > 0f) 1f else -1f)
            append(",1,").append(cx(cane.x)).append(',').append(cy(cane.y)).append(',').append((yaw * 1000f).roundToInt())
            append(',').append(indice("c_" + cane.mossa) + (if (cane.cappello) 0 else 10000)).append(',').append((cane.k * 1000f).roundToInt())
            val p = cane.pallina
            if (p == null) append(",0") else append(",1,").append(cx(p.first)).append(',').append(cy(p.second)).append(',').append((p.third * 100f).roundToInt())
            fun punto(q: Triple<Float, Float, Float>) { append(',').append(cx(q.first)).append(',').append(cy(q.second)).append(',').append((q.third * 100f).roundToInt()) }
            append(',').append(cane.corda.size); cane.corda.forEach { punto(it) }
            append(',').append(cane.cose.size); cane.cose.forEach { append(',').append(it.first); punto(it.second) }
            append(',').append(testo(cane.battuta ?: "")); punto(cane.parla ?: Triple(cane.x, cane.y, 1.05f))
        }
        if (camera == CINEPRESA && cine != null) cine.forEach { append(',').append((it * 100f).roundToInt()) }
        append(',').append(tiene).append(',').append(come).append(',').append(if (occhi) 1 else 0)
        if (barella == null) append(",0") else barella.let { b -> append(",1,").append(cx(b.x)).append(',').append(cy(b.y)).append(',').append((b.z * 100f).roundToInt()).append(',').append((b.ang * 1000f).roundToInt())
            append(',').append(b.primo).append(',').append(b.secondo).append(',').append(if (b.portata) 1 else 0) }
        if (pazzie == null) append(",0") else pazzie.let { p -> append(",1,").append((p.testa * 100f).roundToInt()).append(',').append((p.palla * 100f).roundToInt()).append(',').append(if (p.nascondi) 1 else 0).append(',').append(p.uomini.size)
            for (u in p.uomini) append(',').append(u.first).append(',').append((u.second * 100f).roundToInt()).append(',').append((u.third * 100f).roundToInt()) }
    }

    /** Come è vestito e com'è fatto un uomo: colori 0xRRGGBB, [taglio] come [FigureHD.taglio]. */
    data class Aspetto(val c1: Int, val c2: Int, val c3: Int, val stile: Maglie.Stile, val colNum: Int, val calzoncini: Int, val num: Int, val nome: String,
                       val sponsor: String, val pelle: Int, val capelli: Int, val taglio: Int, val barba: Float, val scarpe: Int,
                       /** 0 giocatore, 1 il Mister (tuta, pancia, baffoni), 2 altro in tuta, 3 portiere (coi guantoni). */
                       val tipo: Int = 0)

    private fun esa(c: Int) = "\"#" + (c and 0xFFFFFF).toString(16).padStart(6, '0') + "\""
    /** Testo tra virgolette per JavaScript: niente caratteri che possano chiudere la stringa. */
    fun testo(s: String): String = "\"" + s.filter { it.code >= 32 && it != '\u2028' && it != '\u2029' }.replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c") + "\""

    /** Tutto ciò che cambia di rado: uomini, sponsor sui cartelloni (con la zampa per le aziende per cani), colori dei tifosi, sera. */
    fun formazione(uomini: List<Aspetto>, cartelli: List<String>, tifo: Pair<Int, Int>, sera: Boolean): String = buildString {
        append("{\"cart\":[").append(cartelli.take(10).joinToString(",") { "[" + testo(it) + "," + (if (SponsorCane.di(it) != null) 1 else 0) + "]" })
        append("],\"tifo\":[").append(esa(tifo.first)).append(',').append(esa(tifo.second)).append("],\"sera\":").append(sera).append(",\"g\":[")
        append(uomini.joinToString(",") { u ->
            val forme = Maglie.motivo(u.stile).joinToString(",") { f -> "[" + f.colore + ",[" + f.uv.joinToString(",") + "]]" }
            val manica = if (u.stile == Maglie.Stile.MANICHE || u.stile == Maglie.Stile.SPALLE) esa(u.c2) else "\"\""
            "{\"k\":{\"c1\":" + esa(u.c1) + ",\"c2\":" + esa(u.c2) + ",\"c3\":" + esa(u.c3) + ",\"num\":" + esa(u.colNum) + ",\"pan\":" + esa(u.calzoncini) + ",\"cal\":" + esa(u.c1) +
                ",\"man\":" + manica + ",\"sf\":" + (if (u.stile == Maglie.Stile.SFUMATO) 1 else 0) + ",\"sp\":" + testo(u.sponsor.take(16)) + ",\"f\":[" + forme + "]}" +
                ",\"n\":" + u.num + ",\"nome\":" + testo(u.nome) + ",\"pelle\":" + esa(u.pelle) + ",\"cap\":" + esa(u.capelli) + ",\"tag\":" + u.taglio +
                ",\"barba\":" + u.barba + ",\"sc\":" + esa(u.scarpe) + ",\"tipo\":" + u.tipo + "}"
        }).append("]}")
    }
}
