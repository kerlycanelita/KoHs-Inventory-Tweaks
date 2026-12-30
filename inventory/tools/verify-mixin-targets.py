#!/usr/bin/env python3
"""Verify every mixin reference of a KoHs Inventory Tweaks source tree.

Minecraft 26.x ships deobfuscated, so a mixin target name in the source is the
exact name the client looks up at runtime. That makes it possible to prove,
before launching the game, that no @Mixin target class, injected method,
@Accessor field, @Invoker method or INVOKE injection point is missing - the
failure mode that produced the 26.2 startup crash fixed in 1.0.5.

Usage:
    python tools/verify-mixin-targets.py [--source-root .] [--minecraft-jar <path>]

The Minecraft jar defaults to the Loom cache entry for the `minecraft_version`
declared in the tree's gradle.properties.
"""

from __future__ import annotations

import argparse
import os
import re
import subprocess
import sys
import zipfile
from pathlib import Path

MIXIN_ANNOTATION = re.compile(r"@Mixin\s*\((?P<body>.*?)\)\s*(?:public|abstract|final|@|class|interface)", re.S)
CLASS_LITERAL = re.compile(r"([A-Za-z_][\w.]*)\.class")
TARGETS_LITERAL = re.compile(r"targets\s*=\s*\"([^\"]+)\"")
METHOD_REFERENCE = re.compile(r"method\s*=\s*(\{[^}]*\}|\"[^\"]*\")", re.S)
INJECTOR = re.compile(r"@(Inject|Redirect|ModifyArg|ModifyArgs|ModifyVariable|ModifyConstant|ModifyExpressionValue|ModifyReturnValue|WrapOperation|WrapWithCondition|WrapMethod)\s*\(")
INVOKE_ANNOTATION = re.compile(r'target\s*=\s*"L([^;]+);([^("]+)(\([^"]*)"')
STRING_LITERAL = re.compile(r"\"([^\"]*)\"")
ACCESSOR = re.compile(r"@Accessor\s*\(\s*\"([^\"]+)\"\s*\)")
INVOKER = re.compile(r"@Invoker\s*\(\s*\"([^\"]+)\"\s*\)")
INVOKE_TARGET = re.compile(r"target\s*=\s*\"L([^;]+);([^(\"]+)\(")
IMPORT = re.compile(r"^import\s+(?:static\s+)?([\w.]+);", re.M)


class JarIndex:
    """Method and field names of every class inside the given Minecraft jars."""

    def __init__(self, jars: list[Path]) -> None:
        self.jars = jars
        self.classpath = os.pathsep.join(str(jar) for jar in jars)
        self.classes: set[str] = set()
        for jar in jars:
            with zipfile.ZipFile(jar) as archive:
                self.classes |= {
                    name[:-6].replace("/", ".")
                    for name in archive.namelist()
                    if name.endswith(".class")
                }
        self._members: dict[str, set[str]] = {}
        self._bodies: dict[str, dict[str, str]] = {}
        self._javap_cache: dict[str, str] = {}
        self._arities: dict[str, dict[str, set[int]]] = {}

    def has_class(self, binary_name: str) -> bool:
        return binary_name in self.classes

    def members(self, binary_name: str) -> set[str]:
        cached = self._members.get(binary_name)
        if cached is not None:
            return cached
        names: set[str] = set()
        for owner in self._hierarchy(binary_name):
            names |= self._declared(owner)
        self._members[binary_name] = names
        return names

    def _hierarchy(self, binary_name: str) -> list[str]:
        chain = [binary_name]
        seen = {binary_name}
        index = 0
        while index < len(chain):
            for parent in self._supertypes(chain[index]):
                if parent in self.classes and parent not in seen:
                    seen.add(parent)
                    chain.append(parent)
            index += 1
        return chain

    def method_arities(self, binary_name: str, method_name: str) -> set[int]:
        """Parameter counts of every overload of that name, across the hierarchy."""
        table = self._arities.get(binary_name)
        if table is not None and method_name in table:
            return table[method_name]
        counts: set[int] = set()
        for owner in self._hierarchy(binary_name):
            for declaration in self._declarations(owner):
                if "(" not in declaration:
                    continue
                head, _, tail = declaration.partition("(")
                if head.split()[-1].rsplit(".", 1)[-1] != method_name:
                    continue
                params = tail.rsplit(")", 1)[0].strip()
                counts.add(0 if not params else len(split_arguments(params)))
        self._arities.setdefault(binary_name, {})[method_name] = counts
        return counts

    def method_bodies(self, binary_name: str, method_name: str) -> str:
        """Disassembled bytecode of every method of that name, concatenated."""
        cached = self._bodies.get(binary_name)
        if cached is None:
            cached = self._disassemble(binary_name)
            self._bodies[binary_name] = cached
        return cached.get(method_name, "")

    def _disassemble(self, binary_name: str) -> dict[str, str]:
        result = subprocess.run(
            ["javap", "-c", "-p", "-cp", self.classpath, binary_name],
            capture_output=True,
            text=True,
        )
        bodies: dict[str, list[str]] = {}
        current = None
        declaration = ""
        for line in result.stdout.splitlines():
            if line.startswith("  ") and not line.startswith("    "):
                declaration = line.strip()
            elif declaration and not line.startswith("    Code:"):
                declaration += line.strip()

            if declaration and declaration.endswith(";"):
                if "(" in declaration:
                    signature = declaration.split("(", 1)[0]
                    member = signature.split()[-1]
                    current = "<init>" if member == binary_name else member.rsplit(".", 1)[-1]
                    bodies.setdefault(current, [])
                else:
                    current = None
                declaration = ""
            elif current is not None and not declaration:
                bodies[current].append(line)
        return {name: chr(10).join(lines) for name, lines in bodies.items()}

    def _javap(self, binary_name: str) -> str:
        cached = self._javap_cache.get(binary_name)
        if cached is not None:
            return cached
        result = subprocess.run(
            ["javap", "-p", "-cp", self.classpath, binary_name],
            capture_output=True,
            text=True,
        )
        output = result.stdout if result.returncode == 0 else ""
        self._javap_cache[binary_name] = output
        return output

    def _declarations(self, binary_name: str) -> list[str]:
        result: list[str] = []
        declaration = ""
        for raw_line in self._javap(binary_name).splitlines():
            stripped = raw_line.strip()
            if not declaration:
                if not raw_line.startswith("  ") or raw_line.startswith("    "):
                    continue
                declaration = stripped
            else:
                declaration += stripped
            if declaration.endswith(";"):
                result.append(declaration[:-1])
                declaration = ""
        return result

    def _declared(self, binary_name: str) -> set[str]:
        names: set[str] = set()
        declaration = ""
        for raw_line in self._javap(binary_name).splitlines():
            stripped = raw_line.strip()
            if not declaration:
                if not raw_line.startswith("  ") or raw_line.startswith("    "):
                    continue
                declaration = stripped
            else:
                declaration += stripped
            if not declaration.endswith(";"):
                continue
            line = declaration[:-1]
            declaration = ""
            if "(" in line:
                signature = line.split("(", 1)[0]
                member = signature.split()[-1]
                names.add("<init>" if member == binary_name else member.rsplit(".", 1)[-1])
            else:
                parts = line.split()
                if parts:
                    names.add(parts[-1])
        return names

    @staticmethod
    def _without_type_arguments(header: str) -> str:
        """Drops every <...> group, nesting included.

        A generic parameter list carries its own bounds, so `class Foo<R extends
        Runnable> extends Bar<R>` contains the word `extends` twice. Splitting the
        raw header on the first one reads `Runnable` as the superclass and loses
        the real chain, which made inherited members look absent.
        """
        result = []
        depth = 0
        for character in header:
            if character == "<":
                depth += 1
            elif character == ">":
                depth = max(0, depth - 1)
            elif depth == 0:
                result.append(character)
        return "".join(result)

    def _supertypes(self, binary_name: str) -> list[str]:
        header = ""
        for line in self._javap(binary_name).splitlines():
            if "class " in line or "interface " in line:
                header = self._without_type_arguments(line)
                break
        parents: list[str] = []
        # Matched instead of split on the keyword: `extends A implements B` would
        # otherwise yield the single token `A implements B`, and the chain stopped
        # at the first class with both clauses.
        for keyword in ("extends", "implements"):
            match = re.search(keyword + r"\s+(?P<names>[\w.$]+(?:\s*,\s*[\w.$]+)*)", header)
            if match:
                parents += [name.strip() for name in match.group("names").split(",")]
        return parents


def split_arguments(params: str) -> list[str]:
    """Splits a javap parameter list on the commas that separate arguments."""
    parts: list[str] = []
    depth = 0
    current = ""
    for character in params:
        if character == "<":
            depth += 1
        elif character == ">":
            depth -= 1
        if character == "," and depth == 0:
            parts.append(current)
            current = ""
        else:
            current += character
    if current.strip():
        parts.append(current)
    return parts


def inject_signatures(source: str) -> list[tuple[list[str], int, int]]:
    """Each @Inject handler as (target method names, its arity, source line).

    Mixin accepts a handler that takes either none of the target's parameters or
    all of them, plus the callback. A handler that takes some other number is
    refused at class load, which crashes the game on the first screen that loads
    the target -- not at build time, and not on a boot that never opens it.
    """
    results: list[tuple[list[str], int, int]] = []
    for match in re.finditer(r"@Inject\s*\(", source):
        depth = 0
        end = match.end() - 1
        for index in range(match.end() - 1, len(source)):
            if source[index] == "(":
                depth += 1
            elif source[index] == ")":
                depth -= 1
                if depth == 0:
                    end = index
                    break
        annotation = source[match.end():end]
        if "locals" in annotation:
            # LOCALS capture legitimately appends further parameters.
            continue
        names = [literal.split("(", 1)[0] for literal in STRING_LITERAL.findall(annotation)]
        names = [n for n in names if n and not n.startswith("L")]
        if not names:
            continue
        head = source.find("(", end + 1)
        if head < 0:
            continue
        depth = 0
        tail = head
        for index in range(head, len(source)):
            if source[index] == "(":
                depth += 1
            elif source[index] == ")":
                depth -= 1
                if depth == 0:
                    tail = index
                    break
        params = source[head + 1:tail].strip()
        arity = 0
        for argument in (split_arguments(params) if params else []):
            if re.search(r"@(Local|Share|Cancellable)\b", argument):
                # MixinExtras hands these over by itself; they are no part of the target's parameters.
                continue
            kind = argument.replace("final ", "").strip().split()[0]
            if not kind.startswith("CallbackInfo"):
                arity += 1
        results.append((names, arity, source.count(chr(10), 0, match.start()) + 1))
    return results


def resolve_imports(source: str) -> dict[str, str]:
    resolved = {}
    for fqn in IMPORT.findall(source):
        resolved[fqn.rsplit(".", 1)[-1]] = fqn
    return resolved


def resolve_class(name: str, imports: dict[str, str]) -> str:
    """An imported class, or a class nested in one ("Outer.Inner" is "pkg.Outer$Inner")."""
    first, _, rest = name.partition(".")
    if first not in imports:
        return name
    return imports[first] + ("$" + rest.replace(".", "$") if rest else "")


def mixin_targets(source: str) -> list[str]:
    match = MIXIN_ANNOTATION.search(source)
    if not match:
        return []
    body = match.group("body")
    imports = resolve_imports(source)
    targets = [resolve_class(name, imports) for name in CLASS_LITERAL.findall(body)]
    targets += TARGETS_LITERAL.findall(body)
    return targets


def injector_blocks(source: str) -> list[tuple[list[str], list[tuple[str, str, str]]]]:
    """Pairs each injector's target methods with its INVOKE injection points."""
    blocks: list[tuple[list[str], list[tuple[str, str, str]]]] = []
    for match in INJECTOR.finditer(source):
        depth = 0
        end = match.end() - 1
        for index in range(match.end() - 1, len(source)):
            character = source[index]
            if character == "(":
                depth += 1
            elif character == ")":
                depth -= 1
                if depth == 0:
                    end = index
                    break
        body = source[match.end():end]
        methods = []
        for raw in METHOD_REFERENCE.findall(body):
            methods += [literal.split("(", 1)[0] for literal in STRING_LITERAL.findall(raw)]
        invocations = [
            (owner.replace("/", "."), member, arguments)
            for owner, member, arguments in INVOKE_ANNOTATION.findall(body)
        ]
        if methods and invocations:
            blocks.append((methods, invocations))
    return blocks


def referenced_methods(source: str) -> list[str]:
    names: list[str] = []
    for raw in METHOD_REFERENCE.findall(source):
        for literal in STRING_LITERAL.findall(raw):
            names.append(literal.split("(", 1)[0])
    names += ACCESSOR.findall(source)
    names += INVOKER.findall(source)
    return names


def verify(source_root: Path, jars: list[Path], mixin_dir: Path | None = None) -> int:
    index = JarIndex(jars)
    explicit = mixin_dir is not None
    mixin_dir = mixin_dir or source_root / "src/client/java/dev/zymekoh/kohsinventorytweaks/mixin"
    if not mixin_dir.is_dir() and explicit:
        print(f"no mixin package at {mixin_dir}", file=sys.stderr)
        return 2
    if not mixin_dir.is_dir():
        # An overlay tree carries only metadata and compiles another tree's client
        # sources, so the mixins to check are the ones its build script points at.
        build_script = source_root / "build.gradle"
        upstream = None
        if build_script.is_file():
            match = re.search(r"java\.setSrcDirs\(\['([^']+)'\]\)", build_script.read_text(encoding="utf-8"))
            if match:
                upstream = (source_root / match.group(1)).resolve()
        if upstream is None or not upstream.is_dir():
            print(f"no mixin package under {mixin_dir}", file=sys.stderr)
            return 2
        print(f"sources: {upstream} (overlay)")
        mixin_dir = upstream / "dev/zymekoh/kohsinventorytweaks/mixin"

    failures: list[str] = []
    checked_methods = 0
    checked_signatures = 0
    checked_invocations = 0
    for path in sorted(mixin_dir.glob("*.java")):
        source = path.read_text(encoding="utf-8")
        if "implements IMixinConfigPlugin" in source:
            continue
        if "@Pseudo" in source:
            print(f"  skip  {path.name} (@Pseudo, foreign target)")
            continue

        targets = mixin_targets(source)
        if not targets:
            failures.append(f"{path.name}: no @Mixin target found")
            continue

        missing_target = [name for name in targets if not index.has_class(name)]
        if missing_target:
            failures.append(f"{path.name}: missing target class {missing_target}")
            continue

        available: set[str] = set()
        for target in targets:
            available |= index.members(target)

        for method in referenced_methods(source):
            checked_methods += 1
            if method not in available:
                failures.append(f"{path.name}: {targets} has no member '{method}'")

        for names, arity, line in inject_signatures(source):
            if arity == 0:
                # Taking none of the target's parameters is always allowed.
                continue
            checked_signatures += 1
            for target in targets:
                arities = set()
                for name in names:
                    arities |= index.method_arities(target, name)
                if arities and arity not in arities:
                    failures.append(
                        f"{path.name}:{line}: @Inject into {names} takes {arity} parameter(s) "
                        f"but the target takes {sorted(arities)}"
                    )

        for methods, invocations in injector_blocks(source):
            for owner_name, member, arguments in invocations:
                checked_invocations += 1
                if owner_name.startswith("java."):
                    # The JDK is in none of the jars; what matters is that the method calls it.
                    call = f"{owner_name.replace('.', '/')}.{member}:{arguments}"
                    if not any(call in index.method_bodies(target, host) for target in targets for host in methods):
                        failures.append(f"{path.name}: {methods} never calls {owner_name}.{member}")
                    continue
                if not index.has_class(owner_name):
                    failures.append(f"{path.name}: INVOKE owner {owner_name} is missing")
                    continue
                if member not in index.members(owner_name):
                    failures.append(f"{path.name}: {owner_name} has no method '{member}'")
                    continue
                # The call has to exist inside the very method being injected into,
                # otherwise Mixin refuses to apply the injector at load time.
                # javap quotes JVM special method names such as "<init>".
                disassembled_member = f'"{member}"' if member.startswith("<") else member
                qualified = f"{owner_name.rsplit('.', 1)[-1]}.{disassembled_member}:{arguments}"
                plain = f"Method {disassembled_member}:{arguments}"
                found = False
                for target in targets:
                    for host in methods:
                        body = index.method_bodies(target, host)
                        if qualified in body or plain in body:
                            found = True
                            break
                    if found:
                        break
                if not found:
                    failures.append(
                        f"{path.name}: {methods} never calls {owner_name}.{member}"
                    )

        print(f"  ok    {path.name} -> {', '.join(t.rsplit('.', 1)[-1] for t in targets)}")

    print()
    print(f"checked {checked_methods} mixin member references, {checked_signatures} injector signatures and {checked_invocations} INVOKE points")
    if failures:
        print()
        for failure in failures:
            print(f"FAIL  {failure}")
        return 1
    print("every mixin reference resolves against", ", ".join(jar.name for jar in jars))
    return 0


def has_named_classes(jar: Path) -> bool:
    with zipfile.ZipFile(jar) as archive:
        return "net/minecraft/client/Minecraft.class" in archive.namelist()


def default_jars(source_root: Path, override: str | None = None) -> list[Path]:
    """Locates the named Minecraft jars Loom compiled this tree against.

    Minecraft 26.x ships deobfuscated, so its plain client jar already carries
    the runtime names. Earlier versions are obfuscated, and Loom keeps the
    named jars mixins are written against under its minecraftMaven cache.
    """
    properties = (source_root / "gradle.properties").read_text(encoding="utf-8")
    # Single-version trees declare minecraft_version; the multi-version trees
    # declare the range's default as target_minecraft_version instead.
    declared = re.search(r"^(?:minecraft|target_minecraft)_version\s*=\s*(\S+)", properties, re.M)
    if override is None and declared is None:
        return []
    # A range tree declares one default target but has to apply on every version
    # of its range, so the caller can ask for any of them.
    version = override or declared.group(1)
    loom = Path(os.path.expanduser("~")) / ".gradle/caches/fabric-loom"

    client = loom / version / "minecraft-client.jar"
    if client.is_file() and has_named_classes(client):
        return [client]

    maven = loom / "minecraftMaven/net/minecraft"
    # The directory is `<version>-<mapping>`, and a plain prefix glob for 1.21.1
    # also matches 1.21.10 and 1.21.11, which would verify a tree against the
    # wrong Minecraft entirely.
    builds = [
        build for build in (maven / "minecraft-clientonly").glob(f"{version}-*")
        if build.name.split("-", 1)[0] == version
    ]
    for build in sorted(builds, reverse=True):
        for jar in sorted(build.glob("*.jar")):
            if "sources" in jar.name or not has_named_classes(jar):
                continue
            # The client-only jar carries the GUI classes; its sibling common jar,
            # built from the same mapping set, carries ItemStack and friends.
            common = maven / "minecraft-common" / build.name / jar.name.replace(
                "minecraft-clientonly", "minecraft-common", 1
            )
            return [jar, common] if common.is_file() else [jar]
    return []


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source-root", default=".", type=Path)
    parser.add_argument("--minecraft-jar", type=Path)
    parser.add_argument(
        "--mixin-dir",
        type=Path,
        help="mixin package to check, relative to the source root (the debug companions keep theirs elsewhere)",
    )
    parser.add_argument(
        "--extra-jar",
        type=Path,
        action="append",
        default=[],
        help="another jar to resolve targets in, such as the KoHs build a companion instruments",
    )
    parser.add_argument(
        "--minecraft-version",
        help="verify against this Minecraft version instead of the tree's default",
    )
    arguments = parser.parse_args()

    source_root = arguments.source_root.resolve()
    jars = (
        [arguments.minecraft_jar]
        if arguments.minecraft_jar
        else default_jars(source_root, arguments.minecraft_version)
    )
    jars = [jar for jar in jars if jar.is_file()]
    extra = [jar.resolve() for jar in arguments.extra_jar]
    missing = [jar for jar in extra if not jar.is_file()]
    if missing:
        print(f"extra jar not found: {missing[0]}", file=sys.stderr)
        return 2
    if not jars:
        print("No named Minecraft jar found in the Loom cache.", file=sys.stderr)
        print("Run a Gradle build for this tree first.", file=sys.stderr)
        return 2

    print(f"source : {source_root}")
    for jar in jars:
        print(f"client : {jar}")
    for jar in extra:
        print(f"extra  : {jar}")
    print()
    mixin_dir = source_root / arguments.mixin_dir if arguments.mixin_dir else None
    return verify(source_root, jars + extra, mixin_dir)


if __name__ == "__main__":
    raise SystemExit(main())
