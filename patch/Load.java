package dinboxfix;

import androidx.media3.common.Timeline;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.LoadControl;

/** fix13: live channels may keep up to 90 s in reserve (Media3 stops at 50 s); films and recordings as before. */
public final class Load extends DefaultLoadControl {
    static final long CAP = Math.min(150000000L, Runtime.getRuntime().maxMemory() * 2 / 5);
    static volatile long used;                      // bytes in reserve
    @Override public boolean shouldContinueLoading(LoadControl.Parameters p) {
        boolean std = super.shouldContinueLoading(p);
        used = getAllocator(p.playerId).getTotalBytesAllocated();
        if (!live(p)) return std;
        return p.bufferedDurationUs < 90000000L && (used < CAP || p.bufferedDurationUs < 20000000L);
    }
    private final Timeline.Window w = new Timeline.Window();
    private final Timeline.Period q = new Timeline.Period();
    private boolean live(LoadControl.Parameters p) {
        try { return !p.timeline.isEmpty() && p.timeline.getWindow(p.timeline.getPeriodByUid(p.mediaPeriodId.periodUid, q).windowIndex, w).isLive(); } catch (Throwable t) { return false; }
    }
}
