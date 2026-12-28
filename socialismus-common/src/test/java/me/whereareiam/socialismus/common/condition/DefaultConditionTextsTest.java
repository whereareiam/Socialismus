package me.whereareiam.socialismus.common.condition;

import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.keystone.type.part.Chat;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultConditionTextsTest {
	private static final Verdict.Failed OUTSIDE = failed(ConditionParts.SENDER, Map.of());

	private final DefaultConditionTexts texts = new DefaultConditionTexts(TestTexts.of());

	@Test
	void wordsAReasonWithTheTextOfTheFeaturesPrefixFirst() {
		Display reason = texts.denied(OUTSIDE, "socialismus.chat", Map.of("chat", "local")).orElseThrow();

		assertEquals("{@socialismus.chat.denied.world.outside}", source(reason));
		assertEquals(Map.of("chat", Value.text("local"), "world", Value.text("world_nether")), reason.getValues());
	}

	@Test
	void wordsAReasonThePrefixLeavesWithSocialismussOwnText() {
		assertEquals("{@socialismus.conditions.denied.world.outside}", source(texts.denied(OUTSIDE, "dialogue", Map.of()).orElseThrow()));
	}

	@Test
	void wordsAReasonAboutAPartWithThePartsTextFirst() {
		Verdict.Failed recipient = failed(ConditionParts.RECIPIENT, Map.of());

		assertEquals("{@socialismus.chat.denied.recipient.world.outside}", source(texts.denied(recipient, "socialismus.chat", Map.of()).orElseThrow()));
	}

	@Test
	void prefersTheLinesDeniedText() {
		Verdict.Failed failed = failed(ConditionParts.SENDER, Map.of("denied", "<red>{@socialismus.chat.shout-unheard}"));

		assertEquals("<red>{@socialismus.chat.shout-unheard}", source(texts.denied(failed, "socialismus.chat", Map.of()).orElseThrow()));
	}

	@Test
	void addsTheLinesHint_AfterWhyItDenied() {
		Verdict.Failed failed = failed(ConditionParts.SENDER, Map.of("hint", "Use /spawn."));

		assertEquals("{@socialismus.chat.denied.world.outside}\nUse /spawn.", source(texts.denied(failed, "socialismus.chat", Map.of()).orElseThrow()));
	}

	@Test
	void wordsNothingWithoutAReasonOrAText() {
		Verdict.Failed unworded = new Verdict.Failed("chats.local.requires[0].unknown", "unknown", List.of(ConditionParts.SENDER),
				Optional.of(new Outside("world_nether")), Map.of());
		Verdict.Failed nothing = new Verdict.Failed("chats.local.requires[0].world", "world", List.of(ConditionParts.SENDER),
				Optional.empty(), Map.of());

		assertTrue(texts.denied(unworded, "socialismus.chat", Map.of()).isEmpty());
		assertTrue(texts.denied(nothing, "socialismus.chat", Map.of()).isEmpty());
	}

	@Test
	void aModulesConditionIsWordedUnderItsIdAsASegment() {
		assertEquals("greeter.playtime.short", DefaultConditionTexts.segments("greeter:playtime.short"));
		assertEquals("world.outside", DefaultConditionTexts.segments("world.outside"));
	}

	private static String source(Display display) {
		return ((Chat) display.getParts().getFirst()).getText().getSource();
	}

	private static Verdict.Failed failed(me.whereareiam.conditia.model.Part<?> part, Map<String, String> wording) {
		return new Verdict.Failed("chats.local.requires[0].world", "world", List.of(part), Optional.of(new Outside("world_nether")), wording);
	}

	private record Outside(String world) implements Reason {
		@Override
		public @NotNull Map<String, String> values() {
			return Map.of("world", world);
		}
	}
}
