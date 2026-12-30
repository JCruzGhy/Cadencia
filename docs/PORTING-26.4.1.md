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

## Worker boundaries

A window snapshot contains copied primitive arrays. The worker sorts a private copy because it can still be running when the fallback starts. One bounded executor serves all views. At the end of the outer renderFrame the owner takes successful results in submission order and computes missing ones locally. There is no blocking wait on a worker. Queue capacity is four pending jobs per configured worker. Queued work holds no renderer, entity or world.

GameRenderer.setLevel, onResourceManagerReload and close invalidate the complete profiling window. A new renderer also changes generation. Generation, frame and pass identify the batch and each piece has a view number. The owner closes obsolete batches before another view can inherit the same number. Minecraft.close shuts down the pool. Frame and view numbers are local to the profiler.

The first three versions only used the pool for diagnostics. Later jobs live inside one synchronous call. The caller cancels unconsumed results in finally or try-with-resources. Never move entity submission or GPU work.

## Stationary trials

FramerateLimitTracker applies a 30 FPS cap after 60 seconds with the AFK option. Stationary virtual controllers can trigger it. The optional scenes script calls onInputReceived after each settling period to reset the timer without changing saved options. Check the final stages for a 33.33 ms plateau on future ports.

## Particle and item experiments

QuadParticleRenderState.Storage stores twelve floats per particle. The first eight describe position, quaternion and scale. The render thread checks them against each callback. Storage.forEachParticle must still run once, as Iris uses it to install per-particle IDs. Successful corners use VertexConsumer directly instead of Sodium's packed quad writer. Test both emissions with shaders.

SubmitNodeStorage.drainPhases drains solid groups before translucent blocks and items. Preview distances at entry, limit the number of pending copies and verify all values before consuming the indices. The thread-local scope is nested and removed on exit. Improved transparency routes through SimpleFeatureRenderPhase and has no such sort.

## Item geometry

ItemModelGenerator bakes a flat item as a front, a back and one quad for each run of edge pixels, so the number of quads grows with the texture: 34 on average with vanilla's 16x and 297 with a 128x pack. getSideFaces reads only the sprite's alpha. The result is a QuadCollection shared by every view until resources reload.

ItemFeatureRenderer.prepareMainSubmit writes each BakedQuad through VertexConsumer.putBakedQuad, for the picture and again for Iris's shadow pass. With Iris 1.12.5 BufferBuilder extends the entity format: iris$beforeNext runs for each vertex and fillExtendedData for each quad, which averages the UVs and computes the tangent from the vertices just written. A generated item has only six normals, so these tangents repeat. The IDs come from CapturedRenderingState at write time.
