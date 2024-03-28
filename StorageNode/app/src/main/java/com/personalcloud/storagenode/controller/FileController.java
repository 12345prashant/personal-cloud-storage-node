package com.personalcloud.storagenode.controller;

import android.content.Context;

import com.personalcloud.storagenode.model.FileMetadata;
import com.personalcloud.storagenode.model.ErrorResponse;
import com.personalcloud.storagenode.model.UploadResponse;
import com.personalcloud.storagenode.model.SuccessResponse;
import com.personalcloud.storagenode.service.FileService;
import com.personalcloud.storagenode.service.UploadTokenValidationService;
import com.personalcloud.storagenode.utils.JsonUtil;

import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.String;

import fi.iki.elonen.NanoHTTPD;
import java.io.File;
import java.io.FileInputStream;

public class FileController {

    private final Context context;
    private final FileService fileService;

    public FileController(Context context) {
        this.context = context;
        this.fileService = new FileService(context);
    }

    public NanoHTTPD.Response upload(NanoHTTPD.IHTTPSession session) {

        Log.d("UPLOAD_DEBUG", "Upload endpoint called");
        Log.d("UPLOAD_DEBUG", session.getHeaders().toString());


        File tempFile = null;

        try {

            String uploadToken = session.getHeaders().get("x-upload-token");
            Log.d("UPLOAD_DEBUG", "Token = " + uploadToken);
            Log.d("UPLOAD_DEBUG", "Status Code = " );
            Log.d("uploadToken", uploadToken);
            if (uploadToken == null || uploadToken.trim().isEmpty()) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.UNAUTHORIZED,
                        "application/json",
                        "{ \"success\": false, \"message\": \"Missing upload token.\" }"
                );
            }

            UploadTokenValidationService validationService =
                    new UploadTokenValidationService();

            if (!validationService.isTokenValid(uploadToken)) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.UNAUTHORIZED,
                        "application/json",
                        "{ \"success\": false, \"message\": \"Invalid or expired upload token.\" }"
                );
            }

            String fileName = session.getHeaders().get("x-file-name");

            if (fileName == null || fileName.trim().isEmpty()) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.BAD_REQUEST,
                        "application/json",
                        "{\"success\":false,\"message\":\"Missing X-File-Name header\"}"
                );
            }

            String contentType = session.getHeaders().get("content-type");

            String lengthHeader = session.getHeaders().get("content-length");

            if (lengthHeader == null) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.BAD_REQUEST,
                        "application/json",
                        "{\"success\":false,\"message\":\"Missing Content-Length\"}"
                );
            }

            long remaining = Long.parseLong(lengthHeader);

            tempFile = File.createTempFile(
                    "upload_",
                    ".tmp",
                    context.getCacheDir()
            );

            InputStream input = session.getInputStream();

            FileOutputStream output = new FileOutputStream(tempFile);

            byte[] buffer = new byte[8192];

            while (remaining > 0) {

                int read = input.read(
                        buffer,
                        0,
                        (int) Math.min(buffer.length, remaining)
                );

                if (read == -1) {
                    break;
                }

                output.write(buffer, 0, read);

                remaining -= read;
            }

            output.flush();
            output.close();

            FileMetadata metadata = fileService.uploadFile(
                    tempFile,
                    fileName,
                    contentType
            );

            tempFile.delete();

            if (metadata == null) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.INTERNAL_ERROR,
                        "application/json",
                        "{\"success\":false,\"message\":\"Upload failed\"}"
                );
            }

            /*
             * Notify Gateway that upload has completed
             */
            boolean completed = validationService.notifyUploadCompleted(
                    uploadToken,
                    metadata.getUuid()
            );

            if (!completed) {

                Log.e("UPLOAD_DEBUG", "Failed to notify Gateway.");

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.INTERNAL_ERROR,
                        "application/json",
                        "{\"success\":false,\"message\":\"Failed to notify gateway.\"}"
                );
            }

            Log.d("UPLOAD_DEBUG", "Gateway notified successfully.");


            UploadResponse response =
                    new UploadResponse(
                            true,
                            metadata.getUuid(),
                            metadata.getOriginalName(),
                            metadata.getSize(),
                            metadata.getContentType(),
                            "File uploaded successfully."

                    );


            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.OK,
                    "application/json",
                    JsonUtil.toJson(response)
            );

        } catch (Exception e) {

            e.printStackTrace();

            if (tempFile != null) {
                tempFile.delete();
            }

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    "application/json",
                    "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}"
            );
        }
    }

    public NanoHTTPD.Response getAllFiles() {

        try {

            String json = JsonUtil.toJson(
                    fileService.getAllFiles()
            );

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.OK,
                    "application/json",
                    json
            );

        } catch (Exception e) {

            e.printStackTrace();

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    "application/json",
                    JsonUtil.toJson(
                            new ErrorResponse(
                                    false,
                                    e.getMessage()
                            )
                    )
            );

        }

    }

    public NanoHTTPD.Response download(String uuid) {

        try {

            File file = fileService.getStoredFile(uuid);

            if (file == null || !file.exists()) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.NOT_FOUND,
                        "application/json",
                        JsonUtil.toJson(
                                new ErrorResponse(
                                        false,
                                        "File not found"
                                )
                        )
                );
            }

            FileInputStream inputStream =
                    new FileInputStream(file);

            NanoHTTPD.Response response =
                    NanoHTTPD.newChunkedResponse(
                            NanoHTTPD.Response.Status.OK,
                            fileService.getContentType(uuid),
                            inputStream
                    );

            response.addHeader(
                    "Content-Length",
                    String.valueOf(file.length())
            );

            response.addHeader(
                    "Content-Disposition",
                    "attachment; filename=\"" +
                            fileService.getOriginalFileName(uuid) +
                            "\""
            );

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    "application/json",
                    JsonUtil.toJson(
                            new ErrorResponse(
                                    false,
                                    e.getMessage()
                            )
                    )
            );

        }

    }

    public NanoHTTPD.Response delete(String uuid) {

        try {

            boolean deleted = fileService.deleteFile(uuid);

            if (!deleted) {

                return NanoHTTPD.newFixedLengthResponse(
                        NanoHTTPD.Response.Status.NOT_FOUND,
                        "application/json",
                        JsonUtil.toJson(
                                new ErrorResponse(
                                        false,
                                        "File not found"
                                )
                        )
                );
            }

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.OK,
                    "application/json",
                    JsonUtil.toJson(
                            new SuccessResponse(
                                    true,
                                    "File deleted successfully"
                            )
                    )
            );

        } catch (Exception e) {

            e.printStackTrace();

            return NanoHTTPD.newFixedLengthResponse(
                    NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    "application/json",
                    JsonUtil.toJson(
                            new ErrorResponse(
                                    false,
                                    e.getMessage()
                            )
                    )
            );

        }

    }

}