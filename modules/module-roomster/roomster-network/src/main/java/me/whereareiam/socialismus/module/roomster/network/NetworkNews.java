package me.whereareiam.socialismus.module.roomster.network;

import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedChannel;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RemoteNews;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import org.jetbrains.annotations.NotNull;

/**
 * Takes news of the rooms to the other nodes on {@code roomster:news}; each tells the players it hosts.
 */
public final class NetworkNews implements RemoteNews {
	static final String CHANNEL = "roomster:news";

	private final ReplicatedChannel<RoomNews> channel;
	private final Newsroom newsroom;
	private volatile boolean closed;

	public NetworkNews(@NotNull NetworkService network, @NotNull Newsroom newsroom) {
		this.channel = network.replication().channel(CHANNEL, RoomNews.class);
		this.newsroom = newsroom;

		channel.subscribe((news, origin) -> {
			if (!closed) newsroom.deliver(news);
		});
	}

	@Override
	public void send(@NotNull RoomNews news) {
		channel.publish(news);
	}

	/**
	 * Stops taking news, once Roomster leaves the network.
	 */
	public void close() {
		closed = true;
	}
}
