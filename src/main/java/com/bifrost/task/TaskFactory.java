package com.bifrost.task;

import java.util.Optional;
import java.time.Instant;

import com.bifrost.dto.Command;
import com.bifrost.dto.Request;
import com.bifrost.dto.Response;
import com.bifrost.network.connection.Connection;
import com.bifrost.store.KVStore;

class GetTask extends AbstractBaseTask{
    private final String key;
    public GetTask(Connection connection , KVStore store, String key){
        super(connection, store);
        this.key = key;
    }


    @Override
    public Response execute(){
        try {
            executedAt = Instant.now().toString();
            Optional<String> valueToBeReturned = store.get(key);
            return valueToBeReturned.isPresent() ? Response.SuccessfulRead(valueToBeReturned.get()) : Response.NullValueResponse(); 

        } catch (Exception e) {
            e.printStackTrace();
            return Response.BadResponse("Error occurred while executing GET request");
        }
    }

    @Override
    public Command getCommand(){
        return Command.GET;
    }

}

class PutTask extends AbstractBaseTask{
    private final String key;
    private final String value;

    public PutTask(Connection connection , KVStore store, String key, String value){
        super(connection, store);
        this.key = key;
        this.value = value;
    }

   

    @Override
    public Response execute(){
        try {
            executedAt = Instant.now().toString();
            store.put(key , value);
            return Response.SuccessfullWrite();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.BadResponse("Error occurred while executing PUT request");
        }
    }

    @Override
    public Command getCommand(){
        return Command.PUT;
    }

}

class DeleteTask extends AbstractBaseTask{
    private final String key;

    public DeleteTask(Connection connection , KVStore store, String key){
        super(connection, store);
        this.key = key;
    }

    @Override
    public Response execute(){
        try {
            executedAt = Instant.now().toString();
            store.delete(key);
            return Response.SuccessfullWrite();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.BadResponse("Error occurred while executing DELETE request");
        }
    }

    @Override
    public Command getCommand(){
        return Command.DELETE;
    }

}

public class TaskFactory {
    public static AbstractBaseTask createTask(Request req, Connection connection , KVStore store){
        switch(req.command){
            case Command.GET:
                return  new GetTask(connection, store , req.args.get(0));
            case Command.PUT:
                return new PutTask(connection, store, req.args.get(0), req.args.get(1));
            case Command.DELETE:
                return new DeleteTask(connection, store, req.args.get(0));
            default:
                throw new IllegalArgumentException("Unknown command: " + req.command);
        }
    }
    
}
