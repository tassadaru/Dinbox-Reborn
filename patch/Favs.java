package dinboxfix;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Base64;
import android.util.Log;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * fix11: local favourites. The favourites logic runs as a script in the portal page (assets/dinboxfix/favs.js);
 * this class is its storage and image helper, reachable from the script as window.DfxFav.
 *
 * Everything is stored in Dinbox's private app storage (no media/storage permission):
 *  - shared_prefs/dinboxfix_favourites.xml  the favourites records (JSON written by the script)
 *  - files/dinboxfix_thumbs.bin             all small logos/posters packed in one file, with their fingerprints
 *  - files/dinboxfix_iconhash.txt           fingerprints of channel logos seen in the list (for matching)
 * Backup and restore from a PC: FavsProvider (adb only) and installer\Backup-Favourites.bat / Restore-Favourites.bat.
 */
public final class Favs {
    private static final String TAG = "DinboxFix";
    private static final String PREFS = "dinboxfix_favourites";
    private static final String THUMBS = "dinboxfix_thumbs.bin";
    private static final String ICONHASH = "dinboxfix_iconhash.txt";

    private static Favs inst;
    private static WebView chromeSetOn;
    private static String script;

    private final Context ctx;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private WebView view;
    // key -> [hash, webp bytes]
    private final LinkedHashMap<String, Object[]> thumbs = new LinkedHashMap<String, Object[]>();
    private final LinkedHashMap<String, String> iconHash = new LinkedHashMap<String, String>();
    private final HashMap<String, String> greyCache = new HashMap<String, String>();
    private final HashSet<String> pending = new HashSet<String>();

    private Favs(Context c) {
        ctx = c;
        restoreFromBackupIfFlagged();
        readThumbs();
        readIconHash();
    }

    /** vy1.d: right after Dinbox registers its own JS interface on the portal WebView. */
    public static void attach(WebView v) {
        try {
            if (v == null) return;
            if (inst == null) inst = new Favs(v.getContext().getApplicationContext());
            inst.view = v;
            v.addJavascriptInterface(inst, "DfxFav");
            Log.i(TAG, "favourites: interface attached");
            Updater.start(v);   // startup step 1: update check
        } catch (Throwable t) {
            Log.w(TAG, "favourites: attach failed", t);
        }
    }

    /** StbPlayer$d.onPageFinished: load the favourites script into the portal page. */
    public static void inject(WebView view, String url) {
        try {
            if (view == null || url == null || !url.startsWith("http")) return;
            if (inst == null) attach(view);
            if (inst != null) inst.view = view;
            if (chromeSetOn != view) {
                chromeSetOn = view;
                view.setWebChromeClient(new WebChromeClient() {
                    @Override
                    public boolean onConsoleMessage(ConsoleMessage m) {
                        String s = m != null ? m.message() : null;
                        if (s != null && s.startsWith("DFX")) Log.i(TAG, s);
                        return true;
                    }
                    // Dinbox sets no WebChromeClient: without one the portal's dialogs are suppressed. Keep that.
                    @Override
                    public boolean onJsAlert(WebView v, String u, String msg, JsResult r) { r.cancel(); return true; }
                    @Override
                    public boolean onJsConfirm(WebView v, String u, String msg, JsResult r) { r.cancel(); return true; }
                    @Override
                    public boolean onJsPrompt(WebView v, String u, String msg, String d, JsPromptResult r) { r.cancel(); return true; }
                    @Override
                    public boolean onJsBeforeUnload(WebView v, String u, String msg, JsResult r) { r.confirm(); return true; }
                });
            }
            if (script == null) script = readAsset(view.getContext(), "dinboxfix/favs.js");
            if (script != null) view.evaluateJavascript(script, null);
            Updater.pageLoaded(view);
        } catch (Throwable t) {
            Log.w(TAG, "favourites: inject failed", t);
        }
    }

    /** Centered message in the page (player messages): ms = how long, 0 = until hideNote(). */
    public static void note(String msg, int ms) {
        if (inst != null) inst.callJs("window.DfxFavs&&DfxFavs.note(" + jsString(msg) + "," + ms + ")");
    }

    /** Run a line of script in the portal page (answers from the native windows). */
    static void js(String code) {
        if (inst != null) inst.callJs(code);
    }

    public static void hideNote() {
        if (inst != null) inst.callJs("window.DfxFavs&&DfxFavs.hideNote()");
    }

    static String jsString(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c < 32 || c > 126) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    // ---------------------------------------------------------------- script interface

    @JavascriptInterface
    public String load() {
        return prefs().getString("store", "");
    }

    @JavascriptInterface
    public void save(String json) {
        if (json == null) return;
        prefs().edit().putString("store", json).commit();
    }

    @JavascriptInterface
    public void log(String s) {
        Log.i(TAG, "DFX " + s);
    }

    /** "Dinbox Reborn <versionName> (<versionCode>)" of the installed app, for the start screen. */
    @JavascriptInterface
    public String version() {
        try {
            android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return "Dinbox Reborn " + pi.versionName + " (" + pi.versionCode + ")";
        } catch (Throwable t) {
            return "Dinbox Reborn";
        }
    }

    /** Start screen label: "update available" text (and the update dialog once per app start), see Updater. */
    /** Favourite profiles window: mode "who" (at start) or "menu" (Menu on the start screen); see Profiles. */
    @JavascriptInterface
    public void profiles(String json, String mode) {
        try { Profiles.show(view, json, mode); } catch (Throwable t) { Log.w(TAG, "profiles failed", t); }
    }

    /** A list window (Favorites options); see Profiles.choose. */
    @JavascriptInterface
    public void choose(String title, String itemsJson, String key) {
        try { Profiles.choose(view, title, itemsJson, key); } catch (Throwable t) { Log.w(TAG, "choose failed", t); }
    }

    @JavascriptInterface
    public String updateState() {
        try { return Updater.state(); } catch (Throwable t) { return "done"; }
    }

    @JavascriptInterface
    public String updateTick() {
        try { return Updater.tick(); } catch (Throwable t) { return ""; }
    }

    /** A short message at the bottom of the screen (works whatever the portal's design). */
    @JavascriptInterface
    public void toast(final String msg) {
        final WebView v = view;
        if (v == null || msg == null) return;
        v.post(new Runnable() { public void run() { try { android.widget.Toast.makeText(ctx, msg, 0).show(); } catch (Throwable t) { } } });
    }

    /** Download an image once, keep a small copy (fits w x h, WebP) and its fingerprint under key. */
    @JavascriptInterface
    public void thumb(final String key, final String url, final int w, final int h) {
        if (!okKey(key) || url == null || url.length() == 0) return;
        synchronized (this) {
            if (thumbs.containsKey(key) || pending.contains(key)) return;
            pending.add(key);
        }
        io.execute(new Runnable() {
            public void run() {
                String hash = "";
                try {
                    Bitmap b = fetch(url);
                    if (b != null) {
                        hash = dhash(b);
                        byte[] small = shrink(b, w, h);
                        b.recycle();
                        synchronized (Favs.this) { thumbs.put(key, new Object[] { hash, small }); }
                        synchronized (Favs.this) { iconHash.put(url, hash); }
                        writeThumbs();
                        writeIconHash();
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "favourites: image failed " + key + " " + t);
                }
                synchronized (Favs.this) { pending.remove(key); }
                callJs("window.DfxFavs&&DfxFavs.onThumb('" + key + "','" + hash + "')");
            }
        });
    }

    /** Fingerprint of an image already seen, or "". */
    @JavascriptInterface
    public synchronized String hashOf(String url) {
        String h = url == null ? null : iconHash.get(url);
        return h == null ? "" : h;
    }

    @JavascriptInterface
    public synchronized String thumbHash(String key) {
        Object[] t = thumbs.get(key);
        return t == null ? "" : (String) t[0];
    }

    /** Fingerprint the images at these URLs (one per line) that haven't been seen; then call DfxFavs.onHashes(). */
    @JavascriptInterface
    public void hashUrls(final String urls) {
        if (urls == null) return;
        io.execute(new Runnable() {
            public void run() {
                int n = 0;
                for (String u : urls.split("\n")) {
                    u = u.trim();
                    if (u.length() == 0) continue;
                    synchronized (Favs.this) { if (iconHash.containsKey(u)) continue; }
                    String h = "";
                    try {
                        Bitmap b = fetch(u);
                        if (b != null) { h = dhash(b); b.recycle(); }
                    } catch (Throwable t) { }
                    synchronized (Favs.this) { iconHash.put(u, h); }
                    n++;
                }
                if (n > 0) writeIconHash();
                callJs("window.DfxFavs&&DfxFavs.onHashes(" + n + ")");
            }
        });
    }

    /** The small image as a data: URI; grey=true gives the faded black-and-white version for unavailable items. */
    @JavascriptInterface
    public String img(String key, boolean grey) {
        Object[] t;
        synchronized (this) {
            t = thumbs.get(key);
            if (t == null) return "";
            if (!grey) return "data:image/webp;base64," + Base64.encodeToString((byte[]) t[1], Base64.NO_WRAP);
            String c = greyCache.get(key);
            if (c != null) return c;
        }
        try {
            byte[] d = (byte[]) t[1];
            Bitmap src = BitmapFactory.decodeByteArray(d, 0, d.length);
            if (src == null) return "";
            Bitmap out = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            Paint p = new Paint(2);
            ColorMatrix m = new ColorMatrix();
            m.setSaturation(0f);
            p.setColorFilter(new ColorMatrixColorFilter(m));
            p.setAlpha(110);
            c.drawBitmap(src, new Rect(0, 0, src.getWidth(), src.getHeight()), new Rect(0, 0, src.getWidth(), src.getHeight()), p);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            out.compress(Bitmap.CompressFormat.PNG, 100, bo);
            src.recycle();
            out.recycle();
            String uri = "data:image/png;base64," + Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP);
            synchronized (this) { greyCache.put(key, uri); }
            return uri;
        } catch (Throwable t2) {
            return "";
        }
    }

    /** Drop every stored image whose key is not in this list (one per line). */
    @JavascriptInterface
    public void keep(String keys) {
        if (keys == null) return;
        HashSet<String> k = new HashSet<String>();
        for (String s : keys.split("\n")) if (s.trim().length() > 0) k.add(s.trim());
        boolean changed = false;
        synchronized (this) {
            Iterator<String> it = thumbs.keySet().iterator();
            while (it.hasNext()) { String s = it.next(); if (!k.contains(s)) { it.remove(); greyCache.remove(s); changed = true; } }
        }
        if (changed) io.execute(new Runnable() { public void run() { writeThumbs(); } });
    }

    /** Sizes for the log: records, images and how many images. */
    @JavascriptInterface
    public String stats() {
        String s = prefs().getString("store", "");
        long tb = new File(ctx.getFilesDir(), THUMBS).length();
        int n;
        synchronized (this) { n = thumbs.size(); }
        return "records=" + s.length() + "B images=" + n + " imagefile=" + tb + "B";
    }

    // ---------------------------------------------------------------- images

    private static Bitmap fetch(String u) throws Exception {
        HttpURLConnection c = null;
        InputStream in = null;
        try {
            c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(10000);
            c.setInstanceFollowRedirects(true);
            if (c.getResponseCode() != 200) return null;
            in = c.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int r, total = 0;
            while ((r = in.read(buf)) > 0) { total += r; if (total > 3 * 1024 * 1024) return null; bo.write(buf, 0, r); }
            byte[] d = bo.toByteArray();
            return BitmapFactory.decodeByteArray(d, 0, d.length);
        } finally {
            try { if (in != null) in.close(); } catch (Throwable t) { }
            if (c != null) c.disconnect();
        }
    }

    /** 64-bit difference hash (9x8 grey, compare neighbours), drawn on white so transparent logos hash the same. */
    private static String dhash(Bitmap b) {
        Bitmap s = Bitmap.createBitmap(9, 8, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(s);
        c.drawColor(0xFFFFFFFF);
        c.drawBitmap(b, new Rect(0, 0, b.getWidth(), b.getHeight()), new Rect(0, 0, 9, 8), new Paint(2));
        long bits = 0;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                bits <<= 1;
                if (lum(s.getPixel(x, y)) > lum(s.getPixel(x + 1, y))) bits |= 1;
            }
        }
        s.recycle();
        String h = Long.toHexString(bits);
        while (h.length() < 16) h = "0" + h;
        return h;
    }

    private static int lum(int p) {
        return (((p >> 16) & 255) * 299 + ((p >> 8) & 255) * 587 + (p & 255) * 114) / 1000;
    }

    private static byte[] shrink(Bitmap b, int w, int h) {
        if (w <= 0) w = 96;
        if (h <= 0) h = 96;
        float sc = Math.min((float) w / b.getWidth(), (float) h / b.getHeight());
        if (sc > 1f) sc = 1f;
        int nw = Math.max(1, Math.round(b.getWidth() * sc)), nh = Math.max(1, Math.round(b.getHeight() * sc));
        Bitmap s = Bitmap.createScaledBitmap(b, nw, nh, true);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        s.compress(Bitmap.CompressFormat.WEBP, 80, bo);
        if (s != b) s.recycle();
        return bo.toByteArray();
    }

    // ---------------------------------------------------------------- files

    private SharedPreferences prefs() {
        return ctx.getSharedPreferences(PREFS, 0);
    }

    private void readThumbs() {
        File f = new File(ctx.getFilesDir(), THUMBS);
        if (!f.exists()) return;
        DataInputStream in = null;
        try {
            in = new DataInputStream(new FileInputStream(f));
            if (in.readInt() != 0x44465431) return; // "DFT1"
            int n = in.readInt();
            for (int i = 0; i < n; i++) {
                String k = in.readUTF(), h = in.readUTF();
                byte[] d = new byte[in.readInt()];
                in.readFully(d);
                thumbs.put(k, new Object[] { h, d });
            }
        } catch (Throwable t) {
            Log.w(TAG, "favourites: image file unreadable " + t);
        } finally {
            try { if (in != null) in.close(); } catch (Throwable t) { }
        }
    }

    private void writeThumbs() {
        ArrayList<Map.Entry<String, Object[]>> all;
        synchronized (this) { all = new ArrayList<Map.Entry<String, Object[]>>(thumbs.entrySet()); }
        File f = new File(ctx.getFilesDir(), THUMBS), tmp = new File(ctx.getFilesDir(), THUMBS + ".tmp");
        try {
            DataOutputStream o = new DataOutputStream(new FileOutputStream(tmp));
            o.writeInt(0x44465431);
            o.writeInt(all.size());
            for (Map.Entry<String, Object[]> e : all) {
                o.writeUTF(e.getKey());
                o.writeUTF((String) e.getValue()[0]);
                byte[] d = (byte[]) e.getValue()[1];
                o.writeInt(d.length);
                o.write(d);
            }
            o.close();
            tmp.renameTo(f);
        } catch (Throwable t) {
            Log.w(TAG, "favourites: image file write failed " + t);
        }
    }

    private void readIconHash() {
        try {
            File f = new File(ctx.getFilesDir(), ICONHASH);
            if (!f.exists()) return;
            String s = new String(readAll(new FileInputStream(f)), "UTF-8");
            for (String line : s.split("\n")) {
                int t = line.lastIndexOf('\t');
                if (t > 0) iconHash.put(line.substring(0, t), line.substring(t + 1));
            }
        } catch (Throwable t) { }
    }

    private void writeIconHash() {
        StringBuilder sb = new StringBuilder();
        synchronized (this) {
            while (iconHash.size() > 3000) { Iterator<String> it = iconHash.keySet().iterator(); it.next(); it.remove(); }
            for (Map.Entry<String, String> e : iconHash.entrySet()) sb.append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        }
        try {
            OutputStream o = new FileOutputStream(new File(ctx.getFilesDir(), ICONHASH));
            o.write(sb.toString().getBytes("UTF-8"));
            o.close();
        } catch (Throwable t) { }
    }

    /** A PC restore (FavsProvider, Restore-Favourites.bat) left files in files/dinboxfix_restore/: take them over once. */
    private void restoreFromBackupIfFlagged() {
        try {
            File dir = new File(ctx.getFilesDir(), "dinboxfix_restore");
            if (!dir.isDirectory()) return;
            File js = new File(dir, "store.json"), tb = new File(dir, "thumbs.bin");
            boolean done = false;
            if (js.exists()) {
                String s = new String(readAll(new FileInputStream(js)), "UTF-8").trim();
                if (s.startsWith("{")) { prefs().edit().putString("store", s).commit(); done = true; }
                js.delete();
            }
            if (tb.exists()) {
                if (tb.length() > 8) { copy(tb, new File(ctx.getFilesDir(), THUMBS)); done = true; }
                tb.delete();
            }
            dir.delete();
            if (done) Log.i(TAG, "favourites: restored from PC backup");
        } catch (Throwable t) {
            Log.w(TAG, "favourites: restore failed " + t);
        }
    }

    private static void copy(File a, File b) throws Exception {
        InputStream in = new FileInputStream(a);
        OutputStream o = new FileOutputStream(b);
        byte[] buf = new byte[16384];
        int r;
        while ((r = in.read(buf)) > 0) o.write(buf, 0, r);
        in.close();
        o.close();
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
        in.close();
        return bo.toByteArray();
    }

    private static String readAsset(Context c, String name) {
        try {
            return new String(readAll(c.getAssets().open(name)), "UTF-8");
        } catch (Throwable t) {
            Log.w(TAG, "favourites: script missing " + t);
            return null;
        }
    }

    private static boolean okKey(String k) {
        if (k == null || k.length() == 0 || k.length() > 64) return false;
        for (int i = 0; i < k.length(); i++) {
            char ch = k.charAt(i);
            if (!(ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch >= '0' && ch <= '9' || ch == '_')) return false;
        }
        return true;
    }

    private void callJs(final String js) {
        final WebView v = view;
        if (v == null) return;
        v.post(new Runnable() { public void run() { try { v.evaluateJavascript(js, null); } catch (Throwable t) { } } });
    }
}
