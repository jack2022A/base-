package br.com.reapersurface;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {
  private WebView web;
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    Window w=getWindow();
    w.setStatusBarColor(Color.rgb(9,17,29));
    w.setNavigationBarColor(Color.rgb(9,17,29));
    web=new WebView(this);
    web.setBackgroundColor(Color.rgb(9,17,29));
    WebSettings s=web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    web.setWebChromeClient(new WebChromeClient());
    setContentView(web);
    web.loadDataWithBaseURL("https://reapersurface.local/", PAGE, "text/html", "UTF-8", null);
  }
  @Override public void onBackPressed() {
    if(web!=null && web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
  private static final String PAGE = """
<!doctype html><html lang="pt-BR"><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"><meta charset="utf-8"><title>REAPER Surface</title>
<style>
:root{--bg:#09111d;--p:#14253a;--p2:#1a3048;--line:#29415c;--t:#edf5ff;--m:#93a9c0;--b:#39a7ff;--c:#54d6e8;--g:#48d597;--r:#ff687d}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--t);font:14px system-ui}header{padding:14px;display:flex;justify-content:space-between;align-items:center;background:#101e2e;position:sticky;top:0;z-index:5;border-bottom:1px solid var(--line)}header b{letter-spacing:.7px}header small{display:block;color:var(--m);font-size:10px}.transport{display:flex;gap:7px;padding:10px;overflow:auto;background:#0d1927}.transport button,.tabs button,button{border:1px solid var(--line);background:var(--p2);color:var(--t);border-radius:10px;padding:10px}.play{background:#087e66!important}.tabs{display:flex;gap:6px;padding:9px;overflow:auto;position:sticky;top:55px;background:#0b1624;z-index:4}.tabs button{white-space:nowrap;font-size:12px}.active{background:#1265a7!important;border-color:var(--b)!important}.page{display:none;padding:12px}.page.show{display:block}h2{font-size:19px;margin:8px 0 3px}.hint{color:var(--m);font-size:12px;margin-bottom:13px}.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:9px}.card{background:linear-gradient(150deg,var(--p),#101d2c);border:1px solid var(--line);border-radius:14px;padding:12px;min-width:0}.topline{display:flex;justify-content:space-between;align-items:center;gap:6px}.badge{color:var(--g);font-size:10px;border:1px solid #28664f;border-radius:20px;padding:4px 7px}.meter{height:6px;background:#07101b;border-radius:9px;margin:10px 0}.meter i{display:block;height:100%;width:68%;background:linear-gradient(90deg,#36d49a,#e9d66d,#ff647d);border-radius:9px}input[type=range]{width:100%;accent-color:var(--b)}.val{font-size:11px;color:var(--c);text-align:right}.actions{display:flex;gap:5px;margin-top:9px}.actions button{flex:1;padding:7px 3px;font-size:11px}.list{display:grid;gap:8px}.item{display:flex;align-items:center;justify-content:space-between;gap:8px;background:var(--p);border:1px solid var(--line);border-radius:12px;padding:12px}.item small{display:block;color:var(--m);font-size:11px}.control{margin:13px 0}.control label{display:flex;justify-content:space-between;color:#c5d7e9;margin-bottom:5px}.two{display:grid;grid-template-columns:1fr 1fr;gap:9px}.scene{min-height:78px;text-align:left}.scene b{display:block}.scene small{color:var(--m)}.warn{border:1px solid #66532b;background:#302817;color:#ffe0a3;border-radius:11px;padding:11px;font-size:12px;margin-bottom:12px}.bottom{height:16px}
</style></head><body>
<header><div><b>◈ REAPER SURFACE</b><small>CONTROL STUDIO · ANDROID 0.3.1</small></div><span class="badge">● OFFLINE DEMO</span></header>
<div class="transport"><button class="play" onclick="msg('PLAY demonstrativo')">▶</button><button onclick="msg('PAUSE demonstrativo')">Ⅱ</button><button onclick="msg('STOP demonstrativo')">■</button><button onclick="msg('REC demonstrativo')">●</button><b style="color:var(--c);padding:9px" id="clock">00:00:00</b></div>
<nav class="tabs"><button class="active" onclick="tab('mixer',this)">Mixer</button><button onclick="tab('racks',this)">Racks</button><button onclick="tab('fx',this)">Plugins FX</button><button onclick="tab('route',this)">Roteamento</button><button onclick="tab('scenes',this)">Cenas</button><button onclick="tab('master',this)">Master</button><button onclick="tab('settings',this)">Ajustes</button></nav>
<section class="page show" id="mixer"><h2>Mixer</h2><div class="hint">Banco principal · 8 canais</div><div class="two" style="margin-bottom:10px"><button onclick="msg('Banco Drums selecionado')">Drums</button><button onclick="msg('Banco Vocals selecionado')">Vocals</button></div><div class="grid" id="channels"></div></section>
<section class="page" id="racks"><h2>Racks de efeitos</h2><div class="hint">Cadeias de processamento por canal</div><div class="list" id="racklist"></div><div class="card" id="rackedit" style="margin-top:10px"><b>Editor de rack</b><p class="hint">Selecione uma cadeia para editar seus macros.</p></div></section>
<section class="page" id="fx"><h2>Plugins & efeitos</h2><div class="hint">Catálogo demonstrativo · VST3 / VST2</div><div class="list" id="fxlist"></div></section>
<section class="page" id="route"><h2>Roteamento</h2><div class="hint">Saídas, buses e envios</div><div class="list" id="routes"></div></section>
<section class="page" id="scenes"><h2>Cenas & snapshots</h2><div class="hint">Layouts rápidos para cada momento</div><div class="grid" id="scenelist"></div><button style="margin-top:10px" onclick="msg('Criar cena: demonstração')">＋ Nova cena</button></section>
<section class="page" id="master"><h2>Master Control</h2><div class="hint">Saída principal · Stereo Out</div><div class="card"><div class="topline"><b>MASTER VOLUME</b><span class="val" id="masterval">0 dB</span></div><input type="range" min="-60" max="6" value="0" oninput="masterval.textContent=this.value+' dB'"><div class="meter"><i style="width:75%"></i></div><div class="actions"><button onclick="this.classList.toggle('active')">MUTE</button><button onclick="this.classList.toggle('active')">DIM</button><button onclick="this.classList.toggle('active')">MONO</button></div></div><div class="two" style="margin-top:10px"><div class="card"><b>Phones</b><input type="range" min="-60" max="6" value="-12"></div><div class="card"><b>Talkback</b><button style="width:100%;margin-top:8px" onclick="this.classList.toggle('active')">🎙 Talk</button></div></div></section>
<section class="page" id="settings"><h2>Ajustes</h2><div class="warn">Protótipo interativo offline. Os comandos alteram apenas a demonstração e ainda não controlam o REAPER nem processam áudio.</div><div class="card"><b>Conexão futura</b><p class="hint">Bridge Windows · IP · Porta · Token</p><div class="control"><label>Endereço IP</label><input placeholder="192.168.0.10" style="width:100%;padding:10px;background:#09111d;color:white;border:1px solid var(--line);border-radius:8px"></div><div class="control"><label>Porta</label><input value="8765" style="width:100%;padding:10px;background:#09111d;color:white;border:1px solid var(--line);border-radius:8px"></div><button onclick="msg('Configuração guardada nesta demonstração')">Salvar</button></div></section><div class="bottom"></div>
<script>
const names=['Kick','Snare','Hi-Hat','Bass','Guitar','Keys','Lead Vox','Backing'];let vals=[-6,-8,-12,-4,-9,-7,-5,-10];
document.getElementById('channels').innerHTML=names.map((n,i)=>'<div class="card"><div class="topline"><b>'+n+'</b><span class="badge">CH '+(i+1)+'</span></div><div class="meter"><i style="width:'+(60+i*3)+'%"></i></div><div class="topline"><small>Volume</small><span class="val" id="v'+i+'">'+vals[i]+' dB</span></div><input type="range" min="-60" max="6" value="'+vals[i]+'" oninput="vals['+i+']=this.value;document.getElementById(\'v'+i+'\').textContent=this.value+\' dB\'"><div class="actions"><button onclick="this.classList.toggle(\'active\')">M</button><button onclick="this.classList.toggle(\'active\')">S</button><button onclick="msg(\'FX do canal '+n+'\')">FX</button></div></div>').join('');
const racks=['Vocal Chain','Drum Bus','Bass Control','Guitar Space','Keys Wide','Clean Reverb','Tempo Delay','Master Polish','Parallel Punch'];document.getElementById('racklist').innerHTML=racks.map((n,i)=>'<div class="item"><div><b>'+n+'</b><small>Rack '+(i+1)+' · cadeia de efeitos</small></div><button onclick="editRack(\''+n+'\')">Editar</button></div>').join('');
function editRack(n){document.getElementById('rackedit').innerHTML='<b>'+n+'</b>'+['Input','Intensity','Space','Mix'].map(x=>'<div class="control"><label>'+x+'<span>50%</span></label><input type="range" value="50"></div>').join('')+'<button onclick="msg(\'Rack salvo\')">Salvar cadeia</button>'}
const fx=['CLA-76 · Compressor','Renaissance Vox · Vocal','H-Delay · Delay','SSL E-Channel · Channel strip','Waves Tune Real-Time · Pitch','Renaissance EQ · Equalizer','Abbey Road Plates · Reverb','L2 · Limiter','Doubler · Stereo','API 2500 · Bus compressor'];document.getElementById('fxlist').innerHTML=fx.map(n=>'<div class="item"><div><b>'+n.split(' · ')[0]+'</b><small>'+n.split(' · ')[1]+' · Waves</small></div><button onclick="editFx(\''+n.split(' · ')[0]+'\')">Abrir</button></div>').join('');
function editFx(n){msg('Editor de parâmetros: '+n)}
document.getElementById('routes').innerHTML=names.slice(0,6).map(n=>'<div class="item"><b>'+n+'</b><select style="background:#09111d;color:white;border:1px solid var(--line);padding:8px;border-radius:8px"><option>Master / Stereo</option><option>Bus Drums</option><option>Bus Music</option><option>Bus Vocals</option><option>FX Send</option></select></div>').join('');
document.getElementById('scenelist').innerHTML=['Live Band','Vocal Recording','Mixagem','Drums Focus','Keys & Synths','Mastering'].map((n,i)=>'<button class="scene" onclick="msg(\'Cena '+n+' selecionada\')"><b>'+n+'</b><small>Snapshot '+(i+1)+'</small></button>').join('');
function tab(id,b){document.querySelectorAll('.page').forEach(x=>x.classList.remove('show'));document.getElementById(id).classList.add('show');document.querySelectorAll('.tabs button').forEach(x=>x.classList.remove('active'));b.classList.add('active')}
function msg(t){let x=document.createElement('div');x.textContent=t;x.style='position:fixed;bottom:20px;left:50%;transform:translateX(-50%);background:#1b4568;border:1px solid #39a7ff;padding:12px 16px;border-radius:12px;z-index:20';document.body.appendChild(x);setTimeout(()=>x.remove(),1800)}
let sec=0;setInterval(()=>{sec++;clock.textContent=new Date(sec*1000).toISOString().slice(11,19)},1000);
</script></body></html>
""";
}
