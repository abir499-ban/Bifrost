package com.bifrost.store.proxy;

import com.bifrost.store.KVStore;
import java.time.Instant;
import java.util.Optional;

public abstract class KVStoreProxy implements KVStore {
    protected abstract KVStore createStore();

    protected final KVStore store;

    public KVStoreProxy() {
        this.store = createStore();
    }

    // add logging proxy function
    protected void log(String command, String key, String val) {
        String log = "[%s] %s %s %s\n".formatted(Instant.now().toString(), command, key, val);
        System.out.printf(log);
    }

    // add lazy loading function

    // TODO: better null guard
    public static Optional<String> nullGuard(String value) {
        return Optional.ofNullable(value)
                .filter(v -> !"null".equalsIgnoreCase(v));
    }

}
