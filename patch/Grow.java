package dinboxfix;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * fix14: the recording of a programme that is still on air. The provider hands out a finished list of what was recorded
 * so far, so the player stopped at its end and opened the recording again. Here the list stays open: it is read again
 * and what is new is added, joined by the pieces' times. The newest piece may still be written, so it waits one turn.
 */
final class Grow {
    static final long FRESH_MS = 120000L, STALE_MS = 30000L;
    private final ArrayList<ListBridge.Piece> have = new ArrayList<ListBridge.Piece>();
    private ListBridge.Piece held;                  // the newest piece, not handed on yet
    private long end; private int target = 12, same;   // 12 s: Media3 gives a list up that doesn't change for 3.5 times this
    boolean done;
    int added;                                      // pieces that came after the first list

    /** A finished list whose last piece ended just now (and every piece has a time). */
    static boolean fits(String text, String base, long now) {
        if (!text.startsWith("#EXTM3U") || !text.contains("#EXT-X-ENDLIST") || !text.contains("#EXT-X-PROGRAM-DATE-TIME")) return false;
        List<ListBridge.Piece> ps = new ListBridge().read(text, base);
        if (ps.size() < 3) return false;
        for (ListBridge.Piece p : ps) if (p.pdt <= 0) return false;
        return Math.abs(now - endOf(ps.get(ps.size() - 1))) < FRESH_MS;
    }
    private static long endOf(ListBridge.Piece p) { return p.pdt + Math.round(p.dur * 1000); }

    /** A list was read. True = something new came with it. */
    synchronized boolean add(String text, String base) {
        List<ListBridge.Piece> ps = new ListBridge().read(text, base);
        boolean first = have.isEmpty(), news = false;
        long seen = held != null ? endOf(held) : end;
        ListBridge.Piece last = null;
        for (ListBridge.Piece p : ps) {
            if (p.pdt <= 0) continue;
            if (!first && p.pdt + Math.round(p.dur * 500) <= end) continue;             // handed on already
            if (last != null) hand(last, first);
            else if (held != null && p.pdt > held.pdt + Math.round(held.dur * 500)) hand(held, false);     // the new list begins after the piece that waits
            last = p;
        }
        if (last != null) { news = first || endOf(last) > seen + 500; held = last; }
        same = news ? 0 : same + 1;
        return news;
    }
    private void hand(ListBridge.Piece p, boolean first) {
        if (end > 0 && Math.abs(p.pdt - end) > 2000) p.disc = true;                     // a hole in the recording
        have.add(p); end = endOf(p); target = Math.max(target, (int) Math.ceil(p.dur));
        if (!first) added++;
    }
    /** This address brings nothing new any more: time for a fresh link. */
    synchronized boolean stale(long now) { return !done && same >= 2 && held != null && now - endOf(held) > STALE_MS; }
    /** The recording is complete. */
    synchronized void finish() { if (done) return; if (held != null) { hand(held, false); held = null; } done = true; }

    synchronized String list() {
        StringBuilder o = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-PLAYLIST-TYPE:EVENT\n#EXT-X-TARGETDURATION:").append(target)
                .append("\n#EXT-X-MEDIA-SEQUENCE:0\n#EXT-X-START:TIME-OFFSET=0,PRECISE=YES\n");   // from its beginning, not from its newest end
        for (ListBridge.Piece p : have) {
            if (p.disc) o.append("#EXT-X-DISCONTINUITY\n");
            for (String t : p.tags) o.append(t).append('\n');
            o.append("#EXT-X-PROGRAM-DATE-TIME:").append(ListBridge.iso(p.pdt)).append("\n#EXTINF:").append(String.format(Locale.US, "%.3f", p.dur)).append(",\n").append(p.uri).append('\n');
        }
        if (done) o.append("#EXT-X-ENDLIST\n");
        return o.toString();
    }
}
