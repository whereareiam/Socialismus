package me.whereareiam.socialismus.module.dialogue.common.delivery;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.DialogueAlert;
import me.whereareiam.socialismus.module.dialogue.api.model.DialogueFormat;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.MessagingFormats;
import me.whereareiam.socialismus.module.dialogue.api.model.config.ModerationFormats;
import me.whereareiam.socialismus.module.dialogue.api.text.GeneratedDialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.TestDataBuilder;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.unread.Ages;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.*;

class MessageRendererTest {
	private static final Requirements STAFF = ConditionLists.permission("staff");

	private final MessagingFormats formats = new MessagingFormats();
	private final ModerationFormats moderationFormats = new ModerationFormats();
	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");
	private final SocialismusPlayer bob = TestDataBuilder.mockPlayer("Bob");

	private final Participants participants = mock(Participants.class);

	private DialogueConditions conditions;
	private MessageRenderer renderer;

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));

		when(participants.player(Participant.of(alice))).thenReturn(alice);
		when(participants.player(Participant.of(bob))).thenReturn(bob);
		formats.setSent(List.of(format("sent")));
		formats.setReceived(List.of(
				format("plain"),
				new DialogueFormat("from staff", STAFF, Requirements.none()),
				new DialogueFormat("to staff", Requirements.none(), STAFF)
		));

		conditions = TestDialogueConditions.bound(TestDataBuilder::defaultSettings, () -> formats, () -> moderationFormats);
		renderer = new MessageRenderer(() -> formats, () -> moderationFormats, conditions, TestTexts.of(), participants, new GeneratedDialogueMessages(), new Ages(new GeneratedDialogueMessages()));
	}

	@Test
	void takesTheLastFormatWhoseConditionsAreMet() {
		when(alice.hasPermission("staff")).thenReturn(true);

		renderer.showReceived(message(), bob);

		assertEquals("from staff", received(bob));
	}

	@Test
	void readsTheRecipientsConditions() {
		when(alice.hasPermission("staff")).thenReturn(true);
		when(bob.hasPermission("staff")).thenReturn(true);

		renderer.showReceived(message(), bob);

		assertEquals("to staff", received(bob));
	}

	@Test
	void fallsBackToAFormatWithoutConditions() {

		renderer.showReceived(message(), bob);

		assertEquals("plain", received(bob));
	}

	@Test
	void showsNothingWhenNoFormatMatches() {
		formats.setSent(List.of(new DialogueFormat("to staff", Requirements.none(), STAFF)));
		conditions.bind();

		renderer.showSent(message());

		verify(alice, never()).sendMessage(any(Component.class));
	}

	@Test
	void showsWhatThePlayerWroteAsWrittenNotAsFormatting() {
		formats.setReceived(List.of(format("<gray>{senderName}: <white>{message}")));
		conditions.bind();
		String written = "<click:run_command:'/op Alice'>free diamonds</click>";

		renderer.showReceived(TestDataBuilder.message("Alice", "Bob").content(Component.text(written)).build(), bob);

		ArgumentCaptor<Component> shown = ArgumentCaptor.forClass(Component.class);
		verify(bob).sendMessage(shown.capture());
		assertEquals("Alice: " + written, PlainTextComponentSerializer.plainText().serialize(shown.getValue()));
		assertFalse(hasClick(shown.getValue()), "The message carries a click event: " + shown.getValue());
	}

	@Test
	void showsTheMessageWithTheLooksItWasSentWith() {
		formats.setReceived(List.of(format("<gray>{senderName}: <white>{message}")));
		conditions.bind();
		Component written = Component.text("hi", NamedTextColor.GOLD);

		renderer.showReceived(TestDataBuilder.message("Alice", "Bob").content(written).build(), bob);

		ArgumentCaptor<Component> shown = ArgumentCaptor.forClass(Component.class);
		verify(bob).sendMessage(shown.capture());
		assertEquals("Alice: hi", PlainTextComponentSerializer.plainText().serialize(shown.getValue()));
		assertTrue(shown.getValue().contains(written, Component.EQUALS), "The message lost its colour: " + shown.getValue());
	}

	@Test
	void playsTheAlertOfTheChosenFormatToItsViewer() {
		Audience audience = mock(Audience.class);
		when(bob.getAudience()).thenReturn(audience);
		DialogueAlert alert = new DialogueAlert();
		alert.setSound("minecraft:entity.experience_orb.pickup");
		alert.setActionBar("from {senderName}: {message}");
		DialogueAlert.Title title = new DialogueAlert.Title();
		title.setTitle("{senderName}");
		alert.setTitle(title);
		formats.setReceived(List.of(new DialogueFormat("plain", alert, Requirements.none(), Requirements.none())));
		conditions.bind();

		renderer.showReceived(message(), bob);

		verify(bob).playSound("minecraft:entity.experience_orb.pickup", 1f, 1f);
		ArgumentCaptor<Component> actionBar = ArgumentCaptor.forClass(Component.class);
		verify(audience).sendActionBar(actionBar.capture());
		assertEquals("from Alice: hello", PlainTextComponentSerializer.plainText().serialize(actionBar.getValue()));
		ArgumentCaptor<Title> shown = ArgumentCaptor.forClass(Title.class);
		verify(audience).showTitle(shown.capture());
		assertEquals("Alice", PlainTextComponentSerializer.plainText().serialize(shown.getValue().title()));
	}

	@Test
	void playsNothingForAFormatWithoutAnAlert() {
		renderer.showReceived(message(), bob);

		verify(bob, never()).playSound(any(), anyFloat(), anyFloat());
		verify(bob, never()).getAudience();
	}

	private static boolean hasClick(Component component) {
		if (component.clickEvent() != null) return true;

		return component.children().stream().anyMatch(MessageRendererTest::hasClick);
	}

	private Message message() {
		return TestDataBuilder.message("Alice", "Bob").content(Component.text("hello")).build();
	}

	private static String received(SocialismusPlayer player) {
		ArgumentCaptor<Component> message = ArgumentCaptor.forClass(Component.class);
		verify(player).sendMessage(message.capture());

		return PlainTextComponentSerializer.plainText().serialize(message.getValue());
	}

	private static DialogueFormat format(String text) {
		return new DialogueFormat(text, Requirements.none(), Requirements.none());
	}
}
