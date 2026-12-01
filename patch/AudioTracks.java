package dinboxfix;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.SurfaceView;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.interfaces.IMedia;

/**
 * Dinbox fix: prefer the surround audio track.
 *
 * Live channels often carry a stereo track first and a 5.1 (Dolby) track second; libVLC plays the
 * first. A few seconds after a channel starts this looks at the audio tracks and, if another track
 * in the SAME language has more channels, switches to it (E-AC-3 > AC-3 > DTS > others at equal
 * channel count). It never changes the language. Everything is logged (tag DinboxFix), including
 * the formats the HDMI device accepts, so passthrough problems can be diagnosed from a log.
 */
public final class AudioTracks implements Runnable {
    private static final String TAG = "DinboxFix";
    private static final long[] DELAYS = {1500, 1500, 2000, 3000};    // ~1.5 to 8 s after video start
    private static int generation;
    private static boolean outputsLogged;

    private final MediaPlayer player;
    private final int gen;
    private final Handler handler;
    private int step;

    private AudioTracks(MediaPlayer player, int gen) {
        this.player = player;
        this.gen = gen;
        this.handler = new Handler(Looper.getMainLooper());
    }

    /** Called (on the main thread) when libVLC starts a video output. */
    public static void start(SurfaceView view, MediaPlayer player) {
        try {
            if (player == null) return;
            if (!outputsLogged && view != null) { outputsLogged = true; logOutputs(view.getContext()); }
            generation++;
            AudioTracks task = new AudioTracks(player, generation);
            task.handler.postDelayed(task, DELAYS[0]);
        } catch (Throwable t) {
            Log.w(TAG, "audio track selection failed", t);
        }
    }

    @Override
    public void run() {
        try {
            if (gen != generation || player.isReleased()) return;
            ArrayList<IMedia.AudioTrack> tracks = audioTracks();
            int cur = player.getAudioTrack();
            IMedia.AudioTrack current = null;
            for (IMedia.AudioTrack t : tracks) if (t.id == cur) current = t;
            if (tracks.isEmpty() || current == null) { retry(); return; }

            for (IMedia.AudioTrack t : tracks) {
                Log.i(TAG, "audio track " + t.id + ": " + t.codec + ", " + t.channels + " ch, " + t.rate + " Hz, lang="
                        + t.language + (t.description != null ? " (" + t.description + ")" : "") + (t.id == cur ? "  <- playing" : ""));
            }
            IMedia.AudioTrack best = current;
            for (IMedia.AudioTrack t : tracks) {
                if (t.id == current.id || !sameLanguage(t, current)) continue;
                if (t.channels > best.channels || (t.channels == best.channels && t.channels > 2 && score(t) > score(best))) best = t;
            }
            if (best != current && best.channels > current.channels) {
                boolean ok = player.setAudioTrack(best.id);
                Log.i(TAG, "switched to surround audio track " + best.id + " (" + best.codec + ", " + best.channels + " ch): " + ok);
            } else {
                Log.i(TAG, "audio: keeping track " + cur + " (" + current.codec + ", " + current.channels + " ch)");
            }
        } catch (Throwable t) {
            Log.w(TAG, "audio track selection failed", t);
        }
    }

    private void retry() {
        step++;
        if (step < DELAYS.length) handler.postDelayed(this, DELAYS[step]);
        else Log.i(TAG, "audio: no track information");
    }

    private ArrayList<IMedia.AudioTrack> audioTracks() {
        ArrayList<IMedia.AudioTrack> out = new ArrayList<IMedia.AudioTrack>();
        IMedia media = player.getMedia();
        if (media == null) return out;
        try {
            clearTrackCache(media);
            int n = media.getTrackCount();
            for (int i = 0; i < n; i++) {
                IMedia.Track t = media.getTrack(i);
                if (t instanceof IMedia.AudioTrack) out.add((IMedia.AudioTrack) t);
            }
        } finally {
            media.release();
        }
        return out;
    }

    private static boolean sameLanguage(IMedia.AudioTrack a, IMedia.AudioTrack b) {
        String la = lang(a.language), lb = lang(b.language);
        return la.equals(lb);
    }

    private static String lang(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase();
        return s.equals("und") ? "" : s;
    }

    private static int score(IMedia.AudioTrack t) {
        String c = t.codec == null ? "" : t.codec.toLowerCase();
        if (c.contains("eac3") || c.contains("e-ac") || c.contains("ec-3")) return 4;
        if (c.contains("a52") || c.contains("ac3") || c.contains("ac-3")) return 3;
        if (c.contains("dts")) return 2;
        return 1;
    }

    private static void clearTrackCache(IMedia media) {
        try {
            Object o = media;
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField("mNativeTracks");
                    f.setAccessible(true);
                    synchronized (o) { f.set(o, null); }
                    return;
                } catch (NoSuchFieldException ignored) { }
            }
        } catch (Throwable ignored) { }
    }

    /** Logs what the HDMI/audio outputs accept (decides what can be passed through). */
    private static void logOutputs(Context ctx) {
        try {
            int sdk = Build.VERSION.SDK_INT;
            int fireSurround = -1;
            try { fireSurround = Settings.Global.getInt(ctx.getContentResolver(), "external_surround_sound_enabled", -1); } catch (Throwable ignored) { }
            Log.i(TAG, "audio outputs (API " + sdk + "), Fire TV surround setting=" + fireSurround);
            if (sdk < 23) return;
            AudioManager am = (AudioManager) ctx.getSystemService("audio");
            if (am == null) return;
            for (AudioDeviceInfo d : am.getDevices(2 /* GET_DEVICES_OUTPUTS */)) {
                Log.i(TAG, "  output type=" + d.getType() + " name=" + d.getProductName()
                        + " encodings=" + Arrays.toString(d.getEncodings())
                        + " channels=" + Arrays.toString(d.getChannelCounts()));
            }
            Log.i(TAG, "  (encodings: 5=AC-3, 6=E-AC-3, 7=DTS, 8=DTS-HD, 14=TrueHD, 17=AC-4, 18=E-AC-3 JOC)");
        } catch (Throwable t) {
            Log.w(TAG, "could not list audio outputs", t);
        }
    }
}
