package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import kotlin.random.Random

/**
 * Icone (25/12, richiesta di Marco): 132 campioni del passato che ricominciano da bambini, in squadre a caso.
 * Restano nazionalità, ruolo, piede, punti forti e valore massimo (diventa il potenziale); i nomi sono storpiati e i volti inventati.
 * Arrivano tutti subito, anche nelle carriere già iniziate e nei salvataggi vecchi (dal 26/12 sera; prima dieci a stagione).
 */
object Icone {
    /** [picco] il valore da campione, [forti] i parametri in cui eccelle. */
    data class Voce(val pos: String, val nome: String, val nazione: String, val picco: Int, val piede: String, val forti: List<String>) {
        val ruolo get() = when (pos) { "POR" -> "P"; "DC", "TD", "TS" -> "D"; "CA", "ES", "AD", "AS" -> "A"; else -> "C" }
    }
    /** Nomi già arrivati in questa carriera (chi si ritira non torna). */
    const val CHIAVE = "icone"
    const val PER_STAGIONE = 10
    const val ETA = 10

    val TUTTE: List<Voce> = (
        "POR|Gino Buffardi|Italia|95|D|gm,re;POR|Dario Zeffi|Italia|94|D|gm,qu;POR|Walter Zanghi|Italia|91|D|gm,ve;DC|Franco Barelli|Italia|95|D|en,qu;" +
        "DC|Paolo Maldinelli|Italia|96|S|en,ve;DC|Sandro Nestola|Italia|94|D|en,qu;DC|Fabio Cannavò|Italia|94|D|en,ag;DC|Gaetano Scireni|Italia|94|D|qu,en;" +
        "TS|Giacinto Fanchetti|Italia|93|S|ve,fi;DC|Beppe Bergami|Italia|91|D|en,ag;REG|Andrea Pirlani|Italia|94|D|pa,ti;REG|Gianni Rivetta|Italia|94|D|pa,dr;" +
        "MED|Rino Gattusi|Italia|89|D|en,re;MED|Marco Tardenti|Italia|92|D|re,en;MP|Roberto Baggiani|Italia|96|D|dr,ti;MP|Francesco Tozzi|Italia|95|D|ti,pa;" +
        "MP|Alessandro Del Pioro|Italia|94|D|ti,dr;CA|Paolo Rosselli|Italia|92|D|fi,ve;CA|Gigi Rivano|Italia|94|S|ti,fi;CA|Christian Vierini|Italia|94|S|fi,ti;" +
        "CA|Pippo Inzaghetti|Italia|91|D|fi,ag;ES|Bruno Contini|Italia|91|S|dr,ve;POR|Claudio Taffarello|Brasile|89|D|gm,ri;TD|Marcos Cafulo|Brasile|94|D|ve,re;" +
        "TS|Roberto Carletos|Brasile|94|S|ti,ve;MED|Paulo Falcone|Brasile|93|D|pa,qu;REG|Socrate Oliveiro|Brasile|92|D|pa,qu;MP|Arthur Zicão Coimbro|Brasile|95|D|ti,pa;" +
        "MP|Ricardo Kakhà|Brasile|94|D|ve,dr;MP|Rivaldinho Ferreiro|Brasile|94|S|ti,dr;AS|Ronaldigno Moreiro|Brasile|96|D|dr,pa;AD|Mané Garrincho|Brasile|95|D|dr,ve;" +
        "CA|Ronaldo Nazareno|Brasile|97|D|ve,fi;CA|Edinho Pelesinho|Brasile|98|D|fi,dr;CA|Romario De Sousa Faro|Brasile|95|D|fi,dr;CA|Adriano Leiteiro|Brasile|91|S|ti,fi;" +
        "DC|Daniel Passarini|Argentina|93|S|en,ti;TD|Javier Zanettin|Argentina|93|D|re,ve;MED|Fernando Redondino|Argentina|92|S|pa,en;MP|Diego Marandona|Argentina|98|S|dr,pa;" +
        "MP|Juan Roman Riquelmo|Argentina|92|D|pa,ti;CA|Gabriel Batistelli|Argentina|94|D|ti,fi;CA|Hernan Crespi|Argentina|91|D|fi,ti;CA|Mario Kempesi|Argentina|93|S|fi,dr;" +
        "CA|Alfredo Di Stefani|Argentina|96|D|fi,re;POR|Fabien Bartezzi|Francia|90|D|gm,ve;DC|Laurent Blanch|Francia|91|D|qu,en;TD|Lilian Thurani|Francia|93|D|en,ve;" +
        "DC|Marcel Desaillot|Francia|92|D|en,ag;MED|Patrick Vieirà|Francia|93|D|en,re;MED|Claude Makelelli|Francia|91|D|en,re;MP|Zinedin Zidaro|Francia|97|A|dr,pa;" +
        "MP|Michel Platinel|Francia|96|D|ti,pa;CA|Thierry Henriot|Francia|95|D|ve,fi;CA|Eric Cantonet|Francia|93|D|ti,ag;POR|Edwin Van der Zaar|Olanda|92|D|gm,pa;" +
        "DC|Ronald Koemann|Olanda|92|D|ti,pa;DC|Frank Rijkhaard|Olanda|93|D|en,qu;REG|Clarence Seedorp|Olanda|92|D|pa,re;MED|Edgar Davidse|Olanda|91|S|en,re;" +
        "MP|Johan Kruijff|Olanda|97|A|dr,ve;MP|Ruud Gullitz|Olanda|95|D|re,ti;MP|Wesley Snijders|Olanda|91|A|ti,pa;AD|Arjen Robbens|Olanda|93|S|dr,ti;" +
        "CA|Marco Van Bastelen|Olanda|96|D|fi,ti;CA|Dennis Bergkampen|Olanda|94|D|dr,ti;CA|Ruud Van Nistelroos|Olanda|92|D|fi,ag;POR|Oliver Kahner|Germania|93|D|gm,ag;" +
        "POR|Sepp Mayerling|Germania|92|D|gm,qu;DC|Franz Beckenbaum|Germania|97|D|qu,pa;DC|Matthias Sammerich|Germania|92|D|en,qu;TS|Andreas Brehmer|Germania|91|A|pa,ti;" +
        "REG|Lothar Matthausen|Germania|95|D|ti,re;MED|Michael Ballach|Germania|91|A|ti,re;CA|Gerd Müllner|Germania|95|D|fi,ag;CA|Karl Heinz Rummeniger|Germania|94|D|dr,fi;" +
        "CA|Jürgen Klinsmayr|Germania|91|D|fi,ve;POR|Iker Casilla|Spagna|93|S|gm,ve;DC|Carles Pujolar|Spagna|92|D|en,ag;REG|Xavi Hernando|Spagna|95|D|pa,qu;" +
        "REG|Andres Iniestra|Spagna|95|D|dr,pa;CA|Raul Gonzalvo|Spagna|93|S|fi,qu;DC|Bobby Moorfield|Inghilterra|93|D|en,qu;REG|Steven Gerring|Inghilterra|92|D|ti,pa;" +
        "REG|Frank Lampton|Inghilterra|91|D|ti,re;FD|David Beckson|Inghilterra|91|D|pa,ti;CA|Alan Shearing|Inghilterra|92|D|ti,fi;CA|Wayne Rooner|Inghilterra|91|D|ti,ag;" +
        "AD|Luis Figueiro|Portogallo|93|D|dr,pa;CA|Eusebio Da Sylvestre|Portogallo|95|D|ti,ve;POR|Peter Schmeikler|Danimarca|93|D|gm,ag;MP|Michael Laudrop|Danimarca|93|D|pa,dr;" +
        "CA|Andrij Shevcenkov|Ucraina|94|D|fi,ve;MED|Pavel Nedvek|Rep. Ceca|93|A|re,ti;CA|Zlatko Ibrahimsson|Svezia|94|D|ti,dr;CA|Samuel Etoile|Camerun|93|D|ve,fi;" +
        "CA|Didier Drogbert|Costa d'Avorio|92|D|fi,ag;POR|Lev Jashkin|Russia|95|D|gm,ve;CA|Davor Sukerman|Croazia|91|S|fi,ti;MP|Enzo Francescolo|Uruguay|91|D|dr,pa;" +
        // 27/12: altre trentadue
        "POR|Gianluca Pagliuchi|Italia|91|D|gm,ri;TS|Antonio Cabrinelli|Italia|91|S|ve,pa;MP|Gianfranco Zolletta|Italia|92|D|ti,dr;MP|Roberto Mancinelli|Italia|91|D|pa,dr;" +
        "CA|Totò Schillazzi|Italia|90|D|fi,ag;CA|Beppe Meazzi|Italia|95|D|fi,dr;CA|Silvio Piolini|Italia|93|D|fi,ti;MP|Valentino Mazzoli|Italia|95|D|re,ti;" +
        "CA|Luca Tonelli|Italia|90|D|fi,ti;FD|Roberto Donadini|Italia|90|D|dr,re;REG|Paulo Roberto Falconi|Brasile|93|D|pa,qu;MP|Juninho Pernambucchi|Brasile|91|D|ti,pa;" +
        "CA|Antonio Carecca|Brasile|92|D|ve,fi;REG|Juan Sebastian Verone|Argentina|91|D|pa,ti;CA|Just Fontanel|Francia|94|D|fi,ve;MP|Raymond Kopacz|Francia|92|D|dr,pa;" +
        "CA|Emilio Butragueni|Spagna|92|D|dr,fi;DC|Fernando Hierron|Spagna|92|D|ti,en;MP|Bobby Charlston|Inghilterra|95|A|ti,pa;CA|Gary Linekar|Inghilterra|92|D|fi,ve;" +
        "CA|Kevin Keeganson|Inghilterra|93|D|ve,fi;CA|Kenny Dalglisher|Scozia|93|D|fi,pa;MP|Zibì Bonieck|Polonia|93|D|ve,dr;CA|Henrik Larssen|Svezia|92|D|fi,dr;" +
        "MP|Zvonimir Bobanic|Croazia|91|D|pa,ti;MP|Enzo Scifetti|Belgio|91|D|pa,dr;CA|Hugo Sanchetti|Messico|93|S|fi,ag;MP|Carlos Valderrami|Colombia|91|D|pa,qu;" +
        "CA|Roger Millà|Camerun|91|D|fi,dr;MP|Jay-Jay Okochan|Nigeria|92|D|dr,ti;CA|Ivan Zamorani|Cile|91|D|fi,ag;MP|Teofilo Cubillos|Perù|92|D|ti,dr").split(";").map { val p = it.split("|"); Voce(p[0], p[1], p[2], p[3].toInt(), p[4], p[5].split(",")) }

    private val nomi = TUTTE.associateBy { it.nome }
    fun di(nome: String): Voce? = nomi[nome]

    /** Il campione da bambino: 10 anni (scelta di Marco), tutto da crescere, con il potenziale di quando era al massimo. */
    fun giovane(v: Voce, teamId: Long, rng: Random): Player {
        val ov = v.picco - 42 + rng.nextInt(-2, 3)
        val base = Attr.fill(Player(teamId = teamId, name = v.nome, role = v.ruolo, age = ETA, overall = ov, morale = 75, salary = 0L,
            nationality = v.nazione, potential = v.picco, contract = rng.nextInt(3, 6)), rng)
        // punti forti in più, il resto un po' meno: il valore complessivo non cambia
        val su = 9; val giu = if (v.ruolo == "P" && "gm" in v.forti) 1 else 2
        fun s(k: String, x: Int) = (x + if (k in v.forti) su else -giu).coerceIn(10, 99)
        val affini = TacticalRoles.AFFINI[v.pos].orEmpty()
        val p = base.copy(pos = v.pos, foot = v.piede, ve = s("ve", base.ve), re = s("re", base.re), ag = s("ag", base.ag), qu = s("qu", base.qu),
            gm = if (v.ruolo == "P") s("gm", base.gm) else base.gm, en = s("en", base.en), pa = s("pa", base.pa), dr = s("dr", base.dr),
            fi = s("fi", base.fi), ti = s("ti", base.ti), ri = s("ri", base.ri),
            sec2 = affini.getOrNull(0)?.first ?: "", aff2 = affini.getOrNull(0)?.second ?: 0,
            sec3 = affini.getOrNull(1)?.first ?: "", aff3 = affini.getOrNull(1)?.second ?: 0)
        return p.copy(salary = Progression.wage(p))
    }

    /**
     * Le prossime icone: al massimo [quante], ognuna in una squadra diversa scelta a caso. [arrivate] = nomi già usciti in questa carriera,
     * [presenti] = nomi già nel database. Le squadre All Star non le ricevono.
     */
    fun arrivano(squadre: List<Team>, arrivate: Set<String>, presenti: Set<String>, quante: Int, rng: Random): List<Player> {
        val club = squadre.filter { !AllStar.isAllStar(it) }.shuffled(rng)
        if (club.isEmpty()) return emptyList()
        return TUTTE.filter { it.nome !in arrivate && it.nome !in presenti }.shuffled(rng).take(quante)
            .mapIndexed { i, v -> giovane(v, club[i % club.size].id, rng) }
    }

    fun decode(s: String?): Set<String> = s.orEmpty().split(";").filter { it in nomi }.toSet()
    fun encode(s: Set<String>): String = s.joinToString(";")
}
