package me.whereareiam.socialismus.common.chat.spy;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.common.text.SpyMessages;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * The chats as something staff can watch, each on its own by its id.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChatSubject implements SpySubject {
	static final String ID = "chats";

	private final Provider<ChatSettings> settings;
	private final ChatContainerService chats;
	private final SpyMessages messages;

	@Override
	public @NotNull String id() {
		return ID;
	}

	@Override
	public @NotNull Message name() {
		return messages.chats();
	}

	@Override
	public @NotNull SpySettings settings() {
		return settings.get().getSpy();
	}

	@Override
	public @NotNull String path() {
		return "chat.settings.spy";
	}

	@Override
	public @NotNull Collection<String> details() {
		return chats.getChats().stream()
				.filter(chat -> chat.getParameters().isSpyable())
				.map(Chat::getId)
				.sorted()
				.toList();
	}
}
