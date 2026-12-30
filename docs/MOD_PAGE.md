<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/roleplay-status-banner.webp" alt="Roleplay Status &amp; Essentials" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/modrinth.webp" width="126" height="30" alt="Modrinth"></a>
<a style="display: inline-block; float: none;" href="https://www.curseforge.com/minecraft/mc-mods/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/curseforge.webp" width="145" height="30" alt="CurseForge"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/roleplay-status/blob/main/CONFIGURATION.md"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/guide.webp" width="97" height="30" alt="Guide"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/roleplay-status"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/source.webp" width="108" height="30" alt="Source"></a>
<a style="display: inline-block; float: none;" href="https://discord.gg/pcRw79hwey"><img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/branding/community.webp" width="144" height="30" alt="Community"></a><br>
</div>

<p align="center" style="text-align: center;"><strong>Minecraft 1.20.1 · 1.21.1 · 26.3 · 26.4 · 26.4.1<br>Fabric · Forge · NeoForge · Client &amp; Server</strong><br></p>

**Roleplay Status & Essentials** brings character names, status badges, proximity chat, dice rolls and waypoint sharing to Minecraft.

**Quick keys** · **U** opens your status menu · **Y** selects text range · **Right Alt** opens waypoints · **Tab** shows badges

## Meet me at Lantern Gate

You’re playing Vaelith. Alex is four blocks away and Sam is twenty blocks down the road. Here’s how you could play out a scene with the default settings.

> **You** · Press **U**, choose **Open to RP**, then switch to `/rpchat whisper`.<br>
> **[5m] Vaelith** · “Alex, did you hear that behind the gate?”<br>
> **[15m] Alex** · “I’ll check the lock. Send Sam our position.”<br>
> **You** · Type `/rpwaypoint share Sam Lantern Gate`.<br>
> **Sam sees** · [Private waypoint] Vaelith shared Lantern Gate at 120, 64, -30 (minecraft:overworld).<br>
> **You** · Type `/roll 1d20+3 Perception`. A roll of 14 gives you **17**.<br>
> **Sam** · Switches to `/rpchat shout` and types “Wait for me!”

Sam missed the whisper but saw the roll. **Chat, rolls and waypoint sharing have separate ranges.** The example uses sample coordinates and dialogue. For a private text reply, use Minecraft’s `/msg Alex I found the key`. Whisper is audible to everyone in range, and staff can monitor it.

**Update the client and server together.** The mod is standalone. If you already play with Roleplay Status 2.x, keep your world and `config/roleplay_status/` folder. Install it on the server and each client. You can use the core features without Xaero’s Minimap. Adding Xaero lets you pick saved waypoints and import shared locations.

## Install

Install the **same Minecraft version and loader** on your server and each client. Choose one column of loader dependencies for your game version. Remnant 3.1.0 is bundled.

| Minecraft | Java | Fabric API | Forge or NeoForge | Kotlin for Forge |
| --- | --- | --- | --- | --- |
| 1.20.1 | 17 | 0.92.12 | Forge 47.4.20 | 4.13.0 |
| 1.21.1 | 21 | 0.116.19 | NeoForge 21.1.269 | 5.14.0 |
| 26.3 | 25 | 0.168.0 | NeoForge 26.3.0.119 | 6.7.0 |
| 26.4 | 25 | 0.169.4 | NeoForge 26.4.0.34-beta | 6.7.0 |
| 26.4.1 | 25 | 0.170.1 | NeoForge 26.4.1.5-beta | 6.7.0 |

- **Fabric** uses Fabric Loader 0.20.1, Fabric API and Fabric Language Kotlin 1.14.4+kotlin.2.5.0.
- **Forge and NeoForge** use the corresponding Kotlin for Forge build shown above.
- **All loaders** require Fzzy Config 0.7.7 for your game and loader. Use the 26.3 fix3 build on 26.3, the 26.4 build for both 26.4 and 26.4.1, and the 1.21 fix1 build on NeoForge 1.21.1.

For example, a Forge server running 1.20.1 needs `roleplay-status-forge-2.1.0+1.20.1.jar`. Back up your world before changing game versions. A backport does not make newer Minecraft saves safe to downgrade.

When upgrading from the old addon, remove **Status**, **Andromeda Status**, and older **Roleplay Status** JARs. Keep your configuration files. Old Status player selections start fresh; standalone selections persist afterward.

## Character names

Press **U → Character** or type `/rp` or `/rpname`. Enter a name and optional titles in one editor. For **Captain Vaelith of Dawn**, use **Captain** as the prefix and **of Dawn** as the suffix. You can change either title later without changing the name used for lookups.

Enter two to eight comma-separated hex colors such as `#DC143C, #FFB84E, #C5AAFF` to preview a gradient. Apply it to the name or paste preformatted text using `&#RRGGBB` codes from a generator such as [Birdflop](https://birdflop.com/resources/rgb/). Use `/rp reset` to clear the name and titles.

On servers with introductions enabled, stand within five blocks and use `/rp introduce Alex` to reveal your character to Alex. The other player can introduce themselves separately. In anonymous mode, introductions are disabled and other players see a stranger ID. These are roleplay display options. Account names, skins and signed message identities may still be visible to clients and other mods.

Names can have 1–32 visible characters and up to 1,024 characters including formatting in the editor. The server saves your name and six-character ID per world. Remnant is bundled for offline lookups.

### Change your character from chat

Both `/rp` and `/rpname` open the same editor and accept the same subcommands. Use a player’s Minecraft account name for introductions and private waypoint recipients.

| What you type | What changes |
| --- | --- |
| `/rp set Vaelith` | Set your name and keep your existing titles. |
| `/rp prefix Captain` | Add a title before your name, if allowed. |
| `/rp suffix of Dawn` | Add a title after your name, if allowed. |
| `/rp prefix -` or `/rp suffix -` | Remove just that title. |
| `/rp set &#DC143CVae&#FFB84Elith` | Color the first half crimson and the second half gold. |
| `/rp introduce Alex` | Let Alex see your identity when introductions are enabled. |
| `/rp reset` | Clear your character name and both titles. |

For a smooth gradient, enter **Vaelith** in the editor, enter the color stops, click **Apply**, check the preview, then **Save**. You can also paste `<#DC143C>Vaelith`, `&x&D&C&1&4&3&CVaelith` or legacy colors such as `&6Vaelith&r`. Use the editor for long gradients. Color codes don't make two identical names distinct.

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

Try `/rpchat range 15` or press **Tab** after `/rpchat range` and a space to see the server’s configured distances. You can only select a configured range. Your channel is remembered per world by default.

- **Act in character.** Type `/me holds a lantern against the gate`. By default your action reaches the same audience as your chat.
- **Address the whole server.** Switch to `/rpchat global` before sending your message. Return to `/rpchat speak` afterward.
- **Prefer clicking?** Under **U → Configure → Accessibility**, enable **Click to select a chat channel**. You can also toggle **Chat range while typing**.

## Choose your status

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/media/status-menu.webp" alt="Minecraft status screen with a five-minute duration selected" decoding="async" style="width: min(100%, 960px);">
</p>

Choose **Permanent** or cycle through **5, 15, 30 and 60 minutes** before clicking a status. A temporary choice ends when time runs out or you disconnect. Your permanent choice stays saved.

Operators can enable **four custom slots** and choose a name and color for each. **Automatic AFK** is off by default. When enabled, inactivity shows Busy / AFK until you return. A temporary timer keeps running while you’re away.

Under **Configure → Accessibility**, choose small, standard or large Tab badges and optional outlines. **Colorblind mode** takes priority and assigns a distinct shape to each slot.

Press **U** by default (rebindable) to open the status screen. Your selection appears beside your name in the **Tab player list**.

| Status | Default badge | Colorblind shape |
| --- | --- | --- |
| In Character | Green | Solid square |
| Out of Character | Red | Square outline |
| Open to RP | Gold | Plus |
| Busy / AFK | Gray | Dash |
| Event | Purple | Diamond |
| New | Cyan | Triangle |
| Recording | Orange half-square | Right half |
| Streaming | Blue half-square | Left half |

Permanent selections persist across server restarts. Out of Character is the default until you choose another status. A join reminder highlights your bound status key in green.

The **No Sleep** toggle excludes you from the players required to skip the night, respecting the server’s sleeping percentage rule.

## Colorblind-friendly indicators

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/media/colorblind-menu.webp" alt="Status menu with a different shape for each status" decoding="async" style="width: min(100%, 960px);">
</p>
Enable **Colorblind mode** on the U screen or through **Configure → Accessibility**. Each status gets a distinct shape, so color is not the only way to identify it.

**Show status labels** adds a gray status name beside players in Tab. It works independently of colorblind mode and is off by default.

These display preferences apply immediately, save locally, and are available to every player. They do not change other players’ settings.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/media/tab-accessibility-comparison.webp" alt="Standard and colorblind Tab indicator comparison" decoding="async" style="width: min(100%, 750px);">
</p>

*Three original Minecraft screenshots shown in the comparison above: standard indicators, an Out of Character outline, and an Open to RP plus shape. Both colorblind examples show optional status labels.*

Unedited in-game captures: [Standard indicators](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-standard-original.webp) · [Colorblind: Out of Character](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-colorblind-ooc-original.webp) · [Colorblind: Open to RP](https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/tab-colorblind-open-rp-original.webp)

## Nearby dice rolls

Alex needs to beat a difficulty of 12. Type `/roll 2d6+2 Pick the lock`. If the dice land on 4 and 6, the total is **12**. The reason appears alongside the result. A negative modifier works too, as in `/roll d20-2 Climb in armor`.

Use `/roll adv+3 Perception` to keep the higher of two d20s and add three, or `/roll dis Stealth` to keep the lower one.

**Reduced motion** shows the result without spinning. Set the display time to 2–10 seconds under **Configure → Accessibility**. Turning the panel off leaves chat and history available.

Add an optional reason after the dice expression.

| Command | What it does |
| --- | --- |
| `/roll` or `/roll d20` | Roll a twenty-sided die |
| `/roll 2d6` | Roll two six-sided dice |
| `/roll 1d20+3 Stealth check` | Add a modifier and a reason |

Supported dice: **d2, d4, d6, d8, d10, d12, d20, and d100**. Roll up to **20 dice** at once, with modifiers from **−1000 to +1000**.

The server generates every result and shares the total, individual rolls, modifier, and optional reason in chat. Results reach players within **25 blocks**, including the roller, in the **same dimension**. Under **Configure → Dice rolls**, operators can turn rolls off, set a range of 1–256 blocks or adjust the one-second cooldown.

Choose **Configure → Accessibility → Dice color** to customize the pixel-art dice. **Classic** gives each die type its own color, or you can pick one finish for the whole set. The d2 is a coin and the d100 rolls two percentile dice. The percentile pair `00` and `0` means 100. The dice panel shows up to four dice at once and cycles through multiple percentile pairs. Chat lists every result.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/main/docs/media/dice-animation.webp" alt="A ruby d20 rolling for Perception in Minecraft on Fabric" decoding="async" style="width: min(100%, 960px);">
</p>

### Roll history

Open **U → Roll history** (**Rolls** on narrow screens) to search the last 30 rolls you received. Disconnecting clears the list.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/roll-history.webp" alt="Searchable Minecraft roll history showing advantage, disadvantage and regular rolls" decoding="async" style="width: min(100%, 960px);">
</p>

## Move and resize the dice panel

Open **U → Dice HUD** to drag a live preview away from your minimap or other HUD elements.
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

### Share without a saved waypoint

| What you type | Who receives it |
| --- | --- |
| `/rpwaypoint share "Alex Sam" Camp` | Alex and Sam get your current position. Quote the group when names come first. |
| `/rpwaypoint shareat Alex 120 64 -30 Camp` | Alex gets a point in your current dimension. |
| `/rpwaypoint shareat Alex in minecraft:the_nether 12 65 -8 Exit` | Alex gets a Nether point even if you’re in the Overworld. |
| `/rpwaypoint nearbyat ~ ~ ~5 Lookout` | Nearby players get a point five blocks along positive Z from you. |
| `/rpwaypoint nearbyat in minecraft:overworld 120 64 -30 Camp` | Nearby players get an Overworld point. |

Use online account names. Keep the point name to 1–48 characters without colons or formatting codes. If the server restricts sharing to your current position, use `/rpwaypoint nearby Camp` or `/rpwaypoint share Alex Camp`.

### Tab completion

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/roleplay-status/f8ad27b54913e2898c53d83d8959d93b7072666b/docs/media/waypoint-completion.webp" alt="Tab suggests saved waypoint names, matching dimensions and online recipients" decoding="async" style="width: min(100%, 960px);">
</p>

Press **Tab** after the subcommand to find a waypoint. Press Space and Tab for the dimension, then repeat for each private recipient. Keep the quotes around the point and dimension. The two coordinate forms also accept a new name. Use `~ ~ ~` for your position.

**Nearby** means other players within **5 blocks of you** in your dimension, even if the point is elsewhere. Operators can adjust the radius from 1 to 256 blocks and the three-second cooldown. Saved and explicit positions require **Allow sharing other coordinates**, enabled in new configs.

Only the recipients get the coordinates and dimension in chat. You get a delivery count. Xaero’s Minimap adds saved points and imports in the Overworld, Nether and End. Existing player-first commands, quoted groups and `/rpwaypoint saved Alex "Lantern Gate"` still work.

## Configure

Open **U → Configure**. Operators with permission level 2 can edit statuses, AFK timing, sharing ranges and cooldowns. Personal display settings are available to everyone. See the [configuration guide](https://github.com/BareMinimumStudios/roleplay-status/blob/main/CONFIGURATION.md) for JSON files and migration.

### For server operators

| What you type | What you see |
| --- | --- |
| `/rpchat monitor` | Toggle out-of-range chat monitoring for this session, if permitted. Run it again to resume. |
| `/rp whois Vaelith` | Look up the account, ID and current identity. |
| `/rp history Alex` | Review up to 20 recent identity changes. |
| `/remnant get name Alex roleplay_status:identity` | Inspect the bundled Remnant snapshot after Alex logs out. |

**Identity lookups** require permission level 2. Use an account, a character name or an ID such as `#FDD9FB` with `whois` and `history`. The ID stays with the player if they rename their character. The world save is authoritative.

**U → Configure → Proximity chat** lets you rename channels, change their colors and ranges, show distances, names or icons, or hide the tags. You can also control Global, `/me` routing, staff access and cross-dimension monitoring. Under **Character names**, choose whether to allow titles, require introductions, mask identities or audit editor saves with Guardian.

**Before enabling a Discord relay**, test with a player outside your range. A bridge or logging mod may read messages before Minecraft filters recipients. Local chat is not a private channel.

## Credits and license

Roleplay Status & Essentials began as an addon for **Status by Max Henkel**. Version 2 uses its own implementation and does not bundle or require Status.

**Fzzy Config** provides the configuration editor and synchronization.

Code and artwork use the [Bare Minimum License v1.1](https://github.com/BareMinimumStudios/roleplay-status/blob/main/LICENSE). Dependencies retain their own licenses.

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="Sponsor Banner" decoding="async" style="width: min(100%, 750px);"></a>
</p>

Use code **`bareminimum`** to get **25% off your first month**!
