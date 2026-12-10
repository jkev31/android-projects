package com.example.test01;

import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.ChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.connection.ConnectionEventListener;
import com.pusher.client.connection.ConnectionState;
import com.pusher.client.connection.ConnectionStateChange;

import org.json.JSONObject;

public class WebSocketManager {
    private final Pusher pusher;

    public interface Listener {
        void onStatus(String status);
        void onSubscribed();
        void onDataChanged(String action);
    }

    public WebSocketManager(String host, String key, Listener l) {
        PusherOptions options = new PusherOptions()
                .setHost(host)
                .setWsPort(8080)
                .setUseTLS(false);

        pusher = new Pusher(key, options);

        pusher.getConnection().bind(ConnectionState.ALL, new ConnectionEventListener() {
            @Override
            public void onConnectionStateChange(ConnectionStateChange change) {
                l.onStatus(change.getCurrentState().name());
            }

            @Override
            public void onError(String msg, String code, Exception e) {
                l.onStatus("ERROR");
            }
        });

        pusher.subscribe("biodata", new ChannelEventListener() {
            @Override
            public void onSubscriptionSucceeded(String channel) {
                l.onStatus("SUBSCRIBED");
                l.onSubscribed();
            }

            @Override
            public void onEvent(PusherEvent event) {
                String action = "updated";
                try {
                    action = new JSONObject(event.getData()).optString("action", "updated");
                } catch (Exception ignored) {}
                l.onDataChanged(action);
            }
        }, "data.changed");
    }

    public void connect() { pusher.connect(); }
    public void disconnect() { pusher.disconnect(); }
}