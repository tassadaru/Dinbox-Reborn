// fix13: HD<->SD, categories, automatic Refresh (simulated portal, simulated clock)
const fs=require('fs'); let T=1e12; const Q=[]; let tid=0;
Date.now=()=>T; global.setTimeout=(f,ms)=>{Q.push({id:++tid,at:T+(ms||0),f});return tid}; global.clearTimeout=i=>{const k=Q.findIndex(x=>x.id===i);if(k>=0)Q.splice(k,1)};
global.setInterval=(f,ms)=>{const o={id:++tid,at:T+ms,ms,f};Q.push(o);return o.id}; global.clearInterval=global.clearTimeout;
function run(ms){const end=T+ms;for(;;){let b=null;for(const x of Q)if(x.at<=end&&(!b||x.at<b.at))b=x;if(!b)break;T=Math.max(T,b.at);if(b.ms)b.at+=b.ms;else Q.splice(Q.indexOf(b),1);b.f()}T=end}
global.location={protocol:'https:',host:'p.example'};global.window=global;global.addEventListener=()=>{};
const note={textContent:'',style:{},setAttribute(){},get offsetWidth(){return 0}};global.document={body:{appendChild(){}},createElement:()=>note,querySelectorAll:()=>[]};
const logs=[];let health={},isDown='1',calls=[];
global.DfxFav={load:()=>JSON.stringify({v:3,imported:{ch:true,vod:true},sync:{ch:[],vod:[],t:1},vod:[],ch:[],order:{mode:'number',custom:[]}}),save(){},log:s=>logs.push(s),freshUrl:(t,u)=>{global.fu=[t,u]},thumb(){},hashOf:()=>'',hashUrls(){},img:()=>'',keep(){},stats:()=>'',choose(){},updateState:()=>'done',version:()=>'x',
 f13:(w,a)=>{calls.push(w);if(w==='sport'){global.sp=a;return '1'}if(w==='sound'){if(global.snd===undefined)return '';if(a==='toggle')snd=snd==='off'?'on':'off';return snd}if(w==='down')return isDown;if(w==='test'){const o=JSON.parse(a);setTimeout(()=>DfxFavs.checked(o.t,health[o.k]||'ok'),300)}return '1'}};
const C=(id,name,x)=>Object.assign({id,name,icon:'',number:id,is_favorited:0,is_parent_control:0,has_subscription:1},x||{});
const chans=[C(7,'Antena 1'),C(8,'Antena 1 HD'),C(1,'TVR 1'),C(2,'TVR 1 HD'),C(50,'Solo HD'),C(60,'Adult HD',{is_parent_control:1}),C(61,'Adult'),C(86,'AMC'),C(285,'Maria TV'),C(87,'AXN')];
const cats=[{id:1,name:'Filme și seriale'},{id:2,name:'Religie'},{id:3,name:'Sport'}];const mem={1:[87],2:[],3:[1]};let catFail=false;
const catData={};let cur=0,mode=0,scr='player',popup='',state=1,list=chans,cat={id:'hd'},chan=null,plays=[];
global.App={player:{MODE_LIVETV:0,getMode:()=>mode,isActive:()=>state===1,getPlayingItemId:()=>cur,stop(r){this.last=r}},
 playerScreen:{getChannelList:()=>list,setChannelList:l=>list=l,getCategory:()=>cat,setCategory:c=>cat=c,setChannel:c=>chan=c,setChannelIndex(){},playChannel(){cur=chan.id;plays.push(cur);App.data.request('/tvmiddleware/api/channel/url/',{cid:cur,authkey:'k'},()=>{})},playChannelWithCategoryReset(id){list=chans;cat={id:'all'};chan=chans.find(c=>c.id===id);this.playChannel()}},
 lang:{get:k=>k==='Refresh'?'Reîmprospătează':k.startsWith('The auth')?'Cheia de autorizare a expirat.':k},
 popupScreen:{popupMessageElement:{textContent:''},getSelfObject:()=>({querySelectorAll:()=>[{textContent:'Închide',getClientRects:()=>[1]},{textContent:'Reîmprospătează',getClientRects:()=>[1]}]}),setListMenuSelectedItem(i){this.sel=i},key_enter(){this.pressed=(this.pressed||0)+1}},
 popupMessageScreen:{setMessageText(){}},settings:{},
 display:{getCurrentScreenName:()=>scr,getCurrentPopupScreenName:()=>popup,getCurrentPopupScreen:()=>null,getCurrentScreen:()=>null,showPopupScreen(){}},
 data:{request:(u,p,cb)=>{if(/category\/channel\/list/.test(u)){if(p.category_id&&catFail&&+p.category_id===3)return cb({error:1});return cb({error:0,programs:chans.filter(c=>!p.category_id||mem[p.category_id].includes(c.id)).map(c=>({id:c.id,name:c.name}))})}
   if(/channel\/list/.test(u))return cb({error:0,channels:JSON.parse(JSON.stringify(chans))});if(/channel\/url/.test(u))return cb({error:0,uri:'http://s.example/'+p.cid+'/i.m3u8?st=1&e=2'});cb({error:0,videos:[]})},
  getAuthKey:()=>'k',getChannelById:()=>null,refreshNumberOfFavoritedChannels(){},getProgramCategoryList:()=>cats,getProgramCategoryChannelList:id=>catData[id]||null,requestProgramCategoryChannelList(o,cb,iv,loc){App.loc=loc;const id=o.category_id||'all';if(id!=='all'&&catFail&&+id===3)return cb('error');catData[id]=chans.filter(c=>id==='all'||mem[id].includes(c.id)).map(c=>({id:c.id,name:c.name,number:c.id}));cb(0)}}};
global.Helper={isVisible:()=>false};global.onLongKeyEnter=()=>{};global.onAppKeyEvent=()=>{};
eval(fs.readFileSync(process.argv[2]||require('path').join(__dirname,'../patch/favs.js'),'utf8')); run(500);
App.data.request('/tvmiddleware/api/v2/channel/list/',{},()=>{}); run(500);
let ok=0,bad=0;const t=(n,c,x)=>{c?ok++:bad++;console.log(c?'PASS':'FAIL',n,c?'':JSON.stringify(x===undefined?logs.slice(-6):x))};
const play=id=>{chan=chans.find(c=>c.id===id);App.playerScreen.playChannel()};
play(8);cat={id:'fav'};const mine=list=[chans[1],chans[0]];
health={c7:'HTTP 402'};DfxFavs.hdDown('stopped');run(1000);t('SD down too: stays on HD',cur===8);
health={};isDown='0';DfxFavs.hdDown('stopped');run(1000);t('HD came back during the check: stays',cur===8);
isDown='1';DfxFavs.hdDown('stopped');run(1000);run(1500);t('HD down, SD ok: switches to Antena 1',cur===7&&cat.id==='fav');t('message RO+EN',/Am trecut pe Antena 1/.test(note.textContent)&&/Switched to Antena 1/.test(note.textContent),note.textContent);
health={c8:'HTTP 402'};run(95000);t('HD still down: stays on SD',cur===7);
health={};run(29000);const n0=plays.length;t('one or two good checks are not enough',cur===7||plays.length===n0);run(40000);t('three good checks: back to HD, same list',cur===8&&cat.id==='fav'&&list===mine);
DfxFavs.hdDown('stopped');run(1000);t('fails again soon: switches again',cur===7);let p1=plays.length;run(55000);t('...and waits longer before checking',cur===7&&plays.length===p1&&DfxFavs._q().Q.wait===60000,DfxFavs._q().Q);
run(60000);t('...then returns',cur===8);
DfxFavs.hdDown('stopped');run(1000);run(12000);play(2);run(400000);t('user picks another channel: watcher ends, never pulled away',cur===2&&!DfxFavs._q().Q.on);
play(8);DfxFavs.hdDown('stopped');run(1000);run(12000);play(8);run(300000);t('user goes back to HD: watcher ends',cur===8&&!DfxFavs._q().Q.on);
T+=7e5;DfxFavs.hdDown('stopped');run(1000);run(12000);scr='tv';run(200000);t('in a menu: no switch',cur===7);scr='player';run(8000);t('back on the player: switches',cur===8);
T+=7e5;DfxFavs.hdDown('x');run(1000);run(11000);state=0;run(70000);t('live TV left: watcher ends',!DfxFavs._q().Q.on);state=1;
play(50);DfxFavs.hdDown('x');run(1000);t('no SD twin: stays',cur===50);play(60);DfxFavs.hdDown('x');run(1000);t('PIN channel: stays',cur===60);
let d;const ask=c=>{App.data.requestProgramCategoryChannelList(c?{category_id:c}:{},()=>{});return App.data.getProgramCategoryChannelList(c||'all').map(x=>x.id)};
ask(0);DfxFavs._q().scan();run(60000);t('AMC added to films, Maria TV to religion',ask(1).join()==='86,87'&&ask(2).join()==='285',[ask(1),ask(2)]);t('AXN not doubled, Sport untouched',ask(3).join()==='1');
mem[3].push(86);run(22e6);t('provider assigns AMC itself: ours goes',ask(1).join()==='87',ask(1));catFail=true;mem[3]=[1];run(22e6);t('incomplete answer: nothing new added',ask(1).join()==='87');
popup='popup';App.popupScreen.popupMessageElement.textContent='Cheia de autorizare a expirat.';run(1500);t('expired key: Refresh pressed on the right button',App.popupScreen.pressed===1&&App.popupScreen.sel===1);run(60000);t('not pressed again within 2 minutes',App.popupScreen.pressed===1);
App.popupScreen.popupMessageElement.textContent='Alt mesaj';run(200000);t('other messages are left alone',App.popupScreen.pressed===1);
calls=[];App.player.stop(true);App.player.stop();t('channel change keeps the picture, leaving does not',calls.filter(x=>x==='keep').length===1);
scr='player';state=1;play(8);run(2500);global.fu=null;window.DfxFavs.twinLink('x','s9');run(800);t('twin link of Antena 1 HD answered',!!global.fu&&global.fu[0]==='s9'&&/^http/.test(global.fu[1]),global.fu);play(50);run(2500);global.fu=null;window.DfxFavs.twinLink('x','s10');run(800);t('no twin: empty answer',!!global.fu&&global.fu[1]==='',global.fu);
scr='player';state=1;catFail=false;play(1);run(2500);t('sports category: sports channel',global.sp==='1',[global.sp]);play(8);run(2500);t('Antena 1 HD is not a sports channel',global.sp==='0',[global.sp]);
scr='player';for(let i=0;i<3;i++){onAppKeyEvent(90);run(300)}t('fast forward three times: nothing special',global.snd===undefined);
console.log(ok+' ok, '+bad+' failed');
