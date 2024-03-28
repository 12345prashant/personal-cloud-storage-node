package com.personalcloud.storagenode.controller;

import com.personalcloud.storagenode.config.AppConfig;

import fi.iki.elonen.NanoHTTPD;

public class HealthController {

    public NanoHTTPD.Response health() {

        String jsonResponse =
                "{\n" +
                        "  \"success\": true,\n" +
                        "  \"application\": \"" + AppConfig.APP_NAME + "\",\n" +
                        "  \"status\": \"RUNNING\",\n" +
                        "  \"message\": \"Storage Node is healthy\"\n" +
                        "}";

        NanoHTTPD.Response response = NanoHTTPD.newFixedLengthResponse(
                NanoHTTPD.Response.Status.OK,
                "application/json",
                jsonResponse
        );

        response.addHeader("Content-Type", "application/json");

        return response;
    }
}