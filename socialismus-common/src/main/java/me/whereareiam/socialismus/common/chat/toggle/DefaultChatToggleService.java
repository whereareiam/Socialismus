package me.whereareiam.socialismus.common.chat.toggle;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.ChatToggleService;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultChatToggleService implements ChatToggleService {
	private final Provider<ChatSettings> settings;
	private final TextService texts;
	private final ChatMessages messages;
	private final ChatContainerService chats;
	private final ChatToggles toggles;

	@Override
	public void toggle(@NotNull SocialismusPlayer player, @NotNull String chatId) {
		ChatMessages.Toggle notices = messages.toggle();
		if (!settings.get().getToggle().isEnabled()) {
			tell(player, notices.unavailable());
			return;
		}

		Optional<InternalChat> chat = chats.getChat(chatId);
		if (chat.isEmpty()) {
			tell(player, notices.unknown(chatId));
			return;
		}
		if (!chat.get().getParameters().isToggleable()) {
			tell(player, notices.notToggleable(chatId));
			return;
		}

		boolean off = !toggles.isOff(player.getUniqueId(), chatId);
		toggles.setOff(player.getUniqueId(), chatId, off);
		tell(player, off ? notices.off(chatId) : notices.on(chatId));
	}

	private void tell(SocialismusPlayer player, Message notice) {
		texts.messenger().send(player, notice);
	}
}
