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
        volatile String inner, swapped;                    // the inner list's new address after a recovery
        volatile int code, tries, swaps, lastHttp = 200;
        volatile long since, asked, quiet;                 // quiet: until then the provider is not asked
        volatile String twin; volatile long twinAt, hdAt; volatile int rests; volatile boolean twinTried, wantTwin; volatile long twinNext; volatile int twinTries;      // the SD channel's list while it stands in; when HD is asked again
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
        Src(DataSource q, DataSource c, Link l) { quick = q; calm = c; d = c; this.l = l; }
        @Override public void addTransferListener(TransferListener t) { quick.addTransferListener(t); calm.addTransferListener(t); }
        @Override public int read(byte[] b, int o, int n) throws IOException {
            if (buf == null) return d.read(b, o, n);
            if (n == 0) return 0;
            if (at >= buf.length) return C.RESULT_END_OF_INPUT;
            n = Math.min(n, buf.length - at);
            System.arraycopy(buf, at, b, o, n); at += n;
            return n;
        }
        private long bridged(boolean sd) throws IOException {
            from = d.getUri();
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = d.read(b, 0, b.length)) != C.RESULT_END_OF_INPUT && o.size() < 4000000; ) o.write(b, 0, n);
            try { d.close(); } catch (IOException e) { }
            int k = l.bridge.bridges;
            String text = o.toString("UTF-8");
            l.live = !text.contains("#EXT-X-ENDLIST");
            buf = l.bridge.apply(text, from == null ? null : from.toString(), sd ? "sd" : "hd").getBytes("UTF-8"); at = 0;
            if (l.bridge.bridges != k) log("silent: seam to " + (sd ? "the SD channel" : "the channel's own list") + ", " + (l.bridge.lost < 0 ? -l.bridge.lost + " s of programme twice" : l.bridge.lost + " s of programme left out"));
            if (!sd) listOk(l);
            return buf.length;
        }
        @Override public Uri getUri() { return buf != null ? from : d.getUri(); }
        @Override public Map<String, List<String>> getResponseHeaders() { return d.getResponseHeaders(); }
        @Override public void close() throws IOException { buf = null; d.close(); }
        static IOException refused(DataSpec s) { return new HttpDataSource.InvalidResponseCodeException(402, "refused", null, new HashMap<String, List<String>>(), s, new byte[0]); }

        @Override public long open(DataSpec s) throws IOException {
            String u = s.uri.toString();
            d = l.live && l.played ? quick : calm;
            if (isList(u) && !key(u).equals(key(l.master))) l.inner = u;
            if (!isList(u)) return d.open(s);
            if (key(u).equals(key(l.master))) {                                 // the first list: as it is
                try { return d.open(s); } catch (HttpDataSource.InvalidResponseCodeException e) { if (e.responseCode == 402) refusedAt = SystemClock.elapsedRealtime(); throw e; }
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
            try {
                d.open(use.equals(u) ? s : s.withUri(Uri.parse(use)));
                l.ok();
                return bridged(false);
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
                    if (c == 402) l.quiet = now + QUIET_MS;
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
        /** Asks the page for the SD channel's link (up to 6 times, 1.5 s apart, when the channel has one). */
        private boolean twin(long now) {
            String a = askPage("twinLink", l.master), t = innerOf(a, false);
            if (l != link) return false;
            now = SystemClock.elapsedRealtime();
            if (t != null) {
                l.wantTwin = false; l.twin = t; l.twinAt = now; l.hdAt = now + REST_MS;
                log("silent: playing on with the SD channel, the HD channel is left alone for " + REST_MS / 1000 + " s");
                return true;
            }
            l.wantTwin = twins && ++l.twinTries < 6;
            l.twinNext = now + 1500;
            log("silent: no SD channel to go on with" + (!twins ? "" : a == null || a.length() == 0 ? " (no link from the page)" : " (its list does not answer)") + (l.wantTwin ? ", asking again" : ""));
            return false;
        }
        /** The SD channel stands in: its pieces go to the player; the HD channel gets a rest and is then asked again. */
        private long stoodIn(DataSpec s) throws IOException {
            long now = SystemClock.elapsedRealtime();
            if (now >= l.hdAt) {
                String hd = innerOf(askFresh(l.master), false);
                if (l != link) throw new IOException("another channel");
                if (hd != null) try {
                    d.open(s.withUri(Uri.parse(hd)));
                    l.swapped = hd; l.swaps++;
                    log("silent: the HD channel answers again after " + (now - l.twinAt) / 1000 + " s with the SD channel");
                    long n = bridged(false);
                    l.twin = null; l.ok();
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
        private static String innerOf(String link, boolean say) {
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
    static final int REST_MS = 35000, QUIET_MS = 30000;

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
    static float full() {
        if (twins) return 0f;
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
        if (l != null && l.played && x.getPlaybackState() == 3 && x.getPlayWhenReady() && x.isCurrentMediaItemLive()) {
            RES[resNo++ % RES.length] = x.getTotalBufferedDuration() / 1000f;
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
            if ("twin".equals(what)) {
                final boolean on = "1".equals(arg);
                MAIN.post(new Runnable() { @Override public void run() { if (twins != on) { twins = on; log("reserve: " + (on ? "an SD channel can stand in, the reserve stays as it is" : "no SD channel to stand in, the reserve grows")); } } });
                return "1";
            }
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
    static Activity activity(Context c) {
        for (int i = 0; i < 10 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (!(c instanceof ContextWrapper)) return null;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
