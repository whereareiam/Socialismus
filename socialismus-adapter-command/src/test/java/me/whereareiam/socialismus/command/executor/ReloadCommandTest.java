package me.whereareiam.socialismus.command.executor;

import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.command.text.CommandMessages;
import me.whereareiam.socialismus.command.text.GeneratedCommandMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Reload command")
class ReloadCommandTest {
	private final RecordingAudience audience = new RecordingAudience();
	private final SocialismusSender sender = TestTexts.of(CommandMessages.class).sending(mock(SocialismusSender.class));
	private final List<String> reloaded = new ArrayList<>();
	private final EventManager eventManager = mock(EventManager.class);

	@BeforeEach
	void recordAnswers() {
		Logger.init(mock(LoggingHelper.class));

		when(sender.getAudience()).thenReturn(audience);
		when(sender.getUniqueId()).thenReturn(UUID.randomUUID());
	}

	@DisplayName("Reloads every document in the order they registered and answers with success")
	@Test
	void reloadsEveryDocumentInOrder() {
		command(reloadable("settings"), reloadable("messages"), reloadable("chats")).command(sender);

		assertEquals(List.of("settings", "messages", "chats"), reloaded);
		assertEquals(List.of("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | Configuration reloaded successfully!"), audience.shown());
	}

	@DisplayName("A document that fails keeps the others reloading and the answer names the failure")
	@Test
	void failureIsReportedAfterTheOthersReloaded() {
		Reloadable broken = () -> {
			throw new IllegalStateException("Failed to read chats.yml");
		};

		command(reloadable("settings"), broken, reloadable("messages")).command(sender);

		assertEquals(List.of("settings", "messages"), reloaded);
		assertEquals(List.of("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | An error occurred while reloading the configuration: Failed to read chats.yml"), audience.shown());
	}

	@DisplayName("Calls the reloaded event once, after every document, also when one failed")
	@Test
	void reloadedEventFollowsTheDocuments() {
		doAnswer(call -> {
			assertInstanceOf(PluginReloadedEvent.class, call.getArgument(0));
			reloaded.add("event");
			return null;
		}).when(eventManager).call(any());
		Reloadable broken = () -> {
			throw new IllegalStateException("Failed to read chats.yml");
		};

		command(reloadable("settings"), broken, reloadable("messages")).command(sender);

		assertEquals(List.of("settings", "messages", "event"), reloaded);
	}

	private Reloadable reloadable(String name) {
		return () -> reloaded.add(name);
	}

	private ReloadCommand command(Reloadable... reloadables) {
		Set<Reloadable> ordered = new LinkedHashSet<>(List.of(reloadables));
		return new ReloadCommand(new GeneratedCommandMessages(), () -> ordered, eventManager);
	}
}
