package dinboxfix;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.View;

/**
 * fix12 build 2060128: the small copy of the playing picture that the frozen-picture reconnect (ExoPlay.Reconnect)
 * shows when a stream stops.
 *
 * Copying the video surface costs nothing on most devices, but on some Fire TV smart TVs (Toshiba AFTBOXE1,
 * MediaTek/MStar video chip, seen 15 Dec 2026) the copy is taken through the TV's video chip and holds 4K video for
 * about a second. The player then finds its frames more than 0.5 s late, drops everything up to the next keyframe
 * and restarts the decoder: a big stutter every 2 s on 4K channels. HD (1080p) was not affected.
 *
 * Rules now:
 *  - no regular copies of video above 1080p;
 *  - regular copies (every 2 s) only while each one is quick; one slow copy stops them until Dinbox restarts;
 *  - one copy when a playing channel starts buffering (the picture is paused then anyway), so the frozen
 *    picture still works for 4K and on slow TVs.
 */
final class FrameCopy {
    static final String TAG = "DinboxFix";
    static final int EVERY_MS = 2000, SLOW_MS = 300, MAX_W = 1920, MAX_H = 1088, FRESH_MS = 2500;
    static boolean slowTv;      // a regular copy took longer than SLOW_MS on this device: no more until a restart
    static int chan;            // changes with every channel: a copy that finishes after a change is thrown away
    static boolean noted, timed;

    private FrameCopy() { }

    /** ExoPlay.Reconnect.FRAME (main thread): 1.5 s after a channel plays, then every 2 s while it plays. */
    static void tick(Runnable self) {
        if (ExoPlay.Reconnect.lastState != 3 || ExoPlay.Reconnect.active || ExoPlay.Reconnect.player == null) return;
        if (slowTv) return;
        int[] vs = videoSize(ExoPlay.Reconnect.player);
        if (vs != null && (vs[0] > MAX_W || vs[1] > MAX_H)) {
            if (!noted) {
                noted = true;
                Log.i(TAG, "frame copy: none while this channel plays (video " + vs[0] + "x" + vs[1]
                        + ", above 1080p: on some TVs a copy pauses 4K video); a copy is made only if the picture stalls");
            }
            return;
        }
        ExoPlay.access$200().postDelayed(self, EVERY_MS);
        copy(false, vs);
    }

    /** A playing channel started buffering (main thread, from ExoPlay.Reconnect.state): copy the paused picture once. */
    static void stalled() {
        if (ExoPlay.Reconnect.active || ExoPlay.Reconnect.player == null) return;
        if (ExoPlay.Reconnect.lastGood != null && SystemClock.elapsedRealtime() - ExoPlay.Reconnect.lastGoodAt < FRESH_MS) return;
        copy(true, videoSize(ExoPlay.Reconnect.player));
    }

    /** Another channel, or playback stopped (from ExoPlay.Reconnect.channelChanged / stopped). */
    static void reset() {
        chan++;
        noted = false;
        timed = false;
    }

    static void copy(final boolean stall, final int[] vs) {
        if (ExoPlay.Reconnect.copying || Build.VERSION.SDK_INT < 24) return;
        final View v = ExoPlay.Reconnect.surfaceOf(ExoPlay.Reconnect.player);
        if (!(v instanceof SurfaceView) || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        try {
            float k = Math.min(1f, 960f / v.getWidth());
            int bw = Math.max(1, (int) (v.getWidth() * k)), bh = Math.max(1, (int) (v.getHeight() * k));
            Bitmap b = ExoPlay.Reconnect.lastGood == ExoPlay.Reconnect.bufA ? ExoPlay.Reconnect.bufB : ExoPlay.Reconnect.bufA;
            if (b == null || b.getWidth() != bw || b.getHeight() != bh) {
                b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                if (ExoPlay.Reconnect.lastGood == ExoPlay.Reconnect.bufA) ExoPlay.Reconnect.bufB = b; else ExoPlay.Reconnect.bufA = b;
            }
            ExoPlay.Reconnect.copying = true;
            PixelCopy.request((SurfaceView) v, b, new Done(b, stall, vs, chan, SystemClock.elapsedRealtime()), ExoPlay.access$200());
        } catch (Throwable t) {
            ExoPlay.Reconnect.copying = false;
            Log.w(TAG, "frame copy failed", t);
        }
    }

    static final class Done implements PixelCopy.OnPixelCopyFinishedListener {
        final Bitmap dst;
        final boolean stall;
        final int[] vs;
        final int c;
        final long t;

        Done(Bitmap dst, boolean stall, int[] vs, int c, long t) {
            this.dst = dst; this.stall = stall; this.vs = vs; this.c = c; this.t = t;
        }

        @Override
        public void onPixelCopyFinished(int r) {
            ExoPlay.Reconnect.copying = false;
            long now = SystemClock.elapsedRealtime(), ms = now - t;
            if (c != chan) return;      // another channel by now
            int st = ExoPlay.Reconnect.lastState;
            if (r == 0 && (st == 3 || (stall && st == 2)) && !ExoPlay.Reconnect.active && ExoPlay.Reconnect.still == null) {
                ExoPlay.Reconnect.lastGood = dst;
                ExoPlay.Reconnect.lastGoodAt = now;
            }
            String what = vs != null ? "video " + vs[0] + "x" + vs[1] : "video size not known";
            if (stall) {
                Log.i(TAG, "frame copy when the picture stalled: " + ms + " ms (" + what + ")" + (r == 0 ? "" : " - failed (" + r + ")"));
            } else if (ms > SLOW_MS) {
                slowTv = true;
                Log.i(TAG, "frame copy: " + ms + " ms (" + what + ") - too slow on this device, no more regular copies until Dinbox"
                        + " restarts; a copy is made only if the picture stalls");
            } else if (!timed) {
                timed = true;
                Log.i(TAG, "frame copy: " + ms + " ms (" + what + "), every " + EVERY_MS / 1000 + " s while the channel plays");
            }
        }
    }

    /** Media3 (M3Player.x): the decoded video size; null with the old ExoPlayer 2.14 or before the first frame. */
    static int[] videoSize(Object player) {
        try {
            Object x = ExoPlay.field(player, "x");
            if (x == null) return null;
            Object s = Class.forName("androidx.media3.common.Player").getMethod("getVideoSize").invoke(x);
            int w = s.getClass().getField("width").getInt(s), h = s.getClass().getField("height").getInt(s);
            return w > 0 && h > 0 ? new int[] { w, h } : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
