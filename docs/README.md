# KoHs Inventory Tweaks documentation

[Back to overview](../README.md)

## Guides

- [English wiki](wiki/WIKI.md)
- [Wiki en español](wiki/WIKI_ES.md)
- [What Minecraft already does, version by version](VANILLA-FIXES.md)
- [2.0.0 audit: how the wait was measured, what broke and what was not tested](audits/AUDIT-2.0.0-speed-of-light.md)
- [Release notes](releases/)
- [Modrinth description](releases/MODRINTH.md)
- [Player reports and verified engine behavior](reports/README.md)
- [Performance constraints](PERFORMANCE.md)
- [Porting behavior specification](PORTING_BEHAVIOR_SPEC.md), written for the layout of 1.x
- [Earlier audits](audits/)
- [Archived targets (Minecraft 1.21.10 and earlier)](../archive/README.md)
- [Herzium up to 1.12.1](https://github.com/kerlycanelita/Herzium), with its own audits

## Layout

| Setting | Value |
| --- | --- |
| Mod version | `2.0.0`, with `+mc<version>` in each jar |
| Minecraft | 1.21.11 to 26.4.1, one jar for each |
| Loader | Fabric 0.19.3; 0.20.1 for 26.4 |
| JDK | 25; Gradle fetches Java 21 for 1.21.11 |

1.21.11 is the last obfuscated version and compiles with Mojang's names through Loom; from 26.1 the game comes with them.
Up to 1.4.0 each version had its own copy of the tree under `versions/`; the tag `v1.4.0` keeps that layout.

`build/`, `.gradle/`, `run/`, `version/<minecraft>/` and `inventory/ported/` are written by the builds and stay out of Git.
Audits describe the version and the checks of their day; they do not say that every later change was tested in a running
game.
