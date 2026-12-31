/* Dinbox Reborn fix11+ - local favourites (fix12: fresh stream links for the player).
 * Runs inside the provider's portal page. Favourites are kept on the TV (window.DfxFav, see dinboxfix/Favs.java)
 * and never sent to the provider: adding/removing is answered here, and the favourite flags in every channel and
 * film list are replaced with the TV's own. Each favourite keeps its last 3 names and logos/posters so it can be
 * found again if the provider renumbers, renames or re-adds a channel or film. Favourites that can't be found are
 * kept for 90 days, shown greyed out and marked unavailable. */
(function () {
    if (window.DfxFavs) return;
    var J = window.DfxFav;
    if (!J) { try { console.log('DFX favourites: storage interface missing'); } catch (e) { } return; }

    var DAY = 864e5, KEEP_DAYS = 90, HIST = 3, FAKE = 1900000000;
    var VIDEO_LIST = '/tvmiddleware/api/video/list/';

    function log(s) { try { J.log(String(s)); } catch (e) { } }
    function now() { return Date.now(); }

    // ------------------------------------------------------------------ store
    // v3: one favourites list on the TV (the profiles of 2060116-2060120 are gone: only "Principal" is kept).
    // S.sync = what the provider had after our last send (the provider is kept in step with the TV, one way).
    var S;
    function blank() { return { v: 3, imported: { ch: false, vod: false }, ch: [], vod: [] }; }
    try { S = JSON.parse(J.load() || 'null'); } catch (e) { S = null; }
    if (S && S.v === 2 && Array.isArray(S.profiles)) {   // profiles build: keep "Principal" (p1), drop the others
        var main = null;
        S.profiles.forEach(function (p) { if (p.id === 'p1') main = p; });
        main = main || S.profiles[0] || {};
        var dropped = S.profiles.length - 1;
        S.ch = main.ch || []; S.vod = main.vod || []; S.order = main.order || null;
        delete S.profiles; delete S.active; S.v = 3;
        S.migratedFromProfiles = { at: Date.now(), dropped: dropped };
    }
    if (S && S.v === 1) S.v = 3;                        // fix11 before profiles: same shape
    if (!S || S.v !== 3 || !S.ch || !S.vod) S = blank();
    if (!S.imported) S.imported = { ch: false, vod: false };

    var saveTimer = null;
    function save() {
        if (saveTimer) return;
        saveTimer = setTimeout(function () {
            saveTimer = null;
            try { J.save(JSON.stringify(S)); keepImages(); } catch (e) { log('save failed ' + e); }
        }, 300);
    }
    function keepImages() {
        var k = [];
        S.ch.forEach(function (f) { f.logos.forEach(function (l) { k.push(l.k); }); });
        S.vod.forEach(function (f) { f.posters.forEach(function (l) { k.push(l.k); }); });
        J.keep(k.join('\n'));
    }

    // ------------------------------------------------------------------ helpers
    function hs(s) { var h = 5381; s = String(s); for (var i = 0; i < s.length; i++) h = ((h * 33) ^ s.charCodeAt(i)) >>> 0; return h.toString(36); }
    function abs(u) {
        if (!u || typeof u !== 'string' || /^data:/.test(u)) return '';
        if (/^\/\//.test(u)) return location.protocol + u;
        if (/^https?:/i.test(u)) return u;
        return location.protocol + '//' + location.host + (u.charAt(0) === '/' ? '' : '/') + u;
    }
    function norm(n) {
        n = String(n || '').toLowerCase();
        try { n = n.normalize('NFD').replace(/[̀-ͯ]/g, ''); } catch (e) { }
        return n.replace(/[^a-z0-9Ѐ-ӿ]+/g, '');
    }
    function loose(n) { return norm(n).replace(/(fhd|uhd|hd|sd|4k|hevc|backup|bkp)+$/, ''); }
    function pc(x) { x = x - ((x >>> 1) & 0x55555555); x = (x & 0x33333333) + ((x >>> 2) & 0x33333333); return (((x + (x >>> 4)) & 0x0f0f0f0f) * 0x01010101) >>> 24; }
    function ham(a, b) {
        if (!a || !b || a.length !== 16 || b.length !== 16) return 64;
        return pc((parseInt(a.substr(0, 8), 16) ^ parseInt(b.substr(0, 8), 16)) >>> 0) + pc((parseInt(a.substr(8), 16) ^ parseInt(b.substr(8), 16)) >>> 0);
    }
    function first(a, x, max) { // put x at the front of history a, no duplicates, at most max
        var id = function (y) { return y && typeof y === 'object' ? y.u : norm(y); };
        a = a.filter(function (y) { return id(y) !== id(x); });
        a.unshift(x);
        return a.slice(0, max);
    }
    function flagVal(sample, on) { return typeof sample === 'boolean' ? !!on : (on ? 1 : 0); }
    function truthy(v) { return v === true || v === 1 || v === '1' || v === 'true'; }
    function pathOf(u) { return String(u || '').replace(/^https?:\/\/[^\/]+/, '').split('?')[0]; }
    function img(u, kind) { return { u: u, h: J.hashOf(u) || '', k: kind + hs(u) }; }

    // ------------------------------------------------------------------ channels
    var LAST = null;          // last full channel list (raw objects from the provider)
    var fakeMap = {};         // fake id -> favourite record (unavailable channels shown greyed)

    function chanRec(id) { for (var i = 0; i < S.ch.length; i++) if (S.ch[i].id === id) return S.ch[i]; return null; }
    function recByFake(id) { return fakeMap[id] || null; }

    function addChannel(id) {
        if (id >= FAKE) return;
        var r = chanRec(id);
        if (r) { r.miss = 0; save(); return; }
        var c = LAST && LAST.byId[id];
        r = { id: id, pos: c ? c.__i : 0, names: c ? [String(c.name)] : [], logos: [], added: now(), miss: 0 };
        var u = c ? abs(c.icon) : '';
        if (u) { var l = img(u, 'c'); r.logos.push(l); J.thumb(l.k, u, 96, 96); }
        S.ch.push(r);
        save();
        log('channel favourite added ' + id + ' ' + (r.names[0] || ''));
    }
    function removeChannel(id) {
        var r = id >= FAKE ? recByFake(id) : chanRec(id);
        if (!r) return;
        S.ch.splice(S.ch.indexOf(r), 1);
        if (S.order && S.order.custom) S.order.custom = S.order.custom.filter(function (x) { return x !== r.id; });
        save();
        log('channel favourite removed ' + r.id + ' ' + (r.names[0] || ''));
    }

    function hasName(f, name) {
        var n = norm(name);
        for (var i = 0; i < f.names.length; i++) if (norm(f.names[i]) === n) return true;
        return false;
    }
    function logoMatch(f, c, ctx) {
        var u = abs(c.icon);
        if (!u || ctx.byIcon[u].length > 1) return false;           // shared placeholder logo proves nothing
        for (var i = 0; i < f.logos.length; i++) if (f.logos[i].u === u) return true;
        var h = c.__h;
        if (!h || ctx.hashCount[h] > 1) return false;
        for (i = 0; i < f.logos.length; i++) if (f.logos[i].h && ham(f.logos[i].h, h) <= 6) return true;
        return false;
    }

    /** Find every favourite in the provider's channel list; returns the set of favourite ids. */
    var MS = null;   // what the last matching did (for the startup report)
    function matchChannels(chans) {
        MS = { moved: 0, back: 0, renamed: 0, logo: 0, missing: 0, newMissing: 0 };
        var ctx = { byId: {}, byNorm: {}, byLoose: {}, byIcon: {}, hashCount: {} }, t = now(), changed = false, unhashed = [];
        chans.forEach(function (c, i) {
            c.__i = i;
            ctx.byId[+c.id] = c;
            (ctx.byNorm[norm(c.name)] = ctx.byNorm[norm(c.name)] || []).push(c);
            (ctx.byLoose[loose(c.name)] = ctx.byLoose[loose(c.name)] || []).push(c);
            var u = abs(c.icon);
            if (u) {
                (ctx.byIcon[u] = ctx.byIcon[u] || []).push(c);
                c.__h = J.hashOf(u) || '';
                if (c.__h) ctx.hashCount[c.__h] = (ctx.hashCount[c.__h] || 0) + 1; else unhashed.push(u);
            }
        });
        var claimed = {}, rest = [];
        function update(f, c, nameOk, logoOk, force) {
            if (f.id !== +c.id) { log('channel favourite moved ' + f.id + ' -> ' + c.id + ' ' + c.name); f.id = +c.id; changed = true; MS.moved++; }
            if (f.pos !== c.__i) { f.pos = c.__i; changed = true; }
            if (f.miss) { f.miss = 0; changed = true; MS.back++; log('channel favourite back ' + f.id + ' ' + c.name); }
            if (!nameOk && (logoOk || force)) { f.names = first(f.names, String(c.name), HIST); changed = true; MS.renamed++; log('channel renamed ' + f.id + ' -> ' + c.name); }
            var u = abs(c.icon);
            if (u && !logoOk && (nameOk || force) && !(f.logos[0] && f.logos[0].u === u) && ctx.byIcon[u].length === 1) {
                var l = img(u, 'c');
                f.logos = first(f.logos, l, HIST);
                J.thumb(l.k, u, 96, 96);
                changed = true; MS.logo++;
                log('channel logo changed ' + f.id + ' ' + c.name);
            }
            claimed[f.id] = 1;
        }
        // 1. same id, and the name or the logo confirms it
        S.ch.forEach(function (f) {
            var c = ctx.byId[f.id];
            if (c) {
                var n = hasName(f, c.name), l = logoMatch(f, c, ctx);
                if (n || l) { update(f, c, n, l); return; }
            }
            rest.push(f);
        });
        // 2. id gone or reused: search by name, then by logo
        rest.forEach(function (f) {
            var cand = [], seen = {}, viaName = true;
            function add(c) { if (!seen[c.id] && !claimed[+c.id] && !chanRec(+c.id)) { seen[c.id] = 1; cand.push(c); } }
            f.names.forEach(function (n) { (ctx.byNorm[norm(n)] || []).forEach(add); });
            if (!cand.length) f.names.forEach(function (n) { (ctx.byLoose[loose(n)] || []).forEach(add); });
            if (!cand.length) { viaName = false; chans.forEach(function (c) { if (logoMatch(f, c, ctx)) add(c); }); }
            var pick = null;
            if (cand.length === 1) pick = cand[0];
            else if (cand.length > 1) {
                var wl = cand.filter(function (c) { return logoMatch(f, c, ctx); }), pool = wl.length ? wl : cand;
                pool.sort(function (a, b) { return Math.abs(a.__i - f.pos) - Math.abs(b.__i - f.pos); });
                pick = pool[0];
            }
            if (pick) { update(f, pick, viaName, !viaName || logoMatch(f, pick, ctx)); return; }
            var same = ctx.byId[f.id];
            if (same && !claimed[f.id]) { update(f, same, false, false, true); return; }   // nothing else fits: the id decides
            if (!f.miss) { f.miss = t; changed = true; MS.newMissing++; log('channel favourite unavailable ' + f.id + ' ' + (f.names[0] || '')); }
            MS.missing++;
        });
        var before = S.ch.length;
        S.ch = S.ch.filter(function (f) { return !(f.miss && t - f.miss > KEEP_DAYS * DAY); });
        if (S.ch.length !== before) { changed = true; log('dropped ' + (before - S.ch.length) + ' favourites unavailable for 90 days'); }
        if (changed) save();
        // fingerprints help only when something is unmatched; fetch them once (cached by logo address)
        if (S.ch.some(function (f) { return f.miss; }) && unhashed.length && !matchChannels.hashing) {
            matchChannels.hashing = true;
            J.hashUrls(unhashed.join('\n'));
        }
        var ids = {};
        S.ch.forEach(function (f) { if (!f.miss) ids[f.id] = 1; });
        return ids;
    }

    function fakeChannel(tpl, f, flag) {
        var o = {};
        for (var k in tpl) {
            if (!tpl.hasOwnProperty(k) || k.charAt(0) === '_') continue;
            var v = tpl[k];
            if (/url|stream|telemeter|option|hbb|program|drm|ads|archive|record|timeshift/i.test(k)) v = Array.isArray(v) ? [] : (typeof v === 'number' ? (/id$/.test(k) ? -1 : 0) : (typeof v === 'boolean' ? false : ''));
            o[k] = v;
        }
        var id = FAKE + (f.id % 100000000);
        fakeMap[id] = f;
        var l = f.logos[0];
        o.id = typeof tpl.id === 'string' ? String(id) : id;
        o.name = '⊘ ' + (f.names[0] || '') + ' — unavailable';
        o.icon = (l && J.img(l.k, true)) || '';
        o.is_favorited = flag;
        o.show_in_all = typeof tpl.show_in_all === 'string' ? '1' : (typeof tpl.show_in_all === 'boolean' ? true : 1);
        o.is_hidden = typeof tpl.is_hidden === 'boolean' ? false : 0;
        o.is_parent_control = typeof tpl.is_parent_control === 'boolean' ? false : 0;
        o.category_id = -77;
        o.additional_categories = [];
        o.lcn_number = 0;
        o.number = 0;
        o.next_programs = [];
        return o;
    }

    // After any favourite change: update the lists right away, without moving the cursor.
    //  - normal list: redraw the rows only (the cursor stays);
    //  - inside Favorites: rebuild the list (the row goes away) and put the cursor back at the same position.
    var refreshTimer = null;
    function inFavourites(sc) {
        try {
            var c = sc.getSelectedCategory ? sc.getSelectedCategory() : null;
            if (!c) return false;
            return c.kind === 'favorites' || c.id === 'favorites' || /favou?rit|favorite|favorit/i.test(String(c.name || c.title || ''));
        } catch (e) { return false; }
    }
    function refreshLists(why, kind) {
        clearTimeout(refreshTimer);
        refreshTimer = setTimeout(function () {
            var done = [];
            try { App.data.refreshNumberOfFavoritedChannels && App.data.refreshNumberOfFavoritedChannels(); } catch (e) { }
            try { if (kind !== 'film') { syncFavouritesInMemory(); orderFavourites(); } } catch (e) { log('order failed ' + e); }
            try {
                var d = App.display, sc = d.getCurrentScreen ? d.getCurrentScreen() : null, name = d.getCurrentScreenName ? d.getCurrentScreenName() : '';
                if (sc) {
                    var fav = inFavourites(sc);
                    // sibseti tv screen: refreshChannelList(forceCache, forceRequestForAll, forceRequest, saveCursorSelection),
                    // refreshChannelsMenu(saveCursorSelection); older designs ignore the extra arguments
                    if (fav && typeof sc.refreshChannelList === 'function') { sc.refreshChannelList(true, false, false, true); done.push('refreshChannelList(keep cursor)'); }
                    else if (fav && typeof sc.refreshVideoList === 'function') { sc.refreshVideoList(true); done.push('refreshVideoList'); }
                    if (typeof sc.refreshChannelsMenu === 'function') { sc.refreshChannelsMenu(true); done.push('refreshChannelsMenu(keep cursor)'); }
                    else if (typeof sc.redrawChannelsMenu === 'function') { sc.redrawChannelsMenu(true); done.push('redrawChannelsMenu'); }
                    else if (!done.length && typeof sc.refresh === 'function') { sc.refresh(); done.push('refresh'); }
                }
                log('lists refreshed (' + why + ') on ' + name + ': ' + done.join(' '));
            } catch (e) { log('refresh failed ' + e); }
        }, 80);
    }

    // ---- favourites order (channels): 'number' (as in the channel list), 'name', 'date' (newest first), 'custom'
    var ORDER_NAMES = {
        number: 'ca în lista canalelor',
        name: 'după nume (A–Z)',
        date: 'după data adăugării (cele mai noi primele)',
        custom: 'personalizată'
    };
    var ORDER_CYCLE = ['number', 'name', 'date', 'custom'];
    function orderState() {
        if (!S.order || !S.order.mode) S.order = { mode: 'number', custom: [] };
        if (!S.order.custom) S.order.custom = [];
        return S.order;
    }
    function favArray() {
        try { var a = App.data.getProgramCategoryChannelList && App.data.getProgramCategoryChannelList('favorites'); return Array.isArray(a) ? a : null; } catch (e) { return null; }
    }
    function allArray() {
        try { var a = App.data.getProgramCategoryChannelList && App.data.getProgramCategoryChannelList('all'); return Array.isArray(a) ? a : null; } catch (e) { return null; }
    }
    // make the portal's own lists match the TV's favourites (needed when it didn't update them itself)
    function syncFavouritesInMemory() {
        var all = allArray(), fav = favArray();
        if (!all || !fav) return;
        var want = {}; S.ch.forEach(function (f) { if (!f.miss) want[f.id] = 1; });
        var have = {}; fav.forEach(function (c) { have[+c.id] = 1; });
        all.forEach(function (c) {
            var on = !!want[+c.id] || (+c.id >= FAKE && !!recByFake(+c.id));
            if (c.is_favorited !== on) c.is_favorited = on;
            if (on && !have[+c.id]) { fav.push(c); have[+c.id] = 1; }
        });
        for (var i = fav.length - 1; i >= 0; i--) {
            var id = +fav[i].id;
            if (!(want[id] || (id >= FAKE && recByFake(id)))) { fav[i].is_favorited = false; fav.splice(i, 1); }
        }
    }
    function orderFavourites() {
        var fav = favArray();
        if (!fav || fav.length < 2) return;
        var o = orderState(), added = {}, pos = {};
        S.ch.forEach(function (f) { added[f.id] = f.added || 0; });
        o.custom.forEach(function (id, i) { pos[id] = i; });
        var col = null; try { col = new Intl.Collator('ro', { sensitivity: 'base', numeric: true }); } catch (e) { }
        function cmpName(a, b) { return col ? col.compare(String(a.name), String(b.name)) : String(a.name).localeCompare(String(b.name)); }
        fav.sort(function (a, b) {
            var fa = +a.id >= FAKE, fb = +b.id >= FAKE;
            if (fa !== fb) return fa ? 1 : -1;                      // unavailable ones always at the end
            var r = 0;
            if (o.mode === 'name') r = cmpName(a, b);
            else if (o.mode === 'date') r = (added[+b.id] || 0) - (added[+a.id] || 0);
            else if (o.mode === 'custom') {
                var pa = +a.id in pos ? pos[+a.id] : 1e6 + (+a.number || 0), pb = +b.id in pos ? pos[+b.id] : 1e6 + (+b.number || 0);
                r = pa - pb;
            }
            return r || ((+a.number || 0) - (+b.number || 0));
        });
    }
    function setOrderMode(mode) {
        var o = orderState();
        o.mode = mode;
        if (mode === 'custom' && !o.custom.length) { var fav = favArray(); if (fav) o.custom = fav.filter(function (c) { return +c.id < FAKE; }).map(function (c) { return +c.id; }); }
        save();
        popup('Ordinea favoritelor: ' + ORDER_NAMES[mode]);
        log('favourites order: ' + mode);
        refreshLists('order', 'channel');
    }
    // Moving a favourite: by its id (not by the highlight), then the highlight is brought back onto it. Favorites
    // can be a vertical list (Fire TV) or a grid of tiles (Google TV Streamer, Xiaomi): up/down move one item in a
    // list but a whole row in a grid, so every step is checked with getSelectedChannel() and corrected.
    function selId(sc) { try { var c = sc.getSelectedChannel(); return c ? +c.id : null; } catch (e) { return null; } }
    function press(sc, fn) { try { if (typeof sc[fn] === 'function') { sc[fn](); return true; } } catch (e) { } return false; }
    var OPP = { key_up: 'key_down', key_down: 'key_up', key_left: 'key_right', key_right: 'key_left' };
    function follow(sc, id, dir) {
        if (selId(sc) === id) return true;
        var tries = dir < 0 ? ['key_up', 'key_left'] : ['key_down', 'key_right'];
        for (var t = 0; t < tries.length; t++) {
            if (!press(sc, tries[t])) continue;
            if (selId(sc) === id) return true;
            press(sc, OPP[tries[t]]);                                   // wrong way: back
        }
        // grid, end of a row: one row up/down, then along the row
        var v = dir < 0 ? 'key_up' : 'key_down', h = dir < 0 ? 'key_right' : 'key_left';
        if (press(sc, v)) {
            for (var n = 0; n < 12 && selId(sc) !== id; n++) { var before = selId(sc); press(sc, h); if (selId(sc) === before) break; }
            if (selId(sc) === id) return true;
        }
        return false;
    }
    function followFar(sc, id, dir, steps) {                         // to the top / bottom
        var v = dir < 0 ? 'key_up' : 'key_down', h = dir < 0 ? 'key_left' : 'key_right';
        for (var n = 0; n < steps + 2 && selId(sc) !== id; n++) { var b = selId(sc); press(sc, v); if (selId(sc) === b) break; }
        for (var m = 0; m < steps + 2 && selId(sc) !== id; m++) { var b2 = selId(sc); press(sc, h); if (selId(sc) === b2) break; }
        return selId(sc) === id;
    }
    // how: -1 / +1 (one step), 'top', 'bottom'. Returns the channel name and new position, or null.
    function moveFav(sc, id, how, inMoveMode) {
        var fav = favArray();
        if (!fav || id == null) return null;
        var real = fav.filter(function (c) { return +c.id < FAKE; });
        var i = -1; for (var k = 0; k < real.length; k++) if (+real[k].id === +id) { i = k; break; }
        if (i < 0) return null;
        var j = how === 'top' ? 0 : how === 'bottom' ? real.length - 1 : i + how;
        var name = String(real[i].name || '');
        if (j < 0 || j >= real.length || j === i) {
            var edge = (j <= 0 && (how === 'top' || how < 0)) ? 'Este deja primul' : 'Este deja ultimul';
            if (inMoveMode) centerNote(edge + '\n' + MOVE_HINT, 0); else popup(edge);
            return null;
        }
        var t = real.splice(i, 1)[0]; real.splice(j, 0, t);
        var o = orderState(); o.mode = 'custom'; o.custom = real.map(function (c) { return +c.id; });
        save();
        orderFavourites();
        try { sc.refreshChannelsMenu(true); } catch (e) { }
        var ok = Math.abs(j - i) === 1 ? follow(sc, +id, j - i) : followFar(sc, +id, j < i ? -1 : 1, Math.abs(j - i));
        var where = name + ' – poziția ' + (j + 1) + ' din ' + real.length;
        if (inMoveMode) centerNote(where + '\n' + MOVE_HINT, 0); else popup(where);
        log('favourite moved ' + id + ' to ' + (j + 1) + (ok ? '' : ' (highlight not on it)'));
        return where;
    }
    // Fire TV rewind/forward: the highlighted channel, one step
    function moveFavourite(sc, dir) { return moveFav(sc, selId(sc), dir, false); }
    // ------------------------------------------------------------------ TV -> provider (one way)
    // Rule (user, 10 Dec): after the one-time import, the TV decides. Every change on the TV is sent to the
    // provider at once, and whatever differs on the provider (another device, the official app, a reset) is
    // overwritten from the TV at the next channel list / start. The provider never changes the TV's favourites.
    // Only the plain favourite on/off is sent; order, names/logos history and placeholders stay on the TV.
    var URLS = { save: '/tvmiddleware/api/settings/save/', vset: '/tvmiddleware/api/video/settings/set/' }, VFLAG = 1;
    function idSet(a) { var o = {}; (a || []).forEach(function (x) { o[+x] = 1; }); return o; }
    function enforce(kind, prov, local, inScope) {
        var P = idSet(prov), L = idSet(local), add = 0, del = 0;
        Object.keys(L).forEach(function (k) { if (!P[k] && inScope(+k)) { push(kind, +k, true); add++; } });
        Object.keys(P).forEach(function (k) { if (!L[k] && inScope(+k)) { push(kind, +k, false); del++; } });
        if (!S.sync) S.sync = {};
        S.sync[kind] = prov.slice(); S.sync.t = now();
        save();
        log('provider ' + kind + ': ' + (add || del ? add + ' added and ' + del + ' removed there to match the TV' : 'matches the TV'));
        return { sentAdd: add, sentDel: del };
    }
    function syncChannels(prov) {
        if (!S.imported.ch) return null;
        var local = S.ch.filter(function (f) { return !f.miss; }).map(function (f) { return f.id; });
        return enforce('ch', prov, local, function (id) { return !!(LAST && LAST.byId[id]); });
    }
    function syncFilms() {
        if (!S.imported.vod) return;
        var prov = [], page = 1;
        (function next() {
            passThrough(VIDEO_LIST, { favorited_only: 1, limit: 50, page: page, video_type: 'non_package' }, function (d) {
                if (!d || +d.error || !Array.isArray(d.videos)) { log('provider films: list failed, next start'); return; }
                d.videos.forEach(function (v) { prov.push(+v.id); });
                if (page * 50 < (+d.count || 0) && page < 50) { page++; next(); return; }
                var local = S.vod.filter(function (f) { return !f.miss; }).map(function (f) { return f.id; });
                enforce('vod', prov, local, function () { return true; });
            });
        })();
    }
    var pushQ = [], pushing = null;
    function push(kind, id, on) {
        if (id >= FAKE || !S.imported[kind]) return;
        pushQ.push({ kind: kind, id: +id, on: !!on });
        pump();
    }
    function pump() {
        if (pushing || !pushQ.length) return;
        var it = pushing = pushQ.shift(), url, params;
        if (it.kind === 'ch') { url = URLS.save; params = {}; params[it.on ? 'favorite_channel' : 'unfavorite_channel'] = it.id; }
        else { url = URLS.vset; params = { vid: it.id, is_favorited: typeof VFLAG === 'boolean' ? it.on : (typeof VFLAG === 'string' ? (it.on ? '1' : '0') : (it.on ? 1 : 0)) }; }
        var t = setTimeout(function () { if (pushing === it) { pushing = null; pushQ = []; log('sync: no answer from the provider, retry at the next start'); } }, 15000);
        try {
            passThrough(url, params, function (d) {
                clearTimeout(t);
                if (pushing !== it) return;
                pushing = null;
                if (d && !+d.error) {
                    if (!S.sync) S.sync = {};
                    var list = S.sync[it.kind] || (S.sync[it.kind] = []), i = list.indexOf(it.id);
                    if (it.on && i < 0) list.push(it.id);
                    if (!it.on && i >= 0) list.splice(i, 1);
                    save();
                    log('sync: ' + (it.kind === 'ch' ? 'channel ' : 'film ') + it.id + (it.on ? ' added to' : ' removed from') + ' the provider');
                    pump();
                } else { pushQ = []; log('sync: provider refused ' + JSON.stringify(params) + ', retry at the next start'); }
            });
        } catch (e) { clearTimeout(t); pushing = null; pushQ = []; log('sync push error ' + e); }
    }
    function sent(kind, id, on) { push(kind, id, on); }

    function listOf(d, key) { return d && Array.isArray(d[key]) ? d[key] : null; }

    // Startup step 2: what changed in the provider's channel list since the last start, and broken entries.
    function checkChannelList(chans) {
        var seen = {}, broken = 0, dup = 0, now_ = {}, rep = { total: chans.length, broken: 0, dup: 0, added: 0, gone: 0, renamed: 0, first: !S.snap };
        chans.forEach(function (c) {
            var id = +c.id, name = String(c.name == null ? '' : c.name).trim();
            if (!id || !name) { broken++; return; }
            if (seen[id]) { dup++; return; }
            seen[id] = 1; now_[id] = name;
        });
        rep.broken = broken; rep.dup = dup;
        if (S.snap && S.snap.list) {
            var old = {}; S.snap.list.forEach(function (x) { old[x[0]] = x[1]; });
            Object.keys(now_).forEach(function (id) { if (!(id in old)) rep.added++; else if (old[id] !== now_[id]) rep.renamed++; });
            Object.keys(old).forEach(function (id) { if (!(id in now_)) rep.gone++; });
        }
        S.snap = { t: now(), list: Object.keys(now_).map(function (id) { return [+id, now_[id]]; }) };
        save();
        return rep;
    }
    var startupDone = false;
    function startupReport(rep) {
        var fav = S.ch.length, miss = S.ch.filter(function (f) { return f.miss; }).length;
        log('startup 2/3: channel list from the provider: ' + rep.total + ' channels' +
            (rep.first ? ' (first check)' : ', ' + rep.added + ' new, ' + rep.gone + ' gone, ' + rep.renamed + ' renamed since the last start') +
            (rep.broken || rep.dup ? ', ' + rep.broken + ' broken entries (no id or name), ' + rep.dup + ' duplicates' : ', nothing broken'));
        log('startup 3/3: favourites refreshed: ' + (fav - miss) + ' found, ' + miss + ' unavailable' +
            (MS ? ' (' + MS.moved + ' moved, ' + MS.renamed + ' renamed, ' + MS.logo + ' new logos, ' + MS.back + ' back, ' + MS.newMissing + ' newly unavailable)' : ''));
        // (the provider is brought in line with the TV silently; see enforce())
        if (!MS) return;
        var parts = [];
        if (MS.moved + MS.renamed) parts.push((MS.moved + MS.renamed) + (MS.moved + MS.renamed === 1 ? ' favorit urmărit (mutat/redenumit)' : ' favorite urmărite (mutate/redenumite)'));
        if (MS.back) parts.push(MS.back + (MS.back === 1 ? ' favorit revenit' : ' favorite revenite'));
        if (MS.newMissing) parts.push(MS.newMissing + (MS.newMissing === 1 ? ' favorit indisponibil' : ' favorite indisponibile'));
        if (parts.length) popup('Lista de canale s-a schimbat: ' + parts.join(', ') + '.', 6000);
    }

    function onChannelList(d) {
        var chans = listOf(d, 'channels');
        if (!chans || !chans.length || +d.error) return;
        var rep = startupDone ? null : checkChannelList(chans);
        var sample = chans[0].is_favorited;
        if (!S.imported.ch) {                     // one-time import of the provider's favourites
            LAST = { byId: {} };
            chans.forEach(function (c, i) { c.__i = i; LAST.byId[+c.id] = c; });
            chans.forEach(function (c) { if (truthy(c.is_favorited)) addChannel(+c.id); });
            S.imported.ch = true;
            save();
            log('imported ' + S.ch.length + ' channel favourites from the provider; local from now on');
        }
        var prov = [];                            // the provider's own favourites, before the flags are replaced
        chans.forEach(function (c) { if (truthy(c.is_favorited)) prov.push(+c.id); });
        LAST = { byId: {}, chans: chans };
        chans.forEach(function (c, i) { c.__i = i; LAST.byId[+c.id] = c; });
        matchChannels(chans);
        var sync = syncChannels(prov);
        if (rep) rep.sync = sync;
        var ids = {}; S.ch.forEach(function (f) { if (!f.miss) ids[f.id] = 1; });
        chans.forEach(function (c) { c.is_favorited = flagVal(sample, ids[+c.id]); });
        fakeMap = {};
        S.ch.forEach(function (f) { if (f.miss) chans.push(fakeChannel(chans[0], f, flagVal(sample, true))); });
        chans.forEach(function (c) { delete c.__i; delete c.__h; });
        log('channel list: ' + Object.keys(ids).length + ' favourites, ' + S.ch.filter(function (f) { return f.miss; }).length + ' unavailable; ' + J.stats());
        if (rep) { startupDone = true; startupReport(rep); setTimeout(syncFilms, 3000); }   // the hook then syncs and orders the favourites (step 3)
    }

    function localChannelIds() { return S.ch.filter(function (f) { return !f.miss; }).map(function (f) { return f.id; }); }

    // ------------------------------------------------------------------ films
    var VC = {};              // film id -> last seen list item (this session)
    var vlTop = null;         // shape of the last real film list answer

    function vodRec(id) { for (var i = 0; i < S.vod.length; i++) if (S.vod[i].id === id) return S.vod[i]; return null; }
    function slim(v) {
        var o = {};
        for (var k in v) {
            if (!v.hasOwnProperty(k)) continue;
            var x = v[k];
            if (k === 'actions' || k === 'url' || /^__/.test(k)) continue;
            if (typeof x === 'string' && x.length > 400) x = x.substr(0, 400);
            if (x && typeof x === 'object' && JSON.stringify(x).length > 600) continue;
            o[k] = x;
        }
        return o;
    }
    function posterOf(v) { return abs(v && (v.thumbnail_small || v.thumbnail_big || v.poster || v.thumbnail)); }

    function addFilm(id) {
        if (id >= FAKE) return;
        var r = vodRec(id), v = VC[id];
        if (r) { r.miss = 0; save(); return; }
        r = { id: id, title: v ? String(v.name || '') : '', year: v ? String(v.year || '') : '', names: v ? [String(v.name || '')] : [], posters: [], obj: v ? slim(v) : { id: id }, added: now(), miss: 0 };
        var u = posterOf(v);
        if (u) { var l = img(u, 'v'); r.posters.push(l); J.thumb(l.k, u, 80, 120); }
        S.vod.push(r);
        save();
        log('film favourite added ' + id + ' ' + r.title);
    }
    function removeFilm(id) {
        var r = vodRec(id);
        if (!r) return;
        S.vod.splice(S.vod.indexOf(r), 1);
        save();
        log('film favourite removed ' + id + ' ' + r.title);
    }

    /** A film the provider just sent: refresh the record, follow renames/new posters, find missing ones again. */
    function seeFilm(v) {
        var id = +v.id;
        if (!id) return;
        VC[id] = v;
        var r = vodRec(id), u = posterOf(v);
        if (!r) {                                   // a missing favourite that came back under a new id?
            var n = norm(v.name), y = String(v.year || '');
            for (var i = 0; i < S.vod.length; i++) {
                var m = S.vod[i];
                if (!m.miss || vodRec(id)) continue;
                var nameOk = m.names.some(function (x) { return norm(x) === n; }) && (!m.year || !y || m.year === y);
                var h = u ? J.hashOf(u) : '';
                var posterOk = m.posters.some(function (p) { return p.u === u || (h && p.h && ham(p.h, h) <= 6); });
                if (nameOk || (posterOk && m.year === y)) { log('film favourite moved ' + m.id + ' -> ' + id + ' ' + v.name); m.id = id; m.miss = 0; r = m; break; }
            }
            if (!r) return;
        }
        var changed = false;
        if (r.miss) { r.miss = 0; changed = true; }
        if (v.name && norm(v.name) !== norm(r.names[0])) { r.names = first(r.names, String(v.name), HIST); r.title = String(v.name); changed = true; }
        if (v.year && String(v.year) !== r.year) { r.year = String(v.year); changed = true; }
        if (u && !(r.posters[0] && r.posters[0].u === u)) { var l = img(u, 'v'); r.posters = first(r.posters, l, HIST); J.thumb(l.k, u, 80, 120); changed = true; }
        if (v.name) { var so = slim(v); if (JSON.stringify(so) !== JSON.stringify(r.obj)) { r.obj = so; changed = true; } }
        if (changed) save();
    }

    function favouriteFilmsAnswer(params) {
        var limit = +params.limit || 20, page = +params.page || 1, t = now();
        var before = S.vod.length;
        S.vod = S.vod.filter(function (f) { return !(f.miss && t - f.miss > KEEP_DAYS * DAY); });
        if (before !== S.vod.length) save();
        var all = S.vod.slice().sort(function (a, b) { return b.added - a.added; });
        var sample = vlTop && vlTop.sample;
        var items = all.slice((page - 1) * limit, page * limit).map(function (f) {
            var o = JSON.parse(JSON.stringify(f.obj || { id: f.id }));
            o.id = typeof sample === 'string' ? String(f.id) : f.id;
            if (!o.name) o.name = f.title || ('#' + f.id);
            o.is_favorited = (vlTop && typeof vlTop.flag === 'boolean') ? true : 1;
            if (f.miss) {
                var p = f.posters[0], g = p ? J.img(p.k, true) : '';
                o.name = '⊘ ' + (f.title || o.name) + ' — unavailable';
                if (g) { o.thumbnail_small = g; o.thumbnail_big = g; }
            }
            return o;
        });
        var d = {};
        if (vlTop && vlTop.keys) vlTop.keys.forEach(function (k) { d[k] = vlTop.top[k]; });
        d.error = 0;
        d.count = all.length;
        d.videos = items;
        log('film favourites served locally: ' + items.length + ' of ' + all.length);
        return d;
    }

    // a favourite film whose page fails: mark it unavailable and look for it by title
    function filmFailed(id) {
        var r = vodRec(id);
        if (!r) return;
        if (!r.miss) { r.miss = now(); save(); log('film favourite unavailable ' + id + ' ' + r.title); }
        if (r.lastSearch && now() - r.lastSearch < DAY) return;
        r.lastSearch = now();
        save();
        passThrough(VIDEO_LIST, { search: r.title, limit: 20, page: 1, video_type: 'non_package' }, function (d) {
            (listOf(d, 'videos') || []).forEach(seeFilm);
        });
    }

    // ------------------------------------------------------------------ fresh stream links (fix12)
    // Remembers which of the portal's requests answered with each link, so that when a stream stops the player can
    // ask for a fresh link right away (the same request again) instead of waiting for the portal.
    var LINKS = {}, nLinks = 0;
    function linkKey(x) { return String(x).split('#')[0].split('?')[0]; }
    function learnLinks(u, P, d) {
        if (!d || typeof d !== 'object') return;
        var seen = 0;
        (function walk(o, path, depth) {
            if (o == null || depth > 5 || seen > 200) return;
            if (typeof o === 'string') {
                if (/^https?:\/\//i.test(o) && !/\.(png|jpe?g|gif|webp|svg|ico)(\?|$)/i.test(o)) {
                    if (!LINKS[linkKey(o)]) nLinks++;
                    LINKS[linkKey(o)] = { u: u, p: P, path: path.slice() };
                    seen++;
                }
                return;
            }
            if (typeof o !== 'object') return;
            if (Array.isArray(o)) { if (o.length <= 50) o.forEach(function (x, i) { walk(x, path.concat([i]), depth + 1); }); return; }
            for (var k in o) if (o.hasOwnProperty(k)) walk(o[k], path.concat([k]), depth + 1);
        })(d, [], 0);
        if (nLinks > 300) { LINKS = {}; nLinks = 0; }
    }
    function freshLink(old, token) {
        var src = LINKS[linkKey(old)];
        function answer(x) { try { J.freshUrl(token, x || ''); } catch (e) { } }
        if (!src || !R) { log('fresh link: no request known for this stream - the same link is reopened'); answer(''); return; }
        var done = false;
        passThrough(src.u, src.p, function (d) {
            if (done) return; done = true;
            var v = d;
            src.path.forEach(function (k) { v = v == null ? v : v[k]; });
            if (typeof v !== 'string' || !/^https?:/i.test(v)) { log('fresh link: no link in the answer of ' + pathOf(src.u)); answer(''); return; }
            LINKS[linkKey(v)] = src;
            log('fresh link from ' + pathOf(src.u) + (v === old ? ' (the same link)' : ' (new link)'));
            answer(v);
        });
    }

    // ================================================================== fix13
    // ------------------------------------------------------------------ HD <-> SD on live TV
    // An HD channel that stays down is replaced by its SD twin with the portal's own channel change; HD is checked in
    // the background and brought back after three good checks. Any channel change by the user ends it.
    var Q = { on: false, hd: 0, sd: 0, good: 0, fails: 0, backAt: 0, at: 0, next: 0, back: null }, chanReq = null, checkCb = {}, checkNo = 0, qBusy = false;
    function f13(a, b) { try { return J.f13 ? J.f13(a, b || '') : ''; } catch (e) { return ''; } }
    function plain(s) { return String(s || '').trim().replace(/\s+/g, ' ').toUpperCase(); }
    function realChans() { return ((LAST && LAST.chans) || []).filter(function (c) { return +c.id < FAKE; }); }
    function chanById(id) { return realChans().filter(function (c) { return +c.id === +id; })[0] || null; }
    function usable(c) { return !!c && !truthy(c.is_parent_control) && !(('has_subscription' in c) && !truthy(c.has_subscription)); }
    function sdTwin(id) {
        var c = chanById(id), n = c && plain(c.name);
        if (!usable(c) || !/ HD$/.test(n)) return null;
        var root = n.replace(/ HD$/, ''), all = realChans();
        var hds = all.filter(function (x) { return plain(x.name) === n; });
        var sds = all.filter(function (x) { return plain(x.name) === root || plain(x.name) === root + ' SD'; });
        return hds.length === 1 && sds.length === 1 && usable(sds[0]) ? sds[0] : null;
    }
    // fix14: a 4K channel has no SD twin. The one HD channel of the same brand that shows the same programme right now
    // (same title, start and end; descriptions must not differ) can stand in for it.
    // The portal knows the programmes only of the channels it has shown, so they are asked for here (the 4K channel
    // and the HD channels of its brand, one after the other, kept until the programme ends).
    var EPG = {}, epgBusy = false, epgAt = 0;
    function onAir(id) {
        var e = EPG[+id], at = utc();
        return e ? e.l.filter(function (x) { return x && x.name && +x.begin_time <= at && +x.end_time > at; })[0] || null : null;
    }
    function brandHds(id) {
        var c = chanById(id), m = c && usable(c) && /^(.*\S)\s*\b(?:4K|UHD)\b.*$/.exec(plain(c.name));
        return m ? realChans().filter(function (x) { var n = plain(x.name); return +x.id !== +id && usable(x) && n.indexOf(m[1] + ' ') === 0 && / HD$/.test(n); }) : null;
    }
    function epgTick(id) {
        if (epgBusy || !R || now() - epgAt < 2000) return;
        var h = brandHds(id); if (!h || !h.length || h.length > 15) return;
        var ids = [+id].concat(h.map(function (x) { return +x.id; }));
        var want = ids.filter(function (i) { var e = EPG[i]; return !e || now() - e.t > (onAir(i) ? 9e5 : 12e4); })[0];
        if (!want) return;
        epgBusy = true; epgAt = now();
        var done = false, at = Math.round(utc()), end = function (l) { if (done) return; done = true; epgBusy = false; EPG[want] = { t: now(), l: l || [] }; };
        setTimeout(function () { end([]); }, 10000);
        passThrough('/tvmiddleware/api/program/list/', { cid: want, time_from: at - 21600, time_to: at + 21600 }, function (d) { end(d && !+d.error ? listOf(d, 'programs') : []); });
    }
    function utc() { try { return +App.data.getUtcTime() || now() / 1000; } catch (e) { return now() / 1000; } }
    function hdMatch(id) {
        var h = brandHds(id), s = h && onAir(id); if (!s) return null;
        var hits = h.filter(function (x) {
            var o = onAir(x.id), a = o && flat(o.description), b = flat(s.description);
            return !!o && +o.begin_time === +s.begin_time && +o.end_time === +s.end_time && flat(o.name) === flat(s.name) && !(a && b && a !== b);
        });
        return hits.length === 1 ? hits[0] : null;
    }
    function standIn(id) { return sdTwin(id) || hdMatch(id); }
    function liveCid() {
        try { return App.player.getMode() === App.player.MODE_LIVETV && App.player.isActive() ? +App.player.getPlayingItemId() : 0; } catch (e) { return 0; }
    }
    function onPlayer() {
        try { return App.display.getCurrentScreenName() === 'player' && !App.display.getCurrentPopupScreenName(); } catch (e) { return false; }
    }
    function askLink(cid, cb) {
        if (!chanReq || !R) { cb(''); return; }
        var p = {}, done = false; for (var k in chanReq.p) if (chanReq.p.hasOwnProperty(k)) p[k] = chanReq.p[k];
        p.cid = cid; delete p.exclude_service_id;
        var t = setTimeout(function () { if (!done) { done = true; cb(''); } }, 6000);
        passThrough(chanReq.u, p, function (d) {
            if (done) return; done = true; clearTimeout(t);
            cb(d && !+d.error && typeof d.uri === 'string' && /^https?:/i.test(d.uri) ? d.uri : '');
        });
    }
    function checkChannel(cid, cb) {
        askLink(cid, function (u) {
            if (!u) { cb('no link'); return; }
            var t = 'q' + (++checkNo); checkCb[t] = cb;
            setTimeout(function () { if (checkCb[t]) { delete checkCb[t]; cb('no answer'); } }, 15000);
            if (!f13('test', JSON.stringify({ t: t, u: u, k: 'c' + cid }))) { delete checkCb[t]; cb('no check'); }
        });
    }
    // the portal's own channel change; stays in the list the user came from when the channel is in it
    function tune(id, saved) {
        var ps = App.playerScreen, list = saved ? saved.list : ps.getChannelList(), idx = -1;
        for (var i = 0; list && i < list.length; i++) if (list[i] && +list[i].id === +id) { idx = i; break; }
        if (idx < 0) { ps.playChannelWithCategoryReset(id); return; }
        if (saved) { ps.setCategory(saved.cat); ps.setChannelList(list); }
        ps.setChannel(list[idx]); ps.setChannelIndex(idx);
        ps.playChannel(false);
    }
    function hdDown(why) {
        var id = liveCid(), sd = standIn(id), c = chanById(id);
        if (!id || qBusy || !onPlayer()) return;
        if (!sd) { if (hdDown.said !== id) { hdDown.said = id; log('quality: ' + (c ? c.name : id) + ' is down (' + why + '), no channel to stand in'); } return; }
        qBusy = true;
        log('quality: ' + c.name + ' is down (' + why + '), checking ' + sd.name);
        checkChannel(+sd.id, function (r) {
            qBusy = false;
            if (r !== 'ok') { log('quality: ' + sd.name + ' is not playing either (' + r + ') - staying, normal reconnect'); return; }
            if (liveCid() !== id || !onPlayer()) return;
            if (f13('down') === '0') { log('quality: ' + c.name + ' came back meanwhile'); return; }
            var again = Q.backAt && Q.hd === id && now() - Q.backAt < 6e5;
            var ps = App.playerScreen;
            Q = { on: true, hd: id, sd: +sd.id, good: 0, fails: again ? Q.fails + 1 : 0, backAt: 0, at: now(), next: 0, back: { cat: ps.getCategory(), list: ps.getChannelList() } };
            Q.wait = Math.min(6e5, 3e4 * Math.pow(2, Q.fails));
            Q.next = now() + Q.wait;
            log('switch: ' + c.name + ' -> ' + sd.name + ', first HD check in ' + Q.wait / 1000 + ' s');
            tune(+sd.id);
            setTimeout(function () { if (!Q.on) return; centerNote(c.name + ' nu este disponibil.\nAm trecut pe ' + sd.name + ' și revin automat când ' + c.name + ' funcționează.\n\n'
                + c.name + ' is not available.\nSwitched to ' + sd.name + '; ' + c.name + ' comes back by itself when it works.', 7000, true); }, 1200);
        });
    }
    // the player asks for the SD twin's link: it stands in, unseen, while the HD channel is refused
    function twinLink(token) {
        var sd = standIn(liveCid());
        function answer(x) { try { J.freshUrl(token, x || ''); } catch (e) { } }
        if (!sd) answer(''); else askLink(+sd.id, answer);
    }
    // fix14: any ordinary SD channel, to be visited while a refused channel without a stand-in is left alone
    function otherLink(token) {
        var id = liveCid(), sd = null;
        realChans().some(function (c) { var t = +c.id !== id && sdTwin(c.id); if (t && +t.id !== id) sd = t; return !!sd; });
        function answer(x) { try { J.freshUrl(token, x || ''); } catch (e) { } }
        if (!sd) answer(''); else askLink(+sd.id, answer);
    }
    function stoodIn() {
        var c = chanById(liveCid()); if (!c || !onPlayer()) return;
        var h = sdTwin(+c.id) ? null : hdMatch(+c.id);
        if (h) { centerNote(c.name + ' nu r\u0103spunde. Vezi acela\u0219i program de pe ' + h.name + ' p\u00e2n\u0103 revine.\n\n' + c.name + ' does not answer. You are watching the same programme from ' + h.name + ' until it is back.', 6000, true); return; }
        centerNote(c.name + ' nu r\u0103spunde. Vezi varianta SD p\u00e2n\u0103 revine.\n\n' + c.name + ' does not answer. You are watching the SD version until it is back.', 6000, true);
    }
    function endWatch(why) { if (Q.on) { Q.on = false; log('quality: watching for HD ended (' + why + ')'); } }
    function qualityTick() {
        if (!Q.on || now() - Q.at < 10000) return;
        var cid = liveCid();
        if (cid && cid !== Q.sd) { endWatch('another channel'); return; }
        if (!cid) { Q.off = Q.off || now(); if (now() - Q.off > 6e4) endWatch('live TV was left'); return; }
        Q.off = 0;
        if (qBusy || now() < Q.next) return;
        qBusy = true;
        var hd = chanById(Q.hd), sd = chanById(Q.sd), q = Q;
        checkChannel(Q.hd, function (r) {
            qBusy = false;
            if (Q !== q || !Q.on || liveCid() !== Q.sd) return;
            if (r !== 'ok') { if (Q.good || Q.lastR !== r) log('quality: ' + hd.name + ' check: ' + r); Q.lastR = r; Q.good = 0; Q.next = now() + 3e4; return; }
            Q.good++; Q.lastR = r;
            log('quality: ' + hd.name + ' check ' + Q.good + ' of 3: ok');
            if (Q.good < 3) { Q.next = now() + 1e4; return; }
            if (!onPlayer()) { Q.next = now() + 5000; Q.good = 2; return; }      // a menu or a message is open: later
            Q.on = false; Q.backAt = now();
            log('switch: ' + sd.name + ' -> ' + hd.name + ' (HD is back)');
            tune(Q.hd, Q.back);
            setTimeout(function () { centerNote(hd.name + ' a revenit.\n\n' + hd.name + ' is back.', 4000, true); }, 1200);
        });
    }

    // ------------------------------------------------------------------ channels missing from every category
    // Known channels (id + name) that the provider put in no category at all are added to one, on this TV only.
    // The provider's own choice always wins: the gaps are worked out again from its complete lists.
    var GAPS = {}, FILMS = 'Filme și seriale';
    var HOME = { 117: ['DW HD ENG', 'Știri'], 86: ['AMC', FILMS], 185: ['AMC HD', FILMS], 87: ['AXN', FILMS], 95: ['Cinemaraton', FILMS], 96: ['Cinemax', FILMS],
        97: ['Cinemax 2', FILMS], 99: ['Diva', FILMS], 102: ['Film Now', FILMS], 247: ['FILMBOX+comedy', FILMS], 580: ['FILMBOX+love&crime', FILMS],
        104: ['Film Cafe', FILMS], 579: ['Film Cafe HD', FILMS], 110: ['DIZI', FILMS], 112: ['Warner TV', FILMS], 113: ['Viasat Kino', FILMS],
        876: ['Viasat Kino HD', FILMS], 284: ['Pro Cinema', FILMS], 315: ['Prima Comedy', FILMS], 872: ['Food Network HD', 'Lifestyle'], 285: ['Maria TV', 'Religie'] };
    function flat(s) { s = plain(s); try { s = s.normalize('NFD').replace(/[\u0300-\u036f]/g, ''); } catch (e) { } return s; }
    // sports channels stay closer to live (smaller reserve): the provider's sports categories, or the name
    var SPORT = {}, sportCid = null, SPORTY = /SPORT|PRO ARENA|\bDAZN\b|SETANTA|\bUFC\b|\bNBA\b|\bNFL\b|\bNHL\b|FIGHT|FOTBAL|FOOTBALL|MOTOGP|\bGOLF\b|TENNIS/;
    function isSport(id) { var c = chanById(id); return !!SPORT[+id] || !!(c && SPORTY.test(flat(c.name))); }
    function sportTick() {
        var id = liveCid(); if (!id) { sportCid = null; return; }
        epgTick(id);
        var sd = sdTwin(id), h = sd ? null : hdMatch(id), k = id + (isSport(id) ? '+' : '-') + (sd ? 1 : h ? 'h' + h.id : 0) + (onAir(id) ? 'e' : ''); if (k === sportCid) return;
        if (!sd && /\b(4K|UHD)\b/.test(plain((chanById(id) || {}).name))) log('4K: ' + (h ? h.name + ' shows the same programme and can stand in' : (onAir(id) ? 'no HD channel with the same programme' : 'its programme is not known (yet)')));
        sportCid = k; f13('sport', isSport(id) ? '1' : '0'); f13('twin', sd ? '1' : h ? '2' : '0');
    }
    var catReq = null;                                 // the portal's own request for a category's channels
    function scanGaps() {
        var cats; try { cats = App.data.getProgramCategoryList(); } catch (e) { }
        if (!catReq || !LAST || !cats) return false;
        cats = cats.filter(function (c) { return c && !isNaN(parseInt(c.id, 10)) && +c.id > 0; });
        if (!cats.length) return false;
        var seen = {}, i = 0;
        (function next() {
            if (i >= cats.length) {
                var g = {}, names = [];
                realChans().forEach(function (c) {
                    var h = HOME[+c.id];
                    if (!h || seen[+c.id] || !usable(c) || flat(c.name) !== flat(h[0])) return;
                    var to = cats.filter(function (x) { return flat(x.name) === flat(h[1]); });
                    if (to.length !== 1) return;
                    (g[to[0].id] = g[to[0].id] || []).push(+c.id); names.push(c.name);
                });
                GAPS = g;
                for (var k in g) fillGaps(k);
                log('categories: ' + (names.length ? 'in no category, added on this TV: ' + names.join(', ') : 'no known channel is missing'));
                return;
            }
            var c = cats[i++], done = false;
            var t = setTimeout(function () { if (!done) { done = true; log('categories: no answer for ' + c.name + ', nothing changed'); } }, 15000);
            catReq.call(App.data, { category_id: c.id }, function (err) {
                if (done) return; done = true; clearTimeout(t);
                var l = App.data.getProgramCategoryChannelList(c.id);
                if (+err !== 0 || !Array.isArray(l)) { log('categories: incomplete answer for ' + c.name + ' (' + err + '), nothing changed'); return; }   // a gap can't be proven
                l.forEach(function (r) { if (r && !r.__f13) seen[+r.id] = 1; });
                if (/SPORT/.test(flat(c.name))) l.forEach(function (r) { if (r) SPORT[+r.id] = 1; });
                fillGaps(c.id);                    // this list is on screen again: keep what we added before
                setTimeout(next, 1200);
            }, false, true);                      // like the portal: hearts from this TV's favourites
        })();
        return true;
    }
    function fillGaps(cat) {
        var ids = GAPS[cat], l = ids && App.data.getProgramCategoryChannelList(cat), all = ids && App.data.getProgramCategoryChannelList('all');
        if (!Array.isArray(l) || !Array.isArray(all)) return;
        ids.forEach(function (id) {
            if (l.some(function (r) { return r && +r.id === id; })) return;
            var o = all.filter(function (r) { return r && +r.id === id; })[0];
            if (!o) return;
            var r = Object.create(Object.getPrototypeOf(o)); for (var k in o) if (o.hasOwnProperty(k)) r[k] = o[k];
            r.__f13 = 1;
            var at = 0; while (at < l.length && !(+l[at].number > +r.number)) at++;
            l.splice(at, 0, r);
        });
    }
    function hookCategories() {
        var f = App.data.requestProgramCategoryChannelList;
        if (typeof f !== 'function' || f.__f13) return;
        catReq = f;
        App.data.requestProgramCategoryChannelList = function (o, cb) {
            var a = [].slice.call(arguments), id = o && o.category_id;
            if (id && typeof cb === 'function') a[1] = function () { try { fillGaps(id); } catch (e) { log('categories error ' + e); } return cb.apply(this, arguments); };
            return f.apply(this, a);
        };
        App.data.requestProgramCategoryChannelList.__f13 = 1;
    }

    // ------------------------------------------------------------------ "The authorization key has expired" -> Refresh
    var EXPIRED = 'The authorization key has expired and needs to be refreshed.', authAt = 0;
    function authTick() {
        try {
            if (App.display.getCurrentPopupScreenName() !== 'popup') return;
            var ps = App.popupScreen, msg = plain(ps.popupMessageElement && ps.popupMessageElement.textContent);
            if (!msg || (msg !== plain(EXPIRED) && msg !== plain(App.lang.get(EXPIRED)))) return;
            if (now() - authAt < 12e4) { if (!authTick.said) { authTick.said = true; log('authorization: asked again within 2 minutes - left to the user'); } return; }
            authAt = now(); authTick.said = false;
            var box = ps.getSelfObject(), li = [].slice.call(box.querySelectorAll('li')).filter(function (e) { return e.getClientRects().length; });
            var want = [plain('Refresh'), plain(App.lang.get('Refresh'))], at = -1;
            li.forEach(function (e, i) { if (want.indexOf(plain(e.textContent)) >= 0) at = i; });
            if (at >= 0) ps.setListMenuSelectedItem(at);
            log('authorization: the key expired - pressing Refresh' + (at < 0 ? ' (the only button)' : ''));
            ps.key_enter();
        } catch (e) { }
    }

    // ------------------------------------------------------------------ hooks of fix13
    // fix14: the portal resumes a paused channel from its recording at "now - 25 s", but the picture can be up to ~70 s
    // behind live since fix13: that part of the programme was skipped. It is told the moment that is really on screen.
    function fromNow(l, ch, at) {
        l = Array.isArray(l) ? l : [];
        for (var i = 0; i < l.length; i++) if (l[i] && +l[i].begin_time <= at && +l[i].end_time > at) { if (i) log('pause: programme ' + (i + 1) + ' of ' + l.length + ' is the one on air'); return i ? l.slice(i) : l; }
        log('pause: the answer has ' + l.length + ' programmes, none on air now - taking the channel\'s own');
        var p = ch && +ch.program_begin_time > 0 && App.data.createProgramFromChannel ? App.data.createProgramFromChannel(ch) : null;
        if (!p) return l;
        p.has_record = ch.has_record;
        return [p].concat(l.filter(function (x) { return x && +x.begin_time >= +p.end_time; }));
    }
    // From the beginning of the programme that is on now: like Rewind on live TV, but to its start.
    function fromStart(ps) {
        var P = App.player;
        if (P.getMode() === P.MODE_LIVETV) { ps.handlePauseLiveTV(true); if (P.getMode() === P.MODE_LIVETV) return; }
        var cur = Math.floor(P.getCurrentTime());
        log('from the beginning: ' + cur + ' s back');
        if (cur > 5) P.rewind(-(cur - 1), true);
    }
    // The portal opens the whole recording and tells the player once to skip to the right minute; with a long recording
    // that came too early and was lost (picture at the beginning, time bar at the right place). Checked once a second.
    var REC = null;
    function recTick() {
        var P = App.player, m = P.getMode();
        if (!REC || !REC.whole || REC.n >= 6 || (m !== P.MODE_PAUSE_LIVETV && m !== P.MODE_TVARCHIVE)) return;
        if (f13('open') === REC.open) return;              // the recording asked for isn't open yet
        var pos = f13('pos'), want = +P.getCurrentTime();
        if (pos === '') return;
        // Only in the first seconds after it opened, and only while the bar shows the same programme: at the end of a
        // programme the bar starts again at 0 for the next one, and that is right.
        REC.since = REC.since || now();
        var pr = App.playerScreen.getProgram && App.playerScreen.getProgram();
        if (now() - REC.since > 25000 || !pr || +pr.begin_time !== REC.b) { REC = null; return; }
        if (!(want >= 0) || (P.getRewindOffsetTime && P.getRewindOffsetTime()) || (P.getRewindDisplayOffsetTime && P.getRewindDisplayOffsetTime()) || Math.abs(pos / 1000 - want) < 20) { REC.off = 0; return; }
        if (++REC.off < 2) return;
        REC.off = 0; REC.n++; pos = pos / 1000;
        // Right after a skip of ours the time bar can still show the old place: the bar is wrong then, not the picture.
        if (REC.at && now() - REC.at < 20000 && Math.abs(pos - REC.to - (now() - REC.at) / 1000) < 15) {
            log('recording: the picture is right (' + Math.round(pos) + ' s), the time bar showed ' + Math.round(want) + ' s - put right');
            P.setCurrentTime(Math.round(pos)); return;
        }
        if (REC.at) return;                                // one skip for each opening
        REC.at = now(); REC.to = Math.max(0, want);
        log('recording: the picture is at ' + Math.round(pos) + ' s, the time bar at ' + Math.round(want) + ' s - skipping there');
        App.device.rewind(0, REC.to);
    }
    function hookPause() {
        var ps = App.playerScreen, f = ps && ps.handlePauseLiveTV;
        if (typeof f !== 'function' || f.__f13) return;
        ps.handlePauseLiveTV = function () {
            var c = null, was, behind = 0;
            try {
                var at = +f13('at'), std = +App.clientSettings.default_pause_live_tv_shift || 25; c = ps.getChannel();
                was = c && c.pause_live_tv_shift; if (+was < 0) std = -was;
                behind = at > 0 ? Math.round(utc() - at / 1000) : 0;
                if (c && !(+was > 0) && behind > std + 2 && behind < 180) { c.pause_live_tv_shift = -behind; log('pause: the picture is ' + behind + ' s behind live, the recording goes on from there (not ' + std + ' s)'); }
                else { if (c) log('pause: ' + (behind ? 'the picture is ' + behind + ' s behind live' : 'distance from live not known') + ', the portal\'s ' + std + ' s stay'); c = null; }
            } catch (e) { c = null; }
            var D = App.data, real = D.requestProgramListSync, ch = null, back = behind > 0 && behind < 180 ? behind : std; try { ch = ps.getChannel(); } catch (e) { }
            // The portal takes the FIRST programme of the provider's answer as the one on air; it can be the one before
            // (rewind then jumped more than an hour), or the answer is empty ("Backend request error").
            D.requestProgramListSync = function () {
                var l = null; try { l = real.apply(this, arguments); } catch (e) { }
                try { return fromNow(l, ch, utc() - back); } catch (e) { log('pause list ' + e); return l || []; }
            };
            try { return f.apply(this, arguments); } finally { D.requestProgramListSync = real; if (c) c.pause_live_tv_shift = was; }
        };
        ps.handlePauseLiveTV.__f13 = 1;
        // A recording asked for with the programme's id AND a time starts at the programme's beginning (the provider
        // ignores the time), so one press of Rewind went back to the start: the id is left out then.
        ['requestProgramUrl', 'requestProgramUrlSync'].forEach(function (n) {
            var g = App.data[n]; if (typeof g !== 'function') return;
            App.data[n] = function (o) {
                try {
                    if (o && +o.time > 0) {
                        var pid = 'pid' in o, pr = ps.getProgram && ps.getProgram(), in0 = pr ? Math.round(o.time - pr.begin_time) : 0;
                        if (pid && (!pr || in0 > 5)) delete o.pid;
                        // Resume after a pause: the portal opened the recording from the pause point but counts from the
                        // programme's beginning, so Rewind then went wrong. Opened whole, like its own Rewind does.
                        if (!pid && n === 'requestProgramUrlSync' && in0 > 5 && App.clientSettings.server_rewind_mode === false && App.player.getMode() === App.player.MODE_PAUSE_LIVETV) {
                            log('recording: resume ' + in0 + ' s into the programme - opened from its beginning');
                            o.time = +pr.begin_time; App.device.playFromPos = in0; in0 = 0;
                        }
                        REC = { whole: pr && Math.abs(in0) <= 5, n: 0, off: 0, open: f13('open'), b: pr ? +pr.begin_time : 0 };
                        log('recording: asked for ' + Math.round(utc() - o.time) + ' s ago, ' + in0 + ' s into the programme' + (pid ? ', with its id' + ('pid' in o ? '' : ' (left out)') : '') + ('tv_pause' in o ? ', tv_pause ' + o.tv_pause : ''));
                    } else if (o) { REC = null; log('recording: asked for by its id only'); }
                } catch (e) { }
                return g.apply(this, arguments);
            };
        });
    }
    // fix14: every channel keeps its audio track (Java: AudioMemory). Told here: which channel is opened, and who picked a track.
    var userPick = false;
    function hookAudio() {
        var D = App.device, P = App.player, ps = App.playerScreen;
        if (P && typeof P.play === 'function' && !P.play.__f14) {
            var pl = P.play;
            P.play = function () {
                try {
                    var c = ps && ps.getChannel && ps.getChannel(), film = P.getMode() === P.MODE_VIDEO;
                    if (film) f13('cid', 'v'); else if (c && +c.id > 0) f13('cid', String(+c.id));
                } catch (e) { }
                return pl.apply(this, arguments);
            };
            P.play.__f14 = 1;
        }
        if (D && typeof D.setSelectedAudioTrackStream === 'function' && !D.setSelectedAudioTrackStream.__f14) {
            var st = D.setSelectedAudioTrackStream;
            D.setSelectedAudioTrackStream = function (index) {
                try {
                    if (!userPick) {
                        var mine = f13('audioFor');                    // the portal's automatic choice gives way to this channel's track
                        if (mine !== '' && mine !== undefined && +mine !== +index) { log('audio memory: track ' + mine + ' stays (the portal wanted ' + index + ')'); index = +mine; }
                        f13('audio', 'a' + (+index));
                    }
                } catch (e) { }
                return st.call(this, index);
            };
            D.setSelectedAudioTrackStream.__f14 = 1;
        }
        if (ps && typeof ps.setSelectedAudioTrack === 'function' && !ps.setSelectedAudioTrack.__f14) {
            var pick = ps.setSelectedAudioTrack;
            ps.setSelectedAudioTrack = function () {
                userPick = true;
                try { return pick.apply(this, arguments); }
                finally { userPick = false; try { var i = +App.device.getIndexOfSelectedAudioTrack(); if (i >= 0) f13('audio', 'u' + i); } catch (e) { } }
            };
            ps.setSelectedAudioTrack.__f14 = 1;
        }
    }
    function start13() {
        try { hookAudio(); } catch (e) { }
        try { hookCategories(); } catch (e) { log('fix13 categories hook ' + e); }
        try {                                              // a channel change keeps the last picture, leaving doesn't
            var st = App.player.stop;
            if (!st.__f13) { App.player.stop = function (reset) { if (reset === true) f13('keep'); return st.apply(this, arguments); }; App.player.stop.__f13 = 1; }
        } catch (e) { log('fix13 stop hook ' + e); }
        setInterval(function () { try { hookPause(); } catch (e) { } try { hookAudio(); } catch (e) { } try { recTick(); } catch (e) { } try { sportTick(); } catch (e) { } }, 1000);
        setInterval(function () { try { qualityTick(); } catch (e) { log('quality error ' + e); } authTick(); }, 1000);
        var n = 0, iv = setInterval(function () { if (++n > 2 && !Q.on && scanGaps()) clearInterval(iv); }, 15000);
        setInterval(function () { if (!Q.on) scanGaps(); }, 6 * 36e5);
        log('fix13: HD/SD watcher, categories and automatic Refresh are active');
    }

    // ------------------------------------------------------------------ the portal's request function
    var R = null, bypass = 0;
    function passThrough(u, p, cb) { bypass++; try { R.call(App.data, u, p, cb); } finally { bypass--; } }
    function reply(cb, obj) { setTimeout(function () { try { if (cb) cb(obj); } catch (e) { log('callback failed ' + e); } }, 20); }
    function own(p, keys) { for (var k in p) if (p.hasOwnProperty(k) && keys.indexOf(k) < 0) return true; return false; }

    function walkFlags(d, isVideo) {
        // replace favourite flags in any list of channels/films in the answer
        var seen = 0;
        (function walk(o, depth) {
            if (!o || typeof o !== 'object' || depth > 4) return;
            if (Array.isArray(o)) { o.forEach(function (x) { walk(x, depth + 1); }); return; }
            if ('is_favorited' in o && 'id' in o && typeof o.is_favorited !== 'object') {
                var id = +o.id, on = isVideo ? !!(vodRec(id) && !vodRec(id).miss) : (id >= FAKE ? !!recByFake(id) : !!(chanRec(id) && !chanRec(id).miss));
                if (isVideo) seeFilm(o);
                o.is_favorited = flagVal(o.is_favorited, on || (isVideo && !!vodRec(+o.id)));
                seen++;
            }
            for (var k in o) if (o.hasOwnProperty(k) && o[k] && typeof o[k] === 'object') walk(o[k], depth + 1);
        })(d, 0);
        if (!isVideo && d && Array.isArray(d.is_favorited)) {          // accountsettingsinfo: a plain list of ids
            var str = typeof d.is_favorited[0] === 'string';
            d.is_favorited = localChannelIds().map(function (i) { return str ? String(i) : i; });
        }
        return seen;
    }

    function wrap(u, params, cb) {
        var p = pathOf(u), P = params && typeof params === 'object' ? params : null, isVideo = /video/.test(p);
        if (bypass || !P) return null;

        // ---- writes: never sent to the provider
        if (/settings\/save\/?$/.test(p) && ('favorite_channel' in P || 'unfavorite_channel' in P)) {
            URLS.save = u;
            if ('favorite_channel' in P) { addChannel(+P.favorite_channel); sent('ch', +P.favorite_channel, true); }
            if ('unfavorite_channel' in P) { removeChannel(+P.unfavorite_channel); sent('ch', +P.unfavorite_channel, false); }
            if (own(P, ['favorite_channel', 'unfavorite_channel'])) {
                var rest = {}; for (var k in P) if (k !== 'favorite_channel' && k !== 'unfavorite_channel') rest[k] = P[k];
                return { forward: rest };
            }
            reply(cb, { error: 0 });
            refreshLists('channel favourite', 'channel');
            return { done: true };
        }
        if (/video\/settings\/set\/?$/.test(p) && 'is_favorited' in P) {
            URLS.vset = u; VFLAG = P.is_favorited;
            if (truthy(P.is_favorited)) addFilm(+P.vid); else removeFilm(+P.vid);
            sent('vod', +P.vid, truthy(P.is_favorited));
            if (own(P, ['vid', 'is_favorited'])) {
                var r2 = {}; for (var k2 in P) if (k2 !== 'is_favorited') r2[k2] = P[k2];
                refreshLists('film favourite', 'film');
                return { forward: r2 };
            }
            reply(cb, { error: 0 });
            refreshLists('film favourite', 'film');
            return { done: true };
        }
        // ---- the Favorites "edit list" screen saves through account/channels/update: keep the favourite part here
        if (/account\/channels\/update\/?$/.test(p)) {
            var list = null;
            for (var key in P) if (P.hasOwnProperty(key) && Array.isArray(P[key]) && P[key].length && P[key][0] && 'channel_id' in P[key][0]) list = P[key];
            if (list) {
                var n = 0;
                list.forEach(function (it) {
                    if (!('is_favorited' in it)) return;
                    var on = truthy(it.is_favorited) || it.is_favorited === true;
                    if (on) addChannel(+it.channel_id); else removeChannel(+it.channel_id);
                    sent('ch', +it.channel_id, on);
                    delete it.is_favorited; n++;
                });
                log('edit list: ' + n + ' favourite changes kept on the TV; hidden/parental settings forwarded');
                refreshLists('edit list', 'channel');
                return { forward: P };
            }
        }
        // ---- requests about an unavailable (greyed) channel
        if (+P.cid >= FAKE) { reply(cb, { error: 404 }); return { done: true }; }
        // ---- the films Favorites genre, from the TV
        if (isVideo && /video\/list\/?$/.test(p) && truthy(P.favorited_only)) {
            if (S.imported.vod) { reply(cb, favouriteFilmsAnswer(P)); return { done: true }; }
            return null;   // import still pending: let this one through (it is imported on the way back)
        }
        return null;
    }

    function onAnswer(u, params, d) {
        var p = pathOf(u), P = params || {}, isVideo = /video/.test(p);
        if (!d || typeof d !== 'object') return;
        if (isVideo && /video\/list\/?$/.test(p) && Array.isArray(d.videos)) {
            var keys = []; for (var k in d) if (d.hasOwnProperty(k) && k !== 'videos' && k !== 'count' && k !== 'error') keys.push(k);
            vlTop = { keys: keys, top: d, sample: d.videos[0] && d.videos[0].id, flag: d.videos[0] && d.videos[0].is_favorited };
            if (truthy(P.favorited_only) && !S.imported.vod) importFilms(d, P);
        }
        if (/channel\/list\/?$/.test(p) && !P.search) onChannelList(d);
        else walkFlags(d, isVideo);
        if (isVideo && /video\/detail\/?$/.test(p)) {
            if (+d.error) filmFailed(+P.vid || +P.id); else if (d.id) seeFilm(d);
        }
    }

    function importFilms(d, P) {
        (listOf(d, 'videos') || []).forEach(function (v) { VC[+v.id] = v; if (!vodRec(+v.id)) addFilm(+v.id); });
        var count = +d.count || 0, page = +P.page || 1, limit = +P.limit || (d.videos || []).length || 20;
        if (page * limit < count && page < 50) {
            passThrough(VIDEO_LIST, { favorited_only: 1, limit: limit, page: page + 1, video_type: 'non_package' }, function (d2) { if (d2 && !+d2.error) importFilms(d2, { page: page + 1, limit: limit }); });
            return;
        }
        S.imported.vod = true;
        save();
        log('imported ' + S.vod.length + ' film favourites from the provider; local from now on');
    }

    // Dinbox's Java side detects the long press itself and calls the page's onLongKeyEnter(). Make a long OK add or
    // remove a favourite on whatever list is on screen: find the screen's own favourite function (the one that
    // calls the portal's favourite requests) and run it; otherwise fall back to the portal's own handler.
    var FAV_RE = /requestSettingsSave(Un)?[Ff]avoriteChannel|requestVideoSettingsSetFavorite|requestCameraSettingsSetFavorite|is_favorited|[Ff]avou?rite/;
    var favFnCache = {};
    function favFunctionOf(screen, name) {
        if (name in favFnCache) return favFnCache[name];
        var best = null, score = -1, names = [];
        for (var k in screen) {
            if (!/^key_|[Ff]avou?rit/.test(k) || typeof screen[k] !== 'function' || /^key_long_/.test(k)) continue;
            var src = '';
            try { src = Function.prototype.toString.call(screen[k]); } catch (e) { }
            if (!FAV_RE.test(src) && !/[Ff]avou?rit/.test(k)) continue;
            // prefer a function that toggles (calls both add and remove requests), then colour keys, then anything
            var sc = (/Unfavorite|is_favorited\s*\)\s*\{|is_favorited\?|\.is_favorited\)/.test(src) ? 4 : 0) + (/requestSettingsSave|requestVideoSettingsSetFavorite/.test(src) ? 2 : 0) + (k === 'key_blue' ? 1 : 0);
            names.push(k + ':' + sc);
            if (sc > score) { score = sc; best = k; }
        }
        log('long OK: favourite functions on screen ' + name + ': ' + (names.join(' ') || 'none'));
        favFnCache[name] = score >= 2 ? best : null;   // must really call a favourite request
        return favFnCache[name];
    }
    // A small message in the middle of the screen: fades in, stays ~1.5 s, fades out. Doesn't take the focus.
    var noteEl = null, noteT1 = null, noteT2 = null, noteDismissOnKey = false;
    function dismissTip() { if (noteDismissOnKey) { noteDismissOnKey = false; try { hideNote(); } catch (e) { } } }
    try { document.addEventListener('keydown', dismissTip, true); } catch (e) { }
    function centerNote(msg, ms, big) {
        var b = document.body;
        if (!b) return false;
        if (!noteEl) {
            noteEl = document.createElement('div');
            noteEl.setAttribute('aria-live', 'polite');
            noteEl.style.cssText = 'position:fixed;left:50%;top:50%;transform:translate(-50%,-50%);z-index:2147483647;' +
                'max-width:60%;padding:14px 28px;border-radius:12px;background:rgba(20,22,30,0.82);color:#fff;' +
                'font:500 26px/1.3 Roboto,Arial,sans-serif;text-align:center;box-shadow:0 4px 18px rgba(0,0,0,0.35);' +
                'pointer-events:none;opacity:0;transition:opacity 220ms ease;white-space:pre-line;';
            b.appendChild(noteEl);
        }
        // player messages (from the app): larger and darker, readable over any picture; all in the middle of the screen
        noteEl.style.maxWidth = big ? '74%' : '60%';
        noteEl.style.padding = big ? '24px 40px' : '14px 28px';
        noteEl.style.background = big ? 'rgba(8,10,16,0.9)' : 'rgba(20,22,30,0.82)';
        noteEl.style.font = big ? '500 30px/1.4 Roboto,Arial,sans-serif' : '500 26px/1.3 Roboto,Arial,sans-serif';
        if (noteEl.parentNode !== b || b.lastChild !== noteEl) b.appendChild(noteEl);   // stay on top of later layers
        noteEl.textContent = msg;
        noteDismissOnKey = false;
        clearTimeout(noteT1); clearTimeout(noteT2);
        noteEl.style.display = 'block';
        void noteEl.offsetWidth;            // restart the fade if a message is already showing
        noteEl.style.opacity = '1';
        if (ms !== 0) {
            noteT1 = setTimeout(function () { noteEl.style.opacity = '0'; }, ms || 1600);
            noteT2 = setTimeout(function () { noteEl.style.display = 'none'; }, (ms || 1600) + 300);
        }
        return true;
    }
    function hideNote() {
        if (!noteEl) return;
        clearTimeout(noteT1); clearTimeout(noteT2);
        noteEl.style.opacity = '0';
        noteT2 = setTimeout(function () { noteEl.style.display = 'none'; }, 300);
    }
    function popup(msg, ms) {
        try { if (centerNote(String(msg), ms)) return; } catch (e) { log('note failed ' + e); }
        try { if (J.toast) { J.toast(String(msg)); return; } } catch (e) { }
        try { App.popupMessageScreen.setMessageText(msg); App.display.showPopupScreen('popup-message'); } catch (e) { log('popup failed ' + e); }
    }
    function lang(k, d) { try { var v = App.lang.get(k); return v && v !== k ? v : d; } catch (e) { return d; } }
    // the highlighted channel or film on a screen, found through the screen's own getter
    function selectedItem(screen) {
        for (var k in screen) {
            if (typeof screen[k] !== 'function' || !/^get(Selected|Current|Focused|Active)?(Channel|Video|Film|Movie|Item|Content|Element)?$/.test(k) || k === 'get') continue;
            if (/Screen|Name|Id$|Index|Category|Mode|Genre/.test(k)) continue;
            var o = null;
            try { if (screen[k].length === 0) o = screen[k](); } catch (e) { }
            if (o && typeof o === 'object' && 'id' in o && 'is_favorited' in o) return { fn: k, item: o };
        }
        return null;
    }
    function isFilm(o) { return 'thumbnail_small' in o || 'thumbnail_big' in o || 'actions' in o || 'kinopoisk_rating' in o || 'year' in o && !('icon' in o); }
    function toggleItem(sel, where) {
        var o = sel.item, id = +o.id, on = truthy(o.is_favorited) || o.is_favorited === true;
        var nm = o.name || ('#' + id);
        if (isFilm(o)) {
            log('long OK on ' + where + ': film ' + id + ' ' + (on ? 'remove' : 'add') + ' (' + sel.fn + ')');
            App.data.requestVideoSettingsSetFavorite({ vid: id, is_favorited: on ? 0 : 1 }, function (err) {
                if (+err === 0) { o.is_favorited = !on; popup(nm + (on ? ' \u2013 ' + lang('video-unfavorited-msg', 'eliminat din favorite') : ' \u2013 ' + lang('video-favorited-msg', 'adăugat la favorite'))); }
            });
        } else {
            log('long OK on ' + where + ': channel ' + id + ' ' + (on ? 'remove' : 'add') + ' (' + sel.fn + ')');
            var f = on ? App.data.requestSettingsSaveUnfavoriteChannel : App.data.requestSettingsSaveFavoriteChannel;
            f.call(App.data, { cid: id }, function (err) {
                if (+err === 0) {
                    o.is_favorited = !on;
                    popup(lang('label-channel', 'Canal') + ' ' + nm + lang(on ? 'channel-unfavorited-msg' : 'channel-favorited-msg', on ? ' eliminat din favorite' : ' adăugat la favorite'));
                }
            });
        }
    }
    // ---- Favorites options for any remote (hold OK): Remove / Move / Order. Answers come back to onChoice.
    var choiceCb = {}, choiceN = 0;
    function choose(title, items, cb) {
        var key = 'c' + (++choiceN);
        choiceCb[key] = cb;
        try { J.choose(title, JSON.stringify(items), key); } catch (e) { delete choiceCb[key]; log('choose failed ' + e); }
    }
    // Play = what a short OK does on that screen.
    function playSelected(screen) {
        swallowUp = 0;
        var names = ['key_enter', 'key_ok', 'key_center', 'enter'];
        for (var k = 0; k < names.length; k++) {
            if (typeof screen[names[k]] === 'function') { log('play: ' + names[k]); try { screen[names[k]](); } catch (e) { log('play failed ' + e); } return; }
        }
        log('play: OK key event');
        try {
            var t = document.activeElement || document.body || document;
            ['keydown', 'keyup'].forEach(function (type) {
                var e = new KeyboardEvent(type, { key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true });
                try { Object.defineProperty(e, 'keyCode', { get: function () { return 13; } }); Object.defineProperty(e, 'which', { get: function () { return 13; } }); } catch (x) { }
                t.dispatchEvent(e);
            });
        } catch (e) { log('play event failed ' + e); }
    }
    function favouritesMenu(sc, ch, toggle) {
        choose(String(ch.name || ''), ['▶  Redă / Play', '↕  Mută… / Move…', '✕  Elimină din favorite / Remove'], function (i) {
            if (i === 0) playSelected(sc);
            else if (i === 1) moveMenu(sc, ch);
            else if (i === 2) toggle();
        });
    }
    function moveMenu(sc, ch) {
        var o = orderState();
        choose('Mută: ' + String(ch.name || '') + ' / Move', ['▲  Mai sus / Up', '▼  Mai jos / Down', '⤒  Primul / To the top', '⤓  Ultimul / To the bottom',
            '↕  Mutare liberă cu ▲ ▼ / Free move', '⇅  Ordine automată (acum: ' + ORDER_NAMES[o.mode] + ') / Sort'], function (i) {
            if (i === 0 || i === 1) { startMove(sc, ch, true); moveFav(sc, +ch.id, i === 0 ? -1 : +1, true); }   // then keep moving with the arrows
            else if (i === 2) moveFav(sc, +ch.id, 'top');
            else if (i === 3) moveFav(sc, +ch.id, 'bottom');
            else if (i === 4) startMove(sc, ch);
            else if (i === 5) chooseOrder();
        });
    }
    function itemMenu(screen, sel, toggle) {
        var item = sel ? sel.item : null, on = item ? (truthy(item.is_favorited) || item.is_favorited === true) : null;
        var items = ['▶  Redă / Play'];
        items.push(on === true ? '✕  Elimină din favorite / Remove from favourites' : on === false ? '♥  Adaugă la favorite / Add to favourites' : '♥  Adaugă / elimină din favorite / Add or remove');
        var more = playerLines(screen); more.forEach(function (m) { items.push(m.t); });
        choose(item ? String(item.name || item.title || '') : 'Dinbox', items, function (i) {
            if (i === 0) playSelected(screen);
            else if (i === 1) toggle();
            else if (more[i - 2]) { log('menu: ' + more[i - 2].t); more[i - 2].f(); }
        });
    }
    // fix14: full screen, a channel with recordings: from the beginning / back to live (the portal's own functions)
    function playerLines(ps) {
        var r = [];
        try {
            if (App.display.getCurrentScreenName() !== 'player') return r;
            var P = App.player, m = P.getMode(), c = ps.getChannel && ps.getChannel(), live = m === P.MODE_LIVETV, rec = m === P.MODE_PAUSE_LIVETV || m === P.MODE_TVARCHIVE;
            if (!c || typeof ps.handlePauseLiveTV !== 'function') return r;
            var begun = live ? truthy(c.has_record) && +c.program_begin_time > 0 && +c.program_end_time > utc() && utc() - c.program_begin_time > 60 : rec && P.getCurrentTime() > 30;
            if (begun) r.push({ t: '\u23ee  De la \u00eenceput / From the beginning', f: function () { fromStart(ps); } });
            if (rec && typeof ps.key_stop === 'function') r.push({ t: '\u23ed  \u00cenapoi la live / Back to live', f: function () { ps.key_stop(); } });
        } catch (e) { log('player menu ' + e); }
        return r;
    }
    function chooseOrder() {
        var o = orderState();
        choose('Ordinea favoritelor / Favourites order', ORDER_CYCLE.map(function (m) { return (m === o.mode ? '✓  ' : '     ') + ORDER_NAMES[m]; }), function (i) {
            if (ORDER_CYCLE[i]) setOrderMode(ORDER_CYCLE[i]);
        });
    }
    // Move mode: up/down move the highlighted favourite, OK (or any other key) ends it.
    var moveMode = null, swallowUp = 0;
    var MOVE_HINT = '\u25c0 \u25b2 \u25bc \u25b6 mută \u00b7 OK = gata';
    function startMove(sc, ch, quiet) {
        moveMode = { sc: sc, t: now(), id: +ch.id };
        if (quiet) return;
        centerNote('Mutare: ' + String(ch.name || '') + '\n' + MOVE_HINT, 0);
        log('move mode on for ' + ch.id);
    }
    function endMove(quiet) {
        if (!moveMode) return;
        moveMode = null;
        hideNote();
        if (!quiet) popup('Ordinea a fost salvată.', 1500);
        log('move mode off');
    }
    var EARLIER = { 37: 1, 38: 1, 19: 1, 21: 1 }, LATER = { 39: 1, 40: 1, 20: 1, 22: 1 };
    function moveKeys(e) {
        if (!moveMode) {
            if (swallowUp && e.type === 'keyup' && now() - swallowUp < 800) { e.preventDefault(); e.stopImmediatePropagation(); }
            return;
        }
        var k = e.keyCode, sc = null;
        try { sc = App.display.getCurrentScreen(); } catch (x) { }
        if (!sc || !inFavourites(sc) || now() - moveMode.t > 120000) { endMove(true); return; }
        if (EARLIER[k] || LATER[k] || k === 13 || k === 23) {
            e.preventDefault(); e.stopImmediatePropagation();
            if (e.type !== 'keydown') return;
            moveMode.t = now();
            if (EARLIER[k] || LATER[k]) moveFav(sc, moveMode.id, EARLIER[k] ? -1 : +1, true);
            else { endMove(); swallowUp = now(); }
            return;
        }
        if (e.type === 'keydown') endMove();          // Back or any other key: stop moving, the key works as usual
    }
    try { window.addEventListener('keydown', moveKeys, true); window.addEventListener('keyup', moveKeys, true); } catch (e) { }

    function patchLongKey() {
        var orig = window.onLongKeyEnter;
        if (orig && orig.__dfx) return true;
        var W = function () {
            dismissTip();
            var name = '?';
            try {
                var d = App.display; name = d.getCurrentScreenName ? d.getCurrentScreenName() : '?';
                var pop = d.getCurrentPopupScreen ? d.getCurrentPopupScreen() : null, popOpen = false;
                try { popOpen = !!(pop && pop.getId && Helper.isVisible(pop.getId())); } catch (e) { }
                if (popOpen) { log('long OK on ' + name + ': popup open, ignored'); return; }
                var screen = d.getCurrentScreen ? d.getCurrentScreen() : null;
                if (!screen) { log('long OK: no screen'); return; }
                if (moveMode) { endMove(); return; }
                var fn = favFunctionOf(screen, name);
                var sel = selectedItem(screen);
                var toggle = function () {
                    if (fn) { log('long OK on ' + name + ': ' + fn); screen[fn](); return; }
                    if (sel) toggleItem(sel, name);
                };
                // Rule (user, 9 Dec): hold OK = a menu. Favorites: Play / Move / Remove. Any other list: Play /
                // Add to favourites or Remove from favourites. A short OK always plays (the portal's own OK).
                // (Favorites is checked before the start screen: on some boxes the user ID stays visible in the lists.)
                if (inFavourites(screen) && typeof screen.getSelectedChannel === 'function' && J.choose) {
                    var ch = null; try { ch = screen.getSelectedChannel(); } catch (e) { }
                    if (ch) { favouritesMenu(screen, ch, toggle); return; }
                }
                if ((fn || sel) && J.choose) { itemMenu(screen, sel, toggle); return; }
                if (fn || sel) { toggle(); return; }
                var names = [];
                for (var k in screen) if (typeof screen[k] === 'function' && /select|current|focus|channel|video|item|favou?r|blue|enter/i.test(k)) names.push(k);
                log('long OK on ' + name + ': nothing to favourite here; functions: ' + names.join(' '));
            } catch (e) { log('long OK error ' + e); }
        };
        W.__dfx = 1;
        window.onLongKeyEnter = W;
        return typeof orig === 'function';
    }
    // Version and build number under the user ID on the start screen. The label is put INTO the page's top bar,
    // right below the ID, so it is shown and hidden together with it (no guessing which screen is on display).
    var labelShown = false;   // the start screen is on display (the user ID with the version under it)
    (function versionLabel() {
        var text = '';
        try { text = J.version ? J.version() : ''; } catch (e) { }
        if (!text) return;
        var lbl = null, idEl = null, logged = '';
        function visible(e) {
            return !!e && document.body.contains(e) && e.offsetParent !== null && e.offsetWidth > 0;
        }
        function findId() {
            if (visible(idEl) && /^\d{4,12}$/.test((idEl.textContent || '').trim())) return idEl;
            idEl = null;
            var all = document.body ? document.body.getElementsByTagName('*') : [];
            for (var i = 0; i < all.length; i++) {
                var e = all[i];
                if (e === lbl || e.children.length) continue;
                if (!/^\d{4,12}$/.test((e.textContent || '').trim()) || !visible(e)) continue;
                var r = e.getBoundingClientRect();
                if (r.top >= 0 && r.top < window.innerHeight * 0.15 && r.left < window.innerWidth * 0.5) { idEl = e; break; }
            }
            return idEl;
        }
        function place() {
            try {
                var id = findId();
                labelShown = !!id;
                if (!id) return;
                var parent = id.parentNode;
                if (!lbl) {
                    lbl = document.createElement('div');
                    lbl.className = 'dfx-version';
                    lbl.textContent = text;
                    lbl.style.cssText = 'position:absolute;z-index:5;pointer-events:none;white-space:nowrap;margin:0;padding:0;' +
                        'font:400 17px/1.2 Roboto,Arial,sans-serif;color:rgba(255,255,255,0.55);';
                }
                var extra = '';
                try { extra = J.updateTick ? J.updateTick() : ''; } catch (e) { }
                var want = text + (extra ? '  \u00b7  ' + extra : '');
                if (lbl.textContent !== want) lbl.textContent = want;
                if (lbl.parentNode !== parent) {
                    if (getComputedStyle(parent).position === 'static') parent.style.position = 'relative';
                    parent.appendChild(lbl);
                }
                var left = id.offsetLeft, top = id.offsetTop + id.offsetHeight + 4;
                if (id.offsetParent !== parent && id.offsetParent) {   // offsets relative to the parent
                    var pr = parent.getBoundingClientRect(), ir = id.getBoundingClientRect();
                    left = ir.left - pr.left; top = ir.bottom - pr.top + 4;
                }
                lbl.style.left = Math.round(left) + 'px';
                lbl.style.top = Math.round(top) + 'px';
                var where = (parent.id || parent.className || parent.tagName);
                if (where !== logged) { logged = where; log('version label placed under the user ID (in ' + String(where).slice(0, 60) + ')'); }
            } catch (e) { }
        }
        setInterval(place, 700);
        log('version label: ' + text);
    })();
    var tipsShown = 0;
    function favouritesHint(sc) {
        if (!S.hints || S.hintsV !== 4) { S.hints = 0; S.hintsV = 4; }   // tip text/duration changed: show it again
        if (S.hints >= 3 || tipsShown) return;
        tipsShown = 1; S.hints++; save();
        popup('Favorite: OK = redă \u00b7 OK ținut apăsat = meniu (redă, mută, elimină)\n(telecomanda Fire TV: Meniu \u2630 = ordinea \u00b7 \u23ea \u23e9 = mută)', 10000);
        noteDismissOnKey = true;   // the tip goes away at the first button press
    }
    function patchAppKeys() {
        var orig = window.onAppKeyEvent;
        if (typeof orig !== 'function') return false;
        if (orig.__dfx) return true;
        var W = function (code) {
            dismissTip();
            try {
                var d = App.display, name = d.getCurrentScreenName ? d.getCurrentScreenName() : '';
                var sc = d.getCurrentScreen ? d.getCurrentScreen() : null;
                var pop = d.getCurrentPopupScreen ? d.getCurrentPopupScreen() : null, popOpen = false;
                try { popOpen = !!(pop && pop.getId && Helper.isVisible(pop.getId())); } catch (e) { }
                var inFav = sc && !popOpen && inFavourites(sc) && typeof sc.getSelectedChannel === 'function';
                if (inFav) {
                    code = +code;
                    if (code === 82) { var o = orderState(); setOrderMode(ORDER_CYCLE[(ORDER_CYCLE.indexOf(o.mode) + 1) % ORDER_CYCLE.length]); return; }
                    if (code === 89) { moveFavourite(sc, -1); return; }
                    if (code === 90) { moveFavourite(sc, +1); return; }
                }
            } catch (e) { log('key error ' + e); }
            return orig.apply(this, arguments);
        };
        W.__dfx = 1;
        window.onAppKeyEvent = W;
        log('remote keys hooked (Favorites: menu = order, rewind/forward = move)');
        return true;
    }
    if (!patchAppKeys()) { var ak = 0, ai = setInterval(function () { if (patchAppKeys() || ++ak > 240) clearInterval(ai); }, 500); }
    // a short tip the first few times Favorites is opened
    setInterval(function () {
        try { var sc = App.display.getCurrentScreen(); if (sc && inFavourites(sc)) favouritesHint(sc); else tipsShown = 0; } catch (e) { }
    }, 700);
    // the portal may set its own onLongKeyEnter after this script runs: re-apply for the first 2 minutes
    patchLongKey();
    var kt = 0, ki = setInterval(function () { patchLongKey(); if (++kt > 240) clearInterval(ki); }, 500);

    // ---- startup order: 1. update check (Java, starts when the app opens), 2. channel list, 3. favourites
    var T0 = now(), gateOpen = false, held = [];
    function updateDone() { try { return !J.updateState || J.updateState() !== 'checking'; } catch (e) { return true; } }
    function openGate(why) {
        if (gateOpen) return;
        gateOpen = true;
        if (window.App && App.data) log('startup 1/3: update check ' + why + ' (' + (now() - T0) + ' ms after the page loaded)');
        var h = held; held = [];
        h.forEach(function (a) { try { App.data.request.apply(App.data, a); } catch (e) { log('held channel list failed ' + e); } });
    }
    (function waitUpdate() {
        if (updateDone()) openGate('done');
        else if (now() - T0 > 8000) openGate('still running after 8 s, not waiting longer');
        else setTimeout(waitUpdate, 150);
    })();

    function hook() {
        try {
            if (!window.App || !App.data || typeof App.data.request !== 'function' || App.data.request.__dfxFav) return false;
            R = App.data.request;
            var W = function (u, params, cb) {
                var args = [].slice.call(arguments), w = null;
                // startup order: the first channel list waits until the update check is done (step 1)
                if (!bypass && !gateOpen && /channel\/list\/?$/.test(pathOf(u)) && !(params && params.search)) {
                    held.push(args); log('startup: channel list waits for the update check'); return;
                }
                try { if (!bypass && /channel\/url\/?$/.test(pathOf(u)) && params && +params.cid) { chanReq = { u: u, p: params }; f13('cid', String(+params.cid)); } } catch (e) { }
                try { w = wrap(u, params, cb); } catch (e) { log('request hook error ' + e); }
                if (w && w.done) return;
                if (w && w.forward) args[1] = w.forward;
                if (typeof cb === 'function' && !bypass) {
                    var P = args[1];
                    args[2] = function (d) {
                        try { learnLinks(u, P, d); } catch (e) { }
                        try { onAnswer(u, P, d); } catch (e) { log('answer hook error ' + e); }
                        var res = cb.apply(this, arguments);
                        if (/channel\/list\/?$/.test(pathOf(u))) { try { syncFavouritesInMemory(); orderFavourites(); } catch (e) { } }
                        return res;
                    };
                }
                return R.apply(this, args);
            };
            W.__dfxFav = 1;
            App.data.request = W;
            start13();
            log('favourites active: ' + S.ch.length + ' channels, ' + S.vod.length + ' films stored; ' + J.stats());
            if (!S.imported.vod) setTimeout(startFilmImport, 4000);
            return true;
        } catch (e) { log('hook failed ' + e); return false; }
    }

    function startFilmImport() {
        if (S.imported.vod) return;
        try {
            if (!App.data.getAuthKey || !App.data.getAuthKey()) { setTimeout(startFilmImport, 3000); return; }
            log('importing film favourites from the provider');
            passThrough(VIDEO_LIST, { favorited_only: 1, limit: 50, page: 1, video_type: 'non_package' }, function (d) {
                if (d && !+d.error && Array.isArray(d.videos)) importFilms(d, { page: 1, limit: 50 });
                else log('film import failed, will retry next start');
            });
        } catch (e) { log('film import error ' + e); }
    }

    // ------------------------------------------------------------------ callbacks from DfxFav
    window.DfxFavs = {
        onThumb: function (key, hash) {
            if (!hash) return;
            var ch = false;
            S.ch.forEach(function (f) { f.logos.forEach(function (l) { if (l.k === key && !l.h) { l.h = hash; ch = true; } }); });
            S.vod.forEach(function (f) { f.posters.forEach(function (l) { if (l.k === key && !l.h) { l.h = hash; ch = true; } }); });
            if (ch) save();
        },
        onHashes: function () {
            matchChannels.hashing = false;
            if (!LAST || !LAST.chans) return;
            var real = LAST.chans.filter(function (c) { return +c.id < FAKE; });
            var ids = matchChannels(real);
            try {   // apply to the lists already on screen
                var n = 0;
                Object.keys(ids).forEach(function (id) { var c = App.data.getChannelById(+id); if (c && c.is_favorited !== true) { c.is_favorited = true; n++; } });
                if (n) { App.data.refreshNumberOfFavoritedChannels(); log('found ' + n + ' favourites again by logo'); }
            } catch (e) { }
        },
        // centered message from the Java side (player): ms = how long, 0 = until hidden
        note: function (msg, ms) { try { centerNote(String(msg), +ms, true); } catch (e) { } },
        // fix12: the player asks for a fresh link for a stream that stopped; answer through DfxFav.freshUrl(token, link)
        freshLink: function (old, token) { try { freshLink(String(old), String(token)); } catch (e) { log('fresh link failed ' + e); try { J.freshUrl(String(token), ''); } catch (x) { } } },
        // fix13: an HD channel stays down (Java) / result of a stream check
        otherLink: function (old, token) { try { otherLink(String(token)); } catch (e) { try { J.freshUrl(String(token), ''); } catch (x) { } } },
        twinLink: function (old, token) { try { twinLink(String(token)); } catch (e) { log('twin link failed ' + e); try { J.freshUrl(String(token), ''); } catch (x) { } } },
        stoodIn: function () { try { stoodIn(); } catch (e) { } },
        hdDown: function (why) { try { hdDown(String(why)); } catch (e) { qBusy = false; log('quality error ' + e); } },
        checked: function (t, r) { var cb = checkCb[t]; delete checkCb[t]; try { if (cb) cb(String(r)); } catch (e) { qBusy = false; log('quality error ' + e); } },
        _q: function () { return { Q: Q, twin: sdTwin, match: hdMatch, epg: EPG, lines: playerLines, gaps: GAPS, scan: scanGaps, fill: fillGaps }; },
        hideNote: function () { try { hideNote(); } catch (e) { } },
        // option windows (Java): the chosen line
        onChoice: function (key, i) {
            var cb = choiceCb[key]; delete choiceCb[key];
            swallowUp = now();   // the OK that picked the line must not reach the list
            try { if (cb && +i >= 0) cb(+i); } catch (e) { log('choice failed ' + e); }
        },
        // for tests and diagnostics
        _store: function () { return S; },
        _syncFilms: syncFilms,
        _setLabelShown: function (v) { labelShown = !!v; },
        _match: matchChannels,
        _onChannelList: onChannelList,
        _wrap: wrap,
        _onAnswer: onAnswer
    };

    if (!hook()) { var tries = 0, iv = setInterval(function () { if (hook() || ++tries > 120) clearInterval(iv); }, 250); }
})();
