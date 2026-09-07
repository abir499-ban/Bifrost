package com.bifrost.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.bifrost.executor.Executor;
import com.bifrost.executor.ExecutorPoolTypes;
import com.bifrost.network.connection.TCPConnection;
import com.bifrost.network.protocol.IOPipe;
import com.bifrost.network.protocol.Protocol;
import com.bifrost.store.KVStore;
import com.bifrost.worker.ClientHandler;

public class TCPServer extends Server {
    private ServerSocket serverSocket;
    private ExecutorService pool;
    private final KVStore store;
    private final Protocol protocol;
    private AtomicInteger clientCounter = new AtomicInteger(0);

    public TCPServer(int port, Executor executor, KVStore store) {
        super(port);
        this.pool = executor.getExecutor(ExecutorPoolTypes.BaseExecutorPool);
        this.store = store;
        this.protocol = new IOPipe();
    }

    @Override
    public void startServer() {
        super.startServer();
        try {
            this.serverSocket = new ServerSocket(this.port);
            System.out.println("[TCPServer] Server started on port " + this.port);
            acceptConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void acceptConnection() {
        while (isRunning) {
            try {
                Socket clientSocket = serverSocket.accept();
                TCPConnection conn = new TCPConnection(clientSocket);
                clientCounter.incrementAndGet();
                System.out.println("[TCPServer] Accepted connection from " + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
                ClientHandler clientWorker = new ClientHandler(conn, store, protocol, clientCounter.get());
                pool.submit(clientWorker);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error occurred while accepting connection");
            }
            catch (Exception e) {
                if(isRunning){
                    e.printStackTrace();
                    System.out.println("Error occurred while accepting connection");
                }else{
                    System.out.println("[TCPServer] Server is shutting down, no longer accepting connections");
                }
            }
        }

    }

    @Override
    public void gracefulShutdown() {
        isRunning = false;
        pool.shutdown();
        try {
            if (!this.serverSocket.isClosed()) {
                this.serverSocket.close();
            }

            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }

        } catch (IOException | InterruptedException e) {
            // TODO: handle exception
            e.printStackTrace();
            pool.shutdownNow();
        } finally {
            System.out.println("[TCPServer] Server shutdown gracefully");
        }

    }

    @Override
    public void forceStopServer() {
        isRunning = false;
        pool.shutdownNow();
        try {
            if (!this.serverSocket.isClosed()) {
                this.serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
