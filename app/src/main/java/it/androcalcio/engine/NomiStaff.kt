package it.androcalcio.engine

import kotlin.random.Random

/**
 * Nomi dello staff: nome intero e cognome, da elenchi propri (non tocca i nomi dei giocatori
 * né il file congelato delle rose). 124 nomi x 311 cognomi.
 */
object NomiStaff {
    val NOMI = listOf(
        "Alessandro", "Andrea", "Antonio", "Bruno", "Carlo", "Claudio", "Cristian", "Daniele", "Davide", "Diego",
        "Edoardo", "Emanuele", "Enrico", "Fabio", "Federico", "Filippo", "Francesco", "Gabriele", "Giacomo",
        "Gianluca", "Giorgio", "Giovanni", "Giuseppe", "Lorenzo", "Luca", "Luigi", "Marco", "Mario", "Massimo",
        "Matteo", "Mattia", "Maurizio", "Michele", "Nicola", "Paolo", "Pietro", "Riccardo", "Roberto", "Salvatore",
        "Sergio", "Simone", "Stefano", "Tommaso", "Valerio", "Vincenzo", "Álvaro", "Javier", "Pablo", "Raúl", "Iker",
        "Joaquín", "Rodrigo", "Santiago", "Mateo", "Gonzalo", "Felipe", "Ignacio", "John", "James", "Thomas",
        "William", "George", "Harry", "Jack", "Oliver", "Daniel", "Michael", "Steven", "Gary", "Peter", "Neil",
        "Mark", "Pierre", "Julien", "Antoine", "Nicolas", "Thierry", "Laurent", "Olivier", "Didier", "Hugo",
        "Mathieu", "Hans", "Jürgen", "Stefan", "Lukas", "Jonas", "Felix", "Matthias", "Uwe", "Ralf", "João", "Rui",
        "Nuno", "Tiago", "Paulo", "Rafael", "Jan", "Pieter", "Ruud", "Frank", "Dirk", "Bas", "Kenji", "Takeshi",
        "Hiroshi", "Yuki", "Daisuke", "Ahmed", "Youssef", "Karim", "Omar", "Sami", "Lars", "Erik", "Henrik",
        "Mikkel", "Ivan", "Dragan", "Luka", "Tomáš", "Piotr", "Marek", "Andriy"
    )
    val COGNOMI = listOf(
        "Rossi", "Russo", "Ferrari", "Esposito", "Bianchi", "Romano", "Colombo", "Ricci", "Marino", "Greco", "Bruno",
        "Gallo", "Conti", "De Luca", "Mancini", "Costa", "Giordano", "Rizzo", "Lombardi", "Moretti", "Barbieri",
        "Fontana", "Santoro", "Mariani", "Rinaldi", "Caruso", "Ferrara", "Galli", "Martini", "Leone", "Longo",
        "Gentile", "Martinelli", "Vitale", "Lombardo", "Serra", "Coppola", "De Santis", "D'Angelo", "Marchetti",
        "Parisi", "Villa", "Conte", "Ferraro", "Ferri", "Fabbri", "Bianco", "Marini", "Grasso", "Valentini",
        "Messina", "Sala", "De Angelis", "Gatti", "Pellegrini", "Palumbo", "Sanna", "Farina", "Rizzi", "Monti",
        "Cattaneo", "Morelli", "Amato", "Silvestri", "Mazza", "Testa", "Grassi", "Pellegrino", "Carbone", "Giuliani",
        "Benedetti", "Barone", "Rossetti", "Caputo", "Montanari", "Guerra", "Palmieri", "Bernardi", "Martino",
        "Fiore", "De Rosa", "Ferretti", "Bellini", "Basile", "Riva", "Donati", "Piras", "Vitali", "Battaglia",
        "Sartori", "Neri", "Costantini", "Milani", "Pagano", "Ruggiero", "Sorrentino", "D'Amico", "Orlando",
        "Damico", "Negri", "Ferrante", "Ventura", "Bassi", "Guidi", "Tedesco", "Fumagalli", "Brambilla", "Bonetti",
        "Zanetti", "Colonna", "Ruggeri", "Galante", "García", "Fernández", "González", "Rodríguez", "López",
        "Martínez", "Sánchez", "Pérez", "Gómez", "Martín", "Jiménez", "Ruiz", "Hernández", "Díaz", "Moreno",
        "Álvarez", "Romero", "Alonso", "Gutiérrez", "Navarro", "Torres", "Domínguez", "Vázquez", "Ramos", "Gil",
        "Ramírez", "Serrano", "Blanco", "Molina", "Morales", "Suárez", "Ortega", "Delgado", "Castro", "Ortiz",
        "Rubio", "Marín", "Sanz", "Iglesias", "Medina", "Smith", "Jones", "Taylor", "Brown", "Williams", "Wilson",
        "Johnson", "Davies", "Robinson", "Wright", "Thompson", "Evans", "Walker", "White", "Roberts", "Green",
        "Hall", "Wood", "Jackson", "Clarke", "Harris", "Lewis", "Turner", "Cooper", "Hill", "Ward", "Morris",
        "Moore", "Clark", "Baker", "Harrison", "Morgan", "Carter", "Mitchell", "Parker", "Collins", "Bennett",
        "Stewart", "Murray", "Kelly", "Martin", "Bernard", "Dubois", "Thomas", "Robert", "Richard", "Petit",
        "Durand", "Leroy", "Moreau", "Simon", "Laurent", "Lefebvre", "Michel", "Garcia", "David", "Bertrand", "Roux",
        "Vincent", "Fournier", "Morel", "Girard", "Andre", "Mercier", "Dupont", "Lambert", "Bonnet", "François",
        "Blanc", "Guerin", "Müller", "Schmidt", "Schneider", "Fischer", "Weber", "Meyer", "Wagner", "Becker",
        "Schulz", "Hoffmann", "Koch", "Richter", "Klein", "Wolf", "Schröder", "Neumann", "Schwarz", "Zimmermann",
        "Braun", "Krüger", "Hofmann", "Hartmann", "Lange", "Werner", "Krause", "Silva", "Santos", "Ferreira",
        "Pereira", "Oliveira", "Rodrigues", "Martins", "Jesus", "Sousa", "Fernandes", "Gonçalves", "Gomes", "Lopes",
        "Marques", "Almeida", "Ribeiro", "Pinto", "Carvalho", "Teixeira", "de Jong", "Jansen", "de Vries",
        "van den Berg", "van Dijk", "Bakker", "Visser", "Smit", "Meijer", "de Boer", "Mulder", "de Groot", "Bos",
        "Vos", "Peters", "Hendriks", "Sato", "Suzuki", "Takahashi", "Tanaka", "Watanabe", "Ito", "Yamamoto",
        "Nakamura", "Kobayashi", "Kato", "Nielsen", "Jensen", "Hansen", "Andersen", "Larsen", "Johansson",
        "Karlsson", "Nilsson", "Novák", "Svoboda", "Kowalski", "Nowak", "Wiśniewski", "Horvat", "Kovačević",
        "Jovanović", "Petrović", "Shevchenko", "Bondarenko"
    )

    fun genera(rng: Random): String = "${NOMI[rng.nextInt(NOMI.size)]} ${COGNOMI[rng.nextInt(COGNOMI.size)]}"

    /** Nome nuovo che non è tra quelli [esclusi] (staff attuale e passato); dopo 50 tentativi accetta quello che esce. */
    fun nuovo(rng: Random, esclusi: Set<String>): String {
        repeat(50) { val n = genera(rng); if (n !in esclusi) return n }
        return genera(rng)
    }
}
