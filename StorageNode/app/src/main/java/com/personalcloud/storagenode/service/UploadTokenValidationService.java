package com.personalcloud.storagenode.service;

import com.personalcloud.storagenode.config.AppConfig;
import com.personalcloud.storagenode.model.CompleteUploadResponse;
import com.personalcloud.storagenode.model.ValidateUploadTokenRequest;
import com.personalcloud.storagenode.model.ValidateUploadTokenResponse;
import com.personalcloud.storagenode.utils.JsonUtil;
import com.personalcloud.storagenode.model.CompleteUploadRequest;

import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class UploadTokenValidationService {

    public ValidateUploadTokenResponse validate(String uploadToken) {

        try {

            URL url = new URL(
                    AppConfig.GATEWAY_BASE_URL +
                            "/api/internal/uploads/validate"
            );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setDoOutput(true);

            ValidateUploadTokenRequest request =
                    new ValidateUploadTokenRequest(uploadToken);


            BufferedWriter writer =
                    new BufferedWriter(
                            new OutputStreamWriter(
                                    connection.getOutputStream()
                            )
                    );

            writer.write(JsonUtil.toJson(request));
            writer.flush();
            writer.close();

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

            int statusCode = connection.getResponseCode();

            Log.d("UPLOAD_DEBUG", "Status Code = " + statusCode);

            ValidateUploadTokenResponse response =
                    JsonUtil.fromJson(
                            json.toString(),
                            ValidateUploadTokenResponse.class
                    );

            Log.d("UPLOAD_DEBUG", "Valid = " + response.isValid());
            Log.d("UPLOAD_DEBUG", "SessionId = " + response.getUploadSessionId());
            Log.d("UPLOAD_DEBUG", "FileName = " + response.getOriginalFileName());
            Log.d("UPLOAD_DEBUG", "ContentType = " + response.getContentType());
            Log.d("UPLOAD_DEBUG", "FileSize = " + response.getFileSize());

            return response;

        } catch (Exception e) {

            Log.e("UPLOAD_DEBUG", "Gateway call failed", e);
            e.printStackTrace();

            ValidateUploadTokenResponse response =
                    new ValidateUploadTokenResponse();

            return response;
        }
    }

    public boolean isTokenValid(String uploadToken) {

        ValidateUploadTokenResponse response = validate(uploadToken);

        return response != null && response.isValid();
    }

    public boolean notifyUploadCompleted(
            String uploadToken,
            String fileUuid) {

        try {

            URL url = new URL(
                    AppConfig.GATEWAY_BASE_URL +
                            "/api/internal/uploads/complete"
            );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setDoOutput(true);

            CompleteUploadRequest request =
                    new CompleteUploadRequest(
                            uploadToken,
                            fileUuid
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

            int code = connection.getResponseCode();

//            return code == 200;
            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(connection.getInputStream())
                    );

            StringBuilder json = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            reader.close();

            CompleteUploadResponse response =
                    JsonUtil.fromJson(
                            json.toString(),
                            CompleteUploadResponse.class
                    );

            return response != null && response.isSuccess();
        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }

    }

}