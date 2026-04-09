package com.example.app.chat;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import ua.naiksoftware.stomp.Stomp;
import ua.naiksoftware.stomp.StompClient;
import ua.naiksoftware.stomp.dto.StompMessage;

public class WebSocketManager {

    private static final String TAG = "WebSocketManager";
    private static volatile WebSocketManager instance;

    private StompClient stompClient;
    private final Map<String, Disposable> subscriptions = new HashMap<>();
    private CompositeDisposable compositeDisposable = new CompositeDisposable();
    private boolean isConnected = false;
    private boolean intentionalDisconnect = false;

    // Callback run after a successful reconnect — set by HangoutFragment to re-subscribe
    private Runnable reconnectCallback;
    // Callback run when connection is lost — set by HangoutFragment to show the banner
    private Runnable disconnectedCallback;

    private final Handler reconnectHandler = new Handler(Looper.getMainLooper());
    private int reconnectDelay = 2000; // ms, doubles each attempt up to 30s

    private WebSocketManager() {}

    public static WebSocketManager getInstance() {
        if (instance == null) {
            synchronized (WebSocketManager.class) {
                if (instance == null) {
                    instance = new WebSocketManager();
                }
            }
        }
        return instance;
    }

    public void setReconnectCallback(Runnable callback) {
        this.reconnectCallback = callback;
    }

    public void setDisconnectedCallback(Runnable callback) {
        this.disconnectedCallback = callback;
    }

    public void connect(String host, Runnable onConnected) {
        if (isConnected) {
            if (onConnected != null) onConnected.run();
            return;
        }

        intentionalDisconnect = false;
        String url = "ws://" + host + "/ws";
        stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, url);

        Disposable lifecycle = stompClient.lifecycle()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(event -> {
                switch (event.getType()) {
                    case OPENED:
                        isConnected = true;
                        reconnectDelay = 2000;
                        Log.d(TAG, "WebSocket opened");
                        if (onConnected != null) onConnected.run();
                        break;
                    case CLOSED:
                        isConnected = false;
                        Log.d(TAG, "WebSocket closed (intentional=" + intentionalDisconnect + ")");
                        if (!intentionalDisconnect) {
                            if (disconnectedCallback != null) disconnectedCallback.run();
                            scheduleReconnect(host, onConnected);
                        }
                        break;
                    case ERROR:
                        isConnected = false;
                        Log.e(TAG, "WebSocket error: " + event.getException());
                        if (!intentionalDisconnect) {
                            if (disconnectedCallback != null) disconnectedCallback.run();
                            scheduleReconnect(host, onConnected);
                        }
                        break;
                    default:
                        break;
                }
            }, throwable -> Log.e(TAG, "Lifecycle subscribe error", throwable));

        compositeDisposable.add(lifecycle);
        stompClient.connect();
    }

    private void scheduleReconnect(String host, Runnable onConnected) {
        int delay = reconnectDelay;
        reconnectDelay = Math.min(reconnectDelay * 2, 30000);
        Log.d(TAG, "Reconnecting in " + delay + "ms");
        reconnectHandler.postDelayed(() -> {
            for (Disposable d : subscriptions.values()) { if (d != null) d.dispose(); }
            subscriptions.clear();
            compositeDisposable.clear();
            compositeDisposable = new CompositeDisposable();
            connect(host, () -> {
                if (onConnected != null) onConnected.run();
                if (reconnectCallback != null) reconnectCallback.run();
            });
        }, delay);
    }

    public void subscribe(String destination, Consumer<StompMessage> onMessage) {
        Disposable existing = subscriptions.remove(destination);
        if (existing != null) existing.dispose();

        Log.d(TAG, "Subscribing to: " + destination);
        Disposable d = stompClient.topic(destination)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                message -> {
                    Log.d(TAG, "Received on " + destination + ": " + message.getPayload());
                    try {
                        onMessage.accept(message);
                    } catch (Exception e) {
                        Log.e(TAG, "Message handling error for " + destination, e);
                    }
                },
                throwable -> Log.e(TAG, "Subscribe error for " + destination, throwable)
            );
        subscriptions.put(destination, d);
        compositeDisposable.add(d);
    }

    public void send(String destination, String jsonPayload) {
        if (stompClient == null) return;
        stompClient.send(destination, jsonPayload)
            .subscribeOn(Schedulers.io())
            .subscribe(
                () -> Log.d(TAG, "Sent to " + destination),
                throwable -> Log.e(TAG, "Send failed", throwable)
            );
    }

    public void unsubscribe(String destination) {
        Disposable d = subscriptions.remove(destination);
        if (d != null) d.dispose();
    }

    public void disconnect() {
        intentionalDisconnect = true;
        reconnectHandler.removeCallbacksAndMessages(null);
        for (Disposable d : subscriptions.values()) {
            if (d != null) d.dispose();
        }
        subscriptions.clear();
        compositeDisposable.clear();
        if (stompClient != null) stompClient.disconnect();
        isConnected = false;
    }

    public boolean isConnected() {
        return isConnected;
    }
}
