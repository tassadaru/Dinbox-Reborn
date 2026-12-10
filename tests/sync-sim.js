// The TV decides (rule, 10 Dec 2026): after the one-time import, favourites live on the TV and the provider account
// is kept in step with the TV, one way. Also: a store from the profiles builds keeps only "Principal".
// Run: node tests/sync-sim.js
const fs = require('fs');
let clock = Date.parse('2026-12-10T12:00:00Z'); Date.now = () => clock;
global.location = { protocol: 'https:', host: 'portal.example' };
global.window = global;
global.setTimeout = (f, ms) => { if (!(ms >= 1000)) { f(); return 0; } return 1; }; global.clearTimeout = () => {}; global.setInterval = () => 1;
let logs = [], kept = '';
const rec = (id, n) => ({ id, pos: 0, names: [n], logos: [{ u: '/l/' + id + '.png', h: '', k: 'c' + id }], added: 1, miss: 0 });
// a store written by the profiles builds (v2): Principal has 10 + 20 and a film; "Nick" (active) has 60
let store = JSON.stringify({ v: 2, imported: { ch: true, vod: true }, active: 'p9', sync: { ch: [10, 20, 30], vod: [500], t: 1 },
  profiles: [{ id: 'p1', name: 'Principal', ch: [rec(10, 'Pro TV'), rec(20, 'TVR 1')], order: { mode: 'custom', custom: [20, 10] },
               vod: [{ id: 500, title: 'Dune', year: '2021', names: ['Dune'], posters: [{ u: '/p/500.jpg', h: '', k: 'v500' }], obj: { id: 500, name: 'Dune' }, added: 3, miss: 0 }] },
             { id: 'p9', name: 'Nick', ch: [rec(60, 'Kanal D')], vod: [], order: null }] });
global.DfxFav = { load: () => store, save: j => { store = j; }, log: s => logs.push(s), thumb() {}, hashOf: () => '', hashUrls() {},
  img: k => 'data:' + k, keep: k => { kept = k; }, stats: () => '' };
const server = { channels: [10, 20, 30, 40, 50, 60].map(id => ({ id, name: 'Ch ' + id, icon: '/l/' + id + '.png', number: id, is_favorited: id === 30 ? 1 : 0 })),
  videos: [{ id: 500, name: 'Dune', is_favorited: 0 }, { id: 600, name: 'Alien', is_favorited: 1 }] };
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
global.App = { data: { request: (u, p, cb) => { cb && cb(answer(u, p)); }, getAuthKey: () => 'k', getChannelById: () => null,
  refreshNumberOfFavoritedChannels() {}, getProgramCategoryChannelList: () => null } };
eval(fs.readFileSync(require('path').join(__dirname, '..', 'patch', 'favs.js'), 'utf8'));
const S = () => DfxFavs._store();
const load = () => { let out; App.data.request('/tvmiddleware/api/v2/channel/list/', {}, d => out = d); return out; };
const tv = L => L.channels.filter(c => c.is_favorited && c.id < 1900000000).map(c => c.id).sort((a, b) => a - b).join(',');
const prov = () => server.channels.filter(c => c.is_favorited).map(c => c.id).sort((a, b) => a - b).join(',');
let ok = 0, bad = 0; function check(n, c, x) { if (c) { ok++; console.log('PASS', n); } else { bad++; console.log('FAIL', n, x !== undefined ? JSON.stringify(x) : ''); } }

// 1 profiles store -> one list: "Principal" kept (even though "Nick" was active), the rest dropped
check('profiles gone, Principal kept', S().v === 3 && !('profiles' in S()) && S().ch.map(f => f.id).join(',') === '10,20' && S().vod.length === 1, S());
check('Principal order kept', S().order && S().order.custom.join(',') === '20,10', S().order);

// 2 the TV decides: provider had 30 (not on the TV) -> removed there; TV's 10, 20 -> added there; TV unchanged
let L = load();
check('TV list not changed by the provider', tv(L) === '10,20', tv(L));
check('provider brought in line with the TV', prov() === '10,20', prov());

// 3 changes on the TV go to the provider at once
App.data.request('/tvmiddleware/api/settings/save/', { favorite_channel: 40 }, () => {});
check('added on the TV -> added on the provider', prov() === '10,20,40', prov());
App.data.request('/tvmiddleware/api/settings/save/', { unfavorite_channel: 40 }, () => {});
check('removed on the TV -> removed on the provider', prov() === '10,20', prov());

// 4 changes made elsewhere are overwritten, not taken
server.channels.find(c => c.id === 50).is_favorited = 1;   // added elsewhere
server.channels.find(c => c.id === 20).is_favorited = 0;   // removed elsewhere
L = load();
check('added elsewhere: not taken, removed from the provider', tv(L) === '10,20' && prov() === '10,20', [tv(L), prov()]);
check('removed elsewhere: kept on the TV, sent back', S().ch.some(f => f.id === 20));

// 5 provider loses everything: put back
server.channels.forEach(c => c.is_favorited = 0);
L = load();
check('provider reset: put back from the TV', tv(L) === '10,20' && prov() === '10,20', [tv(L), prov()]);

// 6 films: provider's Alien removed there, TV's Dune added there; the TV keeps only Dune
DfxFavs._syncFilms();
check('films: provider matches the TV', server.videos.find(v => v.id === 500).is_favorited === 1 && server.videos.find(v => v.id === 600).is_favorited === 0, server.videos);
check('films: TV unchanged', S().vod.map(f => f.id).join(',') === '500', S().vod.map(f => f.id));

// 7 no profile code left in the page interface
check('no profile functions', !DfxFavs.onProfile && !DfxFavs._profiles);

console.log(`${ok} passed, ${bad} failed`);
if (bad) { console.log(logs.join('\n')); process.exit(1); }
