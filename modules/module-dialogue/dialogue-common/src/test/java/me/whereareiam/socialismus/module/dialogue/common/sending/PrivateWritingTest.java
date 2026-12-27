package me.whereareiam.socialismus.module.dialogue.common.sending;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogueConditions;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrivateWritingTest {
	private final DialogueSettings settings = TestDataBuilder.defaultSettings();
	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");
	private final Recipient bob = new Recipient(TestDataBuilder.participant("Bob"), null, false);
	private final Writings writings = mock(Writings.class);
	private final SenderPrivileges privileges = mock(SenderPrivileges.class);

	@Test
	void theMessageIsReadWithTheStyleOfItsSender() {
		settings.getMessaging().setStyles(List.of("basic", "vip"));
		TextStyle vip = mock(TextStyle.class);
		when(vip.read("<gold>hi")).thenReturn(Component.text("hi", NamedTextColor.GOLD));
		passing();

		WrittenMessage written = writing(vip).write(alice, bob, "<gold>hi").orElseThrow();

		assertEquals(Component.text("hi", NamedTextColor.GOLD), written.getContent());
		assertEquals(bob.getParticipant(), written.getRecipient());
	}

	@Test
	void aSenderWithoutAStyleWritesPlainText() {
		passing();

		WrittenMessage written = writing(TextStyle.PLAIN).write(alice, bob, "<gold>hi").orElseThrow();

		assertEquals(Component.text("<gold>hi"), written.getContent());
	}

	@Test
	void aRefusedTextMakesNoMessage() {
		when(writings.process(eq(WrittenMessage.PLACE), any())).thenAnswer(call -> {
			Writing refused = new Writing(WrittenMessage.PLACE, call.getArgument(1));
			refused.refuse();

			return refused;
		});

		assertTrue(writing(TextStyle.PLAIN).write(alice, bob, "hi").isEmpty());
	}

	@Test
	void theMessageCarriesWhatItsSendersConditionsAllow() {
		passing();
		when(privileges.bypassesToggle(alice)).thenReturn(true);
		when(privileges.hiddenFromSpies(alice)).thenReturn(true);
		PrivateWriting writing = writing(TextStyle.PLAIN);

		Message message = writing.message(writing.write(alice, bob, "hi").orElseThrow(), true);

		assertEquals(Participant.of(alice), message.getSender());
		assertEquals(Component.text("hi"), message.getContent());
		assertTrue(message.isBypassesToggle());
		assertFalse(message.isExemptFromIgnore());
		assertTrue(message.isHiddenFromSpies());
		assertTrue(message.isRecipientHidden());
	}

	private void passing() {
		when(writings.process(eq(WrittenMessage.PLACE), any()))
				.thenAnswer(call -> new Writing(WrittenMessage.PLACE, call.getArgument(1)));
	}

	private PrivateWriting writing(TextStyle style) {
		StylePlace place = mock(StylePlace.class);
		when(place.of(alice)).thenReturn(style);
		Styles styles = mock(Styles.class);
		when(styles.place(eq("messaging.styles"), any())).thenReturn(place);

		return new PrivateWriting(TestDialogueConditions.bound(settings, styles), privileges, writings);
	}
}
