//package com.example.app.chat;
//
//import android.content.ContentResolver;
//import android.content.Context;
//import android.net.Uri;
//import android.os.Handler;
//import android.os.Looper;
//import android.util.Log;
//import android.webkit.MimeTypeMap;
//
//import com.example.app.network.AppConfig;
//
//import org.json.JSONObject;
//
//import java.io.BufferedInputStream;
//import java.io.DataOutputStream;
//import java.io.InputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.UUID;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
///**
// * Uploads an image to the backend's POST /chat/upload endpoint and returns the
// * absolute URL of the stored file via callback.
// */
//public class ChatImageUploader {
//
//    public interface Callback {
//        void onSuccess(String absoluteUrl);
//        void onError(String reason);
//    }
//
//    private static final String TAG = "ChatImageUploader";
//    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
//    private static final Handler MAIN = new Handler(Looper.getMainLooper());
//
//    public static void upload(Context context, Uri imageUri, Callback cb) {
//        EXEC.execute(() -> {
//            HttpURLConnection conn = null;
//            try {
//                ContentResolver resolver = context.getContentResolver();
//                String mime = resolver.getType(imageUri);
//                if (mime == null) mime = "image/jpeg";
//                String ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
//                if (ext == null) ext = "jpg";
//                String filename = "chat_" + System.currentTimeMillis() + "." + ext;
//
//                String boundary = "----CySpace" + UUID.randomUUID();
//                URL url = new URL(AppConfig.CHAT_BASE_URL + "/chat/upload");
//                conn = (HttpURLConnection) url.openConnection();
//                conn.setDoOutput(true);
//                conn.setRequestMethod("POST");
//                conn.setRequestProperty("Connection", "Keep-Alive");
//                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
//                conn.setConnectTimeout(15000);
//                conn.setReadTimeout(30000);
//
//                try (DataOutputStream out = new DataOutputStream(conn.getOutputStream());
//                     InputStream in = new BufferedInputStream(resolver.openInputStream(imageUri))) {
//
//                    out.writeBytes("--" + boundary + "\r\n");
//                    out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n");
//                    out.writeBytes("Content-Type: " + mime + "\r\n\r\n");
//
//                    byte[] buf = new byte[8192];
//                    int n;
//                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
//
//                    out.writeBytes("\r\n--" + boundary + "--\r\n");
//                    out.flush();
//                }
//
//                int code = conn.getResponseCode();
//                if (code < 200 || code >= 300) {
//                    final String reason = "HTTP " + code;
//                    MAIN.post(() -> cb.onError(reason));
//                    return;
//                }
//
//                StringBuilder sb = new StringBuilder();
//                try (InputStream resp = conn.getInputStream()) {
//                    byte[] buf = new byte[1024];
//                    int n;
//                    while ((n = resp.read(buf)) != -1) sb.append(new String(buf, 0, n));
//                }
//                JSONObject obj = new JSONObject(sb.toString());
//                String relUrl = obj.optString("url", "");
//                if (relUrl.isEmpty()) {
//                    MAIN.post(() -> cb.onError("Empty URL in response"));
//                    return;
//                }
//                String absolute = relUrl.startsWith("http")
//                        ? relUrl
//                        : AppConfig.CHAT_BASE_URL + relUrl;
//                MAIN.post(() -> cb.onSuccess(absolute));
//
//            } catch (Exception e) {
//                Log.e(TAG, "Upload failed", e);
//                final String reason = e.getMessage() != null ? e.getMessage() : "Upload failed";
//                MAIN.post(() -> cb.onError(reason));
//            } finally {
//                if (conn != null) conn.disconnect();
//            }
//        });
//    }
//}
