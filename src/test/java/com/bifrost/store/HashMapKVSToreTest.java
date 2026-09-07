package com.bifrost.store;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class HashMapKVSToreTest {
    private KVStore store;

    @BeforeEach
    public void setUp() {
        store = new HashMapKVStore();
    }

    @Test
    void testPutAndGet() {
        store.put("key1", "value1");

        Optional<String> value = store.get("key1");

        assertTrue(value.isPresent());
        assertEquals("value1", value.get());
    }

    @Test
    void testMissingKey() {
        Optional<String> value = store.get("missingKey");

        assertTrue(value.isEmpty());
    }

    @Test
    void deleteExistingKey() {
        store.put("key1", "value1");

        store.delete("key1");

        Optional<String> value = store.get("name");
        assertTrue(value.isEmpty());

    }

    @Test 
    void testDeleteMissingKeyDoesNotThrow(){
        assertDoesNotThrow(()->store.delete("someKey"));
    }

}
