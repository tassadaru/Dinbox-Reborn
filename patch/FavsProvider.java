package dinboxfix;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

/**
 * fix11: favourites backup/restore for the PC scripts (installer\Backup-Favourites.bat / Restore-Favourites.bat).
 * Readable and writable only by adb (the provider requires android.permission.DUMP, which apps can't get).
 *   adb exec-out content read  --uri content://tv.dinboxtv.stb.dinboxfix/store   > store.json
 *   adb exec-out content read  --uri content://tv.dinboxtv.stb.dinboxfix/thumbs  > thumbs.bin
 *   adb shell    content write --uri content://tv.dinboxtv.stb.dinboxfix/store   < store.json   (same for thumbs)
 * Written files wait in files/dinboxfix_restore/ and replace the favourites the next time Dinbox starts.
 * Only the favourites are copied: no login, no other settings.
 */
public final class FavsProvider extends ContentProvider {
    private static final String TAG = "DinboxFix";
    private static final int READ = 0x10000000, WRITE = 0x20000000, CREATE = 0x08000000, TRUNCATE = 0x04000000;

    @Override public boolean onCreate() { return true; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String what = uri.getLastPathSegment();
        if (!"store".equals(what) && !"thumbs".equals(what)) throw new FileNotFoundException("use /store or /thumbs");
        File files = getContext().getFilesDir();
        if (mode != null && mode.indexOf('w') >= 0) {
            File dir = new File(files, "dinboxfix_restore");
            dir.mkdirs();
            Log.i(TAG, "favourites: restore file arriving: " + what);
            return ParcelFileDescriptor.open(new File(dir, "store".equals(what) ? "store.json" : "thumbs.bin"), WRITE | CREATE | TRUNCATE);
        }
        File f;
        if ("store".equals(what)) {
            f = new File(getContext().getCacheDir(), "dinboxfix_store_export.json");
            try {
                String s = getContext().getSharedPreferences("dinboxfix_favourites", 0).getString("store", "");
                FileOutputStream o = new FileOutputStream(f);
                o.write(s.getBytes("UTF-8"));
                o.close();
            } catch (Exception e) {
                throw new FileNotFoundException("export failed: " + e);
            }
        } else {
            f = new File(files, "dinboxfix_thumbs.bin");
            if (!f.exists()) throw new FileNotFoundException("no images yet");
        }
        Log.i(TAG, "favourites: backup read: " + what);
        return ParcelFileDescriptor.open(f, READ);
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return "application/octet-stream"; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
