"""Package the three version-matched player JARs, after descriptor checks."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import shutil
import zipfile
from render_release_notes import render

ROOT = Path(__file__).resolve().parent.parent
TARGETS = {'1.21.1': ('mc-1.21.1', '>=0.20.1', '>=21'),
           '1.21.11': ('twice-the-yield（事半功倍）', '>=0.18.4', '>=21'),
           '26.3': ('mc-26.3', '>=0.20.1', '>=25')}


def package(output, input_dir=None, include_sources=False):
    versions = {re.search(r"(?m)^version = '([^']+)'", (ROOT / module / 'build.gradle').read_text(encoding='utf-8')).group(1)
                for module, _, _ in TARGETS.values()}
    if len(versions) != 1:
        raise ValueError('Target module versions differ')
    version = versions.pop()
    candidates = []
    for mc, (module, loader, java) in TARGETS.items():
        for suffix in (('', '-sources') if include_sources else ('',)):
            name = f'twice-the-yield-{version}+mc{mc}-fabric{suffix}.jar'
            src = (input_dir if input_dir else ROOT / module / 'build/libs') / name
            with zipfile.ZipFile(src) as jar:
                names = jar.namelist()
                for required in ('LICENSE', 'UPSTREAM-LICENSE.txt', 'NOTICE.md'):
                    if required not in names:
                        raise ValueError(f'{name}: missing {required}')
                if any('/integration/' in n or n.endswith(('.log', 'level.dat')) or n.startswith(('config/', 'saves/')) for n in names):
                    raise ValueError(f'{name}: contains test/private files')
                if not suffix:
                    meta = json.loads(jar.read('fabric.mod.json'))
                    if meta['id'] != 'xcraft' or meta['version'] != version or meta['depends'] != {'fabricloader': loader, 'minecraft': mc, 'java': java}:
                        raise ValueError(f'{name}: unexpected descriptor')
                    if any(any(old in n for old in ('FurnaceSpeedMultiplierMixin', 'CommandsMixin', 'XcraftCommand')) for n in names):
                        raise ValueError(f'{name}: removed feature still packaged')
            candidates.append(src)
    output = output.resolve()
    if output.exists() and any(output.iterdir()):
        raise ValueError('Output directory must be empty; existing release artifacts are never overwritten')
    output.mkdir(parents=True, exist_ok=True)
    hashes = []
    for src in candidates:
        dst = output / src.name
        shutil.copy2(src, dst)
        hashes.append(f'{hashlib.sha256(dst.read_bytes()).hexdigest()}  {dst.name}')
    (output / 'SHA256SUMS.txt').write_text('\n'.join(hashes) + '\n', encoding='utf-8')
    notes = (ROOT / f'docs/releases/{version}.zh-CN.md').read_text(encoding='utf-8')
    (output / 'RELEASE_NOTES.zh-CN.md').write_text(render(notes, '\n'.join(hashes)), encoding='utf-8')
    print(f'PASS: {version}, 3 targets, {len(candidates)} JARs; licenses, descriptors and test/private-file exclusions verified')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--input-dir', type=Path, help='Use exact previously tested artifacts instead of build/libs')
    parser.add_argument('--include-sources', action='store_true', help='Include developer source JARs in an internal bundle')
    args = parser.parse_args()
    package(args.output, args.input_dir, args.include_sources)
