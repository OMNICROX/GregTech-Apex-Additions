#!/usr/bin/env python3
"""Build GTAA's built-in compat resource packs from the repo's models.

GTAA's own assets work without other mods. These packs restore the richer look when a mod is
installed; client/CompatPacks.java enables them automatically (required, top of the list).

  gtaa_athena  connected glass via Athena's model loader. Source: tools/compat/athena_models/*.json

Run after editing athena_models/ or the glass block models, from the repo root:
    python3 tools/compat/build_compat_packs.py
"""
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
HERE = os.path.join(ROOT, "tools", "compat")
PACKS = os.path.join(ROOT, "src", "main", "resources", "resourcepacks")
GEN = os.path.join(ROOT, "src", "generated", "resources", "assets", "gtapexadditions", "models", "block", "machine")
MAIN_BLOCK_MODELS = os.path.join(ROOT, "src", "main", "resources", "assets", "gtapexadditions", "models", "block")
MAIN_ITEM_MODELS = os.path.join(ROOT, "src", "main", "resources", "assets", "gtapexadditions", "models", "item")
PACK_FORMAT = 15  # Minecraft 1.20.1


def fresh_pack(name, description):
    root = os.path.join(PACKS, name)
    shutil.rmtree(root, ignore_errors=True)
    os.makedirs(root)
    with open(os.path.join(root, "pack.mcmeta"), "w", newline="\n") as f:
        json.dump({"pack": {"pack_format": PACK_FORMAT, "description": description}}, f, indent=2)
        f.write("\n")
    return root


def athena():
    src = os.path.join(HERE, "athena_models")
    out = os.path.join(fresh_pack("gtaa_athena", "GTAA connected glass (Athena)"),
                       "assets", "gtapexadditions", "models", "block")
    os.makedirs(out)
    names = sorted(n for n in os.listdir(src) if n.endswith(".json"))
    for n in names:
        shutil.copyfile(os.path.join(src, n), os.path.join(out, n))
        # the plain block model in the mod itself must not use Athena's loader
        plain = os.path.join(MAIN_BLOCK_MODELS, n)
        with open(plain) as f:
            if "athena" in f.read():
                raise SystemExit(f"{plain} still uses Athena; it should match models/item/{n}")
    return len(names)


if __name__ == "__main__":
    print("gtaa_athena:", athena(), "glass models")
