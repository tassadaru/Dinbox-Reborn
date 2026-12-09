package dinboxfix;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;

/**
 * fix11: one native window at a time. The update window and the profile windows ("Who's watching?", Menu on the
 * start screen) can want the screen at the same moment at start-up; the second one waits until the first closes.
 * A window opened from a button of another window (a follow-up step) is shown at once with now().
 */
final class Dialogs {
    private static final Handler ui = new Handler(Looper.getMainLooper());
    private static final ArrayList<AlertDialog.Builder> queue = new ArrayList<AlertDialog.Builder>();
    private static AlertDialog current;

    private Dialogs() { }

    /** Show now, or after the window that is open. Call on the main thread. */
    static void show(AlertDialog.Builder b) {
        if (current != null && current.isShowing()) { queue.add(b); return; }
        open(b);
    }

    /** A follow-up window from a button of the open one. */
    static void now(AlertDialog.Builder b) {
        open(b);
    }

    static boolean busy() {
        return current != null && current.isShowing();
    }

    private static void open(AlertDialog.Builder b) {
        b.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface d) {
                if (d == current) current = null;
                ui.post(new Runnable() {
                    public void run() {
                        if ((current == null || !current.isShowing()) && !queue.isEmpty()) open(queue.remove(0));
                    }
                });
            }
        });
        current = b.show();
    }
}
