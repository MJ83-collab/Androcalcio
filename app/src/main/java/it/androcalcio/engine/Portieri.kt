package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

/**
 * Portieri (23/12 sera, richiesta di Marco): parata e riflessi decidono COME para, il motore decide sempre SE para.
 * Un tuffo dura quasi tre secondi: legge il tiro, spinge col piede vicino, vola, cade sul fianco, striscia, si rialza passando dal ginocchio.
 * Il corpo si sposta una volta sola (prima si spostava due volte e alla fine tornava indietro di scatto).
 */
object Portieri {
    /** Parata = gioco di mani. */
    fun parata(p: Player): Int = p.gm
    /** Riflessi 1..99: mani, qualità e scatto. */
    fun riflessi(p: Player): Int = ((p.gm * 50 + p.qu * 25 + p.ve * 25) / 100).coerceIn(1, 99)

    data class Dati(val parata: Int = 55, val riflessi: Int = 55)
    fun dati(p: Player) = Dati(parata(p), riflessi(p))

    /** [reach]: metri fra il centro del corpo e le mani, di lato, nell'istante della parata. [lati]: la mossa ha un verso. */
    enum class Mossa(val nome: String, val reach: Float, val durata: Float, val tocco: Float, val lati: Boolean, val stile: Int) {
        TUFFO("tuffo", 0.95f, 2.65f, 0.36f, true, 0), TUFFO_ALTO("tuffoa", 0.72f, 2.65f, 0.34f, true, 0), UNA_MANO("unamano", 0.90f, 2.65f, 0.35f, true, 1),
        RIFLESSO("riflesso", 0.55f, 0.95f, 0.24f, true, 3), PUGNI("pugni", 0f, 1.05f, 0.36f, false, 2), PRESA("presa", 0f, 1.05f, 0.30f, false, 4)
    }

    /** Secondi prima di muoversi: da 0,20 (riflessi scarsi) a 0,07 (fulmine). */
    fun ritardo(riflessi: Int): Float = 0.20f - 0.13f * (riflessi.coerceIn(1, 99) / 99f)

    private fun caso(t: ScenaTiro.Tiro, k: Int): Int = Math.floorMod(t.tiratoreId * 31L + (t.daY * 1000f).toLong() * 7L + k * 53L, 100L).toInt()

    /**
     * Tiro da lontano (25/12, Marco: "il portiere dorme?"): prima si buttava appena partiva la palla ed era già a terra quando arrivava.
     * Ora aspetta in guardia, si sposta di lato verso il punto d'arrivo e si tuffa all'ultimo. Secondi a cui parte il tuffo.
     */
    fun parte(t: ScenaTiro.Tiro): Float {
        val rit = ritardo(t.portiere.riflessi)
        val m = mossa(t)
        return if (t.esito == ScenaTiro.Esito.PARATA) maxOf((t.volo - m.tocco / 1.9f).coerceIn(0f, rit), t.volo - m.tocco * 1.25f)
            else maxOf(rit, t.volo - m.tocco * 0.9f)                                                       // un attimo tardi: non ci arriva
    }
    /** Sta ancora aspettando il tiro: in piedi, a piccoli passi. */
    fun attende(t: ScenaTiro.Tiro): Boolean = t.t >= 0f && !guarda(t) && t.t < parte(t) && parte(t) > ritardo(t.portiere.riflessi) + 0.05f

    /** Metri di lato fra il portiere e il punto d'arrivo quando parte il tiro. */
    private fun distanza(t: ScenaTiro.Tiro): Float = abs(t.aY - t.gkY) * Falso3D.LARGHEZZA
    /** Metri fatti a piccoli passi prima del tuffo: solo se c'è tempo, al massimo un metro e mezzo, e lascia sempre qualcosa al tuffo. */
    private fun passi(t: ScenaTiro.Tiro): Float =
        ((t.volo - 0.45f - ritardo(t.portiere.riflessi)) * 2.4f).coerceIn(0f, 1.5f).coerceAtMost((distanza(t) - 1.35f).coerceAtLeast(0f))
    /** Un portiere si lancia a circa 6 metri al secondo: metri che il corpo può fare fra la spinta e l'arrivo della palla. */
    private const val SLANCIO = 6.2f
    fun slancio(t: ScenaTiro.Tiro): Float { val m = mossa(t); return SLANCIO * (t.volo - parte(t)).coerceAtLeast(0.12f) * (1f - 0.08f / m.tocco) }
    /**
     * Dove deve arrivare un tiro parato perché la parata sia vera (25/12 sera, Marco: "scatto tipo teletrasporto"): dentro lo specchio e dove questo
     * portiere arriva davvero, coi passi e col tuffo. Che sia parata lo ha già deciso il motore.
     */
    fun raggiungibile(t: ScenaTiro.Tiro): Float {
        val y0 = t.aY.coerceIn(PALO_SU, PALO_GIU)
        for (k in 0..24) {
            val y = t.gkY + (y0 - t.gkY) * (1f - k / 24f); val q = t.copy(aY = y)
            if (y in PALO_SU..PALO_GIU && lontano(q) - mossa(q).reach <= slancio(q)) return y
        }
        return t.gkY.coerceIn(PALO_SU, PALO_GIU)
    }
    private const val PALO_SU = 0.452f
    private const val PALO_GIU = 0.548f

    /** Metri di lato che restano al momento del tuffo. */
    fun lontano(t: ScenaTiro.Tiro): Float = distanza(t) - passi(t)

    /** Che parata tenta: dipende da distanza, altezza, tempo e qualità del portiere. Sempre la stessa per lo stesso tiro. */
    fun mossa(t: ScenaTiro.Tiro): Mossa {
        val d = lontano(t); val r = caso(t, 1); val sicuro = t.portiere.parata
        return when {
            d < 0.75f && t.alto -> if (r < 30 + sicuro / 2) Mossa.PRESA else Mossa.PUGNI
            d < 0.75f -> if (t.volo < 0.30f || r > 35 + sicuro / 2) Mossa.RIFLESSO else Mossa.PRESA
            d < 1.5f && t.volo < 0.34f -> Mossa.RIFLESSO
            t.alto -> if (r < sicuro - 20) Mossa.TUFFO_ALTO else Mossa.UNA_MANO
            r < 20 + sicuro * 7 / 10 -> Mossa.TUFFO
            else -> Mossa.UNA_MANO
        }
    }

    /** La palla resta fra le mani (altrimenti è respinta). */
    fun trattiene(t: ScenaTiro.Tiro): Boolean = t.esito == ScenaTiro.Esito.PARATA && t.tiratoreId != 0L && when (mossa(t)) {
        Mossa.TUFFO, Mossa.PRESA -> true
        Mossa.TUFFO_ALTO -> caso(t, 2) < t.portiere.parata
        else -> false
    }

    /**
     * Secondi della mossa ai secondi [t] dal tiro. Sulla parata le mani arrivano sulla palla nell'istante giusto;
     * sul gol parte col suo ritardo e non ci arriva. null = finita, è di nuovo in piedi.
     */
    fun secondi(t: ScenaTiro.Tiro): Float? {
        if (t.t < 0f || scavalcato(t)) return null
        val m = mossa(t); val parte = parte(t)
        val s = if (t.esito == ScenaTiro.Esito.PARATA) {
            val tocco = t.volo.coerceAtLeast(parte + 0.05f)
            if (t.t <= parte) 0f else if (t.t < tocco) (t.t - parte) / (tocco - parte) * m.tocco else m.tocco + t.t - tocco
        } else (t.t - parte).coerceAtLeast(0f)
        return if (s >= m.durata) null else s
    }

    /** Quanta strada di lato ha fatto il corpo (0..1) ai secondi [s] della mossa: spinta, volo, poi l'erba lo frena. */
    fun strada(s: Float, tocco: Float): Float {
        val via = 0.08f
        if (s <= via) return 0f
        if (s < tocco) return AL_TOCCO * ((s - via) / (tocco - via)).pow(1.3f)
        val v = AL_TOCCO * 1.3f / (tocco - via)                      // stessa velocità del volo, poi attrito
        return 1f - (1f - AL_TOCCO) * exp(-(s - tocco) * v / (1f - AL_TOCCO))
    }
    private const val AL_TOCCO = 0.62f

    /** Era fuori dai pali e la palla lo scavalca (25/12): niente tuffo, corre all'indietro verso la porta e la guarda entrare. */
    fun scavalcato(t: ScenaTiro.Tiro): Boolean = t.tipo == TipoGol.Tipo.DA_CENTROCAMPO && t.esito == ScenaTiro.Esito.GOL
    private fun rincorre(t: ScenaTiro.Tiro): Pair<Float, Float> {
        val tot = (abs(t.portiereX - t.gkX) * Falso3D.LUNGHEZZA - 2f).coerceAtLeast(0f)
        val s = (minOf(t.t, t.volo) - 0.35f).coerceAtLeast(0f)                       // un attimo per capire, poi parte
        val fatti = (if (s < 0.6f) 5f * s * s else 1.8f + 6f * (s - 0.6f)).coerceAtMost(tot)
        val verso = if (t.portiereX > t.gkX) 1f else -1f
        return t.gkX + verso * fatti / Falso3D.LUNGHEZZA to t.gkY + (t.aY - t.gkY) * 0.5f * (if (tot > 0f) fatti / tot else 0f)
    }

    /** Tiro che esce largo: il portiere non si butta, fa due passi e lo accompagna con lo sguardo (24/12). */
    fun guarda(t: ScenaTiro.Tiro): Boolean = t.esito == ScenaTiro.Esito.FUORI && distanza(t) > 5.0f

    /**
     * Dove guarda il corpo (radianti, 0 = verso la porta di destra). Il tuffo va sempre lungo la linea di porta: con un tiro da posizione
     * defilata prima si girava verso il tiratore e si buttava fuori dalla porta, con la palla alle spalle (foto di Marco, 24/12).
     */
    fun direzione(t: ScenaTiro.Tiro): Float {
        val fronte = if (t.casa) kotlin.math.PI.toFloat() else 0f
        val alTiro = kotlin.math.atan2((t.daY - t.gkY) * Falso3D.LARGHEZZA, (t.daX - t.gkX) * Falso3D.LUNGHEZZA)
        var d = alTiro - fronte
        while (d > kotlin.math.PI) d -= 2f * kotlin.math.PI.toFloat()
        while (d < -kotlin.math.PI) d += 2f * kotlin.math.PI.toFloat()
        val massimo = if (!guarda(t) && mossa(t).lati) 0.30f else 1.1f
        return fronte + d.coerceIn(-massimo, massimo)
    }

    /** Da che parte: +1 verso y più grandi. */
    fun lato(t: ScenaTiro.Tiro): Float = if (t.aY >= t.gkY) 1f else -1f

    /** Dove sta il corpo (0..1 del campo). Un movimento solo, continuo, e alla fine resta dov'è caduto. */
    fun posizione(t: ScenaTiro.Tiro): Pair<Float, Float> {
        if (scavalcato(t)) return rincorre(t)
        if (guarda(t)) { val k = ((t.t - 0.15f) / 0.9f).coerceIn(0f, 1f); return t.gkX to t.gkY + lato(t) * 1.3f * k * k * (3f - 2f * k) / Falso3D.LARGHEZZA }
        val m = mossa(t); val s = secondi(t) ?: m.durata
        val l = lato(t); val d = lontano(t)
        val via = passi(t) * (t.t / parte(t).coerceAtLeast(0.05f)).coerceIn(0f, 1f).let { k -> k * k * (3f - 2f * k) }   // passetti laterali
        val alTocco = (if (t.esito == ScenaTiro.Esito.PARATA) (d - m.reach).coerceAtLeast(0f)
            else (d - m.reach - 0.45f - 0.6f * (1f - t.portiere.riflessi / 99f)).coerceIn(0f, 2.6f))         // non ci arriva
            .coerceAtMost(slancio(t))
        val fine = if (m.lati) (alTocco / AL_TOCCO).coerceAtLeast(if (m == Mossa.RIFLESSO) 0f else 0.5f) else d
        val f = strada(s, m.tocco)
        val avanti = (t.t / t.volo).coerceIn(0f, 1f).let { k -> k * k * (3f - 2f * k) }                       // in profondità ci va per tutto il volo della palla, non di scatto
        val x = t.gkX + (t.portiereX - t.gkX) * 0.5f * avanti
        return x to t.gkY + l * (via + fine * f) / Falso3D.LARGHEZZA
    }

    /** Palla fra le mani: (x, y, altezza in metri). Segue il corpo mentre striscia, poi la stringe al petto. */
    fun pallaInMano(t: ScenaTiro.Tiro): Triple<Float, Float, Float> {
        val m = mossa(t); val s = secondi(t) ?: m.durata; val (x, y) = posizione(t)
        fun passa(a: Float, b: Float, k: Float) = a + (b - a) * k.coerceIn(0f, 1f)
        val stringe = (s - 0.8f) / 0.5f; val su = (s - 1.45f) / 0.8f
        val di = if (m.lati) passa(passa(m.reach, 0.42f, stringe), 0.10f, su) else 0f
        val z = if (m.lati) passa(0.16f, 1.05f, su) else passa(0.9f, 1.15f, s / 0.4f)
        val dentro = (if (t.casa) -1f else 1f) * (if (m.lati) passa(0.06f, 0.32f, su) else 0.34f) / Falso3D.LUNGHEZZA
        return Triple(x + dentro, y + lato(t) * di / Falso3D.LARGHEZZA, z)
    }

    /** Palla respinta: rimbalza via di lato e verso il fondo per 0,9 secondi. ([x], [y], metri da terra). */
    fun pallaRespinta(t: ScenaTiro.Tiro): Triple<Float, Float, Float> {
        val s = (t.t - t.volo).coerceIn(0f, 0.9f); val f = 1f - exp(-s * 2.2f)
        val fuori = if (t.casa) 1f else -1f
        return Triple(t.aX + fuori * (0.004f + 0.030f * f) - fuori * 0.004f, t.aY + lato(t) * 0.17f * f, abs(kotlin.math.sin(s * 5.2f)) * 1.3f * (1f - s * 0.8f))
    }

    /** Tiro fuori: a volte di un soffio, a volte largo (prima usciva sempre nello stesso punto, sei metri oltre il palo). */
    fun variaFuori(aY: Float, seme: Long): Float { val r = Math.floorMod(seme * 41L + 17L, 100L) / 100f; return 0.5f + (if (aY >= 0.5f) 1f else -1f) * (0.064f + 0.075f * r * r) }

    /** Punto di arrivo di una parata: non sempre nello stesso angolo (prima erano tutte uguali). [seme] fisso per il tiro. */
    fun variaParata(aY: Float, seme: Long): Float = 0.5f + (aY - 0.5f) * (0.12f + 0.98f * Math.floorMod(seme * 37L + 11L, 100L) / 100f)
}
