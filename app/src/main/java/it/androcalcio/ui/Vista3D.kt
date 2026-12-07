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

/** Qualità grafica del 3D (0 bassa, 1 media, 2 alta): sul telefono lento si toglie il superfluo. Si ricorda. */
object Grafica {
    var livello by mutableStateOf(2)
        private set
    fun carica(ctx: Context) { livello = ctx.getSharedPreferences("androcalcio", 0).getInt("grafica", 2).coerceIn(0, 2) }
    fun imposta(ctx: Context, v: Int) {
        livello = v.coerceIn(0, 2)
        ctx.getSharedPreferences("androcalcio", 0).edit().putInt("grafica", livello).apply()
    }
}
