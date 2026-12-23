# Banco di prova
`bash strumenti/banco_prova/tutto.sh` dal repo in `/home/claude/androcalcio` (circa 3 minuti). Usa il compilatore Kotlin incluso in Gradle 8.14.3.
- Provini in `/home/claude/banco`: `st.png`, `vicino.png`, `nuove.png`.
- Un solo test fallisce sempre qui: `CronacaVivaTest.traduzioneInglese` (il banco non ha le traduzioni). Su GitHub passa.
- Non compila le schermate Compose: quelle le controlla solo la build su GitHub.
- La prospettiva delle scritte inclinate è approssimata; `shim/` imita Compose e Android.
- Un file di disegno nuovo va aggiunto a `U=` in `kfiles.sh`.
