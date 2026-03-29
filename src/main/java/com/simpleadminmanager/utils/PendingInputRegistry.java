package com.simpleadminmanager.utils;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PendingInputRegistry {

    private final Map<UUID, PendingChatInput> byAdmin = new ConcurrentHashMap<>();

    public void set(UUID adminId, PendingChatInput input) {
        byAdmin.put(adminId, input);
    }

    public @Nullable PendingChatInput take(UUID adminId) {
        return byAdmin.remove(adminId);
    }

    public @Nullable PendingChatInput peek(UUID adminId) {
        return byAdmin.get(adminId);
    }

    public void clear(UUID adminId) {
        byAdmin.remove(adminId);
    }

    public void clearAll() {
        byAdmin.clear();
    }
}
