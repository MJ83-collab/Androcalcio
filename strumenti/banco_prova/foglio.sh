python3 gen.py; bash vai.sh && bash prova.sh stadio vicino && python3 -c "
from PIL import Image
o=Image.new('RGB',(1600,1080))
for i in range(6):o.paste(Image.open(f'st{i}.png'),(i%2*800,i//2*360))
o.save('st.png')"
