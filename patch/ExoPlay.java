package dinboxfix;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.MediaFormat;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.graphics.Bitmap;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.c;
import com.google.android.exoplayer2.ui.PlayerView;
import dfxroot.aw0;
import dfxroot.e00;
import dfxroot.fp1;
import dfxroot.gk1;
import dfxroot.ky0;
import dfxroot.rx0;
import dfxroot.uq;
import dfxroot.w10;
import dfxroot.wa1;
import dfxroot.zo1;
import dfxroot.zu1;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Dinbox fix (fix8): ExoPlayer is the main player, VLC the fallback.
 *
 * 1. Audio track: when a channel is ready, every audio track ExoPlayer can play is scored against
 *    what the connected TV / soundbar / receiver accepts (HDMI passthrough formats and PCM channel
 *    count). The track with the most channels that actually reaches the speakers wins; if the
 *    output is stereo only, a native stereo track is preferred over a downmixed 5.1 one. A track
 *    labelled with another language is never chosen. An explicit choice from Dinbox's menu wins.
 * 2. VLC fallback: if ExoPlayer cannot decode or parse a channel, or can't play any of its audio or
 *    video tracks, that channel is replayed with VLC. The next channel starts with ExoPlayer again.
 * 3. Frame rate: ExoPlayer's own Surface.setFrameRate hint is switched off (it asked for 23.976 Hz
 *    on PAL channels); the stream's or the measured frame rate drives FrameRate.apply() instead.
 */
public final class ExoPlay {
    private static final String TAG = "DinboxFix";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static rx0 lastRx0;
    private static String lastUrl;
    private static boolean onVlcFallback;
    private static Object lastMapped;
    private static int frameRateGen = -1;

    private ExoPlay() { }

    // ---------------------------------------------------------------- hooks

    /** rx0$c.b: a channel is about to start (main thread). */
    public static void onPlay(rx0 r, String url) {
        try {
            lastRx0 = r;
            if (!Reconnect.busy) Reconnect.channelChanged(r, url);
            lastUrl = url;
            lastMapped = null;
            FrameRate.generation++;
            if (onVlcFallback) {
                onVlcFallback = false;
                if (field(r, "n") instanceof zu1) {
                    Log.i(TAG, "next channel: back to ExoPlayer");
                    r.B("exoplayer");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPlay failed", t);
        }
    }

    /** w10$b.S: ExoPlayer playback state changed (main thread). 3 = ready. */
    public static void onState(w10 w, int state) {
        Log.i(TAG, "ExoPlayer state " + state + " (1 idle, 2 buffering, 3 ready, 4 ended)");
        Reconnect.state(w, state);
        if (state != 3) return;
        Empty.playing();
        try {
            PlayerView pv = (PlayerView) field(w, "a");
            if (pv == null) return;
            ky0 p = pv.getPlayer();
            if (!(p instanceof wa1)) return;
            wa1 x = (wa1) p;
            gk1 sel = x.r();
            if (!(sel instanceof DefaultTrackSelector)) return;
            DefaultTrackSelector ts = (DefaultTrackSelector) sel;
            c.a info = ts.g();
            if (info != null && info != lastMapped) {
                lastMapped = info;
                logTracks(info);
                if (unplayable(info)) return;
                new Audio(pv.getContext(), x, ts, info, FrameRate.generation).run();
            }
            if (frameRateGen != FrameRate.generation) {
                frameRateGen = FrameRate.generation;
                View v = pv.getVideoSurfaceView();
                if (v instanceof SurfaceView) new Fps((SurfaceView) v, x, FrameRate.generation).post(300);
            }
        } catch (Throwable t) {
            Log.w(TAG, "ExoPlayer track/frame-rate handling failed", t);
        }
    }

    /** w10$b.A: ExoPlayer error. Returns true if the channel is being replayed with VLC (or retried here). */
    public static boolean onError(w10 w, e00 e) {
        try {
            Log.w(TAG, "ExoPlayer error type " + e.g + ": " + e.getMessage(), e);
            if (emptyPlaylist(e)) return Empty.failed();
            String why = formatProblem(e);
            if (why == null) return Reconnect.failed(w, e);   // network / provider: freeze, message, fresh link
            if (Reconnect.active) Reconnect.cancel("format problem");
            return toVlc(why);
        } catch (Throwable t) {
            Log.w(TAG, "fallback check failed", t);
            return false;
        }
    }

    /** rx0$d.c: Dinbox could not even build an ExoPlayer source ("media not supported"). */
    public static boolean onMediaNotSupported() {
        try {
            return toVlc("media not supported");
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------------------------------------------------------------- Media3 player (fix12)

    /** M3Player: playback state 1-4 (main thread). */
    static void m3State(Object m3, int state) {
        Log.i(TAG, "Media3 state " + state + " (1 idle, 2 buffering, 3 ready, 4 ended)");
        Reconnect.state(m3, state);
        if (state == 3) Empty.playing();
    }

    /**
     * M3Player: an error. kind 0 = the provider sent an empty playlist, 1 = a format/decoder problem
     * (VLC takes over), 2 = network or provider (freeze, message, fresh link). True = handled here.
     */
    static boolean m3Error(Object m3, int kind, int httpCode, String why) {
        try {
            Log.w(TAG, "Media3 error (" + (kind == 0 ? "empty stream" : kind == 1 ? "format" : "stream") + "): " + why);
            if (kind == 0) return Empty.failed();
            if (kind == 1) {
                if (Reconnect.active) Reconnect.cancel("format problem");
                return toVlc(why);
            }
            return Reconnect.failedCode(m3, httpCode);
        } catch (Throwable t) {
            Log.w(TAG, "Media3 error handling failed", t);
            return false;
        }
    }

    /** M3Player: a track list that has audio or video nothing can play -> VLC. */
    static boolean m3Unplayable(String why) { return toVlc(why); }

    /** M3Player: the exact frame rate from the frame timestamps. */
    static void m3FrameRate(SurfaceView view, float exact) {
        float fps = FrameRate.snapExact(exact);
        Log.i(TAG, "frame rate " + exact + " fps from the frame timestamps (Media3)" + (fps > 0f ? " -> " + fps : " - not a standard rate"));
        if (fps > 0f) FrameRate.apply(view, fps);
    }

    /** rx0.B("exoplayer"): keep the current player object (old ExoPlayer or Media3) instead of recreating it. */
    public static boolean keepPlayer(Object p) {
        return p instanceof w10 || (p != null && "dinboxfix.M3Player".equals(p.getClass().getName()));
    }

    /** rx0.B("exoplayer"): Media3 player on Android 8+, else (or if it fails) Dinbox's ExoPlayer 2.14. */
    public static Object newExo(PlayerView pv, Object stateListener, int hw, boolean mixedMime, Object shutterListener, Object mediaNotSupported) {
        if (Build.VERSION.SDK_INT >= 26 && !"0".equals(System.getProperty("dinboxfix.media3"))) {
            try {
                Object m = Class.forName("dinboxfix.M3Player").getConstructors()[0].newInstance(pv, stateListener, hw, mixedMime, shutterListener, mediaNotSupported);
                Log.i(TAG, "player: Media3 (ExoPlayer 1.11.1)");
                return m;
            } catch (Throwable t) {
                Log.w(TAG, "Media3 player could not start - using ExoPlayer 2.14", t);
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- empty stream (fix11)

    /** The provider answered with an HLS playlist that has no tags at all (just "#EXTM3U"): nothing to play. */
    private static boolean emptyPlaylist(e00 e) {
        if (e.g != 0) return false;
        for (Throwable t = e.getCause(); t != null; t = t.getCause()) {
            if (t instanceof aw0) {
                String m = String.valueOf(t.getMessage());
                return m.indexOf("could not identify any tags") >= 0;
            }
            if (t.getCause() == t) break;
        }
        return false;
    }

    /** w10.i(url): a stream is being opened. */
    public static void onUrl(String url) {
        Empty.newUrl(url);
    }

    /** w10.stop / w10.release: playback stopped (channel change, leaving the player). */
    public static void onStopped() {
        Empty.stopped();
        Reconnect.stopped();
    }

    /**
     * Empty stream: instead of switching players and retrying the same link every second or two, show a
     * centered message with a countdown, retry the stream every 10 s, and give up after 6 tries (1 minute)
     * with a centered timeout message. Any channel change or stop cancels it; a stream that starts cancels it.
     */
    static final class Empty implements Runnable {
        static final int WAIT_S = 10, TRIES = 6;
        static String url;          // the link being retried
        static int tries;           // retries done for this link
        static int left;            // seconds until the next retry
        static boolean busy;        // our own retry is reopening the stream
        static boolean timedOut;
        static boolean waiting;     // a countdown is running: further errors of the same try are ignored
        static final Empty TICK = new Empty();

        static boolean failed() {
            if (lastRx0 == null || lastUrl == null) return false;
            if (!lastUrl.equals(url)) { url = lastUrl; tries = 0; timedOut = false; waiting = false; }
            if (waiting) return true;
            MAIN.removeCallbacks(TICK);
            if (tries >= TRIES) {
                if (!timedOut) {
                    timedOut = true;
                    Log.i(TAG, "empty stream: gave up after " + TRIES + " tries");
                    Favs.note("Canalul nu este disponibil acum.\nÎncearcă mai târziu sau alege alt canal.\n\nThis channel is not available right now.\nTry again later or pick another channel.", 8000);
                }
                return true;
            }
            left = WAIT_S;
            waiting = true;
            Log.i(TAG, "empty stream from the provider (playlist without content): retry " + (tries + 1) + "/" + TRIES + " in " + WAIT_S + " s");
            MAIN.post(TICK);
            return true;    // handled: no VLC switch, no error to the portal
        }

        @Override
        public void run() {
            if (url == null || lastRx0 == null) return;
            if (left > 0) {
                Favs.note("Canalul nu transmite momentan.\nReîncerc în " + left + " s (" + (tries + 1) + "/" + TRIES + ")\n\nThis channel is not broadcasting right now.\nTrying again in " + left + " s (" + (tries + 1) + "/" + TRIES + ")", 0);
                left--;
                MAIN.postDelayed(this, 1000);
                return;
            }
            tries++;
            waiting = false;
            Favs.note("Reîncerc… (" + tries + "/" + TRIES + ")\n\nTrying again… (" + tries + "/" + TRIES + ")", 0);
            Log.i(TAG, "empty stream: retry " + tries + "/" + TRIES);
            busy = true;
            try {
                FrameRate.generation++;
                Object n = field(lastRx0, "n");
                if (n instanceof fp1) ((fp1) n).i(url);
                lastRx0.F();
            } catch (Throwable t) {
                Log.w(TAG, "empty stream retry failed", t);
            } finally {
                busy = false;
            }
        }

        static void newUrl(String u) {
            if (busy || url == null) return;
            if (!url.equals(u)) cancel("another stream");
        }

        static void stopped() {
            if (busy || url == null) return;
            cancel("playback stopped");
        }

        static void playing() {
            if (url == null) return;
            if (tries > 0) Log.i(TAG, "empty stream: the channel plays again after " + tries + " retries");
            cancel(null);
        }

        static void cancel(String why) {
            MAIN.removeCallbacks(TICK);
            if (why != null) Log.i(TAG, "empty stream: retries cancelled (" + why + ")");
            if (!timedOut) Favs.hideNote();
            url = null; tries = 0; timedOut = false; waiting = false;
        }
    }

    // ---------------------------------------------------------------- frozen stream (fix12)

    /**
     * fix12: when a channel that was playing stops (the provider refuses the link, the connection drops, or the
     * picture is stuck buffering for 6 s), the last picture stays on screen and a centered message in Romanian and
     * English says what happened. A fresh link is asked for right away (favs.js repeats the portal's own link
     * request; if it doesn't know it, the same link is reopened), then every 3 s for at most one minute (20 tries).
     * The message counts the tries. Success: "the broadcast is back". After a minute: a final message and the
     * error goes to the portal as before. A channel change or leaving the player cancels it.
     */
    static final class Reconnect implements Runnable {
        static final int EVERY_S = 3, MAX_S = 60, TRIES = MAX_S / EVERY_S;   // 20 tries: at 0, 3, 6 ... 57 s
        static final int WAIT_NOTE_MS = 2000, STALL_MS = 6000;
        static boolean active, busy, sawReady;
        static int tries, kind, code, gen, lastState;
        static long t0, lastTry;
        static String url;          // the link that was playing
        static String token;        // answer we wait for from favs.js
        static Object player;   // w10 (ExoPlayer 2.14) or M3Player (Media3): both keep the PlayerView in field 'a'
        static final Reconnect TICK = new Reconnect(0), STALL_NOTE = new Reconnect(1), STALL = new Reconnect(2), NOANSWER = new Reconnect(3);
        static final int PROVIDER = 1, CONNECTION = 2, STUCK = 3;
        private final int what;
        private Reconnect(int what) { this.what = what; }

        /** ExoPlayer state change (main thread). */
        static void state(Object w, int st) {
            int prev = lastState;
            lastState = st;
            player = w;
            if (st == 3) {
                sawReady = true;
                MAIN.removeCallbacks(STALL_NOTE); MAIN.removeCallbacks(STALL);
                keepPicture(w, true);   // from now on a reset keeps the last picture instead of black
                MAIN.removeCallbacks(FRAME);
                MAIN.postDelayed(FRAME, 1500);
                if (active) recovered();
                else if (stallNote) { stallNote = false; Favs.hideNote(); }
                return;
            }
            if (st == 2 && prev == 3 && !active) {   // a playing channel started buffering
                stallUrl = lastUrl;
                MAIN.postDelayed(STALL_NOTE, WAIT_NOTE_MS);
                MAIN.postDelayed(STALL, STALL_MS);
            }
        }
        static boolean stallNote;
        static String stallUrl;

        /** A stream error that is not a format problem. True = handled here (no report to the portal). */
        static boolean failed(w10 w, e00 e) { return failedCode(w, httpCode(e)); }

        /** A stream error with this HTTP status (0 = network / other). True = handled here. */
        static boolean failedCode(Object w, int c) {
            player = w;
            if (active) {
                if (c > 0) code = c;
                Log.i(TAG, "reconnect: try " + tries + " failed (" + (c > 0 ? "HTTP " + c : "connection") + "), next in "
                        + Math.max(0, EVERY_S - (SystemClock.elapsedRealtime() - lastTry) / 1000) + " s");
                return true;
            }
            if (!sawReady || lastRx0 == null || lastUrl == null) return false;   // never played: as before
            start(c > 0 ? PROVIDER : CONNECTION, c);
            return true;
        }

        static void start(int k, int c) {
            active = true; kind = k; code = c; tries = 0; gen++;
            url = lastUrl; t0 = SystemClock.elapsedRealtime();
            MAIN.removeCallbacks(STALL_NOTE); MAIN.removeCallbacks(STALL); stallNote = false;
            AutoRecover.cancel();
            keepPicture(player, true);
            Log.i(TAG, "reconnect: the picture stopped (" + (k == PROVIDER ? "provider answered HTTP " + c : k == CONNECTION ? "connection lost" : "stuck buffering")
                    + ") - fresh link now, then every " + EVERY_S + " s for " + MAX_S + " s");
            // the video goes black on Fire TV as soon as the stream fails (the decoder is released before we are
            // told): show the copy taken while it played (at most 2 s old); without one, try to copy it now
            View sv = surfaceOf(player);
            if (lastGood != null && sv != null && SystemClock.elapsedRealtime() - lastGoodAt < 10000 && !isBlack(lastGood)) {
                showStill(sv, lastGood);
                attempt();
            } else {
                snapshot(player, new Runnable() { @Override public void run() { attempt(); } });
            }
        }

        // a small copy of the playing picture every 2 s, kept for the moment the stream fails
        static Bitmap bufA, bufB, lastGood;
        static long lastGoodAt;
        static boolean copying;
        static final Runnable FRAME = new Runnable() {
            @Override
            public void run() {
                if (lastState != 3 || active || player == null) return;   // only while a channel plays
                MAIN.postDelayed(this, 2000);
                if (copying || Build.VERSION.SDK_INT < 24) return;
                final View v = surfaceOf(player);
                if (!(v instanceof SurfaceView) || v.getWidth() <= 0 || v.getHeight() <= 0) return;
                try {
                    float k = Math.min(1f, 960f / v.getWidth());
                    int bw = Math.max(1, (int) (v.getWidth() * k)), bh = Math.max(1, (int) (v.getHeight() * k));
                    Bitmap b = lastGood == bufA ? bufB : bufA;
                    if (b == null || b.getWidth() != bw || b.getHeight() != bh) {
                        b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                        if (lastGood == bufA) bufB = b; else bufA = b;
                    }
                    final Bitmap dst = b;
                    copying = true;
                    PixelCopy.request((SurfaceView) v, dst, new PixelCopy.OnPixelCopyFinishedListener() {
                        @Override
                        public void onPixelCopyFinished(int r) {
                            copying = false;
                            if (r == 0 && lastState == 3 && !active && still == null) { lastGood = dst; lastGoodAt = SystemClock.elapsedRealtime(); }
                        }
                    }, MAIN);
                } catch (Throwable t) {
                    copying = false;
                    Log.w(TAG, "reconnect: frame copy failed", t);
                }
            }
        };

        static View surfaceOf(Object w) {
            try {
                Object pv = field(w, "a");
                if (pv instanceof PlayerView) return ((PlayerView) pv).getVideoSurfaceView();
            } catch (Throwable t) { }
            return null;
        }

        // ------------------------------------------------ the kept picture: a copy of the last frame over the video
        static ImageView still;
        static final Runnable HIDE_STILL = new Runnable() { @Override public void run() { hideStill(); } };

        /** Copies what the video surface shows now (async, at most 0.4 s), then runs next. */
        static void snapshot(Object w, final Runnable next) {
            final View v = surfaceOf(w);
            if (v == null || v.getWidth() <= 0 || v.getHeight() <= 0) { next.run(); return; }
            try {
                if (v instanceof TextureView) { showStill(v, ((TextureView) v).getBitmap()); next.run(); return; }
                if (v instanceof SurfaceView && Build.VERSION.SDK_INT >= 24) {
                    float k = Math.min(1f, 1280f / v.getWidth());          // at most 1280 px wide: ~3.7 MB
                    final Bitmap b = Bitmap.createBitmap(Math.max(1, (int) (v.getWidth() * k)), Math.max(1, (int) (v.getHeight() * k)), Bitmap.Config.ARGB_8888);
                    final boolean[] done = { false };
                    final Runnable go = new Runnable() {
                        @Override
                        public void run() { if (done[0]) return; done[0] = true; next.run(); }
                    };
                    PixelCopy.request((SurfaceView) v, b, new PixelCopy.OnPixelCopyFinishedListener() {
                        @Override
                        public void onPixelCopyFinished(int r) {
                            if (r == 0 && !done[0] && active) showStill(v, b);
                            else Log.i(TAG, "reconnect: picture copy " + (r == 0 ? "too late" : "failed (" + r + ")"));
                            go.run();
                        }
                    }, MAIN);
                    MAIN.postDelayed(go, 400);
                    return;
                }
            } catch (Throwable t) {
                Log.w(TAG, "reconnect: picture copy failed", t);
            }
            next.run();
        }

        static void showStill(View v, Bitmap b) {
            if (b == null) return;
            if (isBlack(b)) { Log.i(TAG, "reconnect: the picture was already black, nothing to keep"); return; }
            hideStill();
            ViewParent p = v.getParent();
            if (!(p instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) p;
            ImageView iv = new ImageView(v.getContext());
            iv.setScaleType(ImageView.ScaleType.FIT_XY);
            iv.setImageBitmap(b);
            g.addView(iv, g.indexOfChild(v) + 1, new ViewGroup.LayoutParams(-1, -1));   // right above the video
            still = iv;
            Log.i(TAG, "reconnect: last picture kept on screen (" + b.getWidth() + "x" + b.getHeight() + ")");
        }

        static void hideStill() {
            MAIN.removeCallbacks(HIDE_STILL);
            ImageView iv = still;
            still = null;
            if (iv == null) return;
            try {
                ViewParent p = iv.getParent();
                if (p instanceof ViewGroup) ((ViewGroup) p).removeView(iv);
            } catch (Throwable t) { }
        }

        static boolean isBlack(Bitmap b) {
            int w = b.getWidth(), h = b.getHeight(), max = 0;
            for (int x = 0; x < 8; x++) for (int y = 0; y < 6; y++) {
                int c = b.getPixel((int) ((x + 0.5f) * w / 8), (int) ((y + 0.5f) * h / 6));
                int l = (((c >> 16) & 255) * 3 + ((c >> 8) & 255) * 6 + (c & 255)) / 10;
                if (l > max) max = l;
            }
            return max < 16;
        }

        static void attempt() {
            if (!active) return;
            tries++;
            lastTry = SystemClock.elapsedRealtime();
            show();
            token = gen + "." + tries;
            Log.i(TAG, "reconnect: try " + tries + "/" + TRIES + " - asking for a fresh link");
            Favs.js("window.DfxFavs&&DfxFavs.freshLink?DfxFavs.freshLink(" + Favs.jsString(url) + "," + Favs.jsString(token)
                    + "):(window.DfxFav&&DfxFav.freshUrl(" + Favs.jsString(token) + ",''))");
            MAIN.removeCallbacks(NOANSWER);
            MAIN.postDelayed(NOANSWER, 2500);   // no answer from the page: reopen the same link
            MAIN.removeCallbacks(TICK);
            MAIN.postDelayed(TICK, 1000);
        }

        /** favs.js answered (any thread). */
        static void fresh(final String tok, final String u) {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    if (!active || token == null || !token.equals(tok)) return;
                    token = null;
                    MAIN.removeCallbacks(NOANSWER);
                    boolean got = u != null && u.startsWith("http");
                    Log.i(TAG, "reconnect: " + (got ? (u.equals(url) ? "the page gave the same link" : "fresh link from the provider") : "no fresh link - reopening the same link"));
                    play(got ? u : url);
                }
            });
        }

        static void play(String u) {
            busy = true;
            try {
                FrameRate.generation++;
                lastUrl = u;
                Object n = field(lastRx0, "n");
                if (n instanceof fp1) ((fp1) n).i(u);
                lastRx0.F();
            } catch (Throwable t) {
                Log.w(TAG, "reconnect: reopening failed", t);
            } finally {
                busy = false;
            }
        }

        @Override
        public void run() {
            if (what == 1) {        // buffering for 2 s: say we are waiting
                if (active || lastState == 3 || stallUrl == null || !stallUrl.equals(lastUrl)) return;
                stallNote = true;
                Favs.note("Imaginea s-a oprit: transmisia întârzie.\nAștept semnalul…\n\nThe picture paused: the broadcast is delayed.\nWaiting for the signal…", 0);
                Log.i(TAG, "reconnect: buffering for 2 s, waiting");
                return;
            }
            if (what == 2) {        // still buffering after 6 s: treat it as stuck
                if (active || lastState == 3 || stallUrl == null || !stallUrl.equals(lastUrl)) return;
                start(STUCK, 0);
                return;
            }
            if (what == 3) {        // favs.js did not answer in time
                if (!active || token == null) return;
                token = null;
                Log.i(TAG, "reconnect: no answer from the page - reopening the same link");
                play(url);
                return;
            }
            if (!active) return;    // TICK: once a second
            long now = SystemClock.elapsedRealtime();
            if (now - t0 >= MAX_S * 1000L) { giveUp(); return; }
            if (now - lastTry >= EVERY_S * 1000L) { attempt(); return; }
            show();
            MAIN.postDelayed(this, 1000);
        }

        static void show() {
            long next = Math.max(1, EVERY_S - (SystemClock.elapsedRealtime() - lastTry) / 1000);
            String ro, en;
            if (kind == PROVIDER) { ro = "Furnizorul a întrerupt transmisia pentru câteva clipe."; en = "The TV provider briefly interrupted the broadcast."; }
            else if (kind == CONNECTION) { ro = "Legătura cu furnizorul s-a întrerupt."; en = "The connection to the TV provider dropped."; }
            else { ro = "Transmisia s-a blocat."; en = "The broadcast got stuck."; }
            boolean last = tries >= TRIES;
            Favs.note("Imaginea s-a oprit. " + ro + "\nReconectez… încercarea " + tries + " din " + TRIES + (last ? "" : " · următoarea în " + next + " s")
                    + "\n\nThe picture paused. " + en + "\nReconnecting… attempt " + tries + " of " + TRIES + (last ? "" : " · next in " + next + " s"), 0);
        }

        static void recovered() {
            long s = (SystemClock.elapsedRealtime() - t0 + 500) / 1000;
            Log.i(TAG, "reconnect: playing again after " + s + " s, " + tries + " tries");
            stop();
            MAIN.postDelayed(HIDE_STILL, 600);   // the live picture is drawn by then
            Favs.note("Transmisia a revenit.\n\nThe broadcast is back.", 2500);
        }

        static void giveUp() {
            Log.i(TAG, "reconnect: gave up after " + MAX_S + " s, " + tries + " tries - the error goes to the portal");
            int c = code;
            stop();
            sawReady = false;
            hideStill();
            keepPicture(player, false);
            Favs.note("Nu am putut relua transmisia timp de un minut.\nÎncearcă alt canal sau revino mai târziu.\n\nThe broadcast could not be resumed for a minute.\nTry another channel or come back later.", 10000);
            Favs.js("window.onVideoError&&onVideoError(" + Favs.jsString(c > 0 ? String.valueOf(c) : "error") + ")");
        }

        static void stop() {
            active = false; token = null;
            MAIN.removeCallbacks(TICK); MAIN.removeCallbacks(NOANSWER); MAIN.removeCallbacks(STALL_NOTE); MAIN.removeCallbacks(STALL);
        }

        static void cancel(String why) {
            if (!active && !stallNote) return;
            Log.i(TAG, "reconnect: cancelled (" + why + ")");
            stop();
            stallNote = false;
            hideStill();
            Favs.hideNote();
        }

        /** The portal starts a channel (rx0$c.b): a new channel or the same one again. */
        static void channelChanged(rx0 r, String u) {
            MAIN.removeCallbacks(STALL_NOTE); MAIN.removeCallbacks(STALL);
            if (active || stallNote) cancel("another channel");
            sawReady = false;
            lastGood = null;
            Object n = field(r, "n");
            if (n != null) keepPicture(n, false);   // a new channel starts from black, as before
        }

        static void stopped() {
            if (busy) return;
            MAIN.removeCallbacks(STALL_NOTE); MAIN.removeCallbacks(STALL);
            if (active || stallNote) cancel("playback stopped");
            sawReady = false;
            lastGood = null;
            MAIN.removeCallbacks(FRAME);
        }

        static void keepPicture(Object w, boolean on) {
            try {
                Object pv = field(w, "a");
                if (pv instanceof PlayerView) ((PlayerView) pv).setKeepContentOnPlayerReset(on);
            } catch (Throwable t) {
                Log.w(TAG, "keep picture failed", t);
            }
        }

        static int httpCode(e00 e) {
            for (Throwable t = e.getCause(); t != null; t = t.getCause()) {
                if (t.getClass().getName().equals("v90$e")) {
                    Object c = field(t, "i");
                    return c instanceof Integer ? (Integer) c : 1;
                }
                if (t.getCause() == t) break;
            }
            return 0;
        }
    }

    // ---------------------------------------------------------------- VLC fallback

    private static String formatProblem(e00 e) {
        if (e.g == 1) return "decoder/renderer error: " + e.getMessage();   // TYPE_RENDERER
        if (e.g != 0) return null;                                          // only TYPE_SOURCE below
        for (Throwable t = e.getCause(); t != null; t = t.getCause()) {
            if (t instanceof aw0) return "stream format error: " + t.getMessage();  // ParserException
            if (t.getCause() == t) break;
        }
        return null;    // network / HTTP errors: auto-reconnect and the portal handle those
    }

    private static boolean toVlc(String why) {
        if (onVlcFallback || lastRx0 == null || lastUrl == null) return false;
        onVlcFallback = true;
        final rx0 r = lastRx0;
        final String url = lastUrl;
        Log.i(TAG, "ExoPlayer can't play this channel (" + why + ") - switching to VLC");
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    AutoRecover.cancel();
                    FrameRate.generation++;
                    r.B("libvlc_mediacodec");
                    Object n = field(r, "n");
                    if (n instanceof fp1) ((fp1) n).i(url);
                    r.F();
                } catch (Throwable t) {
                    Log.w(TAG, "switch to VLC failed", t);
                }
            }
        });
        return true;
    }

    /** Logs every audio, video and text track ExoPlayer found, with its support level (4 = playable). */
    private static void logTracks(c.a info) {
        for (int r = 0; r < info.c(); r++) {
            int type = info.d(r);
            if (type < 1 || type > 3) continue;
            TrackGroupArray ga = info.e(r);
            for (int g = 0; g < ga.g; g++) {
                TrackGroup tg = ga.b(g);
                for (int t = 0; t < tg.g; t++) {
                    Format f = tg.b(t);
                    Log.i(TAG, "track " + (type == 1 ? "audio" : type == 2 ? "video" : "text") + " r" + r + "/g" + g + "/t" + t
                            + ": " + f.r + (type == 1 ? ", " + f.E + " ch, " + f.F + " Hz" : "") + ", lang=" + f.i
                            + ", support=" + info.f(r, g, t));
                }
            }
        }
    }

    /** True (and VLC takes over) if the stream has audio or video that ExoPlayer can't play at all. */
    private static boolean unplayable(c.a info) {
        int[] groups = new int[4], handled = new int[4];
        for (int r = 0; r < info.c(); r++) {
            int type = info.d(r);
            if (type != 1 && type != 2) continue;
            TrackGroupArray ga = info.e(r);
            for (int g = 0; g < ga.g; g++) {
                groups[type]++;
                TrackGroup tg = ga.b(g);
                for (int t = 0; t < tg.g; t++) if (info.f(r, g, t) == 4) { handled[type]++; break; }
            }
        }
        if (groups[2] > 0 && handled[2] == 0) return toVlc("no playable video track");
        if (groups[1] > 0 && handled[1] == 0) return toVlc("no playable audio track");
        return false;
    }

    // ---------------------------------------------------------------- audio track choice

    /** Waits (up to ~6 s) until the playing audio format and the tracks' channel counts are known. */
    private static final class Audio implements Runnable {
        private final Context ctx;
        private final wa1 x;
        private final DefaultTrackSelector ts;
        private final c.a info;
        private final int gen;
        private int tries;

        Audio(Context ctx, wa1 x, DefaultTrackSelector ts, c.a info, int gen) {
            this.ctx = ctx; this.x = x; this.ts = ts; this.info = info; this.gen = gen;
        }

        @Override
        public void run() {
            try {
                if (gen != FrameRate.generation || ts.g() != info) return;     // newer channel or re-selection
                int handled = 0, unknown = 0;
                for (int r = 0; r < info.c(); r++) {
                    if (info.d(r) != 1) continue;
                    TrackGroupArray ga = info.e(r);
                    for (int g = 0; g < ga.g; g++) {
                        TrackGroup tg = ga.b(g);
                        for (int t = 0; t < tg.g; t++) {
                            if (info.f(r, g, t) != 4) continue;
                            handled++;
                            if (tg.b(t).E <= 0) unknown++;
                        }
                    }
                }
                if (handled <= 1) return;                                       // nothing to choose
                boolean ready = field(x, "u") != null && unknown == 0;
                if (!ready && ++tries < 6) { MAIN.postDelayed(this, 1000); return; }
                chooseAudio(ctx, x, ts, info);
            } catch (Throwable t) {
                Log.w(TAG, "audio track choice failed", t);
            }
        }
    }

    private static void chooseAudio(Context ctx, wa1 x, DefaultTrackSelector ts, c.a info) {
        Caps caps = Caps.read(ctx);
        Format cur = (Format) field(x, "u");
        String base = cur == null ? null : lang(cur.i);
        Log.i(TAG, "audio output: " + caps);

        int bestR = -1, bestG = -1, bestT = -1, curR = -1;
        int[] bestKey = null, curKey = null;
        for (int r = 0; r < info.c(); r++) {
            if (info.d(r) != 1) continue;
            TrackGroupArray ga = info.e(r);
            for (int g = 0; g < ga.g; g++) {
                TrackGroup tg = ga.b(g);
                for (int t = 0; t < tg.g; t++) {
                    Format f = tg.b(t);
                    int support = info.f(r, g, t);
                    boolean isCur = cur != null && (f == cur || (f.g != null && f.g.equals(cur.g)));
                    int[] key = caps.score(f, isCur);
                    boolean ok = support == 4 && (base == null || compatible(f, base));
                    Log.i(TAG, "audio track r" + r + "/g" + g + "/t" + t + ": " + f.r + ", " + f.E + " ch, " + f.F
                            + " Hz, lang=" + f.i + ", support=" + support + (isCur ? "  <- playing" : "")
                            + (support == 4 ? " -> reaches the speakers as " + key[0] + " ch" + (key[2] == 1 ? " (passthrough)" : "") : ""));
                    if (isCur) { curR = r; curKey = key; }
                    if (!ok) continue;
                    if (bestKey == null || greater(key, bestKey)) { bestKey = key; bestR = r; bestG = g; bestT = t; }
                }
            }
        }
        if (bestKey == null) return;
        if (curKey != null && bestKey[3] == 1) { Log.i(TAG, "audio: keeping the playing track (best for this output)"); return; }
        DefaultTrackSelector.Parameters params = ts.v();
        for (int r = 0; r < info.c(); r++) {
            if (info.d(r) == 1 && params.u(r, info.e(r)) != null) { Log.i(TAG, "audio: a track was chosen in the menu - keeping it"); return; }
        }
        DefaultTrackSelector.d b = params.r();
        for (int r = 0; r < info.c(); r++) {
            if (info.d(r) != 1 || info.e(r).g == 0) continue;
            b.e(r);
            b.m(r, r != bestR);     // only one audio renderer may play
        }
        b.n(bestR, info.e(bestR), new DefaultTrackSelector.SelectionOverride(bestG, new int[]{bestT}));
        ts.N(b);
        Log.i(TAG, "audio: switched to track r" + bestR + "/g" + bestG + "/t" + bestT + " (" + bestKey[0] + " ch to the speakers)");
    }

    /** Lexicographic comparison of score keys. */
    private static boolean greater(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return a[i] > b[i];
        return false;
    }

    private static boolean compatible(Format f, String base) {
        String l = lang(f.i);
        return l.length() == 0 || base.length() == 0 || l.equals(base);
    }

    private static String lang(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase();
        return s.equals("und") ? "" : s;
    }

    /** What the connected audio output accepts. */
    static final class Caps {
        int maxPcm = 2;
        boolean passthrough = true;
        final HashSet<Integer> enc = new HashSet<Integer>();
        String src = "default";

        static Caps read(Context ctx) {
            Caps c = new Caps();
            try {
                Intent i = ctx.registerReceiver(null, new IntentFilter("android.media.action.HDMI_AUDIO_PLUG"));
                if (i != null && i.getIntExtra("android.media.extra.AUDIO_PLUG_STATE", 0) == 1) {
                    int[] e = i.getIntArrayExtra("android.media.extra.ENCODINGS");
                    if (e != null) for (int v : e) c.enc.add(v);
                    c.maxPcm = Math.max(c.maxPcm, i.getIntExtra("android.media.extra.MAX_CHANNEL_COUNT", 2));
                    c.src = "HDMI";
                }
            } catch (Throwable ignored) { }
            try {
                if (Build.VERSION.SDK_INT >= 23) {
                    AudioManager am = (AudioManager) ctx.getSystemService("audio");
                    for (AudioDeviceInfo d : am.getDevices(2 /* outputs */)) {
                        int t = d.getType();
                        if (t != 9 && t != 10 && t != 29 && t != 13) continue;   // HDMI, HDMI ARC, HDMI eARC, digital line
                        for (int ch : d.getChannelCounts()) c.maxPcm = Math.max(c.maxPcm, ch);
                        for (int e : d.getEncodings()) c.enc.add(e);
                        c.src = "HDMI device";
                    }
                }
            } catch (Throwable ignored) { }
            try {
                // Android TV / Fire TV "Surround sound": 1 = never (stereo only).
                if (Settings.Global.getInt(ctx.getContentResolver(), "encoded_surround_output", 0) == 1) {
                    c.passthrough = false;
                    c.maxPcm = 2;
                    c.src += ", surround off";
                }
            } catch (Throwable ignored) { }
            return c;
        }

        static int encoding(String mime) {
            if (mime == null) return 0;
            if (mime.equals("audio/ac3")) return 5;
            if (mime.equals("audio/eac3")) return 6;
            if (mime.equals("audio/eac3-joc")) return 18;
            if (mime.equals("audio/vnd.dts")) return 7;
            if (mime.equals("audio/vnd.dts.hd")) return 8;
            if (mime.equals("audio/true-hd")) return 14;
            if (mime.equals("audio/ac4")) return 17;
            return 0;
        }

        /** {channels reaching the speakers, plays natively without downmix, passthrough, is playing}. */
        int[] score(Format f, boolean isCur) {
            int ch = f.E > 0 ? f.E : 2;
            int e = encoding(f.r);
            boolean pass = passthrough && e != 0 && (enc.contains(e) || (e == 18 && enc.contains(6)));
            int eff = pass ? ch : Math.min(ch, maxPcm);
            boolean fits = pass || ch <= maxPcm;
            return new int[]{eff, fits ? 1 : 0, pass ? 1 : 0, isCur ? 1 : 0};
        }

        @Override
        public String toString() {
            Integer[] e = enc.toArray(new Integer[0]);
            Arrays.sort(e);
            return "up to " + maxPcm + " ch PCM, passthrough " + (passthrough ? Arrays.toString(e) : "off")
                    + " (" + src + "; 5=AC-3, 6=E-AC-3, 7=DTS, 8=DTS-HD, 14=TrueHD, 17=AC-4, 18=E-AC-3 JOC)";
        }
    }

    // ---------------------------------------------------------------- frame rate (ExoPlayer path)

    /**
     * fix12: the exact frame rate from the video frames' presentation timestamps. Plugged into ExoPlayer's own
     * frame-metadata listener (wa1.g = wa1$d, field g: the app-level VideoFrameMetadataListener), so the video
     * renderer reports every frame it releases. The longest steady run of at least 60 frames gives
     * (frames - 1) / (last - first timestamp): 41 708 us per frame = 23.976, 41 667 us = 24.
     */
    static final class Pts implements zo1 {
        private static final int MAX = 240;
        private final Object comp;
        private final Field slot;
        private final Object prev;
        private final long[] t = new long[MAX];
        private int n;

        private Pts(Object comp, Field slot, Object prev) { this.comp = comp; this.slot = slot; this.prev = prev; }

        static Pts install(wa1 player) {
            try {
                Object comp = field(player, "g");
                if (comp == null) return null;
                Field f = null;
                for (Class<?> c = comp.getClass(); c != null && f == null; c = c.getSuperclass()) {
                    try { f = c.getDeclaredField("g"); } catch (NoSuchFieldException ignored) { }
                }
                if (f == null || !zo1.class.isAssignableFrom(f.getType())) return null;
                f.setAccessible(true);
                Object prev = f.get(comp);
                Pts p = new Pts(comp, f, prev);
                f.set(comp, p);
                return p;
            } catch (Throwable t) {
                Log.w(TAG, "frame timestamps unavailable", t);
                return null;
            }
        }

        void remove() {
            try { if (slot.get(comp) == this) slot.set(comp, prev); } catch (Throwable ignored) { }
        }

        @Override
        public void d(long pts, long releaseNs, Format format, MediaFormat mf) {
            synchronized (this) { if (n < MAX) t[n++] = pts; }
            if (prev instanceof zo1) ((zo1) prev).d(pts, releaseNs, format, mf);
        }

        /** Frames per second from the longest steady run, or 0 if there isn't one of 60+ frames yet. */
        synchronized float rate() {
            if (n < 61) return 0f;
            long[] d = new long[n - 1];
            for (int i = 1; i < n; i++) d[i - 1] = t[i] - t[i - 1];
            long[] s = Arrays.copyOf(d, d.length);
            Arrays.sort(s);
            long med = s[s.length / 2];
            if (med <= 0) return 0f;
            int bestStart = 0, bestLen = 0, start = 0;
            for (int i = 0; i <= d.length; i++) {
                boolean ok = i < d.length && d[i] > med / 2 && d[i] < med * 3 / 2;   // no gap, jump or repeat
                if (!ok) {
                    if (i - start > bestLen) { bestLen = i - start; bestStart = start; }
                    start = i + 1;
                }
            }
            if (bestLen < 60) return 0f;
            long span = t[bestStart + bestLen] - t[bestStart];
            return span > 0 ? bestLen * 1000000f / span : 0f;
        }
    }

    private static final class Fps implements Runnable {
        private final SurfaceView view;
        private final wa1 player;
        private final int gen;
        private int tries;
        private long t0;
        private int frames0 = -1;

        Fps(SurfaceView view, wa1 player, int gen) {
            this.view = view;
            this.player = player;
            this.gen = gen;
        }

        void post(long ms) { MAIN.postDelayed(this, ms); }

        private Pts pts;
        private int ptsWait;

        @Override
        public void run() {
            try {
                if (gen != FrameRate.generation) { if (pts != null) pts.remove(); return; }
                // fix12: the exact rate from the frame timestamps first (keeps 23.976/24, 29.97/30 apart);
                // the stream info or a frame count only if that gives nothing within ~8 s
                if (ptsWait >= 0) {
                    if (pts == null) pts = Pts.install(player);
                    float exact = pts != null ? pts.rate() : 0f;
                    if (exact > 0f) {
                        pts.remove();
                        ptsWait = -1;
                        float fps = FrameRate.snapExact(exact);
                        Log.i(TAG, "frame rate " + exact + " fps from the frame timestamps (ExoPlayer)" + (fps > 0f ? " -> " + fps : " - not a standard rate"));
                        if (fps > 0f) { FrameRate.apply(view, fps); return; }
                    } else if (pts != null && ++ptsWait < 16) {
                        post(500);
                        return;
                    } else {
                        if (pts != null) { pts.remove(); Log.i(TAG, "frame timestamps gave no steady rate"); }
                        ptsWait = -1;
                    }
                }
                Format vf = (Format) field(player, "t");
                if (vf != null && vf.y >= 10f && vf.y <= 125f) {
                    Log.i(TAG, "frame rate " + vf.y + " fps (stream info, ExoPlayer)");
                    FrameRate.apply(view, vf.y);
                    return;
                }
                uq c = (uq) field(player, "F");
                if (c != null) {
                    int frames = c.e + c.f + c.g;      // rendered + skipped + dropped
                    long now = SystemClock.elapsedRealtime();
                    if (frames0 < 0 || frames < frames0) {
                        frames0 = frames;
                        t0 = now;
                    } else if (now - t0 >= 3000) {
                        float raw = (frames - frames0) * 1000f / (now - t0);
                        float fps = FrameRate.snap(raw);
                        Log.i(TAG, "measured " + raw + " fps over " + (now - t0) + " ms (ExoPlayer)");
                        if (fps > 0f) {
                            Log.i(TAG, "frame rate " + fps + " fps (measured)");
                            FrameRate.apply(view, fps);
                            return;
                        }
                        frames0 = frames;
                        t0 = now;
                    }
                }
                if (++tries < 12) post(1500);
                else Log.i(TAG, "frame rate unknown - display left as it is");
            } catch (Throwable t) {
                Log.w(TAG, "frame rate matching failed", t);
            }
        }
    }

    // ---------------------------------------------------------------- util

    static Object field(Object o, String name) {
        if (o == null) return null;
        for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
