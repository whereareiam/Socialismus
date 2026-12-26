package me.whereareiam.socialismus.module.network.common.node;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.player.DefaultNetworkPlayers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * How a server behind a proxy learns the name it has there: the proxy announces the server of each player, and the
 * players this server hosts are on this server. The name is announced to the network and given to those players, so a
 * server condition judges them here too. On a proxy it does nothing.
 *
 * <p>A player who switches servers is announced on the new one while the old one may still host them, and joins the
 * new one while still announced on the old one. So a server keeps its name when a player is announced elsewhere, and
 * what it learned from an announcement older than the player's arrival counts as a guess: that player's next
 * announcement corrects it, and it is forgotten when they leave before any announcement confirmed it.</p>
 */
public final class ServerName {
	private final NodeDirectory directory;
	private final DefaultNetworkPlayers players;
	private final Supplier<Collection<SocialismusPlayer>> hosted;

	/**
	 * The player the name was guessed from, or {@code null} once it is certain.
	 */
	private @Nullable UUID guessedFrom;
	/**
	 * The other name every player was announced on at the last review.
	 */
	private @Nullable String contradiction;

	/**
	 * Starts learning the name from what proxies announce.
	 *
	 * @param directory announces the name
	 * @param players   the players the network's nodes announce
	 * @param hosted    the players this node hosts
	 */
	public ServerName(
			@NotNull NodeDirectory directory,
			@NotNull DefaultNetworkPlayers players,
			@NotNull Supplier<Collection<SocialismusPlayer>> hosted
	) {
		this.directory = directory;
		this.players = players;
		this.hosted = hosted;
		players.onServerByProxy((player, server) -> learn(player, true));
	}

	/**
	 * Gives a player who joins this server its name before they are judged or announced: the name it learned, or else
	 * the one the proxy announces for the player.
	 */
	public void give(@NotNull SocialismusPlayer player) {
		if (!isServer()) return;

		String server = Optional.ofNullable(directory.self().getServer())
				.or(() -> announced(player.getUniqueId()))
				.orElse(null);
		if (server != null) give(player, server);
	}

	/**
	 * Learns the name from a player who joined and is announced by this node.
	 */
	public synchronized void joined(@NotNull SocialismusPlayer player) {
		if (!isServer()) return;

		learn(player.getUniqueId(), false);
		String server = directory.self().getServer();
		if (server != null) give(player, server);
	}

	/**
	 * Forgets a name guessed from a player who left.
	 */
	public synchronized void left(@NotNull UUID player) {
		if (!player.equals(guessedFrom)) return;

		guessedFrom = null;
		directory.update(directory.self().toBuilder().server(null).build());
	}

	/**
	 * Learns a name still unknown, and follows the proxy when it gave this server another one: when two reviews in a
	 * row find every player announced there, which a player who is switching servers does not last for. Called a few
	 * times per lease lifetime.
	 */
	public synchronized void review() {
		if (!isServer()) return;

		String current = directory.self().getServer();
		if (current == null) {
			hosted.get().forEach(player -> learn(player.getUniqueId(), false));
			return;
		}

		String other = otherThan(current);
		if (other != null && other.equals(contradiction)) {
			guessedFrom = null;
			contradiction = null;
			rename(other);
			return;
		}

		contradiction = other;
		giveAll(current);
	}

	private synchronized void learn(UUID player, boolean justAnnounced) {
		if (!isServer() || !players.hosts(player)) return;

		String server = announced(player).orElse(null);
		if (server == null) return;

		String current = directory.self().getServer();
		if (server.equals(current)) {
			if (justAnnounced) guessedFrom = null;
			return;
		}

		// A player announced elsewhere is about to leave this server, unless its name was only guessed from them.
		if (current != null && !player.equals(guessedFrom)) return;

		guessedFrom = current == null && justAnnounced ? null : player;
		rename(server);
	}

	private void rename(String server) {
		directory.update(directory.self().toBuilder().server(server).build());
		Logger.info("This node is the server %s of its proxy", server);
		giveAll(server);
	}

	private void giveAll(String server) {
		hosted.get().forEach(player -> give(player, server));
	}

	private static void give(SocialismusPlayer player, String server) {
		if (!server.equals(player.getServer())) player.setServer(server);
	}

	/**
	 * Returns the name the players are announced on when none is announced on the given one.
	 */
	private @Nullable String otherThan(String current) {
		List<String> announced = hosted.get().stream()
				.map(player -> announced(player.getUniqueId()))
				.flatMap(Optional::stream)
				.toList();

		return announced.isEmpty() || announced.contains(current) ? null : announced.getFirst();
	}

	/**
	 * Returns the server the proxy announces for a player, unless another server of the network holds that name: then
	 * it is that one's, never this server's.
	 */
	private Optional<String> announced(UUID player) {
		return players.serverByProxy(player).filter(server -> directory.nodes().stream()
				.filter(node -> node.getRole() == NodeRole.SERVER && !node.getId().equals(directory.self().getId()))
				.map(NetworkNode::getServer)
				.noneMatch(server::equals));
	}

	private boolean isServer() {
		return directory.self().getRole() == NodeRole.SERVER;
	}
}
