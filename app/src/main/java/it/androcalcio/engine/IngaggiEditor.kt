package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Staff

/** Editor (Marco 09/12): porta a 1 gli ingaggi dei giocatori e dello staff della squadra selezionata. */
object IngaggiEditor {
    const val VALORE = 1L

    /** Solo chi ha un ingaggio diverso da [VALORE]: niente scritture inutili. */
    fun giocatori(l: List<Player>): List<Player> = l.filter { it.salary != VALORE }.map { it.copy(salary = VALORE) }
    fun staff(l: List<Staff>): List<Staff> = l.filter { it.salary != VALORE }.map { it.copy(salary = VALORE) }
}
