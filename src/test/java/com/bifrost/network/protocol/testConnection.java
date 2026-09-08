package com.bifrost.network.protocol;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import com.bifrost.network.connection.Connection;

class testConnection implements Connection {
    private String rawBytes;

    public testConnection(String rawBytes){
        this.rawBytes = rawBytes;
    }

    InputStream getRawIPStream(String rawBytes) {
        return new ByteArrayInputStream(rawBytes.getBytes(StandardCharsets.UTF_8));
    }


    @Override
    public InputStream ipStream() throws IOException {

        return getRawIPStream(rawBytes);

    }

    @Override

    public OutputStream opStream() throws IOException {
        return null;
    }

    @Override

    public void write(String data) throws IOException {
    }

    @Override

    public void closeConnection() {
    }

    @Override

    public boolean isClosed() {
        return false;
    }
}
