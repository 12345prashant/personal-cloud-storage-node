package com.personalcloud.storagenode.service;

import android.content.Context;
import android.util.Log;

import com.personalcloud.storagenode.config.AppConfig;
import com.personalcloud.storagenode.model.RegisterNodeRequest;
import com.personalcloud.storagenode.model.RegisterNodeResponse;
import com.personalcloud.storagenode.storage.NodePreferenceManager;
import com.personalcloud.storagenode.utils.JsonUtil;
import com.personalcloud.storagenode.utils.NetworkUtils;
import com.personalcloud.storagenode.utils.StorageUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class NodeRegistrationService {

    private static final String TAG = "NODE_REGISTRATION";

    private final Context context;

    public NodeRegistrationService(Context context) {
        this.context = context;
    }

    public boolean register(String pairingCode) {

        try {

            NodePreferenceManager preferenceManager =
                    new NodePreferenceManager(context);

            RegisterNodeRequest request =
                    new RegisterNodeRequest(

                            preferenceManager.getNodeId(),

                            android.os.Build.MODEL,

                            AppConfig.SERVER_PORT,

                            pairingCode,
                            StorageUtil.getTotalSpace(),

                            StorageUtil.getUsedSpace(),

                            StorageUtil.getFreeSpace(),
                            NetworkUtils.getIPAddress()

                    );

            URL url = new URL(
                    AppConfig.GATEWAY_BASE_URL +
                            "/api/v1/nodes/register"
            );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setDoOutput(true);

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

            StringBuilder json =
                    new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {

                json.append(line);

            }

            reader.close();

            RegisterNodeResponse response =
                    JsonUtil.fromJson(
                            json.toString(),
                            RegisterNodeResponse.class
                    );

            if (response != null &&
                    response.isSuccess()) {

                preferenceManager.saveNodeCredentials(

                        response.getNodeId(),

                        response.getSharedSecret()

                );

                Log.d(TAG,
                        "Node Registered : "
                                + response.getNodeId());

                return true;

            }

            return false;

        } catch (Exception e) {

            Log.e(TAG,
                    "Registration failed",
                    e);

            return false;

        }

    }

}