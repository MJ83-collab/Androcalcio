package it.androcalcio.ui

import it.androcalcio.engine.GestionalePro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TraduzioniProTest {
    private fun traduce(s: String) = Traduzioni.en(s)

    @Test fun nomiDelMotoreTradotti() {
        val testi = GestionalePro.Fascia.values().map { it.nome } +
            GestionalePro.Carico.values().map { it.nome } +
            GestionalePro.Piano.values().flatMap { listOf(it.nome, it.nota) } +
            GestionalePro.Evento.values().map { it.nome } +
            GestionalePro.PROMESSE_POSSIBILI.map { it.first } +
            GestionalePro.Discorso.values().map { "${it.nome} · ${it.nota}" } +
            GestionalePro.reazioni(80) + GestionalePro.reazioni(60) + GestionalePro.reazioni(40) + GestionalePro.reazioni(10) +
            GestionalePro.interesseNazionali(100, 5, 5).flatMap { listOf(it.nazione, it.motivo) }
        testi.forEach { assertNotEquals("Manca la traduzione di: $it", it, traduce(it)) }
    }

    @Test fun modelliConNumeriENomi() {
        assertEquals("Shots 12 · xG 3.4", traduce("Tiri 12 · xG 3.4"))
        assertEquals("Mario Rossi · fitness 85%", traduce("Mario Rossi · cond. 85%"))
        assertEquals("By matchday 12", traduce("Entro la giornata 12"))
        assertEquals("Speech worked: the team comes back fired up (morale +3).", traduce("Discorso riuscito: la squadra rientra carica (morale +3)."))
        assertEquals("Wrong speech: the players are left stunned (morale -2).", traduce("Discorso sbagliato: i giocatori restano storditi (morale -2)."))
        assertEquals("Promise made to the press: \"We will finish in the top 5\" by matchday 20.",
            traduce("Promessa fatta alla stampa: \"Finiremo nei primi 5\" entro la giornata 20."))
        assertEquals("Cost €10k · estimated profit €5k · stadium too small", traduce("Costo €10k · utile stimato €5k · stadio troppo piccolo"))
    }

    @Test fun consiglioDelVice() {
        val uno = GestionalePro.consiglioVice(listOf("Difesa lenta: x"))
        assertEquals("Your assistant advises: slow defence is the point to push on.", traduce(uno))
        val due = GestionalePro.consiglioVice(listOf("Difesa lenta: x", "Morale basso: y"))
        assertEquals("Your assistant advises focusing on two things: slow defence and low morale.", traduce(due))
    }

    @Test fun puntiDebboliTradotti() {
        val xi = (1..11).map { i ->
            it.androcalcio.data.Player(id = i.toLong(), teamId = 1, name = "G$i", role = when { i == 1 -> "P"; i <= 5 -> "D"; i <= 8 -> "C"; else -> "A" },
                age = 33, overall = 60, potential = 60, salary = 1L, nationality = "Italia", ve = 40, gm = 40, en = 40, fi = 40, re = 40, morale = 30)
        }
        GestionalePro.puntiDeboli(xi).forEach { assertNotEquals("Manca: $it", it, traduce(it)) }
    }
}
