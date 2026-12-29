<p align="center">
<img src="docs/branding/roleplay-status-banner.webp" alt="Roleplay Status" width="1080">
</p>

<p align="center">
<a href="https://modrinth.com/mod/roleplay-status"><img src="docs/branding/modrinth.webp" width="126" height="30" alt="Modrinth"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/roleplay-status"><img src="docs/branding/curseforge.webp" width="145" height="30" alt="CurseForge"></a>
<a href="https://github.com/BareMinimumStudios/roleplay-status/blob/main/CONFIGURATION.md"><img src="docs/branding/guide.webp" width="97" height="30" alt="Guide"></a>
<a href="https://github.com/BareMinimumStudios/roleplay-status"><img src="docs/branding/source.webp" width="108" height="30" alt="Source"></a>
<a href="https://discord.gg/pcRw79hwey"><img src="docs/branding/community.webp" width="144" height="30" alt="Community"></a>
</p>

<p align="center">
<a href="https://github.com/BareMinimumStudios/roleplay-status/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/roleplay-status?style=for-the-badge&amp;labelColor=000000&amp;color=FFFFFF" alt="Report an issue" height="28"></a>
<a href="https://github.com/BareMinimumStudios/roleplay-status/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/roleplay-status?style=for-the-badge&amp;labelColor=000000&amp;color=FFFFFF" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/roleplay-status/stargazers"><img src="https://img.shields.io/github/stars/BareMinimumStudios/roleplay-status?style=for-the-badge&amp;labelColor=000000&amp;color=FFFFFF" alt="Stars" height="28"></a>
</p>

<p align="center"><strong>Minecraft 1.21.1 · Fabric + NeoForge · Java 21 · Client &amp; Server</strong></p>

Press **U** and choose **Open to RP**. Other players can spot your gold badge in **Tab**. Send a friend a meeting point with `/rpwaypoint share Alex Lantern Gate`, then roll `/roll d20 Perception` when you get there.

**Update the client and server together.** Roleplay Status is standalone. Install it on the server and each client. You can use all three features without Xaero’s Minimap. Adding Xaero lets you pick saved waypoints and import shared locations.

[Shared Modrinth and CurseForge page](docs/MOD_PAGE.md) · [Configuration](CONFIGURATION.md) · [Changelog](CHANGELOG.md)

## Choose your status

<p align="center">
<img src="docs/media/status-menu.webp" alt="Minecraft status screen with a five-minute duration selected" width="960">
</p>

Choose **Permanent** or cycle through **5, 15, 30 and 60 minutes** before clicking a status. A temporary choice ends when time runs out or you disconnect. Your permanent choice stays saved.

Operators can enable **four custom slots** and choose a name and color for each. **Automatic AFK** is off by default. When enabled, inactivity shows Busy / AFK until you return. A temporary timer keeps running while you’re away.

Under **Configure → Accessibility**, choose small, standard or large Tab badges and optional outlines. [Colorblind mode](docs/media/colorblind-menu.webp) takes priority and assigns a distinct shape to each slot.

Press **U** (rebindable under Roleplay Status) to choose a status, toggle **No Sleep**, or open **Configure**. A status indicator appears beside each participating player's name in the Tab player list. The screen marks your current choice and shows full labels in tooltips.

| Choice | Default color |
| --- | --- |
| In Character | Green |
| Out of Character | Red |
| Open to RP | Gold |
| Busy / AFK | Gray |
| Event | Purple |
| New | Cyan |
| Recording | Orange half-square |
| Streaming | Blue half-square |

No Sleep excludes you from the players required to skip night, respecting Minecraft's sleeping percentage rule. Status and No Sleep are server-owned, saved per world, and synchronized to participating clients. Client requests cannot edit another player's status.

## Nearby dice rolls

Use `/roll adv+3 Perception` to keep the higher of two d20s and add three, or `/roll dis Stealth` to keep the lower one. **U → Roll history** searches the latest 30 rolls you received this session. Disconnecting clears the list.

**Reduced motion** shows the result without spinning. Set the display time to 2–10 seconds under **Configure → Accessibility**. Turning the panel off leaves chat and history available.

Use `/roll` (defaults to d20), `/roll d20`, `/roll 2d6`, or `/roll 1d20+3 Stealth check`.
The reason is optional. Supported dice: d2, d4, d6, d8, d10, d12, d20 and d100;
up to 20 dice per roll, with a modifier from -1000 to +1000.

The server generates the results and shares them in chat with players within **25 blocks**
(including the roller), measured in all directions in the same dimension.
Operators can change the range (1–256 blocks), enable/disable rolling, and adjust the
one-second cooldown through **Configure → Dice rolls** in Fzzy Config.
Settings are saved in `config/roleplay_status/dice.json`.

**Configure → Accessibility → Dice animations** controls the optional local HUD animation.
It is enabled by default and can be disabled without hiding chat results. Dice use
their corresponding polyhedral shapes; d2 is a coin, and d100 uses two percentile d10s
(00 + 0 means 100). The overlay previews up to four dice at a time; chat lists every
individual result and the modifier. For multiple d100s it cycles through percentile pairs.
Animations do not affect outcomes.

<p align="center">
<img src="docs/media/dice-animation.webp" alt="TrailScout rolling with advantage on the Fabric test server" width="960">
</p>

[View the in-game roll history](docs/media/roll-history.webp)

## Move and resize the dice panel

Open **U → Position dice** to drag a live preview away from your minimap or other HUD elements.
Use the **Dice size** slider (50–150%), then choose **Save**. **Cancel** or Escape discards edits;
**Reset** previews the top-left position at 100% size until saved.

Position and size are personal settings, also available under **Configure → Accessibility**.
They save locally and adapt to resolution and GUI scale changes. The panel automatically
fits within your screen. This does not change chat results or anyone else's HUD.

## Colorblind mode

Toggle **Colorblind mode** on the U screen or open **Configure → Accessibility**. This client-only setting uses up to twelve distinct shapes. **Show status labels** is a separate option in **Configure → Accessibility**, off by default. Enable it to add a gray status suffix beside names in Tab, with or without colorblind mode. It is available to every player, applies immediately, and saves locally in `config/roleplay_status/accessibility.json`. Server colors and other players' settings are unchanged.

Shapes: In Character = solid square; Out of Character = outline square; Open to RP = plus; Busy / AFK = dash; Event = diamond; New = triangle; Recording = right half; Streaming = left half.

## Share a meeting point

Press **Right Alt** or open **U → Waypoints**. Search your saved Xaero points by name or dimension and select one. Click **Players**, select up to 16 people, then **Use selected players → Share privately**. Leave the names empty for **Share nearby**.

<p align="center">
<img src="docs/media/waypoint-picker.webp" alt="Selecting Lantern Gate, choosing MapKeeper and preparing a private share in Minecraft" width="960">
</p>

[Open the waypoint screen at full resolution](docs/media/waypoint-private.webp)

| Send | Example |
| --- | --- |
| Saved point to friends | `/rpwaypoint share "Lantern Gate" "minecraft:overworld" Alex Sam` |
| Saved point to nearby players | `/rpwaypoint nearby "Lantern Gate" "minecraft:overworld"` |
| Specific coordinates to friends | `/rpwaypoint shareat "Portal" "minecraft:the_nether" 120 64 -30 Alex Sam` |
| Specific coordinates to nearby players | `/rpwaypoint nearbyat "Bridge" "minecraft:overworld" 120 64 -30` |
| Your current position | `/rpwaypoint nearby Lantern Gate` or `/rpwaypoint share Alex Lantern Gate` |

[Watch in-game Tab completion](docs/media/waypoint-completion.webp)

Press **Tab** after the subcommand to find a waypoint. Press Space and Tab for the dimension, then repeat for each private recipient. Keep the quotes around the point and dimension. The two coordinate forms also accept a new name. Use `~ ~ ~` for your position.

**Nearby** means other players within **5 blocks of you** in your dimension, even if the point is elsewhere. Operators can adjust the radius from 1 to 256 blocks and the three-second cooldown. Saved and explicit positions require **Allow sharing other coordinates**, enabled in new configs.

Everyone receives coordinates in chat. Xaero’s Minimap adds saved points and imports in the Overworld, Nether and End. Existing player-first commands, quoted groups and `/rpwaypoint saved Alex "Lantern Gate"` still work.

## Install

Use **Minecraft 1.21.1** and **Java 21**. Install the matching loader build and its dependencies on the server and every participating client:

| Fabric | NeoForge |
| --- | --- |
| Fabric Loader 0.19.5+ | NeoForge 21.1.266+ |
| Fabric API 0.116.17+1.21.1 | — |
| Fabric Language Kotlin 1.14.4+kotlin.2.5.0 or newer | Kotlin for Forge 5.14.0 or newer |
| Fzzy Config 0.7.7+1.21 | Fzzy Config 0.7.7+fix1+1.21+neoforge |
| `roleplay-status-fabric-2.0.7+1.21.1.jar` | `roleplay-status-neoforge-2.0.7+1.21.1.jar` |

**Remove Status, older Roleplay Status, and Andromeda Status JARs before upgrading.** Version 2 replaces the addon with its own implementation. Keep `config/roleplay_status/statuses.json`; existing labels and colors retain their format. Legacy Andromeda labels and colors are imported when no new config exists, leaving the original file intact.

Selections stored by the former Status dependency are not imported. Players start Out of Character with No Sleep off until they choose new settings. The standalone choices then persist in `<world>/data/roleplay_status.dat`.

Fabric and NeoForge are separate builds. Cross-loader client/server connections are not a supported or tested deployment.

## Configure

Open **U → Configure**. Each of the eight statuses has a label and an opaque RGB color picker, presets, and hex entry. Editing the server configuration requires operator permission level **2**. Accepted in-game edits apply live through Fzzy Config.

Server settings are saved in `config/roleplay_status/statuses.json`, `config/roleplay_status/waypoints.json` and `config/roleplay_status/dice.json`. Personal settings are saved in `config/roleplay_status/accessibility.json`. Stop the server before editing server JSON manually, then restart to load it. See [CONFIGURATION.md](CONFIGURATION.md).

## Build and publish

Java 21, Python 3.11+, and the supplied **Gradle 9.9.4** wrapper are used for release checks.

```text
python scripts/release_notes.py --check
gradlew.bat clean build
python scripts/verify_release.py
```

Build one loader with `gradlew.bat :fabric:build` or `gradlew.bat :neoforge:build`. On Linux/macOS use `./gradlew`. Helper scripts are available as `scripts/build.ps1` and `scripts/build.sh`, taking `both`, `fabric`, or `neoforge`.

Installable JARs are written to `fabric/build/libs` and `neoforge/build/libs`. Sources JARs are for development. The Gradle build uses Kotlin DSL. Shared Kotlin lives in `src/main/kotlin`, and each loader module contains its own integration. The Java mixins handle Tab indicators, join reminder spacing, and sleep counting. Fabric uses Loom 1.17.21, NeoForge uses ModDevGradle 2.0.152, and Mixin MCP 1.7.1 remains enabled in the Fabric module.

[Build](.github/workflows/build.yml) tests each loader. [Publish](.github/workflows/publish.yml) first builds and verifies **both** JARs, then can publish two loader entries to **Modrinth project v5aMEMjW**, a single [GitHub Release](https://github.com/BareMinimumStudios/roleplay-status/releases) with both JARs, or separate loader entries to **CurseForge project 1834639**. The workflow can publish to all three and uses the matching changelog section. See [RELEASING.md](RELEASING.md). Storefront copy is available in [MOD_PAGE.md](docs/MOD_PAGE.md).

## Credits and license

Roleplay Status originally began as an addon for Status by Max Henkel. Version 2 provides its own implementation and contains no Status code, assets, packets, or runtime dependency. Fzzy Config supplies the configuration editor and synchronization.

Code and artwork use the [Bare Minimum License v1.1](LICENSE). Dependencies retain their own licenses; see [NOTICE.md](NOTICE.md).
