package com.bifrost.dto;

public class Response {
    public final Status status;
    public final String value;

    public Response(Status status, String value) {
        this.status = status;
        this.value = value;
    }

    // static factories
    public static Response SuccessfulRead(String value) {
        return new Response(Status.OK, value);
    }

    public static Response SuccessfullWrite() {
        return new Response(Status.OK, null);
    }

    public static Response NullValueResponse() {
        return new Response(Status.NULL, null);
    }

    public static Response BadResponse(String msg) {
        return new Response(Status.ERROR, msg);
    }

}
