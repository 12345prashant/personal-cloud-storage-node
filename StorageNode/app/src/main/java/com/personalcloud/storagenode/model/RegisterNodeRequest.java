package com.personalcloud.storagenode.model;

public class RegisterNodeRequest {

    private String nodeId;
    private String nodeName;
    private Integer port;

    private String pairingCode;
    private Long totalSpace;
    private Long usedSpace;
    private Long freeSpace;

    private String ipAddress;

    public RegisterNodeRequest(
            String nodeId,
            String nodeName,
            Integer port,
            String pairingCode,
            Long totalSpace,
            Long usedSpace,
            Long freeSpace,
            String ipAddress) {

        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.port = port;
        this.totalSpace = totalSpace;
        this.usedSpace = usedSpace;
        this.freeSpace = freeSpace;
        this.pairingCode = pairingCode;
        this.ipAddress = ipAddress;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}