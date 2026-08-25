package com.bifrost.network;

public abstract class Server {
    protected final int port;
    protected volatile boolean isRunning;

    public Server(int port) {
        this.port = port;
    }
    
    public void startServer(){
        isRunning = true;
        acceptConnection();

    }
    public void forceStopServer(){
        isRunning = false;
    }
    public abstract void gracefulShutdown();
    

    public abstract void acceptConnection();

}
