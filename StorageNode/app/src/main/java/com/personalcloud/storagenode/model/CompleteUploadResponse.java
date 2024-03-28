package com.personalcloud.storagenode.model;

public class CompleteUploadResponse {

    private boolean success;
    private String message;

    public CompleteUploadResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}