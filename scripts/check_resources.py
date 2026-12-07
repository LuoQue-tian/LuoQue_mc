"""Check that all menu messages have matching Chinese/English translation placeholders."""
from pathlib import Path
import json
import re

root = Path(__file__).resolve().parents[1]
project = root / "twice-the-yield（事半功倍）"
languages = root / "shared/minecraft/src/main/resources/assets/xcraft/lang"
zh = json.loads((languages / "zh_cn.json").read_text(encoding="utf-8"))
en = json.loads((languages / "en_us.json").read_text(encoding="utf-8"))
ui_keys = {key for key in zh.keys() | en.keys() if key.startswith("xcraft.ui.")}
for key in sorted(ui_keys):
    assert key in zh and key in en, f"Missing menu translation: {key}"
    assert zh[key].count("%s") == en[key].count("%s"), f"Placeholder mismatch: {key}"
menus = list((root / "shared/minecraft/src/main/java/dev/polv/xcraft/client").glob("*.java")) + list((project / "src/main/java/dev/polv/xcraft/client").glob("*.java"))
for path in menus:
    menu = path.read_text(encoding="utf-8")
    for key in re.findall(r'(?:text|feedback)\("([a-z_]+)"', menu):
        assert "xcraft.ui." + key in ui_keys, f"Missing referenced message: {path.name}: {key}"
for key in ["tab.blocks", "tab.mobs", "tab.xp", "setting.mobs", "setting.hostile", "setting.passive", "setting.xp"]:
    assert "xcraft.ui." + key in ui_keys, f"Missing dynamic message: {key}"
print(f"PASS: {len(ui_keys)} bilingual menu messages; matching placeholders and references across {len(menus)} client files")
