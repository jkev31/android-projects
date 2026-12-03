package com.example.test01;

import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.ChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.connection.ConnectionEventListener;
import com.pusher.client.connection.ConnectionState;
import com.pusher.client.connection.ConnectionStateChange;

public class WebSocketManager {
    private final Pusher pusher;

    public interface StatusListener {
        void onStatus(String status);
    }

    public WebSocketManager(String host, String key, Runnable refresh, StatusListener status) {
        PusherOptions options = new PusherOptions()
                .setHost(host)
                .setWsPort(8080)
                .setUseTLS(false);

        pusher = new Pusher(key, options);

        pusher.getConnection().bind(ConnectionState.ALL, new ConnectionEventListener() {
            @Override
            public void onConnectionStateChange(ConnectionStateChange change) {
                status.onStatus(change.getCurrentState().name());
            }

            @Override
            public void onError(String msg, String code, Exception e) {
                status.onStatus("ERROR");
            }
        });

        pusher.subscribe("biodata", new ChannelEventListener() {
            @Override
            public void onSubscriptionSucceeded(String channel) {
                status.onStatus("SUBSCRIBED");
                refresh.run();
            }

            @Override
            public void onEvent(PusherEvent event) {
                refresh.run();
            }
        }, "data.changed");
    }

    public void connect() {
        pusher.connect();
    }

    public void disconnect() {
        pusher.disconnect();
    }
}