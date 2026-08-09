# LocalCape

[![Build](https://github.com/xibau/LocalCape/actions/workflows/building.yml/badge.svg)](https://github.com/xibau/LocalCape/actions/workflows/building.yml)

LocalCape is a minimal, client-only Fabric mod for Minecraft 26.2. It displays a
cape from the current Minecraft instance folder, allowing you to display any cape you want.
This is purely local, single-player only.

## Features

- Loads one local PNG from `capes/cape.png`.
- Applies the cape only to the local player in single-player.
- Falls back to the vanilla cape when the file is missing or invalid.
- Reloads the cape with Minecraft's `F3+T` resource reload.

## Requirements

- Minecraft 26.2
- Fabric Loader 0.19.3 or newer
- Java 25

## Installation and usage

1. Install Fabric Loader for Minecraft 26.2.
2. Put the LocalCape JAR in the instance's `mods` directory.
3. Create a `capes` directory inside the Minecraft instance directory.
4. Add a PNG named `cape.png` to that directory.

For Prism Launcher, the cape path is normally:

```text
<Prism instance>/.minecraft/capes/cape.png
```

Replace or remove the PNG while Minecraft is running, then press `F3+T` to
reload it. The cape is intentionally local: other players cannot see it.

## Credits

LocalCape is a heavily stripped fork of
[FabricTailor](https://github.com/samolego/FabricTailor) by samo_lego and its
contributors. The original project provided the foundation from which the
local-only cape implementation was derived.

## License

Licensed under the GNU Lesser General Public License v3.0. See
[LICENSE](LICENSE).
