package me.whereareiam.socialismus.testing.fixture.messenger;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.MessageProvider;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A message system whose players also write from a website. Only {@code Webster} does, who is never on the server: he
 * answers each message at once with {@code Read on the website}, and may write by himself what waits as unread.
 */
@RequiredArgsConstructor
final class WebsiteMessages implements MessageProvider {
	private static final Participant WEBSTER = new Participant(new UUID(0, 4711), "Webster");

	private final MessageDelivery delivery;
	private final List<Message> messages = new CopyOnWriteArrayList<>();
	private final List<Message> waiting = new CopyOnWriteArrayList<>();

	@Override
	public @NotNull CompletableFuture<Optional<Participant>> find(@NotNull String name) {
		return CompletableFuture.completedFuture(Optional.of(WEBSTER).filter(webster -> webster.getName().equalsIgnoreCase(name)));
	}

	@Override
	public @NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message) {
		messages.addFirst(message);
		if (!message.getRecipient().equals(WEBSTER))
			return CompletableFuture.completedFuture(delivery.deliver(message).orElseGet(() -> keep(message)));

		Message answer = fromWebster(message.getSender(), "Read on the website");
		messages.addFirst(answer);
		delivery.deliver(answer);

		return CompletableFuture.completedFuture(new MessageOutcome.Delivered());
	}

	@Override
	public @NotNull CompletableFuture<List<Conversation>> conversations(@NotNull UUID player) {
		return CompletableFuture.completedFuture(messages.stream()
				.filter(message -> message.getSender().is(player) || message.getRecipient().is(player))
				.map(message -> new Conversation(message.getSender(), message.getRecipient(), message.getTimestamp()))
				.toList());
	}

	@Override
	public @NotNull CompletableFuture<List<Message>> unread(@NotNull UUID player) {
		return CompletableFuture.completedFuture(waiting.stream().filter(message -> message.getRecipient().is(player)).toList());
	}

	@Override
	public @NotNull CompletableFuture<Void> read(@NotNull UUID player, @NotNull UUID partner, @NotNull List<Message> shown) {
		List<String> read = shown.stream().map(Message::getId).toList();
		waiting.removeIf(message -> read.contains(message.getId()));

		return CompletableFuture.completedFuture(null);
	}

	/**
	 * Lets Webster write to a player on the website, where the player reads nothing yet.
	 *
	 * @param recipient the player
	 */
	void writeFromWebsite(@NotNull Participant recipient) {
		Message message = fromWebster(recipient, "Written on the website");
		messages.addFirst(message);
		keep(message);
	}

	private static Message fromWebster(Participant recipient, String text) {
		return Message.builder()
				.id(UUID.randomUUID().toString())
				.sender(WEBSTER)
				.recipient(recipient)
				.content(Component.text(text))
				.timestamp(Instant.now())
				.build();
	}

	private MessageOutcome keep(Message message) {
		waiting.add(message);

		return new MessageOutcome.Waiting();
	}
}
