package com.bifrost.network.connection;

import java.net.Socket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class TCPConnection implements Connection{
    private final Socket socket;

    public TCPConnection(Socket socket){
        this.socket  = socket;
    }

    @Override
    public InputStream ipStream() throws IOException{
        return this.socket.getInputStream();
    }

    @Override
    public OutputStream opStream() throws IOException{
        return this.socket.getOutputStream();
    }

    @Override
    public void cleanup(){
        // cleaup resousrces if needed
    }

    @Override
    public void closeConnection(){
        try {
            cleanup();
            this.socket.close();
        } catch (Exception e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }

    @Override
    public boolean isClosed(){
        return this.socket.isClosed();
    }



}
