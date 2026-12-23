import http.server,threading,functools,base64,json,time,os
from playwright.sync_api import sync_playwright
class Q(http.server.SimpleHTTPRequestHandler):
    def log_message(s,*a):pass
class Motore:
    def __init__(s,W,H,porta=0):
        s.sv=http.server.ThreadingHTTPServer(('127.0.0.1',porta),functools.partial(Q,directory='/home/claude/prova3d'));threading.Thread(target=s.sv.serve_forever,daemon=True).start()
        s.pw=sync_playwright().start();s.b=s.pw.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']);s.p=s.b.new_page(viewport=dict(width=W,height=H));s.p.on('console',lambda m:print('JS',m.text));s.p.on('pageerror',lambda e:print('ERR',e))
        s.p.goto(f'http://127.0.0.1:{s.sv.server_port}/pagina.html');s.p.evaluate('([w,h])=>avvia(w,h)',[W,H])
    def foto(s,fr,nome):
        d=s.p.evaluate('f=>S.fotogramma(f)',fr);open(nome,'wb').write(base64.b64decode(d.split(',')[1]))
