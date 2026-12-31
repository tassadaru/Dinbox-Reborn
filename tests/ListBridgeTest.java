package dinboxfix;
import java.util.*;
/** Checks what a player sees: numbers never go back or jump, each number keeps its piece, times go on, a mark at each change of source/hole. */
public class ListBridgeTest {
  static int ok, bad; static void t(String n, boolean c) { if (c) ok++; else bad++; System.out.println((c ? "PASS " : "FAIL ") + n); }
  static final long T = 1798200000000L;
  static String list(String s, long seq0, long firstSeq, int n, long t0, int hold, boolean pdtAll) {   // piece k starts at t0+(k-seq0)*6 s
    StringBuilder o = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:" + firstSeq + "\n");
    for (int i = 0; i < n; i++) { long k = firstSeq + i, p = t0 + (k - seq0) * 6000 + (hold > 0 && k >= hold ? 94000 : 0); if (pdtAll || i == 0) o.append("#EXT-X-PROGRAM-DATE-TIME:" + ListBridge.iso(p) + "\n"); o.append("#EXTINF:6.000,\n" + s + k + ".ts?st=1&e=2\n"); }
    return o.toString(); }
  static class Player { TreeMap<Long,String> uri = new TreeMap<>(); TreeMap<Long,Long> disc = new TreeMap<>(), pdt = new TreeMap<>(); String err = "";
    void see(String x) { long seq = 0, d = 0, p = 0; int rel = 0; double dur = 0; long k = 0;
      for (String s : x.split("\n")) { if (s.startsWith("#EXT-X-MEDIA-SEQUENCE:")) k = seq = Long.parseLong(s.substring(22)); else if (s.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:")) d = Long.parseLong(s.substring(30)); else if (s.equals("#EXT-X-DISCONTINUITY")) rel++;
        else if (s.startsWith("#EXT-X-PROGRAM")) p = ListBridge.date(s.substring(25)); else if (s.startsWith("#EXTINF")) dur = Double.parseDouble(s.substring(8).split(",")[0]);
        else if (!s.startsWith("#")) { String b = s.replaceAll("\\?.*|.*/", "");
          if (!uri.isEmpty() && k > uri.lastKey() + 1) err += " jump@" + k; if (uri.containsKey(k) && !uri.get(k).equals(b)) err += " changed@" + k;
          if (disc.containsKey(k) && disc.get(k) != d + rel) err += " mark@" + k; if (pdt.containsKey(k - 1) && Math.abs(p - pdt.get(k - 1) - 6000) > 5) err += " time@" + k;
          uri.put(k, b); disc.put(k, d + rel); pdt.put(k, p); k++; p += Math.round(dur * 1000); } }
      if (!uri.isEmpty() && seq < first) err += " back"; first = seq; } long first; }
  static String run(ListBridge b, Player p, String x, String base, String src) { String o = b.apply(x, base, src); p.see(o); return o; }
  public static void main(String[] a) {
    for (boolean all : new boolean[] { false, true }) { String m = all ? " (time on every piece)" : "";
      ListBridge b = new ListBridge(); Player p = new Player(); String x = "";
      for (int i = 0; i < 5; i++) { x = list("h", 100, 100 + i, 4, T, 0, all); t("untouched " + i + m, run(b, p, x, "http://a/x/l.m3u8", "hd").equals(x)); }
      // last piece 107 ends T+48 s; SD numbers 9000.. , same clock, shifted 2 s
      for (int i = 0; i < 12; i++) x = run(b, p, list("s", 9000, 9004 + i, 4, T + 2000, 0, all), "http://b/y/l.m3u8", "sd");
      t("SD joined without error" + m + p.err, p.err.isEmpty()); t("one seam" + m, b.bridges == 1); t("right piece: h107 then s9008" + m + " " + p.uri.get(108L) , "h107.ts".equals(p.uri.get(107L)) && "s9008.ts".equals(p.uri.get(108L))); t("left out 2 s" + m, Math.abs(b.lost - 2) < .01);
      t("absolute addresses" + m, x.contains("http://b/y/s90"));
      for (int i = 0; i < 12; i++) x = run(b, p, list("h", 100, 117 + i, 4, T, 0, all), "http://a/x/l.m3u8", "hd");
      t("back to HD without error" + m + p.err, p.err.isEmpty() && b.bridges == 2); System.out.println("   " + new ArrayList<>(p.uri.values()).subList(5, 26) + " " + p.disc.values());
      x = run(b, p, list("h", 100, 133, 4, T, 0, all), "http://a/x/l.m3u8", "hd"); t("hole after that" + m + p.err, p.err.isEmpty() && b.bridges == 3 && Math.abs(b.lost - 24 + 6 * (132 - 132)) < 25);
      b = new ListBridge(); p = new Player(); for (int i = 0; i < 9; i++) run(b, p, list("h", 100, 100 + i, 4, T, 107, true), "http://a/x/l.m3u8", "hd");
      t("94 s jump in the provider's times mended" + p.err, p.err.isEmpty() && b.bridges == 1 && b.lost == 94);
      b = new ListBridge(); p = new Player(); run(b, p, list("h", 100, 100, 4, T, 0, all), "http://a/x/l.m3u8", "hd"); run(b, p, list("h", 100, 108, 4, T, 0, all), "http://a/x/l.m3u8", "hd"); run(b, p, list("h", 100, 109, 4, T, 0, all), "http://a/x/l.m3u8", "hd");
      t("plain hole" + m + p.err, p.err.isEmpty() && b.lost == 24 && "h108.ts".equals(p.uri.get(104L)));
      b = new ListBridge(); p = new Player(); run(b, p, list("h", 100, 100, 4, T, 0, all), "http://a/x/l.m3u8", "hd"); for (int i = 0; i < 9; i++) run(b, p, list("s", 9000, 9000 + i, 4, T - 40000, 0, all), "http://b/y/l.m3u8", "sd");
      t("SD clock 40 s behind: its newest pieces" + m + p.err, p.err.isEmpty() && "s9001.ts".equals(p.uri.get(104L)));
      b = new ListBridge(); p = new Player(); for (int i = 0; i < 3; i++) run(b, p, list("h", 100, 100 + i, 4, T, 0, all), "http://a/x/l.m3u8", "hd"); run(b, p, list("h", 5, 5, 4, T + 36000, 0, all), "http://a/x/l.m3u8", "hd"); run(b, p, list("h", 5, 6, 4, T + 36000, 0, all), "http://a/x/l.m3u8", "hd");
      t("numbers start again" + m + p.err, p.err.isEmpty() && "h5.ts".equals(p.uri.get(106L)));
    }
    ListBridge b = new ListBridge(); Player p = new Player(); String n = list("h", 100, 100, 4, T, 0, false).replaceAll("#EXT-X-PROGRAM.*\n", ""); run(b, p, n, "http://a/l.m3u8", "hd"); run(b, p, n.replace("h1", "s1").replace(":100", ":700"), "http://b/l.m3u8", "sd"); t("no times at all: newest 3" + p.err, "s101.ts".equals(p.uri.get(104L)) && p.uri.size() == 7);
    b = new ListBridge(); String k = "#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:1\n#EXT-X-KEY:METHOD=AES-128,URI=\"k.key\"\n#EXTINF:6,\na1.ts\n#EXTINF:6,\na2.ts\n"; b.apply(k, "http://a/z/l.m3u8", "hd"); k = b.apply(k.replace(":1\n", ":9\n"), "http://a/z/l.m3u8", "hd"); t("keys stay, full address", k.contains("URI=\"http://a/z/k.key\""));
    b = new ListBridge(); p = new Player(); for (int i = 0; i < 3; i++) run(b, p, list("h", 100, 100 + i, 4, T, 0, true), "http://a/l.m3u8", "hd"); for (int i = 0; i < 9; i++) run(b, p, list("s", 9000, 9010 + i, 4, T + 2000, 0, true), "http://b/l.m3u8", "sd"); for (int i = 0; i < 4; i++) run(b, p, list("h", 100, 122 + i, 4, T, 0, true), "http://a/l.m3u8", "hd");
    boolean r = true; for (Map.Entry<Long,String> e : p.uri.entrySet()) { long kk = Long.parseLong(e.getValue().replaceAll("\\D", "")), w = kk >= 9000 ? T + 2000 + (kk - 9000) * 6000 : T + (kk - 100) * 6000; if (Math.abs(b.real(p.pdt.get(e.getKey()) + 3000) - w - 3000) > 5) { r = false; System.out.println("   " + e + " off " + (b.real(p.pdt.get(e.getKey()) + 3000) - w - 3000)); } } t("real programme time of every piece, over the seams", r);
    for (int late = 0; late < 6000; late += 1500) { // 4K clock 14 s ahead of its HD stand-in: content of a piece = its time - 14 s
      b = new ListBridge(); p = new Player(); double worst = 0; String was = null; TreeMap<Long,Long> con = new TreeMap<>();
      for (int step = 0; step < 90; step++) { long now = T + 600000 + step * 6000 + late; boolean sd = step >= 30 && step < 45; long off = sd ? 0 : 14000, kk = (now - T) / 6000 - 4; b.at = now;
        p.see(b.apply(list(sd ? "s" : "h", 0, kk, 4, T + off, 0, true), "http://a/l.m3u8", sd ? "sd" : "hd")); }
      Long last = null; for (Map.Entry<Long,String> e : p.uri.entrySet()) { long c = Long.parseLong(e.getValue().replaceAll("\\D", "")); if (last != null) worst = Math.max(worst, Math.abs((c - last - 1) * 6.0)); last = c; }
      t("clocks 14 s apart, joined by programme, worst " + worst + " s" + p.err, p.err.isEmpty() && b.bridges == 2 && worst <= 6); }
    System.out.println(ok + " ok, " + bad + " failed"); } }
