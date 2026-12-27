package me.whereareiam.socialismus.module.network.api.player;

import lombok.Getter;
import me.whereareiam.socialismus.model.player.AbsentPlayer;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A player on another node of the network, as this node knows them: who they are, which node hosts them and which
 * server they are on. What reaches them goes through the node that hosts them.
 */
public final class NetworkPlayer extends AbsentPlayer {
	/**
	 * The node that hosts the player.
	 */
	@Getter
	private final @NotNull NodeId node;
	private String server;

	public NetworkPlayer(@NotNull UUID uniqueId, @NotNull String username, @NotNull NodeId node, @Nullable String server) {
		super(uniqueId, username);
		this.node = node;
		this.server = server;
	}

	@Override
	public @Nullable String getServer() {
		return server;
	}

	@Override
	public void setServer(@Nullable String server) {
		this.server = server;
	}
}
