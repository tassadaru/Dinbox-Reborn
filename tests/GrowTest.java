package dinboxfix;
/** fix14: the recording of a programme that is still on air. */
public class GrowTest {
  static int ok, bad; static void t(String n, boolean c) { if (c) ok++; else bad++; System.out.println((c ? "PASS " : "FAIL ") + n); }
  static final long T = 1798200000000L;
  static String l(int from, int n, boolean end, String q) { StringBuilder o = new StringBuilder("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:0\n"); for (int i = from; i < from + n; i++) o.append("#EXT-X-PROGRAM-DATE-TIME:" + ListBridge.iso(T + i * 6000L) + "\n#EXTINF:6.0,\np" + i + ".ts" + q + "\n"); return o + (end ? "#EXT-X-ENDLIST\n" : ""); }
  static String names(String x) { StringBuilder b = new StringBuilder(); for (String s : x.split("\n")) if (!s.startsWith("#")) b.append(s.replaceAll(".*/p|\\.ts.*", "")).append(' '); return b.toString().trim(); }
  static int count(String x, String y) { return x.split(y, -1).length - 1; }
  public static void main(String[] a) {
    String B = "http://a/x/l.m3u8";
    t("on air: fits", Grow.fits(l(0, 10, true, ""), B, T + 65000)); t("ended long ago: not", !Grow.fits(l(0, 10, true, ""), B, T + 600000)); t("open list: not", !Grow.fits(l(0, 10, false, ""), B, T + 65000));
    t("no times (film): not", !Grow.fits(l(0, 10, true, "").replaceAll("#EXT-X-PROGRAM.*\n", ""), B, T + 65000));
    Grow g = new Grow(); g.add(l(0, 5, true, "?s=1"), B); String x = g.list();
    t("newest piece waits, list stays open, starts at the beginning", names(x).equals("0 1 2 3") && !x.contains("ENDLIST") && x.contains("TIME-OFFSET=0")); t("full addresses", x.contains("http://a/x/p0.ts?s=1"));
    t("nothing new", !g.add(l(0, 5, true, "?s=1"), B) && names(g.list()).equals("0 1 2 3")); t("not stale at once", !g.stale(T + 200000)); g.add(l(0, 5, true, ""), B); t("then stale", g.stale(T + 200000) && !g.stale(T + 40000));
    t("grew: no piece twice", g.add(l(0, 9, true, "?s=2"), B) && names(g.list()).equals("0 1 2 3 4 5 6 7") && !g.stale(T + 200000)); t("old pieces keep their address", g.list().contains("p0.ts?s=1") && g.list().contains("p7.ts?s=2"));
    t("a list that starts later joins", g.add(l(6, 6, true, ""), B) && names(g.list()).equals("0 1 2 3 4 5 6 7 8 9 10") && count(g.list(), "DISCONTINUITY") == 0);
    t("a hole gets a mark", g.add(l(20, 3, true, ""), B) && names(g.list()).endsWith("9 10 11 20 21") && count(g.list(), "#EXT-X-DISCONTINUITY\n") == 1);
    g.finish(); g.finish(); x = g.list(); t("complete: newest piece too, closed", names(x).endsWith("21 22") && count(x, "ENDLIST") == 1 && !g.stale(T + 9999999));
    g = new Grow(); g.add(l(0, 3, true, ""), B); boolean good = true; for (int n = 4; n < 400; n++) { g.add(l(0, n, true, ""), B); good &= names(g.list()).split(" ").length == n - 1; } t("400 rounds, each piece once", good);
    System.out.println(ok + " ok, " + bad + " failed"); } }
