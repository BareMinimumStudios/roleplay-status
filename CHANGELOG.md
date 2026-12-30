# Changelog

This file records notable changes to Roleplay Status & Essentials. The format follows [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/). The version suffix identifies the Minecraft version. Historical dates use the repository release commits.

## [Unreleased]

## [2.1.1+1.21.1] - 2026-12-30

### Added

- Configure custom character names, name colors, gradients, prefix and suffix colors, and text styles in Fzzy Config. Optionally grant individual permissions through LuckPerms.

### Changed

- Bundle Remnant 3.1.1 on every loader for command completion, Forge pack metadata and safer offline snapshots.
- Colors, gradients and formatting now require operator level 2 by default. Restricted styles disappear without deleting saved formatting. Server checks apply to both commands and editor saves.

### Fixed

- Use Kotlin for Forge’s event bus and include pack metadata on Forge 1.20.1.
- Register compatible command arguments, suggestions and permission checks on Fabric and NeoForge 26.4 and 26.4.1.

## [2.1.0+1.21.1] - 2026-12-30

### Added

- Support Fabric and Forge on 1.20.1, Fabric and NeoForge on 1.21.1, 26.3, 26.4 and 26.4.1. Bundle Remnant 3.1.0 for each loader and Minecraft version.
- Choose a color for solid pixel-art dice or keep the Classic palette. Each die tumbles and settles on the server result, including paired percentile dice for d100.
- Open the character editor with U → Character, `/rp` or `/rpname`. Add optional titles, preview hex formatting and generate gradients with up to eight color stops. Both loaders bundle Remnant 3.1.0 for offline identity lookups.
- Add optional introductions, anonymous roleplay IDs, staff name history, Guardian editor auditing and per-player recovery files.
- Hold Y for a radial text chat menu or use `/rpchat`. Choose 5, 15, 25 or 30 meters, or switch to Global.
- Operators receive local messages across dimensions by default. Toggle staff monitoring with `/rpchat monitor`.
- Customize range labels, distances, default channel, staff permissions and `/me` routing in Fzzy Config. Choose distance, channel name, icon or hidden tags with separate channel colors. The monochrome wheel supports three sizes, reduced motion and click selection. A channel indicator appears while typing.

### Changed

- Rename Roleplay Status to Roleplay Status & Essentials. Existing worlds, settings, commands and the `roleplay_status` mod ID stay the same.
- Group status choices, display switches and shortcuts in a compact menu. Highlight the active status with a checkmark and matching outline. Use the same controls for character editing, waypoints, roll history and dice positioning.
- Regular chat and `/me` now start at 15 meters. The server remembers each player's channel per world.
- Update both clients and server to protocol 7. Check outbound Discord relays before enabling them.

## [2.0.7+1.21.1] - 2026-12-10

### Added

- Share a waypoint by name and dimension with nearby players or a private group using the existing /rpwaypoint commands. Search saved Xaero points with Right Alt and select recipients by clicking their names.
- Add four optional server status slots, timed selections, automatic AFK, adjustable badge sizes and outlined indicators.
- Roll with advantage or disadvantage, search the last 30 received rolls, and configure motion and display time.

### Changed

- Update both client and server together for status protocol 4.
- Refresh the status icon, banner and shared storefront page.
- Build with Kotlin 2.5.0, NeoForge 21.1.269, ModDevGradle 2.0.152 and Mixin MCP 1.7.1. Update Fabric Language Kotlin to 1.14.4+kotlin.2.5.0 or Kotlin for Forge to 5.14.0 on both client and server.
- Reuse the immutable status catalog and index duplicate waypoint names during Tab completion.

### Fixed

- Count unique recipients consistently when suggesting names in a group.
- Reject invisible supplementary formatting characters in waypoint names while preserving ordinary emoji.

## [2.0.6+1.21.1] - 2026-12-10

### Added

- Suggest saved Xaero waypoints at every waypoint label. In share and nearby, a suggestion uses the saved coordinates and dimension. In shareat and nearbyat, it fills in the label and keeps the entered coordinates.

### Changed

- Update Gradle to 9.9.4 and refresh the Fabric and NeoForge build dependencies for Minecraft 1.21.1.
- Draw Tab status badges as font glyphs while preserving the status shapes and colors.

### Fixed

- Keep the No Sleep button clear of the pagination arrows on narrow status menus and add padding below the controls.
- Align the dice HUD editor buttons with the size slider.

## [2.0.5+1.21.1] - 2026-12-05

### Added

- Add private and nearby roleplay waypoint sharing with a configurable five-block default range and a cooldown on Fabric and NeoForge. Share privately with up to 16 named players in one command or with everyone nearby. Vanilla dimensions also include Xaero waypoint import text.
- Complete online player names and dimensions in waypoint commands. Share saved Xaero’s Minimap waypoints by name on Fabric and NeoForge.

### Changed

- Adopt the Bare Minimum License v1.1.
- Enable sharing typed coordinates and saved waypoints by default in new server configs. Preserve the value in existing configs.

## [2.0.4+1.21.1] - 2026-11-27

### Changed

- Reduce temporary allocations while drawing the dice HUD.
- Limit nearby roll delivery to players in the roller’s dimension before checking distance.
- Use Kotlin DSL for the Gradle build and explicit imports in the source.
- Organize release notes by change type and validate them before building or publishing.
- Update the README and storefront descriptions for both loaders.

### Fixed

- Preserve Unicode in generated release notes on Windows and Linux.
- Correct garbled punctuation in the documentation and Modrinth release titles.

## [2.0.3+1.21.1] - 2026-11-20

### Added

- Add a draggable dice HUD positioning screen with live preview, a 50–150% size slider, Save/Cancel, and Reset. Open it with U → Position dice.

### Changed

- Save position and size per client in Fzzy Config; scale and clamp the panel to fit the screen after GUI scale or resolution changes. Default to the top-left corner to avoid top-right minimaps.

## [2.0.2+1.21.1] - 2026-11-19

### Added

- Add server-generated nearby dice rolls with optional reasons, a configurable 25-block sharing range, cooldown controls, and optional polyhedral dice animations on Fabric and NeoForge.

## [2.0.1+1.21.1] - 2026-11-15

### Added

- Add client-only colorblind mode with eight unique shapes, readable Tab status labels, a status-screen toggle, and a local Fzzy Accessibility config.
- Show the join reminder automatically, with the bound status key highlighted green.

### Changed

- Update the full Gradle wrapper to stable 9.9.1 and pin the official distribution SHA-256 checksum.
- Address andromeda-mc #68: make Tab status labels independently optional and off by default, preserving colorblind shapes. Optional suffixes use gray text to distinguish them from player names.
- Inset indicators to 6x6 with vertical padding while preserving their Tab slot spacing, including colorblind shapes.
- Align 8-pixel-high Tab indicators with player heads and center them in a 10-pixel slot.
- Restore right-half-square activity indicators for Recording and Streaming, with new orange and blue defaults; preserve saved colors.
- Enable default indicators for online players without requiring a status selection; synchronize all online players on join.
- Include bounded account names in synchronization; update both server and client to 2.0.1.

### Fixed

- Apply indicators after all player-name replacement hooks, including Figura, instead of allowing later hooks to discard them.
- Draw Tab indicators as color blocks with reserved space so resource-pack fonts cannot hide them.
- Preserve TAB formatting and custom fonts; resolve changed UUIDs by unambiguous account names.
- Retry the client handshake and make throttled server snapshots repeatable.

## [2.0.0+1.21.1] - 2026-11-15

### Added

- Add native Fabric and NeoForge builds sharing the Kotlin implementation.
- Implement server-owned player statuses, bounded/versioned packets, request validation, rate limiting, join synchronization, and disconnect cleanup.
- Save status and No Sleep preferences by UUID in each world's `data/roleplay_status.dat`.
- Open the status screen directly with its own rebindable U key and show original colored Tab-list badges.
- Implement No Sleep using the world's sleeping percentage and immediately refresh sleep calculations after changes.
- Add separate loader builds, tests, artifact verification, local build helpers, and Modrinth-only uploads with loader-specific dependencies.

### Changed

- Preserve the existing Fzzy JSON schema, admin editor, color picker, live config sync, and non-destructive Andromeda config migration.
- Keep Gradle 9.8.0 and Java 21; use NeoForge 21.1.266, ModDevGradle 2.0.148, and the compatible NeoForge Fzzy Config build.
- Remove Status and older addon JARs when upgrading. Old Status player selections start fresh; existing labels/colors are retained.

### Removed

- Become a standalone mod; remove Status as a runtime and build dependency.

### Fixed

- Fix incorrectly encoded selected-status checkmarks, pagination arrows, ellipses, and config text; verify UI symbols in both release JARs.

## [1.0.7+1.21.1] - 2026-10-11

### Changed

- Rewrite the mod initialization, status catalog, client runtime, screen, and configuration in Kotlin.
- Preserve existing JSON settings, operator permissions, live synchronization, and Andromeda migration.
- Require Fabric Language Kotlin 1.13.7+kotlin.2.2.21 or newer.
- Use GitHub's native build badge linked to the main-branch workflow.

## [1.0.6+1.21.1] - 2026-10-10

### Added

- Add a flat speech-bubble logo and coordinated project-page assets.
- Add Mixin MCP 1.5.0, automated builds, and manual MC Publish releases to Modrinth only.

### Changed

- Rename Andromeda Status to Roleplay Status across metadata, namespaces, UI, artifacts, and branding.
- Replace the original Status screen before initialization; add responsive layout, selection markers, full-label tooltips, Configure, and Done.
- Use Fzzy Config 0.7.7+1.21 for server-owned editable labels, RGB color picking, permissions, JSON storage, and live synchronization.
- Preserve the No Sleep toggle and migrate legacy labels, colors, and roleplay state IDs.
- Upgrade Gradle to 9.8.0, Fabric Loader to 0.19.5, Fabric API to 0.116.17+1.21.1, and pin Java 21-compatible Loom 1.17.21.

### Fixed

- Sanitize display labels, avoid unnecessary texture rebuilds, and update an open screen when configuration or player state changes.

[Unreleased]: https://github.com/BareMinimumStudios/roleplay-status/commits/main/
[2.1.0+1.21.1]: #2101211---2026-12-30
[2.0.7+1.21.1]: #2071211---2026-12-10
[2.0.6+1.21.1]: #2061211---2026-12-10
[2.0.5+1.21.1]: #2051211---2026-12-05
[2.0.4+1.21.1]: https://github.com/BareMinimumStudios/roleplay-status/blob/main/CHANGELOG.md#2041211---2026-11-27
[2.0.3+1.21.1]: #2031211---2026-11-20
[2.0.2+1.21.1]: #2021211---2026-11-19
[2.0.1+1.21.1]: #2011211---2026-11-15
[2.0.0+1.21.1]: #2001211---2026-11-15
[1.0.7+1.21.1]: #1071211---2026-10-11
[1.0.6+1.21.1]: #1061211---2026-10-10
