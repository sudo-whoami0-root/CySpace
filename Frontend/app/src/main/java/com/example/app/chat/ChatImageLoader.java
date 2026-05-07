//package com.example.app.chat;
//
//import android.graphics.Bitmap;
//import android.graphics.BitmapFactory;
//import android.os.Handler;
//import android.os.Looper;
//import android.util.LruCache;
//import android.widget.ImageView;
//
//import java.io.InputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
///**
// * Tiny async image loader for chat thumbnails. Backed by an LRU memory cache
// * keyed on URL. Tags the target ImageView so recycled views don't get the
// * wrong bitmap.
// */
//public final class ChatImageLoader {
//
//    private static final ExecutorService EXEC = Executors.newFixedThreadPool(3);
//    private static final Handler MAIN = new Handler(Looper.getMainLooper());
//
//    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
//        @Override
//        protected int sizeOf(String key, Bitmap bitmap) {
//            return bitmap.getByteCount();
//        }
//    };
//
//    private ChatImageLoader() {}
//
//    public static void load(String url, ImageView target) {
//        if (url == null || url.isEmpty() || target == null) return;
//        target.setTag(url);
//
//        Bitmap cached = CACHE.get(url);
//        if (cached != null) {
//            target.setImageBitmap(cached);
//            return;
//        }
//        target.setImageBitmap(null);
//
//        EXEC.execute(() -> {
//            HttpURLConnection conn = null;
//            try {
//                conn = (HttpURLConnection) new URL(url).openConnection();
//                conn.setConnectTimeout(10000);
//                conn.setReadTimeout(15000);
//                try (InputStream in = conn.getInputStream()) {
//                    BitmapFactory.Options opts = new BitmapFactory.Options();
//                    opts.inSampleSize = 2; // chat thumbs don't need full resolution
//                    Bitmap bmp = BitmapFactory.decodeStream(in, null, opts);
//                    if (bmp == null) return;
//                    CACHE.put(url, bmp);
//                    MAIN.post(() -> {
//                        if (url.equals(target.getTag())) target.setImageBitmap(bmp);
//                    });
//                }
//            } catch (Exception ignored) {
//            } finally {
//                if (conn != null) conn.disconnect();
//            }
//        });
//    }
//}
