<!-- Modrinth summary: Fast, precise and fully customizable: where the pointer lands, how large your inventory is, its colours and its shape. With Herzium inside, your hotbar and your inventory answer on the next frame. -->
<p align="center"> <img src="https://cdn.modrinth.com/data/CjgeYNJu/23115d325489a95de24b79b2054a8125e3a14c1e.png" alt="KoHs Inventory Tweaks icon" width="200"> </p> <p align="center"> <a href="https://discord.gg/9t2VxEF7UU"><img src="https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord"></a> <a href="https://buymeacoffee.com/zymekohh"><img src="https://img.shields.io/badge/Buy_me_a-coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy me a coffee"></a> <a href="https://github.com/kerlycanelita/KoHs-Inventory-Tweaks"><img src="https://img.shields.io/badge/GitHub-Source-6f2cff?style=for-the-badge&logo=github" alt="GitHub"></a> <a href="https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/issues"><img src="https://img.shields.io/badge/Report-Issues-a855f7?style=for-the-badge&logo=githubissues" alt="Issues"></a> <a href="https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/blob/main/docs/wiki/WIKI.md"><img src="https://img.shields.io/badge/Read-Wiki-7c3aed?style=for-the-badge" alt="Wiki"></a> </p>

{{card:rules}}

Where the pointer lands, how large your inventory is, how it looks and where its slots are: you decide. KoHs Inventory Tweaks is client-side, and it never aims, clicks or moves an item for you.

From 2.0.0 **Herzium** comes inside: the part that stops your hotbar and your inventory from waiting. One jar, one window.

{{card:menu}}

Open the settings and you are looking at your own inventory: touch a part of it to change that part, or start typing to search. Every change is seen and saved as you make it, with undo and redo. Hold the eye and you see Minecraft's own.

{{card:looks}}

- Twelve shapes for the inventory, one you arrange slot by slot, and four styles for the hotbar. *Some servers may not allow the shapes: the page says so.*
- Your colours in every container, your own picture, GIF or video behind it, and its size at any interface scale. Tabs, tooltips and buttons can follow it.
- Items that stand out, and players seen through the dark of the menu. Walls still hide them.

{{card:pointer}}

The pointer starts in the middle, or where you choose for each container. A number, F or Q act on the slot that is under it when you press. Minecraft uses the one of the last frame, and after a fast movement that is another one.

Always on, with no switch: a quick drag goes over every slot, a double click takes only what it should, a held key swaps once, and a chest closed with ping leaves no ghost items.

{{card:speed}}

This is Herzium. What you press shows on the next frame instead of on the next tick. The same test on Minecraft 26.2, with and without the mod, with a hand that presses at any point of a tick:

| | Minecraft | With the mod |
|---|---:|---:|
| Hotbar key to the screen | 30 ms | **5 ms** |
| Inventory key to the screen | 35 ms | **9 ms** |
| The same in a fight, with keys and clicks around it | 30 ms | **7 ms** |
| Longest frame of the first opening of a game | 49 ms | **20 ms** |
| First hit after closing the inventory | 17 of 36 | **36 of 36** |
| A number key lands on the slot under the pointer | 7 of 50 | **50 of 50** |
| Slots filled by a quick drag at 20 FPS | 16 of 72 | **72 of 72** |

*One PC, a Ryzen 7 with a laptop's graphics, about 140 FPS. The more frames you have, the sooner you see it. In the other versions the hotbar takes 4 to 6 ms and the inventory 6 to 8. [Every figure](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/blob/main/docs/audits/AUDIT-2.0.0-speed-of-light.md).*

{{card:open}}

The inventory comes on the next frame, also with a hotbar key, a click, a raised shield or a dig in the same instant. What you do in it waits for its tick, so the server hears of it when it always would. The pictures of your items are made ahead: your first opening of the day no longer stops the game.

{{card:hotbar}}

Minecraft reads your hotbar keys twenty times a second and shows what they did after that. Here you see it on the next frame: the slot, the item in your hand and its name. The real slot still changes when Minecraft changes it, so nothing is sent sooner.

- An offhand swap is drawn at once instead of one ping later. If the server says no, it goes back.
- Items take your hand without the dip. Weapons keep Minecraft's animation unless you turn **Combat items too** on.
- The attack indicator moves on every frame.

{{card:order}}

Press two keys in the same instant and Minecraft keeps the highest slot, whichever you pressed last. Here the last one wins, and in a fast burst each click goes with the key pressed before it. Minecraft's own order is one click away, and so is the lowest slot.

{{card:hit}}

After any window closes, Minecraft ignores your attack button for a whole tick, and keeps ignoring it while you hold it. That is the hit you lose after moving a totem. Here it goes out on the next tick.

{{card:inside}}

**[Crystal Tweaks](https://modrinth.com/mod/kohs-crystal-tweaks)** comes in the jar too, from 1.21.11 to 26.3, with its own door in the window: end crystals that always wait for the server, with your colours, glow and sounds, and a practice world. If you also keep it apart, your copy runs.

{{card:tested}}

Every version goes through a lab made for this: hundreds of openings at any moment of a tick in the middle of a fight, and every container with 280 ms of ping. Some go further: thousands of random clicks all over the settings, deaths, portals, a computer with two processors, and real mods folders with up to 63 more mods. After each one, your inventory and the server's have to be the same, no key may stay pressed and nothing may be sent that Minecraft would not send.

Where Minecraft already does something by itself, that version does not have it. [What each version needs](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/blob/main/docs/VANILLA-FIXES.md).

{{card:versions}}

Minecraft **1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1**. Java 21 on 1.21.11 and Java 25 on 26.x. It needs [Fabric API](https://modrinth.com/mod/fabric-api) and Fabric Loader 0.19.3 (0.20 on 26.4). Open the settings with **Y** or from [Mod Menu](https://modrinth.com/mod/modmenu).

- If you had **Herzium**, take its jar out of your mods folder: it is in here now. With both there, only this one runs. Your settings stay.
- The builds for 1.21.10 stay downloadable, without more fixes.
- In English, Spanish and Russian.

{{card:thanks}}

Tell Zymekoh on [Discord](https://discord.gg/9t2VxEF7UU), with a clip and your list of mods, or [write it here](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/issues).

[Changelog](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/blob/main/CHANGELOG.md) · [KoHs Mod Suite](https://kerlycanelita.github.io/KoHs-Mod-Suite/) · Made by **Zymekoh** (a.k.a. Kohzemyora) · MIT
