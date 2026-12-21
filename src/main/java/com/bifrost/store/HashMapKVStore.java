package com.bifrost.store;

import java.util.*;

import com.bifrost.store.proxy.KVStoreProxy;

public class HashMapKVStore implements KVStore{
    private final Map<String, String> store = new HashMap<>();

    @Override
    public void put(String key  , String value){
        store.put(key , value);
    }

    @Override
    public Optional<String> get(String key){
        // String value = store.get(key);
        // return KVStoreProxy.nullGuard(value);
        return Optional.ofNullable(store.get(key));
    }
    
    @Override
    public void delete(String key){
        store.remove(key);
    }
    
}
