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
    // fix14, measured by the sound (Seam): the stand-in's clock against the channel's own, in ms; null = not known. Then the
    // first piece of the other source starts at its picture key nearest to where the last one ended.
    Long exact; long reserve = 20000;               // reserve: what the player has left (ms); it can wait for a late stand-in until 7 s are left
    private long waits;
    private boolean canWait(long need) { if (waits == 0) waits = this.at; return reserve > need && this.at - waits < 15000; }
    interface Keys { double[] of(Piece p); }        // where the picture can start, in seconds after the piece's start; null = unknown
    Keys keys;
    static final String CUT = "#dfxcut=";
    private long asked, first;                      // the last piece the player asked for (our number); the oldest one in the provider's last list
    /** The player asks for this piece. */
    synchronized void asked(String uri) { for (Entry e : win) if (e.p.uri.equals(uri)) asked = Math.max(asked, e.no); }
    /** This piece is no longer in the provider's list. */
    synchronized boolean gone(String uri) {
        int at = win.size() - 1; while (at >= 0 && !win.get(at).p.uri.equals(uri)) at--;
        if (at < 0) return false;
        for (int i = at + 1; i < win.size(); i++) if (win.get(i).disc) return true;       // of the source before
        return win.get(at).p.seq < first;
    }
    int bridges; double lost;                       // for the log: seams; programme left out (> 0) or repeated (< 0) at the last one

    // ------------------------------------------------------------------ reading
    private long hSeq, hDisc; private int hTarget;
    ArrayList<Piece> read(String text, String base) {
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
        lead(from, z);
        boolean sure = !same && src != null && exact != null;
        long skew = same || src == null ? 0 : sure ? ("sd".equals(from) ? exact : -exact) : skew(src, from);        // this source's clock against the other's (a 4K channel and its HD stand-in: ~14 s)
        int i = 0;                                                     // the first piece that is new
        if (src == null) { }
        else if (same && z.seq >= end - 20 && a.seq <= end + 1) { while (i < ps.size() && ps.get(i).seq <= end) i++; }
        else if (same) hole = true;                                    // pieces are missing, or the numbers start again
        else {
            hole = true;
            if (sure && endPdt > 0 && a.pdt > 0 && Math.abs(z.pdt - skew - endPdt) < 90000) {
                long at = endPdt + skew;                                                                      // that moment on the new source's clock
                while (i < ps.size() && ends(ps.get(i)) <= at + 300) i++;
                if (i == ps.size()) {
                    if (canWait(7000)) return out(text);                                                      // not there yet: it comes
                    i = ps.size() - 1;                                                                        // no more time: its newest piece
                } else if (ps.get(i).pdt < at - 300) {
                    Piece p = ps.get(i); double d = (at - p.pdt) / 1000.0, best = 0;
                    double[] k = keys == null || p.tags.size() > 0 ? null : keys.of(p);
                    if (k != null) for (double t : k) if (t < p.dur - 0.5 && Math.abs(t - d) < Math.abs(best - d)) best = t;
                    if (Math.abs(p.dur - d) < Math.abs(best - d) && (i + 1 < ps.size() || canWait(12000))) { if (++i == ps.size()) return out(text); }  // the next piece is nearer
                    else if (best > 0.3) ps.set(i, from(p, best));
                }
            } else if (endPdt > 0 && a.pdt > 0 && Math.abs(z.pdt - skew - endPdt) < 90000) {
                while (i < ps.size() && ps.get(i).pdt - skew + Math.round(ps.get(i).dur * 500) <= endPdt) i++;      // less than half a piece twice or left out
                if (i == ps.size()) {
                    if (z.pdt - skew + Math.round(z.dur * 1000) > endPdt - 7000) return out(text);             // nothing new there yet
                    i = Math.max(0, ps.size() - 3);                                                           // its clock is behind: its newest pieces
                }
            } else i = Math.max(0, ps.size() - 3);
        }
        if (src == null || (same && !hole && !own && !jump(ps, i))) {    // the provider's own list, nothing to mend
            ArrayList<Entry> kept = new ArrayList<Entry>();             // fix14: a piece took so long that the next ones left the provider's list: they stay in ours, or the player stops for good
            if (same && asked > 0) for (Entry e : win) if (e.p.seq < a.seq && e.no >= asked) kept.add(e);
            while (kept.size() > 12) kept.remove(0);
            src = from; win.clear(); discPast = hDisc; first = a.seq;
            win.addAll(kept); for (Entry e : kept) if (e.disc) discPast--;
            for (Piece p : ps) { Entry e = new Entry(); e.no = p.seq; e.p = p; e.disc = p.disc; e.out = p.pdt; win.add(e); }
            if (z.seq > end || end < 0) took(z);
            return kept.isEmpty() ? text : out(text);
        }
        own = true; src = from; waits = 0; first = a.seq;
        for (boolean head = true; i < ps.size(); i++, head = false) {
            Piece p = ps.get(i);
            long gap = p.pdt > 0 && endPdt > 0 ? p.pdt - (head ? skew : 0) - endPdt : 0;
            boolean seam = head && hole || Math.abs(gap) > 2000;
            if (seam) { bridges++; lost = gap / 1000.0; }
            Entry last = win.get(win.size() - 1), e = new Entry();
            e.p = p; e.no = last.no + 1; e.disc = seam || p.disc; e.out = last.out > 0 ? last.out + Math.round(last.p.dur * 1000) : 0;
            win.add(e); took(p);
            long off = p.pdt > 0 && e.out > 0 ? p.pdt - e.out : 0;
            if (Math.abs(off - (moved.isEmpty() ? 0 : moved.get(moved.size() - 1)[1])) > 200) { moved.add(new long[] { e.out, off }); if (moved.size() > 60) moved.remove(0); }
        }
        while (win.size() > 6 && (asked == 0 || win.get(0).no < asked || win.size() > 18)) if (win.remove(0).disc) discPast++;
        return out(text);
    }
    private final ArrayList<long[]> moved = new ArrayList<long[]>();    // our times go on without a gap; from when on the provider's differ, and by how much
    /** The provider's own time for a time of our list (fix14: Pause asks for the recording of that moment). */
    synchronized long real(long t) { long off = 0; for (long[] m : moved) if (t >= m[0]) off = m[1]; return t + off; }
    // How far each source's newest piece is ahead of this TV's clock (its last 10 lists). Two sources of the same programme
    // that differ by more than 8 s have different clocks: joined by the times alone, that much would be shown twice.
    long at;                                        // the TV's clock when the list came; 0 = not known
    private final java.util.HashMap<String, ArrayList<Long>> leads = new java.util.HashMap<String, ArrayList<Long>>();
    private void lead(String from, Piece z) {
        if (at <= 0 || z.pdt <= 0) return;
        ArrayList<Long> l = leads.get(from); if (l == null) leads.put(from, l = new ArrayList<Long>());
        l.add(z.pdt + Math.round(z.dur * 1000) - at); if (l.size() > 10) l.remove(0);
    }
    private long skew(String was, String now) {
        ArrayList<Long> a = leads.get(was), b = leads.get(now); if (a == null || b == null) return 0;
        long d = java.util.Collections.max(b) - java.util.Collections.max(a);
        return Math.abs(d) < 8000 || Math.abs(d) > 90000 ? 0 : d;
    }
    private static long ends(Piece p) { return p.pdt + Math.round(p.dur * 1000); }
    /** The same piece from this second on (Fix13.Src cuts it when the player asks for it). */
    private static Piece from(Piece p, double s) {
        Piece q = new Piece(); q.seq = p.seq; q.pdt = p.pdt + Math.round(s * 1000); q.dur = p.dur - s; q.disc = p.disc; q.uri = p.uri + CUT + s; return q;
    }
    /** The provider's time of a piece of the last list; 0 = not known. */
    synchronized long timeOf(String uri) { for (Entry e : win) if (e.p.uri.equals(uri)) return e.p.pdt; return 0; }
    synchronized String source() { return src; }
    synchronized long lastEnd() { return endPdt; }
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
