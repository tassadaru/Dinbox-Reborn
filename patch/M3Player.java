package dinboxfix;

import android.content.Context;
import android.graphics.Color;
import android.media.MediaFormat;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.ParserException;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.common.text.Cue;
import androidx.media3.common.text.CueGroup;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.HttpDataSource;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.video.VideoFrameMetadataListener;
import androidx.media3.extractor.DefaultExtractorsFactory;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.PlayerView;
import dfxroot.fp1;
import dfxroot.fp1$a;
import dfxroot.hn1;
import dfxroot.n60;
import dfxroot.p60;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import ru.dienet.wolfy.tv.appcore.video.a$a;
import ru.dienet.wolfy.tv.appcore.video.a$e;

/**
 * fix12: Dinbox's video player on Media3 (ExoPlayer 1.11.1, built into the APK as classes2.dex) instead of the
 * ExoPlayer 2.14.1 that came with Dinbox. Used on Android 8+ (Fire OS 7/8, Android TV 8+); older devices, or a
 * Media3 start failure, keep the old ExoPlayer (ExoPlay.newExo). VLC stays the fallback for channels ExoPlayer
 * can't play.
 *
 * It does what Dinbox's own ExoVideoPlayerWrapper (w10) did, with every Dinbox Reborn fix:
 *  - renders into Dinbox's existing PlayerView surface (field 'a', so Aspect and the frozen-picture code work);
 *  - Dinbox's state codes, audio/subtitle menus, seek, pause, error reports;
 *  - aspect ratio (Aspect), frozen picture + fresh link (ExoPlay.Reconnect), empty-stream countdown, VLC
 *    fallback for formats it can't play, best audio track for the output (ExoPlay.Caps), exact frame rate from
 *    the frame timestamps (FrameRate), every audio language of HLS channels (patched Media3 TsExtractor).
 */
public final class M3Player implements fp1 {
    private static final String TAG = "DinboxFix";
    private static final int STEADY = 60, MAX_PTS = 240;

    final PlayerView a;                    // Dinbox's PlayerView (old ExoPlayer UI) - only its surface is used
    private final fp1$a state;             // Dinbox's player-state listener
    private final p60 shutterListener;     // Boolean: the black cover is shown (true) / hidden
    private final n60 notSupported;        // "media not supported"
    private p60 errors;                    // String: error for the portal
    private a$a audioInfo;
    private a$e textInfo;

    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExoPlayer x;
    private final DefaultTrackSelector ts;
    private final SurfaceView surface;
    private final AspectRatioFrameLayout frame;
    private final View shutter;
    private TextView subs;
    private final DataSource.Factory http;
    private final Listener listener = new Listener();

    private volatile boolean playing;
    private volatile long position, duration = C.TIME_UNSET;
    private boolean menuAudio;              // the user picked an audio track in the menu for this channel
    private int channel;                    // bumped at every new link
    private final List<Tracks.Group> audioGroups = new ArrayList<Tracks.Group>();
    private final List<Tracks.Group> textGroups = new ArrayList<Tracks.Group>();
    private Pts pts;

    public M3Player(PlayerView pv, Object stateListener, int hw, boolean mixedMime, Object shutterListener, Object mediaNotSupported) {
        this.a = pv;
        this.state = (fp1$a) stateListener;
        this.shutterListener = (p60) shutterListener;
        this.notSupported = (n60) mediaNotSupported;
        this.ctx = pv.getContext().getApplicationContext();

        pv.setKeepContentOnPlayerReset(true);   // the old view must not cover our picture with its shutter
        pv.setPlayer(null);
        View v = pv.getVideoSurfaceView();
        if (!(v instanceof SurfaceView)) throw new IllegalStateException("no video surface");
        surface = (SurfaceView) v;
        frame = frameOf(pv);
        shutter = pv.findViewById(ctx.getResources().getIdentifier("exo_shutter", "id", ctx.getPackageName()));

        DefaultRenderersFactory rf = new DefaultRenderersFactory(ctx).setEnableDecoderFallback(true);
        ts = new DefaultTrackSelector(ctx);
        ts.setParameters(ts.buildUponParameters()
                .setExceedRendererCapabilitiesIfNecessary(true)
                // Always the best picture and sound the device can decode (user, 15 Dec: "all streams at
                // their highest quality"), instead of starting low and adapting to a bandwidth estimate.
                .setForceHighestSupportedBitrate(true)
                .setTunnelingEnabled(false)
                .setAllowVideoNonSeamlessAdaptiveness(true)
                .setAllowVideoMixedMimeTypeAdaptiveness(mixedMime));
        x = new ExoPlayer.Builder(ctx, rf).setTrackSelector(ts).setLooper(Looper.getMainLooper()).build();
        x.setVideoChangeFrameRateStrategy(C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF);   // FrameRate switches the display
        x.setVideoSurfaceView(surface);
        x.addListener(listener);
        http = new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true);
        setShutter(true);
    }

    // ---------------------------------------------------------------- fp1 (Dinbox's player interface)

    @Override public void a(a$e e) { textInfo = e; }
    @Override public String b(String mode) { return Aspect.applyExo(this, mode); }
    @Override public String c() { return Aspect.current(); }
    @Override public void g(p60 l) { errors = l; }
    @Override public void setOnAudioTrackInfoListener(a$a l) { audioInfo = l; }

    @Override
    public void d(final p60 l) {
        run(new Runnable() { @Override public void run() { l.a(Long.valueOf(x.getDuration())); } });
    }

    @Override
    public void i(final String url) {
        ExoPlay.onUrl(url);
        run(new Runnable() { @Override public void run() { open(url); } });
    }

    @Override public void e() { run(new Runnable() { @Override public void run() { x.play(); } }); }
    @Override public void pause() { run(new Runnable() { @Override public void run() { x.pause(); } }); }

    @Override
    public void h(final long ms) {
        run(new Runnable() {
            @Override
            public void run() {
                long d = x.getDuration();
                x.seekTo(Math.max(0L, d > 0 ? Math.min(ms, d) : ms));
            }
        });
    }

    @Override
    public void f(final int group) {           // audio track chosen in Dinbox's menu
        run(new Runnable() {
            @Override
            public void run() {
                if (group < 0 || group >= audioGroups.size()) return;
                menuAudio = true;
                select(audioGroups.get(group), C.TRACK_TYPE_AUDIO);
                Log.i(TAG, "Media3: audio track " + group + " chosen in the menu");
            }
        });
    }

    @Override
    public void j(final int group) {           // subtitles: -1 = off
        run(new Runnable() {
            @Override
            public void run() {
                TrackSelectionParameters.Builder b = x.getTrackSelectionParameters().buildUpon().clearOverridesOfType(C.TRACK_TYPE_TEXT);
                if (group < 0 || group >= textGroups.size()) b.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true);
                else b.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false).setOverrideForType(new TrackSelectionOverride(textGroups.get(group).getMediaTrackGroup(), 0));
                x.setTrackSelectionParameters(b.build());
                if (group < 0) showSubs(null);
            }
        });
    }

    @Override
    public long getCurrentPosition() {
        if (Looper.myLooper() == Looper.getMainLooper()) return x.getCurrentPosition();
        sync(new Runnable() { @Override public void run() { position = x.getCurrentPosition(); } });
        return position;
    }

    @Override
    public boolean isPlaying() {
        if (Looper.myLooper() == Looper.getMainLooper()) return x.isPlaying();
        return playing;
    }

    @Override
    public void stop() {
        ExoPlay.onStopped();
        run(new Runnable() { @Override public void run() { x.stop(); endPts(); } });
    }

    @Override
    public void release() {
        ExoPlay.onStopped();
        errors = null;
        run(new Runnable() {
            @Override
            public void run() {
                endPts();
                x.removeListener(listener);
                x.stop();
                x.clearVideoSurfaceView(surface);
                x.release();
                showSubs(null);
                setShutter(true);
                Log.i(TAG, "Media3 player released");
            }
        });
    }

    // ---------------------------------------------------------------- opening a link

    private void open(String url) {
        channel++;
        menuAudio = false;
        audioGroups.clear();
        textGroups.clear();
        endPts();
        if (!ExoPlay.Reconnect.busy) setShutter(true);   // a new channel starts from black; a reconnect keeps the picture
        x.stop();
        x.clearMediaItems();
        try {
            MediaItem item = MediaItem.fromUri(url);
            MediaSource src;
            if (url.startsWith("file:///")) {
                src = new ProgressiveMediaSource.Factory(new DefaultDataSource.Factory(ctx)).createMediaSource(item);
            } else if (url.toLowerCase(Locale.ROOT).contains(".m3u8")) {
                src = new HlsMediaSource.Factory(new DefaultDataSource.Factory(ctx, http)).setAllowChunklessPreparation(true).createMediaSource(item);
            } else {
                src = new ProgressiveMediaSource.Factory(new DefaultDataSource.Factory(ctx, http), new DefaultExtractorsFactory().setTsExtractorFlags(9)).createMediaSource(item);
            }
            x.setMediaSource(src);
        } catch (Throwable t) {
            Log.w(TAG, "Media3: can't open " + url, t);
            if (notSupported != null) notSupported.b();
            return;
        }
        x.setPlayWhenReady(true);
        x.prepare();
        pts = new Pts(channel);
        x.setVideoFrameMetadataListener(pts);
        main.postDelayed(pts, 8000);   // no steady timestamps by then: use the stream's own frame rate
    }

    // ---------------------------------------------------------------- player events

    private final class Listener implements Player.Listener {
        @Override
        public void onPlaybackStateChanged(int st) {
            ExoPlay.m3State(M3Player.this, st);
            if (st == Player.STATE_IDLE && shutterListener != null) shutterListener.a(Boolean.TRUE);
            state.a(st == 1 ? 1 : st == 2 ? 2 : st == 3 ? 3 : st == 4 ? 5 : 0);
            if (st == Player.STATE_READY) {
                duration = x.getDuration();
                main.postDelayed(new AudioChoice(channel, 0), 300);
            }
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            playing = isPlaying;
            if (!isPlaying) state.a(3);
            else { state.a(4); reportTracks(); }
        }

        @Override
        public void onRenderedFirstFrame() {
            setShutter(false);
            if (shutterListener != null) shutterListener.a(Boolean.FALSE);
        }

        @Override
        public void onVideoSizeChanged(VideoSize v) {
            if (v.width <= 0 || v.height <= 0 || frame == null) return;
            frame.setAspectRatio(v.width * v.pixelWidthHeightRatio / v.height);   // Aspect.ratio sees it (smali hook)
        }

        @Override
        public void onTracksChanged(Tracks tracks) {
            int[] groups = new int[5], usable = new int[5];
            for (Tracks.Group g : tracks.getGroups()) {
                int type = g.getType();
                for (int t = 0; t < g.length; t++) {
                    Format f = g.getTrackFormat(t);
                    Log.i(TAG, "track " + (type == C.TRACK_TYPE_AUDIO ? "audio" : type == C.TRACK_TYPE_VIDEO ? "video" : type == C.TRACK_TYPE_TEXT ? "text" : "type " + type)
                            + ": " + f.sampleMimeType + (type == C.TRACK_TYPE_AUDIO ? ", " + f.channelCount + " ch, " + f.sampleRate + " Hz" : "")
                            + (type == C.TRACK_TYPE_VIDEO ? ", " + f.width + "x" + f.height + ", " + f.frameRate + " fps, " + (f.bitrate > 0 ? f.bitrate / 1000 + " kb/s" : "? kb/s") : "")
                            + ", lang=" + f.language + (!g.isTrackSupported(t, true) ? " (not playable here)" : g.isTrackSupported(t, false) ? "" : " (beyond the declared decoder limits, trying anyway)") + (g.isTrackSelected(t) ? "  <- playing" : ""));
                }
                if (type == C.TRACK_TYPE_AUDIO || type == C.TRACK_TYPE_VIDEO) {
                    groups[type]++;
                    for (int t = 0; t < g.length; t++) if (g.isTrackSupported(t, true)) { usable[type]++; break; }
                }
            }
            if (groups[C.TRACK_TYPE_VIDEO] > 0 && usable[C.TRACK_TYPE_VIDEO] == 0 && ExoPlay.m3Unplayable("no playable video track")) return;
            if (groups[C.TRACK_TYPE_AUDIO] > 0 && usable[C.TRACK_TYPE_AUDIO] == 0 && ExoPlay.m3Unplayable("no playable audio track")) return;
            reportTracks();
        }

        @Override
        public void onCues(CueGroup cues) {
            StringBuilder sb = new StringBuilder();
            for (Cue c : cues.cues) if (c.text != null) { if (sb.length() > 0) sb.append('\n'); sb.append(c.text); }
            showSubs(sb.length() > 0 ? sb.toString() : null);
        }

        @Override
        public void onPlayerError(PlaybackException pe) {
            int http = 0;
            boolean empty = false;
            for (Throwable t = pe.getCause(); t != null; t = t.getCause()) {
                if (t instanceof HttpDataSource.InvalidResponseCodeException) http = ((HttpDataSource.InvalidResponseCodeException) t).responseCode;
                if (t instanceof ParserException && String.valueOf(t.getMessage()).indexOf("could not identify any tags") >= 0) empty = true;
                if (t.getCause() == t) break;
            }
            int code = pe.errorCode;
            Log.w(TAG, "Media3 error " + code + " (" + pe.getErrorCodeName() + "): " + pe.getMessage() + (http > 0 ? ", HTTP " + http : ""), pe);
            if (code == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {   // fell behind a live stream: jump to live
                x.seekToDefaultPosition();
                x.prepare();
                return;
            }
            int kind = empty ? 0 : http > 0 ? 2 : (code >= 3000 && code < 6000) ? 1 : 2;   // 3xxx parsing, 4xxx decoding, 5xxx audio
            if (ExoPlay.m3Error(M3Player.this, kind, http, pe.getErrorCodeName() + ": " + pe.getMessage())) return;
            p60 l = errors;
            if (l != null) l.a(http > 0 ? String.valueOf(http) : String.valueOf(pe.getMessage()));
        }
    }

    // ---------------------------------------------------------------- Dinbox's audio / subtitle menus

    private void reportTracks() {
        audioGroups.clear();
        textGroups.clear();
        List<String> aLabels = new ArrayList<String>(), tLabels = new ArrayList<String>();
        List<Integer> aIdx = new ArrayList<Integer>(), tIdx = new ArrayList<Integer>();
        int aSel = 0, tSel = 0;
        for (Tracks.Group g : x.getCurrentTracks().getGroups()) {
            int type = g.getType();
            if (type != C.TRACK_TYPE_AUDIO && type != C.TRACK_TYPE_TEXT) continue;
            List<Tracks.Group> list = type == C.TRACK_TYPE_AUDIO ? audioGroups : textGroups;
            int idx = list.size();
            list.add(g);
            for (int t = 0; t < g.length; t++) {
                if (!g.isTrackSupported(t, true)) continue;
                String label = label(g.getTrackFormat(t), type);
                if (type == C.TRACK_TYPE_AUDIO) { aLabels.add(label); aIdx.add(idx); if (g.isSelected()) aSel = idx; }
                else { tLabels.add(label); tIdx.add(idx); if (g.isSelected()) tSel = idx; }
            }
        }
        if (textInfo != null) textInfo.a(tLabels, tIdx, tSel);
        if (audioInfo != null) audioInfo.a(aLabels, aIdx, aSel);
    }

    /** Language, channel layout and bitrate, like ExoPlayer's own track names (Dinbox's resources). */
    private String label(Format f, int type) {
        List<String> parts = new ArrayList<String>();
        String lang = f.language;
        if (lang != null && lang.length() > 0 && !"und".equals(lang)) {
            String n = Locale.forLanguageTag(lang).getDisplayName();
            parts.add(n.length() > 0 ? n : lang);
        } else if (f.label != null && f.label.length() > 0) {
            parts.add(f.label);
        }
        if (type == C.TRACK_TYPE_AUDIO) {
            int ch = f.channelCount;
            String key = ch == 1 ? "exo_track_mono" : ch == 2 ? "exo_track_stereo" : (ch == 6 || ch == 7) ? "exo_track_surround_5_point_1"
                    : ch == 8 ? "exo_track_surround_7_point_1" : ch > 2 ? "exo_track_surround" : null;
            String s = key != null ? string(key, null) : null;
            if (s != null) parts.add(s);
            if (f.bitrate > 0) { String b = string("exo_track_bitrate", Float.valueOf(f.bitrate / 1000000f)); if (b != null) parts.add(b); }
        }
        if (parts.isEmpty()) { String u = string("exo_track_unknown", null); return u != null ? u : "?"; }
        StringBuilder sb = new StringBuilder(parts.get(0));
        for (int i = 1; i < parts.size(); i++) sb.append(", ").append(parts.get(i));
        return sb.toString();
    }

    private String string(String name, Object arg) {
        try {
            int id = ctx.getResources().getIdentifier(name, "string", ctx.getPackageName());
            if (id == 0) return null;
            return arg == null ? ctx.getString(id) : ctx.getString(id, arg);
        } catch (Throwable t) {
            return null;
        }
    }

    private void select(Tracks.Group g, int type) {
        x.setTrackSelectionParameters(x.getTrackSelectionParameters().buildUpon()
                .setTrackTypeDisabled(type, false)
                .setOverrideForType(new TrackSelectionOverride(g.getMediaTrackGroup(), 0)).build());
    }

    // ---------------------------------------------------------------- best audio for the TV / receiver

    /** Once the channel plays: the audio track with the most channels that reach the speakers (ExoPlay.Caps). */
    private final class AudioChoice implements Runnable {
        private final int ch;
        private int tries;

        AudioChoice(int ch, int tries) { this.ch = ch; this.tries = tries; }

        @Override
        public void run() {
            try {
                if (ch != channel || menuAudio) return;
                Format cur = x.getAudioFormat();
                List<Tracks.Group> list = new ArrayList<Tracks.Group>();
                int candidates = 0, unknown = 0;
                for (Tracks.Group g : x.getCurrentTracks().getGroups()) {
                    if (g.getType() != C.TRACK_TYPE_AUDIO) continue;
                    list.add(g);
                    for (int t = 0; t < g.length; t++) if (g.isTrackSupported(t, true)) { candidates++; if (g.getTrackFormat(t).channelCount <= 0) unknown++; }
                }
                if (candidates <= 1) return;
                if ((cur == null || unknown > 0) && ++tries < 6) { main.postDelayed(this, 1000); return; }
                ExoPlay.Caps caps = ExoPlay.Caps.read(ctx);
                Log.i(TAG, "audio output: " + caps);
                String base = cur == null || cur.language == null ? "" : cur.language.toLowerCase(Locale.ROOT);
                if ("und".equals(base)) base = "";
                Tracks.Group best = null, curGroup = null;
                int[] bestKey = null;
                for (Tracks.Group g : list) {
                    for (int t = 0; t < g.length; t++) {
                        Format f = g.getTrackFormat(t);
                        boolean isCur = g.isTrackSelected(t);
                        int chs = f.channelCount > 0 ? f.channelCount : 2;
                        int enc = ExoPlay.Caps.encoding(f.sampleMimeType);
                        boolean pass = caps.passthrough && enc != 0 && (caps.enc.contains(enc) || (enc == 18 && caps.enc.contains(6)));
                        int eff = pass ? chs : Math.min(chs, caps.maxPcm);
                        int[] key = {eff, (pass || chs <= caps.maxPcm) ? 1 : 0, pass ? 1 : 0, isCur ? 1 : 0};
                        String l = f.language == null ? "" : f.language.toLowerCase(Locale.ROOT);
                        if ("und".equals(l)) l = "";
                        boolean ok = g.isTrackSupported(t, true) && (base.length() == 0 || l.length() == 0 || l.equals(base));
                        Log.i(TAG, "audio track: " + f.sampleMimeType + ", " + f.channelCount + " ch, lang=" + f.language + (isCur ? "  <- playing" : "")
                                + (g.isTrackSupported(t, true) ? " -> reaches the speakers as " + eff + " ch" + (pass ? " (passthrough)" : "") : " (not playable)"));
                        if (isCur) curGroup = g;
                        if (!ok) continue;
                        if (bestKey == null || greater(key, bestKey)) { bestKey = key; best = g; }
                    }
                }
                if (best == null || best == curGroup) { Log.i(TAG, "audio: keeping the playing track (best for this output)"); return; }
                select(best, C.TRACK_TYPE_AUDIO);
                Log.i(TAG, "audio: switched to a track with " + bestKey[0] + " ch to the speakers");
            } catch (Throwable t) {
                Log.w(TAG, "Media3 audio choice failed", t);
            }
        }
    }

    private static boolean greater(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return a[i] > b[i];
        return false;
    }

    // ---------------------------------------------------------------- exact frame rate from the frame timestamps

    private final class Pts implements VideoFrameMetadataListener, Runnable {
        private final int ch;
        private final long[] t = new long[MAX_PTS];
        private int n;
        private boolean done;
        final Runnable check = new Runnable() {
            @Override
            public void run() {
                if (done || ch != channel) return;
                float r = rate();
                if (r > 0f) finish(r);
                else synchronized (Pts.this) { if (n >= MAX_PTS) main.post(Pts.this); }
            }
        };

        Pts(int ch) { this.ch = ch; }

        @Override
        public void onVideoFrameAboutToBeRendered(long presentationTimeUs, long releaseTimeNs, Format format, MediaFormat mediaFormat) {
            int now;
            synchronized (this) {
                if (done || n >= MAX_PTS) return;
                t[n++] = presentationTimeUs;
                now = n;
            }
            if (now == STEADY + 30 || now == 150 || now == MAX_PTS) main.post(check);   // a few checks, not one per frame
        }

        /** Main thread, after 8 s (or 240 frames without a steady run): the timestamps if they give a rate, else the stream info. */
        @Override
        public void run() {
            if (done || ch != channel) return;
            float r = rate();
            if (r > 0f) { finish(r); return; }
            done = true;
            endPts();
            Format v = x.getVideoFormat();
            if (v != null && v.frameRate > 0) {
                Log.i(TAG, "frame timestamps gave no steady rate - stream info " + v.frameRate + " fps");
                ExoPlay.m3FrameRate(surface, v.frameRate);
            } else {
                Log.i(TAG, "frame rate unknown - display left as it is");
            }
        }

        private void finish(float r) {
            done = true;
            endPts();
            ExoPlay.m3FrameRate(surface, r);
        }

        synchronized float rate() {
            if (n < STEADY + 1) return 0f;
            long[] d = new long[n - 1];
            for (int i = 1; i < n; i++) d[i - 1] = t[i] - t[i - 1];
            long[] s = d.clone();
            java.util.Arrays.sort(s);
            long med = s[s.length / 2];
            if (med <= 0) return 0f;
            int bestStart = 0, bestLen = 0, start = 0;
            for (int i = 0; i <= d.length; i++) {
                boolean ok = i < d.length && d[i] > med / 2 && d[i] < med * 3 / 2;
                if (!ok) {
                    if (i - start > bestLen) { bestLen = i - start; bestStart = start; }
                    start = i + 1;
                }
            }
            if (bestLen < STEADY) return 0f;
            long span = t[bestStart + bestLen] - t[bestStart];
            return span > 0 ? bestLen * 1000000f / span : 0f;
        }
    }

    private void endPts() {
        Pts p = pts;
        pts = null;
        if (p == null) return;
        main.removeCallbacks(p);
        main.removeCallbacks(p.check);
        try { x.clearVideoFrameMetadataListener(p); } catch (Throwable ignored) { }
    }

    // ---------------------------------------------------------------- view helpers

    private void setShutter(boolean on) {
        if (shutter != null) shutter.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
    }

    private void showSubs(String text) {
        if (text == null) { if (subs != null) subs.setVisibility(View.GONE); return; }
        if (subs == null) {
            subs = new TextView(a.getContext());
            subs.setTextColor(Color.WHITE);
            subs.setTextSize(24);
            subs.setShadowLayer(4f, 0f, 0f, Color.BLACK);
            subs.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            lp.bottomMargin = 48;
            a.addView(subs, lp);
        }
        subs.setText(text);
        subs.setVisibility(View.VISIBLE);
    }

    private static AspectRatioFrameLayout frameOf(PlayerView pv) {
        for (Class<?> k = pv.getClass(); k != null; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (AspectRatioFrameLayout.class.isAssignableFrom(f.getType())) {
                    try { f.setAccessible(true); return (AspectRatioFrameLayout) f.get(pv); } catch (Throwable ignored) { }
                }
            }
        }
        return null;
    }

    /** Runs on the player's (main) thread. */
    private void run(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else main.post(r);
    }

    /** Runs on the main thread and waits (at most 0.5 s), like Dinbox's own runBlocking calls. */
    private void sync(final Runnable r) {
        final CountDownLatch l = new CountDownLatch(1);
        main.post(new Runnable() { @Override public void run() { try { r.run(); } finally { l.countDown(); } } });
        try { l.await(500, TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) { }
    }

    @SuppressWarnings("unused")
    private static Object unit() { return hn1.a; }
}
