package org.telegram.bagram;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Экран «Настройки Баграм» в нативном стиле Telegram Android.
 */
public class BagramSettingsActivity extends BaseFragment {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_CHECK = 1;
    private static final int TYPE_SETTING = 2;
    private static final int TYPE_SHADOW = 3;

    private static final int ID_GHOST_MASTER = 1;
    private static final int ID_HIDE_READ = 2;
    private static final int ID_HIDE_READ_STORIES = 3;
    private static final int ID_HIDE_TYPING = 4;
    private static final int ID_HIDE_ONLINE = 5;

    private static final int ID_ANTI_DELETE = 10;
    private static final int ID_DELETED_ALPHA = 11;
    private static final int ID_DELETED_BADGE = 12;
    private static final int ID_EDIT_HISTORY = 13;
    private static final int ID_CLEAR_DELETED = 14;

    private static final int ID_HIDDEN_ENABLE = 20;
    private static final int ID_HIDDEN_PIN = 21;
    private static final int ID_HIDDEN_OPEN = 22;
    private static final int ID_HIDDEN_SEARCH = 23;

    private static final int ID_ACCENT = 30;
    private static final int ID_BUBBLE_RADIUS = 31;
    private static final int ID_AVATAR_CORNER = 32;
    private static final int ID_HIDE_STORIES = 33;
    private static final int ID_HIDE_PHONE = 34;
    private static final int ID_SYSTEM_FONT = 35;
    private static final int ID_DISABLE_DOUBLE_TAP = 36;

    private static final int ID_SHOW_ID = 40;
    private static final int ID_CONFIRM_CALL = 41;
    private static final int ID_CONFIRM_STICKER = 42;
    private static final int ID_DISABLE_CH_SWIPE = 43;
    private static final int ID_RESET = 99;

    private static final class Row {
        final int type;
        final int id;
        final String title;

        Row(int type, int id, String title) {
            this.type = type;
            this.id = id;
            this.title = title;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private RecyclerListView listView;
    private ListAdapter adapter;

    @Override
    public View createView(Context context) {
        BagramConfig.ensureLoaded();
        buildRows();

        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setTitle("Настройки Баграм");
        actionBar.setSubtitle(BagramConfig.VERSION_NAME + " • " + BagramConfig.BASE_TELEGRAM);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setVerticalScrollBarEnabled(false);
        adapter = new ListAdapter(context);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((view, position) -> onRowClick(context, rows.get(position)));

        root.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        fragmentView = root;
        return fragmentView;
    }

    private void buildRows() {
        rows.clear();
        rows.add(new Row(TYPE_HEADER, 0, "👻 Режим призрака и приватность"));
        rows.add(new Row(TYPE_CHECK, ID_GHOST_MASTER, "Режим призрака (всё сразу)"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_READ, "Не отправлять «прочитано»"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_READ_STORIES, "Смотреть истории анонимно"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_TYPING, "Скрыть «печатает / голос»"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_ONLINE, "Не показывать онлайн"));
        rows.add(new Row(TYPE_SHADOW, 0, null));

        rows.add(new Row(TYPE_HEADER, 0, "🗑 Антиудаление и история"));
        rows.add(new Row(TYPE_CHECK, ID_ANTI_DELETE, "Сохранять удалённые сообщения"));
        rows.add(new Row(TYPE_SETTING, ID_DELETED_ALPHA, "Прозрачность удалённых"));
        rows.add(new Row(TYPE_CHECK, ID_DELETED_BADGE, "Значок удалённого снизу"));
        rows.add(new Row(TYPE_CHECK, ID_EDIT_HISTORY, "Сохранять историю правок"));
        rows.add(new Row(TYPE_SETTING, ID_CLEAR_DELETED, "Очистить кэш удалённых"));
        rows.add(new Row(TYPE_SHADOW, 0, null));

        rows.add(new Row(TYPE_HEADER, 0, "🔒 Скрытая папка с чатами"));
        rows.add(new Row(TYPE_CHECK, ID_HIDDEN_ENABLE, "Включить скрытую папку"));
        rows.add(new Row(TYPE_SETTING, ID_HIDDEN_PIN, "PIN-код скрытой папки"));
        rows.add(new Row(TYPE_SETTING, ID_HIDDEN_OPEN, "Управление скрытыми чатами"));
        rows.add(new Row(TYPE_CHECK, ID_HIDDEN_SEARCH, "Прятать скрытые чаты из поиска"));
        rows.add(new Row(TYPE_SHADOW, 0, null));

        rows.add(new Row(TYPE_HEADER, 0, "🎨 Кастомизация"));
        rows.add(new Row(TYPE_SETTING, ID_ACCENT, "Акцентный цвет Баграм"));
        rows.add(new Row(TYPE_SETTING, ID_BUBBLE_RADIUS, "Скругление сообщений"));
        rows.add(new Row(TYPE_SETTING, ID_AVATAR_CORNER, "Форма аватарок"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_STORIES, "Скрыть полосу историй"));
        rows.add(new Row(TYPE_CHECK, ID_HIDE_PHONE, "Скрыть номер телефона в меню"));
        rows.add(new Row(TYPE_CHECK, ID_SYSTEM_FONT, "Системный шрифт"));
        rows.add(new Row(TYPE_CHECK, ID_DISABLE_DOUBLE_TAP, "Убрать реакцию по двойному тапу"));
        rows.add(new Row(TYPE_SHADOW, 0, null));

        rows.add(new Row(TYPE_HEADER, 0, "⚡ Удобство и защита"));
        rows.add(new Row(TYPE_CHECK, ID_SHOW_ID, "Показывать ID в профиле"));
        rows.add(new Row(TYPE_CHECK, ID_CONFIRM_CALL, "Подтверждать звонок"));
        rows.add(new Row(TYPE_CHECK, ID_CONFIRM_STICKER, "Подтверждать отправку стикера"));
        rows.add(new Row(TYPE_CHECK, ID_DISABLE_CH_SWIPE, "Отключить свайп к след. каналу"));
        rows.add(new Row(TYPE_SHADOW, 0, null));

        rows.add(new Row(TYPE_SETTING, ID_RESET, "Сбросить настройки Баграм"));
    }

    private void showHiddenChatsDialog(Context context) {
        Set<Long> hidden = BagramHiddenFolder.getHiddenDialogIds();
        if (hidden.isEmpty()) {
            Toast.makeText(context, "Скрытых чатов пока нет", Toast.LENGTH_SHORT).show();
            return;
        }
        Long[] ids = hidden.toArray(new Long[0]);
        String[] labels = new String[ids.length];
        for (int i = 0; i < ids.length; i++) {
            labels[i] = "Чат ID: " + ids[i] + " (нажми, чтобы вернуть)";
        }
        new AlertDialog.Builder(context)
                .setTitle("Скрытые чаты (" + ids.length + ")")
                .setItems(labels, (d, which) -> {
                    BagramHiddenFolder.removeHiddenDialog(ids[which]);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(context, "Чат возвращён в общий список", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Вернуть все", (d, w) -> {
                    BagramHiddenFolder.clearAll();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(context, "Все чаты возвращены", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void onRowClick(Context context, Row row) {
        switch (row.id) {
            case ID_GHOST_MASTER:
                BagramConfig.ghostMode = !BagramConfig.ghostMode;
                BagramConfig.saveBoolean("ghostMode", BagramConfig.ghostMode);
                Toast.makeText(context,
                        BagramConfig.ghostMode ? "Режим призрака включён" : "Режим призрака выключен",
                        Toast.LENGTH_SHORT).show();
                break;
            case ID_HIDE_READ:
                BagramConfig.hideReadMessages = !BagramConfig.hideReadMessages;
                BagramConfig.saveBoolean("hideReadMessages", BagramConfig.hideReadMessages);
                break;
            case ID_HIDE_READ_STORIES:
                BagramConfig.hideReadStories = !BagramConfig.hideReadStories;
                BagramConfig.saveBoolean("hideReadStories", BagramConfig.hideReadStories);
                break;
            case ID_HIDE_TYPING:
                BagramConfig.hideTyping = !BagramConfig.hideTyping;
                BagramConfig.saveBoolean("hideTyping", BagramConfig.hideTyping);
                break;
            case ID_HIDE_ONLINE:
                BagramConfig.hideOnline = !BagramConfig.hideOnline;
                BagramConfig.saveBoolean("hideOnline", BagramConfig.hideOnline);
                break;
            case ID_ANTI_DELETE:
                BagramConfig.antiDelete = !BagramConfig.antiDelete;
                BagramConfig.saveBoolean("antiDelete", BagramConfig.antiDelete);
                break;
            case ID_DELETED_ALPHA:
                String[] alphaLabels = {"Сильно (35%)", "Баланс (55%)", "Лёгкая (75%)"};
                float[] alphaVals = {0.35f, 0.55f, 0.75f};
                new AlertDialog.Builder(context)
                        .setTitle("Прозрачность удалённых")
                        .setItems(alphaLabels, (d, which) -> {
                            BagramConfig.deletedAlpha = alphaVals[which];
                            BagramConfig.saveFloat("deletedAlpha", BagramConfig.deletedAlpha);
                            adapter.notifyDataSetChanged();
                        }).show();
                return;
            case ID_DELETED_BADGE:
                BagramConfig.showDeletedBadge = !BagramConfig.showDeletedBadge;
                BagramConfig.saveBoolean("showDeletedBadge", BagramConfig.showDeletedBadge);
                break;
            case ID_EDIT_HISTORY:
                BagramConfig.saveEditHistory = !BagramConfig.saveEditHistory;
                BagramConfig.saveBoolean("saveEditHistory", BagramConfig.saveEditHistory);
                break;
            case ID_CLEAR_DELETED:
                BagramDeletedStore.clearAll();
                Toast.makeText(context, "Кэш удалённых очищен", Toast.LENGTH_SHORT).show();
                break;
            case ID_HIDDEN_ENABLE:
                BagramConfig.hiddenFolderEnabled = !BagramConfig.hiddenFolderEnabled;
                BagramConfig.saveBoolean("hiddenFolderEnabled", BagramConfig.hiddenFolderEnabled);
                if (BagramConfig.hiddenFolderEnabled && !BagramHiddenFolder.hasPin()) {
                    BagramHiddenFolder.promptSetPin(context, () -> adapter.notifyDataSetChanged());
                }
                break;
            case ID_HIDDEN_PIN:
                BagramHiddenFolder.promptSetPin(context, () -> adapter.notifyDataSetChanged());
                return;
            case ID_HIDDEN_OPEN:
                BagramHiddenFolder.promptUnlock(context, () -> showHiddenChatsDialog(context));
                return;
            case ID_HIDDEN_SEARCH:
                BagramConfig.hideHiddenFromSearch = !BagramConfig.hideHiddenFromSearch;
                BagramConfig.saveBoolean("hideHiddenFromSearch", BagramConfig.hideHiddenFromSearch);
                break;
            case ID_ACCENT:
                new AlertDialog.Builder(context)
                        .setTitle("Акцентный цвет Баграм")
                        .setItems(BagramConfig.ACCENT_NAMES, (d, which) -> {
                            BagramConfig.accentColorIndex = which;
                            BagramConfig.saveInt("accentColorIndex", which);
                            adapter.notifyDataSetChanged();
                        }).show();
                return;
            case ID_BUBBLE_RADIUS:
                String[] radLabels = {"Острые (6 dp)", "Классика (16 dp)", "Мягкие (22 dp)"};
                int[] radVals = {6, 16, 22};
                new AlertDialog.Builder(context)
                        .setTitle("Скругление сообщений")
                        .setItems(radLabels, (d, which) -> {
                            BagramConfig.bubbleRadiusDp = radVals[which];
                            BagramConfig.saveInt("bubbleRadiusDp", radVals[which]);
                            adapter.notifyDataSetChanged();
                        }).show();
                return;
            case ID_AVATAR_CORNER:
                String[] avLabels = {"Квадратные (4 dp)", "Скруглённые (10 dp)", "Круглые (24 dp)"};
                int[] avVals = {4, 10, 24};
                new AlertDialog.Builder(context)
                        .setTitle("Форма аватарок")
                        .setItems(avLabels, (d, which) -> {
                            BagramConfig.avatarCornerDp = avVals[which];
                            BagramConfig.saveInt("avatarCornerDp", avVals[which]);
                            adapter.notifyDataSetChanged();
                        }).show();
                return;
            case ID_HIDE_STORIES:
                BagramConfig.hideStories = !BagramConfig.hideStories;
                BagramConfig.saveBoolean("hideStories", BagramConfig.hideStories);
                break;
            case ID_HIDE_PHONE:
                BagramConfig.hidePhoneNumber = !BagramConfig.hidePhoneNumber;
                BagramConfig.saveBoolean("hidePhoneNumber", BagramConfig.hidePhoneNumber);
                break;
            case ID_SYSTEM_FONT:
                BagramConfig.useSystemFont = !BagramConfig.useSystemFont;
                BagramConfig.saveBoolean("useSystemFont", BagramConfig.useSystemFont);
                break;
            case ID_DISABLE_DOUBLE_TAP:
                BagramConfig.disableDoubleTapReaction = !BagramConfig.disableDoubleTapReaction;
                BagramConfig.saveBoolean("disableDoubleTapReaction", BagramConfig.disableDoubleTapReaction);
                break;
            case ID_SHOW_ID:
                BagramConfig.showUserIdInProfile = !BagramConfig.showUserIdInProfile;
                BagramConfig.saveBoolean("showUserIdInProfile", BagramConfig.showUserIdInProfile);
                break;
            case ID_CONFIRM_CALL:
                BagramConfig.confirmCall = !BagramConfig.confirmCall;
                BagramConfig.saveBoolean("confirmCall", BagramConfig.confirmCall);
                break;
            case ID_CONFIRM_STICKER:
                BagramConfig.confirmSendSticker = !BagramConfig.confirmSendSticker;
                BagramConfig.saveBoolean("confirmSendSticker", BagramConfig.confirmSendSticker);
                break;
            case ID_DISABLE_CH_SWIPE:
                BagramConfig.disableChannelNextSwipe = !BagramConfig.disableChannelNextSwipe;
                BagramConfig.saveBoolean("disableChannelNextSwipe", BagramConfig.disableChannelNextSwipe);
                break;
            case ID_RESET:
                new AlertDialog.Builder(context)
                        .setTitle("Сбросить настройки?")
                        .setMessage("Все настройки Баграм вернутся к значениям по умолчанию.")
                        .setPositiveButton("Сбросить", (d, w) -> {
                            BagramConfig.resetAll();
                            adapter.notifyDataSetChanged();
                            Toast.makeText(context, "Готово", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
                return;
            default:
                return;
        }
        adapter.notifyDataSetChanged();
    }

    private boolean isChecked(int id) {
        switch (id) {
            case ID_GHOST_MASTER: return BagramConfig.ghostMode;
            case ID_HIDE_READ: return BagramConfig.hideReadMessages;
            case ID_HIDE_READ_STORIES: return BagramConfig.hideReadStories;
            case ID_HIDE_TYPING: return BagramConfig.hideTyping;
            case ID_HIDE_ONLINE: return BagramConfig.hideOnline;
            case ID_ANTI_DELETE: return BagramConfig.antiDelete;
            case ID_DELETED_BADGE: return BagramConfig.showDeletedBadge;
            case ID_EDIT_HISTORY: return BagramConfig.saveEditHistory;
            case ID_HIDDEN_ENABLE: return BagramConfig.hiddenFolderEnabled;
            case ID_HIDDEN_SEARCH: return BagramConfig.hideHiddenFromSearch;
            case ID_HIDE_STORIES: return BagramConfig.hideStories;
            case ID_HIDE_PHONE: return BagramConfig.hidePhoneNumber;
            case ID_SYSTEM_FONT: return BagramConfig.useSystemFont;
            case ID_DISABLE_DOUBLE_TAP: return BagramConfig.disableDoubleTapReaction;
            case ID_SHOW_ID: return BagramConfig.showUserIdInProfile;
            case ID_CONFIRM_CALL: return BagramConfig.confirmCall;
            case ID_CONFIRM_STICKER: return BagramConfig.confirmSendSticker;
            case ID_DISABLE_CH_SWIPE: return BagramConfig.disableChannelNextSwipe;
            default: return false;
        }
    }

    private String getValue(int id) {
        switch (id) {
            case ID_DELETED_ALPHA:
                return Math.round(BagramConfig.deletedAlpha * 100f) + "%";
            case ID_CLEAR_DELETED:
                return BagramDeletedStore.getCount() + " шт.";
            case ID_HIDDEN_PIN:
                return BagramHiddenFolder.hasPin() ? "Установлен" : "Не задан";
            case ID_HIDDEN_OPEN:
                return BagramHiddenFolder.getHiddenDialogIds().size() + " чатов";
            case ID_ACCENT:
                int idx = Math.max(0, Math.min(BagramConfig.accentColorIndex, BagramConfig.ACCENT_NAMES.length - 1));
                return BagramConfig.ACCENT_NAMES[idx];
            case ID_BUBBLE_RADIUS:
                return BagramConfig.bubbleRadiusDp + " dp";
            case ID_AVATAR_CORNER:
                return BagramConfig.avatarCornerDp >= 20 ? "Круглые" : (BagramConfig.avatarCornerDp <= 6 ? "Квадрат" : "Скруглённые");
            default:
                return "";
        }
    }

    private final class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;

        ListAdapter(Context context) {
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).type;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int t = holder.getItemViewType();
            return t == TYPE_CHECK || t == TYPE_SETTING;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case TYPE_HEADER:
                    view = new HeaderCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_CHECK:
                    view = new TextCheckCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_SETTING:
                    view = new TextSettingsCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                default:
                    view = new ShadowSectionCell(context);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            Row row = rows.get(position);
            boolean divider = position + 1 < rows.size() && rows.get(position + 1).type != TYPE_SHADOW;
            if (holder.getItemViewType() == TYPE_HEADER) {
                ((HeaderCell) holder.itemView).setText(row.title);
            } else if (holder.getItemViewType() == TYPE_CHECK) {
                ((TextCheckCell) holder.itemView).setTextAndCheck(row.title, isChecked(row.id), divider);
            } else if (holder.getItemViewType() == TYPE_SETTING) {
                TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                cell.setTextAndValue(row.title, getValue(row.id), divider);
                if (row.id == ID_RESET) {
                    cell.setTextColor(Theme.getColor(Theme.key_text_RedRegular));
                } else {
                    cell.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                }
            }
        }
    }
}
