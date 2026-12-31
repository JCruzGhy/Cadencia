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

The pool is only used for diagnostics. Never move entity submission or GPU work.

## Stationary trials

FramerateLimitTracker applies a 30 FPS cap after 60 seconds with the AFK option. Stationary virtual controllers can trigger it. The optional scenes script calls onInputReceived after each settling period to reset the timer without changing saved options. Check the final stages for a 33.33 ms plateau on future ports.

## Particle corners and translucent order in other threads

Tried in 0.4.0 and removed in 0.5.0, in commit 10ce466 if they are ever needed. The order of translucent items is asked for microseconds after the distances are known, so a worker was in time for 3 batches of 3356. Corners were in time, but Storage.forEachParticle still has to run on the render thread, as Iris uses it to install per-particle IDs, and copying and checking the values costs what rotating them saves. The numbers are in MEDIDAS.

## Item geometry

ItemModelGenerator bakes a flat item as a front, a back and one quad for each run of edge pixels, so the number of quads grows with the texture: 34 on average with vanilla's 16x and 297 with a 128x pack. getSideFaces reads only the sprite's alpha. The result is a QuadCollection shared by every view until resources reload.

ItemFeatureRenderer.prepareMainSubmit writes each BakedQuad through VertexConsumer.putBakedQuad, for the picture and again for Iris's shadow pass. With Iris 1.12.5 BufferBuilder extends the entity format: iris$beforeNext runs for each vertex and fillExtendedData for each quad, which averages the UVs and computes the tangent from the vertices just written. A generated item has only six normals, so these tangents repeat. The IDs come from CapturedRenderingState at write time.

Sodium 0.9.4 wraps bakeSideFaces and never calls getSideFaces, so a hook there does nothing with it installed. Cadencia recognizes the finished quads instead, where CuboidItemModelWrapper splits them: a front at z 8.49/16, a back at 7.51/16 (from corner to corner) and sides between 7.5 and 8.5, all with one MaterialInfo. Recheck those numbers on every port. FlatLayer returns nothing when they change, and items are drawn as always.

ItemQuads.split copies its lists, so DetailedQuads replaces them afterwards. The list that ItemFeatureRenderer.Submit carries is still that object. Continuity and Fabric's renderer API wrap or replace the list for emissive items and meshes: those keep all their faces. The outline pass uses ItemQuads.all, which is untouched.

Every item pipeline culls back faces, and Iris keeps that in the picture but not in its shadow pass (PipelineState.cull). That is why faces that look away are only left out of the picture. LevelRenderer.render prepares the world, GameRenderer the hand and GuiItemAtlas or PictureInPictureRenderer the menus: ItemView is only active in the first. Poses there are relative to the camera, without its rotation. Bobbing is in the projection, so the real eye is up to about 0.1 blocks away from their origin.

## Writing items with a shader pack

Iris changes the format argument of the BufferBuilder constructor before Minecraft computes entityFormat, so with a pack that field is false for entities. Sodium 0.9.4 only encodes a BakedQuad at once when it is true, and otherwise leaves it to VertexConsumer.putBakedQuad, one value at a time, with Iris completing each quad in endLastVertex. ModelPart cubes don't look at that field: they go through VertexBufferWriter.sodium$push with the ENTITY format, and Iris registers a serializer from it to its own. ItemWriter does the same with items. Both ways write the same bytes, except that normals may differ by one step in 127. Iris takes the normal of items from the corners, which turns around in a mirror, so those poses go the old way. Mark the sprite as active: Sodium only moves the animated ones that are in sight.

StagedVertexBuffer has one BufferBuilder open at a time. SimpleFeatureRenderPhase, the one for solid things, groups what implements BatchableSubmit by its key, and only ModelFeatureRenderer.Submit did. Translucent phases ignore the key and keep their order.

## Entity Model Features

EMFMath.getEntityVariable and setEntityVariable call variableMap on the creature for each variable. Its map depends on the creature, on whether it is a first-person hand and on EMFState.isInGui, and none of them changes inside ASMAnimationHandler.animateInnerNoLOD. Checked on 58.7 million calls among creatures: always the same map. Its mixin config is not required, so another version of the mod goes back to asking.

### Animated twice

LivingEntityRenderer.submit animates the creature before anything else (MixinLivingEntityRenderer.falseAnimation, through EMFModelPartRoot.animateNoPause), so that its layers and shadow know where things are. EMFModelPartWithState.render animates it again when ModelFeatureRenderer writes it. EMFModelPartRoot compares lastMobCountAnimatedOn with EMFManager.entityRenderCount to do it once, but since 26.4 the two happen in different phases and every other creature has been counted in between. With the whole combination: 1.65 ms and 1.62 ms per frame.

ASMAnimationHandler keeps the last result of each creature by UUID for its level of detail, and animateInnerLOD applies it without working anything out. That is the way to reuse the first one. Animations that add frame_time to a variable advance on each run, so skipping one changes their speed: getFrameTime is the length of the frame and doesn't know how many times it is asked.

EMFLODHandler never skips villagers, horses and blazes, and lets whoever draws share the timer and the result of a creature, so two players already share those that are more than animationLODDistance away. retainDetailOnLowFps multiplies the level of detail by FPS / 60 under 59 FPS: the slower the game, the more it animates.

## Re:Animal

Its ColoredGlow tints whatever is near a glow stick or a jellyfish: models in SubmitNodeCollection.submitModel, blocks in BlockModelFeatureRenderer.Submit.tintColor and items inside ItemFeatureRenderer.prepareMainSubmit. ItemWriter replaces the last one, so those are written the old way when tintAtPose gives anything but -1.

## Faces written one by one after others at once

MixinBufferBuilder, in Iris, counts vertices in endLastVertex to complete each face with its normal, tangent and middle, and skips one after Sodium has pushed several. It raises that flag at the end of a method called push, with require = 0, and Sodium 0.9.4 calls it sodium$push. BufferBuilderMixin raises it there. Without it, whatever is written corner by corner after a push in the same builder is a vertex off, and so is all that follows.

## Shadows of creatures

ShadowRenderer.extractVisibleEntities calls EntityRenderDispatcher.extractEntity again, inside LevelRenderer.render, with the partial tick that LevelExtractor.extractVisibleEntities used in GameRenderer.extract. Of all the renderers and models of the game, only BabyDonkeyModel writes to the state while drawing, and always the same. The own player is not in the picture in first person, so it is extracted for its shadow.

## Losing the graphics card

With the whole combination and a shader pack, entering a world sometimes ends in VK_ERROR_DEVICE_LOST or in "6s timeout reached when waiting for VK semaphore". Always in the first frames, within a second of Iris making its two 8192 atlases and Sodium starting its workers. Seen 3 times in 48 games without Cadencia and 3 in 10 with it, too few to say that it makes it more frequent. Never in 124 games with Cadencia and fewer mods. Driver 621.14.

The cause is not known. Iris 1.12.5 has a mistake that could be it. VulkanSamplerHeap.Frame.write skips a descriptor when it equals the last one written in its place, and it compares views by their handle. The driver reuses the handles of destroyed views, and Minecraft destroys them between submissions, so a new texture can be taken for the old one and its descriptor is left pointing at what is gone. VulkanRenderPassCache does forget its framebuffers when a view is destroyed. Couchcraft clears what is remembered at each submission (VulkanSamplerHeapFrameMixin, branch fix/iris-vulkan-0.8.2-beta.1). A test reproduces the skipped write. None of the 22 games played since has failed, 15 of them with that change, after restarting the computer. 13 counted those mistakes and saw none.

Where it stops: both timeouts show the end of a pass named Terrain, and ShadowRenderer gives that name to the three it draws. What comes next is the mipmaps of the shadow maps and the shadowcomp programs, which in Complementary work out colored light. COLORED_LIGHTING is at 192. Turning it off would be the next thing to try.

After any crash in a world the game can hang: Minecraft.emergencySave waits for the server, the server waits for Xaero's World Map (WorldDataHandler.onServerWorldUnload), and its thread waits for the render thread (BlockStateShortShapeCache.scheduleAndGet).

## Other things that stop the game

spark's background profiler, on by default, uses its Java engine on Windows: a thread dump every 10 ms, each one a safepoint. FramerateLimitTracker's 30 FPS after a minute without input also applies to the performance script, whose virtual controllers stay still.
