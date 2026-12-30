# What Minecraft already does, version by version

The mod only keeps a fix where that version of Minecraft still needs it. Each line below was read in the code of the
version it names, from 1.21.11 to 26.4.1; where the game does it by itself, that build has no switch for it.
The answers live in `FIXED_BY_MINECRAFT` (`inventory/port.py`), which writes `compat/VanillaFixes` for each version.

## Gone from the newer versions

| Fix | Needed in | Why it is not in the rest |
| --- | --- | --- |
| Centered Mouse Fix | 1.21.11 to 26.2 | `releaseMouse` asks for the middle of the window while GLFW still has the pointer captured, and GLFW then returns it to where it was captured. From 26.3 Minecraft uses SDL3 and `setScreen` ends by reading where the pointer really is (`resyncMousePosition`), so it centres by itself. There the mod only checks, without a switch: a pointer the system did not move is asked for again, and movements older than the window are dropped. |
| Shortcuts where the pointer is | 1.21.11 to 26.3 | A number key, the offhand key and the drop key act on `hoveredSlot`, which is only set while a frame is drawn: after a fast movement it is the slot of the frame before. In 26.4 every slot is a widget and the key asks for the one under the pointer when it is pressed. |

## Still needed everywhere, 26.4.1 included

| Fix | What Minecraft does |
| --- | --- |
| Hotbar preview, item name and hand | The hotbar keys are read once a tick, so what they change is seen up to 50 ms later. |
| Hotbar order | Of several hotbar keys in one tick the highest slot wins, whichever was pressed last. |
| Offhand swap preview | The swap is drawn when the server answers: a round trip later. |
| First hit after a window | `missTime` is 10000 while a window is open, and only a tick that finds the attack key up clears it: a hit in the first tick is lost, and so is everything after it while the button stays down. |
| Smooth attack indicator | The indicator is worked out once a tick and jumps twenty times a second. |
| Super Fast Inventory | The inventory key is read once a tick too. |
| Steady inventory | The server answers each click with the whole inventory, and an older answer draws the item back in its slot for a moment. |
| Double clicks | MC-303393, MC-306262, MC-301852, MC-311852 and MC-312333. |
| Inventory and drop keys on a mouse button | MC-577: neither works inside a container. |
| A swap key held down | Each repeat of the keyboard swaps the item again, about thirty times a second. |
| Toggled sprint and sneak on a mouse button | MC-308595: a window forgets them. |
| The figure of the inventory | MC-265935: it moves at 20 frames a second. |
| Fast drags | The pointer is read once a frame, so a drag at few frames a second jumps over slots. |
| Clicks of a container that is already closed | The server's answers name a container that is not open any more and are thrown away. What they said about your own slots goes with them, and the item stays where the client guessed: a ghost, until something touches that slot. |

## Looked at and left alone

| Where | Why |
| --- | --- |
| Pick block | The server decides which slot it lands in; showing a guess would show something that is not true. |
| Inventory packets | They are handled on every frame already: nothing waits for a tick. |
| A chest that opens as you close your inventory | Closing the inventory tells the server to close whatever is open, and with ping that can be the chest it has just opened for you. The chest on your screen is then dead: the server answers none of its clicks, and silence is also what it says to a right one, so nothing can tell the two apart. No item is lost: the slots show the truth again as soon as something touches them. |
| Placing and breaking | A block or a crystal drawn before the server has it is a ghost. |
