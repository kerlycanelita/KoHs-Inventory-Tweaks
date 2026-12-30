"""Writes version/bundled.json: the whole mods that go inside the jar of each Minecraft version, by SHA-256.

    py -3 tools/bundle-lock.py [--check]

Looks for each one's newest tested jar in its own repository next to this one. Run it after one of them is
rebuilt and tested; version/bundle.gradle refuses any jar whose hash is not the one written here.
"""
import hashlib
import json
import pathlib
import sys
import zipfile

REPO = pathlib.Path(__file__).resolve().parent.parent
SIBLINGS = REPO.parent
TARGETS = ['1.21.11', '26.1', '26.1.1', '26.1.2', '26.2', '26.3']
MODULES = [
    ('crystal_tweaks', 'Crystal-Tweaks/versions/crystal-tweaks-{mc}-2.8.0.jar'),
]


def main():
    lock = {'note': 'Written by tools/bundle-lock.py. Paths are relative to the folder that holds the KoHs repositories.', 'targets': {}}
    for mc in TARGETS:
        entries = []
        for wanted_id, pattern in MODULES:
            path = SIBLINGS / pattern.format(mc=mc)
            if not path.exists():
                sys.exit(f'{wanted_id} for {mc} is missing: {path}')
            data = path.read_bytes()
            meta = json.loads(zipfile.ZipFile(path).read('fabric.mod.json'), strict=False)
            if meta['id'] != wanted_id or meta['depends']['minecraft'] != mc:
                sys.exit(f"{path.name} is {meta['id']} for {meta['depends']['minecraft']}, not {wanted_id} for {mc}")
            entries.append({'id': wanted_id, 'version': meta['version'], 'file': path.name.replace('+', '_'),
                            'path': path.relative_to(SIBLINGS).as_posix(), 'sha256': hashlib.sha256(data).hexdigest()})
        lock['targets'][mc] = entries
    text = json.dumps(lock, indent=2) + '\n'
    out = REPO / 'version' / 'bundled.json'
    if '--check' in sys.argv:
        same = out.exists() and out.read_text(encoding='utf-8') == text
        print('bundled.json is up to date' if same else 'bundled.json does not match the jars at hand')
        return 0 if same else 1
    out.write_text(text, encoding='utf-8', newline='\n')
    print(f"{out.relative_to(REPO)}: {len(TARGETS)} versions, {len(MODULES)} whole mod each")
    return 0


if __name__ == '__main__':
    sys.exit(main())
