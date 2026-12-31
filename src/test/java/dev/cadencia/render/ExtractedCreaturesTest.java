package dev.cadencia.render;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.cow.Cow;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sun.misc.Unsafe;

class ExtractedCreaturesTest {
	private final ExtractedCreatures creatures = new ExtractedCreatures();

	@BeforeAll
	static void theGameKnowsItsCreatures() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void aShadowGetsWhatItsPictureHad() throws ReflectiveOperationException {
		Entity cow = creature();
		EntityRenderState state = new EntityRenderState();
		this.creatures.add(cow, state);
		assertSame(state, this.creatures.get(cow));
	}

	/** Two of the same kind may say that they are equal: the client worlds of two players number them alike. */
	@Test
	void theSameCreatureForAnotherPlayerIsAnotherOne() throws ReflectiveOperationException {
		this.creatures.add(creature(), new EntityRenderState());
		assertNull(this.creatures.get(creature()));
	}

	@Test
	void nothingIsLeftForTheNextFrame() throws ReflectiveOperationException {
		Entity cow = creature();
		this.creatures.add(cow, new EntityRenderState());
		this.creatures.clear();
		assertNull(this.creatures.get(cow));
	}

	/** Without a world. Two of them have the same number, zero, and Minecraft compares them by it. */
	private static Entity creature() throws ReflectiveOperationException {
		var unsafe = Unsafe.class.getDeclaredField("theUnsafe");
		unsafe.setAccessible(true);
		return (Entity)((Unsafe)unsafe.get(null)).allocateInstance(Cow.class);
	}
}
