package com.personalcloud.storagenode.model;

public class CompleteUploadRequest {

    private String uploadToken;
    private String fileUuid;

    public CompleteUploadRequest(
            String uploadToken,
            String fileUuid) {

        this.uploadToken = uploadToken;
        this.fileUuid = fileUuid;
    }

    public String getUploadToken() {
        return uploadToken;
    }

    public String getFileUuid() {
        return fileUuid;
    }
}