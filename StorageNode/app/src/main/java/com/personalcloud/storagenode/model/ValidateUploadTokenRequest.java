package com.personalcloud.storagenode.model;

public class ValidateUploadTokenRequest {

    private String uploadToken;

    public ValidateUploadTokenRequest(String uploadToken) {
        this.uploadToken = uploadToken;
    }

    public String getUploadToken() {
        return uploadToken;
    }
}