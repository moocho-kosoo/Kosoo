package com.kosoo.photoorganizer;

import android.content.ContentUris;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/** 사진 파일/미디어 저장소 접근 도우미. */
public final class PhotoIO {

    public static boolean fileReadable(String path) {
        if (path == null || path.isEmpty()) return false;
        try {
            File f = new File(path);
            return f.exists() && f.canRead();
        } catch (Exception e) {
            return false;
        }
    }

    public static InputStream openStream(Context ctx, PhotoItem item) throws IOException {
        if (fileReadable(item.path)) {
            return new FileInputStream(item.path);
        }
        Uri uri = item.uri != null && !item.uri.isEmpty()
                ? Uri.parse(item.uri)
                : ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, item.id);
        InputStream in = ctx.getContentResolver().openInputStream(uri);
        if (in == null) throw new IOException("열 수 없는 사진: " + item.name);
        return in;
    }

    public static Bitmap decodeSampled(String path, int maxDim) {
        if (!fileReadable(path)) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        int sample = 1;
        int longer = Math.max(bounds.outWidth, bounds.outHeight);
        while (longer / sample > maxDim) sample *= 2;
        opts.inSampleSize = Math.max(1, sample);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try {
            return BitmapFactory.decodeFile(path, opts);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    public static Bitmap decodeSampled(Context ctx, PhotoItem item, int maxDim) {
        if (fileReadable(item.path)) {
            Bitmap b = decodeSampled(item.path, maxDim);
            if (b != null) return b;
        }
        // 미디어 저장소 썸네일 경로로 대체
        try {
            Uri uri = item.uri != null && !item.uri.isEmpty()
                    ? Uri.parse(item.uri)
                    : ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, item.id);
            InputStream in = ctx.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, bounds);
            in.close();
            if (bounds.outWidth <= 0) return null;
            int sample = 1;
            int longer = Math.max(bounds.outWidth, bounds.outHeight);
            while (longer / sample > maxDim) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = Math.max(1, sample);
            InputStream in2 = ctx.getContentResolver().openInputStream(uri);
            if (in2 == null) return null;
            Bitmap b = BitmapFactory.decodeStream(in2, null, opts);
            in2.close();
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    private PhotoIO() {
    }
}
