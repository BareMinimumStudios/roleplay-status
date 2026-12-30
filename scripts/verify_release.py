"""Verify one or both standalone loader artifacts before publishing."""
import json
from io import BytesIO
import os
import re
import tomllib
from pathlib import Path
from zipfile import ZipFile

# Check local assets behind both the README and the public storefront URLs.
raw = "https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/"
storefront = Path("docs/MOD_PAGE.md")
for page in (Path("README.md"), storefront):
    text = page.read_text(encoding="utf-8")
    sources = re.findall(r'<img [^>]*src="([^"]+)"', text)
    sources.extend(re.findall(r'\]\(([^)]+\.webp)\)', text))
    for src in sources:
        if src.startswith(raw):
            ref, path = src.removeprefix(raw).split("/", 1)
            assert re.fullmatch(r"[0-9a-f]{40}|main", ref), f"Invalid image revision: {src}"
        elif src.startswith("https://"):
            assert not src.endswith(".webp"), f"Unexpected WebP host: {src}"
            continue
        else:
            assert page != storefront, f"Relative storefront image: {src}"
            path = page.parent / src
        data = Path(path).read_bytes()
        assert data[:4] == b"RIFF" and data[8:12] == b"WEBP", f"Invalid WebP in {page}: {src}"

properties = dict(line.split("=", 1) for line in Path("gradle.properties").read_text().splitlines()
                  if "=" in line and not line.startswith("#"))
version = os.environ.get("RELEASE_VERSION", properties["mod_version"])
requested = os.environ.get("RELEASE_LOADER")
assert requested in (None, "fabric", "neoforge"), "Unknown release loader"
loaders = [requested] if requested else ["fabric", "neoforge"]
for loader in loaders:
    file = Path(os.environ.get("RELEASE_FILE", f"{loader}/build/libs/roleplay-status-{loader}-{version}.jar"))
    assert file.is_file(), f"Missing installable artifact: {file}"
    assert not file.name.endswith("-sources.jar")
    with ZipFile(file) as jar:
        names = set(jar.namelist())
        nested = [n for n in names if n.endswith(f"/oLPaySSb-3.1.0+1.21.1-{loader}.jar")]
        assert len(nested) == 1, f"Missing bundled Remnant for {loader}"
        with ZipFile(BytesIO(jar.read(nested[0]))) as remnant:
            assert "LICENSE" in remnant.namelist()
            assert "net/bms/remnant/api/PlayerLedger.class" in remnant.namelist()
        if loader == "fabric":
            metadata = json.loads(jar.read("fabric.mod.json"))
            assert metadata["id"] == "roleplay_status"
            assert metadata["name"] == "Roleplay Status & Essentials"
            assert metadata["version"] == version
            assert metadata["depends"]["minecraft"] == "1.21.1"
            assert "status" not in metadata["depends"]
            assert metadata["depends"]["fabric-language-kotlin"] == ">=" + properties["fabric_kotlin_version"]
            assert metadata["icon"] == "assets/roleplay_status/icon.png"
            assert "fzzy_config" in metadata["depends"]
            assert "META-INF/neoforge.mods.toml" not in names
            assert "net/bms/roleplay_status/fabric/FabricEntrypoint.class" in names
            assert not any(n.startswith("net/bms/roleplay_status/neoforge/") for n in names)
        else:
            metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
            mod = metadata["mods"][0]
            assert mod["modId"] == "roleplay_status" and mod["version"] == version
            deps = {d["modId"]: d for d in metadata["dependencies"]["roleplay_status"]}
            assert deps["fzzy_config"]["type"] == "required"
            assert deps["kotlinforforge"]["type"] == "required"
            assert metadata["loaderVersion"] == deps["kotlinforforge"]["versionRange"] == f"[{properties['kotlin_for_forge_version']},)"
            assert mod["displayName"] == "Roleplay Status & Essentials"
            assert mod["logoFile"] == "assets/roleplay_status/icon.png"
            assert deps["minecraft"]["versionRange"] == "[1.21.1]"
            assert "status" not in deps or deps["status"]["type"] == "incompatible"
            assert "fabric.mod.json" not in names
            assert "net/bms/roleplay_status/neoforge/NeoForgeEntrypoint.class" in names
            assert not any(n.startswith("net/bms/roleplay_status/fabric/") for n in names)
        for feature in ("dice/DiceCommands", "dice/DiceExpression", "dice/DicePayload", "dice/DieGeometry", "client/DiceOverlay", "client/DicePositionScreen", "client/DicePanelLayout", "config/DiceConfig"):
            assert f"net/bms/roleplay_status/{feature}.class" in names, f"Missing dice feature: {feature}"
        for feature in ("state/Presence", "client/ActivityScreen"):
            assert f"net/bms/roleplay_status/{feature}.class" in names
        screen = jar.read("net/bms/roleplay_status/client/RoleplayStatusScreen.class")
        screen += jar.read("net/bms/roleplay_status/client/MenuButton.class")
        for symbol in ("\u2713", "\u2026", "\u2039", "\u203a"):
            assert symbol.encode("utf-8") in screen, f"Missing UI symbol: {symbol!a}"
            broken = symbol.encode("utf-8").decode("cp1252").encode("utf-8")
            assert broken not in screen, f"Corrupted UI symbol: {symbol!a}"
        config = jar.read("net/bms/roleplay_status/config/RoleplayStatusConfig$StatusEntry.class")
        assert "\u00c2\u00a7".encode("utf-8") not in config, "Corrupted config label validator"
        indicator_font = json.loads(jar.read("assets/roleplay_status/font/indicator.json"))
        bitmap, spacing = indicator_font["providers"]
        assert bitmap["type"] == "bitmap" and len(bitmap["chars"][0]) == 38
        assert "assets/roleplay_status/textures/font/indicator.png" in names
        assert sorted(spacing["advances"].values()) == [1, 2, 4]
        assert "net/bms/roleplay_status/client/TabIndicator.class" in names
        icon = "assets/roleplay_status/icon.png"
        assert jar.read(icon) == (Path("src/main/resources") / icon).read_bytes(), "Outdated icon"
        for feature in ("waypoint/WaypointCommands", "waypoint/WaypointShare", "client/SavedWaypointCommands", "config/WaypointConfig"):
            assert f"net/bms/roleplay_status/{feature}.class" in names, f"Missing waypoint feature: {feature}"
        assert "net/bms/roleplay_status/state/StatusData.class" in names
        mixins = json.loads(jar.read("roleplay_status.mixins.json"))
        assert mixins["mixins"] == ["CharacterNameMixin", "SleepStatusMixin", "ProximityChatMixin", "ChatDecorationMixin", "DiscordMcChatMixin"]
        assert mixins["client"] == [
            "PlayerTabOverlayMixin",
            "ChatComponentAccessor",
            "ClientSuggestionProviderMixin",
            "ClientPacketListenerMixin",
        ]
        assert not any(n.startswith(("de/maxhenkel/", "me/fzzyhmstrs/")) for n in names)
        assert not any(b"de/maxhenkel/status" in jar.read(n) for n in names if n.endswith(".class")), "Status references remain"
    print(f"Verified standalone {loader}: {file}")
