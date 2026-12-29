# Inside Minecraft 26.4.1

## Frame boundaries

Minecraft.renderFrame(boolean) can run outside runTick. Count intervals between outer calls and unwind scopes on exceptions.
GameRenderer.extract(DeltaTracker, boolean) and render() identify the same renderer. Couchcraft extracts every visible player before drawing them and closes guest renderers on departure. Minecraft ticks and GpuSurface.present are outside those scopes.

LevelExtractor.extractVisibleEntities and extractVisibleBlockEntities read live dispatchers. FeatureRenderDispatcher.prepareFrame is also used by Iris shadows and hand rendering. These hooks measure inclusive time. StagedVertexBuffer holds mutable draw state and upload touches RenderSystem.

## Other mods

Sodium 0.9.4 has static cuboid scratch arrays. Iris 1.12.5 captures IDs on model submissions but installs them in CapturedRenderingState and uses shared ImmediateState flags. Never invoke these paths concurrently. Radiante can replace world submission while preserving overlay hooks. Do not infer tracing from the presence of its jar.

## Verification

Run the mixin tests on the actual mapped classes. Recheck descriptors, method bodies, timing boundaries, camera identity and resource ownership on every port. A transformed class alone cannot establish visual correctness.

## Reuse

FeatureRendererMap.values builds a filtered iterable over the backing array. Reuse that iterable, never an iterator. Invalidate before put because it can replace the array. Each owner keeps its own reference.

TranslucentFeatureRenderPhase.sortIndices orders distances using descending Float.compare, then ascending submission index. A non-increasing batch already meets both conditions. Only the read-only loop inside sortInto borrows the matching sequence, leaving emission, flags and clearing to Minecraft. A shared table for lengths 0 to 256 has 32,896 integers (128.5 KiB plus array overhead). Longer or unordered batches use the original method. Recheck consumers and comparators on port.
