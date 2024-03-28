package com.personalcloud.storagenode.model;

public class HeartbeatResponse {

    private boolean success;
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}