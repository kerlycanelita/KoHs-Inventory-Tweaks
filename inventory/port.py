"""The inventory for each Minecraft version, out of one tree.

    python inventory/port.py            # every version
    python inventory/port.py 26.3 26.4  # some

`inventory/src/client/java` is written for 26.1 and compiled as it is for 26.1, 26.1.1 and 26.1.2. The other versions
get a translated copy in `inventory/ported/<version>`: the same files through the rules below, and on top of them the
few that only that version can provide, which live in `inventory/overlay/<version>`. Never edit `ported` by hand: the
next run writes it again. A rule that no longer finds its line stops the run and names the file.

What a version of Minecraft already does by itself is in FIXED_BY_MINECRAFT: that version offers no option for it.
"""
from __future__ import annotations

import argparse
import re
import shutil
from pathlib import Path

HERE = Path(__file__).resolve().parent
JAVA = HERE / "src/client/java"
PKG = Path("dev/zymekoh/kohsinventorytweaks")
CONFIG = "kohs_inventory_tweaks.client.mixins.json"
TARGETS = ("1.21.11", "26.2", "26.3", "26.4")
# Read in each version's own code; docs/VANILLA-FIXES.md says where. compat/VanillaFixes carries the answers.
FIXED_BY_MINECRAFT = {
    "26.3": ("CENTERS_THE_POINTER", "QUEUES_THE_POINTER"),
    "26.4": ("CENTERS_THE_POINTER", "QUEUES_THE_POINTER", "SHORTCUTS_FOLLOW_THE_POINTER"),
}


def read(path: Path) -> tuple[str, bool]:
    raw = path.read_bytes().decode("utf-8")
    return raw.replace("\r\n", "\n"), "\r\n" in raw


def write(path: Path, text: str, crlf: bool) -> None:
    path.write_bytes((text.replace("\n", "\r\n") if crlf else text).encode("utf-8"))


def edit(path: Path, pairs) -> None:
    """Exact replacements that must each match once, so a moved line fails loudly."""
    text, crlf = read(path)
    for old, new in pairs:
        if text.count(old) != 1:
            raise SystemExit(f"{path.relative_to(HERE)}: expected one match for {old[:90]!r}, found {text.count(old)}")
        text = text.replace(old, new)
    write(path, text, crlf)


def remove_member(path: Path, start_marker: str) -> None:
    """Removes one annotated member, from its annotation to its closing brace."""
    text, crlf = read(path)
    if text.count(start_marker) != 1:
        raise SystemExit(f"{path.relative_to(HERE)}: expected one {start_marker[:80]!r}")
    start = text.index(start_marker)
    end = text.index("\n\t}\n", start) + len("\n\t}\n")
    head, tail = text[:start], text[end:].lstrip("\n")
    if tail.startswith("}"):
        # It was the last member: no blank line before the class closes.
        head = head.rstrip("\n") + "\n"
    write(path, head + tail, crlf)


def camel(name: str) -> str:
    head, *rest = name.lower().split("_")
    return head + "".join(part.capitalize() for part in rest)


def apply_rules(files, rules) -> int:
    changed = 0
    for java in files:
        text, crlf = read(java)
        new = text
        for pattern, replacement in rules:
            new = pattern.sub(replacement, new)
        if new != text:
            changed += 1
            write(java, new, crlf)
    return changed


# ---- 26.2: the screen belongs to Gui and the HUD to Hud ------------------------------------------------------------

# The owner must not follow a dot, or package names such as Fabric's client.screen.v1 would match.
OWNER = r"(?<![\w.])(minecraft|this\.minecraft|mc|client|Minecraft\.getInstance\(\))"
RULES_26_2 = [
    (re.compile(OWNER + r"\.setScreen\("), r"\1.gui.setScreen("),
    (re.compile(OWNER + r"\.screen\b(?!\()"), r"\1.gui.screen()"),
    (re.compile(OWNER + r"\.getOverlay\(\)"), r"\1.gui.overlay()"),
    (re.compile(OWNER + r"\.getToastManager\(\)"), r"\1.gui.toastManager()"),
    (re.compile(OWNER + r"\.gui\.getChat\(\)"), r"\1.gui.hud.getChat()"),
    (re.compile(OWNER + r"\.getMainRenderTarget\(\)"), r"\1.gameRenderer.mainRenderTarget()"),
    (re.compile(OWNER + r"\.isSingleplayer\(\)"), r"\1.hasSingleplayerServer()"),
    (re.compile(r"\.getMainCamera\(\)"), ".mainCamera()"),
    # The HUD's hidden flag moved from Options to Hud, behind a toggle.
    (re.compile(r"(\w+)\.options\.hideGui = (\w+);"), r"if (\1.gui.hud.isHidden() != \2) \1.gui.hud.toggle();"),
    (re.compile(r"(\w+)\.options\.hideGui\b"), r"\1.gui.hud.isHidden()"),
    # Entity type constants moved to EntityTypes; EntityType keeps the class itself.
    (re.compile(r"\bEntityType\.([A-Z][A-Z0-9_]+)\b"), r"EntityTypes.\1"),
    (re.compile(r"^import net\.minecraft\.world\.entity\.EntityType;$", re.M),
     "import net.minecraft.world.entity.EntityType;\nimport net.minecraft.world.entity.EntityTypes;"),
    # Coloured items became ColorCollections: Items.PURPLE_DYE is Items.DYE.purple().
    (re.compile(r"\bItems\.([A-Z_]+?)_(DYE|SHULKER_BOX)\b"),
     lambda m: f"Items.{'DYE' if m.group(2) == 'DYE' else 'DYED_SHULKER_BOX'}.{camel(m.group(1))}()"),
]

# ---- 26.3: SDL3 for GLFW, renderpearl for the render pipelines -----------------------------------------------------

# Key, button and action values come from InputConstants (SDL scancodes, buttons from 1, REPEAT = -1), so the code
# names them there instead of in GLFW.
RULES_26_3 = [
    (re.compile(r"\bcom\.mojang\.blaze3d\.pipeline\.RenderPipeline\b"), "com.mojang.renderpearl.api.pipeline.RenderPipeline"),
    (re.compile(r"Lcom/mojang/blaze3d/pipeline/RenderPipeline;"), "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;"),
    (re.compile(r"RenderSystem;pollEvents\(\)V"), "RenderSystem;pollEvents(Lcom/mojang/blaze3d/platform/SDLEventHandler;)V"),
    (re.compile(r"InputConstants\.Type\.KEYSYM\b"), "InputConstants.Type.KEYBOARD"),
    # Mouse buttons are SDL's (1 left, 2 middle, 3 right): checks name them instead of GLFW's 0 and 1.
    (re.compile(r"(\.button\(\)\s*(?:==|!=)\s*)0\b"), r"\1com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT"),
    (re.compile(r"(\.button\(\)\s*(?:==|!=)\s*)1\b"), r"\1com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT"),
    (re.compile(r"\.isMinimized\(\)"), ".isIconified()"),
    # Releasing the mouse is its own call now, without the GLFW cursor mode argument.
    (re.compile(r"\bgrabOrReleaseMouse\b"), "releaseMouse"),
    (re.compile(r"Lcom/mojang/blaze3d/platform/Window;IDD\)V"), "Lcom/mojang/blaze3d/platform/Window;DD)V"),
    (re.compile(r"^import org\.lwjgl\.glfw\.GLFW;$", re.M), "import com.mojang.blaze3d.platform.InputConstants;"),
    (re.compile(r"\bGLFW\.GLFW_(PRESS|RELEASE|REPEAT)\b"), r"InputConstants.\1"),
    (re.compile(r"\bGLFW\.GLFW_KEY_(UP|DOWN|LEFT|RIGHT|Y)\b"), r"InputConstants.KEY_\1"),
]

# ---- 1.21.11: the last version with GuiGraphics and render*/draw* names ---------------------------------------------

RENAMES_1_21_11 = {
    "GuiGraphicsExtractor": "GuiGraphics",
    "extractRenderStateWithTooltipAndSubtitles": "renderWithTooltipAndSubtitles",
    "extractRenderState": "render",
    "extractBackground": "renderBackground",
    "extractSlotHighlightBack": "renderSlotHighlightBack",
    "extractSlot": "renderSlot",
    "extractWidgetRenderState": "renderWidget",
    "extractEntityInInventoryFollowsMouse": "renderEntityInInventoryFollowsMouse",
    "extractContents": "renderContents",
    "extractTransparentBackground": "renderTransparentBackground",
    "extractSnapbackItem": "renderSnapbackItem",
    "extractTooltip": "renderTooltip",
    "extractScrollingStringOverContents": "renderScrollingStringOverContents",
    "extractItemHotbar": "renderItemHotbar",
    "extractHotbarAndDecorations": "renderHotbarAndDecorations",
    "extractTooltipBackground": "renderTooltipBackground",
    "extractDefaultSprite": "renderDefaultSprite",
    "extractLabels": "renderLabels",
    "LightCoordsUtil": "LightTexture",
    "ContainerInput": "ClickType",
    "afterExtract": "afterRender",
}
DRAW_CALLS_1_21_11 = {
    "text": "drawString",
    "centeredText": "drawCenteredString",
    "textWithWordWrap": "drawWordWrap",
    "outline": "renderOutline",
    "item": "renderItem",
    "itemDecorations": "renderItemDecorations",
    "entity": "submitEntityRenderState",
}
RULES_1_21_11 = [(re.compile(rf"\b{old}\b"), new) for old, new in RENAMES_1_21_11.items()]
RULES_1_21_11 += [(re.compile(rf"\bgraphics\.{old}\("), f"graphics.{new}(") for old, new in DRAW_CALLS_1_21_11.items()]
RULES_1_21_11 += [
    (re.compile(r"import net\.minecraft\.util\.LightTexture;"), "import net.minecraft.client.renderer.LightTexture;"),
    (re.compile(r"net/minecraft/client/renderer/state/gui/pip/"), "net/minecraft/client/gui/render/state/pip/"),
    (re.compile(r"net\.minecraft\.client\.renderer\.state\.gui\.pip\."), "net.minecraft.client.gui.render.state.pip."),
    (re.compile(r"\.containerInput\(\)"), ".clickType()"),
    (re.compile(r"\.resizeGui\(\)"), ".resizeDisplay()"),
    # A typed letter still carries its modifiers.
    (re.compile(r"new CharacterEvent\((\w+)\)"), r"new CharacterEvent(\1, 0)"),
]


def split_gui(pkg: Path, config: Path) -> None:
    """26.2 on: Minecraft#setScreen is Gui's, the HUD is Hud, containers lost the snapback, two states changed types."""
    mixins = pkg / "mixin"
    (mixins / "MinecraftScreenMixin.java").unlink()
    (mixins / "GuiMixin.java").unlink()
    edit(config, [
        ('    "MinecraftScreenMixin",\n', '    "GuiScreenMixin",\n'),
        ('    "GuiMixin",\n', '    "HudMixin",\n'),
    ])
    edit(mixins / "HotbarStyleMixin.java", [
        ("import net.minecraft.client.gui.Gui;\n", "import net.minecraft.client.gui.Hud;\n"),
        ("@Mixin(Gui.class)", "@Mixin(Hud.class)"),
    ])
    container = mixins / "AbstractContainerScreenMixin.java"
    remove_member(container, '\t@Inject(method = "extractSnapbackItem"')
    edit(container, [
        ("import dev.zymekoh.kohsinventorytweaks.render.InventoryAnimationController;\n", ""),
        ("@Mixin(AbstractContainerScreen.class)\n",
         "/** 26.2 has no snapback extraction, so there is no item-return motion to reduce here. */\n"
         "@Mixin(AbstractContainerScreen.class)\n"),
    ])
    scene = mixins / "ContainerSceneMixin.java"
    edit(scene, [
        ("GuiSkinRenderState;<init>(Lnet/minecraft/client/model/player/PlayerModel;",
         "GuiSkinRenderState;<init>(Lnet/minecraft/client/model/Model$Simple;"),
        ("GuiEntityRenderState;<init>(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;",
         "GuiEntityRenderState;<init>(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;"),
    ])
    remove_member(scene, '\t@ModifyArgs(method = "sign"')


def sdl(pkg: Path, config: Path) -> None:
    """26.3 on. Verified against the 26.3 client jar and LWJGL 3.4.3."""
    mixins = pkg / "mixin"
    edit(mixins / "MouseHandlerMixin.java", [
        ("args.set(2, target[0]);\n\t\targs.set(3, target[1]);", "args.set(1, target[0]);\n\t\targs.set(2, target[1]);"),
    ])
    # The totem animation is started by the local player now, not the game renderer.
    edit(mixins / "HotbarEventsMixin.java", [
        ("import net.minecraft.client.renderer.GameRenderer;\n", "import net.minecraft.client.player.LocalPlayer;\n"),
        ("@Mixin(GameRenderer.class)", "@Mixin(LocalPlayer.class)"),
    ])
    # What SDL does with the pointer is these versions' own (overlay): PointerDevice and the two mixins that feed it.
    edit(config, [('    "MouseHandlerMixin",\n', '    "MouseHandlerMixin",\n    "PointerQueueMixin",\n    "WindowEventMixin",\n')])
    # Who moves the pointer there: SDL, inside the window or on the whole screen, and the game's two calls for one.
    issues = pkg / "compat/CompatibilityIssueManager.java"
    edit(issues, [
        ('("org/lwjgl/glfw/GLFW".equals(owner) && "glfwSetCursorPos".equals(methodName))',
         '("org/lwjgl/sdl/SDLMouse".equals(owner) && methodName.startsWith("SDL_WarpMouse"))'),
        ("inputGrabMethod.equals(methodName)", '("grabMouse".equals(methodName) || "releaseMouse".equals(methodName))'),
        ("\t\tprivate final String inputGrabMethod = runtimeInputGrabMethod();\n", ""),
    ])
    remove_member(issues, "\tprivate static String runtimeInputGrabMethod() {")
    # No TinyFileDialogs: SDLDialog answers later, through SdlFileDialog; BenchFiles is these versions' own.
    edit(pkg / "screen/CompatibilityNoticeScreen.java", [("Util.getPlatform().openPath(", "com.mojang.blaze3d.Blaze3D.openPath(")])
    edit(pkg / "render/InventoryTextureManager.java", [
        ("minecraft.getVanillaPackResources().getResource(", "minecraft.getVanillaPackResources().fullResources().getResource("),
    ])
    edit(pkg / "render/BackFaceVertexConsumer.java", [
        ("\t\treturn this.delegate.setUv2(u, v);\n\t}\n",
         "\t\treturn this.delegate.setUv2(u, v);\n\t}\n\n\t@Override\n\tpublic VertexConsumer setUv3(final float u, final float v) {\n"
         "\t\treturn this.delegate.setUv3(u, v);\n\t}\n"),
    ])


def render_era(pkg: Path, config: Path) -> None:
    """1.21.11. Verified against its client jar and Fabric API 0.141.6. The complete GLFW poll ends in
    Window#updateDisplay (Minecraft#run has no pollEvents), there is no Window#isFocused or Camera#getFov,
    handleKeybinds drains no HUD toggle before the inventory, the container background is drawn in renderBg, and the
    picture-in-picture states live in gui.render.state.pip, built by GuiGraphics' submit*RenderState."""
    mixins = pkg / "mixin"
    (mixins / "MinecraftInputPollMixin.java").unlink()
    edit(config, [
        ('"compatibilityLevel": "JAVA_25"', '"compatibilityLevel": "JAVA_21"'),
        ('    "MinecraftInputPollMixin",\n', '    "WindowMixin",\n'),
    ])
    edit(pkg / "inventory/SuperFastInventoryController.java", [
        ("!minecraft.isWindowActive() || !minecraft.getWindow().isFocused() || ", "!minecraft.isWindowActive() || "),
    ])
    edit(pkg / "cursor/CursorLandingController.java", [
        ("\n\t\t\t&& minecraft.getWindow().isFocused() && !minecraft.getWindow().isMinimized();",
         "\n\t\t\t&& !minecraft.getWindow().isMinimized();"),
    ])
    edit(pkg / "KoHsInventoryTweaksClient.java", [
        (".registerReloadListener(", ".registerReloader("),
        ("import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;",
         "import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;"),
        ("LivingEntityRenderLayerRegistrationCallback.EVENT", "LivingEntityFeatureRendererRegistrationCallback.EVENT"),
    ])
    edit(pkg / "input/ConfigMenuKeyBinding.java", [
        ("import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;",
         "import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;"),
        ("KeyMappingHelper.registerKeyMapping(", "KeyBindingHelper.registerKeyBinding("),
    ])
    for name in ("render/VisiblePlayerBackdropController.java", "render/VisiblePlayerGlowController.java"):
        edit(pkg / name, [("Math.max(20.0F, camera.getFov())", "Math.max(20.0, minecraft.options.fov().get())")])
    edit(mixins / "ContainerSceneMixin.java", [
        ('@ModifyArgs(method = "skin"', '@ModifyArgs(method = "submitSkinRenderState"'),
        ('@ModifyArgs(method = "entity"', '@ModifyArgs(method = "submitEntityRenderState"'),
        ('@ModifyArgs(method = "book"', '@ModifyArgs(method = "submitBookModelRenderState"'),
        ('@ModifyArgs(method = "bannerPattern"', '@ModifyArgs(method = "submitBannerPatternRenderState"'),
        ('@ModifyArgs(method = "sign"', '@ModifyArgs(method = "submitSignRenderState"'),
    ])
    edit(mixins / "ContainerScreenMixin.java", [('method = "extractBackground",', 'method = "renderBg",')])
    # The Next Gen layouts hook the same background, and renderBg takes the partial tick
    # first: (GuiGraphics, float, int, int) where 26.x has (graphics, int, int, float).
    edit(mixins / "NextGenInventoryMixin.java", [
        ("\t\tfinal GuiGraphicsExtractor graphics,\n\t\tfinal int mouseX,\n\t\tfinal int mouseY,\n\t\tfinal float a,\n",
         "\t\tfinal GuiGraphicsExtractor graphics,\n\t\tfinal float a,\n\t\tfinal int mouseX,\n\t\tfinal int mouseY,\n"),
    ])
    apply_rules([mixins / "NextGenInventoryMixin.java", mixins / "NextGenCreativeMixin.java"],
                [(re.compile(r'method = "extractBackground"'), 'method = "renderBg"')])
    # Container titles: 1.21.11 draws text through drawString, which the Component overload reaches too.
    edit(mixins / "GuiGraphicsExtractorMixin.java", [
        ('method = "text(Lnet/minecraft/client/gui/Font;', 'method = "drawString(Lnet/minecraft/client/gui/Font;'),
    ])
    edit(mixins / "ContainerClickSentMixin.java", [('method = "handleContainerInput"', 'method = "handleInventoryMouseClick"')])
    edit(mixins / "InventoryScreenMixin.java", [
        ('method = "extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",', 'method = "renderBg",'),
    ])
    edit(pkg / "compat/CompatibilityIssueManager.java", [
        ('"net.minecraft.client.gui.screens.inventory.InventoryScreen#extractBackground -> "',
         '"net.minecraft.client.gui.screens.inventory.InventoryScreen#renderBg -> "'),
    ])


def port(version: str) -> None:
    out = HERE / "ported" / version
    if out.exists():
        shutil.rmtree(out)
    shutil.copytree(JAVA, out / "java")
    pkg = out / "java" / PKG
    config = out / CONFIG
    shutil.copy(HERE / "src/main/resources" / CONFIG, config)
    overlay = [HERE / "overlay" / version]
    if version == "26.4":
        overlay.insert(0, HERE / "overlay/26.3")
    kept = set()
    for folder in overlay:
        for source in folder.rglob("*.java"):
            name = source.relative_to(folder)
            (pkg / name).parent.mkdir(parents=True, exist_ok=True)
            kept.add(name)

    if version in ("26.2", "26.3", "26.4"):
        split_gui(pkg, config)
        if version != "26.2":
            sdl(pkg, config)
        files = list(pkg.rglob("*.java"))
        changed = apply_rules(files, RULES_26_2)
        if version != "26.2":
            apply_rules(files, RULES_26_3)
        if version == "26.4":
            import port_26_4
            changed += port_26_4.port(pkg, config)
    else:
        render_era(pkg, config)
        changed = apply_rules(list(pkg.rglob("*.java")), RULES_1_21_11)
        # InventoryScreen#extractRenderState(LivingEntity) already had that name in 1.21.11:
        # the render-era rename above must not reach it.
        edit(pkg / "mixin/InventoryModelMixin.java", [
            ('method = "render(Lnet/minecraft/world/entity/LivingEntity;)', 'method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)'),
        ])
        # The shield's texture got a folder of its own in 26.1.
        edit(pkg / "ui/ZItems.java", [('"entity/shield/shield_base_nopattern"', '"entity/shield_base_nopattern"')])
    fixed = FIXED_BY_MINECRAFT.get(version, ())
    if fixed:
        edit(pkg / "compat/VanillaFixes.java",
             [(f"boolean {name} = false;", f"boolean {name} = true;") for name in fixed]
             + [("these are the answers of 26.1.", f"these are the answers of {version}.")])
    # The version's own files last, as they are: no rule touches them.
    for folder in overlay:
        for source in folder.rglob("*.java"):
            shutil.copy(source, pkg / source.relative_to(folder))
    print(f"{version}: {len(list(pkg.rglob('*.java')))} files, {changed} translated, {len(kept)} its own")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("versions", nargs="*", choices=(*TARGETS, []), default=[])
    arguments = parser.parse_args()
    for version in arguments.versions or TARGETS:
        port(version)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
