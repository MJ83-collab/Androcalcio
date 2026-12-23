#!/bin/bash
# Prova completa senza Android: compila motore e disegno, disegna i provini, fa girare i test del motore.
set -e
mkdir -p /home/claude/banco && cp -r "$(dirname "$0")"/. /home/claude/banco/ && cd /home/claude/banco
python3 gen.py; python3 gen_altri.py; bash vai.sh; bash prova.sh stadio vicino nuove
python3 -c "
from PIL import Image
o=Image.new('RGB',(1600,1080))
for i in range(6):o.paste(Image.open(f'st{i}.png'),(i%2*800,i//2*360))
o.save('st.png')"
bash test.sh
echo "Provini: st.png (stadio), vicino.png (gesti), nuove.png (parate, cadute, panchine, spot)"
