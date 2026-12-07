"""Render player-facing release notes with hashes of the installable JARs."""
import argparse
from pathlib import Path


def render(notes, checksums):
    entries = []
    for line in checksums.splitlines():
        digest, name = line.split('  ', 1)
        if name.endswith('-fabric.jar'):
            entries.append(f'- `{name}`　`{digest}`')
    if len(entries) != 3:
        raise ValueError('Expected three player JAR checksums')
    return notes.rstrip() + '\n\n### SHA-256\n\n' + '\n'.join(entries) + '\n'


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--notes', type=Path, required=True)
    parser.add_argument('--checksums', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    args.output.write_text(render(args.notes.read_text(encoding='utf-8'), args.checksums.read_text(encoding='utf-8')), encoding='utf-8')
