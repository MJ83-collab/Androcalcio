package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * C5 (15/12): 100 imprevisti spiritosi stile Theme Hospital. Arrivano a caso (mai più di uno al giorno, nessuna frequenza fissa).
 * Ogni imprevisto ha 2-4 scelte; ogni scelta ha un effetto subito e, a volte, uno a medio termine (circa 1-3 settimane)
 * e uno a lungo termine (circa 1-3 mesi). Gli effetti futuri restano "in sospeso" nello stato e arrivano alla data giusta,
 * con un messaggio nella Posta. Sono cosa diversa da Spogliatoio.evento (dopo partita) e da Iniziative (eventi del club).
 *
 * Il catalogo è in ImprevistiCatalogo1..4.kt. Nei testi: {A} e {B} = due giocatori a caso, {C} = nome del club.
 */
object Imprevisti {
    const val KEY_SOSPESI = "imp_sospesi"
    const val KEY_VISTI = "imp_visti"
    const val KEY_ULTIMO = "imp_ultimo"

    /** Probabilità a giorno, in per mille (circa uno ogni 2-3 settimane in media, ma del tutto casuale). */
    const val CHANCE_MILLE = 55

    enum class Cat(val nome: String) {
        STADIO("Stadio"), TIFOSI("Tifosi"), STAMPA("Stampa e social"), GIOCATORI("Giocatori"), STAFF("Staff"),
        SPONSOR("Sponsor"), DIRIGENZA("Dirigenza"), METEO("Meteo e prato"), ANIMALI("Animali"), CALCIO_MODERNO("Calcio moderno"), BIAGIO("Biagio")
    }

    /**
     * Effetto su club e squadra. [s] = soldi in migliaia di euro (a scala 1, cambiano con la grandezza dello stadio),
     * [m] morale di tutta la rosa, [c] clima, [f] fiducia della dirigenza, [t] tifosi, [k] condizione della rosa,
     * [p] prato, [r] reputazione dell'allenatore, [o] popolarità del club, [i] giorni di stop per un giocatore (botta).
     */
    data class Ef(val s: Int = 0, val m: Int = 0, val c: Int = 0, val f: Int = 0, val t: Int = 0, val k: Int = 0,
                  val p: Int = 0, val r: Int = 0, val o: Int = 0, val i: Int = 0) {
        val vuoto get() = this == Ef()
    }

    /** Effetto futuro: arriva [dopo] giorni dopo la scelta. */
    class Fase(val dopo: Int, val ef: Ef, val testo: String)

    class Opz(val label: String, val esito: String, val subito: Ef, val medio: Fase? = null, val lungo: Fase? = null)

    class Imp(val id: Int, val cat: Cat, val titolo: String, val testo: String, val opz: List<Opz>)

    // ---- piccole funzioni per scrivere il catalogo in poche righe ----
    fun ef(s: Int = 0, m: Int = 0, c: Int = 0, f: Int = 0, t: Int = 0, k: Int = 0, p: Int = 0, r: Int = 0, o: Int = 0, i: Int = 0) =
        Ef(s, m, c, f, t, k, p, r, o, i)
    fun fa(dopo: Int, e: Ef, testo: String) = Fase(dopo, e, testo)
    fun op(label: String, esito: String, subito: Ef = Ef(), medio: Fase? = null, lungo: Fase? = null) = Opz(label, esito, subito, medio, lungo)
    fun im(id: Int, cat: Cat, titolo: String, testo: String, vararg opz: Opz) = Imp(id, cat, titolo, testo, opz.toList())

    val TUTTI: List<Imp> by lazy { catalogo1() + catalogo2() + catalogo3() + catalogo4() }
    fun trova(id: Int): Imp? = Biagio.trova(id) ?: TUTTI.firstOrNull { it.id == id }

    // ---- stato: imprevisti già visti (finché non sono usciti tutti non si ripetono) ----
    fun decodeVisti(s: String?): List<Int> = s.orEmpty().split(",").mapNotNull { it.toIntOrNull() }

    /** Sceglie l'imprevisto di oggi: a caso tra quelli non ancora visti (finiti tutti, si riparte). */
    fun scegli(visti: List<Int>, rng: Random): Imp {
        val liberi = TUTTI.filter { it.id !in visti }.ifEmpty { TUTTI }
        return liberi.random(rng)
    }

    fun aggiungiVisto(visti: List<Int>, id: Int): List<Int> =
        (if (visti.size >= TUTTI.size - 1) emptyList() else visti) + id

    /** Probabilità di averne uno in [giorni] giorni (uno al massimo, comunque). */
    fun arriva(giorni: Int, rng: Random): Boolean {
        val fallisce = Math.pow(1.0 - CHANCE_MILLE / 1000.0, giorni.coerceAtLeast(1).toDouble())
        return rng.nextDouble() >= fallisce
    }

    /** Sostituisce {A}, {B}, {C} nei testi. */
    fun testo(t: String, a: String, b: String, club: String) = t.replace("{A}", a).replace("{B}", b).replace("{C}", club)

    /** Crea l'evento da mostrare (si risponde con ViewModel.scegli). Il nome di {A} e {B} viaggia nell'evento. */
    fun evento(imp: Imp, rosa: List<Player>, club: String, rng: Random): Evento {
        val a = rosa.randomOrNull(rng)?.name ?: "Un giocatore"
        val b = (rosa.filter { it.name != a }.randomOrNull(rng)?.name) ?: "Un compagno"
        return Evento(imp.titolo, testo(imp.testo, a, b, club), emptyList(),
            imp.opz.map { Scelta(testo(it.label, a, b, club)) },
            mostraEffetti = false, imprevistoId = imp.id, soggetto = "$a|$b")
    }

    // ---- sospesi: "giornoDovuto~idImprevisto~indiceScelta~M o L~A~B" ----
    data class Sospeso(val due: Long, val id: Int, val opz: Int, val fase: Char, val a: String, val b: String)

    fun decodeSospesi(s: String?): List<Sospeso> = s.orEmpty().lines().mapNotNull { r ->
        val p = r.split("~")
        if (p.size < 6) return@mapNotNull null
        Sospeso(p[0].toLongOrNull() ?: return@mapNotNull null, p[1].toIntOrNull() ?: return@mapNotNull null,
            p[2].toIntOrNull() ?: return@mapNotNull null, p[3].firstOrNull() ?: return@mapNotNull null, p[4], p[5])
    }

    fun encodeSospesi(l: List<Sospeso>) = l.joinToString("\n") { "${it.due}~${it.id}~${it.opz}~${it.fase}~${it.a}~${it.b}" }

    /** Gli effetti futuri di una scelta, da mettere in sospeso. */
    fun sospesiDa(imp: Imp, opzione: Int, oggi: Long, a: String, b: String): List<Sospeso> {
        val o = imp.opz.getOrNull(opzione) ?: return emptyList()
        return listOfNotNull(
            o.medio?.let { Sospeso(oggi + it.dopo, imp.id, opzione, 'M', a, b) },
            o.lungo?.let { Sospeso(oggi + it.dopo, imp.id, opzione, 'L', a, b) })
    }

    /** Riga che riassume gli effetti, per messaggi e avvisi (vuota se non cambia nulla). */
    fun riassunto(e: Ef, soldi: Long = e.s * 1000L): String {
        val v = mutableListOf<String>()
        fun add(n: String, x: Int) { if (x != 0) v += "$n ${if (x > 0) "+" else ""}$x" }
        if (soldi != 0L) v += "soldi ${if (soldi > 0) "+" else ""}${soldi / 1000}k"
        add("morale", e.m); add("clima", e.c); add("fiducia", e.f); add("tifosi", e.t); add("condizione", e.k)
        add("prato", e.p); add("reputazione", e.r); add("popolarità", e.o)
        if (e.i > 0) v += "stop ${e.i} giorni"
        return v.joinToString(", ")
    }
}
