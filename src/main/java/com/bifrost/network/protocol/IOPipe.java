package com.bifrost.network.protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import com.bifrost.dto.*;
import com.bifrost.network.connection.Connection;

public class IOPipe implements Protocol {

    private Request buildRequest(String reqLine) {
        if (reqLine == null || reqLine.isEmpty() || reqLine.trim().length() == 0) {
            return null;
        }

        String[] tokens = reqLine.split(" ");
        Command command = null;
        try {
            command = Command.valueOf(tokens[0].toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid command" + e.getMessage());
            return null;
        }

        List<String> args = new ArrayList<>();

        switch (command) {
            case Command.GET:
                if (tokens.length < 2) {
                    System.out.println("Invalid GET request: missing key");
                    return null;
                }
                args = List.of(tokens[1]);
                break;
            case Command.PUT:
                if (tokens.length < 3) {
                    System.out.println("Invalid PUT request: missing key or value");
                    return null;
                }
                args = List.of(tokens[1], tokens[2]);
                break;
            case Command.DELETE:
                if (tokens.length < 2) {
                    System.out.println("Invalid DELETE request: missing key");
                    return null;
                }
                args = List.of(tokens[1]);
                break;
            default:
                System.out.println("Invalid command");
                return null;
        }

        return new Request(command, args);

    }

    @Override
    public Request parse(Connection conn) throws IOException {
        try {
            InputStreamReader ipStreamReader = new InputStreamReader(conn.ipStream());
            BufferedReader bfReader = new BufferedReader(ipStreamReader);

            String requestLine = bfReader.readLine();

            if(requestLine == null){
                throw new IOException("Client disConnected");
            }
            return buildRequest(requestLine);
        } catch (IOException e) {
            System.out.println("Error parsing request: " + e.getMessage());
            throw e;
        }

    }

    @Override
    public String serialize(Response response) throws IOException{
        String status = response.status.toString();
        String value = response.value != null ? response.value : "";
        return (value != null && !value.isEmpty()) ? status + ":" + value : status;
    }

}
