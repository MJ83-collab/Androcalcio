package it.androcalcio.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Cappellino rosso di Biagio (28/12): sempre, a volte (un avvio sì e uno no) o mai. Vale per tutti e due gli stili, il ritratto e la leccata. */
object Cappellino {
    const val SEMPRE = 0
    const val A_VOLTE = 1
    const val MAI = 2
    var scelta by mutableStateOf(A_VOLTE)
        private set
    private var turno by mutableStateOf(true)
    val addosso get() = scelta == SEMPRE || (scelta == A_VOLTE && turno)

    fun carica(ctx: Context) {
        val p = ctx.getSharedPreferences("androcalcio", 0)
        scelta = p.getInt("biagio_cappellino", A_VOLTE); turno = !p.getBoolean("biagio_cappellino_turno", true)
        p.edit().putBoolean("biagio_cappellino_turno", turno).apply()
        it.androcalcio.ui.components.BiagioFigure.cappellino = addosso
    }
    fun imposta(ctx: Context, v: Int) {
        scelta = v; ctx.getSharedPreferences("androcalcio", 0).edit().putInt("biagio_cappellino", v).apply()
        it.androcalcio.ui.components.BiagioFigure.cappellino = addosso
    }
}
