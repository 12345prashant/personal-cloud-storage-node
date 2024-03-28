package com.personalcloud.storagenode.storage;

import java.io.File;
import java.util.List;

public interface StorageManager {

    /**
     * Save a file into storage.
     */
    boolean saveFile(File tempFile, String fileName);

    /**
     * Returns a file by name.
     */
    File getFile(String fileName);

    /**
     * Returns all stored files.
     */
    List<File> listFiles();

    /**
     * Deletes a file.
     */
    boolean deleteFile(String fileName);

    /**
     * Returns root storage directory.
     */
    File getStorageDirectory();
}