package dinboxfix;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.PlayerView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.videolan.libvlc.MediaPlayer;

/**
 * Dinbox fix (fix10): one aspect-ratio setting that works the same with ExoPlayer and VLC.
 *
 * Before: each player had its own list of modes (ExoPlayer: fit/zoom/fill/fixed height/fixed
 * width; VLC: zoom/fill/fit/16:9/4:3), a mode one player didn't know silently became "fill",
 * the choice was forgotten at every channel change (the player is recreated), VLC forced 16:9 on
 * every new surface, and VLC's options stacked (zoom kept its 2x scale when an aspect was chosen).
 *
 * Now both players offer the same five modes. The shape is set by sizing the video view inside its
 * container (both players draw the video to fill their view), so a mode always replaces the
 * previous one. The choice is kept for the session and saved for the next start.
 *   RESIZE_MODE_FIT        Original shape, black bars where needed - the default
 *   RESIZE_MODE_ZOOM       Fills the screen without distortion (edges cropped); if the picture
 *                          already fills it, zooms in by 4/3 (e.g. for 4:3 shows inside a 16:9 frame)
 *   RESIZE_MODE_FILL       Stretches to the screen (distorts) - Dinbox's old default
 *   RESIZE_MODE_16_9       Picture forced to 16:9
 *   RESIZE_MODE_FIXED_4_3  Picture forced to 4:3 (bars left and right)
 */
public final class Aspect {
    private static final String TAG = "DinboxFix";
    public static final String FIT = "RESIZE_MODE_FIT", ZOOM = "RESIZE_MODE_ZOOM", FILL = "RESIZE_MODE_FILL",
            R16_9 = "RESIZE_MODE_16_9", R4_3 = "RESIZE_MODE_FIXED_4_3";
    private static final String PREFS = "dinboxfix", KEY = "aspect_mode_v2";   // v2: default is now Fit
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static String current;          // the user's choice (null = not loaded yet)

    private Aspect() { }

    /** The list every player reports to the portal. */
    public static String[] modes() {
        return new String[]{FIT, ZOOM, FILL, R16_9, R4_3};
    }

    /** Maps any name the portal may send (incl. old ExoPlayer ones) to one of the five modes. */
    public static String normalize(String m) {
        if (m == null) return FIT;
        if (m.equals(FIT) || m.equals(ZOOM) || m.equals(FILL) || m.equals(R16_9) || m.equals(R4_3)) return m;
        if (m.equals("RESIZE_MODE_FIXED_WIDTH") || m.equals("RESIZE_MODE_FIXED_HEIGHT")) return FIT;
        if (m.equals("RESIZE_MODE_4_3")) return R4_3;
        return FIT;
    }

    /** rx0 constructor: the mode a new session starts with: the saved choice, else Fit (Dinbox used Fill). */
    public static String initial(String ignoredDinboxDefault) {
        String saved = load();
        return saved != null ? saved : FIT;
    }

    /** rx0.E: the user (portal) chose a mode. Returns the normalized mode to store and apply. */
    public static String choose(String m) {
        String n = normalize(m);
        current = n;
        save(n);
        Log.i(TAG, "aspect: " + m + (n.equals(m) ? "" : " -> " + n));
        return n;
    }

    /** fp1.c() of both players: the mode to show as selected. */
    public static String current() {
        if (current == null) current = initial(null);
        return current;
    }

    // ---------------------------------------------------------------- layout (both players)
    //
    // Both players draw the video so that it fills its view (ExoPlayer: the AspectRatioFrameLayout in
    // RESIZE_MODE_FILL; VLC: the SurfaceView, since Dinbox registers VLC's layout callback and then
    // has to size the surface itself). So the picture shape is set by sizing that view inside its
    // container: the full screen, or Dinbox's small preview window.

    private static String exoMode, vlcMode;          // mode applied to each player (preview = FILL)
    private static float exoVideoRatio, vlcVideoRatio; // the video's own display ratio (incl. pixel aspect)
    private static final float ZOOM_IN = 4f / 3f;     // extra zoom when the picture already fills the screen

    /** Picture size {w, h} for a container pw x ph, video display ratio va (0 = unknown) and mode m. */
    static int[] rect(int pw, int ph, float va, String m) {
        if (m.equals(FILL) || pw <= 0 || ph <= 0) return new int[]{-1, -1};          // match parent
        float pa = (float) pw / ph;
        float ta = m.equals(R16_9) ? 16f / 9f : m.equals(R4_3) ? 4f / 3f : va;
        if (ta <= 0f) return new int[]{-1, -1};
        int w, h;
        boolean cover = m.equals(ZOOM);
        if ((pa > ta) != cover) { h = ph; w = Math.round(ph * ta); } else { w = pw; h = Math.round(pw / ta); }
        if (cover && Math.abs(ta - pa) / pa < 0.03f) {    // already fills the screen: zoom in (crops all sides)
            w = Math.round(pw * ZOOM_IN);
            h = Math.round(ph * ZOOM_IN);
        }
        return new int[]{w, h};
    }

    private static void layout(final View v, final float va, final String m, final Object vlcPlayer) {
        if (v == null || m == null) return;
        MAIN.post(new Runnable() {
            int tries;
            @Override
            public void run() {
                try {
                    Object parentObj = v.getParent();
                    if (!(parentObj instanceof View)) return;
                    View parent = (View) parentObj;
                    int pw = parent.getWidth(), ph = parent.getHeight();
                    if ((pw <= 0 || ph <= 0) && ++tries < 20) { MAIN.postDelayed(this, 100); return; }
                    int[] r = rect(pw, ph, va, m);
                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                    if (lp == null) return;
                    boolean changed = lp.width != r[0] || lp.height != r[1];
                    lp.width = r[0];
                    lp.height = r[1];
                    if (lp instanceof FrameLayout.LayoutParams && ((FrameLayout.LayoutParams) lp).gravity != 17) {
                        ((FrameLayout.LayoutParams) lp).gravity = 17;                // centre
                        changed = true;
                    }
                    if (changed) v.setLayoutParams(lp);
                    if (vlcPlayer != null) setVlcWindow(vlcPlayer, r[0] > 0 ? r[0] : pw, r[1] > 0 ? r[1] : ph);
                    Log.i(TAG, "aspect " + m + ": video " + (va > 0f ? String.format("%.3f", va) : "?") + ", area "
                            + pw + "x" + ph + " -> " + (r[0] < 0 ? "full area" : r[0] + "x" + r[1]) + (vlcPlayer != null ? " (VLC)" : " (ExoPlayer)"));
                } catch (Throwable t) {
                    Log.w(TAG, "aspect layout failed", t);
                }
            }
        });
    }

    // ---------------------------------------------------------------- ExoPlayer

    /** w10.b: Dinbox / the portal sets a mode on ExoPlayer. */
    public static String applyExo(Object w10, String mode) {
        String m = normalize(mode);
        exoMode = m;
        try {
            PlayerView pv = (PlayerView) field(w10, "a");
            if (pv != null) exoLayout(frameOf(pv));
        } catch (Throwable t) {
            Log.w(TAG, "aspect (ExoPlayer) failed", t);
        }
        return m;
    }

    /** AspectRatioFrameLayout.setAspectRatio: ExoPlayer reports the video's display ratio. */
    public static float ratio(Object frame, float videoRatio) {
        if (videoRatio > 0f && Math.abs(videoRatio - exoVideoRatio) > 0.0001f) {
            exoVideoRatio = videoRatio;
            if (frame instanceof AspectRatioFrameLayout) exoLayout((AspectRatioFrameLayout) frame);
        }
        return videoRatio;
    }

    private static void exoLayout(final AspectRatioFrameLayout frame) {
        if (frame == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    frame.setResizeMode(3);       // the frame fills the size we give it
                } catch (Throwable ignored) { }
            }
        });
        layout(frame, exoVideoRatio, exoMode != null ? exoMode : current(), null);
    }

    private static AspectRatioFrameLayout frameOf(PlayerView pv) {
        for (Class<?> k = pv.getClass(); k != null; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (AspectRatioFrameLayout.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        return (AspectRatioFrameLayout) f.get(pv);
                    } catch (Throwable ignored) { }
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- VLC

    /** zu1.b: Dinbox / the portal sets a mode on VLC. */
    public static String applyVlc(Object zu1, String mode) {
        String m = normalize(mode);
        vlcMode = m;
        try {
            MediaPlayer mp = (MediaPlayer) staticField(zu1.getClass(), "y");
            if (mp != null) {          // VLC must not scale on its own: the surface size does it
                mp.setScale(0f);
                mp.setAspectRatio(null);
            }
            layout((View) field(zu1, "a"), vlcVideoRatio, m, mp);
        } catch (Throwable t) {
            Log.w(TAG, "aspect (VLC) failed", t);
        }
        return m;
    }

    /** zu1.onNewVideoLayout: VLC reports the video size (Dinbox ignored this, so nothing was sized). */
    public static void vlcLayout(Object zu1, Object vout, int width, int height, int visibleWidth, int visibleHeight, int sarNum, int sarDen) {
        try {
            int vw = visibleWidth > 0 ? visibleWidth : width, vh = visibleHeight > 0 ? visibleHeight : height;
            if (vw <= 0 || vh <= 0) return;
            double sar = (sarNum > 0 && sarDen > 0) ? (double) sarNum / sarDen : 1.0;
            vlcVideoRatio = (float) (vw * sar / vh);
            Object mp = staticField(zu1.getClass(), "y");
            layout((View) field(zu1, "a"), vlcVideoRatio, vlcMode != null ? vlcMode : current(), mp);
        } catch (Throwable t) {
            Log.w(TAG, "aspect (VLC layout) failed", t);
        }
    }

    /** zu1.onSurfacesCreated (Dinbox forced 16:9 here) and video ready. */
    public static void vlcRefresh(Object zu1) {
        applyVlc(zu1, vlcMode != null ? vlcMode : current());
    }

    private static void setVlcWindow(Object mp, int w, int h) {
        try {
            Object vout = mp.getClass().getMethod("getVLCVout").invoke(mp);
            Class.forName("org.videolan.libvlc.interfaces.IVLCVout").getMethod("setWindowSize", int.class, int.class).invoke(vout, w, h);
        } catch (Throwable ignored) { }
    }

    // ---------------------------------------------------------------- util

    private static Object field(Object o, String name) throws Exception {
        for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static Object staticField(Class<?> k, String name) throws Exception {
        Field f = k.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static Object prefs() throws Exception {
        Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        if (app == null) return null;
        Method m = Class.forName("android.content.Context").getMethod("getSharedPreferences", String.class, int.class);
        return m.invoke(app, PREFS, 0);
    }

    private static String load() {
        try {
            Object p = prefs();
            if (p == null) return null;
            String v = (String) Class.forName("android.content.SharedPreferences")
                    .getMethod("getString", String.class, String.class).invoke(p, KEY, null);
            return v == null ? null : normalize(v);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void save(String v) {
        try {
            Object p = prefs();
            if (p == null) return;
            Object e = Class.forName("android.content.SharedPreferences").getMethod("edit").invoke(p);
            Class<?> ed = Class.forName("android.content.SharedPreferences$Editor");
            ed.getMethod("putString", String.class, String.class).invoke(e, KEY, v);
            ed.getMethod("apply").invoke(e);
        } catch (Throwable ignored) { }
    }
}
