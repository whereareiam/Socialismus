package me.whereareiam.socialismus.common.chat.broadcast;

import me.whereareiam.socialismus.common.chat.ChatMessageFactory;
import me.whereareiam.socialismus.common.chat.processor.FormattedChatMessageProcessor;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Who sends a message: the server's chat event, or Socialismus itself.
 */
class ChatBroadcastPolicyTest {
	private final Settings settings = new Settings();
	private final FormattedChatMessageProcessor processor = new FormattedChatMessageProcessor(() -> settings);
	private final ChatBroadcastPolicy policy = new ChatBroadcastPolicy();

	@BeforeEach
	void setUp() {
		settings.setVanilla(new Settings.Vanilla());
	}

	@Test
	void theChatEventSendsWhatAPlayerTyped() {
		settings.getVanilla().setSending(true);

		assertFalse(policy.allows(processor.process(typed())));
	}

	@Test
	void socialismusSendsWhatAPlayerTypedWhenVanillaSendingIsOff() {
		settings.getVanilla().setSending(false);

		assertTrue(policy.allows(processor.process(typed())));
	}

	@Test
	void socialismusSendsWhatNoChatEventCarries() {
		settings.getVanilla().setSending(true);

		assertTrue(policy.allows(processor.process(ChatMessage.builder().content(Component.text("hello")).build())));
	}

	private static ChatMessage typed() {
		return new ChatMessageFactory(mock(PlayerRegistry.class)).createChatMessage(UUID.randomUUID(), Set.of(), Component.text("hello"));
	}
}
