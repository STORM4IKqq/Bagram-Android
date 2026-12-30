package org.telegram.bagram;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.Set;

/**
 * Скрытая папка с чатами для «Баграм».
 * Хранит ID скрытых диалогов и SHA-256 хеш PIN-кода локально на устройстве.
 */
public final class BagramHiddenFolder {

    private static final String KEY_HIDDEN_DIALOGS = "hidden_dialog_ids";

    private BagramHiddenFolder() {
    }

    public static Set<Long> getHiddenDialogIds() {
        Set<String> raw = BagramConfig.getStringSet(KEY_HIDDEN_DIALOGS);
        Set<Long> result = new HashSet<>();
        for (String s : raw) {
            try {
                result.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public static boolean isDialogHidden(long dialogId) {
        BagramConfig.ensureLoaded();
        if (!BagramConfig.hiddenFolderEnabled) {
            return false;
        }
        return BagramConfig.getStringSet(KEY_HIDDEN_DIALOGS).contains(String.valueOf(dialogId));
    }

    public static void addHiddenDialog(long dialogId) {
        Set<String> set = BagramConfig.getStringSet(KEY_HIDDEN_DIALOGS);
        set.add(String.valueOf(dialogId));
        BagramConfig.saveStringSet(KEY_HIDDEN_DIALOGS, set);
    }

    public static void removeHiddenDialog(long dialogId) {
        Set<String> set = BagramConfig.getStringSet(KEY_HIDDEN_DIALOGS);
        set.remove(String.valueOf(dialogId));
        BagramConfig.saveStringSet(KEY_HIDDEN_DIALOGS, set);
    }

    public static void clearAll() {
        BagramConfig.saveStringSet(KEY_HIDDEN_DIALOGS, new HashSet<>());
    }

    public static boolean hasPin() {
        BagramConfig.ensureLoaded();
        return BagramConfig.hiddenFolderPinHash != null && !BagramConfig.hiddenFolderPinHash.isEmpty();
    }

    public static boolean verifyPin(String pin) {
        if (pin == null || pin.isEmpty()) {
            return false;
        }
        return sha256(pin).equals(BagramConfig.hiddenFolderPinHash);
    }

    public static void setPin(String pin) {
        String hash = pin == null || pin.isEmpty() ? "" : sha256(pin);
        BagramConfig.hiddenFolderPinHash = hash;
        BagramConfig.saveString("hiddenFolderPinHash", hash);
    }

    private static EditText createPinInput(Context context, String hint) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        int pad = AndroidUtilities.dp(16);
        input.setPadding(pad, pad / 2, pad, pad / 2);
        return input;
    }

    public static void promptSetPin(Context context, Runnable onDone) {
        EditText input = createPinInput(context, "Например: 1234");
        new AlertDialog.Builder(context)
                .setTitle("PIN для скрытой папки")
                .setMessage("Задай PIN-код (4–12 цифр), чтобы прятать и открывать скрытые чаты:")
                .setView(input)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String pin = input.getText().toString().trim();
                    if (pin.length() < 4) {
                        Toast.makeText(context, "Минимум 4 цифры", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    setPin(pin);
                    Toast.makeText(context, "PIN установлен", Toast.LENGTH_SHORT).show();
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    public static void promptUnlock(Context context, Runnable onSuccess) {
        if (!hasPin()) {
            if (onSuccess != null) onSuccess.run();
            return;
        }
        EditText input = createPinInput(context, "Введите PIN");
        new AlertDialog.Builder(context)
                .setTitle("Скрытая папка Баграм")
                .setView(input)
                .setPositiveButton("Открыть", (d, w) -> {
                    if (verifyPin(input.getText().toString().trim())) {
                        if (onSuccess != null) onSuccess.run();
                    } else {
                        Toast.makeText(context, "Неверный PIN", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен на устройстве", e);
        }
    }
}
