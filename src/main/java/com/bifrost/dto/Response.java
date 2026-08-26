package com.bifrost.dto;

public class Response {
    public final Status status;
    public final String value;

    public Response(Status status, String value){
        this.status = status;
        this.value = value;
    }
}
