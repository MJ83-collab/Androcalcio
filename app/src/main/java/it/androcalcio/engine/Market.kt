package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.abs

sealed class OfferResult {
    data class Accepted(val msg: String) : OfferResult()
    data class Rejected(val msg: String) : OfferResult()
    data class Counter(val player: Player, val price: Long, val wage: Long = 0L, val years: Int = 3) : OfferResult()
    /** Il club è d'accordo sul prezzo ma il giocatore chiede un ingaggio diverso. */
    data class WageCounter(val player: Player, val price: Long, val wage: Long, val years: Int) : OfferResult()
    /** Il club valuterà la proposta: la risposta arriva alla prossima giornata. */
    data class Pending(val msg: String) : OfferResult()
}

object Market {
    const val MAX_SQUAD = 30
    const val MIN_SQUAD = 15
    /** Club fittizio dei giocatori svincolati: nessun contratto, trattativa solo col giocatore. */
    const val SVINCOLATO_ID = 0L

    /** Moltiplicatore di valore per età (giovani più cari, over 32 molto meno). */
    fun ageFactor(age: Int): Double = when {
        age < 22 -> 1.3
        age < 26 -> 1.15
        age < 30 -> 1.0
        age < 32 -> 0.7
        age < 34 -> 0.45
        else -> 0.25
    }

    /** Valore di mercato di un giocatore di quel livello a 26-29 anni, scala reale:
     *  60 ≈ 0,6 M · 70 ≈ 4 M · 75 ≈ 10 M · 80 ≈ 25 M · 85 ≈ 62 M · 90 ≈ 153 M (+20% per punto). */
    /** Scala del 27/12: 55 vale quanto prima il 70. Oltre il tetto dei giocatori normali (icone e Gabriele) il prezzo sale piu' piano. */
    fun valueAt(level: Int): Double = 4_000_000.0 * Math.pow(1.2, (minOf(level, Scala.TETTO) - 55).toDouble()) * Math.pow(1.06, (level - Scala.TETTO).coerceAtLeast(0).toDouble())

    /** Media dei voti recenti (ultimi 5) per giocatore, riempita dal gioco: chi non ha voti non ha correzione. */
    val formaMedia = java.util.concurrent.ConcurrentHashMap<Long, Double>()

    /** Ultimi voti (in decimi, separati da virgola) di ogni giocatore: stessa stringa salvata nel database. */
    val formaVoti = java.util.concurrent.ConcurrentHashMap<Long, String>()

    /** Aggiunge un voto alla memoria (ultimi 5) e aggiorna la media usata dal prezzo. Restituisce la stringa nuova. */
    fun registraVoto(id: Long, voto: Double, salvata: String? = null): String {
        val nuova = Forma.aggiungi(formaVoti[id] ?: salvata, voto)
        formaVoti[id] = nuova
        Forma.media(Forma.leggi(nuova))?.let { formaMedia[id] = it }
        return nuova
    }

    /** Correzione del prezzo per le prestazioni: da -20% (media 5,5 o meno) a +20% (media 7,0 o più), lineare in mezzo. */
    fun fattoreForma(media: Double?): Double =
        if (media == null) 1.0 else 0.8 + 0.4 * ((media - 5.5) / 1.5).coerceIn(0.0, 1.0)

    /** Correzione per contratto in scadenza: 1 anno -35%, 2 anni -15%. */
    fun fattoreContratto(anni: Int): Double = when {
        anni <= 1 -> 0.65
        anni == 2 -> 0.85
        else -> 1.0
    }

    /** Correzione per infortunio in corso: -25%. */
    fun fattoreInfortunio(p: Player): Double = if (p.injuredRounds > 0) 0.75 else 1.0

    /** Valore base: livello attuale, per i giovani conta metà del potenziale, poi l'età (senza correzioni). */
    fun valoreBase(p: Player): Long {
        val level = if (p.age < 24) p.overall + (p.potential - p.overall).coerceAtLeast(0) / 2 else p.overall
        return (valueAt(level) * ageFactor(p.age)).toLong()
    }

    /** Valore di mercato alla FM: valore base per livello ed età, poi voti recenti, contratto e infortunio. */
    fun value(p: Player): Long {
        val f = fattoreForma(formaMedia[p.id]) * fattoreContratto(p.contract) * fattoreInfortunio(p)
        val v = (valoreBase(p) * f).toLong().coerceAtLeast(50_000L)
        return if (v >= 1_000_000L) v / 100_000L * 100_000L else v / 10_000L * 10_000L
    }

    /** Richiesta del club venditore: tra 95% e 125% del valore, fissa per ogni giocatore. */
    fun demand(p: Player): Long {
        val f = 0.95 + (abs(p.id.hashCode()) % 31) / 100.0
        return ((value(p) * f).toLong() / 10_000L) * 10_000L
    }

    /** Prezzo che il club chiede alla tua squadra: la richiesta fissa, scontata dalla reputazione dell'allenatore.
     *  Lo usano sia la trattativa sia la risposta del club alla giornata dopo (devono coincidere). */
    fun richiestaClub(p: Player, reputazione: Int): Long = (demand(p) * Allenatori.scontoClub(reputazione) * IdeeStaff.fattoreAffari()).toLong()

    /** Ingaggio annuo realistico alla FM: ~8% del valore di mercato di quel livello (80 ≈ 2 M, 85 ≈ 5 M, 90 ≈ 12 M). */
    fun wageAt(level: Int, age: Int = 27): Long {
        val f = if (age < 24 || age > 32) 0.8 else 1.0
        // 8% del valore di mercato (stessa età del valore, così over 30 non pagano stelle da valore pieno), con un minimo per livello
        val valoreEta = valueAt(level) * ageFactor(age)
        val w = maxOf(0.08 * valoreEta, (level - 25).coerceAtLeast(0) * Economia.INGAGGIO_MINIMO_PER_LIVELLO.toDouble()).times(f).toLong().coerceAtLeast(30_000L)
        return if (w >= 1_000_000L) w / 50_000L * 50_000L else w / 10_000L * 10_000L
    }

    /** Fascino della squadra per il giocatore (0..1): forza relativa, reputazione dell'allenatore, fiducia, tifosi, clima. */
    fun appeal(p: Player, buyerStrength: Int, rep: Int, fiducia: Int, tifosi: Int, clima: Int): Double {
        val rel = (0.5 + (buyerStrength - p.overall) / 12.0).coerceIn(0.0, 1.0)
        val a = 0.4 * rel + 0.2 * rep / 100 + 0.15 * fiducia / 100 + 0.1 * tifosi / 100 + 0.15 * clima / 100
        return (a + if (p.age >= 30) 0.15 else 0.0).coerceIn(0.0, 1.0)   // dai 30 anni accettano più facilmente
    }

    /** Le stelle (65+) sotto i 30 anni rifiutano squadre deboli o poco prestigiose. */
    fun refuses(p: Player, buyerStrength: Int, appeal: Double): Boolean =
        p.overall >= 65 && p.age < 30 && (buyerStrength < p.overall - 4 || appeal < 0.35)

    /** Giornate di indisponibilità dopo tre risposte negative: più il giocatore vale, più dura; con morale bassa dura meno. Max 38 (un anno). */
    fun cooldown(p: Player): Int = ((8 + (p.overall + Scala.PUNTI) / 3) * (if (p.morale < 40) 0.6 else 1.0)).toInt().coerceIn(1, 38)

    /** Quota dell'ingaggio chiesto che il giocatore accetta: con morale bassa accetta più facilmente. */
    fun tolleranza(p: Player): Double = if (p.morale < 40) 0.95 else 0.9

    /** Ingaggio annuo chiesto: base × (1,30 − 0,45 × fascino); durata sgradita = +10%. */
    fun askedWage(p: Player, appeal: Double, years: Int): Long {
        var w = wageAt(p.overall, p.age) * (1.30 - 0.45 * appeal)
        if (p.age >= 31 && years > 2) w *= 1.10
        if (p.age < 24 && years < 3) w *= 1.10
        return (w.toLong() / 10_000L) * 10_000L
    }
}
