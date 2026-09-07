package com.bifrost.server;

import com.bifrost.config.MasterConfigs;
import com.bifrost.executor.Executor;
import com.bifrost.network.Server;
import com.bifrost.network.TCPServer;
import com.bifrost.store.KVStore;
import com.bifrost.store.proxy.HashMapKVStoreProxy;

public class BiFrostServer {
    public static void main(String args[]) {
        Executor executor = new Executor();
        KVStore store = new HashMapKVStoreProxy();

        Server tcpServer = new TCPServer(MasterConfigs.PORT, executor, store);
        try {

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[BiFrostServer] Shutting down server");
                tcpServer.gracefulShutdown();
            }));

            System.out.println("[BiFrostServer] Starting server");
            tcpServer.startServer();
        } catch (Exception e) {
            // TODO: handle exception
            if (tcpServer.isRunning) {
                System.out.println("[BiFrostServer] Error occurred while starting server. Force Stopping Server: "
                        + e.getMessage());
                tcpServer.forceStopServer();
            }
        }

    }
}
