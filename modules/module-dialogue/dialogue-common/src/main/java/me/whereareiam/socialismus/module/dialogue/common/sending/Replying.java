package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Answers the conversation a player last had to do with.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Replying {
	private final CurrentMessaging messaging;
	private final ProviderCalls calls;
	private final PrivateSending sending;
	private final Recipients recipients;
	private final Participants participants;
	private final DialogueNotices notices;
	private final Provider<DialogueSettings> settings;

	/**
	 * Sends a message to the partner of the player's most recent conversation.
	 *
	 * @param sender the player
	 * @param text   what they write
	 */
	public void reply(@NotNull SocialismusPlayer sender, @NotNull String text) {
		calls.ask(sender, () -> messaging.provider().conversations(sender.getUniqueId()), conversations -> answer(sender, conversations, text));
	}

	private void answer(SocialismusPlayer sender, List<Conversation> conversations, String text) {
		UUID player = sender.getUniqueId();
		if (conversations.isEmpty()) {
			notices.noConversations(sender);
			return;
		}

		Conversation latest = conversations.getFirst();
		Instant answerableSince = Instant.now().minus(settings.get().getMessaging().getReply().getTimeout());
		if (latest.activeFor(player).isBefore(answerableSince)) {
			notices.noPartner(sender, conversations.stream()
					.map(conversation -> participants.named(conversation.partnerOf(player)))
					.toList());
			return;
		}

		sending.write(sender, recipients.of(sender, latest.partnerOf(player)), text);
	}
}
