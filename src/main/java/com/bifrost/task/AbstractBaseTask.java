package com.bifrost.task;

import com.bifrost.dto.Command;
import com.bifrost.store.KVStore;
import com.bifrost.dto.Response;


interface BaseTask{
    Response execute();
    Command getCommand();
}

public abstract class AbstractBaseTask implements BaseTask {
    protected final KVStore store;
    protected  String executedAt;
    
    public AbstractBaseTask( KVStore store) {
        this.store = store;
    }

    public String getExecutionTimeStamp(){
        return executedAt;
    }
    
}
