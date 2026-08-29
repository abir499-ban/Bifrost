package com.bifrost.task;

import com.bifrost.dto.Command;
import com.bifrost.network.connection.Connection;
import com.bifrost.store.KVStore;


interface BaseTask<T>{
    T execute();
    Command getCommand();
    Connection getConnection();
}

public abstract class AbstractBaseTask<T> implements BaseTask<T> {
    protected final Connection connection;
    protected final KVStore store;
    protected static String executedAt;
    
    public AbstractBaseTask(Connection connection , KVStore store) {
        this.connection = connection;
        this.store = store;
    }

    public Connection getConnection(){
        return this.connection;
    }
    public String getExecutionTimeStamp(){
        return executedAt;
    }
    
}
