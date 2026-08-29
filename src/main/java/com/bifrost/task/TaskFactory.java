package com.bifrost.task;

import java.util.Optional;
import java.time.Instant;

import com.bifrost.dto.Command;
import com.bifrost.dto.Request;
import com.bifrost.network.connection.Connection;
import com.bifrost.store.KVStore;

class GetTask extends AbstractBaseTask<Optional<String>>{
    private final String key;
    public GetTask(Connection connection , KVStore store, String key){
        super(connection, store);
        this.key = key;
    }


    @Override
    public Optional<String> execute(){
        try {
            executedAt = Instant.now().toString();
            Optional<String> valueToBeReturned = store.get(key);
            return valueToBeReturned;

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Command getCommand(){
        return Command.GET;
    }

}

class PutTask extends AbstractBaseTask<Void>{
    private final String key;
    private final String value;

    public PutTask(Connection connection , KVStore store, String key, String value){
        super(connection, store);
        this.key = key;
        this.value = value;
    }

   

    @Override
    public Void execute(){
        try {
            executedAt = Instant.now().toString();
            store.put(key , value);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Command getCommand(){
        return Command.PUT;
    }

}

class DeleteTask extends AbstractBaseTask<Void>{
    private final String key;

    public DeleteTask(Connection connection , KVStore store, String key){
        super(connection, store);
        this.key = key;
    }

    @Override
    public Void execute(){
        try {
            executedAt = Instant.now().toString();
            store.delete(key);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Command getCommand(){
        return Command.DELETE;
    }

}

public class TaskFactory {
    public static<T> AbstractBaseTask<T> createTask(Request req, Connection connection , KVStore store){
        switch(req.command){
            case Command.GET:
                return (AbstractBaseTask<T>) new GetTask(connection, store , req.args.get(0));
            case Command.PUT:
                return (AbstractBaseTask<T>) new PutTask(connection, store, req.args.get(0), req.args.get(1));
            case Command.DELETE:
                return (AbstractBaseTask<T>) new DeleteTask(connection, store, req.args.get(0));
            default:
                throw new IllegalArgumentException("Unknown command: " + req.command);
        }
    }
    
}
