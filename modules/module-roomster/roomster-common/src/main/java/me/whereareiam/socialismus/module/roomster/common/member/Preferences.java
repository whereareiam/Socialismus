package me.whereareiam.socialismus.module.roomster.common.member;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * What players chose for themselves: their current room, the rooms they muted and whether they want invites.
 */
@Singleton
public class Preferences {
	private final Store<UUID, RoomPreferences> preferences;
	private final RoomDirectory directory;

	@Inject
	public Preferences(@NotNull Stores stores, @NotNull RoomDirectory directory) {
		this.preferences = stores.of(RoomsterStores.PREFERENCES);
		this.directory = directory;
	}

	/**
	 * Returns the room a player writes to: the one they chose, or else the one they joined last.
	 *
	 * @param player the player's unique id
	 * @return the room, empty when they are in none
	 */
	public @NotNull Optional<Room> current(@NotNull UUID player) {
		UUID chosen = of(player).getCurrent();
		if (chosen != null && directory.member(chosen, player).isPresent()) return directory.find(chosen);

		return directory.of(player).stream().findFirst();
	}

	/**
	 * Chooses the room a player writes to.
	 *
	 * @param player the player's unique id
	 * @param room   the room
	 */
	public void use(@NotNull UUID player, @NotNull Room room) {
		preferences.put(player, of(player).withCurrent(room.getId()));
	}

	/**
	 * Tells whether a player muted a room.
	 *
	 * @param player the player's unique id
	 * @param room   the room's id
	 * @return whether they do not see its messages
	 */
	public boolean isMuted(@NotNull UUID player, @NotNull UUID room) {
		return of(player).getMuted().contains(room);
	}

	/**
	 * Mutes a room for a player, or unmutes it.
	 *
	 * @param player the player's unique id
	 * @param room   the room's id
	 * @param muted  whether they no longer see its messages
	 */
	public void mute(@NotNull UUID player, @NotNull UUID room, boolean muted) {
		RoomPreferences before = of(player);
		Set<UUID> rooms = new HashSet<>(before.getMuted());
		boolean changed = muted ? rooms.add(room) : rooms.remove(room);
		if (changed) preferences.put(player, before.withMuted(rooms));
	}

	/**
	 * Tells whether a player wants no invites.
	 *
	 * @param player the player's unique id
	 * @return whether nobody may invite them
	 */
	public boolean isInvitesOff(@NotNull UUID player) {
		return of(player).isInvitesOff();
	}

	/**
	 * Turns invites off for a player, or on again.
	 *
	 * @param player the player's unique id
	 * @param off    whether nobody may invite them
	 */
	public void setInvitesOff(@NotNull UUID player, boolean off) {
		preferences.put(player, of(player).withInvitesOff(off));
	}

	private RoomPreferences of(UUID player) {
		return preferences.get(player).orElse(RoomPreferences.NONE);
	}
}
