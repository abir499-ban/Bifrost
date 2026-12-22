package com.bifrostclient;

import java.io.IOException;

public interface RequestClient extends  AutoCloseable{
    String sendRequest(String req) throws IOException;
    @Override
    void close() throws IOException;
}
