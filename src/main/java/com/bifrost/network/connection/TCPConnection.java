package com.bifrost.network.connection;

import java.net.Socket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

public class TCPConnection implements Connection {
    private final Socket socket;
    private final  PrintWriter writer;

    public TCPConnection(Socket socket) {
        this.socket = socket;
        try {
            this.writer = createWriter();
        } catch (Exception e) {
            throw new RuntimeException("Error creating writer: " + e.getMessage());
        }        
    }

    private PrintWriter createWriter() throws IOException{
        OutputStream opStream = this.socket.getOutputStream();
        return new PrintWriter(new OutputStreamWriter(opStream), true);
    }

    @Override
    public InputStream ipStream() throws IOException {
        return this.socket.getInputStream();
    }

    @Override
    public OutputStream opStream() throws IOException {
        return this.socket.getOutputStream();
    }

    @Override
    public void closeConnection() {
        try {
            this.socket.close();
        } catch (Exception e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }

    @Override
    public boolean isClosed() {
        return this.socket.isClosed();
    }

    private void writeToSocket(String data) {
        try {
            writer.println(data);
            writer.flush();
        } catch (Exception e) {
            throw new RuntimeException("Error writing to socket: " + e.getMessage());
        }

    }

    @Override
    public void write(String data) throws IOException {
        writeToSocket(data);
    }

}
