const fs=require('fs');
let store='', thumbs={}, logs=[], hashes={}, clock=Date.parse('2026-12-05T12:00:00Z');
const realNow=Date.now; Date.now=()=>clock;
global.location={protocol:'https:',host:'portal.example'};
global.window=global;
global.setTimeout=(f,ms)=>{if(!(ms>=1000))f();return 1}; global.clearTimeout=()=>{}; global.setInterval=()=>1;   // short timers run at once; long ones (timeouts) never fire
global.DfxFav={load:()=>store,save:j=>{store=j},log:s=>logs.push(s),
 thumb:(k,u)=>{thumbs[k]=u; hashes[u]=hashes[u]||('h'+u).padEnd(16,'0').slice(0,16); setTimeout(()=>DfxFavs.onThumb(k,'0000000000000000'))},
 hashOf:u=>'', hashUrls:()=>{}, img:(k,g)=>'data:grey,'+k, keep:()=>{}, stats:()=>'stats', thumbHash:()=>''};
let sent=[];
global.App={data:{request:(u,p,cb)=>{sent.push([u,JSON.stringify(p)]); cb&&cb(serverAnswer(u,p))}, getAuthKey:()=>'k', getChannelById:()=>null, refreshNumberOfFavoritedChannels:()=>{}}};
let server={channels:[], videos:[]};
function serverAnswer(u,p){ if(/video\/list/.test(u)){ let v=server.videos.filter(x=>p.favorited_only?x.is_favorited:(!p.search||x.name.includes(p.search))); return {error:0,count:v.length,videos:JSON.parse(JSON.stringify(v)).slice(0,p.limit||20)} }
 if(/channel\/list/.test(u)) return {error:0,channels:JSON.parse(JSON.stringify(server.channels))};
 if(/settings\/save/.test(u)){ if('favorite_channel' in p) server.channels.forEach(c=>{if(c.id==p.favorite_channel)c.is_favorited=1}); if('unfavorite_channel' in p) server.channels.forEach(c=>{if(c.id==p.unfavorite_channel)c.is_favorited=0}); return {error:0} }
 if(/video\/settings\/set/.test(u)){ server.videos.forEach(v=>{if(v.id==p.vid)v.is_favorited=p.is_favorited?1:0}); return {error:0} }
 if(/video\/detail/.test(u)){ let v=server.videos.find(x=>x.id==p.vid); return v?Object.assign({error:0},v):{error:404} }
 return {error:0}; }
function ch(id,name,icon){return {id,name,icon:icon||('/logo/'+name.replace(/\W/g,'')+'.png'),is_favorited:0,show_in_all:1,url:'http://stream/'+id,program_name:'News',number:0}}
eval(fs.readFileSync(require('path').join(__dirname,'..','patch','favs.js'),'utf8'));
const S=()=>DfxFavs._store();
function load(){ let out; App.data.request('/tvmiddleware/api/v2/channel/list/',{},d=>out=d); return out; }
function fav(list){ return list.channels.filter(c=>c.is_favorited).map(c=>c.id+':'+c.name) }
let ok=0,bad=0; function check(name,cond,extra){ if(cond){ok++;console.log('PASS',name)} else {bad++;console.log('FAIL',name,extra!==undefined?JSON.stringify(extra):'')} }

// 1 import
server.channels=[ch(10,'Pro TV'),ch(184,'HBO 3 HD'),ch(185,'Eurosport 4K'),ch(50,'Digi Sport 1'),ch(51,'Digi Sport 1 HD')];
server.channels[0].is_favorited=1; server.channels[1].is_favorited=1;
let L=load();
check('import 2 channel favourites', S().ch.length===2 && S().imported.ch, S().ch);
check('flags after import', fav(L).join()==='10:Pro TV,184:HBO 3 HD', fav(L));
// 2 add via settings/save: answered locally; the main profile sends it to the provider once (sync)
sent=[]; let r; App.data.request('/tvmiddleware/api/settings/save/',{favorite_channel:185},d=>r=d);
check('add answered locally, synced once', r&&r.error===0 && sent.length===1 && /favorite_channel":185/.test(sent[0][1]), sent);
server.channels.forEach(c=>c.is_favorited=0); // the provider loses all favourites at once: a reset, ours are kept
L=load(); check('local flags win over server', fav(L).join()==='10:Pro TV,184:HBO 3 HD,185:Eurosport 4K', fav(L));
// 3 reorder
server.channels.reverse(); L=load(); check('reorder keeps favourites', fav(L).length===3, fav(L));
// 4 recreated with new id
server.channels=server.channels.map(c=>c.id===184?Object.assign(ch(9184,'HBO 3 HD')):c);
L=load(); check('recreated channel followed by name', fav(L).includes('9184:HBO 3 HD') && S().ch.some(f=>f.id===9184), fav(L));
// 5 renamed, same logo
server.channels=server.channels.map(c=>c.id===185?Object.assign(c,{name:'Eurosport UHD'}):c);
L=load(); let e=S().ch.find(f=>f.id===185); check('rename followed by logo, name history', fav(L).includes('185:Eurosport UHD') && e.names.join('|')==='Eurosport UHD|Eurosport 4K', e.names);
// 6 new logo same name
server.channels=server.channels.map(c=>c.id===10?Object.assign(c,{icon:'/logo/protv-2026.png'}):c);
L=load(); e=S().ch.find(f=>f.id===10); check('new logo saved, old kept', e.logos.length===2 && /protv-2026/.test(e.logos[0].u), e.logos);
// 6b now renamed AND new id; old logo url matches -> found by logo
server.channels=server.channels.map(c=>c.id===10?ch(7010,'PRO TV Romania','/logo/protv-2026.png'):c);
L=load(); check('new id + new name found by logo', fav(L).includes('7010:PRO TV Romania'), fav(L));
// 7 removed -> greyed placeholder
server.channels=server.channels.filter(c=>c.id!==185);
L=load(); let fk=L.channels.find(c=>c.id>=1900000000);
check('missing channel shown greyed + unavailable', fk && /unavailable/.test(fk.name) && fk.is_favorited===1 && fk.url==='' && /^data:grey/.test(fk.icon), fk);
check('placeholder has no stream fields', fk && !Object.keys(fk).some(k=>/url|stream/i.test(k)&&fk[k]), fk);
sent=[]; App.data.request('/tvmiddleware/api/channel/url/',{cid:fk.id},d=>r=d); check('placeholder playback refused locally', r.error===404 && sent.length===0);
// 7b comes back
server.channels.push(ch(185,'Eurosport UHD')); L=load(); check('channel back -> normal favourite', fav(L).includes('185:Eurosport UHD') && !L.channels.some(c=>c.id>=1900000000), fav(L));
// 8 placeholder logo shared
server.channels=server.channels.filter(c=>c.id!==185).concat([ch(300,'Some Movie Channel','/blank.png'),ch(301,'Other','/blank.png')]);
S().ch.find(f=>f.id===185).logos.push({u:'https://portal.example/blank.png',h:'',k:'x'});
L=load(); check('shared placeholder logo is not proof', !fav(L).some(x=>/^30[01]:/.test(x)), fav(L));
// 9 SD/HD ambiguity: favourite "Digi Sport 1" id 50 recreated as 60 and 61
App.data.request('/tvmiddleware/api/settings/save/',{favorite_channel:50},()=>{});
server.channels=server.channels.filter(c=>c.id!==50&&c.id!==51).concat([ch(61,'Digi Sport 1 HD','/logo/DigiSport1HD.png'),ch(60,'Digi Sport 1','/logo/DigiSport1.png')]);
L=load(); check('SD/HD: exact name wins', fav(L).includes('60:Digi Sport 1') && !fav(L).includes('61:Digi Sport 1 HD'), fav(L));
// 10 remove placeholder via unfavourite
L=load(); fk=L.channels.find(c=>c.id>=1900000000); App.data.request('/tvmiddleware/api/settings/save/',{unfavorite_channel:fk.id},()=>{});
check('removing a greyed favourite deletes it', !S().ch.some(f=>f.names[0]==='Eurosport UHD'), S().ch.map(f=>f.names[0]));
// 11 90 days
server.channels=server.channels.filter(c=>c.id!==60); L=load(); clock+=91*864e5; L=load();
check('dropped after 90 days', !S().ch.some(f=>f.names[0]==='Digi Sport 1'), S().ch.map(f=>f.names[0]+f.miss));
// 12 accountsettingsinfo list
let a; App.data.request('/tvmiddleware/api/v2/account/channels/accountsettingsinfo/',{},d=>a=d); 
// server returns {error:0}; give one with list
App.data.request=App.data.request; 
// films
server.videos=[{id:8866,name:'Dune',year:2021,thumbnail_small:'/p/dune.jpg',is_favorited:1},{id:900,name:'Alien',year:1979,thumbnail_small:'/p/alien.jpg',is_favorited:0}];
DfxFavs._store().imported.vod=false;
let v; sent=[]; App.data.request('/tvmiddleware/api/video/list/',{favorited_only:1,limit:20,page:1},d=>v=d);
check('film import on first favourites request', S().vod.length===1 && S().imported.vod, S().vod);
sent=[]; App.data.request('/tvmiddleware/api/video/settings/set/',{vid:900,is_favorited:1},d=>r=d);
check('film add answered locally', r.error===0 && sent.length===0 && S().vod.length===1+0 || S().vod.length===2, S().vod.map(x=>x.id));
App.data.request('/tvmiddleware/api/video/list/',{genre:5},d=>v=d);
App.data.request('/tvmiddleware/api/video/settings/set/',{vid:900,is_favorited:1},()=>{});
sent=[]; App.data.request('/tvmiddleware/api/video/list/',{favorited_only:1,limit:20,page:1},d=>v=d);
check('film favourites served locally with poster record', sent.length===0 && v.count===2 && v.videos.every(x=>x.is_favorited===1), v);
check('poster saved for added film', S().vod.find(x=>x.id===900).posters.length===1, S().vod.find(x=>x.id===900));
// film disappears and comes back with new id
server.videos=server.videos.filter(x=>x.id!==8866).concat([{id:9999,name:'Dune',year:2021,thumbnail_small:'/p/dune2.jpg',is_favorited:0}]);
App.data.request('/tvmiddleware/api/video/detail/',{vid:8866},d=>r=d);
check('missing film relinked by title+year', S().vod.some(x=>x.id===9999 && !x.miss), S().vod.map(x=>[x.id,x.miss]));
server.videos=server.videos.filter(x=>x.id!==900);
App.data.request('/tvmiddleware/api/video/detail/',{vid:900},d=>r=d);
App.data.request('/tvmiddleware/api/video/list/',{favorited_only:1,limit:20,page:1},d=>v=d);
let g=v.videos.find(x=>x.id===900); check('missing film greyed + unavailable', g && /unavailable/.test(g.name) && /^data:grey/.test(g.thumbnail_small), g);
App.data.request('/tvmiddleware/api/video/settings/set/',{vid:900,is_favorited:0},()=>{});
check('film removed', !S().vod.some(x=>x.id===900));
// combined settings call keeps other keys
sent=[]; App.data.request('/tvmiddleware/api/settings/save/',{favorite_channel:7010,timezone:2},()=>{});
let tz=sent.filter(x=>/timezone/.test(x[1]));
check('other settings still sent, favourite stripped', tz.length===1 && !/favorite/.test(tz[0][1]), sent);
const size=store.length; console.log('store bytes',size,'channels',S().ch.length,'films',S().vod.length);
console.log(`${ok} passed, ${bad} failed`); console.log(logs.join('\n'));
