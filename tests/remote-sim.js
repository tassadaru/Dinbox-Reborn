// Favourites with remotes that have no Menu or rewind/forward keys (Xiaomi Mi Box S, Google TV Streamer, ...):
// hold OK in Favorites opens Remove / Move / Order; Move uses up/down, OK ends it. Hold OK on the start screen
// opens the profiles. Run: node tests/remote-sim.js
const fs = require('fs');
global.location = { protocol: 'https:', host: 'portal.example' };
global.window = global;
global.setTimeout = (f, ms) => { if (!(ms >= 1000)) { f(); return 0; } return 1; }; global.clearTimeout = () => {}; global.setInterval = () => 1;
const listeners = {};
global.addEventListener = (t, f) => { (listeners[t] = listeners[t] || []).push(f); };
function key(type, keyCode) {
  let stopped = false;
  const e = { type, keyCode, preventDefault() {}, stopImmediatePropagation() { stopped = true; }, stopPropagation() {} };
  (listeners[type] || []).forEach(f => f(e));
  return stopped;   // true = the portal never sees the key
}
const note = { textContent: '', style: {}, setAttribute() {}, get offsetWidth() { return 0; } };
global.document = { body: { appendChild() {} }, createElement: () => note, querySelectorAll: () => [] };
let logs = [], choices = [], profileWin = [];
let store = JSON.stringify({ v: 2, imported: { ch: true, vod: true }, active: 'p1', sync: { ch: [10, 20, 30], vod: [], t: 1 },
  profiles: [{ id: 'p1', name: 'Principal', vod: [], order: { mode: 'number', custom: [] }, ch: [10, 20, 30].map((id, i) =>
    ({ id, pos: i, names: ['Ch ' + id], logos: [{ u: '/l/' + id + '.png', h: '', k: 'c' + id }], added: i + 1, miss: 0 })) }] });
global.DfxFav = { load: () => store, save: j => { store = j; }, log: s => logs.push(s), thumb() {}, hashOf: () => '', hashUrls() {},
  img: k => 'data:' + k, keep() {}, stats: () => '', choose: (t, items, k) => choices.push({ t, items: JSON.parse(items), k }),
  profiles: (json, mode) => profileWin.push(mode) };
const server = [10, 20, 30, 40].map(id => ({ id, name: 'Ch ' + id, icon: '/l/' + id + '.png', number: id, is_favorited: id < 40 ? 1 : 0 }));
let favList = [];
const sentReq = [];
global.App = {
  data: {
    request: (u, p, cb) => {
      sentReq.push([u, p]);
      if (/channel\/list/.test(u)) return cb({ error: 0, channels: JSON.parse(JSON.stringify(server)) });
      cb({ error: 0 });
    },
    getAuthKey: () => 'k', getChannelById: () => null, refreshNumberOfFavoritedChannels() {},
    requestSettingsSaveUnfavoriteChannel(p, cb) { App.data.request('/tvmiddleware/api/settings/save/', { unfavorite_channel: p.cid }, d => cb(d.error)); },
    requestSettingsSaveFavoriteChannel(p, cb) { App.data.request('/tvmiddleware/api/settings/save/', { favorite_channel: p.cid }, d => cb(d.error)); },
    getProgramCategoryChannelList: id => id === 'favorites' ? favList : null,
  },
  display: { getCurrentScreenName: () => 'tv', getCurrentPopupScreen: () => null, getCurrentScreen: () => tv },
};
global.Helper = { isVisible: () => false };
let cursor = 0;
const tv = {
  getSelectedCategory: () => ({ id: 'favorites' }),
  getSelectedChannel: () => favList[cursor],
  key_up() { cursor = Math.max(0, cursor - 1); }, key_down() { cursor = Math.min(favList.length - 1, cursor + 1); },
  refreshChannelsMenu() {}, refreshChannelList() {},
  key_blue() { /* the portal's favourite toggle */ const c = favList[cursor]; App.data.request('/tvmiddleware/api/settings/save/', c.is_favorited ? { unfavorite_channel: c.id } : { favorite_channel: c.id }, () => {}); },
};
tv.key_blue.toString = () => 'function(){ requestSettingsSave(is_favorited ? Unfavorite : favorite) }';
global.onLongKeyEnter = () => {};
global.onAppKeyEvent = () => {};

eval(fs.readFileSync(require('path').join(__dirname, '..', 'patch', 'favs.js'), 'utf8'));
let L; App.data.request('/tvmiddleware/api/v2/channel/list/', {}, d => L = d);
favList = L.channels.filter(c => c.is_favorited && c.id < 1900000000);
const ids = () => favList.map(c => c.id).join(',');
let ok = 0, bad = 0; function check(n, c, x) { if (c) { ok++; console.log('PASS', n); } else { bad++; console.log('FAIL', n, x !== undefined ? JSON.stringify(x) : ''); } }

// 1 hold OK in Favorites: the options window, nothing removed yet
DfxFavs._setLabelShown(true);   // some boxes still show the user ID in the lists: Favorites must win
cursor = 0; onLongKeyEnter();
check('hold OK in Favorites opens Remove / Move / Order / Profiles (even with the user ID visible)', profileWin.length === 0 && choices.length === 1 && choices[0].items.length === 4 && /Profil/.test(choices[0].items[3]) && /Elimin/.test(choices[0].items[0]) && /Mut/.test(choices[0].items[1]) && /Ordinea/.test(choices[0].items[2]), choices);
check('nothing removed by just opening it', DfxFavs._store().ch.length === 3);

// 2 Move: down twice moves "Ch 10" to the end; the portal never sees those keys; OK ends move mode
DfxFavs.onChoice(choices[0].k, 1);
check('the OK that picked "Move" does not reach the list', key('keyup', 13) === true);
check('move mode: hint on screen', /Mutare/.test(note.textContent) && /OK = gata/.test(note.textContent), note.textContent);
check('down is taken by move mode', key('keydown', 40) === true);
key('keyup', 40); key('keydown', 40); key('keyup', 40);
check('channel moved to the end, cursor followed', ids() === '20,30,10' && cursor === 2, [ids(), cursor]);
check('order switched to custom', DfxFavs._store().order.mode === 'custom' && DfxFavs._store().order.custom.join(',') === '20,30,10', DfxFavs._store().order);
check('edge message at the end', (key('keydown', 40), /deja ultimul/.test(note.textContent)), note.textContent);
check('OK ends move mode (and is not passed on)', key('keydown', 13) === true && key('keyup', 13) === true);
check('after move mode, arrows work normally again', key('keydown', 40) === false);

// 3 Order window: pick "by name"
cursor = 0; onLongKeyEnter();
DfxFavs.onChoice(choices[choices.length - 1].k, 2);
const orderWin = choices[choices.length - 1];
check('order window lists the 4 orders with the current one ticked', orderWin.items.length === 4 && orderWin.items.some(x => /✓/.test(x)), orderWin.items);
DfxFavs.onChoice(orderWin.k, 1);
check('order set by name', DfxFavs._store().order.mode === 'name');

// 4 Remove
cursor = 0; const first = favList[0].id; onLongKeyEnter();
DfxFavs.onChoice(choices[choices.length - 1].k, 0);
check('Remove removes the highlighted favourite', !DfxFavs._store().ch.some(f => f.id === first), DfxFavs._store().ch.map(f => f.id));

// 5 Back leaves move mode and is passed on to the portal
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(choices[choices.length - 1].k, 1); key('keyup', 13);
check('Back is passed on to the portal', key('keydown', 8) === false);
check('arrows free after Back', key('keydown', 38) === false);

// 6 the Profiles line of the Favorites window
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(choices[choices.length - 1].k, 3);
check('"Profiles" line opens the profile window', profileWin[profileWin.length - 1] === 'menu', profileWin);

// 7 Menu in Favorites keeps cycling the order even with the user ID visible
const before = DfxFavs._store().order.mode; profileWin.length = 0;
onAppKeyEvent(82);
check('Menu in Favorites = order, not profiles', profileWin.length === 0 && DfxFavs._store().order.mode !== before, [before, DfxFavs._store().order.mode, profileWin]);

// 8 hold OK on the start screen (nothing highlighted) = profiles
App.display.getCurrentScreen = () => ({ getSelectedCategory: () => null });
onLongKeyEnter();
check('hold OK on the start screen opens the profiles', profileWin[profileWin.length - 1] === 'menu', profileWin);

console.log(`${ok} passed, ${bad} failed`);
if (bad) { console.log(logs.join('\n')); process.exit(1); }
