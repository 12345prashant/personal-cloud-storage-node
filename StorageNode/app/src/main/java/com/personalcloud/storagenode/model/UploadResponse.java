package com.personalcloud.storagenode.model;

public class UploadResponse {

    private boolean success;
    private String fileUuid;
    private String originalFileName;
    private long fileSize;
    private String contentType;
    private String message;

    public UploadResponse(
            boolean success,
            String fileUuid,
            String originalFileName,
            long fileSize,
            String contentType,
            String message
    ) {
        this.success = success;
        this.fileUuid = fileUuid;
        this.originalFileName = originalFileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getFileUuid() {
        return fileUuid;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public String getContentType() {
        return contentType;
    }

    public String getMessage() {
        return message;
    }
}