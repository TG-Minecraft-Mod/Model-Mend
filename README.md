# Model Mend

Seals transparent pixel seams and flickering lines on 2D item models and blocks across Minecraft `1.12.2`–`26.4.1` (Fabric, Quilt, Forge, NeoForge).

## Features

- **2D item seam fix:** Expands generated side quads and slightly recesses them to close hairline gaps on held, dropped, and framed items (`1.12.2`–`26.4.1`).
- **Block seam / UV shrink fix:** Eliminates or scales `TextureAtlasSprite.uvShrinkRatio()` (`1.15.2`–`1.21.10`) and supports subtle block cuboid expansion (`26.1`–`26.4.1`).
- **Live settings screen:** Open from Mod Menu, OneConfig, or Forge/NeoForge **Mods -> Config** to toggle fixes, tune sliders with a live zoomed seam preview, and click **Apply & Reload**.
- **Client-only & zero required dependencies:** Safe on any vanilla or modded server.

## Building

Requires JDK 25 (`JAVA_HOME`). Run:

```powershell
.\build.ps1
```

This builds all 7 collapsed multi-loader JARs into `jars/`.

## Credits & License

- Inspired by [Model Gap Fix](https://modrinth.com/mod/model-gap-fix) by MehVahdJukaar (MIT License). Model Mend is an independent clean-room implementation.
- Licensed under the [MIT License](LICENSE).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT
