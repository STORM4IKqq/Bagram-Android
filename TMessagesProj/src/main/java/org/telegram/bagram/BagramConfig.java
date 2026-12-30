package org.telegram.bagram;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import org.telegram.messenger.ApplicationLoader;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Центральное хранилище всех настроек форка «Баграм».
 */
public final class BagramConfig {

    private static final String PREFS_NAME = "bagram_config";

    public static final String VERSION_NAME = "Баграм 1.0";
    public static final String BASE_TELEGRAM = "Telegram 13.5.0 (7494)";

    public static final String[] ACCENT_NAMES = new String[]{
            "Фиолетовый Баграм",
            "Неон-синий",
            "Изумрудный",
            "Закатный оранжевый",
            "Рубиновый",
            "Золотой"
    };

    public static final int[] ACCENT_COLORS = new int[]{
            Color.parseColor("#7C4DFF"),
            Color.parseColor("#00B0FF"),
            Color.parseColor("#00C853"),
            Color.parseColor("#FF6D00"),
            Color.parseColor("#FF1744"),
            Color.parseColor("#FFD600")
    };

    // Режим призрака и приватность
    public static boolean ghostMode = false;
    public static boolean hideReadMessages = false;
    public static boolean hideReadStories = false;
    public static boolean hideTyping = false;
    public static boolean hideOnline = false;

    // Антиудаление и история
    public static boolean antiDelete = true;
    public static float deletedAlpha = 0.55f;
    public static boolean showDeletedBadge = true;
    public static boolean saveEditHistory = true;

    // Скрытая папка с чатами
    public static boolean hiddenFolderEnabled = false;
    public static boolean hideHiddenFromSearch = true;
    public static String hiddenFolderPinHash = "";

    // Кастомизация
    public static int accentColorIndex = 0;
    public static int bubbleRadiusDp = 16;
    public static int avatarCornerDp = 24;
    public static boolean hideStories = false;
    public static boolean hidePhoneNumber = false;
    public static boolean useSystemFont = false;
    public static boolean disableDoubleTapReaction = false;

    // Удобство и защита
    public static boolean showUserIdInProfile = true;
    public static boolean confirmCall = true;
    public static boolean confirmSendSticker = false;
    public static boolean disableChannelNextSwipe = false;

    private static volatile boolean loaded = false;

    private BagramConfig() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (BagramConfig.class) {
            if (loaded) {
                return;
            }
            SharedPreferences p = getPrefs();
            if (p == null) {
                return;
            }
            ghostMode = p.getBoolean("ghostMode", ghostMode);
            hideReadMessages = p.getBoolean("hideReadMessages", hideReadMessages);
            hideReadStories = p.getBoolean("hideReadStories", hideReadStories);
            hideTyping = p.getBoolean("hideTyping", hideTyping);
            hideOnline = p.getBoolean("hideOnline", hideOnline);

            antiDelete = p.getBoolean("antiDelete", antiDelete);
            deletedAlpha = p.getFloat("deletedAlpha", deletedAlpha);
            showDeletedBadge = p.getBoolean("showDeletedBadge", showDeletedBadge);
            saveEditHistory = p.getBoolean("saveEditHistory", saveEditHistory);

            hiddenFolderEnabled = p.getBoolean("hiddenFolderEnabled", hiddenFolderEnabled);
            hideHiddenFromSearch = p.getBoolean("hideHiddenFromSearch", hideHiddenFromSearch);
            hiddenFolderPinHash = p.getString("hiddenFolderPinHash", hiddenFolderPinHash);

            accentColorIndex = p.getInt("accentColorIndex", accentColorIndex);
            bubbleRadiusDp = p.getInt("bubbleRadiusDp", bubbleRadiusDp);
            avatarCornerDp = p.getInt("avatarCornerDp", avatarCornerDp);
            hideStories = p.getBoolean("hideStories", hideStories);
            hidePhoneNumber = p.getBoolean("hidePhoneNumber", hidePhoneNumber);
            useSystemFont = p.getBoolean("useSystemFont", useSystemFont);
            disableDoubleTapReaction = p.getBoolean("disableDoubleTapReaction", disableDoubleTapReaction);

            showUserIdInProfile = p.getBoolean("showUserIdInProfile", showUserIdInProfile);
            confirmCall = p.getBoolean("confirmCall", confirmCall);
            confirmSendSticker = p.getBoolean("confirmSendSticker", confirmSendSticker);
            disableChannelNextSwipe = p.getBoolean("disableChannelNextSwipe", disableChannelNextSwipe);
            loaded = true;
        }
    }

    public static void saveBoolean(String key, boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static void saveInt(String key, int value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(key, value).apply();
        }
    }

    public static void saveFloat(String key, float value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putFloat(key, value).apply();
        }
    }

    public static void saveString(String key, String value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(key, value).apply();
        }
    }

    public static Set<String> getStringSet(String key) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return new HashSet<>();
        }
        Set<String> stored = p.getStringSet(key, Collections.emptySet());
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    public static void saveStringSet(String key, Set<String> values) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putStringSet(key, new HashSet<>(values)).apply();
        }
    }

    public static boolean shouldHideReadMessages() {
        ensureLoaded();
        return ghostMode || hideReadMessages;
    }

    public static boolean shouldHideReadStories() {
        ensureLoaded();
        return ghostMode || hideReadStories;
    }

    public static boolean shouldHideTyping() {
        ensureLoaded();
        return ghostMode || hideTyping;
    }

    public static boolean shouldHideOnline() {
        ensureLoaded();
        return ghostMode || hideOnline;
    }

    public static int getAccentColor() {
        ensureLoaded();
        int idx = Math.max(0, Math.min(accentColorIndex, ACCENT_COLORS.length - 1));
        return ACCENT_COLORS[idx];
    }

    public static void resetAll() {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().clear().apply();
        }
        loaded = false;
        ghostMode = false;
        hideReadMessages = false;
        hideReadStories = false;
        hideTyping = false;
        hideOnline = false;
        antiDelete = true;
        deletedAlpha = 0.55f;
        showDeletedBadge = true;
        saveEditHistory = true;
        hiddenFolderEnabled = false;
        hideHiddenFromSearch = true;
        hiddenFolderPinHash = "";
        accentColorIndex = 0;
        bubbleRadiusDp = 16;
        avatarCornerDp = 24;
        hideStories = false;
        hidePhoneNumber = false;
        useSystemFont = false;
        disableDoubleTapReaction = false;
        showUserIdInProfile = true;
        confirmCall = true;
        confirmSendSticker = false;
        disableChannelNextSwipe = false;
        ensureLoaded();
    }
}
