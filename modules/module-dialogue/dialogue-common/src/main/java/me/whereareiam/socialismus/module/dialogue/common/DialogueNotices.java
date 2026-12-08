package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.IgnoredPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.api.type.DeliveryStatus;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells a player why their private message was not sent, in the words of {@code messages}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DialogueNotices {
	private final TextService texts;
	private final DialogueMessages messages;

	public void samePlayer(@NotNull SocialismusPlayer sender) {
		send(sender, messages.messaging().samePlayer());
	}

	/**
	 * Tells the sender that {@code messaging.requires} refuse their message.
	 *
	 * @param sender        the player who wrote it
	 * @param recipientName the recipient's name
	 * @param reason        why, as the conditions were worded; {@code null} tells {@code notAllowed}
	 */
	public void notAllowed(@NotNull SocialismusPlayer sender, @NotNull String recipientName, @Nullable Display reason) {
		if (reason != null) {
			texts.messenger().send(sender, reason);
			return;
		}

		send(sender, messages.messaging().notAllowed(recipientName));
	}

	public void noRecipient(@NotNull SocialismusPlayer sender, @NotNull String recipientName) {
		send(sender, messages.messaging().noRecipient(recipientName));
	}

	public void noConversationMode(@NotNull SocialismusPlayer player) {
		send(player, messages.messaging().conversationMode().unavailable());
	}

	public void conversationEntered(@NotNull SocialismusPlayer player, @NotNull String partner) {
		send(player, messages.messaging().conversationMode().entered(partner));
	}

	public void conversationLeft(@NotNull SocialismusPlayer player, @NotNull String partner) {
		send(player, messages.messaging().conversationMode().left(partner));
	}

	/**
	 * Tells the sender why their message did not reach the recipient.
	 *
	 * @param sender        the player who wrote it
	 * @param recipientName the recipient's name
	 * @param status        why: the recipient is offline, turned messages off, or ignores the sender
	 */
	public void undelivered(@NotNull SocialismusPlayer sender, @NotNull String recipientName, @NotNull DeliveryStatus status) {
		switch (status) {
			case MESSAGES_OFF -> send(sender, messages.control().toggle().blocked(recipientName));
			case IGNORED -> send(sender, messages.control().ignore().blocked(recipientName));
			case RECIPIENT_OFFLINE -> noRecipient(sender, recipientName);
			default -> {
			}
		}
	}

	public void messagesToggled(@NotNull SocialismusPlayer player, boolean off) {
		send(player, off ? messages.control().toggle().off() : messages.control().toggle().on());
	}

	public void toggleUnavailable(@NotNull SocialismusPlayer player) {
		send(player, messages.control().toggle().unavailable());
	}

	public void ignoreChanged(@NotNull SocialismusPlayer player, @NotNull String target, boolean ignored) {
		DialogueMessages.Ignore ignore = messages.control().ignore();
		send(player, ignored ? ignore.added(target) : ignore.removed(target));
	}

	public void ignoreExempt(@NotNull SocialismusPlayer player, @NotNull String target) {
		send(player, messages.control().ignore().exempt(target));
	}

	public void ignoreUnavailable(@NotNull SocialismusPlayer player) {
		send(player, messages.control().ignore().unavailable());
	}

	/**
	 * Shows a player whom they ignore.
	 */
	public void ignored(@NotNull SocialismusPlayer player, @NotNull List<IgnoredPlayer> ignored) {
		DialogueMessages.Listing listing = messages.control().ignore().list();
		if (ignored.isEmpty()) {
			send(player, listing.empty());
			return;
		}

		send(player, listing.header(lines(ignored.stream().map(other -> listing.entry(other.getName())).toList())));
	}

	public void spyToggled(@NotNull SocialismusPlayer player, boolean spying) {
		DialogueMessages.Spy spy = messages.moderation().spy();
		send(player, spying ? spy.on() : spy.off());
	}

	public void spyUnavailable(@NotNull SocialismusPlayer player) {
		send(player, messages.moderation().spy().unavailable());
	}

	public void noConversations(@NotNull SocialismusPlayer sender) {
		send(sender, messages.messaging().reply().noConversations());
	}

	public void partnerOffline(@NotNull SocialismusPlayer sender, @NotNull String partner) {
		send(sender, messages.messaging().reply().partnerOffline(partner));
	}

	/**
	 * Tells the sender they have no conversation to answer, followed by their recent conversations.
	 *
	 * @param sender        the player who replied
	 * @param conversations their conversations, the most recently active first
	 */
	public void noPartner(@NotNull SocialismusPlayer sender, @NotNull List<Conversation> conversations) {
		DialogueMessages.Reply reply = messages.messaging().reply();

		List<Message> lines = new ArrayList<>();
		for (int i = 0; i < conversations.size(); i++)
			lines.add(reply.conversation(i + 1, conversations.get(i).partnerOf(sender.getUsername())));

		send(sender, reply.noPartner(lines(lines)));
	}

	private static Value lines(List<Message> messages) {
		List<Value> values = new ArrayList<>();
		for (Message message : messages) {
			if (!values.isEmpty()) values.add(Value.text("\n"));
			values.add(Value.nested(message));
		}

		return Value.joined(values);
	}

	private void send(SocialismusPlayer player, Message message) {
		texts.messenger().send(player, message);
	}
}
