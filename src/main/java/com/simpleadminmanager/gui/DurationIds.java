package com.simpleadminmanager.gui;

import org.jetbrains.annotations.Nullable;

/** IDs fixos na linha de duração da GUI (PDC nos itens). */
public final class DurationIds {

    public static final String M30 = "30m";
    public static final String H1 = "1h";
    public static final String H6 = "6h";
    public static final String D1 = "1d";
    public static final String D7 = "7d";
    public static final String D30 = "30d";
    public static final String PERM = "perm";

    private DurationIds() {
    }

    public static @Nullable Long millisForBanMute(@Nullable String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case M30 -> 30L * 60 * 1000;
            case H1 -> 60L * 60 * 1000;
            case H6 -> 6L * 60 * 60 * 1000;
            case D1 -> 24L * 60 * 60 * 1000;
            case D7 -> 7L * 24 * 60 * 60 * 1000;
            case D30 -> 30L * 24 * 60 * 60 * 1000;
            case PERM -> 0L;
            default -> null;
        };
    }

    public static String[] orderedIds() {
        return new String[]{M30, H1, H6, D1, D7, D30, PERM};
    }
}
