package com.personalcloud.storagenode.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.personalcloud.storagenode.R;
import com.personalcloud.storagenode.api.HttpServer;
import com.personalcloud.storagenode.storage.NodePreferenceManager;

public class StorageNodeForegroundService extends Service {

    private static final String CHANNEL_ID = "storage_node_channel";

    private HttpServer server;

    private HeartbeatScheduler heartbeatScheduler;

    @Override
    public void onCreate() {

        super.onCreate();

        createNotificationChannel();

        Notification notification =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("Personal Cloud")
                        .setContentText("Storage node is running")
                        .setOngoing(true)
                        .build();

        startForeground(1, notification);

        try {

            server = new HttpServer(this, 8080);

            server.start();

            if (server == null) {

                server = new HttpServer(this, 8080);

                server.start();

                Log.d("SERVICE", "Server started successfully");

            }
            Log.d("SERVICE", "HTTP Server Started");

            NodePreferenceManager preferenceManager =
                    new NodePreferenceManager(this);

            if (preferenceManager.getSharedSecret() != null) {

//                heartbeatScheduler =
//                        new HeartbeatScheduler(this);
//
//                heartbeatScheduler.start();

                if (heartbeatScheduler == null) {

                    heartbeatScheduler =
                            new HeartbeatScheduler(this);

                    heartbeatScheduler.start();

                }

                Log.d("SERVICE", "Heartbeat Started");
            }

        } catch (Exception e) {

            Log.e("SERVICE", "Server start failed", e);

        }

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        return START_STICKY;

    }

    @Override
    public void onDestroy() {

        super.onDestroy();

        if (server != null) {

            server.stop();

        }

        if (heartbeatScheduler != null) {

            heartbeatScheduler.stop();

        }

    }

    @Override
    public IBinder onBind(Intent intent) {

        return null;

    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Storage Node",
                            NotificationManager.IMPORTANCE_LOW
                    );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);

        }

    }

}