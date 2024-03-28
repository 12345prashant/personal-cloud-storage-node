package com.personalcloud.storagenode.service;

import android.content.Context;
import android.util.Log;

import com.personalcloud.storagenode.config.AppConfig;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HeartbeatScheduler {

    private static final String TAG = "HEARTBEAT";

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private final Context context;

    public HeartbeatScheduler(Context context) {
        this.context = context;
    }

    public void start() {

        scheduler.scheduleAtFixedRate(() -> {

                    try {

                        HeartbeatService service =
                                new HeartbeatService(context);

                        boolean success =
                                service.sendHeartbeat();

                        Log.d(
                                TAG,
                                "Heartbeat Sent : " + success
                        );

                    } catch (Exception e) {

                        Log.e(
                                TAG,
                                "Heartbeat Error",
                                e
                        );

                    }

                },
                AppConfig.HEARTBEAT_INTERVAL,
                AppConfig.HEARTBEAT_INTERVAL,
                TimeUnit.MILLISECONDS);

    }

    public void stop() {

        scheduler.shutdownNow();

    }

}