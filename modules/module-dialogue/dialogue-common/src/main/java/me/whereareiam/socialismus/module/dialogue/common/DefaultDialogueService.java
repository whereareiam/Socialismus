package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.DialogueService;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.UnreadConversation;
import me.whereareiam.socialismus.module.dialogue.common.conversation.Conversing;
import me.whereareiam.socialismus.module.dialogue.common.sending.PrivateSending;
import me.whereareiam.socialismus.module.dialogue.common.sending.Replying;
import me.whereareiam.socialismus.module.dialogue.common.unread.UnreadMessages;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Hands each thing players do with private messages to the class that does it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class DefaultDialogueService implements DialogueService {
	private final PrivateSending sending;
	private final Replying replying;
	private final Conversing conversing;
	private final UnreadMessages unread;
	private final CurrentMessaging messaging;

	@Override
	public void send(@NotNull SocialismusPlayer sender, @NotNull String recipientName, @NotNull String content) {
		sending.send(sender, recipientName, content);
	}

	@Override
	public void reply(@NotNull SocialismusPlayer sender, @NotNull String content) {
		replying.reply(sender, content);
	}

	@Override
	public void converse(@NotNull SocialismusPlayer player, @NotNull String partnerName) {
		conversing.converse(player, partnerName);
	}

	@Override
	public @NotNull Optional<Participant> conversationPartner(@NotNull SocialismusPlayer player) {
		return conversing.partnerOf(player);
	}

	@Override
	public @NotNull CompletableFuture<List<UnreadConversation>> unread(@NotNull SocialismusPlayer player) {
		return unread.of(player);
	}

	@Override
	public void showUnread(@NotNull SocialismusPlayer player) {
		unread.show(player);
	}

	@Override
	public void open(@NotNull SocialismusPlayer player, @NotNull String partnerName) {
		unread.open(player, partnerName);
	}

	@Override
	public @NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message) {
		return messaging.provider().accept(message);
	}
}
