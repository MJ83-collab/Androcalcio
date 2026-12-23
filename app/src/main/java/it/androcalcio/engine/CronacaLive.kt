package it.androcalcio.engine

import kotlin.random.Random

/**
 * Lavoro 110 (Marco 14/12: "telecronaca scritta sincronizzata con l'azione"): frasi brevi che seguono la palla mentre
 * l'azione si svolge in campo (chi la tiene, a chi la passa, dove si trova, il tiro). L'esito (gol, parata, fuori) arriva
 * dopo, con il testo dell'episodio, quando la palla ha finito il tragitto. Solo testo: non cambia mai la partita.
 */
object CronacaLive {
    /** Zona del campo per chi attacca: la squadra di casa attacca verso x = 1. */
    fun zona(x: Float, y: Float, casa: Boolean): String {
        val avanti = if (casa) x else 1f - x
        val lato = when { y < 0.28f -> if (casa) " sulla sinistra" else " sulla destra"; y > 0.72f -> if (casa) " sulla destra" else " sulla sinistra"; else -> "" }
        return when {
            avanti < 0.3f -> "nella propria metà$lato"
            avanti < 0.55f -> "a centrocampo$lato"
            avanti < 0.78f -> "sulla trequarti$lato"
            else -> if (lato.isEmpty()) "al limite dell'area" else "vicino all'area,$lato"
        }
    }

    private val PASSAGGIO = listOf("{a} per {b}", "{a} serve {b}", "{a} cerca {b}... trovato!", "Scambio tra {a} e {b}",
        "{a} allarga per {b}", "Palla di {a} per {b}", "{a} appoggia su {b}", "Verticale di {a} per {b}!")
    private val CONDUZIONE = listOf("{b} {z}", "{b} avanza {z}", "{b} porta palla {z}", "{b} alza la testa {z}", "{b} prova a saltare l'uomo {z}")
    private val RECUPERO = listOf("Recupera {b}!", "Intercetta {b}", "Palla rubata da {b}!", "{b} anticipa tutti", "Chiusura di {b}, si riparte")
    private val TIRO = listOf("{a} calcia!", "Tiro di {a}!", "{a} ci prova!", "{a} carica il destro!", "{a} conclude... ", "Va al tiro {a}!")
    private val TESTA = listOf("Colpo di testa di {a}!", "{a} di testa!", "Stacco di {a}!")

    /**
     * Frase quando la palla cambia padrone. [prima] = chi l'aveva (null se nessuno); [stessaSquadra] = passaggio riuscito.
     * Ogni tanto aggiunge la zona per far capire dove si gioca.
     */
    fun possesso(prima: String?, ora: String, stessaSquadra: Boolean, zona: String, rng: Random): String {
        val base = when {
            prima == null -> CONDUZIONE.random(rng)
            stessaSquadra -> PASSAGGIO.random(rng)
            else -> RECUPERO.random(rng)
        }
        val t = base.replace("{a}", prima ?: "").replace("{b}", ora).replace("{z}", zona)
        return if (!base.contains("{z}") && rng.nextInt(3) == 0) "$t, $zona" else t
    }

    fun tiro(chi: String, diTesta: Boolean, rng: Random): String = (if (diTesta) TESTA else TIRO).random(rng).replace("{a}", chi).trim()

    /** Cognome (o nome intero se è una parola sola) per tenere le frasi corte. */
    fun corto(nome: String): String = nome.trim().substringAfterLast(' ').ifBlank { nome }
}
