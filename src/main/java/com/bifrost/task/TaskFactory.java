package com.bifrost.task;

import java.util.Optional;
import java.time.Instant;

import com.bifrost.dto.Command;
import com.bifrost.network.connection.Connection;
import com.bifrost.store.KVStore;

class GetTask extends AbstractBaseTask<Optional<String>>{
    private String key;
    public GetTask(Connection connection , KVStore store){
        super(connection, store);
    }

    public void setKey(String key){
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
    private  String key;
    private  String value;

    public PutTask(Connection connection , KVStore store){
        super(connection, store);
    }

    public void setArgs(String key , String value){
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
    private  String key;

    public DeleteTask(Connection connection , KVStore store){
        super(connection, store);
    }

    public void setKey(String key){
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
    public static<T> AbstractBaseTask<T> createTask(Command command, Connection connection , KVStore store){
        switch(command){
            case Command.GET:
                return (AbstractBaseTask<T>) new GetTask(connection, store);
            case Command.PUT:
                return (AbstractBaseTask<T>) new PutTask(connection, store);
            case Command.DELETE:
                return (AbstractBaseTask<T>) new DeleteTask(connection, store);
            default:
                throw new IllegalArgumentException("Unknown command: " + command);
        }
    }
    
}
