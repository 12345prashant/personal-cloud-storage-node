package com.personalcloud.storagenode.api;

import android.content.Context;

import com.personalcloud.storagenode.controller.FileController;
import com.personalcloud.storagenode.controller.HealthController;
import com.personalcloud.storagenode.utils.Constants;

import fi.iki.elonen.NanoHTTPD;

public class HttpServer extends NanoHTTPD {

    private final HealthController healthController;
    private final FileController fileController;

    public HttpServer(Context context, int port) {

        super(port);

        healthController = new HealthController();
        fileController = new FileController(context);

    }


    private Response addCorsHeaders(Response response) {

        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        response.addHeader("Access-Control-Allow-Headers",
                "Content-Type, X-Upload-Token, X-File-Name");

        return response;
    }

    @Override
    public Response serve(IHTTPSession session) {

        if (session.getMethod() == Method.OPTIONS) {

            Response response = NanoHTTPD.newFixedLengthResponse(
                    Response.Status.OK,
                    "text/plain",
                    ""
            );

            response.addHeader("Access-Control-Allow-Origin", "*");
            response.addHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
            response.addHeader("Access-Control-Allow-Headers",
                    "Content-Type, X-Upload-Token, X-File-Name");

            return response;
        }

        String uri = session.getUri();
        Method method = session.getMethod();

        if (Constants.HEALTH.equals(uri)) {

            return addCorsHeaders(
                    healthController.health()
            );
        }

        if (Constants.FILES.equals(uri)) {

            if (method == Method.POST) {

                return addCorsHeaders(
                        fileController.upload(session)
                );
            }

            if (method == Method.GET) {

                return addCorsHeaders(
                    fileController.getAllFiles()
                );

            }
        }

        if (uri.startsWith(Constants.FILES + "/")) {

            String uuid =
                    uri.substring((Constants.FILES + "/").length());

            if (method == Method.GET) {

                return addCorsHeaders(
                    fileController.download(uuid)
                );

            }

            if (method == Method.DELETE) {

                return addCorsHeaders(
                        fileController.delete(uuid)
                );
            }
        }

        return addCorsHeaders(
                NanoHTTPD.newFixedLengthResponse(
                        Response.Status.NOT_FOUND,
                        "text/plain",
                        "404 Not Found"
                )
        );
    }

}