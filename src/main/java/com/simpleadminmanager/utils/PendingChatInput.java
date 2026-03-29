package com.simpleadminmanager.utils;

import java.util.UUID;

/** Staff escolheu motivo custom: próxima linha no chat vira o motivo. */
public final class PendingChatInput {

    public enum Kind {
        KICK_REASON,
        BAN_REASON,
        MUTE_REASON,
        WARN_REASON
    }

    private final Kind kind;
    private final UUID targetPlayer;
    private final long durationMillis;

    public PendingChatInput(Kind kind, UUID targetPlayer, long durationMillis) {
        this.kind = kind;
        this.targetPlayer = targetPlayer;
        this.durationMillis = durationMillis;
    }

    public Kind getKind() {
        return kind;
    }

    public UUID getTargetPlayer() {
        return targetPlayer;
    }

    public long getDurationMillis() {
        return durationMillis;
    }
}
