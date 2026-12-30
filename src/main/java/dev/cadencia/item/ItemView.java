package dev.cadencia.item;

import dev.cadencia.compat.ShadowPass;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Which faces of an item to write, by its size on the screen of the player who is being drawn. Only while a world or its shadows are
 * prepared: the hand and the menus always get them all.
 */
public final class ItemView {
	public static final boolean ENABLED = !Boolean.getBoolean("cadencia.fullItems");
	/**
	 * In blocks. Edges move half of it at most, which is less than a texel of the shadow maps. A little over 1/64, or what lies on the
	 * ground, which is half a block wide, would change back and forth as it turns.
	 */
	private static final float SHADOW_STEP = 0.016F;
	/** In blocks. The eye is not exactly where the poses say: walking moves it a little in the projection. */
	private static final float EYE_MARGIN = 0.25F;
	/** From the middle of an item to its corner. */
	private static final float RADIUS = 0.71F;

	/** The game never changes it. The gallery of the development scripts does. */
	static boolean simpler = true;
	private static @Nullable ItemView current;
	private static final List<BakedQuad> VISIBLE = new ArrayList<>();

	private final Matrix4fc rotation;
	private final float pixelsPerBlock;

	/** @param pixelsPerBlock what a block takes at a distance of one block */
	ItemView(final Matrix4fc rotation, final float pixelsPerBlock) {
		this.rotation = rotation;
		this.pixelsPerBlock = pixelsPerBlock;
	}

	/** Until {@link #end}, what is prepared is the world as that camera sees it. */
	public static void begin(final CameraRenderState camera, final int screenHeight) {
		current = new ItemView(camera.viewRotationMatrix, Math.abs(camera.projectionMatrix.m11()) * screenHeight / 2.0F);
	}

	public static void end() {
		current = null;
		VISIBLE.clear();
	}

	/** The faces to write. Only valid until the next call. */
	public static List<BakedQuad> choose(final ItemFeatureRenderer.Submit submit) {
		List<BakedQuad> all = submit.quads();
		if (!simpler || !(all instanceof DetailedQuads quads)) {
			return all;
		}

		if (ShadowPass.isActive()) {
			return quads.withStepsUpTo(SHADOW_STEP / scale(submit.pose().pose()));
		}

		if (current == null) {
			return quads;
		}

		VISIBLE.clear();
		current.addVisible(quads, submit.pose().pose(), VISIBLE);
		return VISIBLE;
	}

	void addVisible(final DetailedQuads quads, final Matrix4fc pose, final List<BakedQuad> visible) {
		List<BakedQuad> enough = quads.withStepsUpTo(this.longestStep(pose));
		if (pose.determinant3x3() <= 0.0F) {
			// In a mirror, the graphics card drops the other faces.
			visible.addAll(enough);
			return;
		}

		Matrix4f toModel = pose.invertAffine(new Matrix4f());
		Facing.addVisible(enough, toModel.getTranslation(new Vector3f()), EYE_MARGIN * scale(toModel), visible);
	}

	/** The length, where 1 is the width of the item, that takes a pixel at most. None when the eye is almost on it. */
	float longestStep(final Matrix4fc pose) {
		float scale = scale(pose);
		Vector3f middle = this.rotation.transformPosition(pose.transformPosition(new Vector3f(0.5F)));
		float depth = -middle.z() - RADIUS * scale;
		if (depth <= 0.0F) {
			return 0.0F;
		}

		// Towards the sides of a wide view things are stretched, so the depth alone is not enough.
		float stretch = Math.max(1.0F, middle.length() / depth);
		return depth / (this.pixelsPerBlock * stretch * scale);
	}

	/** The longest that a side of the model gets. */
	private static float scale(final Matrix4fc pose) {
		float x = Vector3f.lengthSquared(pose.m00(), pose.m01(), pose.m02());
		float y = Vector3f.lengthSquared(pose.m10(), pose.m11(), pose.m12());
		float z = Vector3f.lengthSquared(pose.m20(), pose.m21(), pose.m22());
		return (float)Math.sqrt(Math.max(x, Math.max(y, z)));
	}
}
