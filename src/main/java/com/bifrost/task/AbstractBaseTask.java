package com.bifrost.task;

import com.bifrost.dto.Command;
import com.bifrost.network.connection.Connection;
import com.bifrost.store.KVStore;
import com.bifrost.dto.Response;


interface BaseTask{
    Response execute();
    Command getCommand();
    Connection getConnection();
}

public abstract class AbstractBaseTask implements BaseTask {
    protected final Connection connection;
    protected final KVStore store;
    protected  String executedAt;
    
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
