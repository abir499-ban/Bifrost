package com.bifrost.store;

import java.util.*;

public class HashMapKVStore implements KVStore{
    private final Map<String, String> store = new HashMap<>();

    @Override
    public void put(String key  , String value){
        store.put(key , value);
    }

    @Override
    public String get(String key){
        return store.get(key);
    }
    
    @Override
    public void delete(String key){
        store.remove(key);
    }
    
}
