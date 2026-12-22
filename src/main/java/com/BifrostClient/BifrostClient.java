package com.bifrostclient;


import java.io.IOException;

public class BifrostClient {
    public static void main(String[] args){
        try(
            TCPClient client = new TCPClient()
        ) {
            CLI cli = new CLI(client);
            cli.start();
        }catch(IOException e){
            System.out.println("Error: Unable to connect to the server.");
            e.printStackTrace();
        }

    }
}
