
package com.bifrost.store;

import java.lang.String;
import java.util.Optional;


public interface KVStore{
    Optional<String> get(String key);
    void put(String key , String value);
    void delete(String key);
}
