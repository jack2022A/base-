// REAPER Surface Bridge — Node.js built-in modules only
const http=require('http'),fs=require('fs'),path=require('path'),crypto=require('crypto'),os=require('os');
const ROOT=path.resolve(__dirname,'..'), DATA=path.join(__dirname,'data');
fs.mkdirSync(DATA,{recursive:true});
const SNAP=path.join(DATA,'snapshot.json'), CMD=path.join(DATA,'commands.tsv');
const PORT=8080;
if(!fs.existsSync(SNAP)) fs.writeFileSync(SNAP,JSON.stringify({connected:false,session:{project:'',tempo:0,playing:false},tracks:[],updated:0},null,2));
function send(res,code,obj){res.writeHead(code,{'Content-Type':'application/json; charset=utf-8','Access-Control-Allow-Origin':'*','Access-Control-Allow-Headers':'Content-Type','Access-Control-Allow-Methods':'GET,POST,OPTIONS','Cache-Control':'no-store'});res.end(JSON.stringify(obj));}
const types={'.html':'text/html; charset=utf-8','.js':'text/javascript; charset=utf-8','.css':'text/css; charset=utf-8','.webmanifest':'application/manifest+json'};
const server=http.createServer((req,res)=>{
 if(req.method==='OPTIONS'){res.writeHead(204,{'Access-Control-Allow-Origin':'*','Access-Control-Allow-Headers':'Content-Type','Access-Control-Allow-Methods':'GET,POST,OPTIONS'});return res.end();}
 const u=new URL(req.url,'http://localhost');
 if(u.pathname==='/api/health') return send(res,200,{bridge:'REAPER Surface',version:'0.1.0',tokenRequired:false});
 if(u.pathname.startsWith('/api/')){if(u.pathname==='/api/snapshot')return send(res,200,JSON.parse(fs.readFileSync(SNAP,'utf8')));if(u.pathname==='/api/command'&&req.method==='POST'){let b='';req.on('data',x=>b+=x);req.on('end',()=>{try{const c=JSON.parse(b);if(!c.type)throw Error('type obrigatório');const id=crypto.randomUUID();const fields=[id,c.type,c.trackGuid||'',c.fxIndex??'',c.paramIndex??'',c.value??''];if(fields.some(v=>String(v).includes('\t')||String(v).includes('\n')))throw Error('Campo inválido');fs.appendFileSync(CMD,fields.join('\t')+'\n');send(res,202,{queued:true,id});}catch(e){send(res,400,{error:e.message});}});return;}return send(res,404,{error:'Endpoint inexistente'});}
 let p=path.resolve(ROOT,'.'+decodeURIComponent(u.pathname));if(!p.startsWith(ROOT))return send(res,403,{error:'Forbidden'});if(u.pathname==='/')p=path.join(ROOT,'app','index.html');fs.readFile(p,(e,d)=>{if(e){res.writeHead(404);return res.end('Not found');}res.writeHead(200,{'Content-Type':types[path.extname(p)]||'application/octet-stream'});res.end(d);});
});
server.listen(PORT,'0.0.0.0',()=>{console.log('REAPER Surface Bridge em http://0.0.0.0:'+PORT);console.log('Autenticação por token desativada.');console.log('No Android, use o IP deste PC e a mesma porta.');});
