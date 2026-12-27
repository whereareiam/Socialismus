package me.whereareiam.socialismus.module.dialogue.common.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.MessageProvider;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.control.RecipientControl;
import me.whereareiam.socialismus.module.dialogue.common.delivery.LocalDelivery;
import me.whereareiam.socialismus.module.dialogue.common.delivery.RemoteDeliveries;
import me.whereareiam.socialismus.module.dialogue.common.delivery.RemoteDelivery;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Dialogue's own message system: shows a message to a recipient who is online, on this server or through a
 * {@link RemoteDelivery} on another, and keeps it for one who is away.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultMessageProvider implements MessageProvider {
	private final CurrentMessaging messaging;
	private final LocalDelivery localDelivery;
	private final RemoteDeliveries remoteDeliveries;
	private final RecipientControl control;
	private final Conversations conversations;
	private final WaitingMessages waiting;

	@Override
	public @NotNull CompletableFuture<Optional<Participant>> find(@NotNull String name) {
		return CompletableFuture.completedFuture(messaging.stores().participants().find(name));
	}

	@Override
	public @NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message) {
		Optional<MessageOutcome> here = message.isRecipientHidden() ? Optional.empty() : localDelivery.deliver(message);
		if (here.isPresent()) return CompletableFuture.completedFuture(noted(message, here.get()));

		Optional<MessageOutcome> refusal = control.refusal(message);
		if (refusal.isPresent()) return CompletableFuture.completedFuture(refusal.get());

		return elsewhere(message)
				.thenApply(delivered -> noted(message, delivered ? new MessageOutcome.Delivered() : waiting.keep(message)));
	}

	@Override
	public @NotNull CompletableFuture<List<Conversation>> conversations(@NotNull UUID player) {
		return CompletableFuture.completedFuture(conversations.of(player));
	}

	@Override
	public @NotNull CompletableFuture<List<Message>> unread(@NotNull UUID player) {
		return CompletableFuture.completedFuture(messaging.stores().waiting().of(player));
	}

	@Override
	public @NotNull CompletableFuture<Void> read(@NotNull UUID player, @NotNull UUID partner, @NotNull List<Message> shown) {
		shown.forEach(messaging.stores().waiting()::remove);
		if (!shown.isEmpty()) conversations.opened(shown.getLast());

		return CompletableFuture.completedFuture(null);
	}

	private CompletableFuture<Boolean> elsewhere(Message message) {
		if (message.isRecipientHidden()) return CompletableFuture.completedFuture(false);

		return remoteDeliveries.current()
				.map(remote -> remote.deliver(message))
				.orElseGet(() -> CompletableFuture.completedFuture(false));
	}

	// A message nobody gets belongs to no conversation.
	private MessageOutcome noted(Message message, MessageOutcome outcome) {
		if (outcome.isTaken()) conversations.add(message);

		return outcome;
	}
}
