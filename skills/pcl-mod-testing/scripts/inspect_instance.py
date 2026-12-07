"""Read-only PCL instance manifest; deliberately excludes arguments and account data."""
import argparse
import hashlib
import json
from pathlib import Path
import zipfile

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("instance", type=Path)
parser.add_argument("--output", type=Path, required=True)
args = parser.parse_args()
instance = args.instance.resolve(strict=True)
version_file = instance / (instance.name + ".json")
version = json.loads(version_file.read_text(encoding="utf-8-sig"))
# PCL merged versions use clientVersion; inherited versions use inheritsFrom.
# If neither is present, retain unknown instead of parsing a potentially misleading folder name.
actual = version.get("clientVersion") or version.get("inheritsFrom")
loader = [lib["name"] for lib in version.get("libraries", []) if lib.get("name", "").startswith("net.fabricmc:fabric-loader:")]
mods = []
for file in sorted((instance / "mods").glob("*.jar")):
    entry = {"file": file.name, "sha256": hashlib.sha256(file.read_bytes()).hexdigest()}
    try:
        with zipfile.ZipFile(file) as jar:
            if "fabric.mod.json" in jar.namelist():
                meta = json.loads(jar.read("fabric.mod.json"))
                entry.update({k: meta.get(k) for k in ("id", "version", "environment", "depends")})
    except (zipfile.BadZipFile, ValueError) as error:
        entry["read_error"] = type(error).__name__
    mods.append(entry)
manifest = {"instance_name": instance.name, "minecraft_from_metadata": actual,
            "java_requirement": version.get("javaVersion"), "fabric_loader": loader, "mods": mods}
output = args.output.resolve()
if output == version_file.resolve() or output.is_relative_to(instance):
    raise SystemExit("Write the report outside the game instance to preserve read-only inspection")
output.parent.mkdir(parents=True, exist_ok=True)
output.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"Minecraft={actual or 'unresolved'}; Loader={loader}; JARs={len(mods)}; report={output}")
