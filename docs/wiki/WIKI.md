<p align="center">
  <a href="WIKI_ES.md"><img alt="Leer en español" src="https://img.shields.io/badge/Idioma-Espa%C3%B1ol-7c3aed?style=for-the-badge"></a>
</p>

# KoHs Inventory Tweaks Wiki

This guide applies to **KoHs Inventory Tweaks 2.0.x for Minecraft 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1, and 1.21.11**. The mod is the successor to **KoHs Inv Cursor**, and since 2.0.0 it has **Herzium** inside.

Since 26 September 2026 the mod supports Minecraft 1.21.11 and later. The 1.21.10 builds stay downloadable on Modrinth as archived versions but no longer receive fixes.

## Contents

- [Requirements](#requirements)
- [Opening the configuration menu](#opening-the-configuration-menu)
- [Main interface](#main-interface)
- [Cursor Landing](#cursor-landing)
- [Speed: Herzium and the inventory](#speed-herzium-and-the-inventory)
- [The order of the hotbar](#the-order-of-the-hotbar)
- [Customization](#customization)
- [Custom backgrounds](#custom-backgrounds)
- [GUI Scaler](#gui-scaler)
- [Item Highlighter](#item-highlighter)
- [Next Gen KoHs Inventories](#next-gen-kohs-inventories)
- [Resource packs](#resource-packs)
- [Player Visibility](#player-visibility)
- [Crystal Tweaks](#crystal-tweaks)
- [Saving and files](#saving-and-files)
- [Troubleshooting](#troubleshooting)

## Requirements

- Minecraft Java Edition 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 26.1.1, 26.1, or 1.21.11.
- Fabric Loader 0.19.3 or newer; 0.20 or newer on 26.4.
- Fabric API matching the selected Minecraft version.
- Java 25 or newer for Minecraft 26.x; Java 21 or newer for Minecraft 1.21.11.
- Mod Menu is optional but recommended for convenient access to the configuration menu.

KoHs Inventory Tweaks is client-side only. Vanilla servers do not need to install it.

If you had **Herzium** as a mod of its own, take its jar out of the `mods` folder: it is in here now. With both there only this one runs, and the settings of the two are kept.

The interface is available in English, Spanish and Russian, including pre-reform Russian. Minecraft's language setting chooses it.

## Opening the configuration menu

1. Join a world or server.
2. Press **Y**, the default configuration-menu key.
3. You can rebind it under **More** or in Minecraft's Controls menu.

If Mod Menu is installed, you can also use **Mods → KoHs Inventory Tweaks → Configure**.

From the title screen it opens too, through Mod Menu. The parts drawn with your items or over the world (**Shape**, **Colours**, **Background**, **Items**, **Players** and **Around it**) wait until you are in one.

## Main interface

Your own inventory stands in the middle and it is the menu. Touch a part of it and its options come out on the right:

| Touch | Opens |
| --- | --- |
| The frame or the slots | **Colours** |
| The world around it | **Background** |
| The lower right corner | **Size** |
| Your player | **Players** |
| The hotbar | **Hotbar** |
| The crafting grid | **Speed** |
| The armour | **Items** |
| The green book | **Speed**, on Hide recipe book |

The same parts, and the ones that have no place on the inventory (**Pointer**, **Shape**, **Crystals**, **Around it**, **More** and **KoHs**), are in the column on the left. It works the other way too: with the pointer on an option, the place it is about lights up on the inventory.

- Every change is seen at once and written at once: there is nothing to save. The arrows at the top, or `Ctrl+Z` and `Ctrl+Y`, take changes back and forth.
- A small rune beside an option says it is not as it came. Touch the rune to return it, or **Reset** to return the whole part.
- Hold the eye at the top to see how Vanilla would look.
- Type anywhere to look an option up by its name or by what it does.
- By keyboard: up and down walk the options, left and right change them, Enter presses them and Tab goes to the next part.

What each option does is written under it when there is room, and in one fixed place of the panel, or beside the option, when there is not.

## Cursor Landing

Cursor Landing lets you select the exact point where the pointer appears when a supported screen opens.

### Setting a position

1. Open **Pointer**.
2. Under the picture, choose the inventory, the chest, the double chest, the Shulker Box, the Ender Chest or the barrel.
3. Click or drag on the picture: the cross goes where you put it. Two lines cross the whole picture while you hold it, to line it up with the slots.

Coordinates are stored in normalized form, allowing them to adapt to the window size and GUI scale.

### Enabling or disabling containers

Every container has its own switch, **Its own landing point**. When it is off, that container keeps vanilla cursor behavior even if a saved position exists.

**Back to the centre** forgets the point of the one on the picture, and **Reset** those of all of them.

## Speed: Herzium and the inventory

**Speed** is a crafting table. Its ingredients are the switches of this section, and what comes out of it is Herzium: the hotbar and the inventory without the wait. Point at an ingredient and the table acts it out in slow motion, with Herzium and without it. Press your hotbar keys there and it says how many milliseconds each one took to reach the screen, and how many Minecraft's tick would have taken.

Minecraft runs 20 ticks a second and reads your keys in them, so what a key does is seen up to 50 ms later. None of these switches makes a tick come sooner, and nothing is sent before Minecraft would send it.

### The hotbar

| Switch | What it does |
| --- | --- |
| **Hotbar preview** | The hotbar, the hand and the item's name show the key you pressed on the next frame. Only drawing: the real slot changes in the tick. |
| **Preview recovery** | If the preview and the game ever disagree about the slot, the preview stops, and with this it comes back after three seconds. |
| **Offhand swap preview** | The swap is drawn at once, not one ping later. If the server has not confirmed it in half a second, the screen shows the real items again. |
| **No equip dip** | Items appear in the hand at once, without the lowering and raising. |
| **Combat items too** | The same for swords, axes, maces and the other combat items. Off in a fresh install: that animation is how Minecraft shows the attack recharging. |
| **First hit after a window** | Minecraft ignores the attack button until a whole tick after any window closes, and keeps ignoring it while you hold it. That hit goes out on the next tick. |
| **Smooth attack indicator** | It moves on every frame inside the tick, and never shows more charge than the hit would have. |
| **Slot pop** | The item of the slot you choose makes the small bounce of an item that arrives. |

### Super Fast Inventory

The inventory comes on the next frame after its key, or after a mouse button bound to it, instead of on the next tick. It does so in a fight too: with a hotbar key, a click, a raised shield or a dig in the same tick, the window comes at once and the tick then does what it had to do, in Minecraft's own order.

It still waits for the tick when opening early would change what Minecraft does:

- another key that Minecraft takes before the inventory was pressed in the same instant: perspective, smooth camera, social interactions and the saved hotbars of Creative (on 26.1 and later also the one that hides the HUD, and on 26.2 and later chat, commands and advancements);
- a key of another mod was pressed in the same instant, or shares the inventory key;
- the window is not active.

The line under the option says why whenever an opening waited, and the log counts them when you leave a world.

Only the screen is early. What you do in it before its tick has run is kept until it has, and then handled in the same order and with the same rhythm, on the slot that was under the pointer when you did it. The server receives the packet order a Vanilla client sends, and never a container click from a player it still sees sprinting or holding a movement key.

Openings controlled by the server stay on Minecraft's path. Holding the inventory key never opens and closes the screen over and over.

### Shortcuts where the pointer is

F, 1-9, Q and Ctrl+Q act on the slot that is under the pointer when you press them, in your inventory and in every container. Minecraft uses the slot of the last frame, which after a fast movement is another one. From 26.4 Minecraft does it by itself and there is no switch.

### Leave with movement keys

Off by default. A movement key pressed in your inventory or a container closes it, and the same press starts the move as it would in the world. The close is sent before the movement, the order you get by pressing Escape and then walking. Text boxes, such as an anvil name or the recipe search, keep their keys.

### Steady inventory

On by default. On a server with ping, the server answers almost every click with the whole inventory, because something else changed it while the click was travelling: in a fight, armor losing durability on every hit is enough. When a second click follows within the ping, the answer to the first one arrives after the second was already shown, and Vanilla flashes that slot back until the second answer arrives.

With Steady inventory, while your inventory or a container is open, the slots changed by your clicks still on their way keep showing those clicks. Every other slot shows the server's answer at once, and so does any slot the server updates on its own: a totem that pops, armor that wears down, an item you pick up. Once every click has its answer, the server's last word is on screen; the moment the screen closes, it is all that is left. Nothing sent to the server changes.

### Hide recipe book

Off by default. Removes the green recipe book button and keeps the book shut in the inventory, the crafting table, the furnace, the smoker and the blast furnace, so a stray click can never open it and push the inventory aside. Your saved book setting is not touched and nothing is sent to the server: turn the option off and the book is back as you left it.

### Always-on fixes

These fix Minecraft bugs and have no switch:

- Double clicks no longer linger: a third quick click places the stack it collected, a place followed by a shift-click moves one stack, a drag started by a double click spreads the items, and a double click released over another slot does not collect there.
- A quick drag goes over every slot between two frames, also at few frames a second.
- A container closed while its last clicks were still on their way to the server leaves no items that are not there.
- Holding F or a number key over a slot swaps it once instead of back and forth at the key-repeat rate. The drop key still repeats.
- The inventory and drop keys bound to mouse buttons close containers and drop items as their keyboard bindings do.
- The player in the inventory moves as smoothly as in the world.
- A toggled sprint or sneak bound to a mouse button comes back after a screen closes.

### Reduce inventory visual motion

Reduces cosmetic motion: recipe-button bounce, item return motion, enchanting-book motion and custom background animation, which shows a static frame. Progress indicators, recipe choices and enchanted-item glint stay Vanilla's; Minecraft's accessibility settings already control glint speed and strength. It also turns off the Player Visibility pulse.

Versions before 1.0.12 called this option **Remove absolutely all inventory animations**; the saved setting carries over. It does not alter server logic, item ownership or container transactions.

### Measured

- **Response meter** shows in the corner of the HUD how long your last hotbar key took to reach the screen and the tick.
- **Tick shape monitor** counts, in the packets your client sends and whichever mod causes them, what a server can tell from Minecraft: a hotbar change after a click of the same tick, the same slot twice in a row and two placements in one tick. The first two must stay at 0.

## The order of the hotbar

Under **Hotbar**, **Which key wins**. Several hotbar keys can arrive in one tick, and only one slot can win:

| Order | Which slot wins | 9 and then 1 |
| --- | --- | --- |
| **Last key** (default) | The one you pressed last | 1 |
| **Vanilla** | The highest | 9 |
| **Lowest** | The lowest | 1 |

This changes the real slot, so a server sees another one than Minecraft would have sent: follow its rules, and choose **Vanilla** to keep Minecraft's order. With **Last key**, each click also goes with the item of its own key. A click can wait a tick; none is sent sooner and none is created.

## Customization

The colours are under **Colours**, the picture and the darkness under **Background**, and the tabs, tooltips and buttons under **Around it**. They go on every supported inventory and container screen.

The arrows under the picture, or the wheel over it, cycle through:

- Inventory.
- Single Chest.
- Double Chest.
- Barrel.
- Ender Chest.
- Other supported inventory-based containers.

All settings are located in the scrollable right column and apply to the player inventory and compatible generic containers.

### Changing the inventory frame

1. Find **Inventory frame**.
2. Choose a color from the palette.
3. Set **Opacity** from 0 to 255.

An opacity of **0** makes the frame layer transparent; **255** makes it fully visible.

### Changing slot frames

1. Find **Slot frames**.
2. Choose a color.
3. Adjust its opacity.

This layer changes the slot's appearance without recoloring the item model inside it.

### Inventory backdrop

**Darkness behind it**, under **Background**, controls the dark overlay rendered behind inventory screens. The world you are in shows behind the picture, as dark as it will be:

- **0** keeps the world behind the inventory clear.
- Higher values progressively darken the area outside the inventory.

### Resetting customization

**Reset** restores colors, opacity values, the texture source, and the custom background to their defaults.

### Tabs, tooltips and buttons

**Around it** carries the inventory's look to the parts around it.

- **Tabs:** **Match all** gives the creative tabs, recipe book tabs, scrollbars (with Fabric's page arrows) and effect panels the inventory's colour and background image. **Match colour** gives them only its colour, **Custom** a colour and opacity of your own, and **Vanilla** leaves them alone. A switch for each part decides which ones follow.
- **Item tooltips** (on by default): the box and frame behind item tooltips follow a customized inventory, or your own colours. Items with a tooltip style of their own keep it, and text colours never change, because they tell rarity and enchantments apart. **In every menu** also themes tooltips outside containers.
- **Menu buttons** (off by default): colours Minecraft's own buttons in every menu.

Container titles turn light by themselves when the panel behind them is dark.

## Custom backgrounds

Select **Choose file** under **Custom inventory background**. Before any file is imported, a mandatory crop screen opens with a **176:166** aspect ratio.

- Drag the image to position it.
- Use the zoom control to resize it.
- Select **Apply Crop** to process it.

### Formats and limits

| Type | Formats | Limits |
|---|---|---|
| Image | PNG, JPG, JPEG, BMP | Maximum 32 MB and 2048 px per dimension |
| Animation | GIF | Maximum 32 MB, 2048 px per dimension, and 100 frames |
| Video | MP4 or MOV with JCodec-compatible content | 1–10 seconds, minimum 176×166, maximum 64 MB and 2048 px |

Videos are decoded locally at 10 FPS and saved as a looping GIF. Files are not uploaded to an external service.

Imported backgrounds are stored in:

    config/kohs_inventory_tweaks/backgrounds/

The **Background opacity** slider affects only the custom background.

## GUI Scaler

GUI Scaler changes the player's inventory without changing Minecraft's global GUI scale or the HUD hotbar. It can apply the same scale to single chests, double chests, Shulker Boxes, barrels, and Ender Chests.

1. Open **Size**. The picture is your window in small, with the inventory as large in it as it will be.
2. Pull the corner of the inventory, or use the slider, between **65% and 315%**. A fresh installation and Reset start at **200%**.
3. **See it at real size** shows it over the world with a slider beside it.

**Use inventory scale for all containers** gives the supported containers the same size, and is on by default. With **Per-container scale profiles** each one has its own: choose it under the picture and pull its corner.

The inventory, slots, items, text, and player model scale as one unit while remaining in their vanilla-relative positions. The effective maximum is automatically reduced when the game window or recipe book does not leave enough space.

When the main scaler is disabled, the inventory and supported containers follow Minecraft's vanilla GUI scale again.

## Item Highlighter

### Adding an item

1. Open **Items**.
2. Touch an item of your inventory: it stands out at once and its colours come out beside it.
3. For an item you do not have on you, open **Every item in the game**, which has a search.
4. Touch an item of the list to change how it stands out, or to stop it.

Up to 256 different items can be stored.

### Colors

- **Slot background:** the color rendered behind the item.
- **Item border:** the outside border of the highlight.

The item's texture and model are not recolored.

### Hotbar

Enable **Hotbar** to display the configured highlight when the item appears in the HUD hotbar.

### Dynamic

With **Dynamic** enabled, matching items remain vanilla until the pointer is over one of them. Hovering one instance highlights every configured item with the same identifier; moving the pointer away immediately restores their vanilla appearance.

Detection uses the hovered slot calculated by Minecraft before slots are rendered, so it works in both previews and real inventories.

### Done, Reset, and Remove item

- **Done:** saves the item settings and returns to the selector.
- **Reset:** keeps the item but restores its colors and options.
- **Remove item:** removes that item from the highlighter.
- **Reset All:** removes the entire configured item list.

## Next Gen KoHs Inventories

These inventories move your slots around the screen. Before the first one is taken, a question reminds you that some servers may treat that as an unfair advantage and ban you for it, and that Cursor Landing and mods that center the mouse may not work correctly with them. Use them at your own risk.

They are under **Shape**, each one drawn small, and your inventory in the middle takes the one you choose.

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

Every style stays around the middle of the screen and has its own version in the Creative inventory, where the tabs and the scrollbar stay within reach. Styles with a recipe book open it beside the panel, as Vanilla does; the others keep it shut. When the window is too small for a style, the inventory stays Vanilla.

Only the screen changes. Each slot keeps its index, so the server receives exactly what a Vanilla inventory sends for the same clicks.

### Custom

Choose **Custom** and press **Edit layout**:

- Drag the hotbar to move it as one piece, and any other slot to move it alone. Hold **Shift** for the opposite.
- The player model and the status effects can be placed too. The effects are simulated in the editor, so you can place them without an active effect.
- **Snap** helps line pieces up as you drag them. A slot dropped on top of another goes back to where it was.
- **Reset** returns every piece to its starting place.

Each change is saved when you drop the piece. The GUI Scaler leaves a Custom layout at its size, so slots stay exactly where you put them.

### The Visor

The Visor draws only the outline of each slot, floating over the world. The **Opacity** of **Slot frames** in Customization fades the outlines, and they take your colours.

### Hotbar

**Hotbar** changes the one on the HUD, shown over the world you are in:

- **Hotbar:** Vanilla, Visor (a curved row of floating slots), Ghost (plain outlines), Split or Vertical.
- **Movement** (off by default): the hotbar leans and sways as you move, turn and fall.
- **Reactions** (off by default): it reacts to a popped totem, hearts lost or healed, low health, and hits taken or landed.
- **Bars** (on by default): health, armor, food and the XP bar move with the hotbar while Movement or Reactions is on. If another mod also moves these elements, it may cause crashes or instability; turning Bars back on shows that warning.

## Resource packs

Previews and items use the currently active resources:

- **Applied** loads the GUI supplied by the highest-priority active resource pack.
- **Vanilla** ignores pack replacements for the base inventory texture.
- KoHs Inventory Tweaks color layers and backgrounds are always applied over the selected base.
- Item Highlighter uses each item's active model and texture and modifies only the slot and highlight border.

After resource packs are reloaded, composed textures are invalidated and generated again.

## Player Visibility

Open **Players**. It makes normally visible players easier to pick out while your inventory is open:

- **Player tint** blends the chosen color into visible player models, with its own intensity and distance.
- **Silhouette glow** draws a soft glowing rim around each visible player's silhouette, with its own strength.
- **Soft player pulse** adds a slow pulse to both; Reduce inventory visual motion turns it off.

It shows the world you are in beside the inventory preview. The preview uses your current skin and equipment on a walking render without modifying the live entity.

The effect runs only while the player inventory is open and only outside its panel. The tint and the glow both use the ordinary depth test: blocks hide them exactly like the body, and Minecraft's through-wall glowing outline is never used. Nothing is sent to the server. Dependent settings remain hidden while Player Visibility is disabled; **Visible-player depth intensity** appears only after Player Visibility is enabled.

## Crystal Tweaks

[Crystal Tweaks](https://modrinth.com/mod/kohs-crystal-tweaks) is another KoHs mod, and it is optional: end crystals that always wait for the server, with your colours, glow, flash and sounds, and a practice world. Install it too, from 1.21.11 to 26.3, and the column on the left gets **Crystals**, which opens its own window. Only 2.0.0 had it in the jar; if you used that one, install it apart and your settings are kept.

## Saving and files

Every change is saved as you make it. The configuration files are:

    config/kohs_inventory_tweaks.json
    config/herzium.json

Before writing, the mod validates value ranges, item identifiers, file names, and coordinates. It writes a temporary JSON file first and then replaces the previous file atomically to reduce corruption risk.

To create a backup, copy the JSON file and this directory:

    config/kohs_inventory_tweaks/backgrounds/

## Troubleshooting

### The new version does not show up

Take the older jars out of the `mods` folder: KoHs Inventory Tweaks 1.x and Herzium. Mod Menu says which version is running.

### The inventory still waits for the tick

Open **Speed** after opening your inventory a few times: the line under **Super Fast Inventory** says what it waited for. When you leave a world, the log has the count of all of them.

### The cursor stays vanilla in a chest

Under **Pointer**, choose that container below the picture and check that **Its own landing point** is on. The chest and the double chest have a point each.

### A custom background cannot be imported

Check its format, file size, resolution, duration, and frame count against the limits above. Some MOV or MP4 files use codecs that JCodec cannot decode.

### The inventory cannot reach 315%

The upper limit adapts to the window to prevent slots or buttons from leaving the screen. A visible recipe book reduces the safe maximum further.

### Dynamic highlighting is not visible

Confirm that the item was added, **Dynamic** is enabled in its editor, and the pointer is over a slot containing that exact item.

### A Next Gen style looks like the Vanilla inventory

The window is too small for that style. Enlarge the window or lower Minecraft's GUI scale.

### Reporting a bug

Include the Minecraft version, Fabric Loader version, Fabric API version, mod list, active resource packs, and exact reproduction steps in [GitHub Issues](https://github.com/kerlycanelita/KoHs-Inventory-Tweaks/issues).

You can also ask for help in [Discord](https://discord.gg/9t2VxEF7UU).
