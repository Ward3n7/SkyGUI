#!/usr/bin/env python3
"""
Builds SkyGUI's bundled Bazaar & Auction House local catalog databases from
official Hypixel SkyBlock API endpoints plus manual overrides in
scripts/catalog_overrides.json.

Usage:
    python3 scripts/update_catalog_db.py
    python3 scripts/update_catalog_db.py --auction-pages 15
"""

from __future__ import annotations

import argparse
import base64
import datetime
import gzip
import json
import pathlib
import re
import urllib.request
from typing import Any

ITEMS_URL = "https://api.hypixel.net/v2/resources/skyblock/items"
BAZAAR_URL = "https://api.hypixel.net/v2/skyblock/bazaar"
AUCTIONS_URL = "https://api.hypixel.net/v2/skyblock/auctions"

FORMATTING_RE = re.compile(r"§[0-9a-fk-or]", re.IGNORECASE)
PET_PREFIX_RE = re.compile(r"^(?:\[Lvl\s+\d+\]\s*|\[\d+[^\]]*\]\s*)+", re.IGNORECASE)
PET_SUFFIX_RE = re.compile(r"\s*[✦✪]+$")
SKIN_TEXTURE_RE = re.compile(rb"(?:ewog|eyJ)[A-Za-z0-9+/=]{80,}")
PET_TYPE_RE = re.compile(rb'"type"\s*:\s*"([A-Z0-9_]+)"')
CAMEL_SPLIT_RE = re.compile(r"([a-z])([A-Z])")
KEEP_ULTIMATE_PREFIX = {"ULTIMATE_WISE", "ULTIMATE_JERRY"}


def fetch_json(url: str) -> dict[str, Any]:
    req = urllib.request.Request(
        url,
        headers={
            "Accept-Encoding": "gzip",
            "User-Agent": "SkyGUI-Catalog-Builder/1.0",
        },
    )
    with urllib.request.urlopen(req, timeout=45) as resp:
        raw = resp.read()
        encoding = (resp.headers.get("Content-Encoding") or "").lower()
        if "gzip" in encoding:
            raw = gzip.decompress(raw)
        return json.loads(raw.decode("utf-8"))


def strip_formatting(text: str) -> str:
    return FORMATTING_RE.sub("", text or "").strip()


def title_case_id(raw_id: str) -> str:
    return " ".join(part.capitalize() for part in raw_id.lower().split("_") if part)


def format_bazaar_fallback_name(product_id: str) -> str:
    upper = (product_id or "").strip().upper()
    if not upper:
        return ""
    if upper.startswith("SHARD_"):
        return f"{title_case_id(upper[len('SHARD_'):])} Shard"
    if upper.startswith("ESSENCE_"):
        return f"{title_case_id(upper[len('ESSENCE_'):])} Essence"
    if upper.startswith("ENCHANTMENT_"):
        rest = upper[len("ENCHANTMENT_"):]
        if "_" in rest:
            prefix, tail = rest.rsplit("_", 1)
            if tail.isdigit():
                rest = prefix
        if rest.startswith("ULTIMATE_") and rest not in KEEP_ULTIMATE_PREFIX:
            rest = rest[len("ULTIMATE_"):]
        return title_case_id(rest)
    if upper.endswith("_GEM"):
        return f"{title_case_id(upper[:-len('_GEM')])} Gemstone"
    return title_case_id(upper)


def extract_skin_value(skin_obj: Any) -> str:
    if isinstance(skin_obj, str):
        return skin_obj.strip()
    if isinstance(skin_obj, dict):
        val = skin_obj.get("value")
        if isinstance(val, str):
            return val.strip()
    return ""


def normalize_item_display_name(item_id: str, raw_name: str) -> str:
    clean = strip_formatting(raw_name)
    if item_id.startswith("PET_SKIN_") and " " not in clean:
        clean = CAMEL_SPLIT_RE.sub(r"\1 \2", clean)
    return clean


def compact_item_entry(raw: dict[str, Any], name_override: str | None = None) -> dict[str, Any]:
    item_id = str(raw["id"])
    entry: dict[str, Any] = {
        "id": item_id,
        "name": name_override or normalize_item_display_name(item_id, str(raw.get("name", ""))),
        "material": str(raw.get("material", "PAPER")),
    }
    durability = int(raw.get("durability") or 0)
    if durability > 0:
        entry["durability"] = durability
    item_model = str(raw.get("item_model") or "").strip()
    if item_model:
        entry["itemModel"] = item_model
    skin = extract_skin_value(raw.get("skin"))
    if skin:
        entry["skin"] = skin
    if raw.get("glowing"):
        entry["glowing"] = True
    color = str(raw.get("color") or "").strip()
    if color:
        entry["color"] = color
    return entry


def resolve_bazaar_entry(
    product_id: str,
    items_by_id: dict[str, dict[str, Any]],
) -> dict[str, Any] | None:
    if product_id in items_by_id:
        return compact_item_entry(items_by_id[product_id])

    if product_id == "BAZAAR_COOKIE" and "BOOSTER_COOKIE" in items_by_id:
        entry = compact_item_entry(items_by_id["BOOSTER_COOKIE"])
        entry["id"] = "BAZAAR_COOKIE"
        return entry

    if product_id.startswith("ESSENCE_"):
        alias_id = f"{product_id[len('ESSENCE_'):]}_ESSENCE"
        if alias_id in items_by_id:
            return compact_item_entry(items_by_id[alias_id], name_override=format_bazaar_fallback_name(product_id))
        return {
            "id": product_id,
            "name": format_bazaar_fallback_name(product_id),
            "material": "AMETHYST_SHARD",
        }

    if product_id.startswith("SHARD_"):
        attr = items_by_id.get("ATTRIBUTE_SHARD")
        return {
            "id": product_id,
            "name": format_bazaar_fallback_name(product_id),
            "material": str(attr.get("material", "PRISMARINE_SHARD")) if attr else "PRISMARINE_SHARD",
        }

    if product_id.startswith("FACTION_RABBIT_"):
        return {
            "id": product_id,
            "name": format_bazaar_fallback_name(product_id),
            "material": "RABBIT_FOOT",
        }

    if product_id.startswith("ENCHANTMENT_"):
        name = format_bazaar_fallback_name(product_id)
        if not name:
            return None
        return {
            "id": product_id,
            "name": name,
            "material": "ENCHANTED_BOOK",
            "glowing": True,
        }

    if product_id.startswith("ENCHANTED_"):
        base_id = product_id[len("ENCHANTED_"):]
        if base_id in items_by_id:
            base = compact_item_entry(items_by_id[base_id], name_override=format_bazaar_fallback_name(product_id))
            base["id"] = product_id
            base["glowing"] = True
            return base

    fallback_name = format_bazaar_fallback_name(product_id)
    if not fallback_name:
        return None
    return {
        "id": product_id,
        "name": fallback_name,
        "material": "PAPER",
    }


def extract_live_auction_pets(max_pages: int) -> dict[str, dict[str, Any]]:
    """Extracts SkyBlock Pets and their Mojang skull textures from Hypixel's official auctions API."""
    if max_pages <= 0:
        return {}
    pets: dict[str, dict[str, Any]] = {}
    for page in range(max_pages):
        try:
            payload = fetch_json(f"{AUCTIONS_URL}?page={page}")
        except Exception as exc:
            print(f"Warning: failed reading auctions page {page}: {exc}")
            break
        total_pages = int(payload.get("totalPages") or 0)
        for auction in payload.get("auctions", []):
            raw_name = strip_formatting(str(auction.get("item_name") or ""))
            if "[Lvl " not in raw_name:
                continue
            clean_name = PET_SUFFIX_RE.sub("", PET_PREFIX_RE.sub("", raw_name)).strip()
            if not clean_name or clean_name.lower() in pets:
                continue
            try:
                nbt_raw = gzip.decompress(base64.b64decode(auction["item_bytes"]))
            except Exception:
                continue
            textures = SKIN_TEXTURE_RE.findall(nbt_raw)
            if not textures:
                continue
            pet_match = PET_TYPE_RE.search(nbt_raw)
            pet_type = pet_match.group(1).decode("ascii") if pet_match else re.sub(r"[^A-Z0-9]+", "_", clean_name.upper()).strip("_")
            pets[clean_name.lower()] = {
                "id": f"PET_{pet_type}",
                "name": clean_name,
                "material": "SKULL_ITEM",
                "durability": 3,
                "skin": textures[0].decode("ascii"),
            }
        if page + 1 >= total_pages:
            break
    return pets


def apply_overrides(
    entries_by_name: dict[str, dict[str, Any]],
    override_map: dict[str, Any],
    excluded_ids: set[str],
) -> list[dict[str, Any]]:
    for item_id, patch in override_map.items():
        if not isinstance(patch, dict):
            continue
        target_name = str(patch.get("name") or "").strip()
        existing_key = None
        for k, v in entries_by_name.items():
            if v.get("id") == item_id:
                existing_key = k
                break
        if existing_key is not None:
            merged = dict(entries_by_name[existing_key])
            merged.update(patch)
            if target_name and target_name.lower() != existing_key:
                del entries_by_name[existing_key]
                entries_by_name[target_name.lower()] = merged
            else:
                entries_by_name[existing_key] = merged
        elif target_name:
            record = {"id": item_id, "material": "PAPER"}
            record.update(patch)
            entries_by_name[target_name.lower()] = record

    result = [
        v for v in entries_by_name.values()
        if v.get("id") not in excluded_ids and str(v.get("name", "")).strip()
    ]
    result.sort(key=lambda e: e["name"].lower())
    return result


def build_databases(
    items_payload: dict[str, Any],
    bazaar_payload: dict[str, Any],
    overrides: dict[str, Any],
    version_tag: str,
    live_ah_pets: dict[str, dict[str, Any]] | None = None,
) -> tuple[dict[str, Any], dict[str, Any]]:
    items_list = items_payload.get("items", [])
    items_by_id: dict[str, dict[str, Any]] = {}
    for item in items_list:
        if isinstance(item, dict) and item.get("id") and item.get("name"):
            items_by_id[str(item["id"])] = item

    products = bazaar_payload.get("products", {})
    bazaar_ids = set(products.keys())

    bz_by_name: dict[str, dict[str, Any]] = {}
    for product_id in sorted(bazaar_ids):
        entry = resolve_bazaar_entry(product_id, items_by_id)
        if not entry or not entry.get("name"):
            continue
        key = entry["name"].lower()
        if key not in bz_by_name:
            bz_by_name[key] = entry

    ah_by_name: dict[str, dict[str, Any]] = {}
    for item_id, raw in items_by_id.items():
        if item_id in bazaar_ids:
            continue
        if raw.get("can_auction") is False or raw.get("soulbound"):
            continue
        entry = compact_item_entry(raw)
        if entry["name"]:
            ah_by_name.setdefault(entry["name"].lower(), entry)

    if live_ah_pets:
        for name_key, pet_entry in live_ah_pets.items():
            ah_by_name.setdefault(name_key, pet_entry)

    bz_entries = apply_overrides(
        bz_by_name,
        overrides.get("bazaar", {}),
        set(overrides.get("exclude_bazaar", [])),
    )
    ah_entries = apply_overrides(
        ah_by_name,
        overrides.get("auction", {}),
        set(overrides.get("exclude_auction", [])),
    )

    bz_db = {
        "dbVersion": f"{version_tag}-bz-{len(bz_entries)}",
        "source": "hypixel-official-v2",
        "count": len(bz_entries),
        "entries": bz_entries,
    }
    ah_db = {
        "dbVersion": f"{version_tag}-ah-{len(ah_entries)}",
        "source": "hypixel-official-v2",
        "count": len(ah_entries),
        "entries": ah_entries,
    }
    return bz_db, ah_db


def main() -> None:
    parser = argparse.ArgumentParser(description="Build SkyGUI local Bazaar & Auction House catalog JSON databases.")
    parser.add_argument("--out-dir", default="src/main/resources/assets/skygui/catalogs", help="Output resource directory")
    parser.add_argument("--overrides", default="scripts/catalog_overrides.json", help="Manual overrides JSON file")
    parser.add_argument("--auction-pages", type=int, default=12, help="Official AH pages to scan for Pet skull skins (0 to skip)")
    parser.add_argument("--items-file", default="", help="Optional local items JSON file instead of live Hypixel fetch")
    parser.add_argument("--bazaar-file", default="", help="Optional local bazaar JSON file instead of live Hypixel fetch")
    args = parser.parse_args()

    print("Loading Hypixel official SkyBlock items & Bazaar products...")
    items_payload = (
        json.loads(pathlib.Path(args.items_file).read_text("utf-8"))
        if args.items_file else fetch_json(ITEMS_URL)
    )
    bazaar_payload = (
        json.loads(pathlib.Path(args.bazaar_file).read_text("utf-8"))
        if args.bazaar_file else fetch_json(BAZAAR_URL)
    )
    live_ah_pets = extract_live_auction_pets(args.auction_pages) if not args.items_file else {}
    print(f"Extracted {len(live_ah_pets)} SkyBlock Pets from official Auction House pages")

    overrides_path = pathlib.Path(args.overrides)
    overrides = json.loads(overrides_path.read_text("utf-8")) if overrides_path.exists() else {}

    version_tag = datetime.datetime.now(datetime.timezone.utc).strftime("%Y.%m.%d")
    bz_db, ah_db = build_databases(items_payload, bazaar_payload, overrides, version_tag, live_ah_pets)

    out_dir = pathlib.Path(args.out_dir)
    out_dir.mkdir(parents=True, exist_ok=True)
    bz_path = out_dir / "bazaar_catalog.json"
    ah_path = out_dir / "auction_catalog.json"

    bz_path.write_text(json.dumps(bz_db, separators=(",", ":"), ensure_ascii=False), "utf-8")
    ah_path.write_text(json.dumps(ah_db, separators=(",", ":"), ensure_ascii=False), "utf-8")

    print(f"Wrote {bz_db['count']} Bazaar entries -> {bz_path} ({bz_path.stat().st_size // 1024} KB)")
    print(f"Wrote {ah_db['count']} Auction entries -> {ah_path} ({ah_path.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
