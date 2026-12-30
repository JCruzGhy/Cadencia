package dev.cadencia.compat.entity_model_features;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

@Tag("compat")
class AnimationVariablesTest {
	@Test
	void aCreatureIsAskedOnceAndNeverGetsTheVariablesOfAnother() {
		AtomicInteger asked = new AtomicInteger();
		Map<String, Float> own = new HashMap<>();
		Map<String, Float> others = new HashMap<>();
		EMFEntityRenderState creature = creature(own, asked);
		EMFEntityRenderState rider = creature(others, new AtomicInteger());
		assertNull(AnimationVariables.of(creature));
		AnimationVariables.during(creature, () -> {
			assertSame(own, AnimationVariables.of(creature));
			assertNull(AnimationVariables.of(rider));
			AnimationVariables.during(rider, () -> {
				assertSame(others, AnimationVariables.of(rider));
				assertNull(AnimationVariables.of(creature));
			});
			assertSame(own, AnimationVariables.of(creature));
		});
		assertNull(AnimationVariables.of(creature));
		assertEquals(1, asked.get());
	}

	@Test
	void anAnimationThatFailsLeavesNothingBehind() {
		EMFEntityRenderState creature = creature(new HashMap<>(), new AtomicInteger());
		assertThrows(IllegalStateException.class, () -> AnimationVariables.during(creature, () -> {
			throw new IllegalStateException("a broken animation");
		}));
		assertNull(AnimationVariables.of(creature));
	}

	private static EMFEntityRenderState creature(final Map<String, Float> variables, final AtomicInteger asked) {
		return (EMFEntityRenderState)Proxy.newProxyInstance(EMFEntityRenderState.class.getClassLoader(), new Class<?>[]{EMFEntityRenderState.class}, (proxy, method, arguments) -> {
			if (method.getName().equals("variableMap")) {
				asked.incrementAndGet();
				return variables;
			}

			return method.getName().equals("equals") ? proxy == arguments[0] : null;
		});
	}
}
