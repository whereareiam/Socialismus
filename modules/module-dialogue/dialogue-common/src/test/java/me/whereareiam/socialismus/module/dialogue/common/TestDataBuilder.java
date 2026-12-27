package me.whereareiam.socialismus.module.dialogue.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.store.IgnoreStore;
import me.whereareiam.socialismus.module.dialogue.common.config.defaults.DialogueSettingsDefaults;
import net.kyori.adventure.text.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Makes the players, messages and settings of the tests.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestDataBuilder {
	public static Participant participant(String name) {
		return new Participant(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)), name);
	}

	public static Message.MessageBuilder message(String sender, String recipient) {
		return Message.builder()
				.id(UUID.randomUUID().toString())
				.sender(participant(sender))
				.recipient(participant(recipient))
				.timestamp(Instant.now())
				.content(Component.text("Test message"));
	}

	/**
	 * A player of this server.
	 */
	public static SocialismusPlayer mockPlayer(String username) {
		SocialismusPlayer player = mock(SocialismusPlayer.class);
		Participant participant = participant(username);
		when(player.getUsername()).thenReturn(username);
		when(player.getUniqueId()).thenReturn(participant.getUniqueId());
		when(player.canSee(any())).thenReturn(true);
		when(player.isHostedHere()).thenReturn(true);

		return player;
	}

	/**
	 * Dialogue's message system with a list of whom players ignore, and nothing else.
	 */
	public static CurrentMessaging messagingWith(IgnoreStore ignores) {
		CurrentMessaging messaging = mock(CurrentMessaging.class);
		when(messaging.ignores()).thenReturn(ignores);

		return messaging;
	}

	public static DialogueSettings defaultSettings() {
		return new DialogueSettingsDefaults().supply(new DialogueSettings());
	}
}
