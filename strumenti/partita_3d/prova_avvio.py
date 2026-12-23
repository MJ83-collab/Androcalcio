"""Avvio di 83Kfake come lo fa il gioco: stessa domanda (Scena83K.DOMANDA), stessi messaggi, disegno continuo.
python3 prova_avvio.py [messaggi.json] [uscita.png]   messaggi.json = [[formazione, [stato, stato...]], ...] scritti da Scena83K"""
import http.server,threading,functools,time,re,sys,json
from playwright.sync_api import sync_playwright
import prova_app as P
R='/home/claude/androcalcio/app/src/main/java/it/androcalcio/engine/Scena83K.kt'
DOM=re.search(r'DOMANDA = "(.*)"',open(R).read()).group(1)
sv=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(P.Q,directory=P.D));threading.Thread(target=sv.serve_forever,daemon=True).start()
with sync_playwright() as w:
    b=w.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']);p=b.new_page(viewport=dict(width=336,height=294),device_scale_factor=3)
    err=[];p.on('pageerror',lambda e:err.append(str(e)[:300]))
    t=time.time();p.goto(f'http://127.0.0.1:{sv.server_port}/pagina.html?q=2');r=''
    while time.time()-t<20 and not r.startswith(('pronto','errore')):time.sleep(.15);r=p.evaluate(DOM)
    print(f'{time.time()-t:.1f} s:',r);assert r.startswith('pronto'),'il gioco non riceve la risposta'
    M=json.load(open(sys.argv[1])) if len(sys.argv)>1 else [[json.dumps(P.squadre()),[json.dumps(P.scena(5400,3600,4))[1:-1]]]]
    for form,stati in M:
        p.evaluate(f'K83.prepara({form});0')
        for s in stati:p.evaluate(f'K83.stato([{s}]);0');time.sleep(.1)
    time.sleep(6);print('dopo:',p.evaluate(DOM),'errori:',err);assert not err
    p.screenshot(path=sys.argv[2] if len(sys.argv)>2 else 'avvio.png')
