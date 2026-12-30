package org.telegram.bagram;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.TextPaint;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;

/**
 * Помощник отрисовки для ChatMessageCell:
 * - делает удалённые сообщения слегка прозрачными (BagramConfig.deletedAlpha);
 * - рисует снизу аккуратный значок корзины + подпись «удалено».
 */
public final class BagramMessageHelper {

    private static final TextPaint BADGE_TEXT_PAINT = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_ICON_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path TRASH_PATH = new Path();
    private static volatile boolean paintsReady = false;

    private BagramMessageHelper() {
    }

    private static void ensurePaints() {
        if (paintsReady) {
            return;
        }
        synchronized (BagramMessageHelper.class) {
            if (paintsReady) {
                return;
            }
            BADGE_TEXT_PAINT.setTextSize(AndroidUtilities.dp(10.5f));
            BADGE_TEXT_PAINT.setTypeface(AndroidUtilities.bold());
            BADGE_ICON_PAINT.setStyle(Paint.Style.STROKE);
            BADGE_ICON_PAINT.setStrokeWidth(AndroidUtilities.dp(1.2f));
            BADGE_ICON_PAINT.setStrokeCap(Paint.Cap.ROUND);
            BADGE_ICON_PAINT.setStrokeJoin(Paint.Join.ROUND);
            paintsReady = true;
        }
    }

    public static boolean isMessageDeleted(MessageObject msg) {
        if (msg == null || msg.messageOwner == null) {
            return false;
        }
        return BagramDeletedStore.isDeleted(msg.getDialogId(), msg.getId());
    }

    /**
     * Вызывать в onDraw() внутри ChatMessageCell перед отрисовкой пузыря/текста:
     * возвращает savedCount для последующего canvas.restoreToCount(savedCount),
     * либо -1 если сообщение обычное.
     */
    public static int saveDeletedAlphaLayer(Canvas canvas, MessageObject msg, int width, int height) {
        if (canvas == null || width <= 0 || height <= 0 || !isMessageDeleted(msg)) {
            return -1;
        }
        int alpha = Math.max(40, Math.min(255, Math.round(BagramConfig.deletedAlpha * 255f)));
        return canvas.saveLayerAlpha(0, 0, width, height, alpha);
    }

    /**
     * Рисует аккуратный значок удалённого (иконка корзины + «удалено») внизу пузыря.
     */
    public static void drawDeletedBadge(Canvas canvas, MessageObject msg, float startX, float bottomY, int color) {
        if (canvas == null || !BagramConfig.showDeletedBadge || !isMessageDeleted(msg)) {
            return;
        }
        ensurePaints();
        BADGE_ICON_PAINT.setColor(color);
        BADGE_TEXT_PAINT.setColor(color);

        float iconSize = AndroidUtilities.dp(10f);
        float yTop = bottomY - iconSize;

        // Крышка корзины
        canvas.drawLine(startX, yTop + AndroidUtilities.dp(2f), startX + iconSize, yTop + AndroidUtilities.dp(2f), BADGE_ICON_PAINT);
        canvas.drawLine(startX + iconSize * 0.35f, yTop + AndroidUtilities.dp(0.5f),
                startX + iconSize * 0.65f, yTop + AndroidUtilities.dp(0.5f), BADGE_ICON_PAINT);

        // Тело корзины
        TRASH_PATH.reset();
        TRASH_PATH.moveTo(startX + iconSize * 0.15f, yTop + AndroidUtilities.dp(2.5f));
        TRASH_PATH.lineTo(startX + iconSize * 0.25f, bottomY);
        TRASH_PATH.lineTo(startX + iconSize * 0.75f, bottomY);
        TRASH_PATH.lineTo(startX + iconSize * 0.85f, yTop + AndroidUtilities.dp(2.5f));
        canvas.drawPath(TRASH_PATH, BADGE_ICON_PAINT);

        // Подпись «удалено»
        canvas.drawText("удалено", startX + iconSize + AndroidUtilities.dp(3.5f), bottomY - AndroidUtilities.dp(0.5f), BADGE_TEXT_PAINT);
    }

    public static float getBadgeWidth() {
        ensurePaints();
        return AndroidUtilities.dp(10f + 3.5f) + BADGE_TEXT_PAINT.measureText("удалено");
    }
}
