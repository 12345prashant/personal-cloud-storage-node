package com.personalcloud.storagenode.utils;

import android.os.Environment;
import android.os.StatFs;

public class StorageUtil {

    public static long getTotalSpace() {

        StatFs statFs =
                new StatFs(Environment.getDataDirectory().getPath());

        return statFs.getTotalBytes();
    }

    public static long getFreeSpace() {

        StatFs statFs =
                new StatFs(Environment.getDataDirectory().getPath());

        return statFs.getAvailableBytes();
    }

    public static long getUsedSpace() {

        return getTotalSpace() - getFreeSpace();
    }

}