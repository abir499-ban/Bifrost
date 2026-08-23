
package com.bifrost.store;

import java.lang.String;


public interface KVStore{
    String get(String key);
    void put(String key , String value);
    void delete(String key);
}
