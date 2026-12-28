// Stile 83Kfake nella partita vera: riceve dal gioco posizioni e mosse, muove le ossa, sceglie l'inquadratura, disegna.
const LUCI={giorno:{dir:V.nz([-.48,.78,.34]),col:[2.45,2.25,1.95],cielo:[.50,.58,.72],terra:[.20,.30,.12],nebbia:.0022,sfondo:[.42,.56,.80],esp:.80},
 sera:{dir:V.nz([-.22,.93,.28]),col:[1.42,1.50,1.66],cielo:[.12,.16,.28],terra:[.07,.10,.06],nebbia:.0016,sfondo:[.010,.016,.045],esp:.92}};
const TAGLI=['rasato','corto','medio','afro','lungo'],PEZZI=[['testa',0],['braccia',0],['gambe',0],['capelli',1],['maglia',2],['colletto',3],['pantaloncini',4],['calze',5],['scarpe',6],['suola',7]];
const mix=(a,b,k)=>a+(b-a)*k,morb=(k,dt)=>1-Math.pow(1-k,dt*60),lis=x=>{x=Math.min(1,Math.max(0,x));return x*x*(3-2*x)},giro=d=>{d%=6.283185;return d>Math.PI?d-6.283185:d<-Math.PI?d+6.283185:d};
/** cartelloni con gli sponsor veri: [nome, 1 se e' un'azienda per cani] */
function texSponsor(nomi){const n=nomi.length,giri=Math.max(1,Math.ceil(5/n)),S=[];for(let i=0;i<giri;i++)S.push(...nomi);const[c,x]=tela(4096,128),w=4096/S.length,F=[['#0a2a9c','#fff'],['#0b1130','#36e08a'],['#f4f4f6','#12308f'],['#b3122a','#fff'],['#0b1130','#ffd820'],['#0f6b3c','#fff'],['#ffd21f','#15151c']];
 S.forEach(([t,cane],i)=>{const[b,f]=F[(i+(i/F.length|0))%F.length];x.fillStyle=b;x.fillRect(i*w,0,w+1,128);x.fillStyle=f;t=t.toUpperCase();const z=cane?84:0;let d=74;x.font=`italic 900 ${d}px Arial,Roboto,sans-serif`;const l=x.measureText(t).width;if(l+z>w-50){d*=(w-50-z)/l;x.font=`italic 900 ${d}px Arial,Roboto,sans-serif`}const lt=x.measureText(t).width,x0=i*w+(w-lt-z)/2;x.textAlign='left';x.textBaseline='middle';
  if(cane)zampa(x,x0+34,66,30);x.fillText(t,x0+z,68)});x.fillStyle='rgba(0,0,0,.10)';for(let y=0;y<128;y+=4)x.fillRect(0,y,4096,1);return c}
function zampa(x,a,b,r){const e=(p,q,s,t)=>{x.beginPath();x.ellipse(a+p*r,b+q*r,s*r,t*r,0,0,7);x.fill()};e(0,.42,.62,.50);e(-.82,-.10,.24,.31);e(-.32,-.56,.25,.34);e(.32,-.56,.25,.34);e(.82,-.10,.24,.31)}
/** maglia vera del gioco: forme di Maglie.motivo (u da spalla sinistra a destra, v dall'alto), numero, nome, sponsor */
function texDivisa(k,num,nome,S=512){const[c,x]=tela(S*2,Math.round(S*.70/.84)),M=S/.84,X=m=>(m+.42)*M,Y=m=>(1.54-m)*M,U=(u,f)=>X((f?u-.5:.5-u)*.46),W=v=>Y(1.475-v*.60);
 const chiaro=h=>{const q=[1,3,5].map(i=>parseInt(h.substr(i,2),16));return q[0]*.3+q[1]*.59+q[2]*.11};const bordo=chiaro(k.num)>128?'#101018':'#f4f4f4',pieno=k.f.length>0;
 for(let f=0;f<2;f++){x.save();x.translate(f*S,0);x.beginPath();x.rect(0,0,S,c.height);x.clip();x.fillStyle=k.man||k.c1;x.fillRect(0,0,S,c.height);
  x.save();x.beginPath();x.moveTo(X(-.17),0);x.lineTo(X(.17),0);x.lineTo(X(.215),Y(1.36));x.lineTo(X(.25),c.height);x.lineTo(X(-.25),c.height);x.lineTo(X(-.215),Y(1.36));x.closePath();x.clip();
  if(k.sf){const g=x.createLinearGradient(0,W(0),0,W(1));g.addColorStop(0,k.c1);g.addColorStop(1,k.c2);x.fillStyle=g}else x.fillStyle=k.c1;x.fillRect(0,0,S,c.height);
  for(const[col,p]of k.f){x.fillStyle=col==3?k.c3:k.c2;x.beginPath();for(let i=0;i<p.length;i+=2){const a=U(p[i]<=0?-.2:p[i]>=1?1.2:p[i],f),b=p[i+1]<=0?0:p[i+1]>=1?c.height:W(p[i+1]);i?x.lineTo(a,b):x.moveTo(a,b)}x.fill()}x.restore();
  x.fillStyle=k.c3;for(const s of[-1,1]){x.save();x.translate(X(s*.302),Y(1.293));x.rotate(s*-.663);x.fillRect(-.1*M,-.004*M,.2*M,.022*M);x.fillStyle=k.num;x.fillRect(-.1*M,.020*M,.2*M,.004*M);x.fillStyle=k.c3;x.restore()}
  x.strokeStyle=k.c3;x.lineCap='round';
  x.globalAlpha=.85;x.lineWidth=.014*M;for(const s of[-1,1]){x.beginPath();x.moveTo(X(s*.168),Y(1.31));x.quadraticCurveTo(X(s*.128),Y(1.08),X(s*.160),Y(.84));x.stroke()}x.globalAlpha=1;
  x.fillStyle='rgba(0,0,0,.055)';for(let yy=0;yy<c.height;yy+=5)x.fillRect(0,yy,S,2);
  x.textAlign='center';x.textBaseline='middle';x.lineJoin='round';const sc=(t,m,h,lar,b)=>{let d=h*M;x.font=`900 ${d}px Arial,Roboto,sans-serif`;const l=x.measureText(t).width;if(l>lar*M){d*=lar*M/l;x.font=`900 ${d}px Arial,Roboto,sans-serif`}if(b){x.lineWidth=d*.16;x.strokeStyle=bordo;x.strokeText(t,X(0),Y(m))}x.fillStyle=k.num;x.fillText(t,X(0),Y(m))};
  if(f){if(nome)sc(nome.toUpperCase(),1.415,.040,.30,pieno);if(num)sc(''+num,1.255,.235,.30,pieno)}
  else{if(k.sp)sc(k.sp.toUpperCase(),1.235,.050,.225,pieno);if(num)sc(''+num,1.325,.072,.1,pieno);x.fillStyle=k.c3;const a=X(.085),b=Y(1.375),q=.019*M;x.beginPath();x.moveTo(a-q,b-q);x.lineTo(a+q,b-q);x.lineTo(a+q,b+q*.3);x.quadraticCurveTo(a+q*.8,b+q*1.2,a,b+q*1.6);x.quadraticCurveTo(a-q*.8,b+q*1.2,a-q,b+q*.3);x.fill()}
  x.restore()}return c}
/** le due panchine coperte sul lato lontano: sedili, schienale, fianchi e tettuccio (centro a 10,5 m dalla meta' campo) */
function pensiline(){const o=[],box=(x0,x1,y0,y1,z0,z1,c)=>{const F=[[[x0,y0,z1],[x1,y0,z1],[x1,y1,z1],[x0,y1,z1],[0,0,1]],[[x1,y0,z0],[x0,y0,z0],[x0,y1,z0],[x1,y1,z0],[0,0,-1]],[[x1,y0,z1],[x1,y0,z0],[x1,y1,z0],[x1,y1,z1],[1,0,0]],[[x0,y0,z0],[x0,y0,z1],[x0,y1,z1],[x0,y1,z0],[-1,0,0]],[[x0,y1,z1],[x1,y1,z1],[x1,y1,z0],[x0,y1,z0],[0,1,0]],[[x0,y0,z0],[x1,y0,z0],[x1,y0,z1],[x0,y0,z1],[0,-1,0]]];for(const f of F)for(const i of[0,1,2,0,2,3])o.push(...f[i],...f[4],...c,0,0,2)};
 for(const[x,blu]of[[-10.5,[.02,.06,.30]],[10.5,[.05,.05,.07]]]){box(x-3.4,x+3.4,0,1.75,-37.25,-37.12,[.04,.05,.09]);for(let i=0;i<5;i++){const s=x-2.6+i*1.3;box(s-.34,s+.34,.34,.45,-36.62,-36.12,blu);box(s-.34,s+.34,.45,1.05,-36.74,-36.62,blu)}
  for(const l of[-3.45,3.38])box(x+l,x+l+.07,0,1.95,-37.25,-36.0,[.55,.57,.62]);box(x-3.5,x+3.5,1.95,2.04,-37.3,-36.15,blu);box(x-3.5,x+3.5,1.93,1.99,-36.17,-36.10,[.75,.76,.80])}return o}
// 24/12: movimento vero. Metri coperti da un ciclo di ogni andatura (misurati sulle pose: col passo giusto il piede a terra non scivola)
const CICLO={cammina:1.36,corsetta:2.27,corre:3.1,corre_su:3.4,corre_pugno:3.4,aereo:3.4},ANDATURE=['cammina','corsetta','corre'],CICLO_CANE=[.40,.983];   // trotto e galoppo di Biagio, scala 1 (cane.py: 2*amp/app)
// mosse in piedi: il piede d'appoggio resta piantato sull'erba
// 24/12 sera: scheletro (padre e perno a riposo di ogni osso) per passare da una mossa all'altra con le ossa intere, senza accorciarle
const PADRE=[-1,0,1,2,3,2,2,5,6,7,8,0,0,11,12,13,14],PERNO=[[0,.985,0],[0,1.085,0],[0,1.30,-.005],[0,1.538,-.018],[0,1.64,-.004],[.20,1.44,-.008],[-.20,1.44,-.008],[.3755,1.2154,-.008],[-.3755,1.2154,-.008],[.5217,1.0065,-.008],[-.5217,1.0065,-.008],[.092,.955,0],[-.092,.955,0],[.098,.512,.004],[-.098,.512,.004],[.10,.082,-.018],[-.10,.082,-.018]];
// mosse in cui la testa fa gia' la sua parte: negli altri casi lo sguardo segue la palla
const TESTA_SUA=new Set(['disteso','capriola','caduta','ginocchia','culla','urlo','deluso1','deluso2','capelli','fianchi','piegato','rabbia','seduto_gol','fischio','punizione','cartellino','conserte','foto_su','foto_giu','foto_giuS','foto_giuD','foto_ginS','foto_ginD','foto_ginA','foto_ginAS','foto_ginAD','foto_ginP','foto_acc','foto_abb','foto_abbS','foto_abbD','foto_sch','foto_fia','foto_pug','foto_spa','ferito','barellato','cura','veronica','su','pugno','corre_su','corre_pugno','aereo','consola','indica','tuffoS','tuffoD','tuffoaS','tuffoaD','unamanoS','unamanoD']);
const quat=(M,o,q)=>{const a=M[o],b=M[o+5],c=M[o+10],t=a+b+c;let s;if(t>0){s=Math.sqrt(t+1)*2;q[3]=s/4;q[0]=(M[o+9]-M[o+6])/s;q[1]=(M[o+2]-M[o+8])/s;q[2]=(M[o+4]-M[o+1])/s}else if(a>b&&a>c){s=Math.sqrt(Math.max(1e-9,1+a-b-c))*2;q[3]=(M[o+9]-M[o+6])/s;q[0]=s/4;q[1]=(M[o+1]+M[o+4])/s;q[2]=(M[o+2]+M[o+8])/s}else if(b>c){s=Math.sqrt(Math.max(1e-9,1+b-a-c))*2;q[3]=(M[o+2]-M[o+8])/s;q[0]=(M[o+1]+M[o+4])/s;q[1]=s/4;q[2]=(M[o+6]+M[o+9])/s}else{s=Math.sqrt(Math.max(1e-9,1+c-a-b))*2;q[3]=(M[o+4]-M[o+1])/s;q[0]=(M[o+2]+M[o+8])/s;q[1]=(M[o+6]+M[o+9])/s;q[2]=s/4}return q};
const Qa=[0,0,0,1],Qb=[0,0,0,1],JA=new Float64Array(51),JB=new Float64Array(51),JN=new Float64Array(51);
/** rotazione fra quella in A (posto oa) e quella in B (posto ob), scritta in M al posto o */
const mezza=(A,oa,B,ob,k,M,o)=>{quat(A,oa,Qa);quat(B,ob,Qb);const v=Qa[0]*Qb[0]+Qa[1]*Qb[1]+Qa[2]*Qb[2]+Qa[3]*Qb[3]<0?-k:k;let x=Qa[0]*(1-k)+Qb[0]*v,y=Qa[1]*(1-k)+Qb[1]*v,z=Qa[2]*(1-k)+Qb[2]*v,w=Qa[3]*(1-k)+Qb[3]*v;const n=1/(Math.hypot(x,y,z,w)||1);x*=n;y*=n;z*=n;w*=n;
 M[o]=1-2*(y*y+z*z);M[o+1]=2*(x*y-z*w);M[o+2]=2*(x*z+y*w);M[o+4]=2*(x*y+z*w);M[o+5]=1-2*(x*x+z*z);M[o+6]=2*(y*z-x*w);M[o+8]=2*(x*z-y*w);M[o+9]=2*(y*z+x*w);M[o+10]=1-2*(x*x+y*y)};
const perno=(M,b,J)=>{const o=b*12,p=PERNO[b];for(let i=0;i<3;i++)J[b*3+i]=M[o+i*4]*p[0]+M[o+i*4+1]*p[1]+M[o+i*4+2]*p[2]+M[o+i*4+3]};
/** posa a meta' strada fra A e B (k 0..1) con le ossa della lunghezza giusta: ruotano, non si accorciano */
function fondi(A,B,kk,M){const vet=typeof kk!='number';for(let b=0;b<17;b++){perno(A,b,JA);perno(B,b,JB)}
 for(let b=0;b<17;b++){const o=b*12,p=PADRE[b],r=PERNO[b],l=[0,0,0],k=vet?kk[b]:kk;if(p<0)for(let i=0;i<3;i++)JN[i]=JA[i]+(JB[i]-JA[i])*k;else{const q=p*12;for(let i=0;i<3;i++){let u=0,v=0;for(let j=0;j<3;j++){u+=A[q+j*4+i]*(JA[b*3+j]-JA[p*3+j]);v+=B[q+j*4+i]*(JB[b*3+j]-JB[p*3+j])}l[i]=u+(v-u)*k}}
  if(p>=0){const q=p*12;l.w=[0,1,2].map(i=>NU[q+i*4]*l[0]+NU[q+i*4+1]*l[1]+NU[q+i*4+2]*l[2]);for(let i=0;i<3;i++)JN[b*3+i]=JN[p*3+i]+l.w[i]}
  mezza(A,o,B,o,k,NU,o);for(let i=0;i<3;i++)NU[o+i*4+3]=JN[b*3+i]-(NU[o+i*4]*r[0]+NU[o+i*4+1]*r[1]+NU[o+i*4+2]*r[2])}
 M.set(NU)}
const NU=new Float32Array(204);
// 26/12 notte: passo vero. Gesti fatti correndo (passaggio, stop, protesta...): le gambe continuano la corsa, il gesto lo fanno busto e gamba che calcia
const IN_CORSA=new Set(['passa','controllo','petto','tacco','spallata','protesta','indica','incita','applauso','calma','vantaggio','fischio','punizione','cartellino','capelli','fianchi','piegato','rabbia','consola','conserte','pugno','su','urlo','deluso1','deluso2','tiene','addosso']),DESTRO={passa:[.68,.16],controllo:[.62,.22],tacco:[.72,.18]};
/** andatura alla velocita' v: due mosse da mescolare, quanto della seconda, metri per ciclo, quota del ciclo con il piede a terra */
function andatura(v){if(v<2.9){const w=lis((v-1.8)/1.1);return['cammina','corsetta',w,mix(1.36,2.27,w),mix(.60,.33,w)]}const w=lis((v-3.9)/1.7);return['corsetta','corre',w,mix(2.27,3.1,w),mix(.33,.29,w)]}
const KB=new Float32Array(17);
/** barella: telo bianco con la croce, due aste coi manici; lunga lungo z */
function lettiga(){const o=[],box=(x0,x1,y0,y1,z0,z1,c)=>{const F=[[[x0,y0,z1],[x1,y0,z1],[x1,y1,z1],[x0,y1,z1],[0,0,1]],[[x1,y0,z0],[x0,y0,z0],[x0,y1,z0],[x1,y1,z0],[0,0,-1]],[[x1,y0,z1],[x1,y0,z0],[x1,y1,z0],[x1,y1,z1],[1,0,0]],[[x0,y0,z0],[x0,y0,z1],[x0,y1,z1],[x0,y1,z0],[-1,0,0]],[[x0,y1,z1],[x1,y1,z1],[x1,y1,z0],[x0,y1,z0],[0,1,0]],[[x0,y0,z0],[x1,y0,z0],[x1,y0,z1],[x0,y0,z1],[0,-1,0]]];for(const f of F)for(const i of[0,1,2,0,2,3])o.push(...f[i],...f[4],...c,0,0,3)};
 for(const s of[-1,1])box(s*.27-.018,s*.27+.018,-.018,.018,-1.22,1.22,[.52,.54,.58]);box(-.26,.26,-.012,.012,-.98,.98,[1.0,.38,.06]);box(-.25,.25,.010,.040,-.96,-.70,[.92,.93,.95]);for(const s of[-1,1])for(const z of[-.8,.8])box(s*.25-.015,s*.25+.015,-.10,0,z-.02,z+.02,[.2,.2,.22]);box(-.05,.05,-.016,-.012,-.16,.16,[.9,.9,.9]);for(const s of[-1,1])box(s*.292-.004,s*.292+.004,-.05,.02,-.55,.55,[1.0,.38,.06]);return o}
// 26/12: contatti veri. Punti del corpo (osso, x, y, z, raggio) usati per non far passare nessuno dentro un altro
const CORPO=[[0,0,.98,0,.150],[1,0,1.16,0,.145],[2,0,1.36,0,.160],[4,0,1.71,.01,.110],[5,.21,1.42,0,.066],[6,-.21,1.42,0,.066],[11,.095,.74,0,.082],[12,-.095,.74,0,.082],[13,.098,.50,.01,.062],[14,-.098,.50,.01,.062],[13,.10,.28,-.01,.056],[14,-.10,.28,-.01,.056],[15,.105,.05,.06,.065],[16,-.105,.05,.06,.065]];
// chi e' gia' a contatto per mestiere (medici e ferito, barella) e chi non si puo' spostare
const LIBERI=new Set(['ferito','barellato','cura']),FISSI=/^(tuffo|unamano|panchina|seduto|foto_|ferito|barellato|cura|tiene)/,CALCI=new Set(['tiro','passa','volee','tacco','controllo','contrasto']);
const MANI=new Set(['fermo','vigile','cammina','corsetta','corre','guardia','addosso','pronto','spallata','contrasto']);
const IN_PIEDI=new Set(['vigile','pugno','su','tiene','conserte','fermo','cammina','corre','pronto','corsetta','corre_su','corre_pugno','aereo','tiro','passa','volee','controllo','petto','contrasto','spallata','protesta','tacco','doppio_passo','guardia','addosso','affondo','muro','fischio','punizione','cartellino','vantaggio','calma','capelli','fianchi','piegato','rabbia','applauso','incita','indica','consola','urlo','deluso1','deluso2']);
class Partita extends Scena3{
 constructor(m,pieghe,indice,pose){super(m,pieghe);this.mosse=indice;this.per={};indice.forEach((q,i)=>this.per[q.n]=i);this.tmp=new Float32Array(204);this.po=pose;this.g=[];this.sfera=this.palla([0,0,0],.13,[[1,0,0],[0,1,0],[0,0,1]]);this.gialla=this.tennis([0,0,0],.05);
  const o=[];for(let i=0;i<40;i++){const p=[i,i+1].map(k=>k/40*6.2832).map(a=>[Math.cos(a),Math.sin(a)]),q=(k,r)=>[p[k][0]*r,0,p[k][1]*r];for(const v of[q(0,.44),q(0,.56),q(1,.56),q(0,.44),q(1,.56),q(1,.44)])o.push(...v,0,1,0,1.1,.42,.03,0,0,5)}this.anello=m.geo($(o),[3,3,3,3]);
  this.rot=[[1,0,0],[0,1,0],[0,0,1]];this.cam=null;this.barella=m.geo($(lettiga()),[3,3,3,3]);this.pensiline=m.geo($(pensiline()),[3,3,3,3]);this.L=LUCI.giorno;this.festa=0;this.ora=0}
 /** formazione, colori, sponsor, luce: una volta e a ogni cambio */
 prepara(d){this.dati=d;this.L=d.sera?LUCI.sera:LUCI.giorno;this.tifo=d.tifo.map(q=>hx(q.slice(1)));const g=this.m.g,k=JSON.stringify(d.cart);if(k!=this.kc){this.kc=k;g.deleteTexture(this.cart);this.cart=this.m.tex(texSponsor(d.cart))}
  const usate=new Set();this.vesti=d.g.map(q=>{const c=JSON.stringify([q.k,q.n,q.nome]);usate.add(c);let h=2166136261;for(const ch of q.nome+'/'+q.n+'/'+q.pelle+q.cap)h=Math.imul(h^ch.charCodeAt(0),16777619)>>>0;const r=i=>((h>>>i*8)&255)/255,scuro=parseInt(q.pelle.substr(1,2),16)<150;
   return{sq:q.k.c1+q.k.pan+q.k.cal,gioca:q.tipo==0&&q.n>0,guanti:q.tipo==3?[...[[.86,.90,.94],[.62,.86,.05],[.95,.36,.04]][(h>>>5)%3],1]:[0,0,0,0],abito:[q.tipo==1||q.tipo==2?1:0,q.tipo==1?1:0],tuta:hx(q.k.c1.slice(1)),volto:[r(0)*2-1,r(1)*2-1,scuro?.8+r(2)*.2:.01+r(2)*.99,r(3)],t:(this.kit[c]||(this.kit[c]=this.m.tex(texDivisa(q.k,q.n,q.nome),true,false))),pelle:hx(q.pelle.slice(1)),cap:hx(q.cap.slice(1)),tag:TAGLI[q.tag]||'corto',faccia:q.faccia??(scuro?3+(h>>>7)%3:[0,1,2,7,6,0,1,2][(h>>>7)%8]),barba:q.barba,sc:hx(q.sc.slice(1)),c3:hx(q.k.c3.slice(1)),pan:hx(q.k.pan.slice(1)),cal:hx(q.k.cal.slice(1)),c1:hx(q.k.c1.slice(1))}});
  for(const c in this.kit)if(!usate.has(c)){g.deleteTexture(this.kit[c]);delete this.kit[c]}
  if(this.g.length!=d.g.length)this.g=d.g.map(()=>({o:new Float32Array(228),l:new Float32Array(204),da:null,m:-1,w:1,f:Math.random()}))}
 /** a: palla(cm) x,y,z | telecamera, festa, fuoco x,y, verso, portatore | quanti, poi x,y,salto,angolo(mrad),mossa,k(millesimi) | cane 0/1 x,y,yaw,mossa,k | pallina 0/1 x,y,z */
 stato(a){let i=0;const n=()=>a[i++],s={b:[n(),n(),n()],cam:n(),festa:n(),f:[n(),n()],v:n(),p:n(),g:[]};const q=n();for(let j=0;j<q;j++)s.g.push([n(),n(),n(),n(),n(),n()]);if(n()){s.cane=[n(),n(),n(),n(),n()];if(s.cane[3]>=10000){s.cane[3]-=10000;s.nudo=1}}if(n())s.gialla=[n(),n(),n()];s.corda=[];for(let j=n()||0;j>0;j--)s.corda.push([n(),n(),n()]);s.cose=[];for(let j=n()||0;j>0;j--)s.cose.push([n(),n(),n(),n()]);s.dice=n()||'';s.dove=[n(),n(),n()];if(s.cam==8)s.cine=[n(),n(),n(),n(),n(),n(),n()].map(v=>v/100);s.tiene=n()??-1;s.come=n()||0;s.occhi=n()??1;if(n())s.bar=[n(),n(),n(),n(),n(),n(),n()];if(n()){s.paz={testa:n()/100,palla:n()/100,via:n(),u:{}};for(let j=n();j>0;j--)s.paz.u[n()]=[n()/100,n()/100]}const t=performance.now();this.pre=this.ult;this.ult=s;this.dts=Math.min(60,Math.max(4,t-(this.ts||t-16)));this.ts=t}
 /** ossa della mossa m al punto k -> out (coordinate del giocatore) */
 osso(m,k,out){const q=this.mosse[m]||this.mosse[0],N=q.q,c=q.c;let f=c?((k%1+1)%1)*N:Math.min(1,Math.max(0,k))*(N-1);const i=Math.min(N-1,f|0),j=c?(i+1)%N:Math.min(N-1,i+1),w=f-i,P=this.po,A=(q.da+i)*204,B=(q.da+j)*204;for(let e=0;e<204;e++)out[e]=P[A+e]+(P[B+e]-P[A+e])*w}
 posa(l,o,x,y,z,yaw,sc=1){const c=Math.cos(yaw),s=Math.sin(yaw);for(let r=0;r<l.length;r+=12){for(let e=0;e<4;e++){const a=l[r+e],b=l[r+4+e],d=l[r+8+e];o[r+e]=(c*a+s*d);o[r+4+e]=b;o[r+8+e]=(-s*a+c*d)}if(sc!=1)for(let e=0;e<12;e++)o[r+e]*=sc;o[r+3]+=x;o[r+7]+=y;o[r+11]+=z}}
 passo(dt){const u=this.ult,p=this.pre||u;if(!u)return;if(this.fermo&&this.bola){this.regia(u,this.bola,dt);return}const w=Math.min(1,(performance.now()-this.ts)/this.dts);const X=v=>v/100-52.5,Z=v=>34-v/100;const L=(a,b,k,sal=300)=>Math.abs(b-a)>sal?b:mix(a,b,k);
  const b=[X(L(p.b[0],u.b[0],w,900)),.13+L(p.b[2],u.b[2],w,900)/100,Z(L(p.b[1],u.b[1],w,900))],occhi=this.bola||b;
  this.festa+=((u.festa?1:0)-this.festa)*morb(.05,dt);
  u.g.forEach((q,i)=>{const e=this.g[i];if(!e)return;const h=p.g[i]&&p.g.length==u.g.length?p.g[i]:q;const an=h[3]+giro((q[3]-h[3])/1000)*1000*w;let k=q[5]/1000;if(h[4]==q[4]){let d=q[5]-h[5];const c=this.mosse[q[4]]?.c;if(c&&d<-500)d+=1000;if(c&&d>500)d-=1000;if(Math.abs(d)<300)k=(h[5]+d*w)/1000}
   const x=X(L(h[0],q[0],w)),z=Z(L(h[1],q[1],w)),A=an/1000,cA=Math.cos(A),sA=-Math.sin(A);let dx=e.x===undefined?0:x-e.x,dz=e.x===undefined?0:z-e.z,d=Math.hypot(dx,dz);
   const stacco=e.x===undefined||d>1.2;if(stacco){dx=dz=d=0;e.v=e.vx=e.vz=e.ax=e.az=e.lx=e.lz=e.ux=e.uz=0;e.pp=null;e.f=e.f||i*.37%1}
   e.x=x;e.z=z;const T=Math.max(dt,.004);e.v+=(Math.min(12,d/T)-e.v)*morb(.22,dt);
   {const ox=e.vx,oz=e.vz,m1=morb(.16,dt),m2=morb(.10,dt);e.vx+=(dx/T-e.vx)*m1;e.vz+=(dz/T-e.vz)*m1;e.ax+=((e.vx-ox)/T-e.ax)*m2;e.az+=((e.vz-oz)/T-e.az)*m2}
   // andatura: la decide la velocita' vera, passando con continuita' da cammino a corsetta a corsa; il ciclo avanza coi metri fatti
   let n=(this.mosse[q[4]]||this.mosse[0]).n;e.mv=e.mv?e.v>.22:e.v>.42;const avanti=Math.abs(e.vx*cA+e.vz*sA)>.62*Math.hypot(e.vx,e.vz);if(e.mv&&(n=='fermo'||n=='vigile'||n=='tiene'))n=avanti||n=='tiene'?'cammina':'guardia';else if(e.mv&&n=='pronto')n='guardia';if(n=='guardia'&&(e.gu=e.v>(e.gu?1.0:1.35)))n='cammina';else if(!e.mv&&n=='cammina')n='fermo';
   const loco=ANDATURE.includes(n),nome=loco?'passo':n,AN=andatura(e.v);let m0=this.per[n],m1=-1,wm=0,ciclo=CICLO[n];
   if(loco){m0=this.per[AN[0]];m1=this.per[AN[1]];wm=AN[2];ciclo=AN[3]}
   const wc=!loco&&IN_CORSA.has(n)?lis((e.v-.6)/.8):0;   // quanto le gambe continuano a correre durante il gesto
   // 25/12 sera: le gambe seguono sempre la direzione della corsa, il busto resta girato verso il gioco (prima correvano di lato strisciando).
   // All'indietro solo piano: oltre i 3,2 m/s ci si gira del tutto
   {const sp=Math.hypot(e.vx,e.vz),de=giro(Math.atan2(-e.vz,e.vx)-A);let m=0;if((loco||wc>.5)&&sp>.5){e.dietro=Math.abs(de)>(e.dietro?1.75:2.1)&&sp<(e.dietro?3.6:3.2);m=e.dietro?giro(de-Math.PI):de;m*=lis((sp-.5)/.7)}else e.dietro=false;
    const r=(stacco?3:9)*T,q=giro(m-(e.gy||0));e.gy=giro((e.gy||0)+Math.max(-r,Math.min(r,q*morb(.24,dt))))}
   const cB=Math.cos(A+e.gy),sB=-Math.sin(A+e.gy);
   // la falcata si allunga con la velocita' in volo (tra un appoggio e l'altro), mai mentre il piede e' a terra
   const pos=loco||wc>0||ciclo;if(pos){const av=dx*cB+dz*sB;let C=loco||!ciclo?AN[3]:ciclo;if(loco||wc>0){const S=AN[4],q=(e.f%.5)/.5,g=S*2;if(g<1&&q>g){const vuole=C+.50*Math.max(0,Math.min(4.5,1+.37*e.v)-C),x=(vuole-C)/(C*(1-g)*.64+1e-6);C*=1+Math.min(1.1,x)*Math.sin((q-g)/(1-g)*Math.PI)}}e.f+=(Math.abs(av)>d*.5?av:d)/C;e.f-=Math.floor(e.f);if(ciclo)k=e.f}else if(n=='guardia'){e.f+=d/.8;e.f-=Math.floor(e.f);k=e.f}
   if(e.m!==nome){if(e.m!==-1&&!stacco){e.da=Float32Array.from(e.l);e.w=0;e.dw=0;if(DESTRO[nome]&&wc>.3)e.f=.06}e.m=nome}
   this.osso(m0,k,e.l);if(wm>.001){const B=this.tmp;this.osso(m1,k,B);for(let j=0;j<204;j++)e.l[j]+=(B[j]-e.l[j])*wm}
   if(wc>.01){const G=e.gb||(e.gb=new Float32Array(204)),B=this.tmp;this.osso(this.per[AN[0]],e.f,G);if(AN[2]>.001){this.osso(this.per[AN[1]],e.f,B);for(let j=0;j<204;j++)G[j]+=(B[j]-G[j])*AN[2]}
    const D=DESTRO[n],cd=D?wc*lis((k-D[0])/D[1]):wc;KB.fill(0);KB[0]=wc;KB[1]=wc*.6;KB[2]=wc*.25;KB[11]=KB[13]=KB[15]=wc;KB[12]=KB[14]=KB[16]=cd;e.cd=cd;fondi(e.l,G,KB,e.l)}
   if(e.w<1){if(!e.dw){let q=0;for(const o of[0,24])for(let j=0;j<3;j++)q+=Math.abs(e.da[o+4+j]-e.l[o+4+j]);e.dw=.17+Math.min(.27,q*.055+Math.abs(e.da[7]+e.da[5]*.985-e.l[7]-e.l[5]*.985)*.22)}   // piu' la posa e' lontana, piu' tempo ci mette
    e.w=Math.min(1,e.w+dt/e.dw);if(e.w<1)fondi(e.da,e.l,lis(e.w),e.l)}
   const strano=u.paz&&u.paz.u[i],corpo=strano?strano[0]:1;{const s=Math.pow(.25,dt);e.qx=stacco?0:(e.qx||0)*s;e.qz=stacco?0:(e.qz||0)*s}e.X=e.x+e.qx;e.Z=e.z+e.qz;e.nome=n;e.k83=k;this.posa(e.l,e.o,e.X,mix(h[2],q[2],w)/100,e.Z,Math.atan2(cB,sB),corpo);if(Math.abs(e.gy)>.03)this.torci(e,-Math.max(-.85,Math.min(.85,e.gy)));if((loco||wc>.6)&&corpo==1)this.basso(e);e.testa=u.paz?u.paz.testa*(strano?strano[1]:1):1;
   // inerzia: il busto si piega dove accelera o frena, e gli urti lo spostano; le gambe si riadattano (piedi)
   const piedi=IN_PIEDI.has(n)&&Math.abs(q[2])<3&&Math.abs(corpo-1)<.02;{const t=piedi?1:0,c=v=>Math.max(-.17,Math.min(.17,v)),m3=morb(.14,dt);e.lx+=(c(e.ax*.021)*t+e.ux-e.lx)*m3;e.lz+=(c(e.az*.021)*t+e.uz-e.lz)*m3;const s=Math.pow(.02,dt);e.ux*=s;e.uz*=s}
   if(piedi)this.piega(e);e.pie=piedi&&e.vede!==false;e.app=loco||wc>.55?AN[4]:0;e.lib=!loco&&wc>.55&&DESTRO[n]&&e.cd<.9;if(!e.pie)e.pp=null;
   if(Math.abs(corpo-1)<.02&&e.vede!==false)this.sguardo(e,TESTA_SUA.has(n)?0:u.occhi,occhi,n=='rovesciata',dt,i)});
  this.urti(u);this.corpi(u);this.g.forEach(e=>{if(e.pie&&e.x!==undefined)this.piedi(e,dt)});if(u.cam!=8&&!u.festa)this.mani(u,dt);else this.g.forEach(e=>{e.ma=null});this.palmi(u);const tenuta=this.inMano(u,b,dt);if(!tenuta)this.tocco(u,b,dt);this.portano(u,p,w);this.g.forEach(e=>{if(e.x!==undefined){this.spalle(e.o);if(e.testa>1.01)this.testone(e.o,e.testa)}});this.rotola(tenuta||b,!!tenuta);
  if(u.cane)this.cagnolino(u,p,w,dt,X,Z);
  this.regia(u,b,dt)}
 /** Biagio (rifatto il 26/12): trotto o galoppo secondo la velocita' vera, il ciclo avanza coi metri (zampe che non pattinano); orecchie, testa e coda sono molle: arrivano in ritardo e rimbalzano; ogni tanto sbatte gli occhi */
 ossoCane(m,k,o){const q=this.cp[this.mosse[m].n];k=((k%1)+1)%1;const x=k*q.q,i=Math.floor(x),f=x-i,a=(q.da+i%q.q)*228,b=(q.da+(i+1)%q.q)*228,P=this.cb;for(let j=0;j<228;j++)o[j]=P[a+j]+(P[b+j]-P[a+j])*f}
 cagnolino(u,p,w,dt,X,Z){const q=u.cane,h=p.cane&&Math.abs(p.cane[0]-q[0])<150?p.cane:q,e=(this.ca||(this.ca={l:new Float32Array(228),o:new Float32Array(228),f:0,v:0,S:[0,0,0,0,0,0,0,0]})),SC=1.35,T=Math.max(dt,.004);
  const x=X(mix(h[0],q[0],w)),z=Z(mix(h[1],q[1],w)),d=e.x===undefined?0:Math.hypot(x-e.x,z-e.z),salto=e.x===undefined||d>1;const y0=e.y===undefined?q[2]/1000:e.y;let dy=giro(q[2]/1000-y0);const g=9*dt;dy=Math.max(-g,Math.min(g,dy*morb(.22,dt)));e.y=y0+dy;e.x=x;e.z=z;if(salto){e.v=0;e.S.fill(0);e.pt=null}else e.v+=(Math.min(14,d/T)-e.v)*morb(.2,dt);
  const TR=this.per.c_trotta,GA=this.per.c_galoppa;let m=q[3],k=q[4]/1000;if(m==TR||m==GA){e.ga=e.v>(e.ga?2.5:3.1);m=e.v<.12&&!salto?this.per.c_fermo:e.ga?GA:TR;
   if(!salto){const C=(m==GA?CICLO_CANE[1]:CICLO_CANE[0])*SC;e.f=(e.f+Math.min(d/C,4.6*T))%1}k=m==TR||m==GA?e.f:(this.ora*.22)%1}
  if(e.m!==m){if(e.m!==undefined&&!salto){e.da=Float32Array.from(e.l);e.w=0}e.m=m}this.ossoCane(m,k,e.l);if(e.w<1&&e.da){e.w=Math.min(1,e.w+dt/.20);const s=lis(e.w);for(let j=0;j<228;j++)e.l[j]=e.da[j]+(e.l[j]-e.da[j])*s}
  this.posa(e.l,e.o,x,0,z,e.y,SC);const o=e.o,t=this.pt(o,3,0,.66,.27),S=e.S;
  if(!e.pt){e.pt=t;e.vt=[0,0,0]}const vt=t.map((v,i)=>(v-e.pt[i])/T),at=vt.map((v,i)=>Math.max(-60,Math.min(60,(v-e.vt[i])/T)));e.pt=t;e.vt=vt;
  const cy=Math.cos(e.y),sy=Math.sin(e.y),av=at[0]*sy+at[2]*cy,la=at[0]*cy-at[2]*sy,vg=dy/T,N=Math.max(1,Math.ceil(T/.008)),H=T/N,molla=(i,F,om,ze)=>{for(let n=0;n<N;n++){S[i+1]+=(F-om*om*S[i]-2*ze*om*S[i+1])*H;S[i]+=S[i+1]*H}S[i]=Math.max(-.75,Math.min(.75,S[i]))};
  molla(0,av*1.8+at[1]*1.7,17,.24);molla(2,la*2.4-vg*26,15,.20);molla(4,-vg*42,13,.26);molla(6,av*.5+at[1]*.35,15,.42);
  const R=[cy,0,-sy],A=[sy,0,cy],U=[0,1,0];
  if(Math.abs(S[6])>.002){const c=this.pt(o,3,0,.60,.25);for(const b of[3,4,5])this.ruota(o,b,R,Math.max(-.16,Math.min(.16,-S[6])),c)}
  for(const[b,s]of[[4,1],[5,-1]]){const c=this.pt(o,b,s*.0835,.7096,.2526);this.ruota(o,b,R,(S[0]<-.42?-.42:S[0])*(s>0?1:.9),c);this.ruota(o,b,A,S[2]*.8+s*Math.min(.35,Math.abs(S[0])*.35),c)}
  {const c=this.pt(o,6,0,.45,-.285);this.ruota(o,6,U,S[4],c)}
  e.bat=(e.bat===undefined?2:e.bat)-dt;if(e.bat<-.16)e.bat=1.6+Math.random()*3.4;e.occhi=e.bat<0?Math.sin(-e.bat/.16*Math.PI):0}
 /** gira un osso di a radianti attorno all'asse n (unitario) che passa per C */
 ruota(o,b,n,a,C){if(Math.abs(a)<1e-4)return;const r=b*12,c=Math.cos(a),s=Math.sin(a),t=1-c,[x,y,z]=n,R=[c+x*x*t,x*y*t-z*s,x*z*t+y*s,y*x*t+z*s,c+y*y*t,y*z*t-x*s,z*x*t-y*s,z*y*t+x*s,c+z*z*t];for(let j=0;j<4;j++){const q=j==3,p=o[r+j]-(q?C[0]:0),v=o[r+4+j]-(q?C[1]:0),w=o[r+8+j]-(q?C[2]:0);o[r+j]=R[0]*p+R[1]*v+R[2]*w+(q?C[0]:0);o[r+4+j]=R[3]*p+R[4]*v+R[5]*w+(q?C[1]:0);o[r+8+j]=R[6]*p+R[7]*v+R[8]*w+(q?C[2]:0)}}
 /** la palla rotola quanto si sposta; se e' tenuta in mano non gira */
 rotola(b,ferma){const v=this.bola?V.sub(b,this.bola):[0,0,0],D=Math.hypot(...v);
  if(!ferma&&D>1e-3&&D<4){const ax=V.cr([0,1,0],v.map(q=>q/D)),n=Math.hypot(...ax);if(n>1e-3){const a=Math.min(.9,D/.13),c=Math.cos(a),s=Math.sin(a),[x,y,z]=ax.map(q=>q/n),R=[[c+x*x*(1-c),x*y*(1-c)-z*s,x*z*(1-c)+y*s],[y*x*(1-c)+z*s,c+y*y*(1-c),y*z*(1-c)-x*s],[z*x*(1-c)-y*s,z*y*(1-c)+x*s,c+z*z*(1-c)]],o=this.rot;this.rot=R.map(r=>[0,1,2].map(j=>r[0]*o[0][j]+r[1]*o[1][j]+r[2]*o[2][j]))}}
  if(D>1e-3&&D<4)this.vbola=v;this.bola=b}
 /** gira il busto sopra il bacino di [a] radianti (attorno alla verticale): meta' alla vita, tutto dal petto in su, braccia comprese */
 torci(e,a){const o=e.o,q=[0,1,2].map(r=>o[r*4]*0+o[r*4+1]*1.085+o[r*4+3]);for(let b=1;b<11;b++){const w=b==1?a*.5:a,c=Math.cos(w),s=Math.sin(w),k=b*12;for(let j=0;j<4;j++){const x=o[k+j]-(j==3?q[0]:0),z=o[k+8+j]-(j==3?q[2]:0);o[k+j]=c*x+s*z+(j==3?q[0]:0);o[k+8+j]=-s*x+c*z+(j==3?q[2]:0)}}}
 /** corsa radente: fra un passo e l'altro il corpo si stacca pochi centimetri, non quindici (25/12: sembravano fluttuare) */
 basso(e){const o=e.o;let m=9;for(let l=0;l<2;l++){const r=(15+l)*12,x=l?-.105:.105;for(const z of[-.05,.05,.16])m=Math.min(m,o[r+4]*x+o[r+6]*z+o[r+7])}if(m>.024){const d=(m-.024)*.74;for(let r=7;r<204;r+=12)o[r]-=d}}
 /** inclina tutto il corpo attorno ai piedi: (lx,lz) = verso e radianti */
 piega(e){const a=Math.hypot(e.lx,e.lz);if(a<.004)return;const ax=e.lz/a,az=-e.lx/a,c=Math.cos(a),s=Math.sin(a),t=1-c,R=[c+ax*ax*t,-az*s,ax*az*t,az*s,c,-ax*s,ax*az*t,ax*s,c+az*az*t],o=e.o;
  for(let r=0;r<204;r+=12){o[r+3]-=e.X;o[r+11]-=e.Z;for(let j=0;j<4;j++){const p=o[r+j],q=o[r+4+j],w=o[r+8+j];o[r+j]=R[0]*p+R[1]*q+R[2]*w;o[r+4+j]=R[3]*p+R[4]*q+R[5]*w;o[r+8+j]=R[6]*p+R[7]*q+R[8]*w}o[r+3]+=e.X;o[r+11]+=e.Z}}
 /** corpi che si toccano correndo: tutti e due sentono il colpo (il busto si sposta) */
 urti(u){const G=this.g,N=Math.min(22,u.g.length);for(let i=0;i<N;i++)for(let j=i+1;j<N;j++){const a=G[i],b=G[j];if(a.x===undefined||b.x===undefined)continue;const x=b.x-a.x,z=b.z-a.z,d=Math.hypot(x,z);if(d>.85||d<.01)continue;const v=((a.vx-b.vx)*x+(a.vz-b.vz)*z)/d;if(v<1.2)continue;const f=Math.min(.05,v*.007)*(1-d/.95)*2;a.ux=Math.max(-.2,Math.min(.2,a.ux-x/d*f));a.uz=Math.max(-.2,Math.min(.2,a.uz-z/d*f));b.ux=Math.max(-.2,Math.min(.2,b.ux+x/d*f));b.uz=Math.max(-.2,Math.min(.2,b.uz+z/d*f))}}
 /** nessuno dentro un altro (26/12): si confrontano i corpi veri, posa per posa; chi e' libero si sposta quanto basta, chi ha la palla quasi niente */
 corpi(u){const G=this.g,N=Math.min(G.length,u.g.length),pun=e=>{if(!e.pu){e.pu=CORPO.map(()=>[0,0,0])}const o=e.o;for(let i=0;i<CORPO.length;i++){const c=CORPO[i],r=c[0]*12,p=e.pu[i];p[0]=o[r]*c[1]+o[r+1]*c[2]+o[r+2]*c[3]+o[r+3];p[1]=o[r+4]*c[1]+o[r+5]*c[2]+o[r+6]*c[3]+o[r+7];p[2]=o[r+8]*c[1]+o[r+9]*c[2]+o[r+10]*c[3]+o[r+11]}return e.pu};
  const muovi=(e,x,z)=>{let nx=e.qx+x,nz=e.qz+z;const l=Math.hypot(nx,nz);if(l>.9){nx*=.9/l;nz*=.9/l}x=nx-e.qx;z=nz-e.qz;e.qx=nx;e.qz=nz;e.X+=x;e.Z+=z;for(let r=3;r<204;r+=12){e.o[r]+=x;e.o[r+8]+=z}};
  for(let giri=0;giri<2;giri++)for(let i=0;i<N;i++){const a=G[i];if(a.x===undefined||a.vede===false&&giri)continue;for(let j=i+1;j<N;j++){const b=G[j];if(b.x===undefined)continue;let dx=b.X-a.X,dz=b.Z-a.Z;const d=Math.hypot(dx,dz);if(d>1.9||(a.vede===false&&b.vede===false))continue;
   if(LIBERI.has(a.nome)&&LIBERI.has(b.nome))continue;const fa=FISSI.test(a.nome),fb=FISSI.test(b.nome);if(fa&&fb)continue;if(d<.03){dx=(i+j)%2?1:-1;dz=.4}const l=Math.hypot(dx,dz);dx/=l;dz/=l;
   const A=pun(a),B=pun(b);let t=0;for(let p=0;p<CORPO.length;p++)for(let q=0;q<CORPO.length;q++){const R=CORPO[p][4]+CORPO[q][4],x=B[q][0]-A[p][0],y=B[q][1]-A[p][1],z=B[q][2]-A[p][2],m=x*x+y*y+z*z;if(m>=R*R)continue;const k=x*dx+z*dz,s=-k+Math.sqrt(Math.max(0,k*k-m+R*R));if(s>t)t=s}
   if(t<.004)continue;t=Math.min(t,.7);const pa=fa?0:i==u.p?.15:1,pb=fb?0:j==u.p?.15:1,s=pa+pb;muovi(a,-dx*t*pa/s,-dz*t*pa/s);muovi(b,dx*t*pb/s,dz*t*pb/s)}}}
 /** mano addosso all'avversario vicino: si tiene a distanza, protegge il pallone, lo marca (contatto vero: la mano arriva sul busto) */
 mani(u,dt){const G=this.g,V0=this.vesti,N=Math.min(22,u.g.length),m=morb(.16,dt);for(let i=0;i<N;i++){const e=G[i];e.ma=null}
  if(V0)for(let i=0;i<N;i++){const a=G[i],va=V0[i];if(a.x===undefined||a.vede===false||!va||!va.gioca||!MANI.has(a.nome))continue;let best=null,bd=.98;for(let j=0;j<N;j++){if(j==i)continue;const b=G[j],vb=V0[j];if(b.x===undefined||!vb||!vb.gioca||vb.sq==va.sq)continue;const d=Math.hypot(b.X-a.X,b.Z-a.Z);if(d<bd){bd=d;best=b}}
   if(!best)continue;const C=this.pt(best.o,1,0,1.20,0),S0=this.pt(a.o,5,...PERNO[5]),S1=this.pt(a.o,6,...PERNO[6]),h=(S,Q)=>Math.hypot(S[0]-Q[0],S[2]-Q[2]),l=h(S0,C)<h(S1,C)?0:1,S=l?S1:S0,dx=S[0]-C[0],dz=S[2]-C[2],q=Math.hypot(dx,dz)||1,T=[C[0]+dx/q*.175,Math.min(C[1]+.06,S[1]-.10),C[2]+dz/q*.175],av=(a.o[24+2]*dx+a.o[32+2]*dz)/q;
   if(av>.55||Math.hypot(T[0]-S[0],T[1]-S[1],T[2]-S[2])>.56)continue;a.ma={l,T,k:lis((.98-bd)/.22)*(i==u.p?.8:1)}}
  for(let i=0;i<N;i++){const a=G[i];if(a.ma){if(a.ml!==a.ma.l&&(a.mk||0)>.08){a.mk*=1-m*1.6;a.ma.l=a.ml;continue}a.ml=a.ma.l;a.mk=(a.mk||0)+(a.ma.k-(a.mk||0))*m;this.braccio(a.o,a.ml,a.ma.T,a.mk);a.mt=a.ma.T}else if(a.mk>.02&&a.mt&&a.x!==undefined){a.mk*=1-m*1.4;const S=this.pt(a.o,5+a.ml,...PERNO[5+a.ml]);if(Math.hypot(a.mt[0]-S[0],a.mt[2]-S[2])<.6)this.braccio(a.o,a.ml,a.mt,a.mk);else a.mk=0}else a.mk=0}}
 /** le mani non entrano nel corpo di un altro: se ci finirebbero dentro, si fermano sulla maglia */
 palmi(u){const G=this.g,N=Math.min(G.length,u.g.length),T=[[0,.98,.165],[1,1.16,.160],[2,1.36,.175],[4,1.71,.125],[2,1.46,.150]];for(let i=0;i<N;i++){const a=G[i];if(a.x===undefined||a.vede===false||LIBERI.has(a.nome)||/^foto_/.test(a.nome))continue;for(let j=0;j<N;j++){const b=G[j];if(j==i||b.x===undefined||LIBERI.has(b.nome)||Math.hypot(b.X-a.X,b.Z-a.Z)>1.15)continue;
   for(let l=0;l<2;l++){if(a.ma&&a.ml==l)continue;const s=l?-1:1,p=this.pt(a.o,9+l,s*.573,.933,-.003),w=this.pt(a.o,9+l,...PERNO[9+l]);let g=null,m=0;for(const[q,y,R0]of T){const c=this.pt(b.o,q,0,y,0),d=V.sub(p,c),n=Math.hypot(...d),R=R0+.045;if(n<R&&R-n>m){m=R-n;const S=[a.X-c[0],0,a.Z-c[2]],h=Math.hypot(S[0],S[2])||1,v=n<.05?[S[0]/h,0,S[2]/h]:V.nz([d[0]/n+S[0]/h*.8,d[1]/n*.6,d[2]/n+S[2]/h*.8]);g=v.map((x,k)=>c[k]+x*R-p[k])}}if(g)this.braccio(a.o,l,w.map((v,k)=>v+g[k]),1)}}}}
 /** piede sul pallone: chi conduce, passa, tira o controlla lo tocca davvero con la scarpa; le scarpe degli altri non ci entrano dentro */
 tocco(u,b,dt){const G=this.g,N=Math.min(G.length,u.g.length),pt=(o)=>(q,x,y,z)=>this.pt(o,q,x,y,z);if(b[1]>.75)return;const m=morb(.34,dt),RP=.13,RS=.048;
  for(let i=0;i<N;i++){const e=G[i];if(e.x===undefined||e.vede===false)continue;const lontano=Math.hypot(e.X-b[0],e.Z-b[2])>1.55;if(lontano||!IN_PIEDI.has(e.nome)){e.tk=null;continue}
   const f=pt(e.o),K=e.tk||(e.tk=[0,0]),P=[0,1].map(l=>f(15+l,(l?-1:1)*.105,.045,.145)),D=P.map(p=>Math.hypot(p[0]-b[0],p[1]-b[1],p[2]-b[2])),calcia=CALCI.has(e.nome),mio=i==u.p||calcia,R=calcia?.80:.52,c=D[0]<=D[1]?0:1;
   for(let l=0;l<2;l++){const giu=e.pp&&e.pp[l]&&e.pp[l].su,voglio=mio&&l==c?lis((R-D[l])/(R-.21))*(giu&&!calcia?.30:1):0;K[l]+=(voglio-K[l])*m;const s=l?-1:1;
    if(K[l]>.02){const d=[P[l][0]-b[0],P[l][2]-b[2]],q=Math.hypot(...d)||1,T=[b[0]+d[0]/q*(RP+RS-.008),Math.max(.05,b[1]-.045),b[2]+d[1]/q*(RP+RS-.008)];let g=V.sub(T,P[l]).map(v=>v*K[l]);const n=Math.hypot(...g);if(n>.34)g=g.map(v=>v*.34/n);this.gamba(e.o,l,s,g,f)}
    for(const z of[.145,.02]){const p=f(15+l,s*.105,.045,z),d=V.sub(p,b),n=Math.hypot(...d);if(n<RP+RS-.012&&n>.01){const k=(RP+RS-.010-n)/n;this.gamba(e.o,l,s,[d[0]*k,Math.max(0,d[1]*k*.5),d[2]*k],f)}}}}}
 /** piedi piantati (rifatto il 26/12): il piede che appoggia resta fermo sull'erba, punta compresa, finche' il passo non lo stacca; se deve spostarsi si alza, non striscia.
  *  e.app = quota del ciclo con il piede a terra (0 = in piedi: conta l'altezza). Il bacino scende di qualche centimetro se la gamba non ci arriva. */
 piedi(e,dt){const o=e.o,P=e.pp||(e.pp=[{h:0},{h:0}]),pt=(b,x,y,z)=>this.pt(o,b,x,y,z),F=[],T=Math.max(dt,.004),corre=e.app>0;
  for(let l=0;l<2;l++){const s=l?-1:1,p=P[l],r=(15+l)*12;
   if(p.su){const a=giro(p.a-Math.atan2(o[r+2],o[r+10])),mx=corre?.75:.40,q=Math.max(-mx,Math.min(mx,a));if(Math.abs(q)>.004)this.gira(o,15+l,q,pt(15+l,s*.10,.082,-.018))}
   const c=pt(15+l,s*.105,0,.05),y=Math.min(c[1],pt(15+l,s*.105,0,-.05)[1],pt(15+l,s*.105,0,.16)[1]),ph=(e.f+(l?.5:0))%1;
   let vuole=corre?(ph<e.app||ph>.955)&&y<.10&&!(l&&e.lib):y<.032;p.passo=Math.max(0,(p.passo||0)-dt);
   const altro=P[1-l];
   if(p.su){const dx=p.x-c[0],dz=p.z-c[2],D=Math.hypot(dx,dz),lim=corre?.42:.15,ruota=Math.abs(giro(p.a-Math.atan2(o[r+2],o[r+10])));p.ox=dx;p.oz=dz;p.t=(p.t||0)+dt;
    // 26/12 sera: da fermi i piedi non restano storti rispetto al corpo (allenatori): dopo mezzo secondo un passettino li rimette a posto, uno alla volta
    const storto=!corre&&altro.su&&(ruota>.30||p.t>.5&&(ruota>.13||D>.06));
    if(!vuole)p.su=false;else if(storto||D>lim&&(corre||altro.su||D>lim*1.9)){p.su=false;p.passo=corre?.10:.24}}
   if(!p.su){const k=Math.pow(corre?.0006:.00002,dt);p.ox=(p.ox||0)*k;p.oz=(p.oz||0)*k;
    if(vuole&&!p.passo){p.su=true;p.t=0;p.x=c[0]+p.ox;p.z=c[2]+p.oz;p.a=Math.atan2(o[r+2],o[r+10])}}
   const X=c[0]+p.ox,Z=c[2]+p.oz,v=p.px===undefined?0:Math.hypot(X-p.px,Z-p.pz)/T;p.px=X;p.pz=Z;
   const alto=p.su?0:Math.min(corre&&ph>.8?.034:.055,Math.max(0,v-.12)*.045);p.h+=(alto-p.h)*morb(p.su?.55:.50,dt);
   F.push([s,p,y])}
  // quanto deve scendere il bacino perche' il piede piantato resti raggiungibile
  let giu=0;for(let l=0;l<2;l++){const[s,p,y]=F[l];if(!p.su)continue;const sc=y>p.h?Math.min(.09,y-p.h):0;const H=pt(11+l,s*.092,.955,0),C=pt(15+l,s*.10,.082,-.018),x=C[0]+p.ox-H[0],z=C[2]+p.oz-H[2],q=.872*.872-x*x-z*z,a=q>0?Math.sqrt(q):.5;giu=Math.max(giu,Math.min(.10,H[1]-C[1]+sc-a))}
  e.giu=(e.giu||0)+(giu-(e.giu||0))*morb(giu>(e.giu||0)?.55:.12,dt);if(e.giu>.001)for(let r=7;r<204;r+=12)o[r]-=e.giu;
  for(let l=0;l<2;l++){const[s,p,y0]=F[l],y=y0-e.giu,suolo=p.su?Math.max(-.004,p.h):Math.max(p.h,-.004),oy=y<suolo?suolo-y:p.su&&y>suolo?-Math.min(y-suolo,.09):0;if(Math.abs(p.ox)+Math.abs(p.oz)+Math.abs(oy)<.001)continue;this.gamba(o,l,s,[p.ox,oy,p.oz],pt)}}
 /** gira un osso di a radianti attorno alla verticale che passa per C */
 gira(o,b,a,C){const r=b*12,c=Math.cos(a),s=Math.sin(a);for(let j=0;j<4;j++){const x=o[r+j]-(j==3?C[0]:0),z=o[r+8+j]-(j==3?C[2]:0);o[r+j]=c*x+s*z+(j==3?C[0]:0);o[r+8+j]=-s*x+c*z+(j==3?C[2]:0)}}
 gamba(o,l,s,d,pt){const H=pt(11+l,s*.092,.955,0),K=pt(13+l,s*.098,.512,.004),C=pt(15+l,s*.10,.082,-.018),a=.4433,b=.4306;let T=V.sub([C[0]+d[0],C[1]+d[1],C[2]+d[2]],H),D=Math.hypot(...T);const M=(a+b)*.9985,q=Math.min(M,Math.max(.12,D));T=T.map(v=>v/D);
  const A2=T.map((v,j)=>H[j]+v*q),x=(a*a-b*b+q*q)/(2*q),h=Math.sqrt(Math.max(0,a*a-x*x));let p=V.sub(K,H);const t=V.dt(p,T);p=p.map((v,j)=>v-T[j]*t);let n=Math.hypot(...p);if(n<1e-4){const r=(15+l)*12;p=[o[r+2],o[r+6],o[r+10]];const w=V.dt(p,T);p=p.map((v,j)=>v-T[j]*w);n=Math.hypot(...p)||1}
  const K2=H.map((v,j)=>v+T[j]*x+p[j]/n*h);this.volta(o,11+l,V.sub(K,H),V.sub(K2,H),H,H);this.volta(o,13+l,V.sub(C,K),V.sub(A2,K2),K,K2);const r=(15+l)*12;o[r+3]+=A2[0]-C[0];o[r+7]+=A2[1]-C[1];o[r+11]+=A2[2]-C[2]}
 /** gli occhi seguono la palla: testa e collo girano piano, entro i limiti umani; se la palla e' alle spalle guardano avanti */
 sguardo(e,si,b,alto,dt,i){const o=e.o,H=[o[48]*0+o[49]*1.64+o[50]*-.004+o[51],o[53]*1.64+o[54]*-.004+o[55],o[57]*1.64+o[58]*-.004+o[59]],d=[b[0]-H[0],b[1]-H[1],b[2]-H[2]],c=j=>o[24+j]*d[0]+o[28+j]*d[1]+o[32+j]*d[2],x=c(0),y=c(1),z=c(2),l=Math.hypot(x,z);
  let ya=Math.atan2(x,z),pi=Math.atan2(y,l);const dietro=Math.abs(ya)>2.1&&!alto;if(dietro||Math.hypot(...d)<.3)si=0;ya=Math.max(-1.2,Math.min(1.2,ya));pi=Math.max(-.62,Math.min(alto?1.1:.72,pi));if(alto&&Math.abs(x)<.4&&z<0){ya=0;pi=1.1}
  const k=morb(.13,dt);e.sk=(e.sk||0)+(si*(.86+.10*Math.sin(this.ora*.4+i*2.1))-(e.sk||0))*morb(.09,dt);e.sy=(e.sy||0)+(ya-(e.sy||0))*k;e.sp=(e.sp||0)+(pi-(e.sp||0))*k;if(e.sk<.01)return;
  const cy=Math.cos(e.sy),sy=Math.sin(e.sy),cp=Math.cos(e.sp),sp=Math.sin(e.sp),L=[cy,-sy*sp,sy*cp,0,0,cp,sp,0,-sy,-cy*sp,cy*cp,0],T=this.mira||(this.mira=new Float32Array(12));
  for(let r=0;r<3;r++)for(let j=0;j<3;j++)T[r*4+j]=o[24+r*4]*L[j]+o[25+r*4]*L[4+j]+o[26+r*4]*L[8+j];
  const p3=PERNO[3],p4=PERNO[4],J=[0,1,2].map(r=>o[36+r*4]*p3[0]+o[37+r*4]*p3[1]+o[38+r*4]*p3[2]+o[39+r*4]);mezza(o,36,T,0,e.sk*.45,o,36);mezza(o,48,T,0,e.sk,o,48);
  for(let r=0;r<3;r++){const a=36+r*4,q=48+r*4;o[a+3]=J[r]-(o[a]*p3[0]+o[a+1]*p3[1]+o[a+2]*p3[2]);const h=o[a]*p4[0]+o[a+1]*p4[1]+o[a+2]*p4[2]+o[a+3];o[q+3]=h-(o[q]*p4[0]+o[q+1]*p4[1]+o[q+2]*p4[2])}}
 /** Modalità Testoni: la testa cresce attorno al collo */
 testone(o,k){const p=[0,1.60,-.01],j=[0,1,2].map(r=>o[48+r*4]*p[0]+o[49+r*4]*p[1]+o[50+r*4]*p[2]+o[51+r*4]);for(let r=0;r<3;r++){const a=48+r*4;for(let c=0;c<3;c++)o[a+c]*=k;o[a+3]=j[r]-(o[a]*p[0]+o[a+1]*p[1]+o[a+2]*p[2])}}
 /** simboli degli effetti (emoji e scritte da fumetto) su una sola immagine 8x8 */
 simboli(L){const N=160,[c,x]=tela(N*8,N*8);x.textAlign='center';x.textBaseline='middle';L.forEach((t,i)=>{const a=(i%8+.5)*N,b=((i>>3)+.5)*N;if(/[A-Z]/.test(t)){let d=60;x.font=`italic 900 ${d}px Arial,Roboto,sans-serif`;const l=x.measureText(t).width;d*=Math.min(1.2,(N-18)/l);x.font=`italic 900 ${d}px Arial,Roboto,sans-serif`;x.lineJoin='round';x.save();x.translate(a,b);x.rotate(-.12);x.lineWidth=d*.34;x.strokeStyle='#14161c';x.strokeText(t,0,0);x.lineWidth=d*.16;x.strokeStyle='#e8202a';x.strokeText(t,0,0);x.fillStyle='#ffe620';x.fillText(t,0,0);x.restore()}else{x.font=`${N*.74}px "Noto Color Emoji","Apple Color Emoji",sans-serif`;x.fillStyle='#fff';x.fillText(t,a,b+N*.04)}});this.simb=this.m.tex(c,false,true);const m=this.m;if(!m.P.x)m.P.x=m.prog(VS_X,FS_X)}   // si prepara qui, a stadio gia' pronto: l'avvio resta veloce
 /** particelle: x,y,z,grandezza in cm, colore, trasparenza, forma (EffettiSpeciali.messaggio) */
 effetti(a){this.fx=a&&a.length?a:null}
 disegnaEffetti(m,L){const a=this.fx;if(!a||!m.P.x)return;const g=m.g,n=a.length/7|0,W=this.fxv&&this.fxv.length>=n*60?this.fxv:(this.fxv=new Float32Array(Math.max(280,n)*60)),C=this.vista;let i=0;
  const av=V.nz(V.sub(C.M,C.P)),de=V.nz(V.cr(av,[0,1,0])),su=V.cr(de,av),vb=this.vbola||[1,0,0],lb=Math.hypot(...vb)||1,di=vb.map(v=>v/lb);
  for(let k=0;k<n;k++){const o=k*7,x=a[o]/100-52.5,y=a[o+2]/100,z=34-a[o+1]/100,s=a[o+3]/100,c=a[o+4],A=a[o+5]/255,F=a[o+6];let e=de,h=su,sx=s,sy=s;if(F>=10){sx=sy=s*.5}else if(F==3){e=[1,0,0];h=[0,0,-1]}else if(F==5){e=di;h=su;sy=.05}else if(F==2){const r=k*1.7+this.ora*6;e=[Math.cos(r)*de[0],Math.sin(r),Math.cos(r)*de[2]];h=[su[0],Math.cos(r*.7),su[2]];sx=sy=s*.5}
   for(const[p,q]of[[-1,-1],[1,-1],[1,1],[-1,-1],[1,1],[-1,1]]){W[i++]=x+e[0]*p*sx+h[0]*q*sy;W[i++]=Math.max(.015,y+e[1]*p*sx+h[1]*q*sy);W[i++]=z+e[2]*p*sx+h[2]*q*sy;W[i++]=p;W[i++]=q;W[i++]=(c>>16&255)/255;W[i++]=(c>>8&255)/255;W[i++]=(c&255)/255;W[i++]=A;W[i++]=F}}
  if(!this.fxa){this.fxa=g.createVertexArray();this.fxb=g.createBuffer();g.bindVertexArray(this.fxa);g.bindBuffer(g.ARRAY_BUFFER,this.fxb);let q=0;[3,2,4,1].forEach((d,j)=>{g.enableVertexAttribArray(j);g.vertexAttribPointer(j,d,g.FLOAT,false,40,q);q+=d*4})}
  g.bindVertexArray(this.fxa);g.bindBuffer(g.ARRAY_BUFFER,this.fxb);g.bufferData(g.ARRAY_BUFFER,W.subarray(0,i),g.DYNAMIC_DRAW);const w=m.P.x;g.useProgram(w.p);g.uniformMatrix4fv(w.u.uVP,false,m.VP);g.uniform1f(w.u.uLuce,L.cielo[0]*.9+L.col[0]*.34);if(this.simb)m.att(w.u.uTex,0,this.simb);g.blendFunc(g.ONE,g.ONE_MINUS_SRC_ALPHA);g.drawArrays(g.TRIANGLES,0,i/10);g.blendFunc(g.SRC_ALPHA,g.ONE_MINUS_SRC_ALPHA);g.bindVertexArray(null)}
 /** ossa 17 e 18: la spalla a meta' strada fra petto e braccio, per la stoffa */
 spalle(o){for(let l=0;l<2;l++){const b=(17+l)*12,a=(5+l)*12,p=PERNO[5+l];mezza(o,24,o,a,.5,o,b);for(let r=0;r<3;r++){const h=o[a+r*4]*p[0]+o[a+r*4+1]*p[1]+o[a+r*4+2]*p[2]+o[a+r*4+3];o[b+r*4+3]=h-(o[b+r*4]*p[0]+o[b+r*4+1]*p[1]+o[b+r*4+2]*p[2])}}}
 pt(o,b,x,y,z){const r=b*12;return[o[r]*x+o[r+1]*y+o[r+2]*z+o[r+3],o[r+4]*x+o[r+5]*y+o[r+6]*z+o[r+7],o[r+8]*x+o[r+9]*y+o[r+10]*z+o[r+11]]}
 /** porta il polso del braccio l (0 sinistro, 1 destro) nel punto T, con peso k; il gomito resta dalla sua parte */
 braccio(o,l,T,k,polo,dita){const p=(b)=>this.pt(o,b,...PERNO[b]),S=p(5+l),E=p(7+l),W=p(9+l),a=.285,b=.255;T=W.map((v,j)=>v+(T[j]-v)*k);let d=V.sub(T,S),D=Math.hypot(...d);d=d.map(v=>v/(D||1));const q=Math.min((a+b)*.9985,Math.max(.10,D)),A2=d.map((v,j)=>S[j]+v*q),x=(a*a-b*b+q*q)/(2*q),h=Math.sqrt(Math.max(0,a*a-x*x));
  let g=polo||V.sub(E,S);const t=V.dt(g,d);g=g.map((v,j)=>v-d[j]*t);let n=Math.hypot(...g);if(n<.02){g=[o[24]*(l?-1:1)*.6-o[25]*.6,o[28]*(l?-1:1)*.6-o[29]*.6,o[32]*(l?-1:1)*.6-o[33]*.6];const z=V.dt(g,d);g=g.map((v,j)=>v-d[j]*z);n=Math.hypot(...g)||1}
  const E2=S.map((v,j)=>v+d[j]*x+g[j]/n*h),u=V.sub(W,E),w=V.sub(A2,E2);this.volta(o,5+l,V.sub(E,S),V.sub(E2,S),S,S);this.volta(o,7+l,u,w,E,E2);this.volta(o,9+l,u,w,W,A2);if(dita){const n=Math.hypot(...w),m=Math.hypot(...dita);this.volta(o,9+l,w,dita.map(v=>v/m*n),A2,A2)}}
 /** palla fra le mani: 1 portiere (la stringe al petto), 2 sotto il braccio (arbitro). Restituisce dove sta la palla */
 inMano(u,b,dt){const e=u.tiene>=0?this.g[u.tiene]:null;if(!e||e.x===undefined||!u.come){this.presa=null;return null}
  if(!this.presa||this.presa.i!=u.tiene)this.presa={i:u.tiene,t:0,da:this.bola||b,vola:e.m&&/^(tuffo|unamano)/.test(e.m)};const q=this.presa,o=e.o;q.t+=dt;let P;
  if(u.come==2)P=this.pt(o,0,.272,1.045,.05);
  else{const palmo=l=>{const s=l?-1:1;return this.pt(o,9+l,s*.578,.933,-.003)},A=palmo(0),B=palmo(1),C=this.pt(o,2,0,1.21,.285),k=q.vola?lis((q.t-.55)/.65):lis(q.t/.28);P=A.map((v,j)=>mix((v+B[j])/2,C[j],k))}
  const f=1-lis(q.t/.14);P=P.map((v,j)=>v+(q.da[j]-v)*(Math.hypot(...V.sub(q.da,P))<3?f:0));P[1]=Math.max(.12,P[1]);const w=lis(q.t/.16),X=[o[24],o[28],o[32]],Z=[o[26],o[30],o[34]],Y=[o[25],o[29],o[33]];
  if(u.come==2){const v=(x,y,z)=>X.map((q,j)=>q*x+Y[j]*y+Z[j]*z);this.braccio(o,0,this.pt(o,0,.418,1.035,.075),1,v(.9,-.05,-.45),v(-.62,-.76,.12))}
  else for(let l=0;l<2;l++){const s=l?-1:1;this.braccio(o,l,P.map((v,j)=>v+X[j]*s*.112-Z[j]*.055-Y[j]*.035),w)}
  return P}
 /** barella: i due medici tengono i manici; [x,y,altezza,giro,primo medico,secondo,portata] */
 portano(u,p,w){const q=u.bar;if(!q){this.let=null;return}const h=p.bar||q,m=j=>Math.abs(q[j]-h[j])>300?q[j]:mix(h[j],q[j],w),a=(h[3]+giro((q[3]-h[3])/1000)*1000*w)/1000,yaw=Math.atan2(Math.cos(a),-Math.sin(a)),c=Math.cos(yaw),s=Math.sin(yaw),P=[m(0)/100-52.5,m(2)/100,34-m(1)/100];
  this.let={P,R:[[c,0,s],[0,1,0],[-s,0,c]]};if(!q[6])return;for(let k=0;k<2;k++){const e=this.g[q[4+k]];if(!e||e.x===undefined)continue;const z=k?-1.12:1.12;for(let l=0;l<2;l++){const x=(l?-1:1)*.27;this.braccio(e.o,l,[P[0]+c*x+s*z,P[1]+.05,P[2]-s*x+c*z],1)}}}
 /** gira l'osso b da verso u a verso w; il punto da va in a */
 volta(o,b,u,w,da,a){u=V.nz(u);w=V.nz(w);const c=V.dt(u,w),x=V.cr(u,w),k=1/(1+Math.max(c,-.99)),R=[[c+x[0]*x[0]*k,x[0]*x[1]*k-x[2],x[0]*x[2]*k+x[1]],[x[0]*x[1]*k+x[2],c+x[1]*x[1]*k,x[1]*x[2]*k-x[0]],[x[0]*x[2]*k-x[1],x[1]*x[2]*k+x[0],c+x[2]*x[2]*k]],r=b*12;
  for(let j=0;j<4;j++){const p=o[r+j]-(j==3?da[0]:0),q=o[r+4+j]-(j==3?da[1]:0),z=o[r+8+j]-(j==3?da[2]:0);for(let i=0;i<3;i++)o[r+i*4+j]=R[i][0]*p+R[i][1]*q+R[i][2]*z+(j==3?a[i]:0)}}
 /** guinzaglio: un nastro tondo fra i punti; cose di Biagio: cappello, panino, pallina, limone */
 scenetta(m){const u=this.ult,X=q=>[q[0]/100-52.5,Math.max(.03,q[2]/100),34-q[1]/100];if(!u.corda)return;
  if(u.corda.length>1){const p=u.corda.map(X),o=[],r=.017,n=5;for(let i=0;i+1<p.length;i++){const d=V.nz(V.sub(p[i+1],p[i])),a=V.nz(V.cr(d,Math.abs(d[1])>.9?[1,0,0]:[0,1,0])),b=V.cr(d,a);for(let k=0;k<n;k++){const N=[k,k+1].map(t=>t/n*6.2832).map(t=>[0,1,2].map(j=>a[j]*Math.cos(t)+b[j]*Math.sin(t))),e=(q,t)=>p[q].map((v,j)=>v+N[t][j]*r);for(const[q,t]of[[0,0],[0,1],[1,1],[0,0],[1,1],[1,0]])o.push(...e(i+q,t),...N[t],1.0,.30,.02,0,0,3)}}
   const g=m.g;if(this.laccio)g.deleteVertexArray(this.laccio.v);this.laccio=m.geo($(o),[3,3,3,3]);m.usa(m.P.s);m.dis(this.laccio)}
  const I=[[1,0,0],[0,1,0],[0,0,1]],F=(c,s)=>{const o=[],N=12,pt=(i,j)=>{const a=i/N*Math.PI,b=j/N*6.2832;return[Math.sin(a)*Math.cos(b),Math.cos(a),Math.sin(a)*Math.sin(b)]};for(const[q,k,dy]of s)for(let i=0;i<N;i++)for(let j=0;j<N;j++)for(const z of[[0,0],[1,0],[1,1],[0,0],[1,1],[0,1]]){const e=pt(i+z[0],j+z[1]);o.push(e[0]*q[0],e[1]*q[1]+dy,e[2]*q[2],...e,...k,0,0,3)}return m.geo($(o),[3,3,3,3])};
  (this.forme||(this.forme=[F(0,[[[.13,.075,.13],[.03,.04,.10],.03],[[.19,.012,.19],[.02,.02,.05],0]]),F(0,[[[.13,.045,.06],[.62,.36,.12],.03],[[.125,.02,.065],[.75,.12,.15],.005],[[.13,.03,.06],[.52,.28,.08],-.02]]),this.gialla,F(0,[[[.062,.045,.045],[.95,.78,.03],0]])]));
  if(!this.forme[4]){const q=(k)=>{const o=[],s=[.047,.066,.005];for(let a=0;a<3;a++)for(const g of[-1,1]){const b=(a+1)%3,d=(a+2)%3,v=(i,j)=>{const p=[0,0,0];p[a]=g*s[a];p[b]=i*s[b];p[d]=j*s[d];return p},n=[0,0,0];n[a]=g;for(const[i,j]of[[-1,-1],[1,-1],[1,1],[-1,-1],[1,1],[-1,1]])o.push(...v(i,j),...n,...k,0,0,3)}return m.geo($(o),[3,3,3,3])};this.forme.push(q([1.1,.86,.02]),q([.95,.02,.02]))}
  for(const q0 of u.cose){let q=q0,c=X(q.slice(1));
   if(q0[0]>=2000){const e=this.g[((q0[0]-2000)/10|0)-1],o=e&&e.o;q=[q0[0]%10,...q0.slice(1)];if(o&&e.x!==undefined){const p=[-.60,.78,.05],h=[0,4,8].map(r=>o[120+r]*p[0]+o[121+r]*p[1]+o[122+r]*p[2]+o[123+r]);c=[h[0],.05+(h[1]-.05)*q0[3]/100,h[2]]}}   // palleggio: rimbalza fra la mano e l'erba
   else if(q0[0]>=1000){const o=this.ca&&this.ca.o;q=[q0[0]%10,...q0.slice(1)];if(o){const p=q[0]==0?[0,.60,.42]:[0,.572,.425];c=[0,4,8].map(r=>o[36+r]*p[0]+o[37+r]*p[1]+o[38+r]*p[2]+o[39+r])}}   // in bocca: segue il muso
   else if(q0[0]>=10){const e=this.g[(q0[0]/10|0)-1],o=e&&e.o;q=[q0[0]%10,...q0.slice(1)];if(o&&e.x!==undefined){const su=q[0]>3,p=su?[-.618,.818,.034]:[-.593,.888,.039];c=[0,4,8].map(r=>o[120+r]*p[0]+o[121+r]*p[1]+o[122+r]*p[2]+o[123+r])}}   // in mano: segue l'osso della mano destra
   m.usa(m.P.sm);const pr=m.P.sm,w=pr.u;m.g.uniformMatrix3fv(w.uR,false,$([1,0,0,0,1,0,0,0,1]));m.g.uniform3fv(w.uP,$(c));m.g.uniform1f(w.uK,q[0]==2?1.25:1);m.dis(this.forme[q[0]]||this.gialla);if(q[0]<4)(this.ombrette||(this.ombrette=[])).push(c[0],Math.max(0,c[1]-.05)*.10,c[2],.075)}}
 /** fumetto di Biagio: scritta vera sopra il disegno */
 fumetto(m){const u=this.ult;let e=this.nube;if(!u.dice){if(e)e.style.display='none';return}if(!e){e=this.nube=document.createElement('div');e.style.cssText='position:fixed;transform:translate(-50%,-100%);background:#fff;color:#14161c;border:3px solid #14161c;border-radius:10px;padding:3px 9px;font:900 15px Roboto,Arial,sans-serif;white-space:nowrap;pointer-events:none';document.body.appendChild(e)}
  const p=[u.dove[0]/100-52.5,u.dove[2]/100,34-u.dove[1]/100,1],M=m.VP,t=[0,1,3].map(r=>M[r]*p[0]+M[4+r]*p[1]+M[8+r]*p[2]+M[12+r]);if(t[2]<.5||Math.abs(t[0]/t[2])>1.02||Math.abs(t[1]/t[2])>1.02){e.style.display='none';return}if(e.textContent!=u.dice)e.textContent=u.dice;e.style.display='block';const h=(e.offsetWidth||120)/2+4;e.style.left=Math.min(innerWidth-h,Math.max(h,(t[0]/t[2]*.5+.5)*innerWidth))+'px';e.style.top=Math.max(34,(.5-t[1]/t[2]*.5)*innerHeight)+'px'}
 /** fili d'erba veri davanti alla telecamera bassa: si riseminano solo quando l'inquadratura si sposta */
 prato3(m,g,C,f){const n=this.qual>1?52000:26000,K=[C.P[0],C.P[2],Math.atan2(f[2],f[0])],s=this.seme;if(!s||Math.hypot(s[0]-K[0],s[1]-K[1])>.7||Math.abs(giro(s[2]-K[2]))>.12){this.seme=K;const E=this.semi,B=this.sem3||(this.sem3=new Float32Array(52000*4)),ap=Math.min(2.4,C.F*Math.PI/180*Math.max(1,m.W/m.H)+.5);for(let i=0;i<n;i++){const d=.8+Math.pow(E[i*4],.8)*11,a=K[2]+(E[i*4+1]-.5)*ap;B[i*4]=K[0]+Math.cos(a)*d;B[i*4+1]=K[1]+Math.sin(a)*d;B[i*4+2]=E[i*4+2];B[i*4+3]=E[i*4+3]}g.bindBuffer(g.ARRAY_BUFFER,this.eb);g.bufferSubData(g.ARRAY_BUFFER,0,B.subarray(0,n*4))}
  g.bindVertexArray(this.ev);const u=m.usa(m.P.e);m.att(u.uErba,0,this.erba);g.drawArraysInstanced(g.TRIANGLE_STRIP,0,5,n);g.bindVertexArray(null)}
 /** inquadrature: 0 ISS 1 TV 2 alta 3 dietro 4 vicina 5 piazzato 6 festa 7 curva */
 regia(u,b,dt){const c=u.cam,V1=u.v>=0?1:-1,fx=u.f[0]/100-52.5,fz=34-u.f[1]/100;const pr=Math.min(Math.max(b[0],-45),45);let P,M,F,k=.07;
  if(c==0){P=[pr-2,10.2,b[2]*.72+24];M=[pr,.6,b[2]*.72-1.5];F=25}else if(c==1){P=[pr*.80,19,54];M=[pr,0,b[2]*.55-2];F=31}else if(c==2){P=[pr*.9,52,b[2]*.4+26];M=[pr*.95,0,b[2]*.5];F=37}
  else if(c==3){P=[b[0]-V1*17,8.5,b[2]*.8];M=[b[0]+V1*9,.8,b[2]*.6];F=44;k=.05}else if(c==4){P=[pr-1.5,3.0,b[2]+11.5];M=[pr,1.0,b[2]];F=36;k=.10}
  else if(c==5){const g=[52.5*V1,1.0,0],d=V.nz(V.sub(g,[b[0],0,b[2]]));P=[b[0]-d[0]*8.5,2.7,b[2]-d[2]*8.5+.8];M=[mix(b[0],g[0],.55),1.1,mix(b[2],g[2],.55)];F=42;k=.12}
  else if(c==6){const a=this.ora*.16;P=[fx+Math.sin(a)*6.2+.5,1.5,fz+Math.cos(a)*6.2];M=[fx,1.05,fz-.4];F=38;k=.09}else{P=[pr*.3,4.5,2];M=[pr*.3+Math.sin(this.ora*.4)*8,7.5,-52];F=52}
  if(c==8&&u.cine){const q=u.cine;P=q.slice(0,3);M=q.slice(3,6);const as=this.m.W/this.m.H;F=2*Math.atan(Math.tan(q[6]*Math.PI/360)*Math.pow(Math.max(1,1.45/as),.38))*180/Math.PI;this.vista={c,P,M,F};return}   // inquadratura scritta dalla scena (intro, ingresso); col telefono dritto si allarga
  const C=this.vista;if(!C||(C.c!=c)){this.vista={c,P:P.slice(),M:M.slice(),F};return}const q=morb(k,dt);for(let i=0;i<3;i++){C.P[i]+=(P[i]-C.P[i])*q;C.M[i]+=(M[i]-C.M[i])*q}C.F+=(F-C.F)*q}
 disegna(dt){const m=this.m,g=m.g,L=this.L;if(!this.fermo)this.ora+=dt;this.passo(dt);const C=this.vista;if(!C||!this.vesti)return false;m.L=L;m.T=this.ora;m.festa=this.festa;m.cam=$(C.P);const Vw=guarda(C.P,C.M);m.VP=mul(persp(C.F,m.W/m.H,.25,320),Vw);
  const lar=C.c==1||C.c==2?34:C.c==3||C.c==5?24:19,q0=1/m.SM*lar*2*8,cx=Math.round(C.M[0]/q0)*q0,cz=Math.round(C.M[2]/q0)*q0,l=L.dir,c=[cx,0,cz];m.S=mul(orto(-lar,lar,-lar,lar,1,120),guarda([cx+l[0]*60,l[1]*60,cz+l[2]*60],c,[0,0,-1]));
  const vicini=[];const f=V.nz(V.sub(C.M,C.P)),an=Math.cos(Math.min(1.2,Math.atan(Math.tan(C.F*Math.PI/360)*Math.hypot(1,m.W/m.H))+.10));this.vesti.forEach((v,i)=>{const e=this.g[i];if(!e||e.x===undefined)return;const d=[e.X-C.P[0],.9-C.P[1],e.Z-C.P[2]],r=Math.hypot(...d);e.vede=r<5||V.dt(d,f)/r>an-.04;if(r<4||V.dt(d,f)/r>an)vicini.push([v,e,r])});vicini.sort((a,b)=>a[2]-b[2]);
  const ravv=(C.c==8||C.c==6)&&this.qual>0&&C.P[1]<3.2;
  const mob=(pr,k,pos,R,G)=>{const u=pr.u;g.uniformMatrix3fv(u.uR,false,$([R[0][0],R[1][0],R[2][0],R[0][1],R[1][1],R[2][1],R[0][2],R[1][2],R[2][2]]));g.uniform3fv(u.uP,$(pos));g.uniform1f(u.uK,k);m.dis(G)},I=[[1,0,0],[0,1,0],[0,0,1]];
  // ombre
  g.bindFramebuffer(g.FRAMEBUFFER,m.fo);g.viewport(0,0,m.SM,m.SM);g.enable(g.DEPTH_TEST);g.clear(g.DEPTH_BUFFER_BIT);g.colorMask(false,false,false,false);g.useProgram(m.P.o.p);g.uniformMatrix4fv(m.P.o.u.uVP,false,m.S);
  this.vesti.forEach((v,i)=>{const e=this.g[i];if(!e||e.x===undefined||Math.abs(e.x-cx)>lar+3||Math.abs(e.z-cz)>lar+3)return;g.uniform4fv(m.P.o.u.uO,e.o);{const l=Math.hypot(e.X-C.P[0],.9-C.P[1],e.Z-C.P[2])*C.F/38<6?'':'_b';for(const n of['testa'+v.faccia,'braccia','gambe','maglia','pantaloncini','calze','scarpe'])m.dis(m.mesh['1'+n+l])}});
  const cane=this.ult.cane&&this.ca;if(cane){g.uniform4fv(m.P.o.u.uO,this.ca.o);for(const n of['corpo','testa','orecchie','coda'].concat(this.ult.nudo?[]:['cappello']))m.dis(m.mesh['c'+n])}
  g.useProgram(m.P.mo.p);g.uniformMatrix4fv(m.P.mo.u.uVP,false,m.S);mob(m.P.mo,this.ult.paz?this.ult.paz.palla:1,this.bola,this.rot,this.sfera);if(this.let)mob(m.P.mo,1,this.let.P,this.let.R,this.barella);g.colorMask(true,true,true,true);
  // scena: prima i giocatori (davanti), poi lo sfondo, cosi' la scheda grafica salta cio' che non si vede
  g.bindFramebuffer(g.FRAMEBUFFER,m.ms);g.viewport(0,0,m.W,m.H);g.clearColor(...L.sfondo,1);g.clear(g.COLOR_BUFFER_BIT|g.DEPTH_BUFFER_BIT);let u=m.usa(m.P.g);m.att(u.uPieghe,1,this.pieghe);
  m.att(u.uViM,2,this.viM);m.att(u.uViP,3,this.viP);for(const[v,e,r]of vicini)disegnaAtleta(m,u,v,e.o,r*C.F/38);
  if(cane){u=m.usa(m.P.c);g.uniform4fv(u.uO,this.ca.o);g.uniform1f(u.uCapp,this.ult.nudo?0:1);g.uniform1f(u.uBat,this.ca.occhi||0);for(let i=0;i<=7;i++){g.uniform1f(u.uGu,i/7);g.uniform1i(u.uM,0);for(const n of['corpo','testa','orecchie','coda'])m.dis(m.mesh['c'+n])}g.uniform1f(u.uGu,0);for(const[n,t]of[['naso',1],['lingua',2],['pettorina',3],['cappello',4]]){if(t==4&&this.ult.nudo)continue;g.uniform1i(u.uM,t);m.dis(m.mesh['c'+n])}}
  u=m.usa(m.P.sm);m.att(u.uTex,0,this.cart);{const z=this.ult.paz;if(!z||!z.via)mob(m.P.sm,z?z.palla:1,z?[this.bola[0],this.bola[1]+.13*(z.palla-1),this.bola[2]]:this.bola,this.rot,this.sfera)}if(this.ult.gialla){const t=this.ult.gialla;mob(m.P.sm,1,[t[0]/100-52.5,.05+t[2]/100,34-t[1]/100],I,this.gialla)}
  if(this.let)mob(m.P.sm,1,this.let.P,this.let.R,this.barella);mob(m.P.sm,1,[0,0,0],I,this.pensiline);this.scenetta(m)   /* 24/12: prima ereditava la rotazione della palla e volava per lo stadio */;this.fumetto(m);
  const po=this.g[this.ult.p];if(po&&po.x!==undefined&&C.c<5)mob(m.P.sm,1,[po.X,.022,po.Z],I,this.anello);
  const ved=[C.P[2]>-36,C.P[0]<54,C.P[0]>-54,C.P[2]<34&&f[2]>-.2];u=m.usa(m.P.s);m.att(u.uTex,0,this.cart);m.dis(this.fisso);this.lati.forEach((q,i)=>ved[i]&&m.dis(q.f));
  {const a=[];if(m.H>=500)for(const[,e,r]of vicini){if(r>32||a.length>=80)break;for(const f of[15,16]){const o=e.o,k=f*12,s=f==15?1:-1,x=s*.105,z=.03;a.push(o[k]*x+o[k+2]*z+o[k+3],Math.max(0,o[k+4]*x+o[k+6]*z+o[k+7]),o[k+8]*x+o[k+10]*z+o[k+11],.15)}}if(this.bola[1]>-1)a.push(this.bola[0],Math.max(0,this.bola[1]-.13),this.bola[2],.13);if(this.ombrette){a.push(...this.ombrette.slice(0,20));this.ombrette=null}m.piedi=a}   // ombra di contatto sotto scarpe e palla
  u=m.usa(m.P.p);m.att(u.uErba,0,this.erba);m.dis(this.pr);if(ravv)this.prato3(m,g,C,f);u=m.usa(m.P.f);m.att(u.uTex,0,this.folla);g.uniform3fv(u.uC1,this.tifo[0]);g.uniform3fv(u.uC2,this.tifo[1]);this.lati.forEach((q,i)=>ved[i]&&m.dis(q.g));
  g.enable(g.BLEND);g.blendFunc(g.SRC_ALPHA,g.ONE_MINUS_SRC_ALPHA);g.depthMask(false);m.usa(m.P.r);this.rete.forEach(r=>m.dis(r));this.disegnaEffetti(m,L);g.depthMask(true);g.disable(g.BLEND);
  if(m.ms!=m.f1){g.bindFramebuffer(g.READ_FRAMEBUFFER,m.ms);g.bindFramebuffer(g.DRAW_FRAMEBUFFER,m.f1);g.blitFramebuffer(0,0,m.W,m.H,0,0,m.W,m.H,g.COLOR_BUFFER_BIT,g.NEAREST);if(ravv)g.blitFramebuffer(0,0,m.W,m.H,0,0,m.W,m.H,g.DEPTH_BUFFER_BIT,g.NEAREST);g.invalidateFramebuffer(g.READ_FRAMEBUFFER,[g.COLOR_ATTACHMENT0,g.DEPTH_ATTACHMENT])}g.disable(g.DEPTH_TEST);g.bindVertexArray(m.vao0);
  u=m.P.b.u;g.useProgram(m.P.b.p);g.viewport(0,0,m.bw,m.bh);g.bindFramebuffer(g.FRAMEBUFFER,m.fb1);m.att(u.t,0,m.t1);g.uniform2f(u.d,1.6/m.bw,0);g.uniform1f(u.k,1.5);g.drawArrays(g.TRIANGLES,0,3);g.bindFramebuffer(g.FRAMEBUFFER,m.fb2);m.att(u.t,0,m.b1);g.uniform2f(u.d,0,1.6/m.bh);g.uniform1f(u.k,0);g.drawArrays(g.TRIANGLES,0,3);
  g.bindFramebuffer(g.FRAMEBUFFER,null);g.viewport(0,0,m.W,m.H);u=m.P.t.u;g.useProgram(m.P.t.p);m.att(u.t,0,m.t1);m.att(u.bl,1,m.b2);m.att(u.dz,2,m.tz);g.uniform4f(u.uD,Math.max(1.5,Math.hypot(...V.sub(C.M,C.P))),ravv?1.05:0,.25,320);g.uniform2f(u.px,1/m.W,1/m.H);g.uniform1f(u.uEsp,L.esp);g.uniform1f(u.uSolo,0);g.drawArrays(g.TRIANGLES,0,3);g.enable(g.DEPTH_TEST);return true}
}
// --- avvio e collegamento col gioco (Campo83K.kt chiama K83.*, e legge K83.esito)
const K83={esito:'carico',ferma:false,sosta:false,coda:null,
 async avvia(qual){try{const j=async n=>(await fetch(n)).json(),b=async n=>(await fetch(n)).arrayBuffer();const[cj,cb,nj,nb,pi,ij,pb]=await Promise.all([j('corpo1.json'),b('corpo1.bin'),j('cane.json'),b('cane.bin'),b('pieghe.bin'),j('pose.json'),b('pose.bin')]),im=async n=>createImageBitmap(await(await fetch(n)).blob()),[v1,v2]=await Promise.all([im('viso_m.webp'),im('viso_p.webp')]);
  this.tetto=[540,760,1000][qual]||760;const[W,H]=this.giusta(this.tetto),m=new Motore(W,H,qual);m.corpo(1,cj,cb,32);m.corpo('c',nj,nb);this.s=new Partita(m,{data:new Uint8Array(pi),width:512,height:512},ij,new Float32Array(pb));this.s.qual=qual;{const cp={};(await j('cane_pose.json')).forEach(q=>cp[q.n]=q);this.s.cp=cp;this.s.cb=new Float32Array(await b('cane_pose.bin'))}this.s.viM=m.tex(v1,true,false);this.s.viP=m.tex(v2,true,false);if(this.coda)this.s.prepara(this.coda);this.alto=this.tetto;m.c.addEventListener('webglcontextlost',()=>{this.esito='errore scheda grafica';this.ferma=true});this.esito='pronto';this.t0=0;this.n=0;this.somma=0;this.fps=0;if(!this.amano)requestAnimationFrame(t=>this.giro(t))}catch(e){this.esito='errore '+(e&&e.message||e).toString().slice(0,160)}},
 giusta(h){const a=Math.max(.5,Math.min(3,innerWidth/Math.max(1,innerHeight)));let H=Math.min(h,Math.round(innerHeight*(devicePixelRatio||1))),W=Math.round(H*a);if(W*H>h*h*2.3){const k=Math.sqrt(h*h*2.3/(W*H));W*=k;H*=k}return[Math.max(64,W&~3),Math.max(64,H&~3)]},
 prepara(d){this.coda=d;if(this.s)this.s.prepara(d)},stato(a){if(this.s)this.s.stato(a)},effetti(a){if(this.s)this.s.effetti(a)},simboli(L){if(this.s)this.s.simboli(L)},
 /** pausa della partita: tutto fermo e niente disegno (batteria); si ridisegna solo se cambia telecamera o misura dello schermo */
 pausa(v){this.fermo=!!v;if(this.s)this.s.fermo=this.fermo;this.fino=0;this.t0=0},
 camera(c){if(this.s&&this.s.ult)this.s.ult.cam=c},
 giro(t){if(this.ferma)return;requestAnimationFrame(q=>this.giro(q));if(t-(this.tp||0)<10.5)return;
  if(this.sosta&&this.visto){this.t0=0;return}
  if(this.fermo&&this.visto){const u=this.s.ult,c=(u?u.cam:0)+'/'+innerWidth+'/'+innerHeight;if(c!=this.fc){this.fc=c;this.fino=t+1100}if(t>this.fino){this.t0=0;return}}
  this.tp=t;const ms=this.t0?t-this.t0:16;this.t0=t;const dt=Math.min(.05,ms/1000);const m=this.s.m,[W,H]=this.giusta(this.alto);if(Math.abs(W-m.W)>4||Math.abs(H-m.H)>4)m.misura(W,H);
  try{if(!this.s.disegna(dt))return;
   if(!this.visto&&(this.fatti=(this.fatti||0)+1)%6==0){const l=m.luce(),e=m.g.getError();this.nota='luce '+l.toFixed(1)+' livello '+m.liv+' errore '+e+(l>2?'':' '+m.diagnosi());if(l>2){this.visto=true;this.calmo=t+3000}else if(!m.scendi(m.W,m.H)){this.esito='errore schermo nero ('+e+')';this.ferma=true;return}}}catch(e){this.esito='errore '+e.message;this.ferma=true;return}
  if(ms<200&&this.visto){this.n++;this.somma+=ms}if(this.somma>1500){this.fps=Math.round(1000*this.n/this.somma);this.regola(this.somma/this.n,t);this.n=0;this.somma=0}},
 /** risoluzione (26/12): prima un attimo di lentezza al caricamento la abbassava per sempre. Ora scende solo dopo due misure lente di fila e ci riprova dopo dieci secondi buoni */
 regola(med,t){if(t<(this.calmo||0))return;if(med>20.5){this.buoni=0;this.lenti=(this.lenti||0)+1;if(this.lenti>1&&this.alto>480){this.tetto2=this.alto;this.prove=(this.prove||0)+1;this.alto=Math.max(480,Math.round(this.alto*.88));this.lenti=0;this.calmo=t+1500}}
  else{this.lenti=0;this.buoni=(this.buoni||0)+1;if(this.buoni>=(this.prove>3?40:7)&&this.alto<this.tetto){this.alto=Math.min(this.tetto,Math.round(this.alto*1.12));this.buoni=0;this.calmo=t+1500}}},
 misura(){return this.esito+'|'+(this.fps||0)+'|'+(this.s?this.s.m.H:0)+'|'+(this.nota||'')}};
window.K83=K83;   // un const non diventa da solo window.K83: senza questa riga il gioco non sa mai che il motore e' pronto
