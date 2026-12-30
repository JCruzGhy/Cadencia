package dev.cadencia.item;

import static dev.cadencia.item.GeneratedItems.bake;
import static dev.cadencia.item.GeneratedItems.disc;
import static dev.cadencia.item.GeneratedItems.texture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** On what Minecraft's own generator makes. With the other mods in {@code compatTest}, that is Sodium's. */
@Tag("mixins")
class DetailedQuadsTest {
	@Test
	void aDetailedItemGetsSimplerSidesAndKeepsItsFrontAndBack() throws ReflectiveOperationException {
		List<BakedQuad> full = disc(128, 0);
		DetailedQuads quads = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(full));
		assertEquals(full, quads);
		int previous = full.size();
		for (int divisions : new int[]{64, 32, 16}) {
			List<BakedQuad> simpler = quads.withStepsUpTo(1.0F / divisions);
			assertTrue(simpler.size() < previous, divisions + " divisions: " + simpler.size() + " of " + previous);
			assertSame(full.get(0), simpler.get(0));
			assertSame(full.get(1), simpler.get(1));
			assertTrue(simpler.stream().allMatch(Facing::matches));
			previous = simpler.size();
		}

		assertEquals(full, quads.withStepsUpTo(1.0F / 65.0F));
	}

	@Test
	void simplerSidesAreMinecraftsWhenTheDrawingIsTheSame() throws ReflectiveOperationException {
		List<BakedQuad> small = bake(texture(16, 1), 0);
		List<BakedQuad> simpler = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(bake(texture(16, 8), 0))).withStepsUpTo(1.0F);
		assertEquals(small.size(), simpler.size());
		for (BakedQuad quad : small) {
			assertTrue(simpler.stream().anyMatch(other -> sameCorners(quad, other)), () -> "nothing at " + quad.position0() + " " + quad.position2());
		}
	}

	@Test
	void layersStaySeparate() throws ReflectiveOperationException {
		List<BakedQuad> both = new ArrayList<>(disc(128, 0));
		both.addAll(disc(128, 1));
		List<BakedQuad> simpler = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(both)).withStepsUpTo(1.0F);
		assertEquals(4, simpler.stream().filter(quad -> quad.direction().getAxis() == Direction.Axis.Z).count());
		assertEquals(simpler.size() / 2, simpler.stream().filter(quad -> quad.materialInfo().tintIndex() == 1).count());
	}

	@Test
	void aLayerWithFewTexelsKeepsItsSides() throws ReflectiveOperationException {
		List<BakedQuad> small = bake(texture(16, 1), 1);
		List<BakedQuad> both = new ArrayList<>(disc(128, 0));
		both.addAll(small);
		List<BakedQuad> simpler = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(both)).withStepsUpTo(1.0F);
		assertTrue(simpler.size() < both.size());
		assertEquals(small, simpler.subList(simpler.size() - small.size(), simpler.size()));
	}

	@Test
	void whatIsNotRecognizedStaysAsItIs() throws ReflectiveOperationException {
		List<BakedQuad> disc = disc(128, 0);
		List<BakedQuad> withoutBack = new ArrayList<>(disc);
		withoutBack.remove(1);
		assertSame(withoutBack, DetailedQuads.of(withoutBack));
		List<BakedQuad> withAnotherPart = new ArrayList<>(disc);
		BakedQuad side = disc.getLast();
		withAnotherPart.add(new BakedQuad(
			side.position0().add(0, 0, 0.3F, new Vector3f()), side.position1(), side.position2(), side.position3(),
			side.packedUV0(), side.packedUV1(), side.packedUV2(), side.packedUV3(), side.direction(), side.materialInfo()
		));
		assertSame(withAnotherPart, DetailedQuads.of(withAnotherPart));
		assertSame(List.of(), DetailedQuads.of(List.of()));
	}

	@Test
	void onlyFacesThatLookAwayAreLeftOut() throws ReflectiveOperationException {
		DetailedQuads quads = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(disc(128, 0)));
		for (int turn = 0; turn < 360; turn += 15) {
			Matrix4f pose = new Matrix4f().translate(1.0F, -0.5F, -3.0F).rotateXYZ(0.4F, (float)Math.toRadians(turn), 0.2F).scale(0.5F);
			List<BakedQuad> visible = new ArrayList<>();
			new ItemView(new Matrix4f(), 100_000.0F).addVisible(quads, pose, visible);
			for (BakedQuad quad : quads) {
				if (!visible.contains(quad)) {
					assertTrue(turnedAway(quad, pose), "left out at " + turn);
				}
			}

			assertTrue(visible.size() < quads.size() * 2 / 3, visible.size() + " of " + quads.size());
		}
	}

	@Test
	void anItemInAMirrorKeepsAllItsFaces() throws ReflectiveOperationException {
		DetailedQuads quads = assertInstanceOf(DetailedQuads.class, DetailedQuads.of(disc(128, 0)));
		List<BakedQuad> visible = new ArrayList<>();
		new ItemView(new Matrix4f(), 100_000.0F).addVisible(quads, new Matrix4f().translate(0.0F, 0.0F, -3.0F).scale(-1.0F, 1.0F, 1.0F), visible);
		assertEquals(quads, visible);
	}

	@Test
	void stepsGrowWithTheDistanceAndNeverPassAPixel() {
		float pixelsPerBlock = 771.0F;
		ItemView view = new ItemView(new Matrix4f(), pixelsPerBlock);
		assertEquals(0.0F, view.longestStep(new Matrix4f().translate(0.0F, 0.0F, -0.3F)));
		assertEquals(0.0F, view.longestStep(new Matrix4f().translate(0.0F, 0.0F, 5.0F)));
		float previous = 0.0F;
		for (int distance = 2; distance < 60; distance++) {
			float step = view.longestStep(new Matrix4f().translate(-0.25F, -0.25F, -distance).scale(0.5F));
			assertTrue(step > previous);
			assertTrue(step * 0.5F * pixelsPerBlock / distance <= 1.0F);
			previous = step;
		}

		Matrix4f ahead = new Matrix4f().translate(0.0F, 0.0F, -10.0F);
		Matrix4f aside = new Matrix4f().translate(20.0F, 0.0F, -10.0F);
		assertTrue(view.longestStep(aside) < view.longestStep(ahead) / 2.0F, "the sides of a wide view are stretched");
	}

	/** By the turn of its corners on the screen, as the graphics card does. */
	private static boolean turnedAway(final BakedQuad quad, final Matrix4f pose) {
		Vector3f[] corners = new Vector3f[3];
		for (int i = 0; i < 3; i++) {
			corners[i] = pose.transformPosition(quad.position(i), new Vector3f());
		}

		Vector3f normal = corners[1].sub(corners[0], new Vector3f()).cross(corners[2].sub(corners[0], new Vector3f()));
		return normal.dot(corners[0]) >= 0.0F;
	}

	private static boolean sameCorners(final BakedQuad quad, final BakedQuad other) {
		for (int i = 0; i < 4; i++) {
			Vector3fc corner = quad.position(i);
			boolean found = false;
			for (int j = 0; j < 4; j++) {
				found |= corner.distance(other.position(j)) < 1.0E-4F;
			}

			if (!found) {
				return false;
			}
		}

		return quad.direction() == other.direction();
	}
}
