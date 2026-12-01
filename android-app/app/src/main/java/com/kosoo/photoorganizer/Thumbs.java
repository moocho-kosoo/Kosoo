package com.kosoo.photoorganizer;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 미리보기용 썸네일 비동기 로더. */
public final class Thumbs {

    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(160) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };
    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void load(final Context ctx, final PhotoItem item, final ImageView view, final int sizePx) {
        final String key = (item.path == null ? item.uri : item.path) + "#" + sizePx;
        view.setTag(key);
        Bitmap cached = CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            view.setImageBitmap(cached);
            return;
        }
        view.setImageDrawable(null);
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final Bitmap bmp = PhotoIO.decodeSampled(ctx, item, sizePx * 2);
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (bmp == null) return;
                        CACHE.put(key, bmp);
                        Object tag = view.getTag();
                        if (tag != null && tag.equals(key)) {
                            view.setImageBitmap(bmp);
                        }
                    }
                });
            }
        });
    }

    private Thumbs() {
    }
}
