#!/usr/bin/env python3
"""Checks that every translation key the client asks for exists in every language.

A key that reaches the screen without an entry renders as its own identifier, so
this is the cheapest way to catch a configuration tab that was extended without
its strings. Reports, per language file:

  missing  - referenced by the code, absent from the file
  unused   - present in the file, never referenced by the code
  gaps     - present in the reference language, absent from a translation

The inventory and Herzium are read together, because a window of one asks for texts of the other. A language that only one
half has (Russian) falls back to English for the rest, and is only checked against its own half.

Usage:
    python inventory/tools/verify-translations.py [--source-root <this repository>] [--show-unused]
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

# Component.translatable("..."), addStatus(..., "..."), addIssue(..., "...") and
# every other place a bare key literal is handed to the game.
KEY_LITERAL = re.compile(r"\"((?:screen|notification|key|category|herzium)\.[a-z0-9_.]+)\"(\s*\+)?")
REFERENCE_LANGUAGE = "en_us.json"
SOURCES = ("src", "inventory/src", "inventory/overlay", "version/official26/src")
HALVES = {
    "herzium": "src/main/resources/assets/herzium/lang",
    "inventory": "inventory/src/main/resources/assets/kohs_inventory_tweaks/lang",
}
# private static final String KEY = "screen.kohs_inventory_tweaks."; and BENCH = KEY + "bench.";
CONSTANT = re.compile(r'static final String (\w+) = ((?:\w+ \+ )?)"([^"]*)";')


def spell_out(text: str) -> str:
    """KEY + "bench.search" becomes the key it is; the constants themselves are left out."""
    constants: dict[str, str] = {}
    for name, base, literal in CONSTANT.findall(text):
        constants[name] = constants.get(base[:-3], "") + literal if base else literal
    text = CONSTANT.sub("", text)
    for name, value in constants.items():
        if value.startswith("screen."):
            # KEY + (this ? "one" : "other") is one key or the other.
            text = re.sub(rf'\b{name} \+ \((?:[^()"]|\([^()]*\))*\? "([^"]*)" : (?:[^()"]*\? "([^"]*)" : )?"([^"]*)"\)',
                          lambda m: " ".join(f'"{value}{each}"' for each in m.groups() if each is not None), text)
            text = re.sub(rf'\b{name} \+ "', lambda _: f'"{value}', text)
            text = re.sub(rf'\b{name} \+ (?=[a-zA-Z(])', lambda _: f'"{value}" + ', text)
    return text


def referenced_keys(source_root: Path) -> tuple[dict[str, list[str]], dict[str, list[str]]]:
    """Returns (exact keys, dynamic prefixes) with the files that reference them.

    A literal immediately followed by `+` is concatenated with an enum suffix at
    runtime, so it is a prefix rather than a key. Those are checked by requiring
    the language file to hold at least one key under the prefix; a missing suffix
    still shows up as a gap against the reference language.
    """
    keys: dict[str, list[str]] = {}
    prefixes: dict[str, list[str]] = {}
    for path in sorted(java for folder in SOURCES for java in (source_root / folder).rglob("*.java")):
        text = spell_out(path.read_text(encoding="utf-8", errors="replace"))
        for key, concatenated in KEY_LITERAL.findall(text):
            if key.endswith(".json") or f'getBoolean("{key}")' in text:
                continue  # a file, or a switch of the tests
            target = prefixes if concatenated else keys
            target.setdefault(key, []).append(path.name)
    return keys, prefixes


def tables_of(source_root: Path) -> dict[str, dict[str, dict[str, str]]]:
    """Every language as {language: {half: {key: text}}}."""
    found: dict[str, dict[str, dict[str, str]]] = {}
    for half, folder in HALVES.items():
        for path in sorted((source_root / folder).glob("*.json")):
            found.setdefault(path.name, {})[half] = json.loads(path.read_text(encoding="utf-8"))
    return found


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source-root", default=Path(__file__).resolve().parents[2], type=Path)
    parser.add_argument("--show-unused", action="store_true")
    arguments = parser.parse_args()

    source_root = arguments.source_root.resolve()
    halves = tables_of(source_root)
    if not halves:
        print(f"no language files under {source_root}", file=sys.stderr)
        return 2

    referenced, prefixes = referenced_keys(source_root)
    print(f"source : {source_root}")
    print(f"keys   : {len(referenced)} referenced, {len(prefixes)} built at runtime")
    print()

    english = halves.get(REFERENCE_LANGUAGE, {})
    failures = 0

    for name, own in halves.items():
        table = {key: text for half in own.values() for key, text in half.items()}
        reference = {key: text for half in own for key, text in english.get(half, {}).items()}
        # What the other half says in English is no hole in a language that half does not have.
        elsewhere = {key for half, texts in english.items() if half not in own for key in texts}
        missing = sorted(key for key in referenced if key not in table and key not in elsewhere)
        missing += sorted(
            prefix for prefix in prefixes
            if not any(key.startswith(prefix) for key in table) and not any(key.startswith(prefix) for key in elsewhere)
        )
        gaps = sorted(key for key in reference if key not in table)
        # "screen.kohs_inventory_tweaks." alone says nothing of which texts are used.
        families = [p for p in prefixes if p.count(".") > 2]
        unused = sorted(
            key for key in table
            if key not in referenced and not any(key.startswith(p) for p in families)
            # A row of the settings looks for its own explanation: the key of the option with ".description".
            and key.removesuffix(".description") not in referenced
        )

        status = "ok" if not missing and not gaps else "FAIL"
        print(f"{status:<5} {name}: {len(table)} entries ({', '.join(own)})")
        if missing:
            failures += 1
            for key in missing:
                sources = referenced.get(key) or prefixes.get(key) or []
                print(f"        missing  {key}   ({', '.join(sorted(set(sources)))})")
        if gaps and name != REFERENCE_LANGUAGE:
            failures += 1
            for key in gaps:
                print(f"        gap      {key}")
        if unused and arguments.show_unused:
            for key in unused:
                print(f"        unused   {key}")

    print()
    if failures:
        print("translation tables are incomplete")
        return 1
    print("every referenced key resolves in every language")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
