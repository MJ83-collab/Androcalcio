package it.androcalcio.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Vista della partita dal vivo (lavoro 7): 2D o falso 3D. Si può cambiare anche durante la partita e si ricorda. */
object Vista3D {
    var attiva by mutableStateOf(false)
        private set

    fun carica(ctx: Context) { attiva = ctx.getSharedPreferences("androcalcio", 0).getBoolean("vista_3d", false) }

    fun imposta(ctx: Context, v: Boolean) {
        attiva = v
        ctx.getSharedPreferences("androcalcio", 0).edit().putBoolean("vista_3d", v).apply()
    }
}
