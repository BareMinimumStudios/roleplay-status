"""Verify and stage one Minecraft release without uploading anything."""
import argparse
from hashlib import sha256
from io import BytesIO
import json
import os
from pathlib import Path
import subprocess
import sys
import tomllib
from zipfile import ZipFile

from release_notes import ROOT, extract_release, gradle_properties
from release_targets import resolve


def lower_bound(spec):
    return spec.lstrip("[>=").split(",")[0].split()[0].rstrip("]")


def metadata(jar, loader):
    if loader == "fabric":
        data = json.loads(jar.read("fabric.mod.json"))
        return data["id"], data["version"], data["depends"]["minecraft"]
    name = "mods" if loader == "forge" else "neoforge.mods"
    data = tomllib.loads(jar.read(f"META-INF/{name}.toml").decode())
    mod = data["mods"][0]
    game = next(d for d in data["dependencies"][mod["modId"]] if d["modId"] == "minecraft")
    return mod["modId"], mod["version"], game["versionRange"]


def verify(file, loader, mc, version, java):
    with ZipFile(file) as jar:
        ident, actual, game = metadata(jar, loader)
        if (ident, actual) != ("roleplay_status", version) or lower_bound(game) != mc:
            raise ValueError(f"Wrong metadata for {file}: {ident} {actual} {game}")
        icon = "assets/roleplay_status/icon.png"
        if jar.read(icon) != (ROOT / "src/main/resources" / icon).read_bytes():
            raise ValueError(f"Stale icon in {file}")
        base = "net/bms/roleplay_status/"
        mixins = json.loads(jar.read("roleplay_status.mixins.json"))
        for item in mixins["mixins"] + mixins["client"]:
            jar.getinfo(base + "mixin/" + item + ".class")
        for item in ("RoleplayStatus", "client/ChatWheel", "client/NameEditor", "dice/DieSprite",
                     "state/StatusData", "waypoint/WaypointCommands", "identity/Identities", "chat/ProximityChat"):
            major = int.from_bytes(jar.read(base + item + ".class")[6:8], "big")
            if major > java + 44:
                raise ValueError(f"{item} needs a newer Java than {java}")
        jar.getinfo("LICENSE")
        if loader == "forge":
            jar.getinfo(base + "neoforge/ForgeWire.class")
            if b"MixinConfigs: roleplay_status.mixins.json" not in jar.read("META-INF/MANIFEST.MF"):
                raise ValueError("Forge mixins missing")
        expected = gradle_properties()["remnant_version"]
        nested, = [path for path in jar.namelist() if "/oLPaySSb-" in path and path.endswith(".jar")]
        if not nested.endswith(f"/oLPaySSb-{expected}+{mc}-{loader}.jar"):
            raise ValueError(f"Unexpected Remnant dependency in {file}: {nested}")
        if loader == "fabric":
            registered = [item["file"] for item in json.loads(jar.read("fabric.mod.json"))["jars"]]
        else:
            registered = [item["path"] for item in json.loads(jar.read("META-INF/jarjar/metadata.json"))["jars"]]
        if registered.count(nested) != 1:
            raise ValueError(f"Remnant must be registered exactly once in {file}")
        with ZipFile(BytesIO(jar.read(nested))) as remnant:
            if loader == "forge":
                jar.getinfo("pack.mcmeta")
                remnant.getinfo("pack.mcmeta")
            remnant.getinfo("net/bms/remnant/api/PlayerLedger.class")
            remnant.getinfo("LICENSE")
            rid, rv, compatible = metadata(remnant, loader)
            if rid != "remnant" or rv != expected or lower_bound(compatible) != mc:
                raise ValueError(f"Wrong Remnant {rid} {rv}")
        print(f"Verified {loader} {version} with Remnant {rv}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--minecraft", default="1.21.1")
    parser.add_argument("--loader", default="all")
    parser.add_argument("--stage", action="store_true")
    args = parser.parse_args()
    mc = args.minecraft
    java, loaders = resolve(mc, args.loader)
    configured = subprocess.check_output([sys.executable, ROOT / "scripts/release_notes.py", "--version"], text=True).strip()
    base = configured.split("+")[0]
    version = f"{base}+{mc}"
    notes = extract_release((ROOT / "CHANGELOG.md").read_text(encoding="utf8"), configured)
    if not args.stage:
        return
    if mc == "1.21.1":
        subprocess.run([sys.executable, ROOT / "scripts/verify_release.py"], check=True, cwd=ROOT,
                       env={**os.environ, "RELEASE_LOADER": loaders[0]} if len(loaders) == 1 else os.environ)
    files = {}
    for loader in loaders:
        name = f"roleplay-status-{loader}-{version}.jar"
        file = (ROOT / loader / "build/libs" / name if mc == "1.21.1" else
                ROOT / "build" / mc / "libs" / f"roleplay-status-{version}-{loader}-{mc}.jar")
        verify(file, loader, mc, version, java)
        files[name] = file.read_bytes()
    dest = ROOT / "build/release" / mc
    if len(loaders) == 1:
        dest = dest / loaders[0]
    dest.mkdir(parents=True, exist_ok=True)
    for old in dest.glob("roleplay-status-*.jar"):
        if old.name not in files:
            old.unlink()
    files["CHANGELOG.md"] = (notes + "\n").encode()
    sums = []
    for name, data in files.items():
        (dest / name).write_bytes(data)
        sums.append(f"{sha256(data).hexdigest()}  {name}\n")
    (dest / "SHA256SUMS.txt").write_text("".join(sums), encoding="ascii", newline="\n")
    if "GITHUB_OUTPUT" in os.environ:
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf8") as f:
            print(f"version={base}", file=f)
    print(dest)


if __name__ == "__main__":
    main()
