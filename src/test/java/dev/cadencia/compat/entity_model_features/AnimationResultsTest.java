package dev.cadencia.compat.entity_model_features;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFEntityRenderStateViaReference;

@Tag("compat")
class AnimationResultsTest {
	private final Object walking = new Object();
	private final Object wings = new Object();

	@Test
	void theSecondTimeGetsTheResultOfTheFirst() {
		AnimationResults results = AnimationResults.of(creature(false, false));
		assertFalse(results.applyAgain(this.walking, () -> {
			throw new AssertionError("there is nothing to apply yet");
		}));
		Object values = new Object();
		results.remember(this.walking, values);
		List<Object> applied = new ArrayList<>();
		assertTrue(results.applyAgain(this.walking, () -> applied.add(AnimationResults.applied())));
		assertEquals(List.of(values), applied);
		assertNull(AnimationResults.applied());
		assertFalse(results.applyAgain(this.wings, () -> {
			throw new AssertionError("another animation");
		}));
	}

	/** Each view, shadow and frame has a render state of its own. */
	@Test
	void nothingGoesFromOneRenderStateToAnother() {
		EMFEntityRenderState picture = creature(false, false);
		AnimationResults results = AnimationResults.of(picture);
		results.remember(this.walking, new Object());
		assertSame(results, AnimationResults.of(picture));
		assertFalse(AnimationResults.of(creature(false, false)).applyAgain(this.walking, () -> {
			throw new AssertionError("of another view");
		}));
	}

	@Test
	void whatSharesOneStateForTheWholeGameIsAnimatedEachTime() {
		assertNull(AnimationResults.of(null));
		assertNull(AnimationResults.of(creature(true, false)));
		assertNull(AnimationResults.of(creature(false, true)));
	}

	@Test
	void anApplicationThatFailsLeavesNothingBehind() {
		AnimationResults results = AnimationResults.of(creature(false, false));
		results.remember(this.walking, new Object());
		assertThrows(IllegalStateException.class, () -> results.applyAgain(this.walking, () -> {
			throw new IllegalStateException("a broken model");
		}));
		assertNull(AnimationResults.applied());
	}

	/** The mod's own states have to have somewhere to keep them. */
	@Test
	void theRenderStateOfTheModHoldsThem() {
		assertTrue(HoldsAnimationResults.class.isAssignableFrom(EMFEntityRenderStateViaReference.class));
		assertNotNull(AnimationResults.of(creature(false, false)));
	}

	private static EMFEntityRenderState creature(final boolean hand, final boolean manual) {
		AnimationResults results = new AnimationResults();
		return (EMFEntityRenderState)Proxy.newProxyInstance(
			EMFEntityRenderState.class.getClassLoader(), new Class<?>[]{EMFEntityRenderState.class, HoldsAnimationResults.class}, (proxy, method, arguments) -> switch (method.getName()) {
				case "isFirstPersonHand" -> hand;
				case "isManualPlayerState" -> manual;
				case "cadencia$results" -> results;
				default -> null;
			}
		);
	}
}
