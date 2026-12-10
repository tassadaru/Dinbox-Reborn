package dinboxfix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.util.Log;
import android.webkit.WebView;

import org.json.JSONArray;

/**
 * fix11: the hold-OK menus (rule, 9 Dec 2026). A native list window that works with any remote (Fire TV, Xiaomi
 * Mi Box S, Google TV Streamer, ...): Favorites -> Play / Move... / Remove; other lists -> Play / Add or Remove
 * from favourites. The page script (favs.js) builds the lines; the chosen line goes back as
 * DfxFavs.onChoice(key, index). Shown through Dialogs, so it never covers the update window.
 */
final class Menus {
    private static final String TAG = "DinboxFix";

    private Menus() { }

    static void choose(final WebView v, final String title, final String itemsJson, final String key) {
        if (v == null) return;
        v.post(new Runnable() {
            public void run() {
                try {
                    Activity a = activity(v);
                    if (a == null) return;
                    JSONArray arr = new JSONArray(itemsJson);
                    CharSequence[] items = new CharSequence[arr.length()];
                    for (int i = 0; i < arr.length(); i++) items[i] = arr.optString(i);
                    Dialogs.show(new AlertDialog.Builder(a, 4)
                            .setTitle(title)
                            .setItems(items, new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface d, int w) {
                                    Favs.js("window.DfxFavs&&DfxFavs.onChoice(" + Favs.jsString(key) + "," + w + ")");
                                }
                            }));
                } catch (Throwable t) {
                    Log.w(TAG, "menu window failed", t);
                }
            }
        });
    }

    private static Activity activity(WebView v) {
        Context c = v.getContext();
        for (int i = 0; i < 6 && c != null; i++) {
            if (c instanceof Activity) return ((Activity) c).isFinishing() ? null : (Activity) c;
            if (!(c instanceof ContextWrapper)) break;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
