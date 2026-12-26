# Schermate vere dall'emulatore di GitHub (26/12)
Su un ramo `feat/prova-...`, mai su `main`: copiare `ProvaSchermate.kt.txt` in `app/src/debug/java/it/androcalcio/ProvaSchermate.kt`, `AndroidManifest.xml` in `app/src/debug/`,
`prova.sh` al posto di `.github/prova_83k.sh`, `build-apk.yml` al posto di `.github/workflows/build-apk.yml`. Push, circa 6 minuti.
Poi `gh run view ID --log > /tmp/log.txt; mkdir -p /tmp/sch; python3 estrai.py`: le immagini escono in `/tmp/sch`.
