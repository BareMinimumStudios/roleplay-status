<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/roleplay-status-banner.webp" alt="Roleplay Status" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/modrinth.webp" width="126" height="30" alt="Modrinth"></a>
<a style="display: inline-block; float: none;" href="https://www.curseforge.com/minecraft/mc-mods/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/curseforge.webp" width="145" height="30" alt="CurseForge"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/roleplay-status/blob/main/CONFIGURATION.md"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/guide.webp" width="97" height="30" alt="Guide"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/source.webp" width="108" height="30" alt="Source"></a>
<a style="display: inline-block; float: none;" href="https://discord.gg/pcRw79hwey"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/branding/community.webp" width="144" height="30" alt="Community"></a><br>
</div>

<p align="center" style="text-align: center;"><strong>Minecraft 1.21.1 · Fabric + NeoForge · Java 21 · Client &amp; Server</strong><br></p>

Press **U** and choose **Open to RP**. Other players can spot your gold badge in **Tab**. Send a friend a meeting point with `/rpwaypoint share Alex Lantern Gate`, then roll `/roll d20 Perception` when you get there.

**Update the client and server together.** Roleplay Status is standalone. Install it on the server and each client. You can use all three features without Xaero’s Minimap. Adding Xaero lets you pick saved waypoints and import shared locations.

## Install

**Upgrading to 2.0.7?** Update the Kotlin dependency on both the server and each client. Use Java 21 and choose the same loader on both ends.

- **Fabric** — Fabric Loader 0.19.5+, Fabric API, Fabric Language Kotlin 1.14.4+kotlin.2.5.0 or newer, and Fzzy Config 0.7.7+1.21.
- **NeoForge** — NeoForge 21.1.266+, Kotlin for Forge 5.14.0 or newer, and Fzzy Config 0.7.7+fix1+1.21+neoforge.

When upgrading from the old addon, remove **Status**, **Andromeda Status**, and older **Roleplay Status** JARs. Keep your configuration files. Old Status player selections start fresh; standalone selections persist afterward.

## Choose your status

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/status-menu.webp" alt="Minecraft status screen with a five-minute duration selected" decoding="async" style="width: min(100%, 960px);">
</p>

Choose **Permanent** or cycle through **5, 15, 30 and 60 minutes** before clicking a status. A temporary choice ends when time runs out or you disconnect. Your permanent choice stays saved.

Operators can enable **four custom slots** and choose a name and color for each. **Automatic AFK** is off by default. When enabled, inactivity shows Busy / AFK until you return. A temporary timer keeps running while you’re away.

Under **Configure → Accessibility**, choose small, standard or large Tab badges and optional outlines. **Colorblind mode** takes priority and assigns a distinct shape to each slot.

Press **U** by default (rebindable) to open the status screen. Your selection appears beside your name in the **Tab player list**.

Permanent selections persist across server restarts. Out of Character is the default until you choose another status. A join reminder highlights your bound status key in green.

The **No Sleep** toggle excludes you from the players required to skip the night, respecting the server’s sleeping percentage rule.

## Colorblind-friendly indicators

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/colorblind-menu.webp" alt="Status menu with a different shape for each status" decoding="async" style="width: min(100%, 960px);">
</p>
Enable **Colorblind mode** on the U screen or through **Configure → Accessibility**. Each status gets a distinct shape, so color is not the only way to identify it.

**Show status labels** adds a gray status name beside players in Tab. It works independently of colorblind mode and is off by default.

These display preferences apply immediately, save locally, and are available to every player. They do not change other players’ settings.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-accessibility-comparison.webp" alt="Standard and colorblind Tab indicator comparison" decoding="async" style="width: min(100%, 750px);">
</p>

*Three original Minecraft screenshots shown in the comparison above: standard indicators, an Out of Character outline, and an Open to RP plus shape. Both colorblind examples show optional status labels.*

Unedited in-game captures: [Standard indicators](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-standard-original.webp) · [Colorblind: Out of Character](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-colorblind-ooc-original.webp) · [Colorblind: Open to RP](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-colorblind-open-rp-original.webp)

## Nearby dice rolls

Use `/roll adv+3 Perception` to keep the higher of two d20s and add three, or `/roll dis Stealth` to keep the lower one.

**Reduced motion** shows the result without spinning. Set the display time to 2–10 seconds under **Configure → Accessibility**. Turning the panel off leaves chat and history available.

Add an optional reason after the dice expression.

| Command | What it does |
| --- | --- |
| `/roll` or `/roll d20` | Roll a twenty-sided die |
| `/roll 2d6` | Roll two six-sided dice |
| `/roll 1d20+3 Stealth check` | Add a modifier and a reason |

Supported dice: **d2, d4, d6, d8, d10, d12, d20, and d100**. Roll up to **20 dice** at once, with modifiers from **−1000 to +1000**.

The server generates every result and shares the total, individual rolls, modifier, and optional reason in chat. Results reach players within **25 blocks**, including the roller, in the **same dimension**. Operators can change the range through Fzzy Config.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/dice-animation.webp" alt="TrailScout rolling with advantage on the Fabric test server" decoding="async" style="width: min(100%, 960px);">
</p>

### Roll history

Open **U → Roll history** to search the last 30 rolls you received. Disconnecting clears the list.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/roll-history.webp" alt="Searchable Minecraft roll history showing advantage, disadvantage and regular rolls" decoding="async" style="width: min(100%, 960px);">
</p>

## Move and resize the dice panel

Open **U → Position dice** to drag a live preview away from your minimap or other HUD elements.
Use the **Dice size** slider (50–150%), then choose **Save**. **Cancel** or Escape discards edits.
**Reset** previews the top-left position at 100% size until saved.

Position and size are personal settings, also available under **Configure → Accessibility**.
They save locally and adapt to resolution and GUI scale changes. The panel automatically
fits within your screen. This does not change chat results or anyone else's HUD.

## Share a meeting point

Press **Right Alt** or open **U → Waypoints**. Search your saved Xaero points by name or dimension and select one. Click **Players**, select up to 16 people, then **Use selected players → Share privately**. Leave the names empty for **Share nearby**.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/waypoint-picker.webp" alt="Selecting Lantern Gate, choosing MapKeeper and preparing a private share in Minecraft" decoding="async" style="width: min(100%, 960px);">
</p>

[Open the waypoint screen at full resolution](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/waypoint-private.webp)

| Send | Example |
| --- | --- |
| Saved point to friends | `/rpwaypoint share "Lantern Gate" "minecraft:overworld" Alex Sam` |
| Saved point to nearby players | `/rpwaypoint nearby "Lantern Gate" "minecraft:overworld"` |
| Specific coordinates to friends | `/rpwaypoint shareat "Portal" "minecraft:the_nether" 120 64 -30 Alex Sam` |
| Specific coordinates to nearby players | `/rpwaypoint nearbyat "Bridge" "minecraft:overworld" 120 64 -30` |
| Your current position | `/rpwaypoint nearby Lantern Gate` or `/rpwaypoint share Alex Lantern Gate` |

### Tab completion

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/waypoint-completion.webp" alt="Tab suggests saved waypoint names, matching dimensions and online recipients" decoding="async" style="width: min(100%, 960px);">
</p>

Press **Tab** after the subcommand to find a waypoint. Press Space and Tab for the dimension, then repeat for each private recipient. Keep the quotes around the point and dimension. The two coordinate forms also accept a new name. Use `~ ~ ~` for your position.

**Nearby** means other players within **5 blocks of you** in your dimension, even if the point is elsewhere. Operators can adjust the radius from 1 to 256 blocks and the three-second cooldown. Saved and explicit positions require **Allow sharing other coordinates**, enabled in new configs.

Everyone receives coordinates in chat. Xaero’s Minimap adds saved points and imports in the Overworld, Nether and End. Existing player-first commands, quoted groups and `/rpwaypoint saved Alex "Lantern Gate"` still work.

## Configure

Open **U → Configure**. Operators with permission level 2 can edit statuses, AFK timing, sharing ranges and cooldowns. Personal display settings are available to everyone. See the [configuration guide](https://github.com/BareMinimumStudios/roleplay-status/blob/main/CONFIGURATION.md) for JSON files and migration.

## Credits and license

Roleplay Status began as an addon for **Status by Max Henkel**. Version 2 uses its own implementation and does not bundle or require Status.

**Fzzy Config** provides the configuration editor and synchronization.

Code and artwork use the [Bare Minimum License v1.1](https://github.com/BareMinimumStudios/roleplay-status/blob/main/LICENSE). Dependencies retain their own licenses.

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="Sponsor Banner" decoding="async" style="width: min(100%, 750px);"></a>
</p>

Use code **`bareminimum`** to get **25% off your first month**!
