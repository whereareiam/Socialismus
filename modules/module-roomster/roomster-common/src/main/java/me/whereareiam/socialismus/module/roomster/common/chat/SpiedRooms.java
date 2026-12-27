package me.whereareiam.socialismus.module.roomster.common.chat;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.event.RoomCreatedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomJoinedEvent;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.UUID;

/**
 * Rooms as something staff can watch, each on its own by its name. Who makes or joins a room is told that they can.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SpiedRooms implements SpySubject, EventListener {
	/**
	 * The word for rooms in {@code /socialspy}.
	 */
	public static final String ID = "rooms";

	private final Provider<RoomsterSettings> settings;
	private final Provider<RoomsChatConfig> chat;
	private final RoomsterMessages messages;
	private final Rooms rooms;
	private final Spying spying;
	private final PlayerRegistry players;

	@Override
	public @NotNull String id() {
		return ID;
	}

	@Override
	public @NotNull Message name() {
		return messages.spy().name();
	}

	@Override
	public @NotNull SpySettings settings() {
		return settings.get().getSpy();
	}

	@Override
	public @NotNull Collection<String> details() {
		return rooms.all().stream().map(Room::getName).sorted().toList();
	}

	@SocialisticEvent
	public void onCreated(RoomCreatedEvent event) {
		tell(event.getRoom().getOwner(), event.getRoom());
	}

	@SocialisticEvent
	public void onJoined(RoomJoinedEvent event) {
		tell(event.getMember().getPlayer(), event.getRoom());
	}

	private void tell(UUID player, Room room) {
		if (!chat.get().getChat().getParameters().isSpyable()) return;

		players.getPlayerData(player).ifPresent(member -> spying.notify(ID, member, messages.spy().notice(room.getName())));
	}
}
