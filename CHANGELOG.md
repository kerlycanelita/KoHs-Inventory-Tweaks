# Changelog

## 2.0.1 — Minecraft 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

**Crystal Tweaks is no longer in the jar.** 2.0.0 had it inside up to 26.3. It is a mod of its own and it is optional: if you
want it, install it too, [from its page](https://modrinth.com/mod/kohs-crystal-tweaks). Its settings then open from this window as
well, under **Crystals**. If you used the one that came inside, install it apart and your settings are kept.

The rest of the mod is the one of 2.0.0. The jars up to 26.3 go from 4.65 to 3.16 MB.

## 2.0.0 — Minecraft 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

**Herzium is inside, and the settings are your own inventory.** Herzium was the KoHs mod for the hotbar. It is an add-on
of this one now: one jar, one window, and every setting of the two is kept. The figures are from the stress lab (Minecraft
26.2, the same test with and without the mod); the [audit](docs/audits/AUDIT-2.0.0-speed-of-light.md) has every version.

If you had Herzium, take its jar out of the `mods` folder. With both there, only this one runs.

### New: the settings

- **Your inventory is the menu.** Touch a part of it and its options come out beside it: the slots open the colours, your
  player the players, the hotbar the hotbar, the crafting grid the speed, a corner the size and the world around it the
  background. Point at an option and its place lights up on the inventory.
- **Set by hand.** Drag the cross to where the pointer should land, pull the corner of the inventory to the size you want,
  touch an item to make it stand out.
- **Nothing to save.** Every change is seen and written at once. Undo and redo (`Ctrl+Z`, `Ctrl+Y`) take it back, a rune
  marks what is not as it came and returns it, and holding the eye shows Minecraft's own.
- **Type to find an option**, by its name or by what it does. The whole window works from the keyboard, and the narrator
  reads it.
- **Speed is a crafting table** whose ingredients are the switches. Point at one and the table acts it out in slow motion,
  with Herzium and without it. Press your hotbar keys there and it times them.
- It opens from the title screen too; what needs a world to be shown waits for one.

### New: Herzium, the hotbar

- **Your key on the next frame.** The slot, the hand and the item's name no longer wait for the game tick:
  5 ms from the key to the screen, against 30.
- **The last key wins** when several arrive in one tick, instead of the highest slot, and each click goes with its own key.
  Minecraft's order is one click away.
- **An offhand swap is drawn at once**, items take the hand without the dip, and the attack indicator moves on every frame.

### New: the inventory

- **It opens at once in a fight too.** With a hotbar key, a click, a raised shield or a dig in the same tick, it used to
  wait for that tick. Now the window comes on the next frame and the tick then does, in Minecraft's own order, what it had
  to do: 7 ms from the key to the screen under fire, against 30.
- **The first hit after a window counts.** Minecraft ignores the attack button from the moment a window closes until a whole
  tick finds it up, and keeps ignoring it while you hold it. That hit now goes out on the next tick: 36 of 36 reached
  the server, against 17 of 36.
- **Ready before the first opening.** The pictures of your items are made one a frame after you join, and the window is drawn
  once out of sight. The longest frame of the first opening went from 49 ms to 20.
- **A quick drag goes over every slot.** At 20 frames a second, a stack dragged over nine slots in a tenth of a second filled
  16 of 72; now 72 of 72.
- **No ghost items after closing with ping.** Minecraft throws away the server's answers to your last clicks when the
  container closes first. They now go where they belong: 0 of 30 containers ended wrong, against
  5 of 24.

### New: versions

- **Minecraft 26.4 and 26.4.1.**
- **Crystal Tweaks 2.8.0 comes in the jar** up to 26.3, with a door of its own in the window. If you also keep it apart,
  your copy runs.
- **Nothing Minecraft already does.** Center Mouse Fix has no switch from 26.3 on, and shortcuts where the pointer is have
  none in 26.4: those versions do it by themselves. [What each one needs](docs/VANILLA-FIXES.md).
- Both halves speak English, Spanish and Russian, with pre-reform Russian.

### Fixed

- **With OneConfig installed, the inventory never opened ahead of its tick.** OneConfig lists its own key combinations among
  Minecraft's controls, only to have them seen there; one of them ends in the inventory key, and the mod took it for another
  action to wait for. With a real folder of 32 mods, the inventory went from 33 ms to 10. A key only holds the opening back
  now when Minecraft has a press of it waiting.
- **Keys you let go of delay nothing.** In an inventory that had just opened, releasing the keys of the fight held back the
  next thing you did in it, the key that closes it included, for up to a tenth of a second.
- **Plain keys are not debug keys.** 1, 2, 3, 4 and D are also Minecraft's debug keys when F3 is held; pressed on their own in
  the same frame as the inventory key, they made it wait.
- **Another mod in charge of the mouse is seen on 26.x too**, and no longer switches everything off: only the landing point
  you choose steps aside, and the issues list says for whom.
- **Herzium's tick shape monitor** no longer warns when a hotbar key and a hit on a block land in the same tick, which is
  Minecraft's own order, and from 26.1 it sees hits on players and crystals again.

### Changed

- The log says once what each part did, and when you leave a world, how many openings came ahead of their tick and why the
  others waited.

Removed: the old menu, its pages and the warnings that only described an option.

## 1.4.0 — Minecraft 26.3, 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

New languages: **Russian**, and pre-reform Russian written from it.

Minecraft 26.3 is supported. It moved from GLFW to SDL, so on 26.3 the background and
configuration pickers open the system file dialog through SDL.

Customization page, new **Tabs, tooltips and buttons**:

- The creative tabs no longer stay Vanilla grey beside a customized inventory.
  **Match all** gives them the inventory's colour and background image, **Match
  colour** only its colour, **Custom** a colour and opacity of your own, and
  **Vanilla** leaves them alone. Switches choose what follows: creative tabs,
  recipe book tabs, scrollbars with Fabric's page arrows, and effect panels.
- Container titles turn light by themselves on a dark panel.
- **Item tooltips** (on): the box and frame follow a customized inventory or your
  own colours. An item with its own tooltip style keeps it, and text colours stay
  as they are, because they tell rarity and enchantments apart.
- **Menu buttons** (off): colours Minecraft's own buttons in every menu.

New page, **Next Gen KoHs Inventories**, behind a warning: these inventories move
your slots, some servers may ban that, and Cursor Landing and mods that center the
mouse may not work with them. The page shows the inventory in the middle and the
style selector below it. Every style stays around the middle of the screen, and each
has its own version in the Creative inventory.

| Style | Looks like | Recipe book |
| --- | --- | --- |
| **Broken** | Split in half, each half pulled aside with its slots | No |
| **Visor** | Only the slots, floating over the world | No |
| **Vertical** | Tall columns of slots beside the player and crafting | Yes |
| **Compact** | The smallest panel, without the player model | Yes |
| **Ring** | Two rings of slots around the player | No |
| **Honeycomb** | Staggered hexagon slots | Yes |
| **Fan** | Rows opening like a fan, with no panel behind them | No |
| **Hotbar Up** | The hotbar above the inventory | Yes |
| **Mirror** | Crafting on the left, the player and armor on the right | Yes |
| **Flipped** | The inventory on top, the player and crafting below | Yes |
| **Wide** | The player beside the inventory | No |
| **Side Hotbar** | The hotbar as a column | Yes |
| **Custom** | Wherever you put each slot | No |

**Custom** opens an editor: drag the hotbar as one piece and the other slots one by
one, or hold Shift for the opposite. The player model and the status effects can be
placed too; the effects are simulated in the editor so they can be placed when none
is active. A slot dropped on top of another goes back.

The Visor draws only the outline of each slot, so the world stays in full view. The
slot Opacity slider in Customization fades the outlines, and they take your colours.

Styles with a recipe book open it beside the panel, as Vanilla does; the others keep
it shut. Only the screen changes: a slot keeps its index, so the server gets what a
Vanilla inventory sends for the same clicks. A window too small for a style keeps
Vanilla.

The same page changes the hotbar on the HUD:

- **Hotbar** type: Vanilla, Visor (a curved row of floating slots), Ghost (plain
  outlines), Split or Vertical.
- **Movement** (off): the hotbar leans and sways as you move, turn and fall.
- **Reactions** (off): it answers a popped totem, hearts lost or healed, low health,
  and hits taken or landed.
- **Bars** (on): health, armor, food and the XP bar move with the hotbar while
  Movement or Reactions is on. A mod that also moves these elements may cause
  crashes or instability, which its description says and a warning repeats when it
  is turned back on.

Status effect panels now fit the room they really have: with the GUI Scaler or a wide
style they shrink to icons instead of running out of the window, and when not even
the icons fit, the HUD shows them as it does on a small window.

Lab: `interface-theme`, also part of `suite`.

## 1.3.1 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

- Removed **Faster enchanted items**. Minecraft draws enchanted and animated items
  in menus and the hotbar itself again, and the option is gone from the Inventory
  Tweaks page. A value already saved in the config file is ignored.

## 1.3.0 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

Always on, fixing Minecraft:

- Double clicks no longer linger after they collect: a third quick click places
  the stack (MC-306262), place then shift-click moves one stack (MC-301852), a
  drag started by a double click spreads (MC-312333), and a release over another
  slot does not collect (MC-311852).
- A held F or number key swaps once instead of repeating; the drop key still
  repeats.
- The inventory and drop keys bound to mouse buttons work in containers (MC-577).
- The player in the inventory moves smoothly, with the frame's partial tick
  (MC-265935).
- Toggled sprint and sneak on a mouse button come back after a screen (MC-308595).
- Center Mouse Fix also centers chests and every other container.
- KoHs Synapse is no longer reported as a mouse conflict.

New options:

- **Steady inventory** (on): on servers with ping, a full inventory answer that
  arrives while later clicks are still on their way no longer flashes their slots
  back. In the ping lab the double re-totem flickered in 4, 6 and 11 of 24 tries
  at 70, 130 and 200 ms; with the option, in none, and Grim raised no alert.
- **Faster enchanted items** (on): animated GUI items are redrawn 60 times a
  second instead of every frame (MC-310555).
- **Hide recipe book** (off): no recipe book button, and the book kept shut,
  without touching the saved setting or sending anything.
- **Leave with movement keys** (off): a movement key closes a container and starts
  the move; the close is sent first.

Labs: `inventory-feel` and `sfi-value`, the ping lab for a local Grim server, and
`suite`, which runs every lab in one game per version. Full notes in
`docs/releases/1.3.0.md`; the research in `docs/audits/1.3.0-research-2026-10-18.md`.

## 1.2.1 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

Update if you play on servers with Super Fast Inventory on; on an older version,
turn it off there.

- Super Fast Inventory no longer lets anything done in an inventory it opened
  early reach the server before the tick that inventory would have opened in.
  Vanilla opens the inventory inside a client tick, and that tick tells the
  server the keys were released and the sprint ended before any click can
  follow. Up to 1.2.0 a shortcut or a click made right after the early opening
  was sent at once, ahead of those packets: a container click from a player the
  server still saw sprinting, an order no Vanilla client can send and one that
  inventory checks look for. The new `inventory-order` lab judges the packets
  with the inventory rules of an open-source anti-cheat: on 1.2.0 it flagged 23
  of 48 fast re-totems, 8 of 8 with the offhand key in the same frame as the
  opening and none 42 ms later, and none of 20 Vanilla ones; on 1.2.1 it flags
  none on any of the five versions, and every totem still reaches the offhand.
- Now only the screen is early. Keys, clicks, the wheel and typed characters
  made in it are kept until its tick has run. The first is handled at the first
  input poll after that tick, the earliest moment a Vanilla client could act
  there, and each one after it as far behind it as it was made; whatever comes
  within a tick of something handled late is kept the same way, so two actions
  never reach the server closer together than the hand made them. Each acts on
  the slot that was under the pointer when it was made. Once one of them closes
  the inventory, the rest goes to the world at once. They go through
  Minecraft's own handlers: nothing is generated, repeated, reordered or handled
  sooner than it was made.
- The wiki, the README and the porting specification said a server could not
  tell an early opening apart. They now describe the order a server sees.

## 1.2.0 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

Fixes:

- With the GUI Scaler on, the highlighted slot is again the slot a click or a
  key acts on. The scaled inventory rounded a pointer Minecraft had already cut
  to whole pixels, so within a pixel of every slot edge it highlighted one slot
  while the click, F, 1-9 or Q went to its neighbour. The new hover-agreement
  lab found it at 63 of 560 edge positions on 1.1.1, at every scale tested
  including 150%; 1.2.0 has none on any of the five versions.
- Center Mouse Fix places the pointer in a single move before the inventory
  exists, instead of reading it back afterwards and correcting it. Nothing
  rewrites the pointer once the screen is open, so a hand that already moved is
  never pulled back, whatever thread delivers the input.
- Player Visibility no longer casts line-of-sight rays every frame for a
  backdrop at 0%, which hides nothing; with a backdrop, the rays stop once the
  nearest visible players are found.

The Inventory Tweaks page is a tree now: Super Fast Inventory, Center Mouse Fix
and Reduce inventory visual motion, with one sub-option and the mascot.

- **Shortcuts follow the pointer** (on), under Super Fast Inventory: number
  keys, the offhand key and the drop keys act on the slot under the pointer the
  moment they are pressed, as 1.1.0 made them. It works while its parent is on;
  turning Super Fast Inventory off returns every inventory input to Vanilla, and
  the sub-option sleeps, greyed out, with its own value kept.
- **Pixel-perfect scale** (on), on the GUI Scaler page beside Affect Containers:
  the scale moves to the nearest whole number of screen pixels per inventory
  pixel, so every slot has the same size and sharp edges. At GUI scale 3, 180%
  becomes 200%.

Interface:

- Every tab, card and warning icon is now a small animated scene made of
  Minecraft itself: real items, real particle sprites and lines of light on a
  transparent ground. The Inventory Tweaks tab is a slot with a totem in a rush
  of speed streaks; Cursor Landing a compass in pulsing brackets; Item
  Highlighter a glow ink sac in an orbit of glow. Each scene idles gently and
  wakes up under the pointer. They run on their own clock with their own
  sprites, so no graphics, particle, glint or motion setting stills them.
- **Zymekoh mascot** (on): a little cat made from the Zymekoh skin, both of its
  layers, lives on the free floor of every window, beside the buttons and never
  over one. It breathes, blinks, slow-blinks when the pointer comes to it, turns
  to face the pointer, wanders, and reacts to what happens: a smile for a
  switch turned on, a dash for a speed option, a shrug for one turned off, an
  alert for a warning. Click it to pet it (four quick pets and it falls in
  love). Carry it and it dangles and swings behind the pointer; let go of a
  still pointer and it falls; flick it and it tumbles through the air, bounces
  off the edges of the window or, thrown hard, splats against one and cries.
  Scroll a lot and it gets dizzy; leave it alone and it dozes off.
- Its right-click menu, on the use key's mouse button even when remapped:
  **Feed**, size, personality, sounds and hide. It eats only Totems of Undying:
  with one in the inventory preview it pulls it out by magic, a circle of
  enchanting glyphs under its feet, and eats it with both paws; with none it
  makes a face and says so. Five totems make it round and heavy on the pointer
  until it digests them, ten minutes after its last meal or at the next start.
  An eaten totem only fades in the preview: the real inventory is never
  touched.
- **KoHs tab**, a new card under Behavior: Zymekoh, who makes every KoHs mod,
  as the KoHs Mod Suite site draws her, the same page as in KoHs Anchor's and
  Crystal Tweaks, with links to Discord, the site, Modrinth and Buy me a
  coffee. Carry the
  mascot up to her face and she gets cross, adorably: an anger mark, red eyes,
  pink cheeks, a puff of steam and a "Hmph!".
- The mascot meows, purrs and eats with Minecraft's own sounds, softly; its menu
  turns them off. Its preferences live in
  `config/kohs_inventory_tweaks_mascot.json`; what it ate lives only in memory.

The PvP profile keeps Shortcuts follow the pointer on; the Vanilla profile turns
it off. Reset on the Inventory Tweaks page restores every option on the page to
its default.

Code:

- New debug-companion labs: `hover-agreement` (also runs against older builds
  with `-PinventoryTweaksJar`), `features` (63 checks: pixel-perfect sizes at
  GUI scale 2, 3 and 4, the shortcut target with and without its parent, the
  page as a tree, the GUI Scaler switch, and the KoHs tab: it opens from its
  card, draws Zymekoh, and she gets cross with the mascot carried to her face)
  and `mascot`, which records the mascot
  through the game's own input handlers: petting, five meals, the heavy drag,
  a drop, a splat and a bounce. `mascot-body` runs the physics alone.
- New `trailer` lab: one full-size take of every new feature, piped into an
  ffmpeg encoder as it runs, with the pointer, the mascot, Zymekoh's face and
  every sound the game played marked in step for the edit.

## 1.1.1 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

- New mod icon. Nothing else changes from 1.1.0.

## 1.1.0 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

Fixes found by the new input labs:

- An attack or use pressed in an earlier input poll of the same tick as the
  inventory key no longer fires when the inventory closes. Super Fast Inventory
  opened the screen before the tick, the click stayed queued under it, and
  closing the inventory released it as a ghost hit or a thrown pearl. Vanilla
  runs those clicks in that tick, so such an opening now waits for the tick.
- 26.2 gets its own key order back. 1.0.13 applied the 26.1.2 order there, so
  chat, commands, advancements, social and the HUD toggle pressed with the
  inventory key waited until the inventory closed; 26.2 handles them first.
- Slot shortcuts after a fast flick hit the slot under the pointer in every
  Vanilla container, not only the player inventory: F, 1-9, Q, Ctrl+Q, clicks
  and the wheel. Vanilla updates the hovered slot when it draws, so a key
  pressed right after a flick acted on the slot the pointer had just left.
  Chests, shulker boxes, furnaces, crafting tables, anvils, villagers, horses
  and the other Vanilla containers are covered.
- Super Fast Inventory and Center Mouse Fix were rewritten around one decision
  per input poll and each version's own key order, read from its client jar.

Redesign:

- A new interface: dark violet glass with cut corners, a slow background of a
  turning slot-grid sigil, embers and a passing light, section titles over
  blades, and lines of current. Cyan marks speed and precision, magenta
  warnings, crimson danger. With Reduce inventory visual motion on, the
  background holds still; hover and click feedback remain.
- Buttons, tabs and screens no longer grow into place when they open, and cards
  no longer lift on hover. The opening scale drew every control a few pixels
  away from where it could be clicked for the first third of a second; the
  openings are now light laid over controls that never move.
- Switches show a track and a knob beside the state name, so the state reads by
  shape and by word, not by colour alone.
- New pixel icons for every card, tab and compatibility state, sharp at every
  GUI scale.
- The inventory previews are drawn at whole-pixel scales, sharp at every GUI
  scale, and up to twice their size on the main menu and in Cursor Landing,
  where a larger preview makes a position easier to place.
- Card titles wrap between words only, and the side columns take the width the
  longest word needs.
- Warnings share one panel with a slow magenta pulse; it breathes, it never
  flashes.

Code:

- The interface's theme, motion, drawing primitives, icons, background and
  titles live in `ui/`; the inventory previews moved out of the main screen into
  `InventoryPreviewRenderer`.
- The debug companion gains the `slot-shortcuts` lab (457 checks against the
  integrated server on every version, where Vanilla fails 4 of 4 fast-flick
  cases) and the `ui-review` capture macro.

## 1.0.13 — Minecraft 26.2, 26.1.2, 26.1.1, 26.1 and 1.21.11

- Center Mouse Fix no longer pulls the pointer back after the inventory opens.
  Its check ran after `Screen#init`, so movement made while the screen was being
  initialized looked like a misplaced pointer and was undone: the weight players
  felt at the start of every move toward a totem or any item with Center Mouse
  Fix on. The check now runs inside `releaseMouse`, right after GLFW leaves
  disabled-cursor mode, where it still catches a pointer GLFW restored to a stale
  centre. A pointer that has moved since the release is left to the player.
- Super Fast Inventory no longer waits for the client tick because an offhand,
  drop or pick-block click is pending. `handleKeybinds` drains those after the
  inventory, and the opening it has just made zeroes their clicks, so Vanilla
  dropped them whether the inventory waited or not: waiting only made it up to
  50 ms late. A pending attack or use still waits: those are toggle mappings,
  which keep their clicks through the opening, so Vanilla still runs them in
  that tick and an early opening would strand them until the screen closed.
- A held mouse button no longer sends every opening to the tick on 26.2, 26.1.1,
  26.1 and 1.21.11. Only an item in use or a block being broken still wait: the
  tick-time opening ends both, and an early one would leave a shield raised, a
  bow drawn or food being eaten behind the inventory. On 26.1.2 this closes the
  same gap in the held-button path, which opened early regardless.
- After an early opening the miss penalty is cleared, as the tick-time opening's
  `continueAttack(false)` clears it.
- Hotbar save/load activators wait for the tick too, since Vanilla drains them
  before the inventory. On 26.2 so do the chat, command, advancement, social and
  HUD-toggle keys, which that version handles before the inventory.
- The readout under Super Fast Inventory names the two new reasons.
- The visible-player glow is now a silhouette: a slightly inflated, inside-out
  copy of the player model drawn with an emissive render type, so it rims the
  body instead of brightening it. It is depth-tested like the model it follows
  and still never shows through blocks, unlike Vanilla's glowing outline.
- The Player Visibility page shows a live world view beside the inventory
  preview, drops its duplicated header, and fits at GUI scale 2, 3 and 4.
- Option cards show only their title; the description moved to a hover tooltip.
- Inventory Tweaks holds three options: Super Fast Inventory, Center Mouse Fix
  and Reduce inventory visual motion. Fast opening while a mouse button is held
  and one toggle per key press are always on; they only ever made opening
  faster and more exact. The page's Cursor Landing shortcut is gone; the main
  menu's card, which dims when another mod handles the cursor, stays.
- Removed Landing item from Cursor Landing. Landing the cursor on a chosen
  item, such as a totem, every time the inventory opened did part of the
  player's aiming for them. The fixed positions the player sets stay.
- 26.2, 26.1.1, 26.1 and 1.21.11 now carry the whole 26.1.2 feature set: the
  1.0.11 PvP response work, the 1.0.12 bounce collapse, config schema,
  whole-surface container scaling and tab icons, and everything above. On those
  versions Remove all inventory animations becomes Reduce inventory motion, as
  it did on 26.1.2 in 1.0.12: glint, progress bars and recipe cycling stay
  Vanilla's. The saved setting carries over.

## Support change — 26 September 2026

- KoHs Inventory Tweaks now supports Minecraft 1.21.11 and later. Minecraft
  1.21.10 is no longer maintained; its releases stay downloadable on Modrinth as
  archived versions and will not receive fixes.
- Moved the 1.21.10 target, its diagnostic companion and the unreleased
  1.21–1.21.9 source work to `archive/` unchanged.

## 1.0.12 — Minecraft 26.1.2

- Restored the collapse of contact bounce, which 1.0.11 removed on the grounds
  that `GLFW_REPEAT` was already handled separately. Bounce never reaches GLFW
  as `GLFW_REPEAT`: the contact physically opens and closes, so the platform
  reports repeated PRESS. Counting those as separate meanings turned one
  physical press into an even run and settled it into nothing, so the inventory
  key did visibly nothing on every bouncing switch. A batch shorter than the
  quickest human double tap cannot hold two intentions and now carries one.
- Stopped a second mapping on the inventory key from disabling fast opening
  altogether. That test belongs to the settle branch, which assumes every
  meaning in the run is the inventory's; opening consumes exactly what Vanilla
  would, and has no such claim. In a pack where anything shares the key, every
  press was waiting for the client tick.
- Made fast opening while a mouse button is held the default. The world action a
  held button was driving is already ended correctly by Vanilla on close:
  `setScreen(null)` reaches `MouseHandler.grabMouse`, whose `KeyMapping.setAll`
  re-reads the physical state of every binding, so a button released while the
  screen was open stops and one still held resumes. Measured across 24 held
  openings with the attack bound to the left mouse button: nothing stayed down.
- Stamped the config file with a schema so a default corrected after release can
  reach the players who already hold the old value. Gson keeps what is on disk
  over a field initialiser, so anyone who ran 1.0.11 would have carried its
  disabled held-button path forever. The stamp raises that one value once, never
  lowers anything, and cannot run a second time.

## 1.0.11 — Minecraft 26.1.2

- Removed the time-based double-press merge from Super Fast Inventory. Fresh
  physical presses now preserve their open/close meaning at every frame rate.
- Added an optional PvP/performance path for inventory presses received while a
  mouse button is held, while keeping Vanilla's queued-action and conflict
  guards. The setting explains that earlier opening can interrupt a sustained
  world action.
- Refresh the hovered slot immediately before keyboard, mouse-bound shortcut,
  and scroll actions so rapid inventory interactions use the current pointer,
  not the previous rendered frame.
- Added independent suppression for inventory-key `GLFW_REPEAT` events and
  grouped the Inventory Tweaks page into Response, Cursor, and Visuals with a
  clipped scroll area, stable controls, dependency state, warnings, and
  keyboard narration.
- Kept closing on Vanilla's `onClose`/`closeContainer` path; no custom close
  packet, tick delay, animation gate, or server transaction was introduced.

## 1.0.10

- Settled a quick open-and-close as an open and a close instead of leaving the inventory open. Presses that arrive while no screen exists are now counted rather than left to pile up: a run this controller watched arrive carries one meaning per press, so an even run has already finished and is settled without building anything. Vanilla could never answer that, because `handleKeybinds` drains the queue in a loop that only ever opens and the closing half lives on a screen that was never created -- so a double tap inside one client tick ended open however many times the key was pressed. It is settled in the frame the second press lands rather than at the tick that would get it wrong, and because no screen appears, no other mapping's queued action can be stranded by it. A queued click the controller did not watch arrive -- one a screen declined, or a shared binding where another mapping owns half the meaning -- makes the run uncountable, and the whole queue goes back to Vanilla untouched.
- Stopped merging a deliberate quick open-and-close into a single open. Two presses sharing one GLFW batch were read as a failing switch, and the whole argument for that rested on a batch being one rendered frame -- eight milliseconds at 120 fps, which no hand produces. At 30 fps a frame is thirty-three milliseconds, inside the range a hand does produce, so on a slow frame the player's second press was dropped. The merge now also requires the batch itself to be shorter than the quickest human double tap; above that floor both presses go to Vanilla untouched. The measurement is taken once per frame rather than in the key callback, because GLFW delivers a whole queued burst inside one `pollEvents` and two presses forty milliseconds apart still reach the callbacks microseconds apart.
- Stopped the double-press merge from eating a click it then handed back to Vanilla. The merge ran before the conflict checks, so a batch carrying two inventory presses that also shared its key with another mapping had one of the two queued clicks consumed and was then declared a Vanilla fallback -- against the rule the controller states for itself, that a fallback leaves the complete Vanilla queue untouched. The visible outcome happened to survive, because Vanilla drains that queue in a `while` loop that opens a fresh inventory per click and ends open either way, but the reported decision no longer matched what had been done to the queue. Every check now runs before anything is consumed, and the surplus click is dropped only once the opening is committed.
- Named every reason a press waited for the client tick. The readout under Super Fast Inventory spoke only for the two conflict reasons and drew nothing at all for the rest, so the most frequent one in a fight -- a mouse button still held, which 1.0.8 deliberately yields on -- looked exactly like the feature not working. A held button, an inactive window, several queued presses and an already-taken click each say so now, and anything else falls back to one generic line.
- Applied both to the maintained five-version set. 1.21.10 receives the controller fix; it has no readout to correct.

## 1.0.9

- Aligned the maintained five-version set: 1.21.11, 26.1, 26.1.1, 26.1.2 and
  26.2 now share the reviewed cursor, fast-input, scale-scope and persistence
  behavior while retaining their version-specific GUI APIs.
- Added the previously missing 26.1.1 artifact and corrected its recipe-book
  and input ports.
- Made disabled container scaling an identity transform and packaged the MIT
  license text in every release JAR.
- Verified each mixin target and injector signature against its exact Minecraft
  client, and kept the stress debugger out of release artifacts.

## 1.0.8

- Stopped opening the inventory early while a mouse button is still held. Vanilla reads `minecraft.screen` a second time on the way out of `onButton`, so a button pressed against the world and released after the fast open had its release delivered to a screen that did not exist when the press happened. The world action it belonged to was lost and an inventory that had just placed the cursor on a landing slot received the release instead. The check reads `activeButton`, the only field Vanilla assigns on both edges: the public pressed flags are written inside the `screen == null` branch, so a release that lands while any screen is open leaves them reporting pressed until the next full press-and-release in the world.
- Opened once instead of not at all when two inventory presses share a single GLFW batch. A batch is one rendered frame -- eight milliseconds at 120 fps -- which no hand produces and a worn switch or a key repeat produces constantly. Cancelling both, which preserved a close intent nobody expressed at that speed, answered a hardware double-fire with a key that visibly did nothing.
- Gave way completely on any confirmed compatibility overlap instead of only on the severe ones. Two mods writing the same thing stop being predictable from either one's code, and a feature that only usually wins is worse than one that steps aside. The issue is still published, so the Issues Tracker still names the mod that took over and why.
- Scaled the drag delta for scaled containers, which already received a rewritten drag position. A widget reading the delta was being handed screen pixels next to a surface point. The player inventory was already correct through the recipe-book mixin.

- Kept a press handed to Vanilla from being taken back. Frames run far faster than the 20 TPS tick that drains Vanilla's click queue, so a yielded inventory click is still queued several batches later, and any later press let the early path reconsider it. For Vanilla actions the second check contained the damage, but a keybind belonging to another mod is consumed in that mod's own tick and never appears in the queue, so its action was stranded until the screen closed and then fired late. The batch that contains the press is now the only one that decides it.
- Folded the container title key to lower case in cursor landing, the way the scale classifier already folded it. A modded container whose translation key carries upper case was classified as a barrel for the scale and as a single chest for the stored point, so the player configured one and got the other.
- Fixed a start-up crash on Minecraft 1.21.10. `AbstractContainerScreen#renderSlot` takes `(GuiGraphics, Slot)` there, and both item-highlight injectors declared `mouseX` and `mouseY` as well. Mixin refuses that descriptor when it applies, and it applies on class load, so the game died the moment anything loaded a container screen. The defect was already published; compiling never showed it, because to the compiler those are ordinary private methods.
- Moved the first inventory open off the critical path on Minecraft 1.21.10, which was the only target still missing the warm-up. Measured at 27.9 ms of class loading and surface composition displaced from the first press, against 15.8 ms on 26.1.2: more than a whole frame at 60 fps, which is what players were describing as a stutter.

## 1.0.7

- Added an optional landing item for the player inventory. A stored point is a position on the screen, but during a fight the target is the item, and it moves; with a landing item set the cursor lands on the slot holding it and falls back to the stored point when it is not there. The offhand slot is never chosen, because landing on it would aim the swap at the item already in hand. The item is taken from the player's hand rather than a catalogue, so a totem is configured by holding one.
- Added a readout under the Super Fast Inventory option naming why the last inventory press waited for the client tick. A player whose keys share a batch takes the slow path on every open with nothing on screen to say so; the conflicting mappings are now named.

- Moved the first inventory open off the critical path. Opening the inventory for the first time in a session loads the screen and recipe book classes, and composes the customized surface when one is configured; both landed on the first press. They now run once on arriving in a world, where nothing waits on them. Measured at 15.8 ms of work moved on an unmodified configuration, which is almost entirely class loading.
- Removed the Profiles and Smart Highlighter tabs from the advanced screen. Both features were already gone from the runtime and migrated to inert values on load, so their tabs were unreachable dead code: no caller of the deep-link factories remained and neither appears in the tab bar.

- Restored Super Fast Inventory for Minecraft 26.1.2 using a reduced physical-input hook: the ordinary local inventory screen can open before the next client tick, while server-controlled openings and all slot/offhand/hotbar actions remain on Vanilla handlers. The previous combo windows, deferred offhand swap, retries, and timing guards were not restored.
- Added equal support for the configured keyboard inventory key and a mouse button remapped to Inventory, consuming only Vanilla's newly queued inventory click so the next tick cannot open a duplicate screen.
- Added an input-order guard: if offhand, hotbar, attack, use, drop, or pick input is already queued during the same tick, the early path yields the entire opening to Vanilla instead of starving or delaying that action.
- Removed post-open cursor verification and initialization-time refinement. Center Mouse Fix and Cursor Landing now choose one release target per opening and never pull the cursor back after the player begins moving it.
- Redesigned Advanced Tools as a seven-entry catalogue with a dedicated explanation and animated Configure action for each tool; every editor now separates controls from its live preview and preserves the purple glass/particle theme.
- Moved Profiles to the main configuration screen and kept its Vanilla, PvP, Building, Performance, and automatic context options in a dedicated editor.
- Added hierarchical controls whose dependent options are visible only while their parent feature is enabled, with smooth scrolling, clipping, fade masks, hover descriptions, responsive compact layout, immediate saved-state feedback, and palette selectors shared with Customization.
- Added live previews driven by the same texture source, composed inventory texture, item models, explicit and automatic highlights, accessibility focus, background opacity, and scale values used by real screens.
- Added a walking 3D preview made from the current player's extracted skin/equipment render state for the visible-player tool. The real depth-tested tint and light boost cover the complete submitted model and armor, skip models projected over the inventory panel, preserve compatible tint, never use Minecraft's through-wall outline pipeline, and change no packets or live world/entity state.
- Fixed catalogue summaries, cards, sliders, and footer notices so their reserved regions cannot overlap at compact logical resolutions.
- Added sanitized, atomically persisted settings for automatic low-durability and enchanted-item highlighting, hovered-slot focus, visual particle/background limits, automatic singleplayer/multiplayer profiles, and individual container scales.
- Added bounded in-session undo/redo, throttled automatic backups, sanitized JSON import/export, backup retention, and menu-key conflict reporting.
- Audited custom background opacity end to end: zero leaves the selected Vanilla/resource-pack surface unchanged, full opacity applies the source background, cache invalidation includes opacity, and items remain a separate unaffected render layer.

## 1.0.6

- Prepared the Minecraft 26.1.2 update with a unique artifact version, synchronized English and Spanish documentation, packaged MIT license, and release-specific validation notes.
- Aligned Raw Input Buffer compatibility with the behavior visible in Issues Tracker: Cursor Landing is paused for the confirmed mouse-position overlap, unrelated features remain available, and the unreachable reflective adapter and optional foreign-target mixin were removed.
- Fixed the offhand swap being lost during a fast inventory open. Pressing the offhand key before the inventory key left the queued click for KoHs to convert when the inventory key arrived, but a client tick landing between the two presses consumed it first and sent Vanilla's world swap instead: the same pair of keys produced the intended slot swap or a world swap depending on tick phase, at odds of roughly the gap between the presses over the 50 ms tick. The conversion is gone. An offhand key pressed in the world is always Vanilla's instant world swap, and the inventory-open combo is defined as inventory key first.
- Made the offhand and hotbar keys work from the moment the inventory opens. `hoveredSlot` is only assigned while a screen extracts its render state, so between an inventory opened on the physical key press and its first painted frame Vanilla's `checkHotbarKeyPressed` had no slot and dropped the swap. The slot is now resolved on demand for key presses, the same way `mouseClicked` already resolved it for clicks.
- Removed the mod's own deferred offhand swap. Every swap now runs through Vanilla's action on the hovered slot, so nothing can act twice on one press.
- Removed the KoHs Offhand Whitelist bridge, which existed only to filter that deferred swap. The whitelist enforces its rule on the Vanilla click path itself, which is now the only path.
- Applied the player's inventory customization to the recipe book. The panel is drawn from `textures/gui/recipe_book.png`, which sits outside the container texture directory the compositor accepted, so opening the book put an untouched vanilla panel next to a customized inventory. It now takes the same frame colour, opacity and background, and leaves its recipe grid untinted because those buttons are drawn as sprites on top of it.
- Fixed the post-open cursor verification never running for the player inventory. `AbstractRecipeBookScreen` overrides `extractRenderState` without calling super, so the hook on `AbstractContainerScreen` was unreachable for every recipe book screen.
- Removed the Herzium integration: the card in the configuration screen, its warning modal, the mod detection, the translations and the `suggests` entry.
- Stood Cursor Landing down when Herzium is installed. Herzium owns the low-latency input policy - it forces Vanilla Raw Input on at start-up over the player's own setting and removes the frame limit while the window is active - and both change when cursor samples reach the client around a screen opening. The feature reports as degraded in the Issues Tracker instead of competing for the pointer.
- Made the HUD hotbar highlight follow the item in the slot rather than the item on screen. The stack handed to the slot renderer can be a render-only preview of a pending selection substituted by another mod, which made the highlight track the preview; it now reads the inventory slot being drawn.
- Fixed the Minecraft 1.21 and 1.21.1 target: `ContainerScreen` and `InventoryScreen` were injected at a `GuiGraphics#blit` overload with float texture coordinates that only exists from 1.21.2, and `ClientBundleTooltip` was redirected at a `blitSprite` call those versions make from a different method. None of the three could apply.
- Fixed the Minecraft 1.21.2 to 1.21.5 target: the dynamic item highlight was injected into `renderSlots`, but those versions resolve the hovered slot and draw its highlight in `render`.
- Staged the artifacts of the 1.21-1.21.1 and 1.21.2-1.21.5 targets into `builds/<version>/` like every other target already did.

- Fixed the Center Mouse Fix switch doing nothing. The player inventory has no enable switch, so its cursor target was hardcoded as always enabled and the switch was never read: KoHs took over the pointer whether the option was on or off. With it on the pointer is now centered on every inventory open, and with it off and no saved landing point the pointer is left entirely to Vanilla.
- Fixed the hovered slot being resolved against a stale pointer for the first frames after a fast inventory open, which read as the cursor dragging into place. Minecraft delivers cursor samples as queued tasks, and while the mouse is grabbed those samples carry GLFW's unbounded virtual coordinates rather than screen pixels. SuperFastInventory opens the screen from inside that queued burst, so samples taken before the open landed afterwards and overwrote the tracked pointer. The tracked pointer is now taken from the physical cursor for 300 ms after a screen opens.
- Stopped re-committing the centered position after it has been placed. Center Mouse Fix asks for the vanilla centered position, so placing it once and leaving it alone is what keeps a fast open from pulling the pointer back mid-motion; only a configured landing point is still defended against a later centering event.
- Fixed the cursor being left on Vanilla's centered position when a container screen opened, most visibly with SuperFastInventory and with mods that raise the frame rate or take over the mouse pipeline. The landing point was written once inside `setScreen` and never checked afterwards, so any input owner that moved the pointer in the following milliseconds won. The placement is now verified for 300 ms after the screen opens and re-committed once if the pointer ends up centered.
- Kept that verification from ever fighting the player: a pointer found anywhere other than the centered position belongs to whoever is moving the mouse and is left untouched, and the check disarms after a single correction.
- Stopped re-committing the landing point after screen initialization when the pointer had already moved. Initialization takes real time with the cursor visible, so the old unconditional re-commit dragged the pointer back from wherever the player had just moved it.
- Stopped placing the cursor on window resizes. `Screen#init` also runs when the window is resized, and the placement ran every time.
- Fixed item tooltips being anchored to the scaled inventory surface instead of the pointer while the GUI Scaler is active; the drift reached several hundred pixels at the ends of the scale range.
- Fixed cursor landing resolving the inventory and container scale from an uninitialized screen size, which pinned the placement to the minimum 65% scale whenever the GUI Scaler was enabled.
- Resolved compatibility feature gating once at initialization instead of streaming the issue list, and entering a synchronized initializer, on every query; the gate is reached from every rendered slot.
- Indexed item highlights by item so slot and HUD hotbar rendering no longer builds a registry key string and scans the highlight list twice per slot per frame.
- Precomputed the inventory and container slot masks used when composing customized surfaces, replacing up to ninety rectangle tests per pixel.
- Throttled the custom background modification probe to twice a second instead of one filesystem call per rendered frame per surface, refreshed immediately on resource reload and configuration changes.
- Resolved the container surface signature once per opened screen and rejected the per-blit customization hook on configuration state before inspecting the screen.
- Measured the animated background loop length once at load instead of on every frame lookup.
- Added `tools/verify-mixin-targets.py` and `tools/verify-all-versions.py`, which prove every mixin target class, member and `INVOKE` injection point of a source tree against the Minecraft jar it is compiled against.
- Grouped the legacy KoHs Inv Cursor projects under `versions/legacy-kohs-inv-cursor/` so `versions/` lists only maintained KoHs Inventory Tweaks targets.

## 1.0.5

- Fixed the Minecraft 26.2 startup crash caused by an obsolete `extractSnapbackItem` mixin target inherited from 26.1.2.
- Removed only the obsolete snapback-animation injection from the 26.2 port. Minecraft 26.2 no longer contains `SnapbackData` or the corresponding extraction method.
- Verified that the 26.2 client completes mixin application, initializes KoHs Inventory Tweaks, and reaches resource loading successfully.

## 1.0.4

- Added optional GUI scaling for single chests, double chests, Shulker Boxes, barrels, and Ender Chests while preserving centered rendering and vanilla input coordinates.
- Made container scaling enabled by default for new installations while preserving every explicitly saved user choice.
- Made the Affect Containers preview state-aware: disabled shows the container at vanilla 100%, enabled shows the currently selected inventory scale.
- Added Shulker Box cursor landing with its own saved normalized position and vanilla fallback switch.
- Improved Issues Tracker conflict discovery by scanning mixin metadata and reporting known inventory-scaling adaptations without claiming unconfirmed crashes.
- Added a confirmed blocking rule for Better Screens (`betterscreens`): KoHs gates its gameplay mixins and runtime services before showing the non-bypassable incompatibility screen because both mods own the container-scale render and mouse-coordinate pipeline.
- Added maintained Minecraft 26.2, 26.1.1, and 26.1 source/build targets alongside 26.1.2, 1.21.11, and 1.21.10.

## 1.0.2

- Added the maintained Minecraft 1.21.11 Fabric implementation and its source tree.
- Fixed the player model's position and dimensions in the real 1.21.11 inventory when custom inventory scaling is active; mouse-follow coordinates now use the same centered transform as the inventory surface.
- Stabilized ON/OFF controls so state changes no longer restart button scale, lift, or glow animations.
- Kept the Inventory Tweaks panel stationary while the Remove All Inventory Animations confirmation is shown or dismissed.
- Extended Remove All Inventory Animations to suppress animated enchantment foil while inventory slots are rendered. The HUD hotbar, held items, entities, and world rendering remain untouched.

## 1.0.1+mc26.1.2

- Scoped Center Mouse Fix to `InventoryScreen`/the player inventory; custom cursor landing for enabled chest, double chest, ender chest, and barrel targets remains independent.
- Added a native Minecraft key mapping, default `Y`, for opening the configuration screen in-world, including runtime rebinding and `options.txt` persistence.
- Replaced discrete menu scrolling with frame-rate-independent interpolation and exact viewport/content bounds.
- Added scissor-aware clipping and hit testing for partially visible buttons, sliders, palettes, and option cards.
- Added rapid-input transaction guards for duplicate inventory-open events, close/reopen races, server-controlled inventory requests, and queued offhand swaps.
- Kept offhand execution on Minecraft's vanilla `ContainerInput.SWAP` path; no custom inventory packets or server-side automation are used.

## 1.0.0+mc26.1.2

Initial release of KoHs Inventory Tweaks for Minecraft 26.1.2.

- Rebuilt successor to KoHs Inv Cursor.
- Responsive purple configuration interface with animated particles and entry transition.
- Per-container cursor landing positions and Vanilla fallback switches.
- Center Mouse Fix and guarded SuperFastInventory offhand handling.
- Resource-pack-aware inventory and container customization.
- Mandatory media crop, animated GIF backgrounds, and local video conversion.
- Inventory-only GUI scaler.
- Per-item static, hotbar, and dynamic highlighting.
- Sanitized atomic configuration persistence.
