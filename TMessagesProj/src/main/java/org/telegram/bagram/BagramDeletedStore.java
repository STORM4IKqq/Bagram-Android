package org.telegram.bagram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Локальное хранилище ID удалённых сообщений для антиудаления «Баграм».
 * Хранит ключи вида "dialogId:messageId" и переживает перезапуск приложения.
 */
public final class BagramDeletedStore {

    private static final String PREFS_NAME = "bagram_deleted_messages";
    private static final String KEY_IDS = "ids";
    private static final int MAX_STORED = 5000;

    private static final Object LOCK = new Object();
    private static LinkedHashSet<String> cache;

    private BagramDeletedStore() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static LinkedHashSet<String> getCacheLocked() {
        if (cache == null) {
            SharedPreferences p = getPrefs();
            Set<String> stored = p != null ? p.getStringSet(KEY_IDS, null) : null;
            cache = stored == null ? new LinkedHashSet<>() : new LinkedHashSet<>(stored);
        }
        return cache;
    }

    private static String makeKey(long dialogId, int messageId) {
        return dialogId + ":" + messageId;
    }

    public static void markDeleted(long dialogId, Collection<Integer> messageIds) {
        BagramConfig.ensureLoaded();
        if (!BagramConfig.antiDelete || messageIds == null || messageIds.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            LinkedHashSet<String> set = getCacheLocked();
            for (Integer id : messageIds) {
                if (id != null && id > 0) {
                    String key = makeKey(dialogId, id);
                    if (set.size() >= MAX_STORED && !set.contains(key)) {
                        Iterator<String> it = set.iterator();
                        if (it.hasNext()) {
                            it.next();
                            it.remove();
                        }
                    }
                    set.add(key);
                }
            }
            SharedPreferences p = getPrefs();
            if (p != null) {
                p.edit().putStringSet(KEY_IDS, new HashSet<>(set)).apply();
            }
        }
    }

    public static boolean isDeleted(long dialogId, int messageId) {
        BagramConfig.ensureLoaded();
        if (!BagramConfig.antiDelete || messageId <= 0) {
            return false;
        }
        synchronized (LOCK) {
            return getCacheLocked().contains(makeKey(dialogId, messageId));
        }
    }

    public static int getCount() {
        synchronized (LOCK) {
            return getCacheLocked().size();
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            if (cache != null) {
                cache.clear();
            }
            SharedPreferences p = getPrefs();
            if (p != null) {
                p.edit().clear().apply();
            }
        }
    }
}
