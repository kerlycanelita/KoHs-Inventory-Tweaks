# KoHs Inventory Tweaks

[![GitHub](https://img.shields.io/badge/GitHub-KoHs--Inventory--Tweaks-6f2cff?style=for-the-badge&logo=github)](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks)
[![Modrinth](https://img.shields.io/badge/Modrinth-Download-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/kohs-inv-cursor)
[![Issues](https://img.shields.io/badge/Report-Issues-a855f7?style=for-the-badge&logo=githubissues)](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/issues)
[![Discord](https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/9t2VxEF7UU)

<p align="center">
  <img src="inventory/src/main/resources/assets/kohs_inventory_tweaks/icon.png" alt="KoHs Inventory Tweaks icon" width="220">
</p>

**Your inventory, your rules.**

Where the pointer lands, how large your inventory is, how it looks and where its slots are: you decide. It is a client-side
Fabric mod for Minecraft 1.21.11 to 26.4.1, and it never aims, clicks or moves an item for you.

From 2.0.0 **Herzium** comes inside. It used to be a mod of its own; now it is the part that stops your hotbar and your
inventory from waiting for the game tick.

<p align="center">
  <img src="docs/media/settings-colours.png" alt="The settings: your own inventory in the middle, its parts on the left and their options on the right" width="720">
</p>

## Your inventory

The settings are your own inventory. Touch a part of it to change that part, or start typing to search. Every change is seen
and saved as you make it, with undo and redo, and holding the eye shows you Minecraft's own.

| | |
| --- | --- |
| **Pointer** | Where it lands, in the inventory and in each container: chest, double chest, shulker box, ender chest and barrel. In the middle until you choose. |
| **Size** | From 65 % to 315 %, at any interface scale, with one size for every container or one for each. |
| **Shape** | Twelve shapes, and one you arrange slot by slot. Some servers may not allow them: the page says so. |
| **Colours** | The frame and the slots, in every container, over your resource pack or over Minecraft's. |
| **Background** | Your own picture, GIF or short video, and how dark the world gets behind it. |
| **Items** | The ones that stand out, each in its colours, in the hotbar too if you want. |
| **Players** | The ones you already see, tinted or with a glow while your inventory is open. Walls still hide them. |
| **Around it** | Creative tabs, recipe book, scrollbars, tooltips and buttons that follow it. |
| **Hotbar** | Four styles, movement as you walk and fall, and reactions to totems, hearts and hits. |

| Speed | Shape |
| --- | --- |
| <img src="docs/media/settings-speed.png" alt="Speed: a crafting table whose ingredients are the switches of Herzium" width="420"> | <img src="docs/media/settings-shape.png" alt="Shape: the inventory as a ring, and the other styles drawn small" width="420"> |
| **Hotbar** | **Pointer** |
| <img src="docs/media/settings-hotbar.png" alt="Hotbar: which key wins, over the world you are in" width="420"> | <img src="docs/media/settings-pointer.png" alt="Pointer: the cross on the inventory says where it lands" width="420"> |
| **Size** | **Players** |
| <img src="docs/media/settings-size.png" alt="Size: the inventory in a small copy of the window" width="420"> | <img src="docs/media/settings-players.png" alt="Players: how the ones you see stand out while the inventory is open" width="420"> |

A small cat, Zymekoh, lives on the free floor of the window. She eats Totems of Undying, only from the picture of your
inventory, and there is a switch for her.

## Herzium

The same test with and without the mod: a production client, a world of its own, and a hand that presses at any point of a
tick (Minecraft 26.2; the [audit](docs/audits/AUDIT-2.0.0-speed-of-light.md) has every version and how it was done).

| | Minecraft | With the mod |
| --- | ---: | ---: |
| Hotbar key to the screen | 30 ms | **5 ms** |
| The last key pressed is the one that wins | 54 of 90 | **90 of 90** |
| Inventory key to the screen | 35 ms | **9 ms** |
| The same in a fight, with keys and clicks around it | 30 ms | **7 ms** |
| Longest frame of the first opening of a game | 49 ms | **20 ms** |
| First hit after closing the inventory | 17 of 36 | **36 of 36** |
| A number key lands on the slot under the pointer | 7 of 50 | **50 of 50** |
| Slots filled by a quick drag at 20 FPS | 16 of 72 | **72 of 72** |
| Containers closed with ping that ended with ghost items | 5 of 24 | **0 of 30** |

In the other seven versions the hotbar takes 4 to 6 ms and the inventory 6 to 8 ms.

| Switch | What it does |
| --- | --- |
| Hotbar preview | The hotbar, the hand and the item's name show the key you pressed on the next frame instead of the next tick, up to 50 ms later. Drawing only: the real slot still changes in the tick. |
| Offhand swap preview | The swap is drawn at once instead of one ping later, and undone after half a second if the server does not confirm it. |
| No equip dip | Items take the hand at once. Combat items keep Minecraft's animation unless **Combat items too** is on. |
| First hit after a window | Minecraft ignores the attack button until a whole tick after a window closes. That hit goes out on the next tick. |
| Smooth attack indicator | It moves on every frame inside the tick, and never shows more charge than there is. |
| Super Fast Inventory | The inventory comes on the next frame. Whatever its tick still had to do, it does in its tick, in Minecraft's own order. |
| Shortcuts where the pointer is | A number, the offhand key or the drop key act on the slot under the pointer when you press, not on the one of the last frame. In 26.4 Minecraft does it by itself. |
| Steady inventory | With ping, your own clicks stay on screen until the server has answered them all. |
| Leave with movement keys | Off until you want it: a movement key closes the inventory and moves you with the same press. |

Always on, with no switch: a quick drag goes over every slot, a double click takes only what it should, a held swap key
swaps once, a container closed with ping leaves no ghost items, and the inventory and drop keys work from a mouse button.

In the settings, **Speed** is a crafting table whose ingredients are these switches. Point at one and the table acts it out
in slow motion, with Herzium and without it; press your hotbar keys and it times them on your computer.

### Which hotbar key wins

Minecraft reads your hotbar keys once a tick. When several arrive in the same one, it keeps the highest slot, whichever you
pressed last:

| Order | Which slot wins | 9 and then 1 |
| --- | --- | --- |
| Last key (default) | The one you pressed last | 1 |
| Vanilla | The highest | 9 |
| Lowest | The lowest | 1 |

This changes the **real slot**, so a server sees another one than Minecraft would have sent. Choose Vanilla to keep
Minecraft's order. With the last key, each click also goes with the item of its own key: a burst goes one key a tick, a click
that lands a moment before its key goes with that key, and a button you keep held waits with its click. A click can wait a
tick; none is sent sooner, and none is created.

Every tick keeps the shape of one of Minecraft's: at most one slot change, sent before that tick's clicks. How each rule was
found and measured is in Herzium's own audits:
[1.12.1](https://github.com/kerlycanelita/Herzium/blob/main/docs/audits/AUDIT-1.12.1-slips-and-core.md),
[1.12](https://github.com/kerlycanelita/Herzium/blob/main/docs/audits/AUDIT-1.12.0-feel-and-guards.md) and
[1.11](https://github.com/kerlycanelita/Herzium/blob/main/docs/audits/LAB-1.11-burst-options.md).

### It measures itself

The **response meter** shows how long your last hotbar key took to reach the screen and the tick. The **tick shape monitor**
counts, in the packets your client really sends and whichever mod causes them, what a server can tell from Minecraft: a
hotbar change after a click of the same tick, the same slot twice in a row and two placements in one tick. The log says once
what each part did, and when you leave a world, how many openings came ahead of their tick and why the others waited.

## Inside the jar

| | What it is | In |
| --- | --- | --- |
| Herzium | The add-on above. | Every version |
| [Crystal Tweaks](https://modrinth.com/mod/kohs-crystal-tweaks) 2.8.0 | End crystals that always wait for the server, with your colours, glow, flash and sounds, and a practice world. | 1.21.11 to 26.3 |

Both hang from KoHs Inventory Tweaks in Mod Menu. If you also keep Crystal Tweaks on its own, your copy runs.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.19.3 or newer (0.20 on 26.4), and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Put the jar of your exact Minecraft version in the `mods` folder.
3. If you had **Herzium**, take its jar out: it is in here now. With both in the folder only this one runs, and the settings
   of the two are kept.

| Minecraft | Jar | Java | Crystal Tweaks |
| --- | --- | ---: | --- |
| 26.4.1 | `kohs-inventory-tweaks-2.0.0+mc26.4.1.jar` | 25 | not yet |
| 26.4 | `kohs-inventory-tweaks-2.0.0+mc26.4.jar` | 25 | not yet |
| 26.3 | `kohs-inventory-tweaks-2.0.0+mc26.3.jar` | 25 | inside |
| 26.2 | `kohs-inventory-tweaks-2.0.0+mc26.2.jar` | 25 | inside |
| 26.1.2 | `kohs-inventory-tweaks-2.0.0+mc26.1.2.jar` | 25 | inside |
| 26.1.1 | `kohs-inventory-tweaks-2.0.0+mc26.1.1.jar` | 25 | inside |
| 26.1 | `kohs-inventory-tweaks-2.0.0+mc26.1.jar` | 25 | inside |
| 1.21.11 | `kohs-inventory-tweaks-2.0.0+mc1.21.11.jar` | 21 | inside |

Open the settings with **Y**, or from [Mod Menu](https://modrinth.com/mod/modmenu). A short notice is shown once, before the
title screen. The [wiki](docs/wiki/WIKI.md) explains every option, also [in Spanish](docs/wiki/WIKI_ES.md).

Minecraft 1.21.10 and older get no more fixes: their last builds stay on Modrinth and in the
[releases](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/releases), and their code in [`archive/`](archive/README.md).

## Languages

English, Spanish (every variant Minecraft offers) and Russian, with pre-reform Russian written from it.

## What it does not change

It does not speed up client or server ticks and does not touch how the game is drawn. It leaves VSync, the frame rate limit,
Raw Input, Smooth Camera and sensitivity as they are. It does not change reach, cooldowns or hitboxes, and it has no packets
of its own: every tick it sends is one Minecraft could have sent. A server's rules are still its own, so follow them; the
order of the hotbar and the shapes of the inventory are the two things some may not allow.

## Compatibility

Raw Input Buffer, Ixeris and KoHs Core keep what is theirs. KoHs Anchor's and Crystal Tweaks show Herzium's order on their
own screens and change it through it. If another mod changes the same part of the inventory, the settings say which one and
what is off because of it. With Exordium, its cached HUD rests, so the hotbar preview can be drawn on every frame.

## Building

```bash
export JAVA_HOME_25=/path/to/jdk-25     # and PYTHON, when it is not "python"
tools/build-versions.sh                 # every version, one at a time; JOBS=2 for two
tools/build-versions.sh 26.2 26.3       # some of them
tools/check-hooks.sh                    # every hook against each version of the game, without starting it
```

Each jar lands in `version/<minecraft>/build/libs/`. 26.4 and 26.4.1 use Gradle 9.8 and Loom 1.19. Crystal Tweaks is read
from its own repository beside this one, by its SHA-256 (`version/bundled.json`); `BUNDLE=false` leaves it out.

`./gradlew check` runs, without Minecraft, the order of the hotbar (8.4 million assertions) and the layout of the settings
at every window size from 320 by 240 up. The inventory is one tree written for 26.1; `inventory/port.py` writes the copy of
each other version from it, and stops if a line it has to change is no longer there.

| Location | Contents |
| --- | --- |
| `inventory/` | The inventory: its tree, the parts of each version (`overlay/`) and the port. |
| `src/` | Herzium: the hotbar, and what both share. |
| `version/` | The builds of each Minecraft version and the adapters they need. |
| `docs/` | The wiki, audits, release text and pictures. Start with the [index](docs/README.md). |
| `tools/` | Builds, checks and the cards of the Modrinth page. |
| `archive/` | The code for Minecraft 1.21.10 and older. |

The history of Herzium up to 1.12.1 is in [its own repository](https://github.com/kerlycanelita/Herzium).

## License

MIT. See [LICENSE](LICENSE). Made by **zymekoh**.

[Exordium](https://github.com/tr7zw/Exordium) was studied as a reference for how a HUD cache behaves, which is why that
overlap is handled.
