package com.bifrost.worker;

import com.bifrost.dto.Request;
import com.bifrost.dto.Response;
import com.bifrost.network.connection.Connection;
import com.bifrost.network.protocol.Protocol;
import com.bifrost.store.KVStore;
import com.bifrost.task.AbstractBaseTask;
import com.bifrost.task.TaskFactory;

public class ClientHandler implements Runnable {
    private final Connection connection;
    private final KVStore store;
    private final Protocol protocol;
    private final int clientID;

    public ClientHandler(Connection connection, KVStore store, Protocol protocol, int clientID) {
        this.connection = connection;
        this.store = store;
        this.protocol = protocol;
        this.clientID = clientID;
    }

    private Response handleRequest(Request req) {
        try {
            if (!Request.isValidRequest(req)) {
                return Response.BadResponse("Invalid request");
            }

            AbstractBaseTask task = TaskFactory.createTask(req, connection, store);
            Response res = task.execute();
            return res;

        } catch (Exception e) {
            // TODO: handle exception
            throw new RuntimeException("Error occurred while handling request: " + e.getMessage());
        }

    }

    @Override
    public void run() {
        try {
            while (!connection.isClosed()) {
                Request req = this.protocol.parse(connection);

                Response res = handleRequest(req);

                connection.write(this.protocol.serialize(res));

            }
        } catch (Exception e) {
            System.out.println("Error occurred while handling client " + clientID + ": " + e.getMessage());
            try {
                connection.write(protocol.serialize(Response.BadResponse("Server error")));
            } catch (Exception exception) {
                System.out.println(
                        "Error occurred while sending error response to client " + clientID + ": " + exception.getMessage());
                System.out.println("Closing connection with client " + clientID);
            }
        } finally {
            connection.closeConnection();
        }

    }
}
