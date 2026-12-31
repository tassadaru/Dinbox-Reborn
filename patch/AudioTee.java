package dinboxfix;

import androidx.media3.common.DataReader;
import androidx.media3.common.Format;
import androidx.media3.common.util.ParsableByteArray;
import androidx.media3.extractor.TrackOutput;
import java.io.IOException;

/**
 * fix14: a channel with two audio tracks, and a stand-in (or a piece) with one. The second track got nothing then: whoever
 * listened to it had a frozen picture, because the player waits for the sound. Now the only track there is goes to
 * every audio queue until the channel's own pieces are back. HlsSampleStreamWrapper calls it (track, endTracks).
 */
public final class AudioTee implements TrackOutput {
    static final int AUDIO_ID = 0x10000;                // audio streams have IDs from here on (per-PID IDs, fix12)
    private final TrackOutput main;
    private TrackOutput[] more = new TrackOutput[0];
    private boolean several;

    public AudioTee(TrackOutput main) { this.main = main; }
    /** The same pieces have a second audio track: nothing to copy. */
    public void several() { several = true; }
    /** All tracks of these pieces are known: the audio queues nobody feeds get the only track too. */
    public void end(TrackOutput[] queues, int[] ids) {
        if (several || more.length > 0) return;
        int n = 0;
        for (int i = 0; i < queues.length; i++) if (ids[i] >= AUDIO_ID && queues[i] != main) n++;
        TrackOutput[] m = new TrackOutput[n];
        for (int i = queues.length - 1; i >= 0; i--) if (ids[i] >= AUDIO_ID && queues[i] != main) m[--n] = queues[i];
        more = m;
        if (m.length > 0) android.util.Log.i("DinboxFix", "one audio track in these pieces: it plays for all " + (m.length + 1));
    }

    @Override public void durationUs(long us) { main.durationUs(us); for (TrackOutput o : more) o.durationUs(us); }
    @Override public void format(Format f) { main.format(f); for (TrackOutput o : more) o.format(f); }
    @Override public int sampleData(DataReader in, int length, boolean end) throws IOException { return sampleData(in, length, end, SAMPLE_DATA_PART_MAIN); }
    @Override public int sampleData(DataReader in, int length, boolean end, int part) throws IOException {
        if (more.length == 0) return main.sampleData(in, length, end, part);
        byte[] b = new byte[Math.min(length, 8192)];       // can be read only once: into memory first
        int n = in.read(b, 0, b.length);
        if (n < 0) { if (end) return n; throw new java.io.EOFException(); }
        sampleData(new ParsableByteArray(b, n), n, part);
        return n;
    }
    @Override public void sampleData(ParsableByteArray d, int length) { sampleData(d, length, SAMPLE_DATA_PART_MAIN); }
    @Override public void sampleData(ParsableByteArray d, int length, int part) {
        int at = d.getPosition();
        main.sampleData(d, length, part);
        for (TrackOutput o : more) { d.setPosition(at); o.sampleData(d, length, part); }
    }
    @Override public void sampleMetadata(long us, int flags, int size, int offset, CryptoData c) {
        main.sampleMetadata(us, flags, size, offset, c);
        for (TrackOutput o : more) o.sampleMetadata(us, flags, size, offset, c);
    }
}
