package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.roundToInt

/**
 * Chi subisce il gol (23/12 sera, richiesta di Marco): ognuno reagisce secondo carattere, determinazione, freddezza, autocontrollo e morale.
 * C'è chi si dispera, chi si arrabbia, chi prende per un braccio i compagni. La squadra intera si scuote o si smarrisce per una decina di minuti;
 * allenatore e vice possono spronarla. Vale nelle partite giocate dal vivo, per tutte e due le squadre.
 */
object ReazioneGol {
    /** [mossa] = movimento di assets/k83. [su] = reagisce, non si abbatte. */
    enum class Modo(val mossa: String, val su: Boolean) {
        CAPELLI("capelli", false), FIANCHI("fianchi", false), PIEGATO("piegato", false), GINOCCHIA("ginocchia", false), SEDUTO("seduto_gol", false),
        RABBIA("rabbia", true), PROTESTA("protesta", false), APPLAUSO("applauso", true), INCITA("incita", true), INDICA("indica", true), CONSOLA("consola", true)
    }

    /** Forza d'animo 0..100: determinazione, freddezza e morale; il carattere sposta. */
    fun animo(p: Player, mente: IntArray): Int {
        val base = mente[Mente.Attr.DET.ordinal] * 0.45 + mente[Mente.Attr.FRE.ordinal] * 0.2 + p.morale * 0.35
        val c = when (Personalita.tipo(p)) { Personalita.Tipo.LEADER -> 10; Personalita.Tipo.FEDELE -> 6; Personalita.Tipo.PROFESSIONISTA -> 3
            Personalita.Tipo.AMBIZIOSO -> 2; Personalita.Tipo.MERCENARIO -> -6; Personalita.Tipo.SENSIBILE -> -12 }
        return (base + c).roundToInt().coerceIn(0, 100)
    }

    /** Reazione di un giocatore. [seme] fisso per il gol; [capitano] e chi ha leadership sprona gli altri. */
    fun modo(p: Player, mente: IntArray, capitano: Boolean, sotto: Int, seme: Int): Modo {
        val a = animo(p, mente) - (sotto - 1).coerceIn(0, 4) * 6          // sotto di tanti gol ci si abbatte di più
        val lead = mente[Mente.Attr.LEA.ordinal] + (if (capitano) 20 else 0); val calma = mente[Mente.Attr.AUT.ordinal]
        val r = Math.floorMod(p.id * 37L + seme * 101L, 100L).toInt()
        if (p.role == "P") return when { a >= 62 -> if (r < 50) Modo.RABBIA else Modo.INCITA; a >= 45 -> if (r < 60) Modo.FIANCHI else Modo.CAPELLI; else -> Modo.SEDUTO }
        return when {
            lead >= 70 && a >= 50 -> when { r < 35 -> Modo.INCITA; r < 65 -> Modo.APPLAUSO; r < 85 -> Modo.INDICA; else -> Modo.CONSOLA }
            calma < 38 && r < 55 -> if (a >= 48) Modo.RABBIA else Modo.PROTESTA
            a >= 60 -> when { r < 40 -> Modo.INDICA; r < 75 -> Modo.APPLAUSO; else -> Modo.RABBIA }
            a >= 45 -> if (r < 60) Modo.FIANCHI else Modo.CAPELLI
            else -> when { r < 40 -> Modo.CAPELLI; r < 75 -> Modo.PIEGATO; else -> Modo.GINOCCHIA }
        }
    }

    /** Chi va verso il centrocampo a chiamare i compagni: il più determinato fra chi reagisce. null = nessuno se la sente. */
    fun trascinatore(xi: List<Player>, mente: (Player) -> IntArray): Player? = xi.filter { it.role != "P" }
        .maxByOrNull { animo(it, mente(it)) + mente(it)[Mente.Attr.LEA.ordinal] * 0.6 }?.takeIf { animo(it, mente(it)) >= 48 }

    /** Minuti in cui il gol subito pesa. */
    const val MINUTI = 12

    /**
     * Scossa della squadra da -1 (smarrita) a +1 (furiosa). 0 = squadra media. [vice] e [allenatore] 0..99 (50 = nella norma).
     * Conta la media dei giocatori in campo, più il migliore trascinatore; ogni gol di distacco in più pesa.
     */
    fun scossa(xi: List<Player>, mente: (Player) -> IntArray, sotto: Int, allenatore: Int, vice: Int): Double {
        if (xi.isEmpty()) return 0.0
        val media = xi.map { animo(it, mente(it)) }.average()
        val leader = xi.maxOf { mente(it)[Mente.Attr.LEA.ordinal] }
        val v = (media - 60) / 22.0 + (leader - 82) / 90.0 + (allenatore - 50) / 160.0 + (vice - 50) / 220.0 - (sotto - 1).coerceIn(0, 4) * 0.18
        return v.coerceIn(-1.0, 1.0)
    }

    /** Fattore sulle occasioni create, [passati] minuti dopo il gol: al massimo ±9%, poi svanisce. */
    fun attacco(scossa: Double, passati: Int): Double = if (passati !in 0..MINUTI) 1.0 else 1.0 + 0.09 * scossa * (1.0 - passati / (MINUTI + 1.0))
    /** Fattore sulle occasioni concesse: chi è smarrito ne concede di più. */
    fun subito(scossa: Double, passati: Int): Double = if (passati !in 0..MINUTI) 1.0 else 1.0 - 0.06 * scossa * (1.0 - passati / (MINUTI + 1.0))

    /** Quanto aiuta l'urlo "Reagite!" dopo un gol subito: funziona di più con una squadra abbattuta e un buon allenatore. */
    fun sprono(scossa: Double, allenatore: Int): Double = (scossa + 0.35 + (1.0 - scossa) * 0.12 + (allenatore - 50) / 250.0).coerceIn(-1.0, 1.0)

    fun etichetta(s: Double): String = when { s > 0.45 -> "furiosa"; s > 0.12 -> "carica"; s > -0.12 -> "concentrata"; s > -0.45 -> "scossa"; else -> "smarrita" }

    /** Frase per la telecronaca. [trascina] = cognome di chi sprona i compagni. */
    fun frase(squadra: String, s: Double, trascina: String?): String = when {
        s > 0.12 && trascina != null -> "$squadra reagisce: $trascina chiama i compagni, si riparte subito"
        s > 0.12 -> "$squadra non ci sta: teste alte e palla al centro"
        s > -0.12 -> "$squadra resta in partita, senza perdere la calma"
        s > -0.45 -> "$squadra accusa il colpo: qualcuno guarda per terra"
        else -> "$squadra è smarrita: mani nei capelli e silenzio"
    }
    fun fraseVice(squadra: String, vice: Int): String = if (vice >= 65) "Il vice di $squadra è in piedi: urla, batte le mani, li rimette in riga" else "Il vice di $squadra prova a scuotere i suoi dalla panchina"
}
