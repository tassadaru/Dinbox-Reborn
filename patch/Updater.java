package dinboxfix;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * fix11: self-update from the Dinbox Reborn GitHub releases.
 *
 * First thing at app start (and every 12 h while it stays on) it reads the latest published release
 * (api.github.com/repos/tassadaru/Dinbox-Reborn/releases/latest). The release text carries a line
 * "dinbox-reborn-update versionCode=N sha256=H" (an HTML comment written by scripts/release-notes.py).
 * If N is higher than the installed build, the start screen shows "update available" under the version
 * and, once per app start, a dialog: Update / Later / Skip this version.
 *
 * Update: the APK is streamed from GitHub straight into an Android install session (no copy in storage),
 * its SHA-256 is checked against the release, then Fire OS shows its own install screen (press Install).
 * Same package and same signing key, so the login, settings and favourites stay.
 * Needs "Install unknown apps" allowed for Dinbox (Fire OS asks; the dialog explains where). Fire OS closes Dinbox
 * when that switch is turned on, so a downloaded and checked update is kept (its install session id is saved)
 * and, when Dinbox is opened again, the install screen comes back at once, without downloading again.
 *
 * Nothing about the device or the user is sent: one plain GET to GitHub, one download.
 * The provider portal's own updater (updateApp) is switched off (bool isAutoupdaterEnabled = false).
 */
public final class Updater {
    private static final String TAG = "DinboxFix";
    static final String API = "https://api.github.com/repos/tassadaru/Dinbox-Reborn/releases/latest";
    private static final String PREFS = "dinboxfix_update";
    private static final String ACTION = "tv.dinboxtv.stb.dinboxfix.INSTALL_STATUS";
    private static final long RECHECK = 12L * 3600 * 1000;
    private static final Pattern MARK = Pattern.compile("dinbox-reborn-update\\s+versionCode=(\\d+)(?:\\s+sha256=([0-9a-fA-F]{64}))?");
    private static final Pattern FIX = Pattern.compile("fix(\\d+)");

    private static final Handler ui = new Handler(Looper.getMainLooper());
    private static WebView view;
    private static Context app;
    private static boolean started, asked, busy, receiverOn, resumeTried;
    // 0 = not started, 1 = checking, 2 = done (the page script waits for 2 before the channel list goes out)
    private static volatile int state;
    // the release found (null = none newer)
    private static volatile String rName, rUrl, rSha;
    private static volatile long rCode, rSize;

    private Updater() { }

    /**
     * From Favs.attach (the portal WebView is created, before the page loads): the update check is the first
     * thing the app does. Startup order: 1. update check, 2. channel list (the page script holds it until the
     * check is done, at most 8 s), 3. favourites.
     */
    static void start(WebView v) {
        if (v != null) view = v;
        if (started || v == null) return;
        started = true;
        app = v.getContext().getApplicationContext();
        state = 1;
        check();
        ui.postDelayed(new Runnable() {
            public void run() {
                check();
                ui.postDelayed(this, RECHECK);
            }
        }, RECHECK);
    }

    /** From Favs.inject (page loaded): an update downloaded before Dinbox was closed is offered again first. */
    static void pageLoaded(WebView v) {
        if (v != null) view = v;
        if (resumeTried || app == null) return;
        resumeTried = true;
        ui.postDelayed(new Runnable() { public void run() { resumeSaved(); } }, 1500);
    }

    /** "checking" while the startup update check runs, then "done". */
    static String state() { return state == 1 ? "checking" : "done"; }

    /** Called by the start-screen version label (every 0.7 s while it is on screen). Returns the extra label text. */
    static String tick() {
        if (rUrl == null) return "";
        if (!asked && !busy && !skipped()) {
            asked = true;
            if (continueAfterPermission()) {   // the user already chose Update, then turned on Install unknown apps
                Log.i(TAG, "update: Install unknown apps is on now, continuing with " + rName);
                ui.post(new Runnable() { public void run() { download(); } });
            } else {
                ui.post(new Runnable() { public void run() { offer(); } });
            }
        }
        return busy ? "Se descarcă actualizarea…" : "Actualizare disponibilă: " + shortName(rName);
    }

    private static void check() {
        new Thread(new Runnable() {
            public void run() {
                try {
                    PackageInfo me = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
                    JSONObject rel = new JSONObject(get(API));
                    String tag = rel.optString("tag_name", "");
                    String body = rel.optString("body", "");
                    if (rel.optBoolean("draft") || rel.optBoolean("prerelease")) return;
                    JSONArray assets = rel.optJSONArray("assets");
                    JSONObject apk = null;
                    for (int i = 0; assets != null && i < assets.length(); i++) {
                        JSONObject a = assets.optJSONObject(i);
                        String n = a == null ? "" : a.optString("name", "");
                        if (n.startsWith("Dinbox-") && n.endsWith(".apk")) { apk = a; break; }
                    }
                    if (apk == null) { Log.i(TAG, "update: latest release " + tag + " has no APK"); return; }
                    long code = 0; String sha = null;
                    Matcher m = MARK.matcher(body);
                    if (m.find()) { code = Long.parseLong(m.group(1)); sha = m.group(2); }
                    String digest = apk.optString("digest", "");
                    if (sha == null && digest.startsWith("sha256:")) sha = digest.substring(7);
                    if (code == 0) {   // release text not written yet: only a higher fix number counts
                        int theirs = fixNo(tag), mine = fixNo(me.versionName);
                        if (theirs > mine && mine > 0) code = Long.MAX_VALUE;
                    }
                    if (code <= me.versionCode) { Log.i(TAG, "update: up to date (" + me.versionCode + ", latest " + tag + ")"); return; }
                    if (sha == null) { Log.i(TAG, "update: " + tag + " is newer but has no SHA-256, not offered"); return; }
                    rName = tag.startsWith("v") ? tag.substring(1) : tag;
                    rSha = sha.toLowerCase();
                    rSize = apk.optLong("size");
                    rCode = code;
                    rUrl = apk.optString("browser_download_url", "");
                    Log.i(TAG, "update: " + rName + " (" + code + ") available, " + rSize + " bytes");
                } catch (Throwable t) {
                    Log.i(TAG, "update: check failed: " + t);
                } finally {
                    state = 2;
                }
            }
        }, "dfx-update-check").start();
    }

    private static void offer() {
        final Activity a = activity();
        if (a == null || rUrl == null) { asked = false; return; }
        String mine = "";
        try { PackageInfo me = app.getPackageManager().getPackageInfo(app.getPackageName(), 0); mine = me.versionName + " (" + me.versionCode + ")"; } catch (Throwable t) { }
        String mb = rSize > 0 ? Math.round(rSize / 1048576.0) + " MB" : "";
        String code = rCode == Long.MAX_VALUE ? "" : " (" + rCode + ")";
        String msg = "Este disponibilă o versiune nouă: Dinbox Reborn " + rName + code + ".\n"
                + "Ai acum: " + mine + ".\n"
                + "Se descarcă " + mb + " de pe GitHub. Contul, setările și favoritele rămân.\n\n"
                + "A new version is available: " + rName + ". You have " + mine + ". "
                + mb + " download from GitHub; login, settings and favourites are kept.";
        try {
            new AlertDialog.Builder(a, 4)
                    .setTitle("Actualizare Dinbox Reborn / Update")
                    .setMessage(msg)
                    .setPositiveButton("Actualizează / Update", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) { checkPermissionThenDownload(); }
                    })
                    .setNeutralButton("Mai târziu / Later", null)
                    .setNegativeButton("Sari peste / Skip", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) { skip(); }
                    })
                    .show();
            Log.i(TAG, "update: offered " + rName);
        } catch (Throwable t) {
            asked = false;
            Log.w(TAG, "update: dialog failed", t);
        }
    }

    private static void checkPermissionThenDownload() {
        boolean allowed = true;
        try { if (Build.VERSION.SDK_INT >= 26) allowed = app.getPackageManager().canRequestPackageInstalls(); } catch (Throwable t) { }
        if (allowed) { download(); return; }
        final Activity a = activity();
        if (a == null) { download(); return; }
        String msg = "Fire TV trebuie să permită instalarea de către Dinbox (o singură dată):\n"
                + "Setări → My Fire TV → Developer Options → Install unknown apps → Dinbox: ON.\n"
                + "Fire TV închide Dinbox când activezi opțiunea: deschide Dinbox din nou și actualizarea continuă singură.\n\n"
                + "Fire TV must allow Dinbox to install apps (once): Settings → My Fire TV → "
                + "Developer Options → Install unknown apps → Dinbox: ON. Fire TV closes Dinbox when you turn it on: open Dinbox again and the update continues by itself.";
        try {
            new AlertDialog.Builder(a, 4)
                    .setTitle("Permisiune necesară / Permission needed")
                    .setMessage(msg)
                    .setPositiveButton("Continuă / Continue", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) { download(); }
                    })
                    .setNeutralButton("Deschide setările / Settings", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) { openUnknownSources(); }
                    })
                    .setNegativeButton("Anulează / Cancel", null)
                    .show();
        } catch (Throwable t) {
            download();
        }
    }

    private static void openUnknownSources() {
        try { app.getSharedPreferences(PREFS, 0).edit().putLong("go", rCode).commit(); } catch (Throwable t) { }
        Activity a = activity();
        Context c = a != null ? a : app;
        try {
            Intent i = new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + app.getPackageName()));
            if (a == null) i.addFlags(0x10000000);
            c.startActivity(i);
            asked = false;   // ask again when the user is back on the start screen
            return;
        } catch (Throwable t) { }
        try {
            Intent i = new Intent("android.settings.SETTINGS");
            if (a == null) i.addFlags(0x10000000);
            c.startActivity(i);
            asked = false;
        } catch (Throwable t) {
            Favs.note("Deschide manual: Setări → My Fire TV → Developer Options → Install unknown apps → Dinbox", 8000);
        }
    }

    private static void download() {
        if (busy || rUrl == null) return;
        busy = true;
        final String url = rUrl, sha = rSha, name = rName;
        final long size = rSize;
        new Thread(new Runnable() {
            public void run() {
                PackageInstaller.Session s = null;
                int sid = -1;
                try {
                    long free = app.getFilesDir().getUsableSpace();
                    if (size > 0 && free < size * 2 + 50L * 1048576) {
                        fail("Spațiu insuficient pe Fire TV pentru actualizare (" + (free / 1048576) + " MB liberi).\nNot enough free space (" + (free / 1048576) + " MB free).");
                        return;
                    }
                    PackageInstaller pi = app.getPackageManager().getPackageInstaller();
                    PackageInstaller.SessionParams p = new PackageInstaller.SessionParams(1);   // MODE_FULL_INSTALL
                    p.setAppPackageName(app.getPackageName());
                    if (size > 0) p.setSize(size);
                    sid = pi.createSession(p);
                    s = pi.openSession(sid);
                    HttpURLConnection c = open(url);
                    long total = size > 0 ? size : c.getContentLength();
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    InputStream in = c.getInputStream();
                    OutputStream out = s.openWrite("base.apk", 0, total > 0 ? total : -1);
                    byte[] buf = new byte[65536];
                    long done = 0; int lastPct = -1; int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        md.update(buf, 0, n);
                        done += n;
                        int pct = total > 0 ? (int) (done * 100 / total) : -1;
                        if (pct != lastPct && (pct % 2 == 0 || pct < 0)) {
                            lastPct = pct;
                            String prog = pct >= 0 ? pct + "% (" + done / 1048576 + "/" + total / 1048576 + " MB)" : done / 1048576 + " MB";
                            Favs.note("Se descarcă actualizarea " + name + "… " + prog + "\nDownloading update…", 0);
                        }
                    }
                    in.close();
                    s.fsync(out);
                    out.close();
                    String got = hex(md.digest());
                    if (!got.equalsIgnoreCase(sha)) {
                        s.abandon(); s = null;
                        fail("Descărcarea nu corespunde (SHA-256 greșit), nu instalez. Încearcă mai târziu.\nThe download doesn't match the release (wrong SHA-256); not installed.");
                        Log.w(TAG, "update: SHA-256 mismatch " + got + " != " + sha);
                        return;
                    }
                    Log.i(TAG, "update: downloaded " + done + " bytes, SHA-256 OK, asking Fire OS to install");
                    app.getSharedPreferences(PREFS, 0).edit().putInt("sid", sid).putLong("scode", rCode).putString("sname", name).commit();
                    Favs.note("Descărcare completă. Apasă Install pe ecranul următor.\nDownload complete. Press Install on the next screen.", 0);
                    commit(s);
                    s.close(); s = null;
                } catch (Throwable t) {
                    Log.w(TAG, "update: download/install failed", t);
                    if (s != null) try { s.abandon(); } catch (Throwable x) { }
                    fail("Actualizarea a eșuat (" + t.getClass().getSimpleName() + "). Încearcă mai târziu.\nUpdate failed; try again later.");
                }
            }
        }, "dfx-update-download").start();
    }

    private static void commit(PackageInstaller.Session s) {
        listen();
        Intent i = new Intent(ACTION).setPackage(app.getPackageName());
        int flags = 0x08000000 | (Build.VERSION.SDK_INT >= 31 ? 0x02000000 : 0);   // UPDATE_CURRENT (+ MUTABLE on 12+)
        s.commit(PendingIntent.getBroadcast(app, 7001, i, flags).getIntentSender());
    }

    /** At start: an update downloaded and checked before Dinbox was closed (e.g. by turning on Install unknown apps). */
    private static void resumeSaved() {
        try {
            SharedPreferences p = app.getSharedPreferences(PREFS, 0);
            int sid = p.getInt("sid", -1);
            if (sid < 0) return;
            long code = p.getLong("scode", 0);
            String name = p.getString("sname", "");
            PackageInstaller pi = app.getPackageManager().getPackageInstaller();
            PackageInfo me = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            if (me.versionCode >= code || pi.getSessionInfo(sid) == null) {   // installed already, or the session is gone
                try { pi.abandonSession(sid); } catch (Throwable t) { }
                clearSaved();
                Log.i(TAG, "update: saved session " + sid + " cleared (installed " + me.versionCode + ")");
                return;
            }
            boolean allowed = true;
            try { if (Build.VERSION.SDK_INT >= 26) allowed = app.getPackageManager().canRequestPackageInstalls(); } catch (Throwable t) { }
            if (!allowed) { Log.i(TAG, "update: saved session " + sid + " waits for Install unknown apps"); return; }
            busy = true; asked = true;
            Log.i(TAG, "update: resuming saved session " + sid + " (" + name + "), no new download");
            Favs.note("Continui actualizarea " + name + ". Apasă Install pe ecranul următor.\nContinuing the update. Press Install on the next screen.", 0);
            try {
                PackageInstaller.Session s = pi.openSession(sid);
                commit(s);
                s.close();
            } catch (Throwable committed) {
                // Already handed to Fire OS before Dinbox was closed: open its install screen for that session again.
                Log.i(TAG, "update: session " + sid + " already committed (" + committed + "), reopening the install screen");
                Intent c = new Intent("android.content.pm.action.CONFIRM_INSTALL").putExtra("android.content.pm.extra.SESSION_ID", sid);
                Activity a = activity();
                if (a != null) a.startActivity(c); else { c.addFlags(0x10000000); app.startActivity(c); }
                listen();
            }
        } catch (Throwable t) {
            Log.w(TAG, "update: resume failed", t);
            clearSaved();
            busy = false;
        }
    }

    /** True once: Update was chosen for this version, then Fire OS closed Dinbox when Install unknown apps was turned on. */
    private static boolean continueAfterPermission() {
        try {
            SharedPreferences p = app.getSharedPreferences(PREFS, 0);
            if (p.getLong("go", 0) != rCode) return false;
            p.edit().remove("go").commit();
            return Build.VERSION.SDK_INT < 26 || app.getPackageManager().canRequestPackageInstalls();
        } catch (Throwable t) { return false; }
    }

    private static void clearSaved() {
        try { app.getSharedPreferences(PREFS, 0).edit().remove("sid").remove("scode").remove("sname").commit(); } catch (Throwable t) { }
    }

    /** Install session results: ask for the user's confirmation, or report the outcome. */
    private static void listen() {
        if (receiverOn) return;
        receiverOn = true;
        BroadcastReceiver r = new BroadcastReceiver() {
            public void onReceive(Context c, Intent in) {
                int st = in.getIntExtra("android.content.pm.extra.STATUS", -999);
                String m = in.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
                Log.i(TAG, "update: install status " + st + (m != null ? " " + m : ""));
                if (st == -1) {   // STATUS_PENDING_USER_ACTION: Fire OS's install screen
                    Intent confirm = in.getParcelableExtra("android.intent.extra.INTENT");
                    if (confirm != null) {
                        try {
                            Activity a = activity();
                            if (a != null) a.startActivity(confirm);
                            else { confirm.addFlags(0x10000000); app.startActivity(confirm); }
                        } catch (Throwable t) { Log.w(TAG, "update: confirm screen failed", t); fail("Nu pot deschide ecranul de instalare.\nCan't open the install screen."); }
                    }
                } else if (st == 0) {
                    Favs.note("Actualizare instalată. Dinbox repornește.\nUpdate installed.", 4000);
                    busy = false;
                } else if (st == 3) {   // STATUS_FAILURE_ABORTED: user pressed Cancel
                    busy = false; asked = true;
                    Favs.note("Actualizare anulată.\nUpdate cancelled.", 3000);
                } else {
                    clearSaved();
                    fail("Instalarea a eșuat" + (m != null ? ": " + m : "") + ".\nInstall failed.");
                }
            }
        };
        try {
            IntentFilter f = new IntentFilter(ACTION);
            if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(r, f, 4);   // RECEIVER_NOT_EXPORTED
            else app.registerReceiver(r, f);
        } catch (Throwable t) { Log.w(TAG, "update: receiver failed", t); }
    }

    private static void fail(String msg) {
        busy = false;
        Favs.note(msg, 8000);
    }

    private static void skip() {
        try { app.getSharedPreferences(PREFS, 0).edit().putLong("skip", rCode).apply(); } catch (Throwable t) { }
        Log.i(TAG, "update: skipped " + rName);
    }

    private static boolean skipped() {
        try { return app.getSharedPreferences(PREFS, 0).getLong("skip", 0) == rCode; } catch (Throwable t) { return false; }
    }

    private static Activity activity() {
        WebView v = view;
        Context c = v != null ? v.getContext() : null;
        for (int i = 0; i < 6 && c != null; i++) {
            if (c instanceof Activity) return ((Activity) c).isFinishing() ? null : (Activity) c;
            if (!(c instanceof ContextWrapper)) break;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    private static int fixNo(String s) {
        Matcher m = FIX.matcher(s == null ? "" : s);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private static String shortName(String n) {
        if (n == null) return "";
        int i = n.indexOf("fix");
        return i >= 0 ? n.substring(i) : n;
    }

    private static HttpURLConnection open(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "DinboxReborn-Updater");
        c.setRequestProperty("Accept", u.startsWith("https://api.github.com/") ? "application/vnd.github+json" : "application/octet-stream");
        int rc = c.getResponseCode();
        if (rc / 100 != 2) throw new java.io.IOException("HTTP " + rc);
        return c;
    }

    private static String get(String u) throws Exception {
        HttpURLConnection c = open(u);
        InputStream in = c.getInputStream();
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) { b.write(buf, 0, n); if (b.size() > 2000000) break; }
        in.close();
        return b.toString("UTF-8");
    }

    private static String hex(byte[] d) {
        StringBuilder sb = new StringBuilder();
        for (byte x : d) sb.append(String.format("%02x", x & 0xff));
        return sb.toString();
    }
}
