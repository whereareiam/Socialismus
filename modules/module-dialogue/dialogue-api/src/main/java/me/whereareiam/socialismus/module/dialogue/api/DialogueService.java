package me.whereareiam.socialismus.module.dialogue.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.UnreadConversation;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Private messages as players use them. What becomes of a message is up to the {@link MessageProvider} in use; each
 * method that takes a player tells them the outcome, or why there is none.
 */
public interface DialogueService {
	/**
	 * Sends a private message. A recipient who is online sees it in the first of their {@code received} formats they
	 * meet; for one who is away it waits until they return, unless {@code messaging.offline} is off. The sender sees it
	 * in their {@code sent} format. They are told instead when they write to themselves, when nobody of that name is
	 * known, when {@code messaging.requires} or {@code messaging.reaches} do not let them write to the recipient, or when
	 * the recipient takes no messages from them.
	 *
	 * @param sender        the player who writes
	 * @param recipientName the name of the player to write to, in any casing
	 * @param content       what the sender writes
	 */
	void send(@NotNull SocialismusPlayer sender, @NotNull String recipientName, @NotNull String content);

	/**
	 * Sends a private message to the partner of the sender's most recent conversation, as {@link #send} does, whatever
	 * that partner is called now. The sender is told when that conversation is older than
	 * {@code messaging.reply.timeout} or there is none, along with their recent conversations.
	 *
	 * @param sender  the player who replies
	 * @param content what the sender writes
	 */
	void reply(@NotNull SocialismusPlayer sender, @NotNull String content);

	/**
	 * Starts or ends a conversation with a player: once started, what the player writes in chat goes to the partner
	 * as private messages instead of to a chat, until the player names the same partner again. Naming another
	 * partner moves the conversation to them. The player is told the change, or told why there is none: they named
	 * themselves or nobody known, or {@code messaging.conversationMode} is off.
	 *
	 * @param player      the player who converses
	 * @param partnerName the name of the partner, in any casing
	 */
	void converse(@NotNull SocialismusPlayer player, @NotNull String partnerName);

	/**
	 * Returns the partner a player converses with, when they are in conversation mode.
	 *
	 * @param player the player
	 * @return the partner, or empty
	 */
	@NotNull Optional<Participant> conversationPartner(@NotNull SocialismusPlayer player);

	/**
	 * Returns what waits for a player and may reach them now: not from someone they ignore, not while they turned
	 * messages off, and only where {@code messaging.reaches} lets them receive it.
	 *
	 * @param player the player, on this server
	 * @return the conversations with unread messages, the one that waits longest first
	 */
	@NotNull CompletableFuture<List<UnreadConversation>> unread(@NotNull SocialismusPlayer player);

	/**
	 * Shows a player who wrote to them while they were away and how much, each name clickable to read it.
	 *
	 * @param player the player
	 */
	void showUnread(@NotNull SocialismusPlayer player);

	/**
	 * Shows a player what someone wrote to them while they were away, which makes that conversation read.
	 *
	 * @param player      the player
	 * @param partnerName the name of who wrote, in any casing
	 */
	void open(@NotNull SocialismusPlayer player, @NotNull String partnerName);

	/**
	 * Takes a private message from outside the game, such as from a website, and hands it to the {@link MessageProvider}
	 * in use. What concerns a sender on this server, such as {@code messaging.requires}, is not checked.
	 *
	 * @param message the message, whose sender need not be a player of this server
	 * @return what became of it
	 */
	@NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message);
}
