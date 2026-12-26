package it.androcalcio.engine

import kotlin.random.Random

/**
 * Foto di squadra sempre diverse (26/12, richiesta di Marco): cinque davanti, cinque dietro e il portiere a un lato.
 * [seme] cambia a ogni partita: decide lo schema, chi abbraccia chi, chi si inginocchia e con quale ginocchio.
 * Solo conti: disegna ui/Scene83K. Le pose sono in strumenti/partita_3d/pose_foto.py.
 */
object FotoSquadra {
    enum class Schema { INGINOCCHIATI, IN_GINOCCHIO_ABBRACCIATI, ACCOSCIATI, PIEGATI_ABBRACCIATI, MANI_SULLE_SPALLE, FESTA, MISTA }

    /** Distanza fra due vicini: gli abbracci sono disegnati per questa misura. */
    const val PASSO = 0.72f
    private const val DAVANTI = -12.1f

    /** Lo schema della foto. Le due squadre della stessa partita non hanno mai lo stesso. */
    fun schema(seme: Int, casa: Boolean = true): Schema {
        val n = Schema.values().size; val primo = Random(seme).nextInt(n)
        return Schema.values()[if (casa) primo else (primo + 1 + Random(seme + 1).nextInt(n - 1)) % n]
    }

    /** Centro del gruppo, per l'inquadratura. */
    fun centro(p: List<Intro83K.Attore>): Float = (p.minOf { it.x } + p.maxOf { it.x }) / 2f

    /** I posti: 0..4 davanti da sinistra a destra di chi guarda, 5..9 dietro, 10 il portiere. */
    fun posti(seme: Int, casa: Boolean = true): List<Intro83K.Attore> {
        val s = schema(seme, casa); val rng = Random(seme * 31 + if (casa) 7 else 13)
        fun uno(vararg m: String) = m[rng.nextInt(m.size)]
        val sotto = when (s) {
            Schema.INGINOCCHIATI, Schema.MANI_SULLE_SPALLE -> { val primo = rng.nextBoolean(); List(5) { if (primo) "foto_ginS" else "foto_ginD" } }
            Schema.IN_GINOCCHIO_ABBRACCIATI -> listOf("foto_ginAD", "foto_ginA", "foto_ginA", "foto_ginA", "foto_ginAS")
            Schema.ACCOSCIATI -> { val chi = rng.nextInt(5); List(5) { if (it == chi) uno("foto_ginP", "foto_ginS") else "foto_acc" } }
            Schema.PIEGATI_ABBRACCIATI -> listOf("foto_giuD", "foto_giu", "foto_giu", "foto_giu", "foto_giuS")
            Schema.FESTA -> List(5) { uno("foto_ginP", "foto_ginS", "foto_ginD") }
            Schema.MISTA -> List(5) { uno("foto_acc", "foto_ginS", "foto_ginD", "foto_ginP") }
        }
        val portiereADestra = rng.nextBoolean()
        val abbracci = listOf("foto_abbD") + List(4) { "foto_abb" } + "foto_abbS"
        val sopra: List<String> = when (s) {                                    // sei in piedi, da sinistra a destra
            Schema.INGINOCCHIATI, Schema.PIEGATI_ABBRACCIATI -> abbracci
            Schema.ACCOSCIATI -> if (rng.nextBoolean()) abbracci else List(6) { "foto_sch" }
            Schema.IN_GINOCCHIO_ABBRACCIATI -> List(6) { uno("foto_sch", "foto_fia", "foto_su") }
            Schema.MANI_SULLE_SPALLE -> List(6) { i -> if (i == (if (portiereADestra) 5 else 0)) "foto_fia" else "foto_spa" }
            Schema.FESTA -> List(6) { uno("foto_pug", "foto_pug", "foto_fia") }
            Schema.MISTA -> List(6) { uno("foto_su", "foto_sch", "foto_fia", "foto_pug") }
        }
        val dietro = DAVANTI - when (s) { Schema.MANI_SULLE_SPALLE -> 0.52f; Schema.PIEGATI_ABBRACCIATI -> 0.75f; else -> 0.68f }
        val sinistra = if (portiereADestra) -1.44f + PASSO / 2 else -1.44f - PASSO / 2     // la fila dietro sta negli spazi di quella davanti
        val fila = (0 until 6).map { i -> Intro83K.Attore(0, sinistra + PASSO * i, dietro, 0f, 1f, sopra[i], 0f) }
        val portiere = if (portiereADestra) 5 else 0; val altri = (0 until 6).filter { it != portiere }
        fun posto(a: Intro83K.Attore, i: Int) = Intro83K.Attore(i, a.x, a.z, a.vx, a.vz, a.mossa, a.k)
        return (0 until 5).map { i -> Intro83K.Attore(i, -1.44f + PASSO * i, DAVANTI, 0f, 1f, sotto[i], 0f) } +
            altri.mapIndexed { n, i -> posto(fila[i], 5 + n) } + posto(fila[portiere], 10)
    }
}
