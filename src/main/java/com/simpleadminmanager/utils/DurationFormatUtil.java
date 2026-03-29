package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;

import java.util.concurrent.TimeUnit;

public final class DurationFormatUtil {

    private DurationFormatUtil() {
    }

    public static String banMuteLabel(long durationMillis, String localeKey) {
        if (durationMillis <= 0) {
            return SimpleAdminManager.getInstance().getLocaleManager().textForLocale(localeKey, "durations.perm");
        }
        return formatMillis(durationMillis, localeKey);
    }

    public static String formatMillis(long millis, String localeKey) {
        String norm = SimpleAdminManager.getInstance().getLocaleManager().normalizeLocaleKey(localeKey);
        if (millis < TimeUnit.MINUTES.toMillis(1)) {
            return switch (norm) {
                case LocaleManager.LOCALE_EN -> "less than 1 minute";
                case LocaleManager.LOCALE_ES -> "menos de 1 minuto";
                default -> "menos de 1 minuto";
            };
        }
        long days = TimeUnit.MILLISECONDS.toDays(millis);
        long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        return switch (norm) {
            case LocaleManager.LOCALE_EN -> spellEnglish(days, hours, minutes);
            case LocaleManager.LOCALE_ES -> spellSpanish(days, hours, minutes);
            default -> spellPortuguese(days, hours, minutes);
        };
    }

    private static String spellPortuguese(long days, long hours, long minutes) {
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append(days == 1 ? " dia" : " dias");
        }
        if (hours > 0) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(hours).append(hours == 1 ? " hora" : " horas");
        }
        if (minutes > 0 || sb.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append(" e ");
            }
            sb.append(minutes).append(minutes == 1 ? " minuto" : " minutos");
        }
        return sb.toString();
    }

    private static String spellEnglish(long days, long hours, long minutes) {
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append(days == 1 ? " day" : " days");
        }
        if (hours > 0) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(hours).append(hours == 1 ? " hour" : " hours");
        }
        if (minutes > 0 || sb.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append(" and ");
            }
            sb.append(minutes).append(minutes == 1 ? " minute" : " minutes");
        }
        return sb.toString();
    }

    private static String spellSpanish(long days, long hours, long minutes) {
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append(days == 1 ? " día" : " días");
        }
        if (hours > 0) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(hours).append(hours == 1 ? " hora" : " horas");
        }
        if (minutes > 0 || sb.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append(" y ");
            }
            sb.append(minutes).append(minutes == 1 ? " minuto" : " minutos");
        }
        return sb.toString();
    }
}
