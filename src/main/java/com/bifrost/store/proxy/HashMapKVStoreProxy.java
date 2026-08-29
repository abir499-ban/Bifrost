package com.bifrost.store.proxy;

import java.util.Optional;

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
    public Optional<String> get(String key){
        Optional<String> res = store.get(key);
        log("GET", key, res.orElse(null));
        return res;
    }

    @Override
    public void put(String key , String value){
        String normalized = nullGuard(value).orElse(null);
        store.put(key , normalized);
        log("PUT" , key , normalized);
    }

    @Override
    public void delete(String key){
        store.delete(key);
        log("DELETE" , key , null);
    }
}
