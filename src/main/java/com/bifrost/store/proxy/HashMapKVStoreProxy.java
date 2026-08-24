package com.bifrost.store.proxy;

import com.bifrost.store.*;

public class HashMapKVStoreProxy extends KVStoreProxy {
    @Override
    protected KVStore createStore() {
        return new HashMapKVStore();
    }

    public HashMapKVStoreProxy() {
        super();
    }

    @Override
    public String get(String key){
        String res = nullGuard(store.get(key));
        log("GET", key, res);
        return res;
    }

    @Override
    public void put(String key , String value){
        nullGuard(value);
        store.put(key , value);
        log("PUT" , key , value);
    }

    @Override
    public void delete(String key){
        store.delete(key);
        log("DELETE" , key , null);
    }
}
