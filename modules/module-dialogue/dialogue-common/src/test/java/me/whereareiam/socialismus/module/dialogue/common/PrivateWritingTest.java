package me.whereareiam.socialismus.module.dialogue.common;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageFactory;
import me.whereareiam.socialismus.service.style.StylePlace;
import me.whereareiam.socialismus.service.style.Styles;
import me.whereareiam.socialismus.service.style.TextStyle;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.Writings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrivateWritingTest {
	private final DialogueSettings settings = TestDataBuilder.defaultSettings();
	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");

	private final Writings writings = mock(Writings.class);

	@Test
	void theMessageIsReadWithTheStyleOfItsSender() {
		settings.getMessaging().setStyles(List.of("basic", "vip"));
		TextStyle vip = mock(TextStyle.class);
		when(vip.read("<gold>hi")).thenReturn(Component.text("hi", NamedTextColor.GOLD));
		passing();

		Message message = writing(vip).write(alice, "Bob", "<gold>hi").orElseThrow();

		assertEquals(Component.text("hi", NamedTextColor.GOLD), message.getContent());
		assertEquals("Bob", message.getRecipientName());
	}

	@Test
	void aSenderWithoutAStyleWritesPlainText() {
		passing();

		Message message = writing(TextStyle.PLAIN).write(alice, "Bob", "<gold>hi").orElseThrow();

		assertEquals(Component.text("<gold>hi"), message.getContent());
	}

	@Test
	void aRefusedTextMakesNoMessage() {
		when(writings.process(eq(Message.PLACE), any())).thenAnswer(call -> {
			Writing refused = new Writing(Message.PLACE, call.getArgument(1));
			refused.refuse();

			return refused;
		});

		assertTrue(writing(TextStyle.PLAIN).write(alice, "Bob", "hi").isEmpty());
	}

	private void passing() {
		when(writings.process(eq(Message.PLACE), any()))
				.thenAnswer(call -> new Writing(Message.PLACE, call.getArgument(1)));
	}

	private PrivateWriting writing(TextStyle style) {
		StylePlace place = mock(StylePlace.class);
		when(place.of(alice)).thenReturn(style);
		Styles styles = mock(Styles.class);
		when(styles.place(eq("messaging.styles"), any())).thenReturn(place);

		return new PrivateWriting(TestDialogueConditions.bound(settings, styles), new MessageFactory(), writings);
	}
}
