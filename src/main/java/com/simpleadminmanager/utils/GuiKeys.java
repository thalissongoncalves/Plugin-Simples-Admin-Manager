package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.NamespacedKey;

/** PDC: índice de motivo, id de duração, escolha de idioma. */
public final class GuiKeys {

    public static final String REASON_INDEX = "sam_reason_idx";
    public static final String DURATION_ID = "sam_dur_id";
    public static final String LOCALE_CHOICE = "sam_locale";

    private GuiKeys() {
    }

    public static NamespacedKey reasonIndexKey() {
        return new NamespacedKey(SimpleAdminManager.getInstance(), REASON_INDEX);
    }

    public static NamespacedKey durationIdKey() {
        return new NamespacedKey(SimpleAdminManager.getInstance(), DURATION_ID);
    }

    public static NamespacedKey localeChoiceKey() {
        return new NamespacedKey(SimpleAdminManager.getInstance(), LOCALE_CHOICE);
    }
}
