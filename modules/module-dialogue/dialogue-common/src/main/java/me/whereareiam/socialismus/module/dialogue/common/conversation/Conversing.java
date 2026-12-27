package me.whereareiam.socialismus.module.dialogue.common.conversation;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import me.whereareiam.socialismus.module.dialogue.common.sending.PrivateSending;
import me.whereareiam.socialismus.module.dialogue.common.sending.Recipients;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Starts and ends conversation mode for the players who ask for it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Conversing {
	private final ConversationMode mode;
	private final Recipients recipients;
	private final PrivateSending sending;
	private final ProviderCalls calls;
	private final DialogueNotices notices;
	private final Provider<DialogueSettings> settings;

	/**
	 * Has a player's chat go to a partner, or no longer when it already does.
	 *
	 * @param player      the player
	 * @param partnerName the partner's name, in any casing
	 */
	public void converse(@NotNull SocialismusPlayer player, @NotNull String partnerName) {
		if (!settings.get().getMessaging().isConversationMode()) {
			notices.noConversationMode(player);
			return;
		}

		if (partnerOf(player).filter(partner -> partner.getName().equalsIgnoreCase(partnerName)).isPresent()) {
			mode.leave(player);
			return;
		}

		calls.ask(player, () -> recipients.find(player, partnerName), found -> found.ifPresentOrElse(
				partner -> enter(player, partner.getParticipant()),
				() -> notices.noRecipient(player, partnerName)
		));
	}

	/**
	 * Returns the partner of a player in conversation mode, by their current name.
	 *
	 * @param player the player
	 * @return the partner, or empty
	 */
	public @NotNull Optional<Participant> partnerOf(@NotNull SocialismusPlayer player) {
		return mode.partnerOf(player).map(partner -> recipients.of(player, partner).getParticipant());
	}

	private void enter(SocialismusPlayer player, Participant partner) {
		if (partner.is(player.getUniqueId())) {
			notices.samePlayer(player);
			return;
		}

		mode.enter(player, partner, text -> sending.write(player, recipients.of(player, partner), text));
	}
}
