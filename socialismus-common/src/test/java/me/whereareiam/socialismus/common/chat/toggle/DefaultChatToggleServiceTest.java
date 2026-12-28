package me.whereareiam.socialismus.common.chat.toggle;

import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.config.defaults.chat.ChatSettingsDefaults;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatParameters;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultChatToggleServiceTest {
	private final ChatSettings settings = new ChatSettingsDefaults().supply(new ChatSettings());
	private final RecordingAudience audience = new RecordingAudience();
	private final ChatContainerService chats = mock(ChatContainerService.class);
	private final ChatToggles toggles = new ChatToggles(new DefaultStores(new SerializationServiceAdapter()));
	private final DefaultChatToggleService service = new DefaultChatToggleService(() -> settings, new GeneratedChatMessages(), chats, toggles);
	private final SocialismusPlayer bob = TestTexts.of().sending(mock(SocialismusPlayer.class));
	private final UUID bobId = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		when(bob.getAudience()).thenReturn(audience);
		when(bob.getUniqueId()).thenReturn(bobId);
		when(chats.getChat(any())).thenReturn(Optional.empty());
		when(chats.getChat("global")).thenReturn(Optional.of(chat("global", true)));
		when(chats.getChat("staff")).thenReturn(Optional.of(chat("staff", false)));
	}

	@Test
	void turnsAChatOffAndBackOn() {
		service.toggle(bob, "global");
		assertTrue(toggles.isOff(bobId, "global"));
		assertEquals("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | You no longer see the global chat.", told());

		service.toggle(bob, "global");
		assertFalse(toggles.isOff(bobId, "global"));
	}

	@Test
	void refusesAChatThatCannotBeTurnedOff() {
		service.toggle(bob, "staff");

		assertFalse(toggles.isOff(bobId, "staff"));
		assertEquals("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | The staff chat cannot be turned off.", told());
	}

	@Test
	void refusesAnUnknownChat() {
		service.toggle(bob, "nope");

		assertEquals("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | There is no chat called nope.", told());
	}

	@Test
	void refusesWhenChatsCannotBeTurnedOff() {
		settings.getToggle().setEnabled(false);

		service.toggle(bob, "global");

		assertFalse(toggles.isOff(bobId, "global"));
		assertEquals("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | Chats cannot be turned off here.", told());
	}

	private String told() {
		return audience.shown().getLast();
	}

	private static InternalChat chat(String id, boolean toggleable) {
		return InternalChat.from(Chat.builder().id(id).enabled(true).triggers(List.of()).formats(List.of())
				.parameters(ChatParameters.builder().toggleable(toggleable).build()).build());
	}
}
