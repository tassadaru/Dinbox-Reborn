// fix12: when a stream stops, the player asks favs.js for a fresh link (the portal request that gave the link, again).
// Run: node tests/freshlink-sim.js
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
let logs = [], choices = [];
let store = JSON.stringify({ v: 3, imported: { ch: true, vod: true }, sync: { ch: [10, 20, 30], vod: [], t: 1 }, vod: [], order: { mode: 'number', custom: [] },
  ch: [10, 20, 30].map((id, i) => ({ id, pos: i, names: ['Ch ' + id], logos: [{ u: '/l/' + id + '.png', h: '', k: 'c' + id }], added: i + 1, miss: 0 })) });
global.DfxFav = { load: () => store, save: j => { store = j; }, log: s => logs.push(s), thumb() {}, hashOf: () => '', hashUrls() {},
  img: k => 'data:' + k, keep() {}, stats: () => '', choose: (t, items, k) => choices.push({ t, items: JSON.parse(items), k }),
  freshUrl: (tok, u) => answers.push([tok, u]) };
const answers = []; let token = 100, urlFails = false;
const server = [10, 20, 30, 40].map(id => ({ id, name: 'Ch ' + id, icon: '/l/' + id + '.png', number: id, is_favorited: id < 40 ? 1 : 0 }));
let favList = [];
const sentReq = [];
global.App = {
  data: {
    request: (u, p, cb) => {
      sentReq.push([u, p]);
      if (/channel\/list/.test(u)) return cb({ error: 0, channels: JSON.parse(JSON.stringify(server)) });
      if (/channel\/url/.test(u)) return cb(urlFails ? { error: 1 } : { error: 0, url: 'https://cdn.example/live/' + p.cid + '/index.m3u8?token=' + (token++), logo: 'https://cdn.example/l.png' });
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

let ok = 0, bad = 0; function check(n, c, x) { if (c) { ok++; console.log('PASS', n); } else { bad++; console.log('FAIL', n, x !== undefined ? JSON.stringify(x) : ''); } }
// the portal asks for a channel's link and plays it
let playing; App.data.request('/tvmiddleware/api/channel/url/', { cid: 20 }, d => playing = d.url);
check('portal got a link', /token=100/.test(playing), playing);
DfxFavs.freshLink(playing, '1.1');
check('fresh link: the same request again, a new token', answers.length === 1 && answers[0][0] === '1.1' && /\/live\/20\/index\.m3u8\?token=101$/.test(answers[0][1]), answers);
check('the request went to the provider with the same channel', sentReq.filter(r => /channel\/url/.test(r[0])).pop()[1].cid === 20);
DfxFavs.freshLink(answers[0][1], '1.2');
check('a fresh link of a fresh link works too', /token=102$/.test(answers[1][1]), answers[1]);
DfxFavs.freshLink('https://other.example/unknown.m3u8', '1.3');
check('unknown stream: empty answer (the player reopens the same link)', answers[2][0] === '1.3' && answers[2][1] === '', answers[2]);
urlFails = true; DfxFavs.freshLink(playing, '1.4');
check('provider gives no link: empty answer', answers[3][1] === '', answers[3]);
console.log(`${ok} passed, ${bad} failed`);
if (bad) { console.log(logs.join('\n')); process.exit(1); }
