package com.bifrost.network.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface Connection{   
    InputStream ipStream() throws IOException;
    OutputStream opStream() throws IOException;
    void closeConnection();
    void cleanup();
    boolean isClosed();
}
