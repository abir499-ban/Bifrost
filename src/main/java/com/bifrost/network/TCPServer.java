package com.bifrost.network;

import java.net.ServerSocket;

public class TCPServer extends  Server{
    private ServerSocket serverSocket;

    public TCPServer(int port){
        super(port);
    }
    
    @Override
    public void acceptConnection(){

    }

    @Override
    public void gracefulShutdown(){

    }

}
