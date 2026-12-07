package it.androcalcio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Team::class, Player::class, MatchResult::class, Youth::class, ScoutReport::class, Staff::class, Goal::class, Movimento::class, AlboEntry::class, Stato::class, PlayerStat::class, Clausola::class, ScoutMission::class, Convocazione::class, NazionaleStat::class, RosaNazionale::class, StoricoGiocatore::class],
    version = 27,
    exportSchema = false
)
abstract class AndrocalcioDatabase : RoomDatabase() {

    abstract fun dao(): AndrocalcioDao

    companion object {
        /** 5 -> 6: aggiunge lo staff e lo stato infortunio dei giocatori, senza perdere i dati. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN injuredRounds INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `staff` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`teamId` INTEGER NOT NULL, " +
                        "`role` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`skill` INTEGER NOT NULL, " +
                        "`salary` INTEGER NOT NULL, " +
                        "`contract` INTEGER NOT NULL)"
                )
            }
        }

        /** 6 -> 7: tabella dei gol (marcatori e portieri). */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `goals` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`season` TEXT NOT NULL, `league` TEXT NOT NULL, " +
                        "`round` INTEGER NOT NULL, `teamId` INTEGER NOT NULL, " +
                        "`playerId` INTEGER NOT NULL)"
                )
            }
        }

        /** 7 -> 8: parametri dei giocatori, ricavati dal livello attuale (variazione deterministica). */
        /** 8 -> 9: formazione titolare scelta dall'utente, senza perdere i dati. */
        /** 9 -> 10: condizione fisica tra una partita e l'altra, senza perdere i dati. */
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN condition INTEGER NOT NULL DEFAULT 100")
            }
        }

        /** 10 -> 11: registro dei movimenti di cassa della tua squadra, senza perdere i dati. */
        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `albo` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`season` TEXT NOT NULL, `nazione` TEXT NOT NULL, " +
                        "`competizione` TEXT NOT NULL, `vincitore` TEXT NOT NULL)"
                )
            }
        }
        /** 13 -> 14: ruoli tattici dei giocatori (ruolo in campo e due ruoli affini), senza perdere i dati. */
        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `staff` ADD COLUMN `stile` TEXT NOT NULL DEFAULT 'DIFESA'")
            }
        }
        /** 16 -> 17: budget ingaggi separato dal budget mercato (1,2 x stipendi attuali della rosa). */
        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `teams` ADD COLUMN `wageBudget` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `teams` SET `wageBudget` = CAST((SELECT COALESCE(SUM(salary), 0) FROM `players` WHERE teamId = teams.id) * 1.2 AS INTEGER)")
            }
        }
        /** 17 -> 18: tabella dello stato dell'utente (fiducia, tifosi, reputazione, clima). */
        /** 19 -> 20: statistiche per stagione, clausole di rendimento e missioni degli osservatori. */
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `player_stats` (`season` TEXT NOT NULL, `playerId` INTEGER NOT NULL, `teamId` INTEGER NOT NULL, `presenze` INTEGER NOT NULL, `gol` INTEGER NOT NULL, PRIMARY KEY(`season`, `playerId`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `clausole` (`playerId` INTEGER NOT NULL, `teamId` INTEGER NOT NULL, `bonusPresenze` INTEGER NOT NULL, `bonusGol` INTEGER NOT NULL, `bonusCampionato` INTEGER NOT NULL, `bonusCoppa` INTEGER NOT NULL, PRIMARY KEY(`playerId`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `scout_missions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `teamId` INTEGER NOT NULL, `staffId` INTEGER NOT NULL, `area` TEXT NOT NULL, `giornate` INTEGER NOT NULL)")
            }
        }
        /** 20 -> 21: convocazioni in nazionale e statistiche di nazionale. */
        /** 21 -> 22: rosa della nazionale allenata dall'utente. */
        /** 22 -> 23: compito di ruolo dei giocatori. */
        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN sec4 TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE players ADD COLUMN aff4 INTEGER NOT NULL DEFAULT 0")
                // Gabriele Jannino: centrocampista che gioca anche centrale, terzino sinistro e destro
                db.execSQL("UPDATE players SET role = 'C', pos = 'MED', sec2 = 'DC', aff2 = 90, sec3 = 'TS', aff3 = 85, " +
                    "sec4 = 'TD', aff4 = 85 WHERE name = 'Gabriele Jannino'")
            }
        }
        /** 24 -> 25: ruoli extra senza limite e tutor in colonne del giocatore; i vecchi ruoli extra dell'editor (stato "ruoli_ID") passano nella colonna. */
        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN ruoliExtra TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE players ADD COLUMN tutorId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE players ADD COLUMN tutorRuolo TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE players ADD COLUMN tutorPartite INTEGER NOT NULL DEFAULT 0")
                val vecchi = ArrayList<Pair<Long, String>>()
                db.query("SELECT chiave, valore FROM stato WHERE chiave LIKE 'ruoli\\_%' ESCAPE '\\'").use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0).removePrefix("ruoli_").toLongOrNull() ?: continue
                        vecchi += id to it.androcalcio.engine.RuoliExtra.conRuoli(null, c.getString(1).orEmpty().split(";"))
                    }
                }
                vecchi.forEach { (id, v) -> db.execSQL("UPDATE players SET ruoliExtra = ? WHERE id = ?", arrayOf<Any>(v, id)) }
                db.execSQL("DELETE FROM stato WHERE chiave LIKE 'ruoli\\_%' ESCAPE '\\'")
            }
        }
        /** 25 -> 26: storico di abilità e potenziale dei giocatori per il grafico nella scheda. */
        val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `storico_giocatore` (`playerId` INTEGER NOT NULL, `giorno` INTEGER NOT NULL, " +
                    "`overall` INTEGER NOT NULL, `potential` INTEGER NOT NULL, PRIMARY KEY(`playerId`, `giorno`))")
            }
        }
        /** Fisico: altezza, peso e tipo di infortunio. 0 e "" = valori ricavati (nessun dato da riempire). */
        val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN altezzaAdulta INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE players ADD COLUMN pesoDelta INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE players ADD COLUMN infortunio TEXT NOT NULL DEFAULT ''")
            }
        }
        val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN compito TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `rosa_nazionale` (`playerId` INTEGER NOT NULL, `nazione` TEXT NOT NULL, PRIMARY KEY(`playerId`))")
            }
        }

        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `convocazioni` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `season` TEXT NOT NULL, `competizione` TEXT NOT NULL, `round` INTEGER NOT NULL, `playerId` INTEGER NOT NULL, `nazione` TEXT NOT NULL, `risultato` TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `nazionale_stats` (`season` TEXT NOT NULL, `playerId` INTEGER NOT NULL, `nazione` TEXT NOT NULL, `presenze` INTEGER NOT NULL, `gol` INTEGER NOT NULL, PRIMARY KEY(`season`, `playerId`))")
            }
        }
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `staff` ADD COLUMN `specialita` TEXT NOT NULL DEFAULT ''")
            }
        }
        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `stato` (`chiave` TEXT NOT NULL, `valore` TEXT NOT NULL, PRIMARY KEY(`chiave`))")
            }
        }
        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `players` ADD COLUMN `numero` INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `players` ADD COLUMN `ruoloPartita` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `players` ADD COLUMN `sec2` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `players` ADD COLUMN `aff2` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `players` ADD COLUMN `sec3` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `players` ADD COLUMN `aff3` INTEGER NOT NULL DEFAULT 0")
                // Ruoli affini di default per i giocatori esistenti, come in TacticalRoles.AFFINI
                it.androcalcio.engine.TacticalRoles.AFFINI.forEach { (pos, affini) ->
                    val (s2, a2) = affini.getOrNull(0) ?: ("" to 0)
                    val (s3, a3) = affini.getOrNull(1) ?: ("" to 0)
                    db.execSQL("UPDATE players SET sec2 = '$s2', aff2 = $a2, sec3 = '$s3', aff3 = $a3 WHERE pos = '$pos'")
                }
            }
        }
        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `movimenti` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`teamId` INTEGER NOT NULL, `season` TEXT NOT NULL, " +
                        "`label` TEXT NOT NULL, `importo` INTEGER NOT NULL, `saldo` INTEGER NOT NULL)"
                )
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE matches ADD COLUMN homePens INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE matches ADD COLUMN awayPens INTEGER NOT NULL DEFAULT -1")
            }
        }
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN starter INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val ints = mapOf("ve" to 50, "re" to 50, "ag" to 50, "qu" to 50, "fo" to 80, "gm" to 20,
                    "en" to 50, "pa" to 50, "dr" to 50, "fi" to 50, "ti" to 50, "ri" to 50)
                ints.forEach { (c, d) ->
                    db.execSQL("ALTER TABLE players ADD COLUMN $c INTEGER NOT NULL DEFAULT $d")
                }
                db.execSQL("ALTER TABLE players ADD COLUMN foot TEXT NOT NULL DEFAULT 'D'")
                db.execSQL("ALTER TABLE players ADD COLUMN pos TEXT NOT NULL DEFAULT ''")
                // bias per ruolo: P, D, C, A (come in engine/Attributes.kt)
                fun f(col: String, mul: Int, p: Int, d: Int, c: Int, a: Int) = db.execSQL(
                    "UPDATE players SET $col = MIN(99, MAX(25, overall + CASE role WHEN 'P' THEN $p " +
                        "WHEN 'D' THEN $d WHEN 'C' THEN $c ELSE $a END + ((id * $mul) % 11) - 5))"
                )
                f("ve", 7, -8, 0, 0, 4); f("re", 13, 0, 3, 4, -3); f("ag", 5, -5, 4, 0, -2)
                f("qu", 3, 0, 0, 3, 0); f("en", 17, -25, 6, 0, -15); f("pa", 19, -10, -3, 6, -3)
                f("dr", 23, -25, -10, 0, 4); f("fi", 29, -35, -22, -8, 8); f("ti", 31, -30, -15, -3, 5)
                f("ri", 37, -20, -12, -5, 2)
                db.execSQL("UPDATE players SET gm = CASE role WHEN 'P' THEN MIN(99, overall + 8) ELSE 8 + (id % 22) END")
                db.execSQL("UPDATE players SET fo = 60 + ((id * 3) % 40)")
                db.execSQL("UPDATE players SET foot = CASE (id % 10) WHEN 0 THEN 'S' WHEN 1 THEN 'S' WHEN 2 THEN 'A' ELSE 'D' END")
                db.execSQL(
                    "UPDATE players SET pos = CASE role WHEN 'P' THEN 'POR' " +
                        "WHEN 'D' THEN CASE (id % 4) WHEN 0 THEN 'TD' WHEN 1 THEN 'TS' ELSE 'DC' END " +
                        "WHEN 'C' THEN CASE (id % 4) WHEN 0 THEN 'MED' WHEN 1 THEN 'REG' WHEN 2 THEN 'INT' ELSE 'MP' END " +
                        "ELSE CASE (id % 3) WHEN 0 THEN 'ES' ELSE 'CA' END END"
                )
            }
        }

        fun create(context: Context): AndrocalcioDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AndrocalcioDatabase::class.java,
                "androcalcio.db"
            ).addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22, MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27).fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    // Nomi cambiati anche nelle carriere già salvate (Marco 07/12: Valceresio → Valce)
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        db.execSQL("UPDATE teams SET name = 'Valce' WHERE name = 'Valceresio'")
                        db.execSQL("UPDATE albo SET vincitore = 'Valce' WHERE vincitore = 'Valceresio'")
                    }
                }).build()
    }
}
