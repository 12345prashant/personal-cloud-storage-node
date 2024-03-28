package com.personalcloud.storagenode.service;

import android.content.Context;

import com.personalcloud.storagenode.model.FileMetadata;
import com.personalcloud.storagenode.storage.LocalStorageManager;
import com.personalcloud.storagenode.storage.StorageManager;

import java.io.File;
import java.util.List;
import java.util.UUID;

public class FileService {

    private final StorageManager storageManager;
    private final MetadataService metadataService;

    public FileService(Context context) {
        storageManager = new LocalStorageManager(context);
        metadataService = new MetadataService(context);
    }

    /**
     * Uploads a file and stores its metadata.
     */
    public FileMetadata uploadFile(File tempFile,
                                   String originalFileName,
                                   String contentType) {

        if (tempFile == null || !tempFile.exists()) {
            return null;
        }

        if (originalFileName == null || originalFileName.trim().isEmpty()) {
            return null;
        }

        String uuid = UUID.randomUUID().toString();

        String storedFileName = uuid;

        boolean saved = storageManager.saveFile(
                tempFile,
                storedFileName
        );

        if (!saved) {
            return null;
        }

        FileMetadata metadata = new FileMetadata();

        metadata.setUuid(uuid);
        metadata.setOriginalName(originalFileName);
        metadata.setStoredName(storedFileName);
        metadata.setSize(tempFile.length());
        metadata.setContentType(contentType);

        long currentTime = System.currentTimeMillis();

        metadata.setCreatedAt(currentTime);
        metadata.setModifiedAt(currentTime);

        long id = metadataService.saveMetadata(metadata);

        if (id == -1) {

            storageManager.deleteFile(storedFileName);

            return null;
        }

        metadata.setId(id);

        return metadata;
    }

    /**
     * Returns metadata of every stored file.
     */
    public List<FileMetadata> getAllFiles() {
        return metadataService.getAllFiles();
    }

    /**
     * Returns metadata using UUID.
     */
    public FileMetadata getFileMetadata(String uuid) {
        return metadataService.getByUuid(uuid);
    }

    /**
     * Returns actual stored file.
     */

    public String getOriginalFileName(String uuid) {

        FileMetadata metadata = metadataService.getByUuid(uuid);

        if (metadata == null) {
            return null;
        }

        return metadata.getOriginalName();
    }

    public String getContentType(String uuid) {

        FileMetadata metadata = metadataService.getByUuid(uuid);

        if (metadata == null) {
            return "application/octet-stream";
        }

        if (metadata.getContentType() == null ||
                metadata.getContentType().isEmpty()) {

            return "application/octet-stream";
        }

        return metadata.getContentType();
    }
    public File getStoredFile(String uuid) {

        FileMetadata metadata = metadataService.getByUuid(uuid);

        if (metadata == null) {
            return null;
        }

        return storageManager.getFile(metadata.getStoredName());
    }

    /**
     * Deletes both metadata and file.
     */
    public boolean deleteFile(String uuid) {

        FileMetadata metadata = metadataService.getByUuid(uuid);

        if (metadata == null) {
            return false;
        }

        boolean deleted =
                storageManager.deleteFile(metadata.getStoredName());

        if (!deleted) {
            return false;
        }

        return metadataService.delete(uuid);
    }
}