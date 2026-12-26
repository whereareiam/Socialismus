package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.chat.render.ChatRenderContext;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * {@code {room}} in the formats of the rooms chat: the name of the message's room, which a click makes the reader's
 * current one.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomPlaceholder implements ChatPlaceholderResolver {
	private final TextService texts;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	@Override
	public String key() {
		return "room";
	}

	@Override
	public @Nullable Component resolve(ChatRenderContext context) {
		return context.getMessage().getAttribute(RoomReference.ATTRIBUTE)
				.map(room -> texts.messenger().word(texts.recipient(context.getRecipient()), messages.name(room.name()))
						.clickEvent(ClickEvent.runCommand(commands.line(RoomsterCommands.USE, room.name()))))
				.orElse(null);
	}
}
