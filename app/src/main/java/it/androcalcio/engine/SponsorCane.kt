package it.androcalcio.engine

/**
 * Sponsor per cani (23/12), idea di Marco per Biagio: marchi inventati e scherzosi. Arrivano insieme agli altri nei
 * contratti del club e nei cartelloni, quindi si vedono anche a bordo campo, sui megaschermi e sulla maglia.
 * Nomi di al massimo 14 lettere: di più sulla maglia non ci stanno.
 */
object SponsorCane {
    /** [vende] = cosa fa l'azienda; [slogan] = frase degli spot. */
    data class Marca(val nome: String, val vende: String, val slogan: String)

    val MARCHE = listOf(
        Marca("Bisco Baubau", "Biscotti per cani", "Ne mangia uno anche il Mister"),
        Marca("Osso Duro", "Ossi da masticare", "Più tosto del nostro stopper"),
        Marca("Cuccia Reale", "Cucce di lusso", "Meglio della panchina"),
        Marca("Can Bagnato", "Shampoo per cani", "L'odore passa, forse"),
        Marca("Palla Persa", "Palline da tennis", "Lui la riporta, il bomber no"),
        Marca("Pelo Ribelle", "Toelettatura", "Ricci perfetti fino al 90'"),
        Marca("Fiuto Infame", "Cani da ricerca", "Troviamo anche il regista"),
        Marca("Coda Matta", "Giochi per cani", "Scodinzola pure la curva"),
        Marca("Seduto Forse", "Scuola per cani", "Obbedisce più dell'ala destra"),
        Marca("Grattamai", "Antipulci", "Zero pulci, zero alibi"),
        Marca("Paletta Civile", "Sacchetti igienici", "Raccogli, campione"),
        Marca("Tira e Guaio", "Guinzagli", "Marcatura a uomo garantita")
    )
    val NOMI = MARCHE.map { it.nome }

    fun di(nome: String): Marca? = MARCHE.firstOrNull { it.nome == nome }
}
