package me.whereareiam.socialismus.module.dialogue.api.store;

import org.jetbrains.annotations.NotNull;

/**
 * Where Dialogue's own message system keeps its data. By default that is Socialismus's stores: this server's memory,
 * shared with the other servers by SocialismusNetwork and kept across restarts by SocialismusDatabase. A module that
 * keeps it elsewhere offers all five under
 * {@link me.whereareiam.socialismus.module.dialogue.api.DialogueResources#STORES}; the rules stay Dialogue's.
 *
 * <p>Every store is asked on chat and command threads, so it answers from memory and saves in the background.
 */
public interface DialogueStores {
	/**
	 * Returns who writes with whom.
	 */
	@NotNull ConversationStore conversations();

	/**
	 * Returns the messages that wait for players who are away.
	 */
	@NotNull WaitingStore waiting();

	/**
	 * Returns whom each player ignores.
	 */
	@NotNull IgnoreStore ignores();

	/**
	 * Returns what players decided about their private messages.
	 */
	@NotNull PreferencesStore preferences();

	/**
	 * Returns the players who can be written to while they are away.
	 */
	@NotNull ParticipantStore participants();
}
