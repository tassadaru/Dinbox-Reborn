package dinboxfix;

import android.util.Log;
import android.util.SparseIntArray;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Dinbox fix (fix9): every audio track of an HLS stream reaches the player, so Dinbox's audio
 * menu has all of them.
 *
 * ExoPlayer 2.14 keeps only one audio track per HLS stream: its TS reader identifies HLS
 * elementary streams by stream type (all AAC tracks share one ID, the lowest PID wins), and
 * HlsSampleStreamWrapper (j90) maps audio by type to a single sample queue.
 * 1. tsTrackId(): in HLS mode, audio streams get an ID per PID instead of per stream type.
 * 2. track(): the first audio track keeps the normal type-mapped queue (so variant switching works
 *    as before); every further audio track gets its own sample queue before the wrapper is
 *    prepared, and becomes its own track group.
 */
public final class HlsTracks {
    private static final String TAG = "DinboxFix";
    private static final int PID_ID_BASE = 0x10000;

    private HlsTracks() { }

    /** xk1$b (TS PMT reader), HLS mode: track ID for an elementary stream. */
    public static int tsTrackId(int typeId, int streamType, int pid) {
        switch (streamType) {
            case 3: case 4:        // MPEG-1/2 audio
            case 15:               // AAC (ADTS)
            case 17:               // AAC (LATM)
            case 129: case 135:    // AC-3, E-AC-3
            case 130: case 138:    // DTS
            case 172:              // AC-4
                return PID_ID_BASE + pid;
            default:
                return typeId;
        }
    }

    /**
     * j90.o(id, type) (HlsSampleStreamWrapper.track): returns the sample queue for an extra audio
     * track, or null to let ExoPlayer's own code handle the call.
     */
    public static Object track(Object w, int id, int type) {
        if (type != 1) return null;
        try {
            int[] ids = (int[]) get(w, "B");
            Object[] queues = (Object[]) get(w, "A");
            if (ids != null && queues != null) {
                for (int k = 0; k < ids.length && k < queues.length; k++) if (ids[k] == id) return queues[k];
            }
            SparseIntArray byType = (SparseIntArray) get(w, "D");
            int mapped = byType == null ? -1 : byType.get(1, -1);
            if (mapped < 0 || ids == null || mapped >= ids.length || ids[mapped] == id) return null;
            if (((Boolean) get(w, "Z")).booleanValue()) return null;      // already prepared
            Method create = w.getClass().getDeclaredMethod("D", int.class, int.class);
            create.setAccessible(true);
            Object q = create.invoke(w, id, type);
            byType.put(1, mapped);                                         // first audio track stays the mapped one
            Log.i(TAG, "HLS: extra audio track " + Integer.toHexString(id) + " exposed");
            return q;
        } catch (Throwable t) {
            Log.w(TAG, "HLS extra audio track failed", t);
            return null;
        }
    }

    private static Object get(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }
}
