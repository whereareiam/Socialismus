package me.whereareiam.socialismus.module.dialogue.common.moderation;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Private messages as something staff can watch, also those of one player only.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SpiedMessages implements SpySubject {
	/**
	 * The word for private messages in {@code /socialspy}.
	 */
	public static final String ID = "messages";

	private final Provider<DialogueSettings> settings;
	private final DialogueMessages messages;
	private final PlayerRegistry players;

	@Override
	public @NotNull String id() {
		return ID;
	}

	@Override
	public @NotNull Message name() {
		return messages.spy().name();
	}

	@Override
	public @NotNull SpySettings settings() {
		return settings.get().getSpy();
	}

	@Override
	public @NotNull Collection<String> details() {
		return players.getPlayers().stream().map(SocialismusPlayer::getUsername).sorted().toList();
	}

	/**
	 * Knows every name, since a player may be on another server or join later.
	 */
	@Override
	public boolean knows(@NotNull String detail) {
		return true;
	}
}
