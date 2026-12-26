package me.whereareiam.socialismus.module.essentials.feature.lock;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.essentials.common.feature.ChatCommands;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;

import java.util.Optional;

/**
 * {@code /chat lock <chat>} and {@code /chat unlock <chat>}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class LockCommands {
	private final ChatLocks locks;
	private final LockMessages messages;
	private final ChatCommands chats;

	@Definition("chat-lock")
	@Command("chat lock <chat>")
	public void lock(SocialismusSender sender, @Argument(value = "chat", suggestions = "chats") String chat) {
		if (!chats.accepts(sender, LockFeature.ID, chat)) return;

		Optional<String> before = locks.lock(chat, sender.getUsername());
		sender.send(before.map(by -> messages.alreadyLocked(chat, by)).orElseGet(() -> messages.locked(chat)));
	}

	@Definition("chat-unlock")
	@Command("chat unlock <chat>")
	public void unlock(SocialismusSender sender, @Argument(value = "chat", suggestions = "chats") String chat) {
		if (!chats.accepts(sender, LockFeature.ID, chat)) return;

		sender.send(locks.unlock(chat) ? messages.unlocked(chat) : messages.notLocked(chat));
	}
}
