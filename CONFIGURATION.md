# Roleplay Status & Essentials configuration

Open **U → Configure**. Fzzy Config 0.7.7 provides eight standard sections and four optional slots, each with a label and an opaque RGB color picker. The server controls the configuration. The default editing permission is operator level 2; ordinary players can view it but cannot submit server changes.

Accepted in-game changes apply live, update the status screen and icons, and sync through Fzzy Config. Player choices and No Sleep use the standalone server-validated Roleplay Status & Essentials protocol. They persist per world in `data/roleplay_status.dat`, independently of the label/color config.

Choose **Permanent** or cycle through **5, 15, 30 and 60 minutes** before clicking a status. A temporary choice ends when time runs out or you disconnect. Your permanent choice stays saved.

Operators can enable **four custom slots** and choose a name and color for each. **Automatic AFK** is off by default. When enabled, inactivity shows Busy / AFK until you return. A temporary timer keeps running while you’re away.

Under **Configure → Accessibility**, choose small, standard or large Tab badges and optional outlines. Colorblind mode takes priority and assigns a distinct shape to each slot.

The server reads `afkMinutes` (0 disables, 1–120 enables) and `customOne` through `customFour` in `statuses.json`. Each slot has an `enabled` flag and an `appearance` section with a label and color. Disabled custom choices display Out of Character. Timers and automatic AFK are session-only. No Sleep stays independent.

Client settings in `accessibility.json` include `badgeSize` (1, 2 or 3), `outlined`, `reducedMotion` and `diceSeconds` (default 4). Install matching protocol 7 builds on the server and clients.

## Character names

Press **U → Character** or type `/rp` or `/rpname`. Enter a name and optional titles in one editor. For **Captain Vaelith of Dawn**, use **Captain** as the prefix and **of Dawn** as the suffix. You can change either title later without changing the name used for lookups.

Enter two to eight comma-separated hex colors such as `#DC143C, #FFB84E, #C5AAFF` to preview a gradient. Apply it to the name or paste preformatted text using `&#RRGGBB` codes from a generator such as [Birdflop](https://birdflop.com/resources/rgb/). Use `/rp reset` to clear the name and titles.

On servers with introductions enabled, stand within five blocks and use `/rp introduce Alex` to reveal your character to Alex. The other player can introduce themselves separately. Anonymous mode keeps the stranger ID visible even after introductions. These are roleplay display options. Account names, skins and signed message identities may still be visible to clients and other mods.

Names can have 1–32 visible characters and up to 1,024 characters including formatting in the editor. The server saves your name and six-digit ID per world. Remnant is bundled for offline lookups.

Short names also work through `/rpname set <name>`. The editor supports `&#RRGGBB`, `<#RRGGBB>`, `&x&R&R&G&G&B&B`, legacy colors `&0`–`&f` and `&r`. Arbitrary markup and interactive events are excluded. Name comparisons ignore colors and case.

Set the titles separately with `/rp prefix Captain` or `/rp suffix of Dawn`. Use `-` as the value to clear one title. Both command roots support the same subcommands.

In **Proximity chat → Character names** or the `characters` section of `chat.json`, enable or disable prefixes and suffixes, choose a title limit of 1–16 characters, and toggle introductions or anonymous mode. Both masking options default to off. Staff with permission level 2 can see character names. The display rules apply to proximity chat, Tab indicators, rolls and waypoint announcements. Other mods and system messages may format identities separately.

Operators can use `/rp whois <account, character name or #ID>` and `/rp history <account, character name or #ID>` for the last 20 edits. The optional Guardian integration reports editor saves as equivalent name commands under the real account. Guardian's command and argument logging settings control what gets recorded. Each change is written to a per-player file before confirmation. Back up `data/roleplay_status/identities/` alongside the world save. After logout use `/remnant get name Alex roleplay_status:identity`. The offline snapshot is separate from the authoritative world save. Back up the entire world, including `data/roleplay_status.dat`. Existing names from other mods are not imported. Set nicknames through one mod to avoid competing display overrides.

## Proximity text chat

Hold **Y**, point at a channel and release. Tap **Y** to cycle, use **Esc** to cancel, or type `/rpchat` to click a choice. Your selection changes how far **your** messages travel. You can still hear anyone whose range reaches you.

| Channel | Reach | Command |
| --- | --- | --- |
| Whisper | 5m | `/rpchat whisper` |
| Speak (default) | 15m | `/rpchat speak` |
| Project | 25m | `/rpchat project` |
| Shout | 30m | `/rpchat shout` |
| Global | All dimensions | `/rpchat global` |

Look for **[15m]** beside a local message or **[G]** for Global. The channel beside your input shows where your next message will go. Choose a small, medium or large wheel in Accessibility.

One meter is one block. Local chat and `/me` stay in your dimension. **Operators receive all ranges across dimensions by default.** Private messages and voice chat keep their own rules. Server admins can change the ranges in Fzzy Config.

### Chat settings and integrations

Edit **Proximity chat** in Fzzy Config (permission level 2) or stop the server and edit `config/roleplay_status/chat.json`. Each range has a label and a radius from 1 to 512 meters. Distance includes height and the boundary. Walls do not block text. Use `/rpchat range 15` to select a configured distance.

- `enabled` controls routing. Turning it off restores ordinary server-wide chat. `global` controls whether players can select Global while routing is on.
- `defaultMode` uses 0 for Global and 1–4 for Whisper through Shout. `remember` saves each player's choice in the world.
- `monitor` enables staff delivery. `operatorLevel` defaults to 1. Disable `crossDimension` to limit monitoring to the current dimension. Eligible staff can toggle monitoring for this session with `/rpchat monitor`. Nearby staff receive one copy.
- Keep `prefixes` enabled and set `indicator` to `DISTANCE`, `CHANNEL`, `ICON` or `HIDDEN`. Turn off `showGlobal` to hide the global tag. Use `globalColor` and each range’s `color` picker to set the five colors. Remote staff messages retain a monitor label. `actions` applies the sender's range to `/me`.
- In client accessibility settings, choose `SMALL`, `MEDIUM` (default) or `LARGE` for `wheelScale`. Enable `reducedMotion` to skip hover transitions, enable `clickWheel` for click selection or disable `chatIndicator` to hide the channel while typing.

Routing filters the standard player broadcast. Moderation can still reject messages and server logs and Guardian can retain them. Commands or mods that rebroadcast their own messages need separate integration.

**Check Discord relays before opening a server.** A targeted guard covers the ordinary chat listener in Fabric Discord-MC-Chat 2.7.1. Other versions, command relays and bridges reading server logs can forward local text. Disable outbound relays until verified. Bridge authors can check `ProximityChat.isGlobal(player)` on the server thread before forwarding public player chat.

## JSON file

The server file is `config/roleplay_status/statuses.json`. Fzzy Config owns this file and its serialization. Stop the server before editing it manually; restart to load edits. Missing or invalid fields are handled by Fzzy's validation.

An entry uses this structure (merge it into the generated file, keeping other sections):

```json
{
  "inCharacter": {
    "label": "In Character",
    "color": { "r": 46, "g": 236, "b": 35 }
  }
}
```

| JSON section | Fixed status ID |
| --- | --- |
| `inCharacter` | `roleplay_status:ic` |
| `outOfCharacter` | `roleplay_status:ooc` |
| `openToRoleplay` | `roleplay_status:open_rp` |
| `busyAfk` | `roleplay_status:busy_afk` |
| `event` | `roleplay_status:event` |
| `newPlayer` | `roleplay_status:new` |
| `recording` | `recording` |
| `streaming` | `streaming` |

Labels accept 1–64 characters; control characters, formatting controls, and Minecraft formatting codes are rejected by the editor. Runtime labels are also trimmed and sanitized. Colors use red, green, and blue components from 0–255, without transparency. Fixed IDs keep unsupported or legacy availability values from becoming arbitrary status entries. Unknown saved states fall back to Out of Character. Unknown client requests are rejected.

## Upgrade from Andromeda Status

Remove the old addon JAR. Install Roleplay Status & Essentials and Fzzy Config with its dependencies. If the new config does not exist, Roleplay Status & Essentials imports known labels and hex colors from `config/andromeda_status/statuses.json`; it leaves that original file untouched. The old map schema is only supported for migration. New edits use the Fzzy section schema above.

Legacy `andromeda:*` player state IDs normalize to `roleplay_status:*`; Recording and Streaming retain their existing IDs for configuration compatibility. If migration fails, consult the server log and the preserved original file.


## Upgrade from the 1.x addon

Keep `config/roleplay_status/statuses.json`; its eight sections and schema version remain compatible on both loaders. Remove Status and the old addon JAR. Install the loader-specific 2.x JAR, Fzzy Config, and the matching Kotlin runtime.

The old dependency's stored player selections are not migrated. Each player initially uses Out of Character with No Sleep off. Standalone selections are saved by UUID to the world data file and survive reconnects and restarts.

## No Sleep

When enabled, that player is excluded from the active and sleeping populations used to calculate Minecraft's required sleeping percentage. At least one eligible player must sleep; opting everyone out does not automatically skip night. Changes update the current dimension's sleep calculation immediately.


## Local accessibility

**Configure → Accessibility** contains two independent client-only settings:

- **Colorblind mode:** distinct shapes for each status, also available on the U screen.
- **Show status labels:** optional gray status suffixes in Tab, **off by default**. Works with colorblind mode on or off.

These preferences are saved in `config/roleplay_status/accessibility.json`, require no operator permission, and never change server settings. Existing colorblind preferences are preserved; an absent `showStatusLabels` entry defaults to false.


## Move and resize the dice panel

Open **U → Dice HUD** to drag a live preview away from your minimap or other HUD elements.
Use the **Dice size** slider (50–150%), then choose **Save**. **Cancel** or Escape discards edits;
**Reset** previews the top-left position at 100% size until saved.

Position and size are personal settings, also available under **Configure → Accessibility**.
They save locally and adapt to resolution and GUI scale changes. The panel automatically
fits within your screen. This does not change chat results or anyone else's HUD.

## Share a meeting point

Press **Right Alt** or open **U → Waypoints**. Search your saved Xaero points by name or dimension and select one. Click **Players**, select up to 16 people, then **Use selected players → Share privately**. Leave the names empty for **Share nearby**.

| Send | Example |
| --- | --- |
| Saved point to friends | `/rpwaypoint share "Lantern Gate" "minecraft:overworld" Alex Sam` |
| Saved point to nearby players | `/rpwaypoint nearby "Lantern Gate" "minecraft:overworld"` |
| Specific coordinates to friends | `/rpwaypoint shareat "Portal" "minecraft:the_nether" 120 64 -30 Alex Sam` |
| Specific coordinates to nearby players | `/rpwaypoint nearbyat "Bridge" "minecraft:overworld" 120 64 -30` |
| Your current position | `/rpwaypoint nearby Lantern Gate` or `/rpwaypoint share Alex Lantern Gate` |

Press **Tab** after the subcommand to find a waypoint. Press Space and Tab for the dimension, then repeat for each private recipient. Keep the quotes around the point and dimension. The two coordinate forms also accept a new name. Use `~ ~ ~` for your position.

**Nearby** means other players within **5 blocks of you** in your dimension, even if the point is elsewhere. Operators can adjust the radius from 1 to 256 blocks and the three-second cooldown. Saved and explicit positions require **Allow sharing other coordinates**, enabled in new configs.

Everyone receives coordinates in chat. Xaero’s Minimap adds saved points and imports in the Overworld, Nether and End. Existing player-first commands, quoted groups and `/rpwaypoint saved Alex "Lantern Gate"` still work.

## Earlier waypoint syntax

Share a named meeting point or landmark. Recipients get the coordinates in chat. Xaero’s Minimap can import shares in the Overworld, Nether, and End. Custom dimensions receive coordinates only.

### Commands

#### `/rpwaypoint share`

Syntax: `/rpwaypoint share <player | "player1 player2 ..."> <label...>`

Examples: `/rpwaypoint share Alex Lantern Gate` or `/rpwaypoint share "Alex Sam" Lantern Gate`

Share your current location privately with **up to 16 online players**. Put multiple space-separated names in double quotes. The server checks that everyone named is online before sending and applies one cooldown to the whole share.

#### `/rpwaypoint nearby`

Syntax: `/rpwaypoint nearby <label...>`

Example: `/rpwaypoint nearby Lantern Gate`

Share your current location with **other players within 5 blocks** in the same dimension by default.

#### `/rpwaypoint shareat` and `/rpwaypoint nearbyat`

Syntax: `/rpwaypoint shareat <player | "player1 player2 ..."> <x> <y> <z> <label...>` or `/rpwaypoint nearbyat <x> <y> <z> <label...>`

Example: `/rpwaypoint shareat "Alex Sam" 120 64 -30 Lantern Gate`

**Allow sharing other coordinates** is enabled in new server configs. Existing configs keep their saved value. Coordinates default to the sender’s dimension. Use `in <dimension>` before the coordinates to specify another dimension. Nearby recipients are always selected around the sender.

### Settings

Operators can change the **1–256 block** nearby range, the cooldown (**three seconds** by default), or whether sharing is enabled under **U → Configure → Waypoint sharing**. Settings are stored in `config/roleplay_status/waypoints.json`.

## Nearby dice rolls

Use `/roll adv+3 Perception` to keep the higher of two d20s and add three, or `/roll dis Stealth` to keep the lower one. **U → Roll history** (**Rolls** on narrow screens) searches the latest 30 rolls you received this session. Disconnecting clears the list.

**Reduced motion** shows the result without spinning. Set the display time to 2–10 seconds under **Configure → Accessibility**. Turning the panel off leaves chat and history available.


Use `/roll` (defaults to d20), `/roll d20`, `/roll 2d6`, or `/roll 1d20+3 Stealth check`.
The reason is optional. Supported dice: d2, d4, d6, d8, d10, d12, d20 and d100;
up to 20 dice per roll, with a modifier from -1000 to +1000.

The server generates the results and shares them in chat with players within **25 blocks**
(including the roller), measured in all directions in the same dimension.
Operators can change the range (1–256 blocks), enable/disable rolling, and adjust the
one-second cooldown through **Configure → Dice rolls** in Fzzy Config.
Settings are saved in `config/roleplay_status/dice.json`.

Choose **Configure → Accessibility → Dice color** to customize the pixel-art dice. **Classic** gives each die type its own color, or you can pick one finish for the whole set.

**Configure → Accessibility → Dice animations** controls the optional local HUD animation.
It is enabled by default and can be disabled without hiding chat results. Dice use
their corresponding polyhedral shapes; d2 is a coin, and d100 uses two percentile d10s
(00 + 0 means 100). The overlay previews up to four dice at a time; chat lists every
individual result and the modifier. For multiple d100s it cycles through percentile pairs.
Animations do not affect outcomes. The same controls apply to every [supported version and loader](README.md#install).
