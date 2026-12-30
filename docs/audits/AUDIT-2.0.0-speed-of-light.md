# 2.0.0 audit: at the speed of light

KoHs Inventory Tweaks 2.0.0 has Herzium inside, and this audit is about what that brings: how long the hotbar and the
inventory wait, and whether what you see is what the server has. This page is how it was measured on every Minecraft the mod
is built for, what broke on the way and what was not tested.

## The lab

The released jar and Fabric API, nothing else, started the way a launcher starts them, in a game folder of its own with a
clean flat world. Inside it, a hand that is not a person's:

- keys, buttons and mouse movements at any point of a tick, on the same queue the system uses (GLFW up to 26.2, SDL from
  26.3), up to a thousand movements a second;
- an eye that notes, with nanoseconds, what each frame shows: the slot, the item in the hand, the window, the pointer;
- a connection with the ping and the jitter a test asks for, packets always in the order they were sent.

After every test the same four questions: are the client's inventory and the server's the same, is any key stuck, is the
pointer where it should be, and was anything sent that Minecraft would not send? A single slot that differs, one key
down or one opening off the centre is a failure.

A PC with a Ryzen 7 7445HS and a laptop's RTX 3050, Windows 11, a 1536x864 window without focus. "To the screen" is from
the press to the end of the frame that shows it; the first figure is the average and the second one the 95 % mark.

## The figures

Run on 2026-12-30 with the jars that were published, what is timed one game at a time. Minecraft alone, the weak computer and the
mod alone on Vulkan are from the night before. An empty cell is a test that has no figure.

### With the mod

| | 1.21.11 | 26.1 | 26.1.1 | 26.1.2 | 26.2 | 26.3 | 26.4 | 26.4.1 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Hotbar key to the screen, ms | 4 / 5 | 4 / 7 | 4 / 6 | 4 / 6 | 5 / 7 | 6 / 8 | 4 / 6 | 4 / 6 |
| Inventory key to the screen, ms | 8 / 13 | 7 / 25 | 6 / 10 | 6 / 8 | 9 / 13 | 7 / 11 | 7 / 10 | 8 / 10 |
| The same in a fight, ms | 7 / 9 | 5 / 7 | 5 / 7 | 5 / 8 | 7 / 11 | 6 / 9 | 6 / 9 | 6 / 8 |
| The same in a fight with ping, ms | 5 / 7 | 6 / 13 | 6 / 9 | 4 / 6 | 6 / 11 | 7 / 17 | 5 / 6 | 6 / 10 |
| Longest frame of the first opening, ms | 21 | 23 | 27 | 31 | 20 | 17 | 19 | 23 |
| The last key wins | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 |
| First hit after closing | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 |
| A number key on the slot under the pointer | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 |
| Slots filled by a quick drag | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 |
| Containers that ended different from the server | 0 of 30 | 0 of 30 | 0 of 30 | 0 of 30 | 0 of 30 | 0 of 30 | 0 of 30 | 0 of 30 |
| Openings lost or off the centre | 0 of 160 | 0 of 160 | 0 of 160 | 0 of 160 | 0 of 160 | 0 of 160 | 0 of 160 | 0 of 160 |
| Openings on the slot chosen for the pointer | 32 of 32 | 32 of 32 | 32 of 32 | 32 of 32 | 32 of 32 | 32 of 32 | 32 of 32 | 32 of 32 |

### Minecraft alone

| | 1.21.11 | 26.2 | 26.3 | 26.4 |
|---|---:|---:|---:|---:|
| Hotbar key to the screen, ms | 29 / 53 | 30 / 54 |  | 32 / 54 |
| Inventory key to the screen, ms | 25 / 53 | 35 / 53 | 31 / 56 | 32 / 57 |
| The same in a fight, ms | 28 / 48 | 30 / 50 | 30 / 54 | 29 / 48 |
| Longest frame of the first opening, ms | 35 | 49 | 37 | 66 |
| The last key wins | 56 of 90 | 54 of 90 |  | 53 of 90 |
| First hit after closing | 18 of 36 | 17 of 36 |  | 19 of 36 |
| A number key on the slot under the pointer | 14 of 50 | 7 of 50 |  | 50 of 50 |
| Slots filled by a quick drag | 16 of 72 | 16 of 72 |  | 16 of 72 |
| Containers that ended different from the server | 6 of 24 | 5 of 24 |  | 5 of 24 |
| Openings lost or off the centre | 0 of 90 | 0 of 90 | 1 of 90 | 0 of 90 |

### With the mod on a weak computer: two processors, 1 GB and about 20 frames a second

| | 26.2 | 26.4 |
|---|---:|---:|
| Hotbar key to the screen, ms | 51 / 64 | 52 / 66 |
| The same in a fight, ms | 45 / 61 | 47 / 65 |
| Longest frame of the first opening, ms | 44 | 48 |
| The last key wins | 90 of 90 | 90 of 90 |
| A number key on the slot under the pointer | 50 of 50 | 50 of 50 |
| Slots filled by a quick drag | 72 of 72 | 72 of 72 |
| Containers that ended different from the server | 0 of 24 | 0 of 24 |
| Openings lost or off the centre | 0 of 90 | 0 of 90 |

### With the mod on Vulkan

| | 26.3 |
|---|---:|
| Hotbar key to the screen, ms | 5 / 7 |
| The same in a fight with ping, ms | 5 / 7 |
| The last key wins | 90 of 90 |
| First hit after closing | 36 of 36 |
| A number key on the slot under the pointer | 50 of 50 |
| Slots filled by a quick drag | 72 of 72 |
| Containers that ended different from the server | 0 of 30 |
| Openings lost or off the centre | 0 of 30 |

### Minecraft alone on Vulkan

| | 26.3 |
|---|---:|
| Hotbar key to the screen, ms | 27 / 49 |
| Inventory key to the screen, ms | 29 / 54 |
| The same in a fight, ms | 29 / 52 |
| Longest frame of the first opening, ms | 41 |
| The last key wins | 54 of 90 |
| First hit after closing | 17 of 36 |
| A number key on the slot under the pointer | 13 of 50 |
| Openings lost or off the centre | 0 of 90 |

### With the mod beside a player's own mods

| | 1.21.11, 34 mods | 26.1.2, 42 mods | 26.2, 63 mods | 26.3, 32 mods, Vulkan |
|---|---:|---:|---:|---:|
| Hotbar key to the screen, ms | 6 / 8 | 6 / 8 | 2 / 4 | 5 / 7 |
| Inventory key to the screen, ms | 9 / 11 | 10 / 14 | 9 / 16 | 10 / 15 |
| The same in a fight, ms | 7 / 9 | 8 / 11 | 7 / 9 | 8 / 11 |
| Longest frame of the first opening, ms | 25 | 27 | 32 | 27 |
| The last key wins | 90 of 90 | 90 of 90 | 90 of 90 | 90 of 90 |
| First hit after closing | 36 of 36 | 36 of 36 | 36 of 36 | 36 of 36 |
| A number key on the slot under the pointer | 50 of 50 | 50 of 50 | 50 of 50 | 50 of 50 |
| Slots filled by a quick drag | 72 of 72 | 72 of 72 | 72 of 72 | 72 of 72 |
| Containers that ended different from the server | 0 of 6 | 0 of 5 | 0 of 6 | 0 of 6 |
| Openings lost or off the centre | 0 of 90 | 0 of 90 | 0 of 90 | 0 of 90 |
| Openings on the slot chosen for the pointer | 32 of 32 | steps aside | steps aside | 32 of 32 |

On the weak computer a frame takes 51 ms, so the hotbar and the inventory are there on the next one. "The slot chosen for the
pointer" is a choice of the mod's, so Minecraft has no figure, and in 26.4 Minecraft's number keys already follow the pointer.

**Beside a player's own mods.** Four real folders, copied: 1.21.11 with 34 mods, 26.1.2 with 42, 26.2 with 63 and 26.3 with 32,
the last one on Vulkan. Among them Sodium, ImmediatelyFast, OneConfig, Simple Voice Chat, and other crystal and input mods.
The place chosen for the pointer steps aside on purpose in two of them: Raw Input Buffer (26.1.2) and Ixeris (26.2) have the
mouse there, the pointer stays in the middle and the issues list says for whom.

Besides the tables, on 1.21.11, 26.2, 26.3 and 26.4: over a thousand random clicks, keys and drags all over the settings on each
one, deaths, portals, a resource reload and four interface sizes with the inventory open, and 260 openings at twenty a second,
with nothing wrong. In all the runs with the mod, no hotbar change left after a click of the same tick, which is the order
servers look for.

## What was found on the way, and fixed

- **With OneConfig, the inventory never opened ahead of its tick.** Everything had been measured with the mod alone, and
  there it was right. With a player's own folder of 32 mods, every one of 90 openings waited: OneConfig lists its key
  combinations among Minecraft's controls, only to have them seen there, one of them ends in the inventory key, and the mod
  took it for another action pressed in the same instant. It took 33 ms instead of 10, and nothing said why. Now a key holds
  the opening back only when Minecraft has a press of it waiting, the log counts at the end of each world the openings that
  waited and their reasons, and the lab plays with real folders too.
- **The first hit after a window was lost.** Minecraft ignores the attack button until a whole tick finds it up. The mod
  now holds that hit for the next tick, which is the first one that can take it.
- **The inventory waited its tick in a fight.** With a hotbar key, a click, a raised shield or a dig in the same tick,
  opening ahead of it was refused, so exactly when it mattered it was no faster. The window now opens and the tick's own
  keys run in their tick, in Minecraft's order.
- **The first opening of a game stopped it.** The pictures of the items are made one a frame after joining, and the
  window is drawn once out of sight.
- **Ghost items after closing with ping.** Minecraft drops the server's answers to the last clicks when their container
  is already closed. What they say about your own slots is now put where it belongs.
- **Quick drags jumped over slots** at few frames a second. The path between two frames is walked.
- **Keys let go delayed the inventory.** Releasing the keys of the fight counted as something done in the inventory.
- **1, 2, 3, 4 and D made the opening wait**, because they are also Minecraft's debug keys when F3 is held.
- **The shield and three other items were a red "no" sign** in the settings opened from the title screen: they have no
  flat picture in the game. They are now drawn from their own textures.
- **Another mod in charge of the mouse was invisible on 26.x.** Installed games from 26.1 on call their names "official",
  and the check only knew the names of development. On 26.3 and 26.4 it did not know SDL's calls for the pointer either. It
  sees them now, and what it does with them is milder: such a mod used to switch the whole inventory half off, with a
  notice over the title screen; now only the landing point you choose steps aside. The check was run over the 326 mods of
  twelve real installations: it names Ixeris and Raw Input Buffer, which it always knew, and no other.

Three failures were the lab's own and not the mod's: its own mod was taken for one that competes for the mouse, so this one
stepped aside in part, and on 1.21.11 altogether; an input lock swallowed keys; and its connection could hand over two
packets of the same instant in the wrong order, which TCP never does and which left items where the server did not have
them. The three were fixed and everything was run again from the start.

## Out of the game

- The settings window laid out at 1,356,420 sizes: 39,336,180 checks, nothing outside, nothing over anything else.
- The hotbar order against a model of Minecraft's: 8,432,530 checks over 43,923 exhaustive and 15,000 random bursts.
- Every hook of the two parts resolved against the game's own classes in the eight versions.
- Every text resolved in the ten language files, and the whole window walked through at three interface sizes, in English
  and in Spanish, looking for words that do not fit.

## The lab closed 26.3 and 26.4 by itself

In the nights of the lab, Minecraft 26.3 often ended with 0xC0000005 as it entered a world, with nothing in its log, and 26.4 did
it a few times. The game did so without the mod too: on 26.3, 21 of 36 starts with it and 11 of 16 without it; on 26.4, 5 of 38 and
1 of 21. A run that closed was played again, or its cell is empty: no figure above comes from one.

It was the lab. From 26.3 Minecraft compiles its shaders in worker threads, and its launcher gives Java
`-XX:StackShadowPages=32` for that. The lab opened the game without it, and a start that was watched ended inside that compiler
(`shaderc.dll`). With the argument, 18 starts of 26.3 in a row got in, half of them without the mod. Minecraft's launcher and the Modrinth App
pass it, so this does not happen when you play.

## Not tested

- AMD and Intel graphics, Linux and macOS: every figure is from one NVIDIA laptop on Windows. The mod asks nothing of the
  graphics driver.
- 26.4 and 26.4.1 come without Crystal Tweaks, which is not ported yet.
- The check for SDL's calls on 26.3 and 26.4 was tried out of the game: on the folders above and on three made-up mods, two
  that move the pointer and one that only watches.
- Anticheats. In the lab every tick was one Minecraft could have sent. A real server's rules are its own: the hotbar order
  changes which slot a burst ends on, and the page of shapes says that some servers may not allow them.
- Shader packs, and modpacks as a whole. Each half steps aside for the mods it knows and says so in its issues list.
