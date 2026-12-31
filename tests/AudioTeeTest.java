package dinboxfix;
import androidx.media3.common.*; import androidx.media3.common.util.ParsableByteArray; import androidx.media3.extractor.TrackOutput;
public class AudioTeeTest {
    static int ok, bad; static void t(String n, boolean b) { if (b) ok++; else { bad++; System.out.println("FAIL " + n); } }
    static class Q implements TrackOutput { java.io.ByteArrayOutputStream d = new java.io.ByteArrayOutputStream(); int meta, dur;
        public void durationUs(long u) { dur++; } public void format(Format f) { }
        public int sampleData(DataReader i, int l, boolean e) { throw new RuntimeException(); } public int sampleData(DataReader i, int l, boolean e, int p) throws java.io.IOException { byte[] b = new byte[l]; int n = i.read(b, 0, l); if (n > 0) d.write(b, 0, n); return n; }
        public void sampleData(ParsableByteArray a, int l) { sampleData(a, l, 0); } public void sampleData(ParsableByteArray a, int l, int p) { byte[] b = new byte[l]; a.readBytes(b, 0, l); d.write(b, 0, l); }
        public void sampleMetadata(long u, int f, int s, int o, CryptoData c) { meta++; } }
    public static void main(String[] x) throws Exception {
        Q v = new Q(), a = new Q(), b = new Q(), meta = new Q(); TrackOutput[] q = { v, a, b, meta }; int[] id = { 27, 0x10101, 0x10102, 21 };
        AudioTee s = new AudioTee(a); s.end(q, id);
        ParsableByteArray p = new ParsableByteArray(new byte[] { 1, 2, 3, 4, 5 }); s.sampleData(p, 2); s.sampleData(p, 3); s.sampleMetadata(1, 1, 5, 0, null);
        t("both get all", java.util.Arrays.equals(a.d.toByteArray(), new byte[] { 1, 2, 3, 4, 5 }) && java.util.Arrays.equals(b.d.toByteArray(), a.d.toByteArray()));
        t("position moves on once", p.getPosition() == 5); t("sample marks", a.meta == 1 && b.meta == 1); t("picture and data untouched", v.d.size() == 0 && meta.d.size() == 0 && v.meta == 0);
        final int[] left = { 10000 }; DataReader r = new DataReader() { public int read(byte[] z, int o, int l) { if (left[0] == 0) return -1; int n = Math.min(l, left[0]); left[0] -= n; return n; } };
        int n, sum = 0; while ((n = s.sampleData(r, 10000, true)) >= 0) sum += n; t("from a reader", sum == 10000 && a.d.size() == 10005 && b.d.size() == 10005);
        s.end(q, id); s.sampleMetadata(2, 1, 5, 0, null); t("ending twice copies once", b.meta == 2);
        Q c = new Q(), d = new Q(); AudioTee two = new AudioTee(c); two.several(); two.end(new TrackOutput[] { c, d }, new int[] { 0x10001, 0x10002 }); two.sampleData(new ParsableByteArray(new byte[3]), 3); t("two tracks: no copy", c.d.size() == 3 && d.d.size() == 0);
        Q e = new Q(); AudioTee one = new AudioTee(e); one.end(new TrackOutput[] { v, e }, new int[] { 27, 0x10001 }); one.sampleData(new ParsableByteArray(new byte[3]), 3); t("ordinary channel", e.d.size() == 3 && v.d.size() == 0);
        System.out.println(ok + " ok, " + bad + " failed");
    }
}
