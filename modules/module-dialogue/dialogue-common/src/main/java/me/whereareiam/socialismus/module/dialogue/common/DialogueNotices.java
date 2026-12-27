package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.moderation.SpiedMessages;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells players about their private messages, such as why one was not sent, in the words of {@code messages}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DialogueNotices {
	private final DialogueMessages messages;
	private final Spying spying;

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
			sender.send(reason);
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

	/**
	 * Tells the sender that the recipient is away and gets their message later.
	 */
	public void waiting(@NotNull SocialismusPlayer sender, @NotNull String recipientName) {
		send(sender, messages.messaging().waiting(recipientName));
	}

	/**
	 * Tells a player that the message system did not answer.
	 */
	public void failed(@NotNull SocialismusPlayer player) {
		send(player, messages.messaging().failed());
	}

	public void noUnread(@NotNull SocialismusPlayer player) {
		send(player, messages.unread().none());
	}

	public void noUnreadFrom(@NotNull SocialismusPlayer player, @NotNull String senderName) {
		send(player, messages.unread().noneFrom(senderName));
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
	public void ignored(@NotNull SocialismusPlayer player, @NotNull List<Participant> ignored) {
		DialogueMessages.Listing listing = messages.control().ignore().list();
		if (ignored.isEmpty()) {
			send(player, listing.empty());
			return;
		}

		send(player, listing.header(lines(ignored.stream().map(other -> listing.entry(other.getName())).toList())));
	}

	/**
	 * Tells a player who sent or received a private message that staff can read them, as often as {@code spy.notice}
	 * says.
	 */
	public void readByStaff(@NotNull SocialismusPlayer player) {
		spying.notify(SpiedMessages.ID, player, messages.spy().notice());
	}

	public void noConversations(@NotNull SocialismusPlayer sender) {
		send(sender, messages.messaging().reply().noConversations());
	}

	/**
	 * Tells the sender they have no conversation to answer, followed by their recent conversations.
	 *
	 * @param sender   the player who replied
	 * @param partners the partners of their conversations, the most recently active first
	 */
	public void noPartner(@NotNull SocialismusPlayer sender, @NotNull List<Participant> partners) {
		DialogueMessages.Reply reply = messages.messaging().reply();

		List<Message> lines = new ArrayList<>();
		for (int i = 0; i < partners.size(); i++)
			lines.add(reply.conversation(i + 1, partners.get(i).getName()));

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
		player.send(message);
	}
}
