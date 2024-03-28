package com.personalcloud.storagenode.service;

import android.content.Context;
import android.util.Log;

import com.personalcloud.storagenode.config.AppConfig;
import com.personalcloud.storagenode.model.HeartbeatRequest;
import com.personalcloud.storagenode.model.HeartbeatResponse;
import com.personalcloud.storagenode.storage.NodePreferenceManager;
import com.personalcloud.storagenode.utils.JsonUtil;
import com.personalcloud.storagenode.utils.StorageUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
public class HeartbeatService {

    private static final String TAG = "HEARTBEAT";

    private final Context context;

    public HeartbeatService(Context context) {
        this.context = context;
    }
    public boolean sendHeartbeat() {

        try {

            NodePreferenceManager preferences =
                    new NodePreferenceManager(context);

            String nodeId = preferences.getNodeId();
            String secret = preferences.getSharedSecret();

            URL url = new URL(
                    AppConfig.GATEWAY_BASE_URL +
                            "/api/v1/nodes/heartbeat"
            );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "X-Node-Id",
                    nodeId
            );

            connection.setRequestProperty(
                    "X-Node-Secret",
                    secret
            );

            connection.setDoOutput(true);

            HeartbeatRequest request =
                    new HeartbeatRequest(

                            StorageUtil.getUsedSpace(),

                            StorageUtil.getFreeSpace()

                    );

            BufferedWriter writer =
                    new BufferedWriter(
                            new OutputStreamWriter(
                                    connection.getOutputStream()
                            )
                    );

            writer.write(JsonUtil.toJson(request));

            writer.flush();
            writer.close();

            int status = connection.getResponseCode();

            Log.d(TAG, "Status = " + status);

            if (status != HttpURLConnection.HTTP_OK) {
                return false;
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream()
                            )
                    );

            StringBuilder json = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            reader.close();

            HeartbeatResponse response =
                    JsonUtil.fromJson(
                            json.toString(),
                            HeartbeatResponse.class
                    );

            return response != null &&
                    response.isSuccess();

        }
        catch (Exception e) {

            Log.e(TAG,
                    "Heartbeat failed",
                    e);

            return false;
        }
    }
}
