// Favourite profiles + sync of the main profile with the provider account (patch/favs.js), without a TV.
// Run: node tests/profiles-sim.js
const fs = require('fs');
let clock = Date.parse('2026-12-09T12:00:00Z'); Date.now = () => clock;
global.location = { protocol: 'https:', host: 'portal.example' };
global.window = global;
global.setTimeout = (f, ms) => { if (!(ms >= 1000)) { f(); return 0; } return 1; }; global.clearTimeout = () => {}; global.setInterval = () => 1;
let logs = [], kept = '', dialogs = [];
// a store written by fix11 before profiles (v1): two channel favourites, one film, custom order
let store = JSON.stringify({ v: 1, imported: { ch: true, vod: true },
  ch: [{ id: 10, pos: 0, names: ['Pro TV'], logos: [{ u: 'https://portal.example/l/10.png', h: '', k: 'c10' }], added: 1, miss: 0 },
       { id: 20, pos: 1, names: ['TVR 1'], logos: [{ u: 'https://portal.example/l/20.png', h: '', k: 'c20' }], added: 2, miss: 0 }],
  vod: [{ id: 500, title: 'Dune', year: '2021', names: ['Dune'], posters: [{ u: 'https://portal.example/p/500.jpg', h: '', k: 'v500' }], obj: { id: 500, name: 'Dune' }, added: 3, miss: 0 }],
  order: { mode: 'custom', custom: [20, 10] } });
global.DfxFav = { load: () => store, save: j => { store = j; }, log: s => logs.push(s), thumb: () => {}, hashOf: () => '', hashUrls: () => {},
  img: k => 'data:grey,' + k, keep: k => { kept = k; }, stats: () => 'stats', profiles: (json, mode) => dialogs.push([mode, JSON.parse(json)]) };
const server = { channels: [], videos: [] };
let sent = [];
function answer(u, p) {
  if (/channel\/list/.test(u)) return { error: 0, channels: JSON.parse(JSON.stringify(server.channels)) };
  if (/video\/list/.test(u)) { const v = server.videos.filter(x => p.favorited_only ? x.is_favorited : true); return { error: 0, count: v.length, videos: JSON.parse(JSON.stringify(v)) }; }
  if (/settings\/save/.test(u)) {
    if ('favorite_channel' in p) server.channels.forEach(c => { if (c.id == p.favorite_channel) c.is_favorited = 1; });
    if ('unfavorite_channel' in p) server.channels.forEach(c => { if (c.id == p.unfavorite_channel) c.is_favorited = 0; });
    return { error: 0 };
  }
  if (/video\/settings\/set/.test(u)) { server.videos.forEach(v => { if (v.id == p.vid) v.is_favorited = p.is_favorited ? 1 : 0; }); return { error: 0 }; }
  return { error: 0 };
}
let allList = null;
global.App = { data: { request: (u, p, cb) => { sent.push([u, JSON.stringify(p)]); const d = answer(u, p); if (/channel\/list/.test(u)) allList = null; cb && cb(d); },
  getAuthKey: () => 'k', getChannelById: () => null, refreshNumberOfFavoritedChannels: () => {},
  getProgramCategoryChannelList: () => allList } };
function ch(id, name, fav) { return { id, name, icon: '/l/' + id + '.png', is_favorited: fav ? 1 : 0, number: id }; }
server.channels = [ch(10, 'Pro TV', 0), ch(20, 'TVR 1', 0), ch(30, 'Antena 1', 1), ch(40, 'Digi 24', 0), ch(50, 'HBO', 0), ch(60, 'Kanal D', 0)];
server.videos = [{ id: 500, name: 'Dune', year: 2021, is_favorited: 0 }, { id: 600, name: 'Alien', year: 1979, is_favorited: 1 }];

eval(fs.readFileSync(require('path').join(__dirname, '..', 'patch', 'favs.js'), 'utf8'));
const S = () => DfxFavs._store(), Pr = DfxFavs._profiles;
function load() { let out; App.data.request('/tvmiddleware/api/v2/channel/list/', {}, d => out = d); return out; }
function favs(L) { return L.channels.filter(c => c.is_favorited && c.id < 1900000000).map(c => c.id).sort((a, b) => a - b).join(','); }
function prov() { return server.channels.filter(c => c.is_favorited).map(c => c.id).sort((a, b) => a - b).join(','); }
let ok = 0, bad = 0; function check(name, cond, extra) { if (cond) { ok++; console.log('PASS', name); } else { bad++; console.log('FAIL', name, extra !== undefined ? JSON.stringify(extra) : ''); } }

// 1 the old store becomes the main profile
check('v1 store becomes profile "Principal"', S().v === 2 && S().profiles.length === 1 && S().profiles[0].name === 'Principal' && S().profiles[0].ch.length === 2 && S().profiles[0].vod.length === 1, S().profiles);
check('order kept in the main profile', S().profiles[0].order && S().profiles[0].order.mode === 'custom', S().profiles[0].order);

// 2 first sync = union: provider's Antena 1 comes to the TV, the TV's Pro TV + TVR 1 go to the provider
let L = load();
check('first sync: TV gets the provider\'s favourite', favs(L) === '10,20,30', favs(L));
check('first sync: provider gets the TV\'s favourites', prov() === '10,20,30', prov());

// 3 a favourite added on this TV is sent to the provider at once
App.data.request('/tvmiddleware/api/settings/save/', { favorite_channel: 40 }, () => {});
check('added on the TV -> on the provider', prov() === '10,20,30,40', prov());
App.data.request('/tvmiddleware/api/settings/save/', { unfavorite_channel: 40 }, () => {});
check('removed on the TV -> removed on the provider', prov() === '10,20,30', prov());

// 4 changes made on another device / the official app arrive at the next channel list
server.channels.find(c => c.id === 50).is_favorited = 1;   // added elsewhere
server.channels.find(c => c.id === 20).is_favorited = 0;   // removed elsewhere
L = load();
check('added elsewhere -> added here', favs(L).split(',').includes('50'), favs(L));
check('removed elsewhere -> removed here', !favs(L).split(',').includes('20'), favs(L));
check('custom order cleaned of the removed channel', !S().order.custom.includes(20), S().order);

// 5 provider loses everything at once (reset): ours are kept and sent back
server.channels.forEach(c => c.is_favorited = 0);
L = load();
check('provider reset: favourites kept', favs(L) === '10,30,50', favs(L));
check('provider reset: favourites sent back', prov() === '10,30,50', prov());

// 6 a second profile: empty, separate, never sent to the provider
sent = [];
Pr.add('Copii');
check('new profile is active and empty', S().active !== 'p1' && S().ch.length === 0, [S().active, S().ch.length]);
L = load();
check('new profile: no favourites shown', favs(L) === '', favs(L));
App.data.request('/tvmiddleware/api/settings/save/', { favorite_channel: 60 }, () => {});
check('favourite in "Copii" not sent to the provider', prov() === '10,30,50' && !sent.some(x => /60/.test(x[1]) && /save/.test(x[0])), [prov(), sent]);
L = load();
check('"Copii" shows its own favourite', favs(L) === '60', favs(L));

// 7 while "Copii" is active, the main profile still follows the provider
server.channels.find(c => c.id === 40).is_favorited = 1;
L = load();
const main = () => S().profiles.find(p => p.id === 'p1');
check('main profile synced while another is active', main().ch.some(f => f.id === 40) && favs(L) === '60', [main().ch.map(f => f.id), favs(L)]);

// 8 switching back
const kid = S().active;
Pr.switchTo('p1', true);
L = load();
check('back to "Principal": its favourites', favs(L) === '10,30,40,50', favs(L));
check('logos of every profile are kept', /c10/.test(kept), kept);

// 9 rename / delete
Pr.rename(kid, 'Copiii');
check('rename', S().profiles.find(p => p.id === kid).name === 'Copiii');
Pr.del('p1');
check('main profile cannot be deleted', !!main());
Pr.del(kid);
check('other profile deleted', S().profiles.length === 1 && S().active === 'p1', S().profiles.map(p => p.name));

// 10 films: provider's Alien added on the TV (union), Dune sent to the provider
DfxFavs._syncFilms();
check('films first sync: union both ways', S().vod.some(f => f.id === 600) && server.videos.find(v => v.id === 500).is_favorited === 1, [S().vod.map(f => f.id), server.videos]);

// 11 Who's watching? only with 2+ profiles; the window list has names and counts
Pr.add('Mama'); Pr.switchTo('p1', true);
const list = Pr.list();
check('profile list for the window', list.length === 2 && list[0].main && list[0].active && typeof list[1].ch === 'number', list);

// 12 the saved store has no duplicate copy of the active lists
const saved = JSON.parse(store);
check('store: profiles only (no top-level copies)', !('ch' in saved) && !('vod' in saved) && saved.profiles.length === 2, Object.keys(saved));

console.log(`${ok} passed, ${bad} failed`);
if (bad) { console.log(logs.join('\n')); process.exit(1); }
