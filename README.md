# Model Mend

Seals transparent pixel seams and flickering lines on 2D item models and blocks across Minecraft `1.12.2+` (Fabric, Quilt, Forge, NeoForge).

## Screenshots

![Seam-free held 2D items](docs/images/gallery-1-held.png)
*Held diamond sword with zero pixel seams in first person.*

![Clean item frames](docs/images/gallery-2-frames.png)
*Framed swords, pickaxe, and golden apple with solid edges.*

![Third-person view](docs/images/gallery-3-camp.png)
*Solid 2D items in third person with no edge flicker.*

## How it works

1. Download the JAR for your loader and Minecraft version from [Releases](../../releases) and drop it into `mods/`.
2. Launch Minecraft — 2D held, dropped, and framed items plus block UV seams are sealed automatically.
3. Open **Model Mend** settings from **Mod Menu** (Fabric/Quilt), **OneConfig**, or **Mods -> Config** (Forge/NeoForge) to preview and tune item expansion, recess, block expansion, or UV shrink scale, then click **Apply & Reload**.

## Pack before you go

Works on: **Client only** (safe on any vanilla or modded server; no Fabric API, QSL, or server installation required).

## Building

Requires JDK 25 (`JAVA_HOME`). Run:

```powershell
.\build.ps1
```

This builds all 7 collapsed multi-loader JARs into `jars/`.

## Bugs and credits

Report bugs on [GitHub Issues](https://github.com/TG-Minecraft-Mod/Model-Mend/issues) or join [Discord](https://discord.gg/wQ7ec6Jrbq).

Made by **TG**. Inspired by [Model Gap Fix](https://modrinth.com/mod/model-gap-fix) by MehVahdJukaar (MIT License) — Model Mend is an independent clean-room multi-loader implementation. Licensed under the [MIT License](LICENSE).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT
