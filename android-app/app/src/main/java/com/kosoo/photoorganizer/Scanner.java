package com.kosoo.photoorganizer;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** MediaStore에서 사진 목록을 읽는다. */
public final class Scanner {

    public interface Listener {
        void onScanning(int found);
    }

    public static List<PhotoItem> scan(Context ctx, Set<String> roots, boolean scanAll, Listener listener) {
        List<PhotoItem> out = new ArrayList<>();
        Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        String[] projection;
        if (Build.VERSION.SDK_INT >= 29) {
            projection = new String[]{
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Images.Media.DATE_ADDED,
                    MediaStore.Images.Media.DATA,
                    MediaStore.Images.Media.RELATIVE_PATH
            };
        } else {
            projection = new String[]{
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Images.Media.DATE_ADDED,
                    MediaStore.Images.Media.DATA
            };
        }

        String selection = MediaStore.Images.Media.SIZE + " > 0";
        String sortOrder = MediaStore.Images.Media.DATE_TAKEN + " DESC";

        Cursor c = null;
        try {
            c = ctx.getContentResolver().query(collection, projection, selection, null, sortOrder);
            if (c == null) return out;
            int idIdx = c.getColumnIndex(MediaStore.Images.Media._ID);
            int nameIdx = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
            int takenIdx = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
            int addedIdx = c.getColumnIndex(MediaStore.Images.Media.DATE_ADDED);
            int dataIdx = c.getColumnIndex(MediaStore.Images.Media.DATA);
            int relIdx = Build.VERSION.SDK_INT >= 29
                    ? c.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH) : -1;

            File ext = Environment.getExternalStorageDirectory();
            int count = 0;
            while (c.moveToNext()) {
                count++;
                if (listener != null && count % 50 == 0) listener.onScanning(out.size());

                long id = c.getLong(idIdx);
                String name = nameIdx >= 0 ? c.getString(nameIdx) : "";
                String data = dataIdx >= 0 ? c.getString(dataIdx) : null;
                String rel = "";
                if (relIdx >= 0) rel = c.getString(relIdx);
                if (rel == null) rel = "";
                rel = rel.replace('\\', '/');
                if (rel.isEmpty() && data != null) {
                    String prefix = ext.getAbsolutePath() + "/";
                    rel = data.startsWith(prefix) ? data.substring(prefix.length()) : data;
                    int slash = rel.lastIndexOf('/');
                    if (slash > 0) rel = rel.substring(0, slash + 1);
                }
                while (rel.startsWith("/")) rel = rel.substring(1);
                String relDir = rel.endsWith("/") ? rel : rel + "/";

                if (relDir.startsWith(Constants.ROOT_REL + "/")) continue;
                if (relDir.contains("/.thumbnail")) continue;
                if (relDir.startsWith("Android/")) continue;

                if (!scanAll && !matches(relDir, roots)) continue;

                PhotoItem it = new PhotoItem();
                it.id = id;
                it.name = name == null ? "" : name;
                it.path = data;
                it.relPath = relDir;
                it.uri = ContentUris.withAppendedId(collection, id).toString();
                long taken = takenIdx >= 0 ? c.getLong(takenIdx) : 0L;
                if (taken <= 0 && addedIdx >= 0) taken = c.getLong(addedIdx) * 1000L;
                it.dateTaken = taken;
                out.add(it);
            }
        } catch (SecurityException se) {
            // 권한이 없으면 읽을 수 있는 만큼만 반환
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }

        Collections.sort(out, new Comparator<PhotoItem>() {
            @Override
            public int compare(PhotoItem a, PhotoItem b) {
                return Long.compare(b.dateTaken, a.dateTaken);
            }
        });
        return out;
    }

    private static boolean matches(String relDir, Set<String> roots) {
        if (roots == null || roots.isEmpty()) return false;
        for (String r : roots) {
            String root = r.endsWith("/") ? r : r + "/";
            if (relDir.startsWith(root)) return true;
        }
        return false;
    }

    private Scanner() {
    }
}
