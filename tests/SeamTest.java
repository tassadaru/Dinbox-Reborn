package dinboxfix;
import java.util.*;
/** fix14: joining two channels by the sound: matching, the moment where the other one goes on, waiting. */
public class SeamTest {
    static int ok, bad; static void t(String n, boolean b) { if (b) ok++; else { bad++; System.out.println("FAIL " + n); } }
    static final long T = 1798649877000L;
    /** The newest n pieces of a source at real time now (s): its clock is off by clock ms, its pieces come late by late s, piece edges shifted by edge s. */
    static String list(String name, double now, int n, long clock, double late, double edge) {
        long last = (long) Math.floor((now - late - edge) / 6) - 1; StringBuilder o = new StringBuilder("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:" + (last - n + 1) + "\n");
        for (long k = last - n + 1; k <= last; k++) o.append("#EXT-X-PROGRAM-DATE-TIME:" + ListBridge.iso(T + Math.round((k * 6 + edge) * 1000) + clock) + "\n#EXTINF:6.000,\n" + name + k + ".ts\n");
        return o.toString();
    }
    /** What the player gets: programme seconds of each piece (start, end), from its address. */
    static double[] content(String line, double dur, double eh, double es) {
        String u = line.substring(line.lastIndexOf('/') + 1); double c = 0; int i = u.indexOf(ListBridge.CUT); if (i > 0) { c = Double.parseDouble(u.substring(i + ListBridge.CUT.length())); u = u.substring(0, i); }
        double s = Long.parseLong(u.substring(1, u.length() - 3)) * 6 + (u.charAt(0) == 'h' ? eh : es) + c; return new double[] { s, s + dur };
    }
    /** One cut: channel, stand-in, channel again; the player is D s behind. Returns the largest jump of the programme (s) and the smallest reserve. */
    static double[] run(long clock, double lateS, double lateH, double es, Long exact, boolean keys, double D) {
        ListBridge b = new ListBridge(); b.exact = exact; if (keys) b.keys = p -> new double[] { 0, 2, 4 };
        double worst = 0, end = -1, low = 99, pos = 0; long no = -1;
        for (double now = 100; now < 300; now += 2) {
            boolean sd = now > 150 && now < 210; b.at = T + (long) (now * 1000); if (end >= 0) { if (pos == 0) pos = now - D; else pos += 2; low = Math.min(low, end - pos); b.reserve = (long) ((end - pos) * 1000); }
            String o = b.apply(list(sd ? "s" : "h", now, 4, sd ? clock : 0, sd ? lateS : lateH, sd ? es : 0), "http://a/l.m3u8", sd ? "sd" : "hd");
            long seq = -1; double dur = 0;
            for (String l : o.split("\n")) {
                if (l.startsWith("#EXT-X-MEDIA-SEQUENCE:")) seq = Long.parseLong(l.substring(22).trim());
                else if (l.startsWith("#EXTINF:")) dur = Double.parseDouble(l.substring(8).split(",")[0]);
                else if (!l.startsWith("#") && l.length() > 0) { if (seq > no) { double[] c = content(l, dur, 0, es); if (end >= 0) { worst = Math.max(worst, Math.abs(c[0] - end)); if (no >= 0 && seq != no + 1) worst = 99; pos += c[0] - end; } end = c[1]; no = seq; } seq++; }
            }
        }
        return new double[] { worst, low };
    }
    public static void main(String[] a) {
        double[] r = run(4740, 0, 0, 1.7, null, false, 24); t("the old way hears seconds twice: " + r[0], r[0] > 1.5);
        Random q = new Random(5); double w = 0, w2 = 0, lo = 99, lw = 0, ll = 99;
        for (int i = 0; i < 600; i++) { long c = q.nextInt(40000) - 20000; double es = q.nextInt(60) / 10.0, ls = q.nextInt(90) / 10.0, lh = q.nextInt(30) / 10.0;
            r = run(c, ls, lh, es, c, true, 32); w = Math.max(w, r[0]); lo = Math.min(lo, r[1]); r = run(c, ls, lh, es, c, false, 32); w2 = Math.max(w2, r[0]); lo = Math.min(lo, r[1]);
            r = run(c, 8 + q.nextInt(140) / 10.0, lh, es, c, true, 24); lw = Math.max(lw, r[0]); ll = Math.min(ll, r[1]); }
        t("with keys at most 1 s: " + w, w <= 1.31); t("without keys at most half a piece: " + w2, w2 <= 3.31); t("never dry: " + lo, lo > 0);
        t("a stand-in 8-22 s late and a small reserve: heard twice " + lw + " s at most", lw < 22); t("and never dry: " + ll, ll > 0);
        r = run(0, 12, 0, 0, 0L, true, 36); t("12 s late and enough reserve: " + r[0], r[0] <= 1.01);
        { ListBridge b = new ListBridge(); String o = b.apply(list("h", 100, 4, 0, 0, 0), "http://a/l.m3u8", "hd"); long n0 = 15; // pieces 12..15
          b.asked("http://a/h13.ts"); o = b.apply(list("h", 118, 4, 0, 0, 0), "http://a/l.m3u8", "hd");                          // provider: 15..18
          t("pieces not loaded yet stay in the list", o.contains("MEDIA-SEQUENCE:13\n") && o.contains("h14.ts") && o.contains("h18.ts") && !o.contains("DISCONTINUITY\n"));
          t("and are known as gone", b.gone("http://a/h14.ts") && !b.gone("http://a/h15.ts") && !b.gone("http://a/x.ts"));
          o = b.apply(list("h", 124, 4, 0, 0, 0), "http://a/l.m3u8", "hd"); t("also in the next list", o.contains("MEDIA-SEQUENCE:13\n") && o.contains("h19.ts"));
          for (int k = 14; k <= 19; k++) b.asked("http://a/h" + k + ".ts"); String x = list("h", 130, 4, 0, 0, 0); t("loaded again: the provider's own list", b.apply(x, "http://a/l.m3u8", "hd").equals(x));
          for (double now = 136; now < 400; now += 6) o = b.apply(list("h", now, 4, 0, 0, 0), "http://a/l.m3u8", "hd"); t("not endless", o.split("#EXTINF").length < 19); }
        int f = Seam.RATE; float[] y = new float[f * 24], x = new float[f * 5]; for (int i = 0; i < y.length; i++) y[i] = (float) (q.nextGaussian() * (1 + Math.sin(i / 900.0)) + Math.sin(i / 9.0)); 
        for (int i = 0; i < x.length; i++) x[i] = 0.4f * y[i + 41234] + (float) q.nextGaussian() * 0.2f + 0.1f;
        double[] m = Seam.match(x, y); t("found at the right place: " + m[0], Math.abs(m[0] - 41234.0 / f) < 0.001 && Seam.sure(m));
        for (int i = 0; i < x.length; i++) x[i] = (float) q.nextGaussian(); t("other sound: not sure", !Seam.sure(Seam.match(x, y)));
        t("silence: not sure", !Seam.sure(Seam.match(new float[f * 5], y))); t("too short: not sure", !Seam.sure(Seam.match(new float[100], y)));
        t("no stream: nothing to cut", Seam.cut(new byte[1880], 2) == null);
        System.out.println(ok + " ok, " + bad + " failed" + "  (keys " + w + ", none " + w2 + ", smallest reserve " + lo + "; late: " + lw + " twice, reserve " + ll + ")");
    }
}
