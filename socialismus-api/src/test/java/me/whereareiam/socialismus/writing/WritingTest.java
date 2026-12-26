package me.whereareiam.socialismus.writing;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class WritingTest {
	private final ChatMessage message = ChatMessage.builder().content(Component.text("one two three")).build();
	private final Writing writing = new Writing(ChatMessage.PLACE, message);

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void aReplacementReachesWhatHoldsTheText() {
		writing.replace(List.of(new ContentEdits.Edit(4, 7, Component.text("***"))));

		assertEquals("one *** three", ContentEdits.plain(message.getContent()));
		assertEquals("one *** three", writing.text());
	}

	@Test
	void aTextIsConfidentialByItsPlaceOrByItself() {
		assertFalse(writing.isConfidential());
		assertTrue(new Writing(ChatMessage.PLACE.confidential(), message).isConfidential());

		message.setConfidential(true);
		assertTrue(writing.isConfidential());
	}

	@Test
	void aKeptPartMovesWithTheTextAndIsNotReplaced() {
		writing.replace(List.of(new ContentEdits.Edit(4, 7, Component.text("[2]!"), true)));
		writing.replace(List.of(
				new ContentEdits.Edit(9, 14, Component.text("3")),
				new ContentEdits.Edit(0, 3, Component.text("1"))
		));

		assertEquals("1 [2]! 3", writing.text());
		assertEquals(List.of(new Writing.Part(2, 6)), writing.kept());
		assertFalse(writing.isChangeable(0, 3));
		assertTrue(writing.isChangeable(0, 2));
		assertThrows(IllegalArgumentException.class, () -> writing.replace(List.of(new ContentEdits.Edit(3, 4, null))));
	}

	@Test
	void overlappingReplacementsChangeNothing() {
		assertThrows(IllegalArgumentException.class, () -> writing.replace(List.of(
				new ContentEdits.Edit(0, 5, null),
				new ContentEdits.Edit(4, 7, null)
		)));

		assertEquals("one two three", writing.text());
	}

	@Test
	void otherLooksMaySayNothingElse() {
		writing.restyle(Component.text("one two three", NamedTextColor.RED));

		assertEquals(NamedTextColor.RED, message.getContent().color());
		assertThrows(IllegalArgumentException.class, () -> writing.restyle(Component.text("four")));
	}

	@Test
	void aHandlerFindsTheMessageAndItsChat() {
		message.setChat(Chat.builder().id("global").build());

		assertEquals(Optional.of(message), writing.in(ChatMessage.PLACE));
		assertEquals(Optional.of("global"), writing.channel());
		assertEquals(Optional.empty(), writing.in(WritingPlace.of("module:other", ChatMessage.class)));
	}

	@Test
	void whatWaitsForASentTextHappensOnce() {
		int[] sent = {0};
		writing.whenSent(() -> {
			throw new IllegalStateException("failed");
		});
		writing.whenSent(() -> sent[0]++);

		message.recordings().record();
		message.recordings().record();

		assertEquals(1, sent[0]);
	}
}
