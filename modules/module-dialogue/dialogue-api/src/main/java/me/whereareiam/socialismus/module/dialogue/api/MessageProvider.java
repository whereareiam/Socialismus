package me.whereareiam.socialismus.module.dialogue.api;

import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.store.IgnoreStore;
import me.whereareiam.socialismus.module.dialogue.api.store.PreferencesStore;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The message system behind Dialogue: it decides what becomes of a message, keeps what waits for players who are away
 * and knows whom {@code /reply} answers. Dialogue has one of its own; a module replaces it by offering another under
 * {@link DialogueResources#PROVIDER}, such as one that keeps private messages in a backend a website shares:
 *
 * <pre>{@code
 * @Override
 * public List<ProvidedResource<?>> provideResources() {
 *     return List.of(ProvidedResource.of(DialogueResources.PROVIDER, new BackendMessages(backend, delivery)));
 * }
 * }</pre>
 *
 * Dialogue uses it from then on and goes back to its own when the module stops. A module that only wants the data kept
 * elsewhere offers {@link DialogueResources#STORES} instead and leaves the rules to Dialogue.
 *
 * <p>Everything players see stays with Dialogue, whichever provider is in use: the commands, who may write to whom, the
 * checks of a text, the formats, the summary on join and what staff read. A message a provider is given has passed all
 * that concerns its sender. A provider shows a message to a recipient on this server through {@link MessageDelivery}.
 *
 * <p>Methods are called on whichever thread a player's command or chat runs on, so they return at once and complete
 * later. A future that fails makes Dialogue tell the player that it did not work.
 */
public interface MessageProvider {
	/**
	 * Finds someone who is not online under the name a player typed. Dialogue finds those who are online itself.
	 *
	 * @param name the name, in any casing
	 * @return who has that name now, empty when nobody known does
	 */
	@NotNull CompletableFuture<Optional<Participant>> find(@NotNull String name);

	/**
	 * Takes a message, written by a player of this server or by someone outside it, delivers or keeps it, and adds it to
	 * the conversation of both.
	 *
	 * @param message the message
	 * @return what became of it
	 */
	@NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message);

	/**
	 * Returns the conversations of a player. {@code /reply} answers the first of them, unless it is too old.
	 *
	 * @param player the player's unique id
	 * @return the conversations, the one the player last had to do with first
	 */
	@NotNull CompletableFuture<List<Conversation>> conversations(@NotNull UUID player);

	/**
	 * Returns the messages that wait for a player: those they have not been shown in the game or read elsewhere. Reading
	 * them here changes nothing.
	 *
	 * @param player the player's unique id
	 * @return the messages, the oldest first
	 */
	@NotNull CompletableFuture<List<Message>> unread(@NotNull UUID player);

	/**
	 * Takes note that a player read their conversation with someone, because they opened it or wrote back. Messages of
	 * {@link #unread} that are not among those shown keep waiting, such as one the player may not receive where they are.
	 *
	 * @param player  the player's unique id
	 * @param partner the partner's unique id
	 * @param shown   the waiting messages they were shown for it, empty when none waited
	 * @return completes once it is noted
	 */
	@NotNull CompletableFuture<Void> read(@NotNull UUID player, @NotNull UUID partner, @NotNull List<Message> shown);

	/**
	 * Returns the list of whom each player ignores, when this provider keeps it, so there is one list for the game and
	 * everything else. Dialogue then reads and changes it instead of its own, for private messages and chat alike. It is
	 * asked while a chat message is sent, so it answers from memory.
	 *
	 * @return the list, empty when Dialogue's own is used
	 */
	default @NotNull Optional<IgnoreStore> ignores() {
		return Optional.empty();
	}

	/**
	 * Returns what players decided about their private messages, when this provider keeps it, as {@link #ignores} does.
	 *
	 * @return the preferences, empty when Dialogue's own are used
	 */
	default @NotNull Optional<PreferencesStore> preferences() {
		return Optional.empty();
	}
}
