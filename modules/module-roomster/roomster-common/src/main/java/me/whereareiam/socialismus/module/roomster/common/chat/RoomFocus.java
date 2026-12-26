package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.chat.focus.FocusTarget;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * Switches what a player writes in chat into a room, as {@code /g} alone does. It stays in that room, whichever one the
 * player chooses later, until they switch back or are in the room no longer.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomFocus {
	private static final String MODULE = "roomster";

	private final ChatFocus focus;
	private final RoomsChat chat;
	private final RoomDirectory directory;
	private final Preferences preferences;
	private final PlayerRegistry players;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	/**
	 * Switches a player's chat into their current room, or back when it goes there already.
	 *
	 * @param player the player, who is told when they are in no room
	 */
	public void toggle(@NotNull SocialismusPlayer player) {
		Optional<Room> room = preferences.current(player.getUniqueId());
		if (room.isEmpty()) {
			player.send(messages.rooms().none(commands.line(RoomsterCommands.LIST)));
			return;
		}

		if (isIn(player, room.get().getId())) {
			focus.leave(player);
			return;
		}

		if (chat.find().isEmpty()) {
			player.send(messages.writing().refused(room.get().getName()));
			return;
		}

		focus.enter(player, new RoomTarget(RoomReference.to(room.get())));
	}

	/**
	 * Switches players back from now on once they are in their room no longer, on whichever server that happened.
	 *
	 * @param stores Socialismus's stores
	 */
	public void watch(@NotNull Stores stores) {
		stores.of(RoomsterStores.MEMBERS).onChange((key, before, member) -> {
			if (before == null || member != null) return;

			players.getPlayerData(before.getPlayer())
					.filter(player -> isIn(player, before.getRoom()))
					.ifPresent(focus::leave);
		});
	}

	/**
	 * Switches every player back.
	 */
	public void close() {
		focus.close(MODULE);
	}

	private boolean isIn(SocialismusPlayer player, UUID room) {
		return focus.current(player)
				.filter(RoomTarget.class::isInstance)
				.filter(target -> ((RoomTarget) target).entered.room().equals(room))
				.isPresent();
	}

	@RequiredArgsConstructor
	private final class RoomTarget implements FocusTarget {
		private final RoomReference entered;

		@Override
		public @NotNull String module() {
			return MODULE;
		}

		@Override
		public @NotNull Message entered() {
			return messages.writing().switched(name(), commands.line(RoomsterCommands.WRITE));
		}

		@Override
		public @NotNull Message left() {
			return messages.writing().switchedBack(name());
		}

		@Override
		public boolean take(@NotNull ChatMessage message) {
			SocialismusPlayer player = message.getSender();
			Optional<InternalChat> rooms = chat.find();
			if (rooms.isEmpty() || directory.member(entered.room(), player.getUniqueId()).isEmpty()) {
				focus.leave(player);
				return false;
			}

			message.setChat(rooms.get());
			message.setAttribute(RoomReference.ATTRIBUTE, entered);

			return true;
		}

		private String name() {
			return directory.find(entered.room()).map(Room::getName).orElse(entered.name());
		}
	}
}
