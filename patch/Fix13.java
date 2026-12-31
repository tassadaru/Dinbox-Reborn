package dinboxfix;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Display;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.datasource.TransferListener;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy;
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;

/**
 * fix13, on top of fix12's player (M3Player / ExoPlay.Reconnect):
 *  1. Silent recovery: when the provider refuses the stream's list (HTTP 402 and others) or the connection drops while
 *     there are still seconds in reserve, a fresh link is fetched behind the playing picture (Link / Src). Only when
 *     the reserve runs out does fix12's frozen picture + message appear.
 *  2. HD <-> SD on live TV: an HD channel that stays down is replaced by its SD twin, watched, and brought back
 *     (decisions in favs.js; the stream checks here).
 *  3. Less black: the last picture stays while the next channel loads (also over Dinbox's own black shutter_view, which
 *     covered fix12's frozen picture); the TV's display mode is set at app start and before a known channel's first
 *     picture instead of 4 s into it.
 */
public final class Fix13 {
    static final String TAG = "DinboxFix";
    static final Handler MAIN = new Handler(Looper.getMainLooper());
    static final int RESERVE_MS = 22000;            // how far behind live a channel starts (the provider keeps 24 s)
    static final int DOWN_MS = 12000, NEVER_MS = 15000, AGAIN_MS = 20000;
    static SharedPreferences prefs;
    static void log(String s) { Log.i(TAG, s); }

    // ================================================================ 1. silent recovery
    static volatile Link link;                      // the channel that plays now

    /** M3Player.open: the source of an HLS channel. */
    public static MediaSource hls(Context c, String url) {
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true).setConnectTimeoutMs(5000).setReadTimeoutMs(6000);
        DefaultHttpDataSource.Factory calm = new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true).setConnectTimeoutMs(8000).setReadTimeoutMs(10000);
        final Link l = new Link(url, new DefaultDataSource.Factory(c, http), new DefaultDataSource.Factory(c, calm));
        link = l;
        startAudio();
        MediaItem item = new MediaItem.Builder().setUri(url).setLiveConfiguration(new MediaItem.LiveConfiguration.Builder()
                .setTargetOffsetMs(RESERVE_MS).setMinPlaybackSpeed(1f).setMaxPlaybackSpeed(1f).build()).build();
        return new HlsMediaSource.Factory(l).setAllowChunklessPreparation(true).setLoadErrorHandlingPolicy(new Patience(l)).createMediaSource(item);
    }

    /** While a channel that has played still has seconds in reserve, keep asking for its list (once a second). */
    static final class Patience extends DefaultLoadErrorHandlingPolicy {
        final Link l;
        Patience(Link l) { this.l = l; }
        @Override public int getMinimumLoadableRetryCount(int type) { return l.played ? (type == C.DATA_TYPE_MANIFEST ? 60 : 8) : super.getMinimumLoadableRetryCount(type); }
        @Override public long getRetryDelayMsFor(LoadErrorHandlingPolicy.LoadErrorInfo e) {
            long d = super.getRetryDelayMsFor(e);
            return d == C.TIME_UNSET || !l.played ? d : Math.min(d, 1000);
        }
    }

    static final class Link implements DataSource.Factory {
        final String master;
        final DataSource.Factory base, calm;               // calm: films, recordings, and what hasn't played yet (a film server may need 8 s to answer)
        volatile boolean played, failing, live;
        volatile long goodAt;                              // its last good list; 0 = none yet
        final ListBridge bridge = new ListBridge();
        final ArrayList<Heard> heard = new ArrayList<Heard>();     // fix14: the sound of the channel's last pieces, to find the same moment in the stand-in
        volatile int listens, looks, slows; volatile boolean visiting; volatile boolean looking; volatile long lookAt, lookEnd, late; volatile String clockOf;     // clockOf: whose clock bridge.exact is; late: its newest piece is so much later than ours (ms)
        private String keepUri; private byte[] keep;
        /** One whole piece, kept: its keys are read first, then the player gets it. */
        byte[] piece(String uri) throws IOException {
            synchronized (this) { if (uri.equals(keepUri)) return keep; }
            int[] c = new int[1]; String[] f = { uri }; byte[] b = Fix13.get(uri, c, f, 40000000);
            if (c[0] != 200) throw new IOException("piece: HTTP " + c[0]);
            synchronized (this) { keepUri = uri; keep = b; }
            return b;
        }
        synchronized void drop() { keepUri = null; keep = null; }
        { bridge.keys = new ListBridge.Keys() { @Override public double[] of(ListBridge.Piece p) {
            try { Seam.Ts t = new Seam.Ts(); byte[] b = piece(p.uri); t.feed(b, 0, b.length); return t.keyTimes(); } catch (Throwable e) { return null; }
        } }; }
        volatile boolean told;
        volatile boolean direct;                           // fix14: the link is the list with the pieces itself (Eurosport 4K); everything below must work for it too
        volatile Grow grow;                                // the recording of a programme that is still on air
        volatile String inner, swapped;                    // the inner list's new address after a recovery
        volatile int code, tries, swaps, lastHttp = 200;
        volatile long since, asked, quiet;                 // quiet: until then the provider is not asked
        volatile String twin; volatile long twinAt, hdAt; volatile int rests; volatile boolean twinTried, wantTwin; volatile long twinNext; volatile int twinTries;      // the SD channel's list while it stands in; when HD is asked again
        // fix14: the list answers, but the channel stands still at the provider (TVR 1 HD, 30 Dec): no error, and the picture stopped when the reserve was empty
        volatile boolean froze; private long newSeq = -1, newAt, thawAt;
        private static long newest(String text) { ArrayList<ListBridge.Piece> ps = new ListBridge().read(text, null); return ps.isEmpty() ? -1 : ps.get(ps.size() - 1).seq; }
        void news(String text) { long z = newest(text); if (z >= 0 && z != newSeq) { newSeq = z; newAt = SystemClock.elapsedRealtime(); } }
        /** This list has at least so many pieces more than the last one we had (or was numbered afresh). */
        boolean moved(String text, int by) { long z = newest(text); return z >= 0 && (z < newSeq || z >= newSeq + by); }
        /** Nothing new for 13 s, and it is getting tight. */
        boolean frozen() {
            long now = SystemClock.elapsedRealtime();
            if (!played || grow != null || twin != null || failing || !twins && !match || newAt == 0 || now - newAt < 13000 || reserveNow() > 16000 || now - thawAt < 5000) return false;
            thawAt = now; return true;
        }
        static String text(String in) { try { int[] c = new int[1]; String[] f = { in }; String t = new String(get(in, c, f, 4000000), "UTF-8"); return c[0] == 200 ? t : ""; } catch (IOException e) { return ""; } }
        Link(String m, DataSource.Factory b, DataSource.Factory k) { master = m; base = b; calm = k; }
        @Override public DataSource createDataSource() { return new Src(base.createDataSource(), calm.createDataSource(), this); }

        void fail(int c, String what) {
            lastHttp = c > 0 ? c : -1;
            if (!failing) { failing = true; since = SystemClock.elapsedRealtime(); tries = 0; code = c;
                log("silent: the stream's list failed (" + (c > 0 ? "HTTP " + c : what) + ") while the picture plays from the reserve - asking for a fresh link"); }
            else if (c > 0) code = c;
        }
        void ok() {
            lastHttp = 200;
            if (!failing) return;
            failing = false; quiet = 0; rests = 0; twinTried = false; wantTwin = false; twinTries = 0;
            log("silent: the list works again after " + (SystemClock.elapsedRealtime() - since) / 1000 + " s, " + tries + " fresh links");
        }
    }

    static final class Src implements DataSource {
        private final DataSource quick, calm;
        private DataSource d;
        final Link l;
        private byte[] buf; private int at; private Uri from;              // a list, read whole and bridged
        private Heard hear;                                                // a piece of the channel itself, listened to while the player reads it
        Src(DataSource q, DataSource c, Link l) { quick = q; calm = c; d = c; this.l = l; }
        @Override public void addTransferListener(TransferListener t) { quick.addTransferListener(t); calm.addTransferListener(t); }
        @Override public int read(byte[] b, int o, int n) throws IOException {
            if (buf == null) {
                int r = d.read(b, o, n);
                if (t0 > 0 && r > 0) slow(r);
                if (hear != null) {
                    if (r > 0) hear.ts.feed(b, o, r);
                    else if (r == C.RESULT_END_OF_INPUT) { synchronized (l.heard) { l.heard.add(hear); if (l.heard.size() > 4) l.heard.remove(0); } hear = null; }
                }
                return r;
            }
            if (n == 0) return 0;
            if (at >= buf.length) return C.RESULT_END_OF_INPUT;
            n = Math.min(n, buf.length - at);
            System.arraycopy(buf, at, b, o, n); at += n;
            return n;
        }
        private long t0, total, got;                                       // the piece being read: since when, how much, how far
        /** fix14: a piece that takes 8 s and isn't nearly there is asked for again (the rest of it, on a new connection). It once took 30 s while the network was fine: the next pieces had left the list by then. */
        private void slow(int r) throws IOException {
            got += r;
            long el = SystemClock.elapsedRealtime() - t0;
            if (el < 8000 || total <= 0 || el * (total - got) / got < 3000 || l.slows > 2) return;
            l.slows++; t0 = 0;
            log("silent: a piece is slow (" + got / 1000 + " of " + total / 1000 + " kB in " + el / 1000 + " s) - the rest on a new connection");
            throw new IOException("slow piece");
        }
        private long pieceOpen(DataSpec s, String u) throws IOException {
            if (l.live) l.bridge.asked(u);
            if (s.position == 0) l.slows = 0;
            long n;
            try { n = d.open(s); }
            catch (HttpDataSource.InvalidResponseCodeException e) {
                if (!l.live || e.responseCode != 404 && e.responseCode != 410 || !l.bridge.gone(u)) throw e;
                log("silent: a piece had left the provider's list before it could be loaded - playing on after it");
                try { d.close(); } catch (IOException x) { }
                from = Uri.parse(u); buf = new byte[0]; at = 0;
                return 0;
            }
            t0 = l.live && l.played ? SystemClock.elapsedRealtime() : 0; total = n; got = 0;
            return n;
        }
        private String body() throws IOException {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = d.read(b, 0, b.length)) != C.RESULT_END_OF_INPUT && o.size() < 4000000; ) o.write(b, 0, n);
            try { d.close(); } catch (IOException e) { }
            return o.toString("UTF-8");
        }
        /** One line in the log about a recording's list (numbers only). */
        private static void shape(Link l, String text, String base) {
            if (l.told || !text.contains("#EXTINF")) return;
            l.told = true;
            java.util.ArrayList<ListBridge.Piece> ps = new ListBridge().read(text, base);
            if (ps.isEmpty() || (ps.size() < 10 && !text.contains("#EXT-X-ENDLIST"))) return;
            double t = 0; for (ListBridge.Piece p : ps) t += p.dur;
            ListBridge.Piece z = ps.get(ps.size() - 1);
            log("recording: list of " + ps.size() + " pieces, " + Math.round(t) + " s, " + (text.contains("#EXT-X-ENDLIST") ? "finished" : "open") + (z.pdt > 0 ? ", its end is " + (System.currentTimeMillis() - z.pdt - Math.round(z.dur * 1000)) / 1000 + " s ago" : ", no times"));
        }
        private long bridged(boolean sd) throws IOException {
            from = d.getUri();
            int k = l.bridge.bridges;
            String text = body();
            if (!sd) shape(l, text, from == null ? null : from.toString());
            if (!sd && (l.grow != null || Grow.fits(text, from == null ? null : from.toString(), System.currentTimeMillis()))) return growing(text);
            l.live = !text.contains("#EXT-X-ENDLIST");
            if (sd && l.bridge.exact == null && l.listens < 2 && "hd".equals(l.bridge.source())) { l.listens++; listen(l, text, from == null ? null : from.toString()); }
            l.bridge.reserve = reserveNow();
            l.bridge.at = System.currentTimeMillis();
            buf = l.bridge.apply(text, from == null ? null : from.toString(), sd ? "sd" : "hd").getBytes("UTF-8"); at = 0;
            if (l.bridge.bridges != k) log("silent: seam to " + (sd ? "the SD channel" : "the channel's own list") + ", " + (l.bridge.lost < 0 ? -l.bridge.lost + " s of programme twice" : l.bridge.lost + " s of programme left out"));
            if (!sd) { l.news(text); listOk(l); }
            return buf.length;
        }
        /** fix14: the recording of a programme that is still on air stays open and grows. */
        private long growing(String text) throws IOException {
            Grow g = l.grow;
            if (g == null) { l.grow = g = new Grow(); log("recording: its programme is still on air - playing on as it grows"); }
            l.live = true;
            long now = System.currentTimeMillis();
            if (!g.done) g.add(text, from == null ? null : from.toString());
            if (g.stale(now)) {
                String in = innerOf(askFresh(l.master), false);
                if (l != link) throw new IOException("another channel");
                boolean news = false;
                if (in != null) try {
                    int[] c = new int[1]; String[] f = { in };
                    String t = new String(get(in, c, f, 4000000), "UTF-8");
                    if (c[0] == 200 && t.startsWith("#EXTM3U") && g.add(t, f[0])) { news = true; l.swapped = in; l.swaps++; }
                } catch (IOException e) { }
                if (!news) { g.finish(); log("recording: complete, " + g.added + " pieces came while it played"); }
            }
            buf = g.list().getBytes("UTF-8"); at = 0;
            l.goodAt = SystemClock.elapsedRealtime();
            return buf.length;
        }
        @Override public Uri getUri() { return buf != null ? from : d.getUri(); }
        @Override public Map<String, List<String>> getResponseHeaders() { return d.getResponseHeaders(); }
        @Override public void close() throws IOException { buf = null; hear = null; t0 = 0; d.close(); }
        /** The first piece after a change of source, from the moment where the last one ended. */
        private long cut(DataSpec s, String u) throws IOException {
            int i = u.indexOf(ListBridge.CUT); String uri = u.substring(0, i); double t = Double.parseDouble(u.substring(i + ListBridge.CUT.length()));
            byte[] b = l.piece(uri), z = Seam.cut(b, t);
            log("silent: the first piece starts " + t + " s in" + (z == null ? " - could not be cut, played whole" : ""));
            if (z == null) z = b;
            l.drop(); from = Uri.parse(uri); buf = z; at = (int) Math.min(s.position, z.length);
            return z.length - at;
        }
        static IOException refused(DataSpec s) { return new HttpDataSource.InvalidResponseCodeException(402, "refused", null, new HashMap<String, List<String>>(), s, new byte[0]); }

        @Override public long open(DataSpec s) throws IOException {
            String u = s.uri.toString();
            d = l.live && l.played ? quick : calm;
            if (isList(u) && (l.direct || !key(u).equals(key(l.master)))) l.inner = u;
            if (!isList(u)) {
                if (u.contains(ListBridge.CUT)) return cut(s, u);
                long n = pieceOpen(s, u), t = buf == null && l.live && l.twin == null && s.position == 0 && (twins || match) ? l.bridge.timeOf(u) : 0;
                hear = t > 0 ? new Heard(t) : null;
                return n;
            }
            if (!l.direct && key(u).equals(key(l.master))) {                                 // the first list: as it is
                try {
                    d.open(l.grow != null && l.swapped != null ? s.withUri(Uri.parse(l.swapped)) : s);
                    from = d.getUri();
                    String text = body(), at0 = from == null ? null : from.toString();   // a recording's link can be the list with the pieces itself
                    shape(l, text, at0);
                    if (l.grow != null || Grow.fits(text, at0, System.currentTimeMillis())) return growing(text);
                    if (text.contains("#EXTINF") && !text.contains("#EXT-X-ENDLIST")) {
                        l.direct = true; l.inner = u; l.live = true;
                        log("silent: this channel's link is the list itself");
                        l.bridge.at = System.currentTimeMillis();
                        text = l.bridge.apply(text, at0, "hd");
                        listOk(l);
                    }
                    buf = text.getBytes("UTF-8"); at = 0;
                    return buf.length;
                } catch (HttpDataSource.InvalidResponseCodeException e) { if (e.responseCode == 402) refusedAt = SystemClock.elapsedRealtime(); throw e; }
            }
            if (l.twin != null) return stoodIn(s);
            String use = l.swapped != null ? l.swapped : u;
            long now = SystemClock.elapsedRealtime();
            if (l.failing && l.wantTwin) {                              // the SD channel's link didn't come yet: ask for it again, not for HD
                if (now < l.twinNext) throw refused(s);
                if (twin(now)) return stoodIn(s);
                if (l != link) throw new IOException("another channel");
                if (l.wantTwin) throw refused(s);
            }
            if (l.failing && l.code == 402 && now < l.quiet) throw refused(s);   // asking all the time seems to make a refusal longer
            if (l.failing && l.code == 402 && l.quiet > 0) {            // fix14: rested: ask as after a stand-in, only with a fresh link (the old one belongs to the viewing that has ended)
                l.asked = now; l.tries++;
                String in = innerOf(askFresh(l.master), true);
                if (l != link) throw new IOException("another channel");
                if (in == null) { l.quiet = now + QUIET_MS; visit(l); throw refused(s); }
                l.quiet = now + 2500;
                d.open(s.withUri(Uri.parse(in)));
                l.swapped = in; l.swaps++;
                l.ok();
                log("silent: the channel answers again, after it was left alone");
                return bridged(false);
            }
            try {
                d.open(use.equals(u) ? s : s.withUri(Uri.parse(use)));
                l.ok();
                long n = bridged(false);
                return l.frozen() ? thaw(s, n) : n;
            } catch (IOException e) {
                int c = e instanceof HttpDataSource.InvalidResponseCodeException ? ((HttpDataSource.InvalidResponseCodeException) e).responseCode : 0;
                if (c == 402) refusedAt = SystemClock.elapsedRealtime();
                if (!l.played || l != link) throw e;
                l.fail(c, e.getClass().getSimpleName());
                try { d.close(); } catch (Throwable t) { }
                now = SystemClock.elapsedRealtime();
                if (l.tries > 0 && now - l.asked < 2500) throw e;            // the old address every second, a fresh link every 2.5 s
                l.asked = now;
                l.tries++;
                String inner = innerOf(askFresh(l.master), l.tries == 1);
                if (l != link) throw e;
                if (inner == null) {
                    if (c >= 400 && !l.twinTried) {
                        l.twinTried = true;
                        if (twin(now)) return stoodIn(s);
                        if (l.wantTwin) throw e;
                    }
                    if (c == 402) { l.quiet = now + QUIET_MS; visit(l); }
                    throw e;
                }
                d.open(s.withUri(Uri.parse(inner)));               // still refused: Media3 asks again in a second
                l.swapped = inner;
                l.swaps++;
                l.ok();
                log("silent: playing on with a fresh link" + (key(inner).equals(key(u)) ? "" : " (new address)"));
                return bridged(false);
            }
        }
        /** No stand-in: another channel is watched in the background meanwhile. Whenever another channel really played, the refused one answered at the first question; without that it was refused for 60-90 s. */
        private static void visit(final Link l) {
            if (l.visiting) return;
            l.visiting = true;
            Thread t = new Thread("dfx-visit") { @Override public void run() {
                int n = 0;
                try {
                    String in = innerOf(askPage("otherLink", l.master), false); String last = "";
                    while (in != null && l == link && l.failing && SystemClock.elapsedRealtime() < l.quiet - 2000) {
                        Pl p = list(in); int k = p.pieces.size();
                        if (p.http != 200 || k == 0) break;
                        if (!p.pieces.get(k - 1).equals(last)) { last = p.pieces.get(k - 1); int[] c = new int[1]; String[] f = { last }; get(last, c, f, 8000000); n++; }
                        Thread.sleep(3000);
                    }
                } catch (Throwable e) { }
                log("silent: another channel was visited meanwhile (" + n + " pieces)");
                l.visiting = false;
            } };
            t.setDaemon(true); t.start();
        }
        /** The channel stands still: a fresh link, and if that stands still too, the other channel. n = the list we have, for when nothing helps. */
        private long thaw(DataSpec s, long n) {
            byte[] have = buf; Uri was = from;
            log("silent: the list answers, but nothing new has come for " + (SystemClock.elapsedRealtime() - l.newAt) / 1000 + " s (" + reserveNow() / 1000 + " s left)");
            try {
                String in = innerOf(askFresh(l.master), false);
                if (in != null && l == link && l.moved(Link.text(in), 1)) {
                    d.open(s.withUri(Uri.parse(in))); l.swapped = in; l.swaps++;
                    log("silent: a fresh link goes on");
                    return bridged(false);
                }
                if (l == link && twin(SystemClock.elapsedRealtime())) { l.froze = true; return stoodIn(s); }
                l.wantTwin = false;
            } catch (IOException e) { try { d.close(); } catch (Throwable t) { } l.twin = null; l.froze = false; }
            buf = have; at = 0; from = was;
            return n;
        }
        /** Asks the page for the SD channel's link (up to 6 times, 1.5 s apart, when the channel has one). */
        private boolean twin(long now) {
            String a = askPage("twinLink", l.master), t = innerOf(a, false);
            if (l != link) return false;
            now = SystemClock.elapsedRealtime();
            if (t != null) {
                if (!key(t).equals(l.clockOf)) l.bridge.exact = null;     // measured against another channel
                l.listens = 0;
                l.wantTwin = false; l.twin = t; l.twinAt = now; l.hdAt = now + REST_MS;
                log("silent: playing on with the SD channel, the HD channel is left alone for " + REST_MS / 1000 + " s");
                return true;
            }
            l.wantTwin = (twins || match) && ++l.twinTries < 6;
            l.twinNext = now + 1500;
            log("silent: no SD channel to go on with" + (!twins && !match ? "" : a == null || a.length() == 0 ? " (no link from the page)" : " (its list does not answer)") + (l.wantTwin ? ", asking again" : ""));
            return false;
        }
        /** The SD channel stands in: its pieces go to the player; the HD channel gets a rest and is then asked again. */
        private long stoodIn(DataSpec s) throws IOException {
            long now = SystemClock.elapsedRealtime();
            if (now >= l.hdAt) {
                String hd = innerOf(askFresh(l.master), false);
                if (l != link) throw new IOException("another channel");
                if (hd != null && l.froze && !l.moved(Link.text(hd), 2)) hd = null;                        // it still stands still
                if (hd != null) try {
                    d.open(s.withUri(Uri.parse(hd)));
                    l.swapped = hd; l.swaps++;
                    log("silent: the HD channel answers again after " + (now - l.twinAt) / 1000 + " s with the SD channel");
                    long n = bridged(false);
                    l.twin = null; l.froze = false; l.ok();
                    return n;
                } catch (IOException e) { try { d.close(); } catch (Throwable t) { } }
                l.rests++;
                l.hdAt = now + (l.rests < 4 ? REST_MS : 2 * REST_MS);
                log("silent: the HD channel is still refused, next question in " + (l.hdAt - now) / 1000 + " s");
                if (l.rests == 3) Favs.js("window.DfxFavs&&DfxFavs.stoodIn&&DfxFavs.stoodIn()");      // it takes long: say why the picture is softer
            }
            try { d.open(s.withUri(Uri.parse(l.twin))); return bridged(true); }
            catch (IOException e) {
                log("silent: the SD channel stopped too (" + (e instanceof HttpDataSource.InvalidResponseCodeException ? "HTTP " + ((HttpDataSource.InvalidResponseCodeException) e).responseCode : e.getClass().getSimpleName()) + ")");
                l.twin = null; l.quiet = 0; l.asked = 0; l.tries = 1;
                throw e;
            }
        }
        /** The address of the list with the pieces, when the link answers and has some. */
        static String innerOf(String link, boolean say) {
            if (link == null) return null;
            try {
                Pl m = list(link); String in = link;
                if (m.http == 200 && m.child != null) { in = m.child; m = list(in); }
                if (m.http == 200 && m.pieces.size() > 1) return in;
                if (say) log("silent: the fresh link answers HTTP " + m.http + " too");
            } catch (Throwable t) { }
            return null;
        }
    }
    static final int REST_MS = 35000, QUIET_MS = 38000;       // left alone for 35 s it has always answered at the first question; asked after 30 s it refused twice more (31 Dec: 91 s)

    // ---------------------------------------------------------------- fix14: the same moment in the other channel, by the sound
    static final class Heard { final long pdt; final Seam.Ts ts = new Seam.Ts(); float[] x; Heard(long t) { pdt = t; } }
    /** The newest pieces of the other channel as sound. */
    static final class Other { long start, end; float[] y; long load, decode; }
    static Other other(Link l, String text, String base, long most) throws Exception {
        long t0 = SystemClock.elapsedRealtime(); Other r = new Other();
        ArrayList<ListBridge.Piece> ps = new ListBridge().read(text, base);
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        if (!ps.isEmpty()) { ListBridge.Piece z = ps.get(ps.size() - 1); r.end = z.pdt + Math.round(z.dur * 1000); }
        for (int i = Math.max(0, ps.size() - 5); i < ps.size() && SystemClock.elapsedRealtime() - t0 < most && l == link; i++) {
            ListBridge.Piece p = ps.get(i); int[] c = new int[1]; String[] f = { p.uri };
            byte[] b; try { b = get(p.uri, c, f, 40000000); } catch (IOException e) { b = null; }
            Seam.Ts t = new Seam.Ts(); if (b != null && c[0] == 200) t.feed(b, 0, b.length);
            if (t.adts.size() == 0 || p.pdt <= 0) { if (r.start != 0) break; else continue; }      // the oldest one may be gone already
            if (r.start == 0) r.start = p.pdt + t.lead();
            t.adts.writeTo(all);
        }
        r.load = SystemClock.elapsedRealtime() - t0;
        if (r.start != 0) r.y = pcm(all.toByteArray(), 60);
        r.decode = SystemClock.elapsedRealtime() - t0 - r.load;
        return r;
    }
    static ArrayList<Heard> heard(Link l) { synchronized (l.heard) { return new ArrayList<Heard>(l.heard); } }
    /** One of these pieces in the other channel's sound: the other clock against ours (ms); null = not found. best: the likeness. */
    static Long find(Link l, ArrayList<Heard> mine, Other o, long until, double[] best) throws Exception {
        if (o.y == null) return null;
        int n = mine.size();
        for (int k : new int[] { n - 3, n - 1, n - 4, n - 2 }) {               // from 6 s ahead to 13 s late is found with the first one
            if (k < 0 || l != link || SystemClock.elapsedRealtime() > until) continue;
            Heard h = mine.get(k);
            if (h.x == null) h.x = pcm(h.ts.adts.toByteArray(), 5);
            double[] m = Seam.match(java.util.Arrays.copyOf(h.x, Math.min(h.x.length, 5 * Seam.RATE)), o.y);
            best[0] = Math.max(best[0], m[1]);
            if (Seam.sure(m)) { best[0] = m[1]; return o.start + Math.round(m[0] * 1000) - h.pdt - h.ts.lead(); }
        }
        return null;
    }
    static void known(Link l, long clock, String of, long late, String how) {
        l.bridge.exact = clock; l.clockOf = of; l.late = late;
        log("silent: the stand-in's clock is " + Math.abs(clock) / 1000.0 + (clock < 0 ? " s behind" : " s ahead") + ", its programme " + Math.abs(late) / 1000 + (late < 0 ? " s earlier" : " s later") + ", by the sound (" + how + ")");
    }
    /** At the cut, when it isn't known yet: 3-5 s of work while the reserve plays. */
    static void listen(Link l, String text, String base) {
        long t0 = SystemClock.elapsedRealtime();
        try {
            long left = reserveNow(), most = Math.min(4000, left - 3500);     // downloading; decoding and comparing take about a second more
            if (most < 700) { log("silent: no time to compare the sound (" + left + " ms in reserve)"); return; }
            Other o = other(l, text, base, most); double[] best = { 0 };
            Long k = find(l, heard(l), o, t0 + most + 1500, best); long all = SystemClock.elapsedRealtime() - t0;
            if (k != null) known(l, k, l.twin == null ? null : key(l.twin), l.bridge.lastEnd() - (o.end - k), "likeness " + Math.round(best[0] * 100) + " %, " + o.load + " + " + o.decode + " + " + (all - o.load - o.decode) + " ms, " + reserveNow() / 1000 + " s left");
            else log("silent: the sound was not found in the other channel (likeness " + Math.round(best[0] * 100) + " %, " + all + " ms)");
        } catch (Throwable t) { Log.w(TAG, "compare the sound", t); }
    }
    /** While everything is fine (40 s after the start, then every 45 min): how the stand-in's clock and programme differ, so that a cut finds it known. */
    static void look(final Link l) {
        l.looking = true;
        Thread t = new Thread("dfx-look") { @Override public void run() {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            boolean ok = false; double[] best = { 0 };
            try {
                String in = Src.innerOf(askPage("twinLink", l.master), false);
                if (in != null && l == link) {
                    ArrayList<Heard> a = heard(l); long mine = l.bridge.lastEnd();
                    Other o = newest(l, in); Long k = find(l, a, o, Long.MAX_VALUE, best); int s = 0;
                    if (k == null && l == link) {                              // far ahead: our next pieces are in what we have; far behind: ours are in its next ones
                        Thread.sleep(20000); s = 20;
                        if (l == link && !l.failing) k = find(l, heard(l), o, Long.MAX_VALUE, best);
                        if (k == null && l == link && !l.failing) { mine = l.bridge.lastEnd(); o = newest(l, in); k = find(l, a, o, Long.MAX_VALUE, best); }
                        else if (k != null) mine = 0;
                    }
                    if (k != null && l == link && l.twin == null) { long late = (mine == 0 ? l.lookEnd : mine) - (o.end - k); known(l, k, key(in), late, "likeness " + Math.round(best[0] * 100) + " %" + (s > 0 ? ", second look" : "")); ok = true; }
                }
            } catch (Throwable e) { Log.w(TAG, "look", e); }
            l.looks++; l.lookAt = SystemClock.elapsedRealtime() + (ok || l.looks > 2 ? 2700000L : 180000L);
            if (!ok && l == link) log("silent: the stand-in's sound was not found while the channel plays (likeness " + Math.round(best[0] * 100) + " %)");
            l.looking = false;
        } };
        t.setDaemon(true); t.start();
    }
    private static Other newest(Link l, String in) throws Exception {
        int[] c = new int[1]; String[] f = { in }; l.lookEnd = l.bridge.lastEnd();
        return other(l, new String(get(in, c, f, 4000000), "UTF-8"), f[0], 15000);
    }
    /** The first seconds of AAC (ADTS) as sound, Seam.RATE mono. */
    static float[] pcm(byte[] a, int seconds) throws Exception {
        Seam.Mono out = new Seam.Mono();
        int p = 0; while (p + 7 < a.length && !((a[p] & 255) == 0xff && (a[p + 1] & 0xf6) == 0xf0)) p++;
        if (p + 7 >= a.length) return out.all();
        int[] rates = { 96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000, 11025, 8000, 7350 };
        int obj = (a[p + 2] >> 6 & 3) + 1, ri = a[p + 2] >> 2 & 15, ch = (a[p + 2] & 1) << 2 | a[p + 3] >> 6 & 3, rate = rates[Math.min(ri, 12)];
        android.media.MediaFormat f = android.media.MediaFormat.createAudioFormat("audio/mp4a-latm", rate, Math.max(1, ch));
        f.setByteBuffer("csd-0", java.nio.ByteBuffer.wrap(new byte[] { (byte) (obj << 3 | ri >> 1), (byte) (ri << 7 | ch << 3) }));
        android.media.MediaCodec c = android.media.MediaCodec.createDecoderByType("audio/mp4a-latm");
        try {
            c.configure(f, null, null, 0); c.start();
            android.media.MediaCodec.BufferInfo bi = new android.media.MediaCodec.BufferInfo(); boolean fed = false; long us = 0, t0 = SystemClock.elapsedRealtime();
            while (SystemClock.elapsedRealtime() - t0 < 3000) {
                for (int i; !fed && (i = c.dequeueInputBuffer(0)) >= 0; ) {
                    int len = p + 7 <= a.length ? (a[p + 3] & 3) << 11 | (a[p + 4] & 255) << 3 | (a[p + 5] & 255) >> 5 : 0;
                    boolean good = us < seconds * 1000000L && len > 7 && p + len <= a.length && (a[p] & 255) == 0xff && (a[p + 1] & 0xf0) == 0xf0;
                    if (!good) { c.queueInputBuffer(i, 0, 0, us, android.media.MediaCodec.BUFFER_FLAG_END_OF_STREAM); fed = true; }
                    else { int h = (a[p + 1] & 1) != 0 ? 7 : 9; java.nio.ByteBuffer b = c.getInputBuffer(i); b.clear(); b.put(a, p + h, len - h); c.queueInputBuffer(i, 0, len - h, us, 0); us += 1024000000L / rate; p += len; }
                }
                boolean end = false;
                for (int o, w = 3000; !end && (o = c.dequeueOutputBuffer(bi, w)) != android.media.MediaCodec.INFO_TRY_AGAIN_LATER; w = 0) if (o >= 0) {
                    android.media.MediaFormat g = c.getOutputFormat(); java.nio.ByteBuffer b = c.getOutputBuffer(o); b.position(bi.offset); b.limit(bi.offset + bi.size);
                    out.add(b.order(java.nio.ByteOrder.nativeOrder()).asShortBuffer(), g.getInteger("sample-rate"), g.getInteger("channel-count"));
                    c.releaseOutputBuffer(o, false);
                    if ((bi.flags & android.media.MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) end = true;
                }
                if (end) break;
            }
        } finally { try { c.stop(); } catch (Throwable t) { } c.release(); }
        return out.all();
    }
    private static volatile long resMs, resAt;      // what the player has in reserve, and when that was looked at
    static long reserveNow() { return resAt == 0 ? 0 : resMs - (SystemClock.elapsedRealtime() - resAt); }

    static boolean isList(String u) { return key(u).toLowerCase(Locale.ROOT).endsWith(".m3u8"); }
    static String key(String u) { return u.split("#")[0].split("\\?")[0]; }

    // a fresh link from the page (favs.js freshLink), answered through DfxFav.freshUrl
    private static final HashMap<String, String[]> WAIT = new HashMap<String, String[]>();
    private static int askNo;
    static String askFresh(String url) { return askPage("freshLink", url); }
    static String askPage(String fn, String url) {
        String[] box = { null };
        CountDownLatch l = new CountDownLatch(1);
        String tok;
        synchronized (WAIT) { tok = "s" + (++askNo); WAIT.put(tok, box); LATCH.put(tok, l); }
        Favs.js("window.DfxFavs&&DfxFavs." + fn + "&&DfxFavs." + fn + "(" + Favs.jsString(url) + "," + Favs.jsString(tok) + ")");
        try { l.await(3000, TimeUnit.MILLISECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        synchronized (WAIT) { WAIT.remove(tok); LATCH.remove(tok); }
        String u = box[0];
        return u != null && u.startsWith("http") ? u : null;
    }
    private static final HashMap<String, CountDownLatch> LATCH = new HashMap<String, CountDownLatch>();
    /** Favs.freshUrl: true = the answer was for us. */
    public static boolean fresh(String tok, String url) {
        if (tok == null || !tok.startsWith("s")) return false;
        synchronized (WAIT) { String[] b = WAIT.get(tok); if (b != null) { b[0] = url; LATCH.get(tok).countDown(); } }
        return true;
    }

    // ---------------------------------------------------------------- reading lists
    static final class Pl { int http; String url, child; long seq = -1; final ArrayList<String> pieces = new ArrayList<String>(); }
    static Pl list(String u) throws IOException {
        Pl p = new Pl();
        int[] c = new int[1]; String[] f = { u };
        String text = new String(get(u, c, f, 4000000), "UTF-8");
        p.http = c[0]; p.url = f[0];
        if (p.http != 200) return p;
        boolean inf = false;
        for (String s : text.split("\n")) {
            s = s.trim();
            if (s.startsWith("#EXT-X-STREAM-INF")) inf = true;
            else if (s.startsWith("#EXT-X-MEDIA-SEQUENCE:")) { try { p.seq = Long.parseLong(s.substring(22).trim()); } catch (NumberFormatException e) { } }
            else if (s.length() > 0 && s.charAt(0) != '#') {
                String a = new URL(new URL(p.url), s).toString();
                if (inf) { inf = false; if (p.child == null) p.child = a; } else p.pieces.add(a);
            }
        }
        return p;
    }
    static byte[] get(String u, int[] code, String[] fin, int max) throws IOException {
        for (int hop = 0; hop < 5; hop++) {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(3000); c.setReadTimeout(5000); c.setInstanceFollowRedirects(false); c.setUseCaches(false);
            try {
                int r = c.getResponseCode(); code[0] = r;
                String to = r >= 300 && r < 400 ? c.getHeaderField("Location") : null;
                if (to != null) { u = new URL(new URL(u), to).toString(); continue; }
                fin[0] = u;
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                if (r < 400) { InputStream in = c.getInputStream(); byte[] b = new byte[16384]; for (int n; o.size() < max && (n = in.read(b)) > 0; ) o.write(b, 0, n); }
                return o.toByteArray();
            } finally { c.disconnect(); }
        }
        return new byte[0];
    }

    // ================================================================ 1b. a bigger reserve
    // The provider keeps only 24 s, so a channel starts with ~20 s in reserve. Every 2 hours (per account) it refuses
    // everything for 25-55 s. So every live channel plays 1 % slower (sports and 4K 3 %) from its start until at least 65 s are in
    // reserve (~75 min; slow, so that nobody notices), then at normal speed; after a refusal it grows back (from the start, always).
    static final float WANT_S = 65f, SPORT_S = 32f, SPORT_MAX_S = 62f, SLOWEST = 0.99f, SPORT_SLOWEST = 0.97f, SPORT_FASTER = 1.03f;
    static volatile long refusedAt;
    static float speed = 1f, goal = WANT_S, ref; private static int refAt;  // goal: less when the memory is full (4K)
    private static final float[] RES = new float[8]; private static int resNo;

    /**
     * Sports channels stay as close to live as they can without a visible stop: 32 s in reserve (~38 s
     * behind live) hides what comes unannounced; in the 30 min before a possible end of the 2-hour session it grows to
     * 62 s, and goes back (3 % faster) when no end is near. Which opening began the session is not always known, so
     * every opening counts as possible (Sessions).
     */
    static volatile boolean sport;
    static final Sessions SESSIONS = new Sessions();
    static final long NEAR_MS = 1800000L;           // 32 -> 62 s takes ~17 min at 3 %
    static volatile boolean uhd;                    // 4K: no SD twin, so the reserve is all there is
    /** Sports and 4K channels fill their reserve at 3 %, the others at 1 %. */
    static float slow() { return sport || uhd ? SPORT_SLOWEST : SLOWEST; }
    static volatile boolean twins;                  // the channel has an SD twin that can stand in: the reserve of the start is enough
    static volatile boolean match;                  // fix14: a 4K channel, and an HD channel shows the same programme now: it can stand in, the reserve still grows
    static float full() {
        Link l = link;
        if (twins) return l != null && l.late > 6000 ? Math.min(45f, l.late / 1000f + 10f) : 0f;      // the SD twin comes late: long enough to wait for it
        if (!sport) return WANT_S;
        long now = System.currentTimeMillis(), end = SESSIONS.next(now - 60000);
        return end > 0 && end - now < NEAR_MS ? SPORT_MAX_S : SPORT_S;
    }
    private static float fullWas;
    /** A list of the playing channel arrived. */
    static void listOk(Link l) {
        long now = System.currentTimeMillis(), up = SystemClock.elapsedRealtime(), r = refusedAt, was = l.goodAt;
        l.goodAt = up;
        if (r != 0) {
            refusedAt = 0;
            if (up - r < 180000) {
                SESSIONS.began(now);
                log("reserve: a refusal ended, the next cut is expected at " + clock(now + Sessions.LENGTH));
                keepSessions(); return;
            }
        }
        if ((was == 0 || up - was > 15000) && SESSIONS.add(now)) keepSessions();
    }
    private static void keepSessions() { if (prefs != null) prefs.edit().putString("sessions", SESSIONS.save()).apply(); }
    static String clock(long t) { return new java.text.SimpleDateFormat("HH:mm:ss", Locale.US).format(new java.util.Date(t)); }
    /** Once a second while a channel plays. */
    static void reserve() throws Exception {
        ExoPlayer x = exo();
        Link l = link;
        if (x == null) return;
        float want = 1f;
        if (l != null && l.played && l.grow == null && x.getPlaybackState() == 3 && x.getPlayWhenReady() && x.isCurrentMediaItemLive()) {
            resMs = x.getTotalBufferedDuration(); resAt = SystemClock.elapsedRealtime();
            if ((twins || match) && l.live && !l.looking && !l.failing && l.twin == null && resAt >= l.lookAt && resMs > 10000 && l.heard.size() > 3) look(l);
            RES[resNo++ % RES.length] = resMs / 1000f;
            if (resNo >= RES.length) {
                float low = 999f; for (float f : RES) low = Math.min(low, f);     // the reserve goes up and down by one piece (6 s)
                float f = full();
                if (f != fullWas) { fullWas = f; goal = f; if (sport) log("reserve: sports channel, goal " + (int) f + " s"); }
                Runtime m = Runtime.getRuntime();                                 // 4K: 65 s can be 200 MB, so what fits is enough
                if (goal > low && (Load.used > Load.CAP * 85 / 100 || m.maxMemory() - (m.totalMemory() - m.freeMemory()) < 60000000L)) { goal = low; log("reserve: " + sec((long) (low * 1000)) + " s is all that fits in the memory"); }
                if (speed >= 1f || l.failing || goal <= low) { ref = low; refAt = 0; }
                else if (++refAt >= 300) {                                        // 5 minutes slower must give ~3 s more
                    if (low < ref + 1f && low > 20f) { goal = low; log("reserve: does not grow beyond " + sec((long) (low * 1000)) + " s"); }
                    ref = low; refAt = 0;
                }
                uhd = x.getVideoSize().height > 1088;
                want = wanted(low, goal, speed, slow());
                if (sport && !twins && !l.failing && low > goal + (speed > 1f ? 0f : 6f)) want = SPORT_FASTER;      // no cut near: back towards live
                if (want == 1f && speed != 1f) log("reserve: ready, at least " + sec((long) (low * 1000)) + " s, " + Load.used / 1000000 + " MB");
            } else want = speed;
        } else { resNo = 0; goal = fullWas = full(); }
        if (want != speed) {
            if (speed == 1f && want < 1f) log("reserve: growing to " + (int) goal + " s" + (sport ? " (sports channel)" : uhd ? " (4K)" : "") + " (speed " + String.format(Locale.US, "%.3f", want) + ")");
            speed = want;
            x.setPlaybackParameters(new androidx.media3.common.PlaybackParameters(speed));
        }
    }
    /** low = the smallest reserve of the last 8 s. */
    static float wanted(float low, float goal, float now, float slow) { return goal - low <= (now < 1f ? 0f : 3f) ? 1f : slow; }

    // ================================================================ 2. HD <-> SD: stream checks for favs.js
    static volatile int openings;
    static long openedAt, downAsked;
    static boolean ready, stopped = true;
    private static final HashMap<String, Long> SEQ = new HashMap<String, Long>();

    /** DfxFav.f13(what, arg) from the page. */
    public static String fromPage(final String what, final String arg) {
        try {
            if ("sport".equals(what)) {                                      // the live channel's kind, told by the page
                final boolean on = "1".equals(arg);
                MAIN.post(new Runnable() { @Override public void run() { sport = on; } });
                return "1";
            }
            if ("twin".equals(what)) {                                       // 1 = an SD twin, 2 = an HD channel with the same programme (4K), 0 = none
                final boolean on = "1".equals(arg), hd = "2".equals(arg);
                MAIN.post(new Runnable() { @Override public void run() {
                    if (link != null && (match != hd || twins != on)) link.lookAt = 0;
                    if (match != hd) { match = hd; log("reserve: " + (hd ? "an HD channel shows the same programme and can stand in" : "no HD channel with the same programme any more")); }
                    if (twins != on) { twins = on; log("reserve: " + (on ? "an SD channel can stand in, the reserve stays as it is" : "no SD channel to stand in, the reserve grows")); }
                } });
                return "1";
            }
            if ("at".equals(what)) {                                         // fix14: the programme time (ms) of the picture on screen, "" = not known
                long a = shownAt, up = SystemClock.elapsedRealtime() - shownUp;
                return a > 0 && !stopped && up < 3000 ? String.valueOf(a + up) : "";
            }
            if ("open".equals(what)) return String.valueOf(openings);        // fix14: how many links were opened so far
            if ("pos".equals(what)) {                                        // fix14: how far into the opened recording the picture is (ms), "" = not playing
                long a = posAt, up = SystemClock.elapsedRealtime() - shownUp;
                return a >= 0 && !stopped && up < 3000 ? String.valueOf(a + up) : "";
            }
            if ("cid".equals(what)) { audioCid = arg == null ? "" : arg.replaceAll("[^0-9v]", ""); return "1"; }      // fix14: the channel (v = a film) that is opened next
            if ("audio".equals(what)) {                                      // u3 = the user picked track 3, a3 = the portal did
                final boolean user = arg.startsWith("u"); final int i = Integer.parseInt(arg.substring(1)); final String cid = audioCid;
                MAIN.post(new Runnable() { @Override public void run() { try { keepAudio(cid, i, user); } catch (Throwable t) { Log.w(TAG, "audio memory", t); } } });
                return "1";
            }
            if ("audioFor".equals(what)) return audioWant >= 0 ? String.valueOf(audioWant) : "";                   // this channel's track, against the portal's automatic choice
            if ("keep".equals(what)) { keepAt = SystemClock.elapsedRealtime(); return "1"; }
            if ("down".equals(what)) return !stopped && (ExoPlay.Reconnect.active || !ready || ExoPlay.Empty.url != null) ? "1" : "0";
            if ("test".equals(what)) {              // arg = {t: token, u: link, k: name of the check}
                final JSONObject o = new JSONObject(arg);
                new Thread("dfx-check") { @Override public void run() {
                    String r = check(o.optString("u"), o.optString("k"));
                    Favs.js("window.DfxFavs&&DfxFavs.checked&&DfxFavs.checked(" + Favs.jsString(o.optString("t")) + "," + Favs.jsString(r) + ")");
                } }.start();
                return "1";
            }
        } catch (Throwable t) { Log.w(TAG, "f13 " + what, t); }
        return "";
    }
    /** "ok", or why not: the list answers, moves on since the last check of the same name, and its newest piece downloads. */
    static String check(String u, String k) {
        try {
            Pl p = list(u);
            if (p.child != null) p = list(p.child);
            if (p.http != 200) return "HTTP " + p.http;
            if (p.pieces.size() < 2) return "empty list";
            Long old; synchronized (SEQ) { old = SEQ.get(k); SEQ.put(k, p.seq); }
            if (old != null && p.seq == old) return "not moving";
            int[] c = new int[1]; String[] f = { "" };
            byte[] b = get(p.pieces.get(p.pieces.size() - 1), c, f, 262144);
            if (c[0] != 200) return "piece HTTP " + c[0];
            return b.length < 20000 ? "piece too small" : "ok";
        } catch (Throwable t) { return t.getClass().getSimpleName(); }
    }
    static void down(String why) {
        long now = SystemClock.elapsedRealtime();
        if (now - downAsked < AGAIN_MS) return;
        downAsked = now;
        Favs.js("window.DfxFavs&&DfxFavs.hdDown&&DfxFavs.hdDown(" + Favs.jsString(why) + ")");
    }

    // ================================================================ player events (main thread)
    static Object player;
    static final Runnable TICK = new Runnable() { @Override public void run() { tick(); } };
    private static int ticks;

    /** M3Player.i: a link is about to be opened. */
    public static void opening(Object p, String url) {
        player = p; stopped = false;
        posAt = -1;
        if (!ExoPlay.Reconnect.busy) openings++;
        resNo = 0;
        if (speed != 1f) { speed = 1f; try { exo().setPlaybackParameters(androidx.media3.common.PlaybackParameters.DEFAULT); } catch (Throwable t) { } }
        if (!ExoPlay.Reconnect.busy) { openedAt = SystemClock.elapsedRealtime(); ready = false; }
        if (url == null || !isList(url)) link = null;
        coverUntil(8000);
        rateKey = url != null && url.startsWith("http") && isList(url) ? "r" + Integer.toHexString(key(url).substring(key(url).indexOf('/', 8)).hashCode()) : null;
        if (prefs != null && rateKey != null && !ExoPlay.Reconnect.busy) {
            float f = prefs.getFloat(rateKey, 0f);
            View v = ExoPlay.Reconnect.surfaceOf(p);
            if (f > 0f && v instanceof SurfaceView) early((SurfaceView) v, f);
        }
        MAIN.removeCallbacks(TICK); MAIN.postDelayed(TICK, 1000);
    }

    /** M3Player.stop, before anything is stopped. */
    public static void stopping(Object p) {
        stopped = true; ready = false;
        link = null;
        try {
            boolean ch = SystemClock.elapsedRealtime() - keepAt < 1500;       // the page is changing channel (not leaving)
            keepAt = 0;
            Bitmap b = ExoPlay.Reconnect.still != null ? frozen : ExoPlay.Reconnect.lastState == 3 && SystemClock.elapsedRealtime() - ExoPlay.Reconnect.lastGoodAt < 5000 ? ExoPlay.Reconnect.lastGood : null;
            if (!ch || b == null || Looper.myLooper() != Looper.getMainLooper()) return;
            if (b == ExoPlay.Reconnect.bufA) ExoPlay.Reconnect.bufA = null;   // the copies must not draw into the shown picture
            if (b == ExoPlay.Reconnect.bufB) ExoPlay.Reconnect.bufB = null;
            uncover();
            cover = over(ExoPlay.Reconnect.surfaceOf(p), b);
            coverUntil(2500);                                                 // no new channel by then: gone
        } catch (Throwable t) { Log.w(TAG, "cover", t); }
    }

    /** ExoPlay.Reconnect.state: every player state change. */
    public static void state(Object p, int st) {
        Link l = link;
        if (st == 3) { ready = true; if (l != null) l.played = true; return; }
        if (st == 2 && l != null && l.failing && l.played && !ExoPlay.Reconnect.active && !ExoPlay.Reconnect.busy) {
            final Link f = l;                       // the reserve is used up and the provider still refuses: say so at once
            MAIN.postDelayed(new Runnable() { @Override public void run() {
                if (f != link || !f.failing || ExoPlay.Reconnect.active || ExoPlay.Reconnect.lastState != 2 || stopped) return;
                log("silent: the reserve is used up - frozen picture and message");
                ExoPlay.Reconnect.start(f.code > 0 ? ExoPlay.Reconnect.PROVIDER : ExoPlay.Reconnect.CONNECTION, f.code);
            } }, 300);
        }
    }

    /** M3Player.Listener.onVideoSizeChanged: in the middle of a channel (HD <-> SD) the size comes first and the shape of its pixels a moment later. */
    public static void shape(final com.google.android.exoplayer2.ui.AspectRatioFrameLayout f, final float r) {
        if (shapeLater != null) { MAIN.removeCallbacks(shapeLater); shapeLater = null; }
        if (!ready || stopped) { f.setAspectRatio(r); return; }
        shapeLater = new Runnable() { @Override public void run() { shapeLater = null; f.setAspectRatio(r); } };
        MAIN.postDelayed(shapeLater, 300);
    }
    private static Runnable shapeLater;

    /** M3Player.Listener.onRenderedFirstFrame. */
    public static void firstFrame() { MAIN.postDelayed(UNCOVER, 80); }

    static void tick() {
        if (stopped && ++ticks > 10) return;
        if (!stopped) ticks = 0;
        MAIN.removeCallbacks(TICK); MAIN.postDelayed(TICK, 1000);
        long now = SystemClock.elapsedRealtime();
        try {
            if (!stopped) {
                if (ExoPlay.Reconnect.active && now - ExoPlay.Reconnect.t0 >= DOWN_MS) down("stopped");
                else if (!ready && now - openedAt >= NEVER_MS) down("never started");
                else if (ExoPlay.Empty.url != null && ExoPlay.Empty.tries >= 1) down("empty");
            }
            if (!stopped) reserve();
            if (!stopped) stands();
            shown();
        } catch (Throwable t) { }
    }
    private static long offWas; private static int still;
    /** The picture stands still although there are seconds in reserve (the player waits for something that never comes): start afresh. */
    static void stands() throws Exception {
        ExoPlayer x = exo();
        long off = x == null || link == null || !ready || !x.getPlayWhenReady() || ExoPlay.Reconnect.active || ExoPlay.Reconnect.busy || x.getTotalBufferedDuration() < 4000 ? C.TIME_UNSET : x.getCurrentLiveOffset();
        long was = offWas; offWas = off;
        if (off == C.TIME_UNSET || was == C.TIME_UNSET || off - was < 700 || off - was > 3000) { still = 0; return; }
        if (++still < 5) return;
        still = 0; offWas = C.TIME_UNSET;
        log("stuck: the picture has not moved for 5 s with " + sec(x.getTotalBufferedDuration()) + " s in reserve - starting the channel afresh");
        ExoPlay.Reconnect.start(ExoPlay.Reconnect.STUCK, 0);
    }
    private static volatile long shownAt, shownUp, posAt = -1;
    private static final androidx.media3.common.Timeline.Window WIN = new androidx.media3.common.Timeline.Window();
    /** Notes which moment of a live programme is on screen: up to ~70 s behind live since fix13. */
    static void shown() throws Exception {
        ExoPlayer x = exo();
        Link l = link;
        long at = 0;
        if (x != null && l != null && l.grow == null && l.played && !stopped && x.getPlayWhenReady() && x.getPlaybackState() == 3 && x.isCurrentMediaItemLive() && !x.getCurrentTimeline().isEmpty()) {
            long w = x.getCurrentTimeline().getWindow(x.getCurrentMediaItemIndex(), WIN).windowStartTimeMs;
            if (w != C.TIME_UNSET && w > 0) at = l.bridge.real(w + x.getCurrentPosition());
        }
        posAt = x != null && l != null && l.played && !stopped && x.getPlayWhenReady() && x.getPlaybackState() == 3 ? x.getCurrentPosition() : -1;
        shownUp = SystemClock.elapsedRealtime(); shownAt = at;
    }
    private static Field xf;
    static ExoPlayer exo() throws Exception {
        if (player == null) return null;
        if (xf == null) { xf = player.getClass().getDeclaredField("x"); xf.setAccessible(true); }
        return (ExoPlayer) xf.get(player);
    }
    static String sec(long ms) { return String.format(Locale.US, "%.1f", ms / 1000.0); }

    // ================================================================ 3. the last picture instead of black
    static ImageView cover;
    static Bitmap frozen;                           // the picture shown by Reconnect.showStill
    static long keepAt;
    static final Runnable UNCOVER = new Runnable() { @Override public void run() { uncover(); } };
    static void coverUntil(long ms) { MAIN.removeCallbacks(UNCOVER); if (cover != null) MAIN.postDelayed(UNCOVER, ms); }
    static void uncover() {
        MAIN.removeCallbacks(UNCOVER);
        ImageView v = cover; cover = null;
        if (v != null && v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
    }

    /** ExoPlay.Reconnect.showStill: fix12 put the picture under Dinbox's black shutter_view; now it goes above it. */
    public static void showStill(View surface, Bitmap b) {
        if (b == null) return;
        if (ExoPlay.Reconnect.isBlack(b)) { log("reconnect: the picture was already black, nothing to keep"); return; }
        ExoPlay.Reconnect.hideStill();
        ImageView iv = over(surface, b);
        if (iv == null) return;
        frozen = b;
        ExoPlay.Reconnect.still = iv;
        log("reconnect: last picture kept on screen (" + b.getWidth() + "x" + b.getHeight() + ")");
    }

    /** Shows b exactly where the video surface is, above every video view and below the page. */
    static ImageView over(final View surface, Bitmap b) {
        if (surface == null) return null;
        View pv = surface;
        while (pv != null && !pv.getClass().getName().endsWith("PlayerView")) pv = pv.getParent() instanceof View ? (View) pv.getParent() : null;
        if (pv == null || !(pv.getParent() instanceof FrameLayout)) return null;
        final FrameLayout box = (FrameLayout) pv.getParent();
        final ImageView iv = new ImageView(surface.getContext());
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        iv.setImageBitmap(b);
        iv.setFocusable(false);
        final View area = pv;
        box.addView(iv, place(surface, area, box));
        final View.OnLayoutChangeListener follow = new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int t, int r, int bt, int ol, int ot, int or, int ob) {
                if (iv.getParent() == null) { v.removeOnLayoutChangeListener(this); return; }
                if (l != ol || t != ot || r != or || bt != ob) iv.post(new Runnable() { @Override public void run() { if (iv.getParent() != null) iv.setLayoutParams(place(surface, area, box)); } });
            }
        };
        area.addOnLayoutChangeListener(follow);
        return iv;
    }
    static FrameLayout.LayoutParams place(View surface, View area, View box) {
        View v = surface.getWidth() > 1 && surface.getHeight() > 1 ? surface : area;
        int[] a = new int[2], b = new int[2];
        v.getLocationInWindow(a); box.getLocationInWindow(b);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(v.getWidth(), v.getHeight(), 51 /* top left */);
        p.leftMargin = a[0] - b[0]; p.topMargin = a[1] - b[1];
        return p;
    }

    // ---------------------------------------------------------------- the TV's display mode, early
    static String rateKey;

    /** Favs.attach: the app starts. */
    public static void start(WebView v) {
        try {
            Context c = v.getContext();
            prefs = c.getApplicationContext().getSharedPreferences("dinbox_fix13", 0);
            SESSIONS.load(prefs.getString("sessions", ""), System.currentTimeMillis());
            Activity a = activity(c);
            String want = prefs.getString("mode", "");
            if (Build.VERSION.SDK_INT < 23 || a == null || want.length() == 0) return;
            Display d = a.getWindowManager().getDefaultDisplay();
            Window w = a.getWindow();
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp.preferredDisplayModeId != 0) return;
            for (Display.Mode m : d.getSupportedModes()) if (want.equals(name(m))) {
                lp.preferredDisplayModeId = m.getModeId();
                w.setAttributes(lp);
                log("display mode at start -> " + want + (m.getModeId() == d.getMode().getModeId() ? " (already set)" : ""));
                return;
            }
        } catch (Throwable t) { Log.w(TAG, "mode at start", t); }
    }
    static String name(Display.Mode m) { return m.getPhysicalWidth() + "x" + m.getPhysicalHeight() + "@" + Math.round(m.getRefreshRate() * 1000f) / 1000f; }

    /** FrameRate.apply chose this mode for the playing channel. */
    public static void mode(Display.Mode m) {
        try { if (prefs != null && m != null && !name(m).equals(prefs.getString("mode", ""))) prefs.edit().putString("mode", name(m)).apply(); } catch (Throwable t) { }
    }
    /** FrameRate.apply: the playing channel's exact frame rate. */
    public static void rate(SurfaceView v, float fps) {
        if (inEarly || prefs == null || rateKey == null || fps <= 0f) return;
        if (prefs.getFloat(rateKey, 0f) != fps) prefs.edit().putFloat(rateKey, fps).apply();
    }
    private static boolean inEarly;
    static void early(SurfaceView v, float fps) {
        inEarly = true;
        try { FrameRate.apply(v, fps); } catch (Throwable t) { } finally { inEarly = false; }
    }
    // ================================================================ 4. fix14: the audio track of each channel
    // The player started with the track in the TV's language and the portal changed it ~1.5 s later, at every opening.
    // Now a channel starts with the track it had last time (AudioMemory), a new one with the language of most channels.
    // A track picked on one channel changes that channel only (the portal keeps one language for all).
    static volatile String audioCid = "";
    static volatile int audioWant = -1;
    private static boolean audioSet; private static ExoPlayer audioOn;
    private static String mainLang() {
        ArrayList<String> l = new ArrayList<String>();
        if (prefs != null) for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) if (e.getKey().startsWith("snd_") && !e.getKey().equals("snd_v")) l.add(String.valueOf(e.getValue()));
        return AudioMemory.main(l);
    }
    private static AudioMemory audio(String cid) { return prefs == null || cid.length() == 0 ? null : AudioMemory.load(prefs.getString("snd_" + cid, null)); }
    private static List<androidx.media3.common.Tracks.Group> audioTracks(ExoPlayer x) {
        List<androidx.media3.common.Tracks.Group> l = new ArrayList<androidx.media3.common.Tracks.Group>();
        for (androidx.media3.common.Tracks.Group g : x.getCurrentTracks().getGroups()) if (g.getType() == C.TRACK_TYPE_AUDIO) l.add(g);
        return l;
    }
    private static String[] langs(List<androidx.media3.common.Tracks.Group> l) {
        String[] r = new String[l.size()];
        for (int i = 0; i < r.length; i++) { String s = l.get(i).getTrackFormat(0).language; r[i] = s == null || "und".equals(s) ? "" : s; }
        return r;
    }
    /** Main thread, before a link is opened. */
    static void startAudio() {
        audioWant = -1; audioSet = false;
        try {
            final ExoPlayer x = exo();
            if (x == null || prefs == null) return;
            if (audioOn != x) {
                audioOn = x;
                // a proxy: this Media3 copy's Listener has no default methods, only onTracksChanged matters here
                x.addListener((androidx.media3.common.Player.Listener) java.lang.reflect.Proxy.newProxyInstance(Fix13.class.getClassLoader(),
                        new Class<?>[] { androidx.media3.common.Player.Listener.class }, new java.lang.reflect.InvocationHandler() {
                    @Override public Object invoke(Object me, java.lang.reflect.Method m, Object[] a) {
                        String n = m.getName();
                        if ("equals".equals(n)) return me == a[0];
                        if ("hashCode".equals(n)) return System.identityHashCode(me);
                        if ("toString".equals(n)) return "audio memory";
                        if ("onTracksChanged".equals(n) && audioOn == x) try { tracks(x); } catch (Throwable e) { Log.w(TAG, "audio memory", e); }
                        return null;
                    }
                }));
            }
            AudioMemory m = audio(audioCid);
            String lang = m != null ? m.lang : mainLang();
            if (m == null && lang.length() == 0) lang = "ro";                  // the very first channel: the provider's own language
            x.setTrackSelectionParameters(x.getTrackSelectionParameters().buildUpon().clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                    .setPreferredAudioLanguages(lang.length() > 0 ? new String[] { lang } : new String[0]).build());
        } catch (Throwable t) { Log.w(TAG, "audio memory", t); }
    }
    /** The channel's tracks are known: the remembered one plays from the first sound. */
    private static void tracks(ExoPlayer x) {
        List<androidx.media3.common.Tracks.Group> l = audioTracks(x);
        if (audioSet || l.size() == 0) return;
        audioSet = true;
        if (l.size() < 2) return;
        AudioMemory m = audio(audioCid);
        int i = m != null ? m.find(langs(l)) : "v".equals(audioCid) ? -1 : AudioMemory.first(mainLang(), langs(l));
        if (i < 0 || !l.get(i).isTrackSupported(0, true)) return;
        audioWant = i;                                                         // the portal knows only one language for all channels: it doesn't change this one
        if (l.get(i).isSelected()) return;
        x.setTrackSelectionParameters(x.getTrackSelectionParameters().buildUpon()
                .setOverrideForType(new androidx.media3.common.TrackSelectionOverride(l.get(i).getMediaTrackGroup(), 0)).build());
        log("audio memory: track " + i + (m != null ? " as last time" : ", the language of most channels"));
    }
    static void keepAudio(String cid, int i, boolean user) throws Exception {
        ExoPlayer x = exo();
        if (x == null || prefs == null || cid.length() == 0) return;
        List<androidx.media3.common.Tracks.Group> l = audioTracks(x);
        if (i < 0 || i >= l.size() || (l.size() < 2 && !user)) return;
        AudioMemory was = audio(cid), now = new AudioMemory(langs(l)[i], i, l.size(), user);
        if (!AudioMemory.replaces(was, now)) return;
        if (user) audioWant = i;
        SharedPreferences.Editor e = prefs.edit();
        if (was == null || !was.save().equals(now.save())) { e.putString("snd_" + cid, now.save()); log("audio memory: channel " + cid + " keeps track " + i + (now.lang.length() > 0 ? " (" + now.lang + ")" : "") + (user ? ", picked by the user" : "")); }
        e.apply();
    }
    static Activity activity(Context c) {
        for (int i = 0; i < 10 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (!(c instanceof ContextWrapper)) return null;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
