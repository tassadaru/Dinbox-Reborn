package dinboxfix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.util.Log;
import android.webkit.WebView;
import android.widget.EditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * fix11: favourite profiles (people on one TV). The lists live in the page script (favs.js); this class only shows
 * the native windows, which work with the remote and bring up Fire TV's keyboard for names:
 *  - "who":  "Cine se uită? / Who's watching?" at start (2+ profiles)
 *  - "menu": Menu on the start screen, or hold OK there (remotes without Menu): pick a profile, new profile,
 *    rename the active one, delete one.
 * choose(): a plain list window, used for the Favorites options (hold OK: Remove / Move / Order) so remotes
 * without Menu and rewind/forward (Xiaomi Mi Box, Google TV Streamer, ...) can reorder favourites.
 * The answer goes back to the page as DfxFavs.onProfile(action, id, name).
 * The main profile ("Principal") is the one synced with the provider account; it can be renamed, not deleted.
 */
final class Profiles {
    private static final String TAG = "DinboxFix";

    private Profiles() { }

    static final class P {
        String id, name;
        boolean main, active;
        int ch, vod;
    }

    static void show(final WebView v, final String json, final String mode) {
        if (v == null) return;
        v.post(new Runnable() {
            public void run() {
                try {
                    Activity a = activity(v);
                    if (a == null) return;
                    ArrayList<P> list = parse(json);
                    if (list.isEmpty()) return;
                    if ("who".equals(mode)) who(a, list); else menu(a, list);
                } catch (Throwable t) {
                    Log.w(TAG, "profiles: window failed", t);
                }
            }
        });
    }

    /** A plain list window (Favorites options, order); the chosen line goes back as DfxFavs.onChoice(key, index). */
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
                    Log.w(TAG, "choice window failed", t);
                }
            }
        });
    }

    private static void who(final Activity a, final ArrayList<P> list) {
        CharSequence[] items = new CharSequence[list.size()];
        for (int i = 0; i < list.size(); i++) items[i] = label(list.get(i));
        Dialogs.show(new AlertDialog.Builder(a, 4)
                .setTitle("Cine se uită? / Who's watching?")
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { answer("select", list.get(w).id, null); }
                }));
    }

    private static void menu(final Activity a, final ArrayList<P> list) {
        final ArrayList<CharSequence> items = new ArrayList<CharSequence>();
        for (P p : list) items.add(label(p));
        final int nProfiles = list.size();
        items.add("+  Profil nou / New profile");
        items.add("✎  Redenumește profilul activ / Rename");
        boolean canDelete = false;
        for (P p : list) if (!p.main) canDelete = true;
        if (canDelete) items.add("✕  Șterge un profil / Delete a profile");
        final boolean del = canDelete;
        Dialogs.show(new AlertDialog.Builder(a, 4)
                .setTitle("Profiluri favorite / Favourite profiles")
                .setItems(items.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        if (w < nProfiles) { answer("select", list.get(w).id, null); return; }
                        if (w == nProfiles) { askName(a, "Profil nou / New profile", "", null); return; }
                        if (w == nProfiles + 1) {
                            for (P p : list) if (p.active) askName(a, "Redenumește / Rename", p.name, p.id);
                            return;
                        }
                        if (del && w == nProfiles + 2) pickToDelete(a, list);
                    }
                }));
    }

    private static void askName(final Activity a, String title, String start, final String renameId) {
        final EditText e = new EditText(a);
        e.setSingleLine(true);
        e.setText(start);
        e.setSelectAllOnFocus(true);
        e.setHint("Nume / Name");
        Dialogs.now(new AlertDialog.Builder(a, 4)
                .setTitle(title)
                .setView(e)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String n = e.getText() == null ? "" : e.getText().toString().trim();
                        if (renameId == null) answer("add", "", n);
                        else if (n.length() > 0) answer("rename", renameId, n);
                    }
                })
                .setNegativeButton("Anulează / Cancel", null));
    }

    private static void pickToDelete(final Activity a, ArrayList<P> list) {
        final ArrayList<P> others = new ArrayList<P>();
        for (P p : list) if (!p.main) others.add(p);
        CharSequence[] items = new CharSequence[others.size()];
        for (int i = 0; i < others.size(); i++) items[i] = label(others.get(i));
        Dialogs.now(new AlertDialog.Builder(a, 4)
                .setTitle("Șterge profilul / Delete profile")
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        final P p = others.get(w);
                        Dialogs.now(new AlertDialog.Builder(a, 4)
                                .setTitle("Ștergi profilul „" + p.name + "”? / Delete this profile?")
                                .setMessage("Favoritele lui (" + p.ch + " canale, " + p.vod + " filme) se pierd. "
                                        + "Nu se poate anula.\n\nIts favourites (" + p.ch + " channels, " + p.vod
                                        + " films) are lost. This can't be undone.")
                                .setPositiveButton("Șterge / Delete", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface d2, int w2) { answer("delete", p.id, null); }
                                })
                                .setNegativeButton("Anulează / Cancel", null));
                    }
                }));
    }

    private static CharSequence label(P p) {
        return (p.active ? "✓  " : "     ") + p.name + "  (" + p.ch + " canale, " + p.vod + " filme)"
                + (p.main ? "  · sincronizat cu furnizorul" : "");
    }

    private static void answer(String action, String id, String name) {
        Favs.js("window.DfxFavs&&DfxFavs.onProfile(" + Favs.jsString(action) + "," + Favs.jsString(id == null ? "" : id)
                + "," + Favs.jsString(name == null ? "" : name) + ")");
    }

    private static ArrayList<P> parse(String json) throws Exception {
        ArrayList<P> out = new ArrayList<P>();
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            P p = new P();
            p.id = o.optString("id", "");
            p.name = o.optString("name", "");
            p.main = o.optBoolean("main");
            p.active = o.optBoolean("active");
            p.ch = o.optInt("ch");
            p.vod = o.optInt("vod");
            if (p.id.length() > 0) out.add(p);
        }
        return out;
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
