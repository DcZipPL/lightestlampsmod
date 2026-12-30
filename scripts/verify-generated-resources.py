"""Detect lost assets and recipe IDs when changing Minecraft datagen APIs."""
import json
import sys
from pathlib import Path

reference, generated = map(Path, sys.argv[1:])
for folder in ("assets/lightestlamp/blockstates", "assets/lightestlamp/models",
               "assets/lightestlamp/items"):
    def read(root):
        return {p.relative_to(root / folder): json.loads(p.read_text())
                for p in (root / folder).rglob("*.json")}
    old, new = read(reference), read(generated)
    if old.keys() != new.keys():
        raise SystemExit(f"{folder}: missing={old.keys() - new.keys()}, extra={new.keys() - old.keys()}")
    for path in old:
        if old[path] != new[path]:
            raise SystemExit(f"Model layout changed: {folder}/{path}")
    print(f"{folder}: {len(old)} matching definitions")

for folder in ("data/lightestlamp/recipe", "data/lightestlamp/advancement", "data/lightestlamp/loot_table",
               "data/minecraft/tags/block", "data/minecraft/recipe", "data/minecraft/advancement"):
    old = {p.relative_to(reference / folder) for p in (reference / folder).rglob("*.json")}
    new = {p.relative_to(generated / folder) for p in (generated / folder).rglob("*.json")}
    if old - new:
        raise SystemExit(f"{folder}: missing {old - new}")
    if folder in ("data/minecraft/recipe", "data/minecraft/advancement") and new - old:
        raise SystemExit(f"{folder}: unexpected vanilla-namespace entries {new - old}")
    if old != new:
        raise SystemExit(f"{folder}: missing={old-new}, extra={new-old}")
    for path in old:
        if json.loads((reference / folder / path).read_text()) != json.loads((generated / folder / path).read_text()):
            raise SystemExit(f"Generated data changed: {folder}/{path}")
    print(f"{folder}: {len(old)} definitions match")
