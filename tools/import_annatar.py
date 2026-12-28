"""Import the Annatar 2 bitmap pack and spacing from its matching HTML keyboard."""
import base64
import json
import sys
from collections import defaultdict
from pathlib import Path
from zipfile import ZipFile

source = Path(sys.argv[1]).expanduser()
dest = Path(__file__).resolve().parents[1] / "src/main/resources/assets/better_quenya"
html = (source / "TengwarAnnatar.html").read_text(encoding="utf-8")
data, _ = json.JSONDecoder().raw_decode(html.split("const data=", 1)[1])

with ZipFile(source / "Tengwar-Annatar-Pixel.zip") as pack:
    config = pack.read("assets/minecraft/font/tengwar_annatar.json")
    providers = json.loads(config)["providers"]
    bitmaps = [p for p in providers if p["type"] == "bitmap"]
    textures = {}
    for provider, sheet in zip(bitmaps, data["sheets"], strict=True):
        path = "textures/" + provider["file"].removeprefix("minecraft:")
        textures[path] = pack.read("assets/minecraft/" + path)
        assert "".join(provider["chars"]) == sheet["chars"]
        assert textures[path] == base64.b64decode(sheet["source"].split(",", 1)[1])
    assert all(providers[1]["advances"][c] == n == ord(c) - 0xf810 for c, n in data["spacers"].items())

groups = defaultdict(list)
for key, (bearing, advance) in data["layout"].items():
    groups[bearing, advance, data["advances"][key]].append(key)
rows = [json.dumps(dict(bearing=b, advance=a, bitmap=w, glyphs="".join(keys)))
        for (b, a, w), keys in sorted(groups.items())]

for path, texture in textures.items():
    (dest / path).write_bytes(texture)
# The game-wide font also needs glyphs outside the Annatar keyboard.
for bitmap in bitmaps:
    bitmap["file"] = bitmap["file"].replace("minecraft:font/", "better_quenya:font/")
providers.append({"type": "reference", "id": "minecraft:default"})
(dest / "font/tengwar_annatar.json").write_text(json.dumps({"providers": providers}, indent=4) + "\n", encoding="utf-8")
(dest / "annatar_layout.json").write_text("[\n  " + ",\n  ".join(rows) + "\n]\n", encoding="utf-8")
