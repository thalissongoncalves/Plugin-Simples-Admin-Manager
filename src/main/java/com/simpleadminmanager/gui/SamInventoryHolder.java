package com.simpleadminmanager.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class SamInventoryHolder implements InventoryHolder {

    private Inventory inventory;
    private final GuiType guiType;
    @Nullable
    private final UUID targetUuid;
    private final int page;
    private final long durationMillis;

    public SamInventoryHolder(
            @NotNull GuiType guiType,
            @Nullable UUID targetUuid,
            int page,
            long durationMillis
    ) {
        this.guiType = guiType;
        this.targetUuid = targetUuid;
        this.page = page;
        this.durationMillis = durationMillis;
    }

    public void setInventory(@NotNull Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public @NotNull GuiType getGuiType() {
        return guiType;
    }

    public @Nullable UUID getTargetUuid() {
        return targetUuid;
    }

    public int getPage() {
        return page;
    }

    public long getDurationMillis() {
        return durationMillis;
    }
}
