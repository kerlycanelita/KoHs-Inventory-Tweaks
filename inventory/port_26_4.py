"""26.4 and 26.4.1, after the rules of 26.2 and 26.3 (`port.py` calls this). Verified against the 26.4 client jar.

What changed there: whatever is drawn asks the graphics for the pointer instead of being told; every container slot is
a widget; interface pipelines are `GuiPipeline`; `DynamicTexture`, `Mth.clamp` and `MouseHandler.xpos()` are gone; the
Creative inventory opens as its own screen. The stand-ins (`Clamp`, `LiveTexture`, `UiSound`) are the ones the rest of
Herzium uses, in `version/official26/src/26.4`. Whole hooks that moved live in `overlay/26.4`.
"""
from __future__ import annotations

import re
from pathlib import Path

COMPAT = "dev.zymekoh.herzium.compat"

DRAWN = re.compile(
    r"^(\t+)(public|protected) void (extract\w+)\(\s*final GuiGraphicsExtractor (\w+),\s*final int (\w+),\s*final int (\w+),\s*"
    r"final float (\w+)\s*\) \{\n", re.M)


def drawn(match: re.Match) -> str:
    """A drawing override: the pointer and the partial tick come out of the graphics, under the names the body uses."""
    tab, access, name, graphics, x, y, partial = match.groups()
    return (f"{tab}{access} void {name}(final GuiGraphicsExtractor {graphics}) {{\n"
            f"{tab}\tfinal int {x} = {graphics}.mouseX();\n{tab}\tfinal int {y} = {graphics}.mouseY();\n"
            f"{tab}\tfinal float {partial} = {graphics}.partialTicks();\n")


RULES = [
    (DRAWN, drawn),
    (re.compile(r"\bsuper\.(extract\w+)\((\w+), mouseX, mouseY, \w+\);"), r"super.\1(\2);"),
    # Interface pipelines are a type of their own.
    (re.compile(r"^import com\.mojang\.renderpearl\.api\.pipeline\.RenderPipeline;$", re.M), "import net.minecraft.client.gui.GuiPipeline;"),
    (re.compile(r"^import net\.minecraft\.client\.renderer\.RenderPipelines;$", re.M), "import net.minecraft.client.gui.GuiPipeline;"),
    (re.compile(r"\bcom\.mojang\.renderpearl\.api\.pipeline\.RenderPipeline\b"), "net.minecraft.client.gui.GuiPipeline"),
    (re.compile(r"Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;"), "Lnet/minecraft/client/gui/GuiPipeline;"),
    (re.compile(r"\bRenderPipelines\.GUI_TEXTURED\b"), "GuiPipeline.TEXTURED"),
    (re.compile(r"(?<![\w.])RenderPipeline (pipeline)\b"), r"GuiPipeline \1"),
    # Pictures made in code.
    (re.compile(r"^import net\.minecraft\.client\.renderer\.texture\.DynamicTexture;$", re.M), f"import {COMPAT}.LiveTexture;"),
    (re.compile(r"\bDynamicTexture\b"), "LiveTexture"),
    (re.compile(r"(?:\b[Mm]inecraft|this\.minecraft|Minecraft\.getInstance\(\))\.getTextureManager\(\)\.(register|release)\("), r"LiveTexture.\1("),
    # Small ones.
    (re.compile(r"\bMth\.clamp\("), f"{COMPAT}.Clamp.clamp("),
    (re.compile(r"\bSimpleSoundInstance\.forUI\("), f"{COMPAT}.UiSound.forUI("),
    (re.compile(r"\.isHoveredOrFocused\(\)"), ".isHighlighted()"),
    (re.compile(r"\bwidget\.visible\b"), "widget.isVisible()"),
]


def tidy_imports(text: str) -> str:
    """Two old names that became one leave its import twice."""
    seen, lines = set(), []
    for line in text.split("\n"):
        if line.startswith("import ") and line in seen:
            continue
        if line.startswith("import "):
            seen.add(line)
        lines.append(line)
    return "\n".join(lines)


def port(pkg: Path, config: Path) -> int:
    from port import apply_rules, edit, read, write

    mixins = pkg / "mixin"
    gone = {
        # The screen looks for its slot when the key arrives: nothing is left to refresh.
        "mixin/InventorySlotInputMixin.java", "inventory/SlotTargeting.java",
        # The recipe book's tabs are ordinary item tabs (ItemTabButtonMixin).
        "mixin/RecipeBookTabButtonMixin.java",
    }
    for name in gone:
        (pkg / name).unlink()
    edit(config, [
        ('    "InventorySlotInputMixin",\n', ""),
        ('    "RecipeBookTabButtonMixin",\n', '    "ItemTabButtonMixin",\n    "ScaledPointerMixin",\n    "SlotWidgetMixin",\n    "TabBarMixin",\n    "TooltipHolderMixin",\n'),
    ])

    # While a question waits, nothing under it answers the pointer.
    edit(pkg / "screen/BenchScreen.java", [
        ("\t\tsuper.extractRenderState(graphics, handX, handY, a);\n",
         "\t\tif (this.question == null) {\n\t\t\tsuper.extractRenderState(graphics);\n\t\t} else {\n"
         "\t\t\tgraphics.extractWithoutMouse(() -> super.extractRenderState(graphics));\n\t\t}\n"),
    ])
    # InventoryScreen no longer hands a player with infinite materials on to the Creative screen while it opens.
    edit(pkg / "inventory/SuperFastInventoryController.java", [
        ("\t\tminecraft.gui.setScreen(new InventoryScreen(minecraft.player));\n",
         "\t\tif (minecraft.player.hasInfiniteMaterials()) {\n"
         "\t\t\tminecraft.gui.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(\n"
         "\t\t\t\tminecraft.player, minecraft.player.connection.enabledFeatures(), minecraft.options.operatorItemsTab().get()));\n"
         "\t\t} else {\n\t\t\tminecraft.gui.setScreen(new InventoryScreen(minecraft.player));\n\t\t}\n"),
    ])
    # The inventory tab keeps no slots for the crafting grid it does not show.
    edit(pkg / "inventory/NextGenCreative.java", [
        ("\t/** The first slot of the inventory tab that shows: the crafting grid's five come before it, out of sight. */\n\tprivate static final int BAG = 5;\n",
         "\t/** The first slot of the inventory tab: 26.4 makes none for the crafting grid, which it does not show. */\n\tprivate static final int BAG = 0;\n"),
    ])
    edit(pkg / "inventory/InventoryGuiScaler.java", [
        ("\tpublic static MouseButtonEvent toInventoryEvent(\n",
         "\t/** The surface pixel under the live pointer, for the pass being drawn. */\n"
         "\tpublic static int pointerX(final int rendered) {\n"
         "\t\tMinecraft minecraft = Minecraft.getInstance();\n"
         "\t\treturn toInventoryPixel(rendered, minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()),\n"
         "\t\t\tMath.round(surfaceCenterX * 2.0F), activeSurfaceScale());\n\t}\n\n"
         "\tpublic static int pointerY(final int rendered) {\n"
         "\t\tMinecraft minecraft = Minecraft.getInstance();\n"
         "\t\treturn toInventoryPixel(rendered, minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()),\n"
         "\t\t\tMath.round(surfaceCenterY * 2.0F), activeSurfaceScale());\n\t}\n\n"
         "\tpublic static MouseButtonEvent toInventoryEvent(\n"),
    ])

    # ---- hooks whose method kept its place and lost the pointer from its arguments
    edit(mixins / "ScreenBackgroundMixin.java", [
        ("\tprivate void kohsInventoryTweaks$resetScaledSurfaceDepth(\n\t\tfinal GuiGraphicsExtractor graphics,\n\t\tfinal int mouseX,\n\t\tfinal int mouseY,\n\t\tfinal float a,\n",
         "\tprivate void kohsInventoryTweaks$resetScaledSurfaceDepth(\n\t\tfinal GuiGraphicsExtractor graphics,\n"),
        ("\tprivate void kohsInventoryTweaks$drawMascot(\n\t\tfinal GuiGraphicsExtractor graphics,\n\t\tfinal int mouseX,\n\t\tfinal int mouseY,\n\t\tfinal float a,\n",
         "\tprivate void kohsInventoryTweaks$drawMascot(\n\t\tfinal GuiGraphicsExtractor graphics,\n"),
        ("Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", "Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
        ("ZMascot.extract((Screen) (Object) this, graphics, mouseX, mouseY);", "ZMascot.extract((Screen) (Object) this, graphics, graphics.mouseX(), graphics.mouseY());"),
    ])
    edit(mixins / "InventoryScreenMixin.java", [
        ("extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", "extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
    ])
    edit(mixins / "EffectsPlacementMixin.java", [
        ("final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final Operation<Void> original", "final GuiGraphicsExtractor graphics, final Operation<Void> original"),
        ("original.call(graphics, mouseX, mouseY)", "original.call(graphics)"),
    ])
    edit(mixins / "RecipeButtonMixin.java", [
        ('method = "extractWidgetRenderState"', 'method = "extractContents"'),
        ("\t\tfinal int mouseX,\n\t\tfinal int mouseY,\n\t\tfinal float partialTick,\n", ""),
    ])
    text, crlf = read(mixins / "HotbarStyleMixin.java")
    for old, new in (("\t\tfinal DeltaTracker deltaTracker,\n", ""), ("int y, DeltaTracker deltaTracker, Player", "int y, Player"),
                     ("original.call(graphics, deltaTracker)", "original.call(graphics)"), ("x, y, deltaTracker, player", "x, y, player"),
                     ("import net.minecraft.client.DeltaTracker;\n", "")):
        if old not in text:
            raise SystemExit(f"HotbarStyleMixin.java: {old!r} is gone")
        text = text.replace(old, new)
    write(mixins / "HotbarStyleMixin.java", text, crlf)
    edit(mixins / "ContainerMouseKeysMixin.java", [
        ("AbstractContainerScreen;checkHotbarMouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;)V", "AbstractContainerScreen;checkHotbarSwap(Ljava/util/function/Predicate;)Z"),
    ])
    # The figure is drawn by a widget class of its own.
    edit(mixins / "InventoryModelMixin.java", [
        ("import net.minecraft.client.gui.screens.inventory.InventoryScreen;", "import net.minecraft.client.gui.screens.social.EntityPortraitWidget;"),
        ("@Mixin(InventoryScreen.class)", "@Mixin(EntityPortraitWidget.class)"),
        ("extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)", "extractRenderState(Lnet/minecraft/world/entity/Entity;)"),
    ])
    # Every tooltip goes through the longer of the two methods with this name.
    text, crlf = read(mixins / "GuiGraphicsExtractorMixin.java")
    if text.count('method = "setTooltipForNextFrameInternal"') != 2:
        raise SystemExit("GuiGraphicsExtractorMixin.java: the tooltip hooks moved")
    write(mixins / "GuiGraphicsExtractorMixin.java", text.replace(
        'method = "setTooltipForNextFrameInternal"',
        'method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/'
        'inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZI)V"'), crlf)

    files = list(pkg.rglob("*.java"))
    changed = apply_rules(files, RULES)
    for java in files:
        text, crlf = read(java)
        tidy = tidy_imports(text)
        if tidy != text:
            write(java, tidy, crlf)
    return changed
