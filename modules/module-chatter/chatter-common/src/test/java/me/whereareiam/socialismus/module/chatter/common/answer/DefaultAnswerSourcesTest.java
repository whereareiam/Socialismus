package me.whereareiam.socialismus.module.chatter.common.answer;

import me.whereareiam.socialismus.module.chatter.api.source.AnswerSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAnswerSourcesTest {
	private final DefaultAnswerSources sources = new DefaultAnswerSources();
	private final AnswerSource source = question -> CompletableFuture.completedFuture(Optional.empty());

	@Test
	void holdsOneSourcePerId_UntilItIsUnregistered() {
		sources.register("chatterplus:ai", source);

		assertEquals(Optional.of(source), sources.find("chatterplus:ai"));
		assertThrows(IllegalArgumentException.class, () -> sources.register("chatterplus:ai", source));

		sources.unregister("chatterplus:ai");
		assertEquals(Optional.empty(), sources.find("chatterplus:ai"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"ai", "ChatterPlus:ai", "chatterplus:", "a:b:c"})
	void refusesAnIdWithoutItsModule(String id) {
		assertThrows(IllegalArgumentException.class, () -> sources.register(id, source));
	}
}
