package dinboxfix;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.util.Log;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import org.videolan.libvlc.interfaces.IMedia;

/**
 * Dinbox fix: match the TV's refresh rate to the stream's real frame rate (as decoded by libVLC).
 * 25/50 fps (PAL/SECAM regions) -> 50 Hz, 23.976/24 -> 23.976/24 Hz, 29.97/59.94 (NTSC) -> 59.94 Hz.
 *  - Android 11+ (Fire OS 8, Google TV): Surface.setFrameRate. The TV's own "match frame rate"
 *    setting still decides whether it switches.
 *  - Android 6-10 (Fire OS 6/7): picks a display mode with the same resolution whose refresh rate
 *    is an exact multiple of the frame rate, via the window's preferredDisplayModeId.
 *  - Older: nothing.
 */
public final class FrameRate {
    private static final String TAG = "DinboxFix";

    private FrameRate() {}

    public static void apply(SurfaceView view, IMedia.VideoTrack track) {
        try {
            if (view == null || track == null) return;
            if (track.frameRateNum <= 0 || track.frameRateDen <= 0) return;
            float fps = (float) track.frameRateNum / (float) track.frameRateDen;
            if (fps < 10f || fps > 125f) return;
            int sdk = Build.VERSION.SDK_INT;
            Log.i(TAG, "content frame rate " + fps + " fps (" + track.frameRateNum + "/" + track.frameRateDen + ")");

            if (sdk >= 30) {
                Surface s = view.getHolder().getSurface();
                if (s == null || !s.isValid()) return;
                if (sdk >= 31) s.setFrameRate(fps, 1 /* FIXED_SOURCE */, 1 /* CHANGE_FRAME_RATE_ALWAYS */);
                else s.setFrameRate(fps, 1 /* FIXED_SOURCE */);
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
                if (err > 0.0012f) continue;                 // 0.12%: 24 Hz is OK for 23.976, 24 is NOT OK for 25
                float score = (r >= 47f ? 0f : 10f) + mult + err * 100f;   // prefer >= 48 Hz, then lowest multiple, then exact
                if (score < bestScore) { bestScore = score; best = m; }
            }
            if (best == null) { Log.i(TAG, "no display mode matches " + fps + " fps"); return; }
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp.preferredDisplayModeId == best.getModeId()) return;
            lp.preferredDisplayModeId = best.getModeId();
            window.setAttributes(lp);
            Log.i(TAG, "display mode -> " + best.getPhysicalWidth() + "x" + best.getPhysicalHeight() + " @ " + best.getRefreshRate() + " Hz");
        } catch (Throwable t) {
            Log.w(TAG, "frame rate matching failed", t);
        }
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
