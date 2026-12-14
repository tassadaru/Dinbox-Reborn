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
 *  - Fire OS only (Android 6+): window preferredDisplayModeId (same resolution, refresh = exact
 *    multiple) - this is what Fire OS honours.
 * fix12: other Android TV boxes (Nvidia Shield, Xiaomi Mi Box, Google TV Streamer...) no longer get a forced
 * display mode: their own frame-rate setting decides (a box set to a fixed 50 Hz stays at 50 Hz, like the
 * native player). 23.976 and 24, 29.97 and 30, 59.94 and 60 are kept apart: a display mode must match the
 * exact rate (0.04 %), and ExoPlayer measures the exact rate from the frame timestamps (ExoPlay.Pts).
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
        if (!fireOs()) {   // Android TV / Google TV: the box's own frame-rate setting decides
            Log.i(TAG, "display mode left to the device's own frame-rate setting (not a Fire TV)");
            return;
        }
        if (sdk < 23) return;
        Activity activity = activity(view.getContext());
        if (activity == null) return;
        Window window = activity.getWindow();
        Display display = activity.getWindowManager().getDefaultDisplay();
        if (window == null || display == null) return;
        Display.Mode cur = display.getMode();
        Display.Mode best = null;
        float bestScore = Float.MAX_VALUE;
        for (Display.Mode m : display.getSupportedModes()) {
            if (m.getPhysicalWidth() != cur.getPhysicalWidth() || m.getPhysicalHeight() != cur.getPhysicalHeight()) continue;
            float r = m.getRefreshRate();
            float ratio = r / fps;
            int mult = Math.round(ratio);
            if (mult < 1 || mult > 4) continue;
            float err = Math.abs(ratio - mult) / mult;
            if (err > 0.0004f) continue;    // exact: 24 Hz is not used for 23.976, 60 Hz not for 59.94
            float score = (r >= 47f ? 0f : 10f) + mult + err * 100f;
            if (score < bestScore) { bestScore = score; best = m; }
        }
        if (best == null) { Log.i(TAG, "no display mode matches " + fps + " fps"); return; }
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp.preferredDisplayModeId == best.getModeId()) return;
        lp.preferredDisplayModeId = best.getModeId();
        window.setAttributes(lp);
        Log.i(TAG, "display mode -> " + best.getPhysicalWidth() + "x" + best.getPhysicalHeight() + " @ " + best.getRefreshRate() + " Hz");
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
