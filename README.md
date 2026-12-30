<h1 align="center">Cadencia</h1>

<p align="center"><strong>Profile client views and avoid repeated render preparation in Minecraft.</strong></p>
<p align="center">Minecraft Java 26.4.1 · Fabric Loader 0.20.1+ · Java 25 · <a href="LICENSE">MIT</a></p>

<p align="center"><a href="#setup">Setup</a> · <a href="#how-it-works">How it works</a> · <a href="#build-from-source">Build</a> · <a href="docs/PLAN.md">Plan (ES)</a></p>

## Setup

Install the regular Cadencia jar in a Fabric client. Use one version at a time. No server install or Fabric API required.
Enable diagnostics with the JVM argument `-Dcadencia.profile=true`. Runs without Couchcraft, Sodium, Iris or Radiante.

## How it works

Cadencia reuses renderer iterables and skips redundant sorting for already ordered translucent batches. Disable both with `-Dcadencia.disableReuse=true`.
Flat items (dropped, in frames, in someone's hand) get simpler sides in shadows, and in the picture once their steps are smaller than a pixel. Their front and back never change, and up close, in your hand and in menus they are drawn as always. Useful with detailed textures: Minecraft gives an item a face for each piece of its edge, about 300 at 128x. Disable it with `-Dcadencia.fullItems=true`.
With a shader pack, items are written at once through Sodium's public API, as fast as creatures, and those of a material go together. With Entity Model Features, each animation asks a creature for its variables once instead of dozens of times. Neither changes the picture. `-Dcadencia.disableFastItems=true` and `-Dcadencia.disableReuse=true` turn them off.
The profiler follows each GameRenderer through extraction and drawing. See [settings](docs/AJUSTES.md) for units and nested stages.
The profiler can analyze copied samples on a bounded worker pool. Set `-Dcadencia.workers=0` for synchronous reports (default 2, maximum 6). No worker starts with profiling off. Drawing and game state stay on the render thread. See [compatibility](docs/MODS.md) for tested combinations and [changes](docs/CAMBIOS.md) for measurements.

## Build from source

Run `./gradlew.bat build` on Java 25. The mod is in `build/libs/`. See [development](CLAUDE.md) for the isolated Couchcraft trial.
Build scaffolding, style rules and mixin tests adapted from Couchcraft under the MIT license. No remote or automatic publishing required.
