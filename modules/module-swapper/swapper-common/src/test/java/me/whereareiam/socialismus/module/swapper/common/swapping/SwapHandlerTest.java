package me.whereareiam.socialismus.module.swapper.common.swapping;

import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.SwapSound;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.writing.Writing;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.TEXTS;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.logging;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.service;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.shown;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swap;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class SwapHandlerTest {
	private static final String SOUND = "minecraft:entity.experience_orb.pickup";

	private final SocialismusPlayer alice = player("Alice");

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void theWriterHearsTheSoundOnceTheTextWasSent() {
		Swapper emojis = swapper("emojis", swap("☺", ":)")).toBuilder().sound(new SwapSound(SOUND, 0.5f, 1f)).build();
		ChatMessage message = message(Component.text("hi :) :)", NamedTextColor.RED));

		Writing writing = handle(message, emojis);

		assertEquals("hi ☺ ☺", writing.text());
		assertEquals(NamedTextColor.RED, message.getContent().color());
		verify(alice, never()).playSound(any(), anyFloat(), anyFloat());

		message.recordings().record();
		verify(alice).playSound(SOUND, 0.5f, 1f);
	}

	@Test
	void whatIsRefusedStaysAsTypedAndTheWriterIsToldWhy() {
		Swapper seasonal = swapper("seasonal", swap("❄", ":snow:")).toBuilder().requires(ConditionLists.permission("winter")).build();

		Writing writing = handle(message(Component.text("brrr :snow: :snow:")), seasonal);

		assertEquals("brrr :snow: :snow:", writing.text());
		assertFalse(writing.isRefused());
		assertEquals(1, shown(alice).size());
		assertTrue(shown(alice).getFirst().contains(":snow:"), shown(alice)::toString);
	}

	@Test
	void aContentWithLooksOfItsOwnIsKeptForLaterSteps() {
		Writing writing = handle(message(Component.text("a <3 :)")), swapper("emojis", swap("<red>❤</red>", "<3"), swap("☺", ":)")));

		assertEquals("a ❤ ☺", writing.text());
		assertFalse(writing.isChangeable(2, 3));
		assertTrue(writing.isChangeable(4, 5));
	}

	private ChatMessage message(Component content) {
		return ChatMessage.builder().sender(alice).content(content).build();
	}

	private static Writing handle(ChatMessage message, Swapper swapper) {
		Writing writing = new Writing(ChatMessage.PLACE, message);
		new SwapHandler(service(List.of(swapper)), new SwapRenderer(TEXTS), TEXTS.conditionTexts()).handle(writing);

		return writing;
	}
}
