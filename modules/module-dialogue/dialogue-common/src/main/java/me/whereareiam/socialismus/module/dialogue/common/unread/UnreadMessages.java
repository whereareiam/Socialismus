package me.whereareiam.socialismus.module.dialogue.common.unread;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.UnreadConversation;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import me.whereareiam.socialismus.module.dialogue.common.delivery.LocalDelivery;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * What waits for a player: who wrote, and reading it. A conversation is read once the player opens it or writes back.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class UnreadMessages {
	private final CurrentMessaging messaging;
	private final Participants participants;
	private final LocalDelivery delivery;
	private final ProviderCalls calls;
	private final UnreadSummary summary;
	private final DialogueNotices notices;

	/**
	 * Returns what waits for a player and may reach them now.
	 *
	 * @param player the player, on this server
	 * @return the conversations, the one that waits longest first
	 */
	public @NotNull CompletableFuture<List<UnreadConversation>> of(@NotNull SocialismusPlayer player) {
		return messaging.provider().unread(player.getUniqueId()).thenApply(messages -> readable(player, messages));
	}

	/**
	 * Shows a player everyone who wrote to them, or that nothing waits.
	 *
	 * @param player the player
	 */
	public void show(@NotNull SocialismusPlayer player) {
		calls.ask(player, () -> of(player), unread -> {
			if (unread.isEmpty()) notices.noUnread(player);
			else player.send(summary.everyone(unread));
		});
	}

	/**
	 * Shows a player what someone wrote.
	 *
	 * @param player the player
	 * @param name   the name of who wrote, in any casing
	 */
	public void open(@NotNull SocialismusPlayer player, @NotNull String name) {
		calls.ask(player, () -> of(player).thenCompose(unread -> unread.stream()
				.filter(conversation -> conversation.getPartner().getName().equalsIgnoreCase(name))
				.findFirst()
				.map(conversation -> read(player, conversation.getPartner(), conversation.getMessages()).thenApply(done -> true))
				.orElseGet(() -> CompletableFuture.completedFuture(false))), opened -> {
			if (!opened) notices.noUnreadFrom(player, name);
		});
	}

	/**
	 * Makes a conversation read because the player wrote back, after showing them what still waited in it.
	 *
	 * @param player  the player
	 * @param partner whom they wrote to
	 * @return completes once it is read
	 */
	public @NotNull CompletableFuture<Void> answered(@NotNull SocialismusPlayer player, @NotNull Participant partner) {
		return of(player).thenCompose(unread -> read(player, partner, unread.stream()
				.filter(conversation -> conversation.getPartner().equals(partner))
				.findFirst()
				.map(UnreadConversation::getMessages)
				.orElse(List.of())));
	}

	private CompletableFuture<Void> read(SocialismusPlayer player, Participant partner, List<Message> messages) {
		messages.forEach(message -> delivery.showWaiting(message, player));

		return messaging.provider().read(player.getUniqueId(), partner.getUniqueId(), messages);
	}

	private List<UnreadConversation> readable(SocialismusPlayer player, List<Message> messages) {
		Map<Participant, List<Message>> byPartner = new LinkedHashMap<>();
		for (Message message : messages) {
			Message current = message.withSender(participants.named(message.getSender())).withRecipient(Participant.of(player));
			if (delivery.mayShow(current, player))
				byPartner.computeIfAbsent(current.getSender(), partner -> new ArrayList<>()).add(current);
		}

		return byPartner.entrySet().stream()
				.map(entry -> new UnreadConversation(entry.getKey(), List.copyOf(entry.getValue())))
				.toList();
	}
}
