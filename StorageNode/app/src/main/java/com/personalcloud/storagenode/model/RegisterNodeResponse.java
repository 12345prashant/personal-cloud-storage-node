package com.personalcloud.storagenode.model;

public class RegisterNodeResponse {

    private boolean success;
    private String nodeId;
    private String sharedSecret;
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public String getNodeId() {
        return nodeId;
    }

    public String getSharedSecret() {
        return sharedSecret;
    }

    public String getMessage() {
        return message;
    }
}