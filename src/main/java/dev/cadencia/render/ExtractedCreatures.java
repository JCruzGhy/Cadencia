package dev.cadencia.render;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * The creatures that a view has just extracted for its picture, so that their shadows are drawn from the same render state instead of working
 * it out again. Each view has its own, from when it begins to when its shadows have taken what they need. Render thread only.
 */
public final class ExtractedCreatures {
	/** The game never changes it. The development scripts do. */
	static boolean enabled = !Boolean.getBoolean("cadencia.disableReuse");
	private final Map<Entity, EntityRenderState> states = new Reference2ObjectOpenHashMap<>();

	public void clear() {
		this.states.clear();
	}

	public void add(final Entity creature, final EntityRenderState state) {
		if (enabled) {
			this.states.put(creature, state);
		}
	}

	/** Null when the picture doesn't have it, because only its shadow is in sight. */
	public @Nullable EntityRenderState get(final Entity creature) {
		return this.states.get(creature);
	}

	/** The part of Minecraft that extracts a view, for whoever draws its shadows. */
	public interface Holder {
		ExtractedCreatures cadencia$creatures();
	}
}
