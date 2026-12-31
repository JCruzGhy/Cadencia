# Structure

| Source set | What it is | In the jar |
| --- | --- | --- |
| `src/main` | The mod | Yes |
| `src/dev` | Development checks for scripted sessions | No |
| `src/test` | Unit tests, and every mixin on the real classes | No |
| `src/tools` | Log checks run by the build | No |

`src/main` never refers to the others. Couchcraft supplies the optional test world harness. Only a scenes trial compiles `src/dev/scenes` into dev to select the alternate script.

## Packages of the mod (`dev.cadencia`)

- `render` contains reusable index sequences without any camera or world data, and the creatures that a view has extracted, for its shadows.
- `work` owns the bounded executor and ordered batches. Pass isolated snapshots, keep fallback pure and discard expired batches.
- `item` gives flat items simpler sides, and chooses which faces to write by their size on the screen.
- `compat` holds the only calls to other mods, each in a package named by its mod ID. The classes right in `compat` can be used without them: `ShadowPass` asks Iris whether shadows are being drawn, and `FastItems` writes items through Sodium. Only their public APIs.
- `profile` counts frames, views and their phases.
- `mixin` hooks into Minecraft. Use `compat/<mod id>` for optional integrations.

## Rules of the architecture

- Leave player selection, window size, level, controllers, ticks and composition to Minecraft and Couchcraft.
- Follow the renderer instance. A seat can be reused and two players in the same dimension have different client levels.
- Keep live world access and graphics submission on the render thread. Only read server data on its own thread.
- Workers may only see isolated input. Bound the queue and share it across views. Discard old results on world, view or resource changes.
- Preserve ordering and the original path for unsupported cases. Never reduce quality to claim a speedup.
- Each class has one responsibility. Keep the mod usable alone.
