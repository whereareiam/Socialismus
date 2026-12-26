package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * The one chat of all rooms, from {@code chat.yml}, kept among Socialismus's chats.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomsChat implements EventListener {
	private final Provider<RoomsChatConfig> config;
	private final ChatContainerService chats;

	private volatile @Nullable String added;

	/**
	 * Adds the chat to Socialismus's, in place of the one added before.
	 */
	public synchronized void add() {
		remove();

		Chat chat = config.get().getChat();
		if (!chat.isEnabled()) return;

		chats.addChat(chat);
		added = chat.getId();
	}

	/**
	 * Takes the chat away.
	 */
	public synchronized void remove() {
		if (added != null) chats.removeChat(added);
		added = null;
	}

	/**
	 * Returns the chat.
	 *
	 * @return the chat, empty when it is disabled or could not be added
	 */
	public @NotNull Optional<InternalChat> find() {
		String id = added;

		return id == null ? Optional.empty() : chats.getChat(id);
	}

	/**
	 * Tells whether a message is written in the rooms chat.
	 *
	 * @param message the message
	 * @return whether it is
	 */
	public boolean holds(@NotNull ChatMessage message) {
		return message.getChat() != null && message.getChat().getId().equals(added);
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		add();
	}
}
