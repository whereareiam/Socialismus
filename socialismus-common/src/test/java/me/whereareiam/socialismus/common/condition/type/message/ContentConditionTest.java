package me.whereareiam.socialismus.common.condition.type.message;

import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContentConditionTest {
	@Test
	void content_ContainsIgnoringCase_AndMatchesSomewhere() {
		ChatMessage message = message("Join discord.GG/abc NOW");
		ContentCondition content = new ContentCondition();

		assertTrue(content.holds(message, new ContentCondition.Settings(List.of("discord.gg"), null, null)).passed());
		assertTrue(content.holds(message, new ContentCondition.Settings(null, Pattern.compile("NOW$"), null)).passed());
		assertFalse(content.holds(message, new ContentCondition.Settings(List.of("discord.gg"), Pattern.compile("^now"), null)).passed());
	}

	@Test
	void words_HoldWhenTheMessageHasEveryWordOfOneEntry() {
		assertTrue(asks("How do I claim land?", "how claim*|protect* land|area", "claim help"));
		assertTrue(asks("CLAIM help pls", "how claim*|protect* land|area", "claim help"));
		assertFalse(asks("I sold my land", "how claim*|protect* land|area", "claim help"));
	}

	@Test
	void words_HoldBesideTheOtherSettings() {
		ChatMessage message = message("how do i claim land");
		List<Phrase> words = List.of(new Phrase("claim"));

		assertTrue(new ContentCondition().holds(message, new ContentCondition.Settings(List.of("land"), null, words)).passed());
		assertFalse(new ContentCondition().holds(message, new ContentCondition.Settings(List.of("sea"), null, words)).passed());
	}

	private static boolean asks(String text, String... entries) {
		List<Phrase> words = Arrays.stream(entries).map(Phrase::new).toList();

		return new ContentCondition().holds(message(text), new ContentCondition.Settings(null, null, words)).passed();
	}

	private static ChatMessage message(String text) {
		return ChatMessage.builder().id(1).content(Component.text(text)).build();
	}
}
