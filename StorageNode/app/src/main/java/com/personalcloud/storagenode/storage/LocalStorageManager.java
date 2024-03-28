package com.personalcloud.storagenode.storage;

import android.content.Context;

import com.personalcloud.storagenode.config.AppConfig;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocalStorageManager implements StorageManager {

    private final Context context;

    public LocalStorageManager(Context context) {
        this.context = context;
    }

    @Override
    public File getStorageDirectory() {

        File storageDir = new File(
                context.getExternalFilesDir(null),
                AppConfig.STORAGE_DIRECTORY
        );

        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        return storageDir;
    }

    @Override
    public boolean saveFile(File tempFile, String fileName) {

        File destinationFile = new File(getStorageDirectory(), fileName);

        try (
                FileInputStream inputStream = new FileInputStream(tempFile);
                FileOutputStream outputStream = new FileOutputStream(destinationFile)
        ) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.flush();
            return true;

        } catch (IOException e) {

            e.printStackTrace();
            return false;
        }
    }

    @Override
    public File getFile(String fileName) {

        File file = new File(getStorageDirectory(), fileName);

        if (file.exists()) {
            return file;
        }

        return null;
    }

    @Override
    public List<File> listFiles() {

        File[] files = getStorageDirectory().listFiles();

        if (files == null) {
            return new ArrayList<>();
        }

        return Arrays.asList(files);
    }

    @Override
    public boolean deleteFile(String fileName) {

        File file = getFile(fileName);

        if (file == null) {
            return false;
        }

        return file.delete();
    }
}