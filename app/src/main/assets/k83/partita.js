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
  x.fillStyle=k.c3;for(const s of[-1,1]){x.save();x.translate(X(s*.302),Y(1.293));x.rotate(s*-.663);x.fillRect(-.1*M,-.004*M,.2*M,.014*M);x.restore()}
  x.textAlign='center';x.textBaseline='middle';x.lineJoin='round';const sc=(t,m,h,lar,b)=>{let d=h*M;x.font=`900 ${d}px Arial,Roboto,sans-serif`;const l=x.measureText(t).width;if(l>lar*M){d*=lar*M/l;x.font=`900 ${d}px Arial,Roboto,sans-serif`}if(b){x.lineWidth=d*.16;x.strokeStyle=bordo;x.strokeText(t,X(0),Y(m))}x.fillStyle=k.num;x.fillText(t,X(0),Y(m))};
  if(f){if(nome)sc(nome.toUpperCase(),1.415,.040,.30,pieno);if(num)sc(''+num,1.255,.235,.30,pieno)}
  else{if(k.sp)sc(k.sp.toUpperCase(),1.240,.064,.31,pieno);if(num)sc(''+num,1.37,.034,.1,pieno);x.fillStyle=k.c3;const a=X(.085),b=Y(1.375),q=.019*M;x.beginPath();x.moveTo(a-q,b-q);x.lineTo(a+q,b-q);x.lineTo(a+q,b+q*.3);x.quadraticCurveTo(a+q*.8,b+q*1.2,a,b+q*1.6);x.quadraticCurveTo(a-q*.8,b+q*1.2,a-q,b+q*.3);x.fill()}
  x.restore()}return c}
class Partita extends Scena3{
 constructor(m,pieghe,indice,pose){super(m,pieghe);this.mosse=indice;this.po=pose;this.g=[];this.sfera=this.palla([0,0,0],.13,[[1,0,0],[0,1,0],[0,0,1]]);this.gialla=this.tennis([0,0,0],.05);
  const o=[];for(let i=0;i<40;i++){const p=[i,i+1].map(k=>k/40*6.2832).map(a=>[Math.cos(a),Math.sin(a)]),q=(k,r)=>[p[k][0]*r,0,p[k][1]*r];for(const v of[q(0,.44),q(0,.56),q(1,.56),q(0,.44),q(1,.56),q(1,.44)])o.push(...v,0,1,0,1.1,.42,.03,0,0,5)}this.anello=m.geo($(o),[3,3,3,3]);
  this.rot=[[1,0,0],[0,1,0],[0,0,1]];this.cam=null;this.L=LUCI.giorno;this.festa=0;this.ora=0}
 /** formazione, colori, sponsor, luce: una volta e a ogni cambio */
 prepara(d){this.dati=d;this.L=d.sera?LUCI.sera:LUCI.giorno;this.tifo=d.tifo.map(q=>hx(q.slice(1)));const g=this.m.g,k=JSON.stringify(d.cart);if(k!=this.kc){this.kc=k;g.deleteTexture(this.cart);this.cart=this.m.tex(texSponsor(d.cart))}
  const usate=new Set();this.vesti=d.g.map(q=>{const c=JSON.stringify([q.k,q.n,q.nome]);usate.add(c);return{t:this.kit[c]??=this.m.tex(texDivisa(q.k,q.n,q.nome),true,false),pelle:hx(q.pelle.slice(1)),cap:hx(q.cap.slice(1)),tag:TAGLI[q.tag]||'corto',barba:q.barba,sc:hx(q.sc.slice(1)),c3:hx(q.k.c3.slice(1)),pan:hx(q.k.pan.slice(1)),cal:hx(q.k.cal.slice(1)),c1:hx(q.k.c1.slice(1))}});
  for(const c in this.kit)if(!usate.has(c)){g.deleteTexture(this.kit[c]);delete this.kit[c]}
  if(this.g.length!=d.g.length)this.g=d.g.map(()=>({o:new Float32Array(204),l:new Float32Array(204),da:null,m:-1,w:1}))}
 /** a: palla(cm) x,y,z | telecamera, festa, fuoco x,y, verso, portatore | quanti, poi x,y,salto,angolo(mrad),mossa,k(millesimi) | cane 0/1 x,y,yaw,mossa,k | pallina 0/1 x,y,z */
 stato(a){let i=0;const n=()=>a[i++],s={b:[n(),n(),n()],cam:n(),festa:n(),f:[n(),n()],v:n(),p:n(),g:[]};const q=n();for(let j=0;j<q;j++)s.g.push([n(),n(),n(),n(),n(),n()]);if(n())s.cane=[n(),n(),n(),n(),n()];if(n())s.gialla=[n(),n(),n()];const t=performance.now();this.pre=this.ult;this.ult=s;this.dts=Math.min(60,Math.max(4,t-(this.ts||t-16)));this.ts=t}
 /** ossa della mossa m al punto k -> out (coordinate del giocatore) */
 osso(m,k,out){const q=this.mosse[m]||this.mosse[0],N=q.q,c=q.c;let f=c?((k%1+1)%1)*N:Math.min(1,Math.max(0,k))*(N-1);const i=Math.min(N-1,f|0),j=c?(i+1)%N:Math.min(N-1,i+1),w=f-i,P=this.po,A=(q.da+i)*204,B=(q.da+j)*204;for(let e=0;e<204;e++)out[e]=P[A+e]+(P[B+e]-P[A+e])*w}
 posa(l,o,x,y,z,yaw,sc=1){const c=Math.cos(yaw),s=Math.sin(yaw);for(let r=0;r<204;r+=12){for(let e=0;e<4;e++){const a=l[r+e],b=l[r+4+e],d=l[r+8+e];o[r+e]=(c*a+s*d);o[r+4+e]=b;o[r+8+e]=(-s*a+c*d)}if(sc!=1)for(let e=0;e<12;e++)o[r+e]*=sc;o[r+3]+=x;o[r+7]+=y;o[r+11]+=z}}
 passo(dt){const u=this.ult,p=this.pre||u;if(!u)return;const w=Math.min(1,(performance.now()-this.ts)/this.dts);const X=v=>v/100-52.5,Z=v=>34-v/100;const L=(a,b,k,sal=300)=>Math.abs(b-a)>sal?b:mix(a,b,k);
  const bx=X(L(p.b[0],u.b[0],w,900)),bz=Z(L(p.b[1],u.b[1],w,900)),by=.13+L(p.b[2],u.b[2],w,900)/100;const b=[bx,by,bz],v=this.bola?V.sub(b,this.bola):[0,0,0],D=Math.hypot(...v);
  if(D>1e-4&&D<4){const ax=V.cr([0,1,0],v.map(q=>q/D)),n=Math.hypot(...ax);if(n>1e-3){const a=Math.min(.9,D/.13),c=Math.cos(a),s=Math.sin(a),[x,y,z]=ax.map(q=>q/n),R=[[c+x*x*(1-c),x*y*(1-c)-z*s,x*z*(1-c)+y*s],[y*x*(1-c)+z*s,c+y*y*(1-c),y*z*(1-c)-x*s],[z*x*(1-c)-y*s,z*y*(1-c)+x*s,c+z*z*(1-c)]],o=this.rot;this.rot=R.map(r=>[0,1,2].map(j=>r[0]*o[0][j]+r[1]*o[1][j]+r[2]*o[2][j]))}}
  this.bola=b;this.festa+=((u.festa?1:0)-this.festa)*morb(.05,dt);
  u.g.forEach((q,i)=>{const e=this.g[i];if(!e)return;const h=p.g[i]&&p.g.length==u.g.length?p.g[i]:q;const an=h[3]+giro((q[3]-h[3])/1000)*1000*w;let k=q[5]/1000;if(h[4]==q[4]){let d=q[5]-h[5];const c=this.mosse[q[4]]?.c;if(c&&d<-500)d+=1000;if(c&&d>500)d-=1000;if(Math.abs(d)<300)k=(h[5]+d*w)/1000}
   if(e.m!=q[4]){if(e.m>=0){e.da=Float32Array.from(e.l);e.w=0}e.m=q[4]}this.osso(q[4],k,e.l);
   if(e.w<1){e.w=Math.min(1,e.w+dt/.14);const s=lis(e.w);for(let j=0;j<204;j++)e.l[j]=e.da[j]+(e.l[j]-e.da[j])*s}
   e.x=X(L(h[0],q[0],w));e.z=Z(L(h[1],q[1],w));const A=an/1000;this.posa(e.l,e.o,e.x,mix(h[2],q[2],w)/100,e.z,Math.atan2(Math.cos(A),-Math.sin(A)))});
  if(u.cane){const q=u.cane,e=this.ca??={l:new Float32Array(204),o:new Float32Array(204)};this.osso(q[3],q[4]/1000,e.l);this.posa(e.l,e.o,X(q[0]),0,Z(q[1]),q[2]/1000,1.35)}
  this.regia(u,b,dt)}
 /** inquadrature: 0 ISS 1 TV 2 alta 3 dietro 4 vicina 5 piazzato 6 festa 7 curva */
 regia(u,b,dt){const c=u.cam,V1=u.v>=0?1:-1,fx=u.f[0]/100-52.5,fz=34-u.f[1]/100;const pr=Math.min(Math.max(b[0],-45),45);let P,M,F,k=.07;
  if(c==0){P=[pr-2,10.2,b[2]*.72+24];M=[pr,.6,b[2]*.72-1.5];F=25}else if(c==1){P=[pr*.80,19,54];M=[pr,0,b[2]*.55-2];F=31}else if(c==2){P=[pr*.9,52,b[2]*.4+26];M=[pr*.95,0,b[2]*.5];F=37}
  else if(c==3){P=[b[0]-V1*17,8.5,b[2]*.8];M=[b[0]+V1*9,.8,b[2]*.6];F=44;k=.05}else if(c==4){P=[pr-1.5,3.0,b[2]+11.5];M=[pr,1.0,b[2]];F=36;k=.10}
  else if(c==5){const g=[52.5*V1,1.0,0],d=V.nz(V.sub(g,[b[0],0,b[2]]));P=[b[0]-d[0]*8.5,2.7,b[2]-d[2]*8.5+.8];M=[mix(b[0],g[0],.55),1.1,mix(b[2],g[2],.55)];F=42;k=.12}
  else if(c==6){const a=this.ora*.16;P=[fx+Math.sin(a)*6.2+.5,1.5,fz+Math.cos(a)*6.2];M=[fx,1.05,fz-.4];F=38;k=.09}else{P=[pr*.3,4.5,2];M=[pr*.3+Math.sin(this.ora*.4)*8,7.5,-52];F=52}
  const C=this.vista;if(!C||(C.c!=c)){this.vista={c,P:P.slice(),M:M.slice(),F};return}const q=morb(k,dt);for(let i=0;i<3;i++){C.P[i]+=(P[i]-C.P[i])*q;C.M[i]+=(M[i]-C.M[i])*q}C.F+=(F-C.F)*q}
 disegna(dt){const m=this.m,g=m.g,L=this.L;this.ora+=dt;this.passo(dt);const C=this.vista;if(!C||!this.vesti)return false;m.L=L;m.T=this.ora;m.festa=this.festa;m.cam=$(C.P);const Vw=guarda(C.P,C.M);m.VP=mul(persp(C.F,m.W/m.H,.25,320),Vw);
  const lar=C.c==1||C.c==2?34:C.c==3||C.c==5?24:19,q0=1/m.SM*lar*2*8,cx=Math.round(C.M[0]/q0)*q0,cz=Math.round(C.M[2]/q0)*q0,l=L.dir,c=[cx,0,cz];m.S=mul(orto(-lar,lar,-lar,lar,1,120),guarda([cx+l[0]*60,l[1]*60,cz+l[2]*60],c,[0,0,-1]));
  const vicini=[];const f=V.nz(V.sub(C.M,C.P)),an=Math.cos(Math.min(1.2,Math.atan(Math.tan(C.F*Math.PI/360)*Math.hypot(1,m.W/m.H))+.10));this.vesti.forEach((v,i)=>{const e=this.g[i];if(!e||e.x===undefined)return;const d=[e.x-C.P[0],.9-C.P[1],e.z-C.P[2]],r=Math.hypot(...d);if(r<4||V.dt(d,f)/r>an)vicini.push([v,e,r])});vicini.sort((a,b)=>a[2]-b[2]);
  const mob=(pr,k,pos,R,G)=>{const u=pr.u;g.uniformMatrix3fv(u.uR,false,$([R[0][0],R[1][0],R[2][0],R[0][1],R[1][1],R[2][1],R[0][2],R[1][2],R[2][2]]));g.uniform3fv(u.uP,$(pos));g.uniform1f(u.uK,k);m.dis(G)},I=[[1,0,0],[0,1,0],[0,0,1]];
  // ombre
  g.bindFramebuffer(g.FRAMEBUFFER,m.fo);g.viewport(0,0,m.SM,m.SM);g.enable(g.DEPTH_TEST);g.clear(g.DEPTH_BUFFER_BIT);g.colorMask(false,false,false,false);g.useProgram(m.P.o.p);g.uniformMatrix4fv(m.P.o.u.uVP,false,m.S);
  this.vesti.forEach((v,i)=>{const e=this.g[i];if(!e||e.x===undefined||Math.abs(e.x-cx)>lar+3||Math.abs(e.z-cz)>lar+3)return;g.uniform4fv(m.P.o.u.uO,e.o);for(const[n]of PEZZI)if(n!='colletto'&&n!='suola')m.dis(m.mesh['1'+(n=='capelli'?n+'_'+v.tag:n)])});
  const cane=this.ult.cane&&this.ca;if(cane){g.uniform4fv(m.P.o.u.uO,this.ca.o);for(const n of['corpo','testa','orecchie','coda','cappello'])m.dis(m.mesh['c'+n])}
  g.useProgram(m.P.mo.p);g.uniformMatrix4fv(m.P.mo.u.uVP,false,m.S);mob(m.P.mo,1,this.bola,this.rot,this.sfera);g.colorMask(true,true,true,true);
  // scena: prima i giocatori (davanti), poi lo sfondo, cosi' la scheda grafica salta cio' che non si vede
  g.bindFramebuffer(g.FRAMEBUFFER,m.ms);g.viewport(0,0,m.W,m.H);g.clearColor(...L.sfondo,1);g.clear(g.COLOR_BUFFER_BIT|g.DEPTH_BUFFER_BIT);let u=m.usa(m.P.g);m.att(u.uPieghe,1,this.pieghe);
  for(const[v,e]of vicini){g.uniform4fv(u.uO,e.o);g.uniform3fv(u.uPelle,v.pelle);g.uniform3fv(u.uCap,v.cap);g.uniform1f(u.uBarba,v.barba);m.att(u.uKit,0,v.t);for(const[n,t]of PEZZI){g.uniform1i(u.uM,t);if(t==3)g.uniform3fv(u.uC2,v.c3);if(t==4){g.uniform3fv(u.uC3,v.pan);g.uniform3fv(u.uC4,v.c3)}if(t==5){g.uniform3fv(u.uC1,v.cal);g.uniform3fv(u.uC2,v.c3)}if(t==6){g.uniform3fv(u.uC1,v.sc);g.uniform3fv(u.uC2,[.9,.9,.9])}m.dis(m.mesh['1'+(n=='capelli'?n+'_'+v.tag:n)])}}
  if(cane){u=m.usa(m.P.c);g.uniform4fv(u.uO,this.ca.o);g.uniform1f(u.uCapp,1);for(let i=0;i<=7;i++){g.uniform1f(u.uGu,i/7);g.uniform1i(u.uM,0);for(const n of['corpo','testa','orecchie','coda'])m.dis(m.mesh['c'+n])}g.uniform1f(u.uGu,0);for(const[n,t]of[['naso',1],['lingua',2],['pettorina',3],['cappello',4]]){g.uniform1i(u.uM,t);m.dis(m.mesh['c'+n])}}
  u=m.usa(m.P.sm);m.att(u.uTex,0,this.cart);mob(m.P.sm,1,this.bola,this.rot,this.sfera);if(this.ult.gialla){const t=this.ult.gialla;mob(m.P.sm,1,[t[0]/100-52.5,.05+t[2]/100,34-t[1]/100],I,this.gialla)}
  const po=this.g[this.ult.p];if(po&&po.x!==undefined&&C.c<5)mob(m.P.sm,1,[po.x,.022,po.z],I,this.anello);
  const ved=[C.P[2]>-36,C.P[0]<54,C.P[0]>-54,C.P[2]<34&&f[2]>-.2];u=m.usa(m.P.s);m.att(u.uTex,0,this.cart);m.dis(this.fisso);this.lati.forEach((q,i)=>ved[i]&&m.dis(q.f));
  u=m.usa(m.P.p);m.att(u.uErba,0,this.erba);m.dis(this.pr);u=m.usa(m.P.f);m.att(u.uTex,0,this.folla);g.uniform3fv(u.uC1,this.tifo[0]);g.uniform3fv(u.uC2,this.tifo[1]);this.lati.forEach((q,i)=>ved[i]&&m.dis(q.g));
  g.enable(g.BLEND);g.blendFunc(g.SRC_ALPHA,g.ONE_MINUS_SRC_ALPHA);g.depthMask(false);m.usa(m.P.r);this.rete.forEach(r=>m.dis(r));g.depthMask(true);g.disable(g.BLEND);
  g.bindFramebuffer(g.READ_FRAMEBUFFER,m.ms);g.bindFramebuffer(g.DRAW_FRAMEBUFFER,m.f1);g.blitFramebuffer(0,0,m.W,m.H,0,0,m.W,m.H,g.COLOR_BUFFER_BIT|g.DEPTH_BUFFER_BIT,g.NEAREST);g.invalidateFramebuffer(g.READ_FRAMEBUFFER,[g.COLOR_ATTACHMENT0,g.DEPTH_ATTACHMENT]);g.disable(g.DEPTH_TEST);g.bindVertexArray(m.vao0);
  u=m.P.b.u;g.useProgram(m.P.b.p);g.viewport(0,0,m.bw,m.bh);g.bindFramebuffer(g.FRAMEBUFFER,m.fb1);m.att(u.t,0,m.t1);g.uniform2f(u.d,1.6/m.bw,0);g.uniform1f(u.k,1.5);g.drawArrays(g.TRIANGLES,0,3);g.bindFramebuffer(g.FRAMEBUFFER,m.fb2);m.att(u.t,0,m.b1);g.uniform2f(u.d,0,1.6/m.bh);g.uniform1f(u.k,0);g.drawArrays(g.TRIANGLES,0,3);
  g.bindFramebuffer(g.FRAMEBUFFER,null);g.viewport(0,0,m.W,m.H);u=m.P.t.u;g.useProgram(m.P.t.p);m.att(u.t,0,m.t1);m.att(u.bl,1,m.b2);m.att(u.dz,2,m.tz);g.uniform4f(u.uD,10,0,.25,320);g.uniform2f(u.px,1/m.W,1/m.H);g.uniform1f(u.uEsp,L.esp);g.uniform1f(u.uSolo,0);g.drawArrays(g.TRIANGLES,0,3);g.enable(g.DEPTH_TEST);return true}
}
// --- avvio e collegamento col gioco (Campo83K.kt chiama K83.*, e legge K83.esito)
const K83={esito:'carico',ferma:false,coda:null,
 async avvia(qual){try{const j=async n=>(await fetch(n)).json(),b=async n=>(await fetch(n)).arrayBuffer();const[cj,cb,nj,nb,pi,ij,pb]=await Promise.all([j('corpo1.json'),b('corpo1.bin'),j('cane.json'),b('cane.bin'),b('pieghe.bin'),j('pose.json'),b('pose.bin')]);
  this.tetto=[540,720,900][qual]||720;const[W,H]=this.giusta(this.tetto),m=new Motore(W,H);m.corpo(1,cj,cb);m.corpo('c',nj,nb);this.s=new Partita(m,{data:new Uint8Array(pi),width:512,height:512},ij,new Float32Array(pb));if(this.coda)this.s.prepara(this.coda);this.alto=this.tetto;m.c.addEventListener('webglcontextlost',()=>{this.esito='errore scheda grafica';this.ferma=true});this.esito='pronto';this.t0=0;this.n=0;this.somma=0;this.fps=0;if(!this.amano)requestAnimationFrame(t=>this.giro(t))}catch(e){this.esito='errore '+(e&&e.message||e).toString().slice(0,160)}},
 giusta(h){const a=Math.max(.5,Math.min(3,innerWidth/Math.max(1,innerHeight)));let H=Math.min(h,Math.round(innerHeight*(devicePixelRatio||1))),W=Math.round(H*a);if(W*H>h*h*2.3){const k=Math.sqrt(h*h*2.3/(W*H));W*=k;H*=k}return[Math.max(64,W&~3),Math.max(64,H&~3)]},
 prepara(d){this.coda=d;if(this.s)this.s.prepara(d)},stato(a){if(this.s)this.s.stato(a)},
 giro(t){if(this.ferma)return;requestAnimationFrame(q=>this.giro(q));const ms=this.t0?t-this.t0:16;this.t0=t;const dt=Math.min(.05,ms/1000);const m=this.s.m,[W,H]=this.giusta(this.alto);if(Math.abs(W-m.W)>4||Math.abs(H-m.H)>4)m.misura(W,H);
  try{if(!this.s.disegna(dt))return}catch(e){this.esito='errore '+e.message;this.ferma=true;return}
  if(ms<200){this.n++;this.somma+=ms}if(this.somma>1500){this.fps=Math.round(1000*this.n/this.somma);const med=this.somma/this.n;if(med>21&&this.alto>360)this.alto=Math.max(360,Math.round(this.alto*.85));else if(med<14&&this.alto<this.tetto&&!this.calato)this.alto=Math.min(this.tetto,Math.round(this.alto*1.1));if(med>21)this.calato=true;this.n=0;this.somma=0}},
 misura(){return this.esito+'|'+(this.fps||0)+'|'+(this.s?this.s.m.H:0)}};
