package dev.cadencia.item;

import com.mojang.blaze3d.platform.NativeImage;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Flat items made by Minecraft's own generator, or by Sodium's when it is installed. */
public final class GeneratedItems {
	private static final ModelBaker.Interner INTERNER = new ModelBaker.Interner() {
		@Override
		public Vector3fc vector(final Vector3fc vector) {
			return vector;
		}

		@Override
		public BakedQuad.MaterialInfo materialInfo(final BakedQuad.MaterialInfo material) {
			return material;
		}
	};

	private GeneratedItems() {
	}

	public static List<BakedQuad> disc(final int size, final int layer) throws ReflectiveOperationException {
		NativeImage image = new NativeImage(size, size, true);
		for (int i = 0; i < size * size; i++) {
			double x = i % size + 0.5 - size / 2.0;
			double y = i / size + 0.5 - size / 2.0;
			image.setPixel(i % size, i / size, x * x + y * y < size * size / 5.0 ? 0xFFFFFFFF : 0);
		}

		return bake(image, layer);
	}

	/** A drawing of that size, each of its dots as many texels wide as {@code scale}. */
	public static NativeImage texture(final int size, final int scale) {
		NativeImage image = new NativeImage(size * scale, size * scale, true);
		for (int y = 0; y < size * scale; y++) {
			for (int x = 0; x < size * scale; x++) {
				int dotX = x / scale;
				int dotY = y / scale;
				image.setPixel(x, y, dotX + dotY > 6 && dotX * dotY % 7 != 3 ? 0xFFFFFFFF : 0);
			}
		}

		return image;
	}

	public static List<BakedQuad> bake(final NativeImage image, final int layer) throws ReflectiveOperationException {
		return bake(image, layer, null);
	}

	public static List<BakedQuad> bake(final NativeImage image, final int layer, final @Nullable RenderType renderType) throws ReflectiveOperationException {
		SpriteContents contents = new SpriteContents(Identifier.withDefaultNamespace("test"), new FrameSize(image.getWidth(), image.getHeight()), image);
		TextureAtlasSprite sprite = new TextureAtlasSprite(Identifier.withDefaultNamespace("items"), contents, 1024, 1024, 0, 0, 0) {
		};
		BakedQuad.MaterialInfo material = new BakedQuad.MaterialInfo(sprite, null, renderType, renderType, renderType, layer, null, 0);
		QuadCollection.Builder builder = new QuadCollection.Builder();
		Method bake = ItemModelGenerator.class.getDeclaredMethod(
			"bakeExtrudedSprite", QuadCollection.Builder.class, ModelBaker.Interner.class, ModelState.class, BakedQuad.MaterialInfo.class, int.class
		);
		bake.setAccessible(true);
		bake.invoke(null, builder, INTERNER, BlockModelRotation.IDENTITY, material, layer);
		return builder.build().getAll();
	}
}
