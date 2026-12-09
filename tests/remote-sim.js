// Hold OK = a menu (rule, 9 Dec 2026), for every remote incl. Xiaomi Mi Box S / Google TV Streamer:
// Favorites: Play / Move / Remove; any other list: Play / Add or Remove from favourites; short OK plays.
// Hold OK on the start screen with nothing highlighted opens the profiles. Run: node tests/remote-sim.js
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
let cursor = 0, played = 0, category = 'favorites';
const tv = {
  getSelectedCategory: () => ({ id: category }),
  key_enter() { played++; },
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

const last = () => choices[choices.length - 1];
// 1 hold OK in Favorites: Play / Move / Remove (even with the user ID visible), nothing done yet
DfxFavs._setLabelShown(true);
cursor = 0; onLongKeyEnter();
check('Favorites menu: Play / Move / Remove', profileWin.length === 0 && last().items.length === 3 && /Play/.test(last().items[0]) && /Move/.test(last().items[1]) && /Remove/.test(last().items[2]), last());
check('nothing removed by just opening it', DfxFavs._store().ch.length === 3);

// 2 Play = the portal's own OK
DfxFavs.onChoice(last().k, 0);
check('Play plays the highlighted channel', played === 1);

// 3 Move menu: Up / Down / To the top / To the bottom / Free move / Sort
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1);
check('Move menu has 6 lines', last().items.length === 6 && /Up/.test(last().items[0]) && /top/.test(last().items[2]) && /Free move/.test(last().items[4]) && /Sort/.test(last().items[5]), last().items);
DfxFavs.onChoice(last().k, 1);   // Down
check('Down: one step, cursor follows', ids() === '20,10,30' && cursor === 1, [ids(), cursor]);
check('after menu Down, still in move mode (arrows keep moving)', /OK = gata/.test(note.textContent), note.textContent);
key('keyup', 13); key('keydown', 13); key('keyup', 13);   // OK = done
onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 3);   // To the bottom
check('To the bottom', ids() === '20,30,10' && cursor === 2, [ids(), cursor]);
onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 2);   // To the top
check('To the top', ids() === '10,20,30' && cursor === 0, [ids(), cursor]);
onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 0);   // Up at the top
check('Up at the top: "already first"', /deja primul/.test(note.textContent), note.textContent);
key('keyup', 13); key('keydown', 13); key('keyup', 13);
check('order switched to custom', DfxFavs._store().order.mode === 'custom', DfxFavs._store().order);

// 4 Free move with up/down, OK ends; the portal never sees those keys
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 4);
check('the OK that picked "Free move" does not reach the list', key('keyup', 13) === true);
check('free move: hint on screen', /Mutare/.test(note.textContent) && /OK = gata/.test(note.textContent), note.textContent);
check('down is taken by move mode', key('keydown', 40) === true);
key('keyup', 40); key('keydown', 40); key('keyup', 40);
check('moved to the end, cursor followed', ids() === '20,30,10' && cursor === 2, [ids(), cursor]);
check('OK ends move mode (and is not passed on)', key('keydown', 13) === true && key('keyup', 13) === true);
check('after move mode, arrows work normally again', key('keydown', 40) === false);
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 4); key('keyup', 13);
check('Back is passed on and ends move mode', key('keydown', 8) === false && key('keydown', 38) === false);

// 5 Sort from the Move menu
cursor = 0; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 5);
check('sort window lists the 4 orders with the current one ticked', last().items.length === 4 && last().items.some(x => /✓/.test(x)), last().items);
DfxFavs.onChoice(last().k, 1);
check('order set by name', DfxFavs._store().order.mode === 'name');

// 6 Remove
cursor = 0; const first = favList[0].id; onLongKeyEnter();
DfxFavs.onChoice(last().k, 2);
check('Remove removes the highlighted favourite', !DfxFavs._store().ch.some(f => f.id === first), DfxFavs._store().ch.map(f => f.id));

// 7 any other list: Play / Add (not a favourite) or Remove (a favourite)
category = 'all'; DfxFavs._setLabelShown(false);
favList = L.channels.filter(c => c.id < 1900000000);
cursor = favList.findIndex(c => c.id === 40);
onLongKeyEnter();
check('other list, not a favourite: Play / Add', last().items.length === 2 && /Play/.test(last().items[0]) && /Add to favourites/.test(last().items[1]), last().items);
DfxFavs.onChoice(last().k, 1);
check('Add adds it', DfxFavs._store().ch.some(f => f.id === 40), DfxFavs._store().ch.map(f => f.id));
favList[cursor].is_favorited = 1;
onLongKeyEnter();
check('other list, a favourite: Play / Remove', /Remove from favourites/.test(last().items[1]), last().items);
const p0 = played; DfxFavs.onChoice(last().k, 0);
check('Play from another list', played === p0 + 1);

// 8 Menu (Fire TV) in Favorites still cycles the order, even with the user ID visible
category = 'favorites'; DfxFavs._setLabelShown(true); favList = L.channels.filter(c => c.is_favorited && c.id < 1900000000);
const before = DfxFavs._store().order.mode; profileWin.length = 0;
onAppKeyEvent(82);
check('Menu in Favorites = order, not profiles', profileWin.length === 0 && DfxFavs._store().order.mode !== before, [before, DfxFavs._store().order.mode, profileWin]);

// 10 Favorites as a GRID (Google TV Streamer / Xiaomi): 3 tiles per row, up/down jump a whole row,
//    left/right one tile without wrapping. Free move must keep moving the SAME channel and keep the highlight on it.
(function gridTest() {
  const COLS = 3;
  const grid = [101, 102, 103, 104, 105, 106, 107].map(id => ({ id, name: 'G' + id, number: id, is_favorited: 1 }));
  let gc = 0;
  const g = {
    getSelectedCategory: () => ({ id: 'favorites' }), getSelectedChannel: () => grid[gc], key_enter() {},
    key_up() { if (gc - COLS >= 0) gc -= COLS; }, key_down() { if (gc + COLS < grid.length) gc += COLS; },
    key_left() { if (gc % COLS > 0) gc--; }, key_right() { if (gc % COLS < COLS - 1 && gc + 1 < grid.length) gc++; },
    refreshChannelsMenu() {}, refreshChannelList() {},
  };
  const oldScreen = App.display.getCurrentScreen, oldList = App.data.getProgramCategoryChannelList;
  App.display.getCurrentScreen = () => g;
  App.data.getProgramCategoryChannelList = id => id === 'favorites' ? grid : null;
  const gids = () => grid.map(c => c.id).join(',');
  gc = 0; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 4); key('keyup', 13);
  for (let n = 0; n < 6; n++) { key('keydown', 40); key('keyup', 40); }
  check('grid: free move takes the same channel from first to last', gids() === '102,103,104,105,106,107,101', gids());
  check('grid: highlight stays on the moved channel', grid[gc].id === 101, [gc, grid[gc].id]);
  key('keydown', 37); key('keyup', 37);
  check('grid: left = one position earlier, highlight follows', gids() === '102,103,104,105,106,101,107' && grid[gc].id === 101, [gids(), grid[gc].id]);
  key('keydown', 13); key('keyup', 13);
  gc = 2; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 1);   // menu "Down": one step, then keep moving
  check('grid: menu Down moves one step across the row end', gids() === '102,103,105,104,106,101,107' && grid[gc].id === 104, [gids(), grid[gc] && grid[gc].id]);
  key('keyup', 13); key('keydown', 40); key('keyup', 40);
  check('grid: after menu Down the arrows keep moving it', gids() === '102,103,105,106,104,101,107' && grid[gc].id === 104, [gids(), grid[gc].id]);
  key('keydown', 13); key('keyup', 13);
  gc = 5; onLongKeyEnter(); DfxFavs.onChoice(last().k, 1); DfxFavs.onChoice(last().k, 2);   // To the top
  check('grid: to the top, highlight on it', grid[0].id === 101 && gc === 0, [gids(), gc]);
  App.display.getCurrentScreen = oldScreen; App.data.getProgramCategoryChannelList = oldList;
})();

// 9 start screen: nothing highlighted -> profiles
App.display.getCurrentScreen = () => ({ getSelectedCategory: () => null });
onLongKeyEnter();
check('hold OK on the start screen opens the profiles', profileWin[profileWin.length - 1] === 'menu', profileWin);

console.log(`${ok} passed, ${bad} failed`);
if (bad) { console.log(logs.join('\n')); process.exit(1); }
