package com.personalcloud.storagenode.service;

import android.content.Context;

import com.personalcloud.storagenode.database.DatabaseHelper;
import com.personalcloud.storagenode.model.FileMetadata;

import java.util.List;

public class MetadataService {

    private final DatabaseHelper databaseHelper;

    public MetadataService(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    public long saveMetadata(FileMetadata metadata) {
        return databaseHelper.insertFile(metadata);
    }

    public List<FileMetadata> getAllFiles() {
        return databaseHelper.getAllFiles();
    }

    public FileMetadata getByUuid(String uuid) {
        return databaseHelper.getFileByUuid(uuid);
    }

    public boolean delete(String uuid) {
        return databaseHelper.deleteFile(uuid);
    }
}