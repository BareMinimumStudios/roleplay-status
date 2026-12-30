# Roleplay Status & Essentials branding

The ruby d20 is drawn on a 32 × 32 grid. The banner uses Georgia lettering, a burgundy frame and the last frame of the mod’s dice renderer preview in `docs/media/dice-shapes.webp`. The five navigation buttons are 30 pixels tall.

- Upload [icon.png](icon.png) to Modrinth and CurseForge. Both loader JARs use the same 512 × 512 PNG.
- [roleplay-status.svg](roleplay-status.svg) and [roleplay-status.webp](roleplay-status.webp) are alternative icon formats.
- [roleplay-status-banner.webp](roleplay-status-banner.webp) is the 1800 × 600 header for the README and shared mod page.

## Regenerate

Run these commands from the repository root on Windows with PowerShell, Georgia and Node.js installed. The script exports lossless WebP files and lays out the three original Tab screenshots at native resolution.

```powershell
npm.cmd install --prefix "$env:TEMP/roleplay-brand" --no-audit --no-fund sharp@0.34.5
$env:NODE_PATH = "$env:TEMP/roleplay-brand/node_modules"
./docs/branding/render.ps1
```
