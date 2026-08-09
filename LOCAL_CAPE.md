# LocalCape status and roadmap

## Current status

LocalCape is a working MVP for Minecraft 26.2. The original FabricTailor codebase
has been reduced to a client-only local cape loader with no Fabric API runtime
dependency.

### Implemented

- Load `capes/cape.png` from the active Minecraft instance.
- Decode and register the PNG as a dynamic Minecraft texture.
- Apply the cape only to the local player in an integrated single-player server.
- Preserve the vanilla cape when the local image is absent or invalid.
- Reload a replaced or removed image through `F3+T` without restarting.
- Release the previous dynamic texture before loading its replacement.
- Build on Linux with Gradle, Java 25, Fabric Loader 0.19.3, and Minecraft 26.2.

### Intentional MVP limits

- One fixed cape filename.
- No in-game configuration or selection screen.
- No cape preview, validation UI, or user-facing error notification.
- No multiplayer cape distribution or visibility to other players.
- No automatic file watching.
- No automated runtime tests yet; verification is currently build plus manual
  in-game testing.

## Potential future features

### Near term

1. Add a small configuration file for a custom cape filename or directory.
2. Add a keybind to enable or disable the local cape.
3. Surface load failures with a concise toast or chat message.
4. Validate common cape dimensions and report actionable warnings.
5. Add release automation and attach built JARs to GitHub releases.

### Cape selection

1. Scan the `capes` directory for PNG files.
2. Add a keybind to cycle through discovered capes.
3. Persist the selected cape between sessions.
4. Add a lightweight selection screen with filenames and previews.
5. Add thumbnail caching and keyboard-accessible navigation if the library grows.

### Quality and compatibility

1. Add unit coverage around path selection and reload state where mappings allow.
2. Add integration or GameTest coverage for texture lifecycle behavior.
3. Test compatibility with popular renderer and skin customization mods.
4. Document supported image dimensions and animated-cape expectations.
5. Track future Minecraft, Fabric Loader, Loom, and Java updates.

### Long-term possibility

Multiplayer visibility would require an explicit protocol, server support, and
the mod on receiving clients. It is outside the privacy-preserving, client-only
scope of the MVP and should remain a separate opt-in design if pursued.

## MVP architecture

- `LocalCapeClient` owns the cape path, dynamic texture, and reload lifecycle.
- The client mixin source patches the local player's returned skin and reloads
  the texture after resource packs reload.
- `localcape.mixins.json` registers both client mixins.

## Release readiness

- [x] LocalCape mod ID, package, artifact, and metadata branding.
- [x] GitHub source and issue URLs target `xibau/LocalCape`.
- [x] Generated build, IDE, runtime, environment, and recovery files are ignored.
- [x] Linux-only Gradle wrapper workflow.
- [] Manual in-game smoke test with a valid, missing, replaced, and invalid PNG.
- [ ] Tag the first release after the smoke test succeeds.