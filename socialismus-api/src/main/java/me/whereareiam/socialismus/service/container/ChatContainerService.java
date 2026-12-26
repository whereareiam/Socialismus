package me.whereareiam.socialismus.service.container;

import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.InternalChat;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service interface for managing chat containers in the Socialismus system.
 * Provides methods for adding, updating, retrieving, and checking existence of chats.
 */
public interface ChatContainerService {
	/**
	 * Adds an internal chat to the container.
	 *
	 * @param chat the internal chat to add
	 */
	void addChat(InternalChat chat);

	/**
	 * Adds a chat to those of the chat files. It stays across reloads until it is {@linkplain #removeChat removed},
	 * except while a chat of the files has the same id, which comes first.
	 *
	 * @param chat the chat to add
	 */
	void addChat(Chat chat);

	/**
	 * Removes a chat, so a module that added one takes it away when it stops. A chat of the chat files is back after
	 * the next reload.
	 *
	 * @param id the ID of the chat to remove
	 */
	void removeChat(String id);

	/**
	 * Updates an existing chat identified by its ID.
	 *
	 * @param id   the ID of the chat to updater
	 * @param chat the new chat data
	 */
	void updateChat(String id, Chat chat);

	/**
	 * Checks if a chat with the given ID exists.
	 *
	 * @param id the chat ID to check
	 * @return true if the chat exists, false otherwise
	 */
	boolean hasChat(String id);

	/**
	 * Checks if a chat with the given symbol exists.
	 *
	 * @param symbol the chat symbol to check
	 * @return true if the chat exists, false otherwise
	 */
	boolean hasChatBySymbol(String symbol);

	/**
	 * Retrieves an internal chat by its ID.
	 *
	 * @param id the ID of the chat to retrieve
	 * @return an Optional containing the chat if found, empty otherwise
	 */
	Optional<InternalChat> getChat(String id);

	/**
	 * Retrieves all internal chats matching the given symbol.
	 *
	 * @param symbol the symbol to match
	 * @return a list of matching internal chats
	 */
	List<InternalChat> getChatBySymbol(String symbol);

	/**
	 * Retrieves all internal chats in the container.
	 *
	 * @return a set of all internal chats
	 */
	Set<InternalChat> getChats();
}