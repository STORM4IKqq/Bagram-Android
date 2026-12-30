"""
Автоматический патчер «Баграм» для Telegram-Android 13.5.0.
Делает бэкап каждого файла перед изменением в .bagram_backups/
и аккуратно подсказывает точные места, если в твоей ревизии строка отличается.
"""
import shutil
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parent
BACKUP_ROOT = ROOT / ".bagram_backups" / datetime.now().strftime("patch_%Y%m%d_%H%M%S")

SETTINGS_FILE = ROOT / "TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java"
MESSAGES_CTRL = ROOT / "TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java"
CHAT_CELL = ROOT / "TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java"
DIALOGS_FILE = ROOT / "TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java"


def backup(path: Path) -> None:
    rel = path.relative_to(ROOT)
    dst = BACKUP_ROOT / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(path, dst)


def check_files() -> None:
    print("=== Проверка файлов проекта ===")
    for p in (SETTINGS_FILE, MESSAGES_CTRL, CHAT_CELL, DIALOGS_FILE):
        status = "OK" if p.exists() else "НЕ НАЙДЕН"
        print(f"  [{status}] {p.relative_to(ROOT)}")

    bagram_dir = ROOT / "TMessagesProj/src/main/java/org/telegram/bagram"
    if bagram_dir.exists():
        files = sorted(f.name for f in bagram_dir.glob("*.java"))
        print(f"  [OK] org.telegram.bagram: {', '.join(files)}")
    else:
        print("  [НЕ НАЙДЕН] Папка org.telegram.bagram (сначала распакуй Bagram_Android_Pack.zip)")


def patch_settings_import() -> None:
    if not SETTINGS_FILE.exists():
        return
    text = SETTINGS_FILE.read_text(encoding="utf-8")
    imp = "import org.telegram.bagram.BagramSettingsActivity;\n"
    if imp in text:
        print("[SKIP] SettingsActivity.java: импорт уже добавлен.")
        return
    anchor = "import org.telegram.ui.ActionBar.BaseFragment;"
    if anchor in text:
        backup(SETTINGS_FILE)
        text = text.replace(anchor, anchor + "\n" + imp, 1)
        SETTINGS_FILE.write_text(text, encoding="utf-8")
        print("[OK] SettingsActivity.java: добавлен импорт BagramSettingsActivity.")
    else:
        print("[MANUAL] SettingsActivity.java: добавь импорт org.telegram.bagram.BagramSettingsActivity вручную.")


def patch_chat_cell_import() -> None:
    if not CHAT_CELL.exists():
        return
    text = CHAT_CELL.read_text(encoding="utf-8")
    imp = "import org.telegram.bagram.BagramMessageHelper;\n"
    if imp in text:
        print("[SKIP] ChatMessageCell.java: импорт уже добавлен.")
        return
    anchor = "import org.telegram.messenger.MessageObject;"
    if anchor in text:
        backup(CHAT_CELL)
        text = text.replace(anchor, anchor + "\n" + imp, 1)
        CHAT_CELL.write_text(text, encoding="utf-8")
        print("[OK] ChatMessageCell.java: добавлен импорт BagramMessageHelper.")
    else:
        print("[MANUAL] ChatMessageCell.java: добавь импорт org.telegram.bagram.BagramMessageHelper вручную.")


def patch_messages_controller_import() -> None:
    if not MESSAGES_CTRL.exists():
        return
    text = MESSAGES_CTRL.read_text(encoding="utf-8")
    imp = "import org.telegram.bagram.BagramConfig;\nimport org.telegram.bagram.BagramDeletedStore;\n"
    if "org.telegram.bagram.BagramDeletedStore" in text:
        print("[SKIP] MessagesController.java: импорты уже добавлены.")
        return
    anchor = "import org.telegram.messenger.MessagesStorage;"
    if anchor in text:
        backup(MESSAGES_CTRL)
        text = text.replace(anchor, anchor + "\n" + imp, 1)
        MESSAGES_CTRL.write_text(text, encoding="utf-8")
        print("[OK] MessagesController.java: добавлены импорты BagramConfig и BagramDeletedStore.")
    else:
        print("[MANUAL] MessagesController.java: добавь импорты BagramConfig и BagramDeletedStore вручную.")


def patch_dialogs_import() -> None:
    if not DIALOGS_FILE.exists():
        return
    text = DIALOGS_FILE.read_text(encoding="utf-8")
    imp = "import org.telegram.bagram.BagramHiddenFolder;\n"
    if imp in text:
        print("[SKIP] DialogsActivity.java: импорт уже добавлен.")
        return
    anchor = "import org.telegram.ui.ActionBar.BaseFragment;"
    if anchor in text:
        backup(DIALOGS_FILE)
        text = text.replace(anchor, anchor + "\n" + imp, 1)
        DIALOGS_FILE.write_text(text, encoding="utf-8")
        print("[OK] DialogsActivity.java: добавлен импорт BagramHiddenFolder.")
    else:
        print("[MANUAL] DialogsActivity.java: добавь импорт BagramHiddenFolder вручную.")


def main() -> None:
    check_files()
    print("\n=== Применение безопасных импортов ===")
    patch_settings_import()
    patch_chat_cell_import()
    patch_messages_controller_import()
    patch_dialogs_import()
    print("\nГотово! Осталось подключить 4 коротких вызова (см. README_BAGRAM.md).")


if __name__ == "__main__":
    main()
