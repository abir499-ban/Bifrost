package com.bifrostclient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient implements RequestClient {
    private final int port = CLIConfig.getPort();
    private final String host = CLIConfig.getHost();
    private final Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    public TCPClient() throws IOException {
        try {
            this.socket = new Socket(host, port);
        } catch (Exception e) {
            // TODO: handle exception
            closeSocket();
            throw new IOException("Failed to connect to server at " + host + ":" + port, e);
        }

        try {
            initializeStreams();
        } catch (Exception e) {
            closeSocket();
            throw new IOException("Failed to initialize streams for socket connection", e);
        }
    }

    private void initializeStreams() throws Exception {

        this.writer = new PrintWriter(socket.getOutputStream(), true);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

    }

    @Override
    public String sendRequest(String req) throws IOException {
        try {
            writer.println(req);
            writer.flush();
            if (writer.checkError()) {
                throw new IOException("Error occurred while sending request");
            }

            String resp = reader.readLine();

            if (resp == null) {
                throw new IOException("Server closed the connection unexpectedly");
            }

            return resp;

        } catch (IOException e) {
            // TODO: handle exception
            throw new IOException("Error occurred while sending request: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() throws IOException {
        writer.close();
        reader.close();
        socket.close();
    }

    private void closeSocket() throws IOException{
        if(socket != null && !socket.isClosed()) socket.close();
    }
}
