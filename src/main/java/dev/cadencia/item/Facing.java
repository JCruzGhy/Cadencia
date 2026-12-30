package dev.cadencia.item;

import java.util.List;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Which faces look at the eye. The graphics card drops the others from the picture anyway, after the work of writing them. */
final class Facing {
	private static final float FLAT = 1.0E-5F;

	private Facing() {
	}

	/** Whether the graphics card sees that quad from the side its direction says, and only from there. */
	static boolean matches(final BakedQuad quad) {
		Direction direction = quad.direction();
		float plane = along(direction, quad.position0());
		for (int i = 1; i < BakedQuad.VERTEX_COUNT; i++) {
			if (Math.abs(along(direction, quad.position(i)) - plane) > FLAT) {
				return false;
			}
		}

		Vector3f edge = quad.position1().sub(quad.position0(), new Vector3f());
		return along(direction, edge.cross(quad.position2().sub(quad.position0(), new Vector3f()))) > 0.0F;
	}

	/**
	 * Adds to {@code visible} those that can be seen.
	 *
	 * @param eye in the space of the model
	 * @param margin how far from there the eye may really be
	 */
	static void addVisible(final List<BakedQuad> quads, final Vector3fc eye, final float margin, final List<BakedQuad> visible) {
		for (int i = 0; i < quads.size(); i++) {
			BakedQuad quad = quads.get(i);
			if (along(quad.direction(), eye) - along(quad.direction(), quad.position0()) > -margin) {
				visible.add(quad);
			}
		}
	}

	private static float along(final Direction direction, final Vector3fc vector) {
		return vector.dot(direction.getUnitVec3f());
	}
}
