# Release Roleplay Status & Essentials

1. Set the complete mod version in `gradle.properties`. Move published changes from `## [Unreleased]` into a dated heading such as `## [2.1.0+1.21.1] - 2026-12-30`, keeping the newest release first and grouping entries under change categories such as Added, Changed, or Fixed.
2. Follow the [build matrix](README.md#install). Keep `minecraft_version=1.21.1` as the reference target. Release staging replaces only the game suffix, using the same changelog for every target.
3. Build with `./scripts/build.ps1 -Minecraft 26.4.1` or `bash scripts/build.sh -PminecraftTarget=26.4.1`. The default is 1.21.1. Run the game checks below on each selected loader before release.
4. Push the reviewed changes. **Build and verify** runs all five targets on pushes and pull requests. You can also select a single version manually.
5. Open **Actions → Prepare or publish** and select a version. Choose **prepare** to download both JARs, `CHANGELOG.md` and `SHA256SUMS.txt` from the run artifacts. No storefront secrets are required for this check.
6. Choose `modrinth`, `curseforge`, `github` or `all` to publish. Select `alpha`, `beta` or `release`. Storefront uploads can target one loader or both. GitHub always attaches both JARs and tags the selected version, for example `v2.1.0+26.4.1`.

## Bundled Remnant

Each build embeds the published Remnant 3.1.1 JAR for its loader and Minecraft version. Fabric uses nested JARs and Forge and NeoForge use JarJar. Release staging checks the loader registration, mod metadata and license before upload. The publish workflow marks Remnant as embedded on Modrinth and CurseForge. Players do not need a separate download.

## Queue and retry

The workflow queues up to 100 pending runs per Minecraft version. Each version can run independently. Storefront loader uploads run one at a time within a release. Queuing a duplicate does not make an upload idempotent. Retry only the failed destination and loader. Regular pushes and tag pushes do not publish.

- Modrinth project `v5aMEMjW` requires `MODRINTH_TOKEN` with version upload access.
- CurseForge project `1834639` requires `CURSEFORGE_TOKEN` with upload access.
- GitHub Releases uses the workflow token with contents write permission.

Both storefronts use `<mod-version>+<minecraft>-<loader>`, for example `2.1.0+1.20.1-forge`. Source JARs are excluded. Updating the public descriptions and icons is a separate step.

## CurseForge listing metadata

Use the [CurseForge author dashboard](https://authors.curseforge.com/#/projects/1834639/files) with the Bare Minimum Studios publishing account.

| Field | Value |
| --- | --- |
| Game and project type | Minecraft, Mods |
| Project name | Roleplay Status & Essentials |
| Summary | Choose a roleplay name and status, chat by distance, roll dice and share waypoints with nearby players. |
| Description | Paste [MOD_PAGE.md](docs/MOD_PAGE.md) in Markdown mode. The same description works for both storefronts. |
| Logo | [512 × 512 PNG](docs/branding/icon.png) |
| License | Bare Minimum License v1.1 ([text](LICENSE)) |
| Environment | Client and server |
| Source | https://github.com/BareMinimumStudios/roleplay-status |
| Issues | https://github.com/BareMinimumStudios/roleplay-status/issues |

When uploading manually, match the game version and loader in each filename. Include the staged changelog and the loader dependencies in the [installation table](README.md#install).

Export the current notes for a manual upload with `python scripts/release_notes.py --output build/release-notes.md`.

## In-game checks

- On both loaders, verify that status badges, the join reminder, and No Sleep work with two clients. Reconnect and confirm saved choices persist.
- Check the status menu at different GUI scales. Verify keyboard navigation, clipped-label tooltips, and the dice HUD preview, save, and cancel controls.
- Verify that operators can edit server config in game and that accepted settings synchronize to players.
- On both loaders, test private and nearby waypoint delivery, saved Xaero suggestions and import, and the dice HUD.

## Authentication errors

For HTTP 401, replace `MODRINTH_TOKEN` with a valid Modrinth token with **Create versions** (`VERSION_CREATE`) scope. Its owner must own the project or have upload permission on its team/organization. A nonempty secret does not prove access. Never commit or paste tokens into logs, issues, or chat.
