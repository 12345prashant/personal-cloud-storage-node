package com.personalcloud.storagenode.model;

public class HeartbeatRequest {

    private long usedSpace;
    private long freeSpace;

    public HeartbeatRequest(
            long usedSpace,
            long freeSpace
    ) {
        this.usedSpace = usedSpace;
        this.freeSpace = freeSpace;
    }

    public long getUsedSpace() {
        return usedSpace;
    }

    public long getFreeSpace() {
        return freeSpace;
    }
}