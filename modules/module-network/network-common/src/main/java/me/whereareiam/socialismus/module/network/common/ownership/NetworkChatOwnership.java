package me.whereareiam.socialismus.module.network.common.ownership;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.network.api.lease.Lease;
import me.whereareiam.socialismus.module.network.api.lease.Leases;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.service.chat.ChatOwnership;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Decides which node handles each player's chat, so it is handled exactly once on the network: the node that holds the
 * player's lease. A server claims the players it hosts with a higher priority than a proxy, since it can take a
 * message back while a proxy cannot; a proxy claims the players on servers that do not handle chat themselves, because
 * they do not run Socialismus or leave chat to the proxy, and leaves those on servers that do. The lease follows a
 * player who switches servers: the one they join takes it over, even before they left the old one. A lease another
 * node gives up, or lets expire as it stops, is claimed right away by a node that still hosts the player.
 */
public final class NetworkChatOwnership implements ChatOwnership {
	/**
	 * The name of the leases on the network.
	 */
	public static final String LEASES = "socialismus:chat-owners";

	static final int SERVER_PRIORITY = 10;
	static final int PROXY_PRIORITY = 1;

	private final Leases leases;
	private final Supplier<NetworkNode> self;
	private final Supplier<Collection<NetworkNode>> nodes;

	/**
	 * Creates the ownership of the players a node hosts.
	 *
	 * @param leases the leases of the network's players
	 * @param self   this node as it announces itself
	 * @param nodes  the nodes of the network
	 * @param hosted finds a player this node hosts
	 */
	public NetworkChatOwnership(
			@NotNull Leases leases,
			@NotNull Supplier<NetworkNode> self,
			@NotNull Supplier<Collection<NetworkNode>> nodes,
			@NotNull Function<UUID, Optional<SocialismusPlayer>> hosted
	) {
		this.leases = leases;
		this.self = self;
		this.nodes = nodes;
		leases.onChange((key, previous, current) -> {
			// What this node gives up itself, such as when it stops, stays given up.
			if (current != null || previous == null || previous.getHolder().equals(self.get().getId())) return;

			hosted.apply(UUID.fromString(key)).ifPresent(this::review);
		});
	}

	@Override
	public boolean handles(@NotNull SocialismusPlayer player) {
		Optional<Lease> holder = leases.holder(key(player));

		// Nobody claims the player for a moment, such as right after they joined or switched servers. Handling them beats
		// dropping their chat, except on a proxy whose server handles them.
		return holder.map(lease -> lease.getHolder().equals(self.get().getId())).orElseGet(() -> !leavesToServer(player));
	}

	/**
	 * Takes a player over who joined this node, or whose server changed: on a client before Minecraft 1.20.2 their old
	 * server still holds them then.
	 */
	public void join(@NotNull SocialismusPlayer player) {
		if (leavesToOthers(player)) {
			release(player);
			return;
		}

		leases.takeOver(key(player), priority());
	}

	/**
	 * Claims or gives up the players this node hosts, as their servers and the network's nodes are now. Called a few
	 * times per lease lifetime.
	 */
	public void review(@NotNull Collection<SocialismusPlayer> hosted) {
		hosted.forEach(this::review);
	}

	/**
	 * Claims or gives up one player this node hosts.
	 */
	public void review(@NotNull SocialismusPlayer player) {
		if (leavesToOthers(player)) {
			release(player);
			return;
		}

		if (!leases.holds(key(player))) leases.claim(key(player), priority());
	}

	/**
	 * Gives up a player who left this node.
	 */
	public void release(@NotNull SocialismusPlayer player) {
		leases.release(key(player));
	}

	private boolean leavesToOthers(SocialismusPlayer player) {
		return !self.get().isHandlesChat() || leavesToServer(player);
	}

	/**
	 * Returns whether this node is a proxy and the player's server handles chat itself.
	 */
	private boolean leavesToServer(SocialismusPlayer player) {
		return self.get().getRole() == NodeRole.PROXY && serverHandlesChat(player.getServer());
	}

	private boolean serverHandlesChat(String server) {
		if (server == null) return false;

		return nodes.get().stream()
				.filter(node -> node.getRole() == NodeRole.SERVER && node.isHandlesChat())
				.map(NetworkNode::getServer)
				.anyMatch(name -> Objects.equals(name, server));
	}

	private int priority() {
		return self.get().getRole() == NodeRole.SERVER ? SERVER_PRIORITY : PROXY_PRIORITY;
	}

	private static String key(SocialismusPlayer player) {
		return player.getUniqueId().toString();
	}
}
