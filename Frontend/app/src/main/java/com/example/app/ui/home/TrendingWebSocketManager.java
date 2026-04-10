package com.example.app.ui.home;

import android.util.Log;

import org.json.JSONArray;

import io.reactivex.disposables.CompositeDisposable;
import ua.naiksoftware.stomp.Stomp;
import ua.naiksoftware.stomp.StompClient;

public class TrendingWebSocketManager {

    private StompClient stompClient;
    private CompositeDisposable disposables = new CompositeDisposable();

    public interface OnMessageListener {
        void onMessage(JSONArray events);
    }

    public void connect(OnMessageListener listener) {
        String url = "ws://coms-3090-006.class.las.iastate.edu:8080/ws-events";

        stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, url);

        disposables.add(stompClient.lifecycle().subscribe(event -> {
            switch (event.getType()) {
                case OPENED:
                    Log.d("WS", "Connected");
                    break;
                case ERROR:
                    Log.e("WS", "Error", event.getException());
                    break;
                case CLOSED:
                    Log.d("WS", "Disconnected");
                    break;
            }
        }));

        stompClient.connect();

        disposables.add(
                stompClient.topic("/topic/trending-events")
                        .subscribe(message -> {
                            try {
                                JSONArray array = new JSONArray(message.getPayload());
                                listener.onMessage(array);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        })
        );
    }

    public void disconnect() {
        if (stompClient != null) stompClient.disconnect();
        disposables.clear();
    }
}
