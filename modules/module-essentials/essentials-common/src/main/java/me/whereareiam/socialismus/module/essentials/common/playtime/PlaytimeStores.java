package me.whereareiam.socialismus.module.essentials.common.playtime;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.store.StoreKey;

import java.time.Duration;

/**
 * What the servers of a network tell each other about playtime. The values are shared through SocialismusNetwork and
 * survive restarts with SocialismusDatabase; without them each server only knows its own.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PlaytimeStores {
	/**
	 * Each server's share of a player's playtime, by {@code player/server}. Only that server writes it, so two servers
	 * never overwrite each other.
	 */
	public static final StoreKey<String, Duration> SHARES = StoreKey.of("essentials:playtime", String.class, Duration.class)
			.replicated()
			.persistent();

	/**
	 * The servers that keep a share, by their id.
	 */
	public static final StoreKey<String, ServerKind> SERVERS = StoreKey.of("essentials:playtime-servers", String.class, ServerKind.class)
			.replicated()
			.persistent();

	/**
	 * What a server's share counts.
	 */
	public enum ServerKind {
		/** The time on that game server. */
		GAME,
		/** The time on the proxy, which is also time on the game servers behind it. */
		PROXY
	}
}
