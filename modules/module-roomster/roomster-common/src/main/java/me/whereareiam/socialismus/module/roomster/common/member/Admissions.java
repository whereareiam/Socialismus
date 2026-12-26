package me.whereareiam.socialismus.module.roomster.common.member;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Who may come into a room beside those already in it: the invited, and never the banned.
 */
@Singleton
public class Admissions {
	private final Store<String, RoomInvite> invites;
	private final Store<String, RoomBan> bans;
	private final Provider<RoomsterSettings> settings;

	@Inject
	public Admissions(@NotNull Stores stores, @NotNull Provider<RoomsterSettings> settings) {
		this.invites = stores.of(RoomsterStores.INVITES);
		this.bans = stores.of(RoomsterStores.BANS);
		this.settings = settings;
	}

	/**
	 * Invites a player, for as long as {@code invites.expiry} says.
	 *
	 * @param invite the invite
	 */
	public void invite(@NotNull RoomInvite invite) {
		invites.put(RoomsterStores.key(invite.room(), invite.player()), invite, settings.get().getInvites().getExpiry());
	}

	/**
	 * Finds the invite of a player to a room.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 * @return the invite, empty when there is none or it expired
	 */
	public @NotNull Optional<RoomInvite> invite(@NotNull UUID room, @NotNull UUID player) {
		return invites.get(RoomsterStores.key(room, player));
	}

	/**
	 * Returns the invites of a player.
	 *
	 * @param player the player's unique id
	 * @return the invites that still hold
	 */
	public @NotNull List<RoomInvite> invitesOf(@NotNull UUID player) {
		return invites.entries().values().stream().filter(invite -> invite.player().equals(player)).toList();
	}

	/**
	 * Takes the invite of a player to a room back.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 */
	public void withdraw(@NotNull UUID room, @NotNull UUID player) {
		String key = RoomsterStores.key(room, player);
		if (invites.get(key).isPresent()) invites.remove(key);
	}

	/**
	 * Bans a player from a room, and withdraws their invite.
	 *
	 * @param ban the ban
	 */
	public void ban(@NotNull RoomBan ban) {
		withdraw(ban.room(), ban.player());
		bans.put(RoomsterStores.key(ban.room(), ban.player()), ban);
	}

	/**
	 * Tells whether a player is banned from a room.
	 *
	 * @param room   the room's id
	 * @param player the player's unique id
	 * @return whether they are
	 */
	public boolean isBanned(@NotNull UUID room, @NotNull UUID player) {
		return bans.get(RoomsterStores.key(room, player)).isPresent();
	}

	/**
	 * Lifts the ban of a player.
	 *
	 * @param room the room's id
	 * @param name the player's name, ignoring case
	 * @return the ban, empty when nobody of that name is banned
	 */
	public @NotNull Optional<RoomBan> unban(@NotNull UUID room, @NotNull String name) {
		Optional<RoomBan> found = bans.entries().values().stream()
				.filter(ban -> ban.room().equals(room) && ban.name().equalsIgnoreCase(name))
				.findFirst();
		found.ifPresent(ban -> bans.remove(RoomsterStores.key(room, ban.player())));

		return found;
	}

	/**
	 * Forgets the invites and bans of a room that is gone.
	 *
	 * @param room the room's id
	 */
	public void forget(@NotNull UUID room) {
		invites.entries().values().stream()
				.filter(invite -> invite.room().equals(room))
				.forEach(invite -> withdraw(room, invite.player()));
		bans.entries().values().stream()
				.filter(ban -> ban.room().equals(room))
				.forEach(ban -> bans.remove(RoomsterStores.key(room, ban.player())));
	}
}
