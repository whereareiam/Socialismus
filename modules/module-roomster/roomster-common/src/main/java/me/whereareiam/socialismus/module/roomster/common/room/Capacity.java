package me.whereareiam.socialismus.module.roomster.common.room;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

/**
 * How many members a room may have, which follows the limits of its owner. They can only be read while the owner is on
 * this server, so the room remembers them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Capacity implements EventListener {
	private final RoomsterConditions conditions;
	private final PlayerRegistry players;
	private final RoomDirectory directory;
	private final Stores stores;

	@SocialisticEvent
	public void onPlayerAdded(SocialismusPlayerAddedEvent event) {
		SocialismusPlayer player = event.getPlayer();
		if (!player.isHostedHere()) return;

		directory.of(player.getUniqueId()).stream()
				.filter(room -> room.getOwner().equals(player.getUniqueId()))
				.map(room -> room.withCapacity(of(player)))
				.filter(room -> directory.find(room.getId()).filter(room::equals).isEmpty())
				.forEach(room -> stores.of(RoomsterStores.ROOMS).put(room.getId(), room));
	}

	/**
	 * Returns the capacity a player's rooms have.
	 *
	 * @param owner the player, on this server
	 * @return how many members, {@link Room#UNLIMITED} for any number
	 */
	public int of(@NotNull SocialismusPlayer owner) {
		return conditions.limit(owner).getMembers();
	}

	/**
	 * Returns a room with the capacity its owner has now, or the one it remembers when the owner is not on this server.
	 *
	 * @param room the room
	 * @return the room
	 */
	public @NotNull Room refreshed(@NotNull Room room) {
		return players.getPlayerData(room.getOwner())
				.filter(SocialismusPlayer::isHostedHere)
				.map(owner -> room.withCapacity(of(owner)))
				.orElse(room);
	}
}
