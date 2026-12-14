package dinboxfix;

import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;

import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.interfaces.IMedia;

/**
 * Dinbox Reborn: Dinbox's VLC code (zu1) and the fixes (AudioTracks, FrameRate) were written for libVLC 3, where
 * tracks have numbers and the player has getAudioTracks()/setAudioTrack(int). libVLC 4 names tracks with strings
 * ("audio/1") and selects them with getTracks(type)/selectTrack(id). The build points those old calls here
 * (scripts/build.sh, libVLC 4 step); each one is answered with the libVLC 4 functions.
 * Track numbers: every string ID gets a stable number for the life of the app; -1 = "Disable" (off), as in libVLC 3.
 */
public final class Vlc4 {
    private static final String TAG = "DinboxFix";
    private static final int AUDIO = 0, VIDEO = 1, TEXT = 2;           // IMedia.Track.Type
    private static final HashMap<String, Integer> NUM = new HashMap<String, Integer>();
    private static final ArrayList<String> IDS = new ArrayList<String>();
    /** The player Dinbox created last (VlcCompat.newPlayer); media-level track calls use its live track list. */
    public static volatile MediaPlayer player;

    private Vlc4() {}

    static synchronized int num(String id) {
        if (id == null) return -1;
        Integer n = NUM.get(id);
        if (n == null) { n = IDS.size(); IDS.add(id); NUM.put(id, n); }
        return n;
    }

    static synchronized String id(int n) { return n >= 0 && n < IDS.size() ? IDS.get(n) : null; }

    private static IMedia.Track[] tracks(MediaPlayer mp, int type) {
        try { IMedia.Track[] t = mp.getTracks(type); return t != null ? t : new IMedia.Track[0]; }
        catch (Throwable e) { return new IMedia.Track[0]; }
    }

    private static String label(IMedia.Track t) {
        if (t.name != null && t.name.length() > 0) return t.name;
        String s = "Track " + (num(t.id) + 1);
        if (t.language != null && t.language.length() > 0) s += " - [" + t.language + "]";
        return s;
    }

    private static MediaPlayer.TrackDescription[] list(MediaPlayer mp, int type) {
        IMedia.Track[] t = tracks(mp, type);
        if (t.length == 0) return null;                                  // libVLC 3: null when there are none
        MediaPlayer.TrackDescription[] out = new MediaPlayer.TrackDescription[t.length + 1];
        out[0] = new MediaPlayer.TrackDescription(-1, "Disable");
        for (int i = 0; i < t.length; i++) out[i + 1] = new MediaPlayer.TrackDescription(num(t[i].id), label(t[i]));
        return out;
    }

    private static int selected(MediaPlayer mp, int type) {
        try { IMedia.Track t = mp.getSelectedTrack(type); return t != null ? num(t.id) : -1; }
        catch (Throwable e) { return -1; }
    }

    private static boolean select(MediaPlayer mp, int type, int n) {
        try {
            if (n < 0) { mp.unselectTrackType(type); return true; }
            String id = id(n);
            boolean ok = id != null && mp.selectTrack(id);
            if (!ok) Log.w(TAG, "VLC 4: track " + n + " (" + id + ") could not be selected");
            return ok;
        } catch (Throwable e) { Log.w(TAG, "VLC 4: track selection failed", e); return false; }
    }

    // ---- MediaPlayer (libVLC 3 names), receiver first ----
    public static MediaPlayer.TrackDescription[] getAudioTracks(MediaPlayer mp) { return list(mp, AUDIO); }
    public static MediaPlayer.TrackDescription[] getSpuTracks(MediaPlayer mp) { return list(mp, TEXT); }
    public static int getAudioTracksCount(MediaPlayer mp) { int n = tracks(mp, AUDIO).length; return n == 0 ? 0 : n + 1; }
    public static int getSpuTracksCount(MediaPlayer mp) { int n = tracks(mp, TEXT).length; return n == 0 ? 0 : n + 1; }
    public static int getAudioTrack(MediaPlayer mp) { return selected(mp, AUDIO); }
    public static int getSpuTrack(MediaPlayer mp) { return selected(mp, TEXT); }
    public static boolean setAudioTrack(MediaPlayer mp, int n) { return select(mp, AUDIO, n); }
    public static boolean setSpuTrack(MediaPlayer mp, int n) { return select(mp, TEXT, n); }

    public static IMedia.VideoTrack getCurrentVideoTrack(MediaPlayer mp) {
        try { IMedia.Track t = mp.getSelectedTrack(VIDEO); return t instanceof IMedia.VideoTrack ? (IMedia.VideoTrack) t : null; }
        catch (Throwable e) { return null; }
    }

    // ---- IMedia (libVLC 3: getTrackCount()/getTrack(i)) ----
    private static IMedia.Track[] all(IMedia media) {
        MediaPlayer mp = player;
        try {
            if (mp != null && mp.getMedia() == media) {
                IMedia.Track[] a = tracks(mp, AUDIO), v = tracks(mp, VIDEO), s = tracks(mp, TEXT);
                IMedia.Track[] out = new IMedia.Track[a.length + v.length + s.length];
                System.arraycopy(a, 0, out, 0, a.length);
                System.arraycopy(v, 0, out, a.length, v.length);
                System.arraycopy(s, 0, out, a.length + v.length, s.length);
                if (out.length > 0) return out;
            }
        } catch (Throwable ignored) { }
        try { IMedia.Track[] t = media.getTracks(); return t != null ? t : new IMedia.Track[0]; }
        catch (Throwable e) { return new IMedia.Track[0]; }
    }

    public static int getTrackCount(IMedia media) { return all(media).length; }
    public static IMedia.Track getTrack(IMedia media, int i) { IMedia.Track[] t = all(media); return i >= 0 && i < t.length ? t[i] : null; }

    // ---- fields that changed type ----
    public static int trackId(IMedia.Track t) { return t == null ? -1 : num(t.id); }
    public static int decodedVideo(IMedia.Stats s) { return (int) s.decodedVideo; }
    public static int displayedPictures(IMedia.Stats s) { return (int) s.displayedPictures; }
}
