package dinboxfix;

import java.util.ArrayList;

/**
 * The provider ends a viewing session 2 hours after it began, but which opening began it is not always known (after a
 * break, or another channel, an opening may start a new session or join the old one). So every opening is kept as a
 * possible start, and the app prepares for each: a wrong guess only means that the reserve is ready earlier.
 */
final class Sessions {
    static final long LENGTH = 7200000L, SAME = 30000L, LATE = 300000L;
    private final ArrayList<Long> starts = new ArrayList<Long>();        // wall clock, rising

    /** A channel was opened, or a new session began. True = kept (not within 30 s after another one). */
    synchronized boolean add(long now) {
        prune(now);
        if (!starts.isEmpty() && now - starts.get(starts.size() - 1) < SAME) return false;
        starts.add(now);
        while (starts.size() > 250) starts.remove(1);
        return true;
    }
    /** The next moment when a session may end; 0 = none known. */
    synchronized long next(long now) {
        for (long s : starts) if (s + LENGTH > now) return s + LENGTH;
        return 0;
    }
    /** Seconds from the nearest expected end to now; MAX_VALUE = none within 5 minutes. */
    synchronized long off(long now) {
        long best = Long.MAX_VALUE;
        for (long s : starts) { long d = now - (s + LENGTH); if (Math.abs(d) <= LATE && (best == Long.MAX_VALUE || Math.abs(d) < Math.abs(best * 1000))) best = Math.round(d / 1000.0); }
        return best;
    }
    /** A refusal ended: whatever began before is over. */
    synchronized void began(long now) { starts.clear(); starts.add(now); }
    synchronized int count() { return starts.size(); }
    private void prune(long now) {
        for (int i = starts.size() - 1; i >= 0; i--) if (starts.get(i) + LENGTH + LATE < now || starts.get(i) > now + 5000) starts.remove(i);   // over, or the clock was set back
    }
    synchronized String save() { StringBuilder b = new StringBuilder(); for (long s : starts) b.append(b.length() > 0 ? "," : "").append(s); return b.toString(); }
    synchronized void load(String t, long now) {
        starts.clear();
        for (String s : (t == null ? "" : t).split(",")) try { long v = Long.parseLong(s.trim()); if (starts.isEmpty() || v > starts.get(starts.size() - 1)) starts.add(v); } catch (NumberFormatException e) { }
        prune(now);
    }
}
