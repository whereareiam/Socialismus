package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Writes into the rooms chat for a player, as {@code /g} does.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomWriting {
	private final RoomsChat chat;
	private final Preferences preferences;
	private final ChatCoordinationService coordination;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	/**
	 * Writes to the player's current room.
	 *
	 * @param player the player, who is told when they are in none
	 * @param text   what they write
	 */
	public void write(@NotNull SocialismusPlayer player, @NotNull String text) {
		Optional<Room> room = preferences.current(player.getUniqueId());
		if (room.isEmpty()) {
			player.send(messages.rooms().none(commands.line(RoomsterCommands.LIST)));
			return;
		}

		Optional<InternalChat> rooms = chat.find();
		if (rooms.isEmpty()) {
			player.send(messages.writing().refused(room.get().getName()));
			return;
		}

		ChatMessage message = ChatMessage.builder()
				.id(ThreadLocalRandom.current().nextInt())
				.sender(player)
				.recipients(new ArrayList<>())
				.content(Component.text(text))
				.chat(rooms.get())
				.build();
		message.setAttribute(RoomReference.ATTRIBUTE, RoomReference.to(room.get()));
		coordination.coordinate(message);
	}
}
