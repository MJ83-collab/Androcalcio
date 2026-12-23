package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.math.PI
import kotlin.math.sin

/**
 * Clip 3D dello scouting (miglioria 2, 07/12): l'osservatore porta un filmato di 6 secondi con il punto forte del
 * giocatore (tiro, dribbling, passaggio, testa, velocità, contrasto o parata). Solo scena: calcoli puri e ripetibili.
 * Coordinate del campo 0..1 (x verso la porta di destra); il protagonista attacca sempre verso destra.
 */
object ClipScout {
    enum class Abilita(val nome: String, val sigla: String) {
        TIRO("Tiro da fuori", "TI"), FINALIZZAZIONE("Freddezza sotto porta", "FI"), DRIBBLING("Dribbling", "DR"),
        PASSAGGIO("Passaggio filtrante", "PA"), TESTA("Gioco aereo", "QU"), VELOCITA("Velocità", "VE"),
        CONTRASTO("Contrasto", "EN"), PARATA("Parata", "GM")
    }

    const val DURATA = 6f

    /** Il punto forte: il parametro più alto tra quelli che contano per il ruolo. */
    fun abilita(p: Player): Pair<Abilita, Int> {
        if (p.role == "P") return Abilita.PARATA to p.gm
        val c = buildList {
            add(Abilita.TIRO to p.ti); add(Abilita.FINALIZZAZIONE to p.fi); add(Abilita.DRIBBLING to p.dr)
            add(Abilita.PASSAGGIO to p.pa); add(Abilita.VELOCITA to p.ve)
            add(Abilita.TESTA to ((p.qu + Fisico.altezza(p) - 150) / 2).coerceIn(1, 99))
            add(Abilita.CONTRASTO to p.en + if (p.role == "D") 6 else 0)   // per i difensori il contrasto conta di più
            if (p.role == "D") { add(Abilita.TESTA to ((p.qu + Fisico.altezza(p) - 150) / 2 + 4).coerceIn(1, 99)) }
        }
        return c.maxBy { it.second }
    }

    /** Un attore della scena: posizione, gesto forzato (null = corsa normale) e avanzamento del gesto. */
    data class Attore(val x: Float, val y: Float, val gesto: Animazioni.Gesto? = null, val k: Float = 0f, val lato: Float = 1f)

    /** Fotogramma: protagonista, avversario, portiere avversario, compagno (passaggio), palla (x, y, quota 0..1). */
    data class Fotogramma(val io: Attore, val rivale: Attore, val portiere: Attore, val compagno: Attore,
                          val bx: Float, val by: Float, val bz: Float, val rete: Float = 0f, val scritta: String? = null)

    private fun lerp(a: Float, b: Float, k: Float) = a + (b - a) * k.coerceIn(0f, 1f)
    private fun fase(t: Float, da: Float, a: Float) = ((t - da) / (a - da)).coerceIn(0f, 1f)
    private fun arco(k: Float) = sin(PI.toFloat() * k.coerceIn(0f, 1f)).coerceAtLeast(0f)   // sin(π) in Float è appena sotto 0

    /** La scena al secondo [t] (0..DURATA, poi ricomincia). */
    fun fotogramma(a: Abilita, t0: Float): Fotogramma {
        val t = ((t0 % DURATA) + DURATA) % DURATA
        val gk = Attore(0.985f, 0.5f)
        return when (a) {
            Abilita.TIRO -> {
                // Conduce fino ai 25 metri e calcia forte all'incrocio
                val c = fase(t, 0f, 2f); val v = fase(t, 2.2f, 3.0f)
                val io = Attore(lerp(0.6f, 0.75f, c), 0.45f, if (t in 1.75f..2.6f) Animazioni.Gesto.CALCIO else null, fase(t, 1.75f, 2.6f))
                val bx = if (t < 2.2f) io.x + 0.008f else lerp(0.758f, 1.01f, v)
                val by = if (t < 2.2f) io.y else lerp(0.45f, 0.53f, v)
                Fotogramma(io, Attore(lerp(0.85f, 0.8f, c), 0.5f), Attore(0.985f, lerp(0.5f, 0.53f, v), if (t > 2.4f) Animazioni.Gesto.TUFFO else null, (t - 2.4f).coerceAtLeast(0f), 1f),
                    Attore(0.62f, 0.75f), bx, by, if (t < 2.2f) 0f else 0.35f * arco(v * 0.9f), if (v >= 1f) 0.8f else 0f, if (t > 3f) "GOL!" else null)
            }
            Abilita.FINALIZZAZIONE -> {
                // Riceve in area, controllo e piatto sul palo lontano a portiere spiazzato
                val r = fase(t, 0f, 1.2f); val v = fase(t, 1.9f, 2.4f)
                val io = Attore(lerp(0.84f, 0.89f, fase(t, 0.6f, 1.6f)), 0.42f,
                    when { t in 1.1f..1.5f -> Animazioni.Gesto.CONTROLLO; t in 1.6f..2.3f -> Animazioni.Gesto.CALCIO; else -> null },
                    if (t < 1.6f) fase(t, 1.1f, 1.5f) else fase(t, 1.6f, 2.3f))
                val bx = when { t < 1.2f -> lerp(0.7f, io.x, r); t < 1.9f -> io.x + 0.006f; else -> lerp(io.x + 0.006f, 1.01f, v) }
                val by = when { t < 1.2f -> lerp(0.75f, io.y, r); t < 1.9f -> io.y; else -> lerp(io.y, 0.535f, v) }
                Fotogramma(io, Attore(0.87f, lerp(0.55f, 0.47f, r)), Attore(0.985f, lerp(0.5f, 0.45f, fase(t, 1.5f, 2f))),
                    Attore(0.7f, 0.75f, if (t < 0.4f) Animazioni.Gesto.PASSAGGIO else null, fase(t, 0f, 0.4f)),
                    bx, by, 0f, if (v >= 1f) 0.8f else 0f, if (t > 2.5f) "GOL!" else null)
            }
            Abilita.DRIBBLING -> {
                // Punta il difensore, finta, lo salta (il difensore va a terra) e riparte
                val c = fase(t, 0f, 4f)
                val io = Attore(lerp(0.55f, 0.8f, c), 0.5f + 0.06f * arco(fase(t, 1.4f, 2.6f)))
                val saltato = t > 1.9f
                val riv = Attore(0.7f, if (saltato) 0.5f else lerp(0.5f, 0.5f, 0f),
                    if (t in 1.6f..3.2f) Animazioni.Gesto.SCIVOLATA else null, fase(t, 1.6f, 3.2f))
                Fotogramma(io, riv, gk, Attore(0.6f, 0.2f), io.x + 0.008f, io.y, 0f, 0f, if (t in 2f..3.5f) "DRIBBLING" else null)
            }
            Abilita.PASSAGGIO -> {
                // Filtrante tra due difensori per il compagno che scatta alle spalle
                val v = fase(t, 1.5f, 2.6f)
                val io = Attore(lerp(0.55f, 0.6f, fase(t, 0f, 1.2f)), 0.5f, if (t in 1.1f..1.8f) Animazioni.Gesto.PASSAGGIO else null, fase(t, 1.1f, 1.8f))
                val comp = Attore(lerp(0.68f, 0.86f, fase(t, 0.8f, 2.8f)), lerp(0.3f, 0.42f, fase(t, 0.8f, 2.8f)),
                    if (t in 2.6f..3f) Animazioni.Gesto.CONTROLLO else null, fase(t, 2.6f, 3f))
                val bx = if (t < 1.5f) io.x + 0.008f else if (t < 2.7f) lerp(0.608f, 0.86f, v) else comp.x + 0.008f
                val by = if (t < 1.5f) io.y else if (t < 2.7f) lerp(0.5f, 0.42f, v) else comp.y
                Fotogramma(io, Attore(0.74f, 0.47f), gk, comp, bx, by, 0f, 0f, if (t > 2.7f) "ASSIST" else null)
            }
            Abilita.TESTA -> {
                // Cross dalla destra, stacco più in alto di tutti, colpo di testa sotto la traversa
                val v = fase(t, 0.3f, 1.8f); val h = fase(t, 1.9f, 2.4f)
                val io = Attore(0.9f, 0.47f, if (t in 1.4f..2.2f) Animazioni.Gesto.TESTA else null, fase(t, 1.4f, 2.2f))
                val bx = if (t < 1.9f) lerp(0.95f, 0.9f, v) else lerp(0.9f, 1.01f, h)
                val by = if (t < 1.9f) lerp(0.9f, 0.47f, v) else lerp(0.47f, 0.54f, h)
                val bz = if (t < 1.9f) 0.38f * v + 0.6f * arco(v) * (1f - v) else lerp(0.38f, 0.3f, h)
                Fotogramma(io, Attore(0.905f, 0.5f, if (t in 1.45f..2.2f) Animazioni.Gesto.TESTA else null, fase(t, 1.45f, 2.2f)),
                    Attore(0.985f, lerp(0.5f, 0.56f, h), if (t > 2f) Animazioni.Gesto.TUFFO else null, (t - 2f).coerceAtLeast(0f), 1f),
                    Attore(0.95f, 0.9f, if (t < 0.6f) Animazioni.Gesto.CALCIO else null, fase(t, 0f, 0.6f)),
                    bx, by, bz, if (h >= 1f) 0.8f else 0f, if (t > 2.5f) "GOL DI TESTA!" else null)
            }
            Abilita.VELOCITA -> {
                // Palla lunga in profondità: brucia il difensore nello scatto
                val c = fase(t, 0.5f, 3.5f)
                val io = Attore(lerp(0.5f, 0.85f, c), 0.55f)
                val riv = Attore(lerp(0.56f, 0.76f, c), 0.5f)
                val bx = if (t < 0.5f) 0.45f else if (t < 2.5f) lerp(0.45f, 0.78f, fase(t, 0.5f, 2.5f)) else io.x + 0.008f
                Fotogramma(io, riv, gk, Attore(0.42f, 0.5f, if (t < 0.6f) Animazioni.Gesto.CALCIO else null, fase(t, 0f, 0.6f)),
                    bx, if (t < 2.5f) 0.55f else io.y, if (t in 0.5f..2.5f) 0.25f * arco(fase(t, 0.5f, 2.5f)) else 0f, 0f, if (t > 2.6f) "BRUCIATO!" else null)
            }
            Abilita.CONTRASTO -> {
                // L'attaccante avversario arriva palla al piede: entrata pulita e palla rubata
                val c = fase(t, 0f, 2f)
                val riv = Attore(lerp(0.75f, 0.6f, c), 0.5f, if (t in 2.1f..3.1f) Animazioni.Gesto.INCIAMPO else null, fase(t, 2.1f, 3.1f))
                val io = Attore(lerp(0.5f, 0.585f, c), 0.51f, if (t in 1.5f..2.4f) Animazioni.Gesto.CONTRASTO else null, fase(t, 1.5f, 2.4f))
                val bx = if (t < 2f) riv.x - 0.008f else lerp(0.592f, 0.5f, fase(t, 2f, 3f))
                Fotogramma(io, riv, Attore(0.015f, 0.5f), Attore(0.45f, 0.3f), bx, 0.5f, 0f, 0f, if (t > 2.2f) "PALLA RUBATA" else null)
            }
            Abilita.PARATA -> {
                // Tiro all'angolino: tuffo e palla tolta dal palo
                val v = fase(t, 1.2f, 1.9f)
                val io = Attore(0.985f, lerp(0.5f, 0.55f, v), if (t > 1.3f) Animazioni.Gesto.TUFFO else null, (t - 1.3f).coerceAtLeast(0f), 1f)
                val bx = if (t < 1.2f) 0.8f else if (t < 1.9f) lerp(0.8f, 0.98f, v) else lerp(0.98f, 0.94f, fase(t, 1.9f, 2.6f))
                val by = if (t < 1.9f) lerp(0.45f, 0.56f, v) else lerp(0.56f, 0.7f, fase(t, 1.9f, 2.6f))
                Fotogramma(io, Attore(0.79f, 0.45f, if (t in 0.6f..1.4f) Animazioni.Gesto.CALCIO else null, fase(t, 0.6f, 1.4f)), Attore(0.5f, 0.5f),
                    Attore(0.9f, 0.3f), bx, by, if (t < 1.9f) 0.15f * arco(v) else 0f, 0f, if (t > 2f) "PARATA!" else null)
            }
        }
    }
}
