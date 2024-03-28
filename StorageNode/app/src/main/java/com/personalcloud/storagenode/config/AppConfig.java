package com.personalcloud.storagenode.config;

public final class AppConfig {

    private AppConfig() {
    }

    public static final String APP_NAME = "PersonalCloud Storage Node";

    public static final int SERVER_PORT = 8080;

    public static final String STORAGE_DIRECTORY = "PersonalCloud";

    public static final int HEARTBEAT_INTERVAL = 30000;

//    public static final String GATEWAY_BASE_URL = "http://10.161.78.45:8080";

    public static final String GATEWAY_BASE_URL =
            "https://personal-cloud-gateway-production.up.railway.app";

}