package dev.cadencia.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cadencia.compat.iris.IrisShadows;
import dev.cadencia.compat.reanimal.GlowLight;
import dev.cadencia.compat.sodium.ItemWriter;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;

/** The faces of an item, all at once. Only with a shader pack: without one, Minecraft and Sodium already have fast ways of their own. */
public final class FastItems {
	private static final boolean POSSIBLE = FabricLoader.getInstance().isModLoaded("iris") && FabricLoader.getInstance().isModLoaded("sodium");
	private static final boolean REANIMAL = FabricLoader.getInstance().isModLoaded("reanimal");
	/** The game never changes it. The development scripts do. */
	static boolean enabled = !Boolean.getBoolean("cadencia.disableFastItems");

	private FastItems() {
	}

	/** @return whether they are written. If not, they have to be written the usual way */
	public static boolean write(final ItemFeatureRenderer.Submit submit, final List<BakedQuad> quads, final Function<RenderType, VertexConsumer> builders) {
		return POSSIBLE && enabled && submit.foilType() != FoilType.SPECIAL && IrisShadows.hasShaderPack()
			&& !(REANIMAL && GlowLight.mayReach(submit)) && ItemWriter.write(submit, quads, builders);
	}
}
