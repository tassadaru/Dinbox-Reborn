package dinboxfix;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * One endless list for the player, whatever the provider does. The provider's list is handed on as it is until something
 * breaks it: pieces that are gone after a refusal, a jump in its times, or another source (the SD twin while the HD
 * channel is refused, and back). From then on the player gets our own list: its numbers go on without a hole, a
 * DISCONTINUITY mark stands at every seam, times go on. Sources are joined by their PROGRAM-DATE-TIME.
 */
final class ListBridge {
    static final class Piece { long seq, pdt; double dur; String uri; boolean disc; final ArrayList<String> tags = new ArrayList<String>(); }
    private static final class Entry { long no, out; Piece p; boolean disc; }
    private final ArrayList<Entry> win = new ArrayList<Entry>();       // what the player was given last
    private boolean own;                            // our own list (after the first seam)
    private String src;                             // the source of the last piece
    private long end = -1, endPdt, discPast;        // the last piece handed on: provider's number, when it ends; marks that left the window
    private double target = 1;
    int bridges; double lost;                       // for the log: seams; programme left out (> 0) or repeated (< 0) at the last one

    // ------------------------------------------------------------------ reading
    private long hSeq, hDisc; private int hTarget;
    private ArrayList<Piece> read(String text, String base) {
        ArrayList<Piece> ps = new ArrayList<Piece>();
        long pdt = 0; double dur = -1; boolean disc = false; ArrayList<String> tags = new ArrayList<String>(); String key = null, map = null;
        hSeq = 0; hDisc = 0; hTarget = 6;
        for (String s : text.split("\n")) {
            s = s.trim();
            if (s.length() == 0) continue;
            if (s.startsWith("#EXT-X-MEDIA-SEQUENCE:")) hSeq = num(s.substring(22), 0);
            else if (s.startsWith("#EXT-X-TARGETDURATION:")) hTarget = (int) num(s.substring(22), 6);
            else if (s.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:")) hDisc = num(s.substring(30), 0);
            else if (s.startsWith("#EXT-X-DISCONTINUITY")) disc = true;
            else if (s.startsWith("#EXTINF:")) { try { dur = Double.parseDouble(s.substring(8).split(",")[0].trim()); } catch (NumberFormatException e) { dur = hTarget; } }
            else if (s.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) { long t = date(s.substring(25)); if (t > 0) pdt = t; }
            else if (s.startsWith("#EXT-X-KEY:")) key = full(s, base);
            else if (s.startsWith("#EXT-X-MAP:")) map = full(s, base);
            else if (s.startsWith("#EXT-X-BYTERANGE") || s.startsWith("#EXT-X-GAP")) tags.add(s);
            else if (s.charAt(0) != '#' && dur >= 0) {
                Piece p = new Piece(); p.seq = hSeq + ps.size(); p.dur = dur; p.pdt = pdt; p.uri = abs(base, s); p.disc = disc;
                if (key != null) p.tags.add(key); if (map != null) p.tags.add(map); p.tags.addAll(tags);
                ps.add(p); if (pdt > 0) pdt += Math.round(dur * 1000); dur = -1; disc = false; tags.clear();
            }
        }
        return ps;
    }
    private static String abs(String base, String u) { try { return base == null ? u : new URL(new URL(base), u).toString(); } catch (Exception e) { return u; } }
    private static String full(String tag, String base) {
        int i = tag.indexOf("URI=\""), j = i < 0 ? -1 : tag.indexOf('"', i + 5);
        return j < 0 ? tag : tag.substring(0, i + 5) + abs(base, tag.substring(i + 5, j)) + tag.substring(j);
    }

    // ------------------------------------------------------------------ joining
    synchronized String apply(String text) { return apply(text, null, "hd"); }
    synchronized String apply(String text, String base, String from) {
        if (!text.startsWith("#EXTM3U") || text.contains("#EXT-X-STREAM-INF") || !text.contains("#EXTINF")) return text;
        List<Piece> ps = read(text, base);
        if (ps.isEmpty()) return text;
        Piece a = ps.get(0), z = ps.get(ps.size() - 1);
        target = Math.max(target, hTarget);
        boolean same = from.equals(src), hole = false;
        int i = 0;                                                     // the first piece that is new
        if (src == null) { }
        else if (same && z.seq >= end - 20 && a.seq <= end + 1) { while (i < ps.size() && ps.get(i).seq <= end) i++; }
        else if (same) hole = true;                                    // pieces are missing, or the numbers start again
        else {
            hole = true;
            if (endPdt > 0 && a.pdt > 0 && Math.abs(z.pdt - endPdt) < 90000) {
                while (i < ps.size() && ps.get(i).pdt + Math.round(ps.get(i).dur * 500) <= endPdt) i++;      // less than half a piece twice or left out
                if (i == ps.size()) {
                    if (z.pdt + Math.round(z.dur * 1000) > endPdt - 7000) return out(text);                    // nothing new there yet
                    i = Math.max(0, ps.size() - 3);                                                           // its clock is behind: its newest pieces
                }
            } else i = Math.max(0, ps.size() - 3);
        }
        if (src == null || (same && !hole && !own && !jump(ps, i))) {    // the provider's own list, nothing to mend
            src = from; win.clear(); discPast = hDisc;
            for (Piece p : ps) { Entry e = new Entry(); e.no = p.seq; e.p = p; e.disc = p.disc; e.out = p.pdt; win.add(e); }
            if (z.seq > end || end < 0) took(z);
            return text;
        }
        own = true; src = from;
        for (boolean first = true; i < ps.size(); i++, first = false) {
            Piece p = ps.get(i);
            long gap = p.pdt > 0 && endPdt > 0 ? p.pdt - endPdt : 0;
            boolean seam = first && hole || Math.abs(gap) > 2000;
            if (seam) { bridges++; lost = gap / 1000.0; }
            Entry last = win.get(win.size() - 1), e = new Entry();
            e.p = p; e.no = last.no + 1; e.disc = seam || p.disc; e.out = last.out > 0 ? last.out + Math.round(last.p.dur * 1000) : 0;
            win.add(e); took(p);
        }
        while (win.size() > 6) if (win.remove(0).disc) discPast++;
        return out(text);
    }
    private boolean jump(List<Piece> ps, int i) {
        long t = endPdt;
        for (; i < ps.size(); i++) { Piece p = ps.get(i); if (p.pdt > 0 && t > 0 && Math.abs(p.pdt - t) > 2000) return true; t = p.pdt > 0 ? p.pdt + Math.round(p.dur * 1000) : 0; }
        return false;
    }
    private void took(Piece p) { end = p.seq; endPdt = p.pdt > 0 ? p.pdt + Math.round(p.dur * 1000) : 0; }
    private String out(String text) {
        StringBuilder o = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:").append((int) Math.ceil(target)).append("\n#EXT-X-MEDIA-SEQUENCE:").append(win.get(0).no)
                .append("\n#EXT-X-DISCONTINUITY-SEQUENCE:").append(discPast).append('\n');
        for (Entry e : win) {
            if (e.disc) o.append("#EXT-X-DISCONTINUITY\n");
            for (String t : e.p.tags) o.append(t).append('\n');
            if (e.out > 0) o.append("#EXT-X-PROGRAM-DATE-TIME:").append(iso(e.out)).append('\n');
            o.append("#EXTINF:").append(String.format(Locale.US, "%.3f", e.p.dur)).append(",\n").append(e.p.uri).append('\n');
        }
        return o.toString();
    }

    private static long num(String s, long d) { try { return (long) Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return d; } }
    static long date(String s) {
        s = s.trim().replace("Z", "+0000").replaceAll("([+-]\\d\\d):(\\d\\d)$", "$1$2");
        if (s.contains(".")) s = s.replaceAll("\\.(\\d{3})\\d+", ".$1");
        for (String f : new String[] { "yyyy-MM-dd'T'HH:mm:ss.SSSZ", "yyyy-MM-dd'T'HH:mm:ssZ" }) try { return new SimpleDateFormat(f, Locale.US).parse(s).getTime(); } catch (Exception e) { }
        return 0;
    }
    static String iso(long t) { SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US); f.setTimeZone(TimeZone.getTimeZone("UTC")); return f.format(new Date(t)); }
}
