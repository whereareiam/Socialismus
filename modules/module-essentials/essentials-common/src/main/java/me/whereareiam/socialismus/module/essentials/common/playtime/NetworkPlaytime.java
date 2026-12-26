package me.whereareiam.socialismus.module.essentials.common.playtime;

import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.module.essentials.api.playtime.Playtime;
import me.whereareiam.socialismus.module.essentials.api.playtime.PlaytimeSource;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeStores.ServerKind;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adds up what every server knows of a player's playtime. This server reads its own share once when the player joins
 * and counts on from there, so a chat thread never asks the game, and tells the others with {@link #save()} and when
 * the player leaves.
 * <p>
 * A proxy's time is also time on the servers behind it. So the game servers' shares are added up, the proxies' too, and
 * the larger sum counts: a proxy fills in for servers without Essentials, and no hour counts twice.
 */
public final class NetworkPlaytime implements Playtime, EventListener {
	private final Store<String, Duration> shares;
	private final Store<String, ServerKind> servers;
	private final PlayerRegistry players;
	private final PlaytimeSource source;
	private final String server;
	private final Clock clock;
	private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();

	/**
	 * Makes this server one of those that keep a share.
	 *
	 * @param stores  where the shares are kept
	 * @param players the players online here
	 * @param source  reads this server's own share
	 * @param server  this server's id
	 * @param kind    what its share counts
	 * @param clock   tells how long a player has been online
	 */
	public NetworkPlaytime(
			@NotNull Stores stores,
			@NotNull PlayerRegistry players,
			@NotNull PlaytimeSource source,
			@NotNull String server,
			@NotNull ServerKind kind,
			@NotNull Clock clock
	) {
		this.shares = stores.of(PlaytimeStores.SHARES);
		this.servers = stores.of(PlaytimeStores.SERVERS);
		this.players = players;
		this.source = source;
		this.server = server;
		this.clock = clock;
		servers.put(server, kind);
	}

	@Override
	public @NotNull Duration everywhere(@NotNull UUID player) {
		Duration games = Duration.ZERO;
		Duration proxies = Duration.ZERO;
		for (Map.Entry<String, ServerKind> each : servers.entries().entrySet()) {
			Duration share = each.getKey().equals(server) ? here(player) : share(player, each.getKey());
			if (each.getValue() == ServerKind.PROXY) proxies = proxies.plus(share);
			else games = games.plus(share);
		}

		return games.compareTo(proxies) >= 0 ? games : proxies;
	}

	@Override
	public @NotNull Duration here(@NotNull UUID player) {
		// The server may not have known the player yet when they were registered, such as NeoForge during a join.
		if (!sessions.containsKey(player) && players.hasPlayerData(player)) count(player);
		Session session = sessions.get(player);

		return session == null ? share(player, server) : session.played(clock.instant());
	}

	/**
	 * Tells the other servers how long the online players have played here by now.
	 */
	public void save() {
		players.getPlayers().forEach(player -> count(player.getUniqueId()));
		sessions.forEach(this::save);
	}

	/**
	 * Counts an online player from now on, once the server knows how long they have played.
	 *
	 * @param player the player
	 */
	public void count(@NotNull UUID player) {
		sessions.computeIfAbsent(player, id -> source.played(id).map(played -> new Session(played, clock.instant())).orElse(null));
	}

	@SocialisticEvent
	public void onJoined(SocialismusPlayerAddedEvent event) {
		count(event.getPlayer().getUniqueId());
	}

	@SocialisticEvent
	public void onLeft(SocialismusPlayerRemovedEvent event) {
		UUID player = event.getPlayer().getUniqueId();
		// One the server did not know while they joined, and nobody asked about since, is counted now.
		count(player);
		Optional.ofNullable(sessions.remove(player)).ifPresent(session -> save(player, session));
	}

	static String key(UUID player, String server) {
		return player + "/" + server;
	}

	private Duration share(UUID player, String server) {
		return shares.get(key(player, server)).orElse(Duration.ZERO);
	}

	private void save(UUID player, Session session) {
		shares.put(key(player, server), session.played(clock.instant()));
	}

	private record Session(Duration before, Instant since) {
		Duration played(Instant now) {
			return before.plus(Duration.between(since, now));
		}
	}
}
