package com.bifrost.executor;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import com.bifrost.config.MasterConfigs;

class ExecutorCreator{
    private int corePoolSize;
    private int maximumPoolSize;
    private int keepAliveTime;
    private int queueSize;
    private final ExecutorService pool;

    public ExecutorCreator(int corepoolSize , int maximumPoolSize , int keepAliveTime, int queueSize){
        this.corePoolSize = corepoolSize;
        this.maximumPoolSize = maximumPoolSize;
        this.keepAliveTime = keepAliveTime;
        this.queueSize = queueSize;
        this.pool = new ThreadPoolExecutor(corepoolSize, maximumPoolSize, keepAliveTime, TimeUnit.SECONDS, new LinkedBlockingQueue<>(queueSize) , new CallerRunsPolicy());
    }

    public ExecutorService setCorePoolSize(int corePoolSize){
        this.corePoolSize = corePoolSize;
        ((ThreadPoolExecutor) pool).setCorePoolSize(corePoolSize);
        return pool;
    }

    public ExecutorService setMaximumPoolSize(int maximumPoolSize){
        this.maximumPoolSize = maximumPoolSize;
        ((ThreadPoolExecutor) pool).setMaximumPoolSize(maximumPoolSize);
        return pool;
    }

    public ExecutorService setKeepAliveTime(int keepAliveTime){
        this.keepAliveTime = keepAliveTime;
        ((ThreadPoolExecutor) pool).setKeepAliveTime(keepAliveTime, TimeUnit.SECONDS);
        return pool;
    }

    public ExecutorService clone(){
        return new ThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, TimeUnit.SECONDS, new LinkedBlockingQueue<>(queueSize) , new CallerRunsPolicy());
    }
}

public class Executor {
    private final HashMap<ExecutorPoolTypes , ExecutorCreator> executorPoolRegistry;

    public Executor(){
        executorPoolRegistry = new HashMap<>();
        createBaseExecutor();
    }


    public void createBaseExecutor(){
        ExecutorCreator baseExecutor = new ExecutorCreator(MasterConfigs.CORE_THREADS, MasterConfigs.MAX_THREADS, MasterConfigs.KEEP_ALIVE_SECONDS, MasterConfigs.QUEUE_CAPACITY);
        this.executorPoolRegistry.put(ExecutorPoolTypes.BaseExecutorPool, baseExecutor);
    }

    public ExecutorService getExecutor(ExecutorPoolTypes poolType){
        return this.executorPoolRegistry.get(poolType).clone();
    }
    
}
