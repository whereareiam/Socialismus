package me.whereareiam.socialismus.command.executor;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.ChatCommandService;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Writes in one chat, or switches the player's chat there and back. Its aliases are the chat's {@code COMMAND} triggers.
 */
@RequiredArgsConstructor
public class ChatCommand {
	private final ChatCommandService service;
	private final String chat;

	@Command("chat-command [message]")
	public void command(@NotNull SocialismusPlayer player, @Argument("message") @Greedy @Nullable String message) {
		if (message == null) {
			service.toggle(player, chat);
			return;
		}

		service.write(player, chat, message);
	}
}
