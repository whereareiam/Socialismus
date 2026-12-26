package me.whereareiam.socialismus.module.roomster.network;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.testing.InMemoryHub;
import me.whereareiam.socialismus.module.network.testing.JsonSerialization;
import me.whereareiam.socialismus.module.network.testing.MutableClock;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * News of rooms between two nodes of an in-memory network.
 */
class NetworkNewsTest {
	private static final RoomNews NEWS = new RoomNews(
			RoomNews.Kind.KICKED,
			"raid",
			"Alice",
			UUID.randomUUID(),
			"Bob",
			"",
			Set.of(UUID.randomUUID(), UUID.randomUUID())
	);

	private final InMemoryHub hub = new InMemoryHub();
	private final Newsroom lobby = mock(Newsroom.class);
	private final Newsroom survival = mock(Newsroom.class);

	@BeforeAll
	static void initLogger() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void theOtherServersTellTheirPlayers() {
		NetworkNews sending = news("lobby", lobby);
		news("survival", survival);

		sending.send(NEWS);

		verify(survival).deliver(NEWS);
		verify(lobby, never()).deliver(any());
	}

	@Test
	void aServerThatLeftTellsNobody() {
		NetworkNews sending = news("lobby", lobby);
		news("survival", survival).close();

		sending.send(NEWS);

		verify(survival, never()).deliver(any());
	}

	private NetworkNews news(String name, Newsroom newsroom) {
		NodeId id = NodeId.of(name);
		DefaultReplicationSystem replication = new DefaultReplicationSystem(id, new MutableClock(), new JsonSerialization(), Runnable::run);
		DefaultNetworkService network = new DefaultNetworkService(
				replication,
				NetworkNode.builder().id(id).role(NodeRole.SERVER).version("dev").build(),
				Duration.ofSeconds(15)
		);
		network.attach(hub.transport(name), null);

		return new NetworkNews(network, newsroom);
	}
}
