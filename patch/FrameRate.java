package dinboxfix;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import java.lang.reflect.Field;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.interfaces.IMedia;

/**
 * Dinbox fix: match the TV's refresh rate to the stream's real frame rate.
 *
 * Started on libVLC's Vout event. Over the first ~12 s it repeatedly
 *  1. re-reads the video track's frame rate from libVLC (clearing libVLC's Java track cache, because
 *     live TS/HLS streams only get a frame rate after decoding has started), and if the stream
 *     doesn't state one,
 *  2. measures it: decoded video frames over >= 2.5 s, snapped to 23.976 / 25 / 29.97 / 50 / 59.94.
 * 25/50 fps (PAL/SECAM) -> 50 Hz, 29.97/59.94 (NTSC) -> 59.94 Hz, 23.976/24 -> 24 Hz.
 *  - Android 11+: Surface.setFrameRate (the TV's own "match frame rate" setting decides), plus
 *  - Android 6+, every device: window preferredDisplayModeId (refresh = exact multiple; the best
 *    resolution among the exact modes, 15 Dec) - this is what Fire OS honours, and it switches Android TV
 *    boxes too. Fire OS hides film modes from apps unless "Match Original Frame Rate" is on; see
 *    tryHiddenFilmMode for the guarded attempt on the tested TV.
 * fix12: 23.976 and 24, 29.97 and 30, 59.94 and 60 are kept apart: a display mode must match the exact
 * rate (0.04 %), and ExoPlayer measures the exact rate from the frame timestamps (ExoPlay.Pts). Without an
 * exact mode the display is left as it is (a near miss like 24 Hz for 23.976 stutters).
 */
public final class FrameRate implements Runnable {
    private static final String TAG = "DinboxFix";
    private static final long[] DELAYS = {300, 700, 1000, 1500, 2000, 2500, 4000};   // cumulative ~12 s
    private static final float[] STANDARD = {23.976f, 25f, 29.97f, 50f, 59.94f};
    /** Exact broadcast and film rates; 23.976 vs 24 differ by 0.1 %. */
    private static final float[] EXACT = {23.976f, 24f, 25f, 29.97f, 30f, 50f, 59.94f, 60f};
    static int generation;    // shared with ExoPlay: a newer playback cancels pending work

    private final SurfaceView view;
    private final MediaPlayer player;
    private final int gen;
    private final Handler handler;
    private int step;
    private long t0;
    private int frames0 = -1;

    private FrameRate(SurfaceView view, MediaPlayer player, int gen) {
        this.view = view;
        this.player = player;
        this.gen = gen;
        this.handler = new Handler(Looper.getMainLooper());
    }

    /** Called (on the main thread) when libVLC starts a video output. */
    public static void start(SurfaceView view, MediaPlayer player) {
        try {
            if (view == null || player == null) return;
            generation++;
            FrameRate task = new FrameRate(view, player, generation);
            task.handler.postDelayed(task, DELAYS[0]);
        } catch (Throwable t) {
            Log.w(TAG, "frame rate matching failed", t);
        }
    }

    @Override
    public void run() {
        try {
            if (gen != generation || player.isReleased()) return;     // a newer playback started
            float fps = fromStream();
            String source = "stream info";
            if (fps <= 0f) { fps = measure(); source = "measured"; }
            if (fps > 0f) {
                Log.i(TAG, "frame rate " + fps + " fps (" + source + ")");
                apply(view, fps);
                return;
            }
            step++;
            if (step < DELAYS.length) handler.postDelayed(this, DELAYS[step]);
            else Log.i(TAG, "frame rate unknown - display left as it is");
        } catch (Throwable t) {
            Log.w(TAG, "frame rate matching failed", t);
        }
    }

    /** Frame rate stated by the stream, or 0. */
    private float fromStream() {
        IMedia media = player.getMedia();
        if (media == null) return 0f;
        try {
            clearTrackCache(media);
            IMedia.VideoTrack t = player.getCurrentVideoTrack();
            if (t != null && t.frameRateNum > 0 && t.frameRateDen > 0) {
                float fps = (float) t.frameRateNum / (float) t.frameRateDen;
                if (fps >= 10f && fps <= 125f) return fps;
            }
            return 0f;
        } finally {
            media.release();
        }
    }

    /** Decoded-frame rate over >= 2.5 s, snapped to a broadcast rate, or 0 if not known yet. */
    private float measure() {
        IMedia media = player.getMedia();
        if (media == null) return 0f;
        try {
            IMedia.Stats s = media.getStats();
            if (s == null) return 0f;
            int frames = s.decodedVideo > 0 ? s.decodedVideo : s.displayedPictures;
            long now = SystemClock.elapsedRealtime();
            if (frames0 < 0 || frames < frames0) { frames0 = frames; t0 = now; return 0f; }
            long dt = now - t0;
            if (dt < 2500) return 0f;
            float raw = (frames - frames0) * 1000f / dt;
            float best = 0f, bestErr = 1f;
            for (float c : STANDARD) {
                float err = Math.abs(raw - c) / c;
                if (err < bestErr) { bestErr = err; best = c; }
            }
            Log.i(TAG, "measured " + raw + " fps over " + dt + " ms");
            if (bestErr <= 0.06f) return best;
            frames0 = frames; t0 = now;     // irregular (buffering?) - measure again
            return 0f;
        } finally {
            media.release();
        }
    }

    /** Snaps a measured rate to a broadcast rate (within 6 %), or returns 0. */
    static float snap(float raw) {
        float best = 0f, bestErr = 1f;
        for (float c : STANDARD) {
            float err = Math.abs(raw - c) / c;
            if (err < bestErr) { bestErr = err; best = c; }
        }
        return bestErr <= 0.06f ? best : 0f;
    }

    /** A rate measured exactly (from timestamps) to a standard rate within 0.03 %, or 0. */
    static float snapExact(float raw) {
        for (float c : EXACT) if (Math.abs(raw - c) / c <= 0.0003f) return c;
        return 0f;
    }

    /** Fire TV (Fire OS honours preferredDisplayModeId and is set up for matching here). */
    static boolean fireOs() {
        String m = Build.MANUFACTURER;
        return m != null && m.toLowerCase().startsWith("amazon");
    }

    private static void clearTrackCache(IMedia media) {
        try {
            Object o = media;
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField("mNativeTracks");
                    f.setAccessible(true);
                    synchronized (media) { f.set(media, null); }
                    return;
                } catch (NoSuchFieldException ignored) { }
            }
        } catch (Throwable ignored) { }
    }

    static void apply(SurfaceView view, float fps) {
        int sdk = Build.VERSION.SDK_INT;
        if (sdk >= 30) {
            Surface s = view.getHolder().getSurface();
            if (s != null && s.isValid()) {
                if (sdk >= 31) s.setFrameRate(fps, 1 /* FIXED_SOURCE */, 1 /* CHANGE_FRAME_RATE_ALWAYS */);
                else s.setFrameRate(fps, 1 /* FIXED_SOURCE */);
                Log.i(TAG, "setFrameRate(" + fps + ")");
            }
            // Fire OS ignores setFrameRate; it honours the window's preferred display mode (Amazon's
            // documented HDMI mode-switch API), so request the matching mode as well.
        }
        if (sdk < 23) return;
        Activity activity = activity(view.getContext());
        if (activity == null) return;
        Window window = activity.getWindow();
        Display display = activity.getWindowManager().getDefaultDisplay();
        if (window == null || display == null) return;
        Display.Mode cur = null;
        try { cur = display.getMode(); } catch (Throwable ignored) { }
        Display.Mode[] modes = display.getSupportedModes();
        // Exact rate only (24 Hz is never used for 23.976, 60 Hz never for 59.94). Among the exact ones the
        // better resolution wins (user, 15 Dec: "switch to the better mode, resolution-wise"), then the
        // smoother multiple (50 Hz rather than 25 Hz for a 25 fps channel), then the current resolution.
        Display.Mode best = null;
        long bestPixels = -1;
        float bestScore = Float.MAX_VALUE;
        for (Display.Mode m : modes) {
            float r = m.getRefreshRate();
            float ratio = r / fps;
            int mult = Math.round(ratio);
            if (mult < 1 || mult > 4) continue;
            float err = Math.abs(ratio - mult) / mult;
            if (err > 0.0004f) continue;
            long pixels = (long) m.getPhysicalWidth() * m.getPhysicalHeight();
            boolean same = cur != null && m.getPhysicalWidth() == cur.getPhysicalWidth() && m.getPhysicalHeight() == cur.getPhysicalHeight();
            float score = (r >= 47f ? 0f : 10f) + mult + err * 100f + (same ? 0f : 0.5f);
            if (pixels > bestPixels || (pixels == bestPixels && score < bestScore)) { bestPixels = pixels; bestScore = score; best = m; }
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        if (best == null) {
            StringBuilder sb = new StringBuilder();
            for (Display.Mode m : modes)
                sb.append(' ').append(m.getModeId()).append('=').append(m.getPhysicalWidth()).append('x').append(m.getPhysicalHeight()).append('@').append(m.getRefreshRate());
            Log.i(TAG, "no display mode matches " + fps + " fps; current " + (cur == null ? "?" : cur.getModeId() + "=" + cur.getPhysicalWidth() + "x"
                    + cur.getPhysicalHeight() + "@" + cur.getRefreshRate()) + "; modes the app sees:" + sb);
            tryHiddenFilmMode(view, window, display, modes, fps);
            return;
        }
        if (lp.preferredDisplayModeId == best.getModeId()) return;
        lp.preferredDisplayModeId = best.getModeId();
        window.setAttributes(lp);
        Log.i(TAG, "display mode -> " + best.getPhysicalWidth() + "x" + best.getPhysicalHeight() + " @ " + best.getRefreshRate() + " Hz (mode " + best.getModeId() + ")");
    }

    /**
     * Fire OS with "Match Original Frame Rate" off hides the film modes (23.976/24/25/29.97 Hz) from apps
     * (getSupportedModes on the Fire TV Stick 4K + test TV: 1080p and 4K at 30/50/59.94/60 only, while the
     * system has 21 modes). Mode numbers are only meaningful for one TV's mode table, so this tries a hidden
     * mode ONLY when the visible table is exactly the one measured on that TV (ids 1,2,3,5,6,7,12,17), checks
     * 5 s later what the TV really runs, and goes straight back to the previous mode if it isn't the film's
     * exact rate; after one refusal it doesn't try again while the app runs.
     */
    private static final String KNOWN_TABLE = "1=1920x1080@60.0,2=1920x1080@59.94,3=3840x2160@59.94,5=3840x2160@50.0,6=3840x2160@60.0,7=3840x2160@30.0,12=1920x1080@50.0,17=1920x1080@30.0";
    private static boolean hiddenRefused;

    private static String table(Display.Mode[] modes) {
        java.util.TreeMap<Integer, String> t = new java.util.TreeMap<Integer, String>();
        for (Display.Mode m : modes)
            t.put(m.getModeId(), m.getModeId() + "=" + m.getPhysicalWidth() + "x" + m.getPhysicalHeight() + "@" + (Math.round(m.getRefreshRate() * 100f) / 100f));
        StringBuilder sb = new StringBuilder();
        for (String v : t.values()) { if (sb.length() > 0) sb.append(','); sb.append(v); }
        return sb.toString();
    }

    private static void tryHiddenFilmMode(SurfaceView view, final Window window, final Display display, Display.Mode[] modes, final float fps) {
        if (hiddenRefused) return;
        String t = table(modes);
        if (!KNOWN_TABLE.equals(t)) { Log.i(TAG, "film mode: this TV's mode table is not the tested one, staying"); return; }
        // Hidden ids on the tested TV (system list): 4K 8=29.97 9=25 10=24 11=23.976; 1080p 13=29.97 14=23.976 15=24 16=25.
        int id4k = 0, idHd = 0;
        if (Math.abs(fps - 23.976f) < 0.01f) { id4k = 11; idHd = 14; }
        else if (Math.abs(fps - 24f) < 0.01f) { id4k = 10; idHd = 15; }
        else if (Math.abs(fps - 25f) < 0.01f) { id4k = 9; idHd = 16; }
        else if (Math.abs(fps - 29.97f) < 0.01f) { id4k = 8; idHd = 13; }
        if (id4k == 0) return;
        final int want = id4k;                                   // the better resolution: 4K
        final WindowManager.LayoutParams lp = window.getAttributes();
        final int before = lp.preferredDisplayModeId;
        if (before == want) return;
        lp.preferredDisplayModeId = want;
        window.setAttributes(lp);
        Log.i(TAG, "film mode: asked for hidden mode " + want + " (3840x2160 @ " + fps + " Hz on the tested TV)");
        view.postDelayed(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                String now = "?";
                try {
                    Display.Mode m = display.getMode();
                    now = m.getModeId() + "=" + m.getPhysicalWidth() + "x" + m.getPhysicalHeight() + "@" + m.getRefreshRate();
                    ok = m.getModeId() == want && Math.abs(m.getRefreshRate() / fps - 1f) < 0.0004f;
                } catch (Throwable e) { now = String.valueOf(e); }
                if (ok) { Log.i(TAG, "film mode: TV is at " + now + " as asked"); return; }
                hiddenRefused = true;
                try {
                    WindowManager.LayoutParams back = window.getAttributes();
                    back.preferredDisplayModeId = before;
                    window.setAttributes(back);
                } catch (Throwable ignored) { }
                Log.i(TAG, "film mode: not accepted (TV at " + now + "), back to the previous mode; not trying again this session");
            }
        }, 5000);
    }

    private static Activity activity(Context c) {
        for (int i = 0; i < 10 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (!(c instanceof ContextWrapper)) return null;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
