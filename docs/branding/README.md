# Roleplay Status branding

The black-and-white speech bubble with a check mark is drawn on a 32 × 32 grid and enlarged with nearest-neighbor scaling. The banner pairs it with a Segoe UI Bold wordmark. Five matching 30-pixel navigation buttons link both storefronts, the guide, source and community.

- `roleplay-status.webp` is the 512 × 512 storefront logo.
- `roleplay-status-banner.webp` is the 1800 × 480 header for the README and storefront descriptions.
- `roleplay-status.svg` is the vector export of the emblem.
- `src/main/resources/assets/roleplay_status/icon.png` is the 128 × 128 icon bundled in both loader builds.

Run `python scripts/draw_branding.py` with Python 3.11+, Pillow, and Segoe UI fonts to regenerate the assets. Use `--font-dir` to specify the directory containing `segoeui.ttf` and `segoeuib.ttf`. The script draws the branding from primitive shapes and text. It also lays out the three unedited Minecraft screenshots for the accessibility comparison.

CurseForge requires a PNG project logo. Export the WebP logo with Pillow when preparing an upload.

```sh
python -c "from PIL import Image; Image.open('docs/branding/roleplay-status.webp').save('roleplay-status.png', optimize=True)"
```
