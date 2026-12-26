package me.whereareiam.socialismus.module.warden.network;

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
import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotice;
import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotices;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Notices on other nodes of an in-memory network.
 */
class NetworkNoticesTest {
	private final InMemoryHub hub = new InMemoryHub();
	private final MutableClock clock = new MutableClock();
	private final StaffNotice notice = StaffNotice.builder()
			.player("Alice")
			.rules(List.of("links", "caps"))
			.place("dialogue:private")
			.wordedBy("links")
			.step(3)
			.build();

	@BeforeAll
	static void initLogger() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void theStaffOfOtherNodesIsShownTheNotice_AndTheOwnNodeNotTwice() {
		Side lobby = side("lobby");
		Side survival = side("survival");

		lobby.network.publish(notice);

		ArgumentCaptor<StaffNotice> shown = ArgumentCaptor.forClass(StaffNotice.class);
		verify(survival.notices).show(shown.capture());
		assertEquals("Alice", shown.getValue().getPlayer());
		assertEquals(List.of("links", "caps"), shown.getValue().getRules());
		assertEquals("links", shown.getValue().getWordedBy());
		assertEquals(3, shown.getValue().getStep());
		assertNull(shown.getValue().getMessage());
		verify(lobby.notices, never()).show(any());
	}

	@Test
	void aNodeThatLeftShowsNothing() {
		Side lobby = side("lobby");
		Side survival = side("survival");
		survival.network.close();

		lobby.network.publish(notice);

		verify(survival.notices, never()).show(any());
	}

	private Side side(String name) {
		NodeId id = NodeId.of(name);
		DefaultReplicationSystem replication = new DefaultReplicationSystem(id, clock, new JsonSerialization(), Runnable::run);
		DefaultNetworkService network = new DefaultNetworkService(replication,
				NetworkNode.builder().id(id).role(NodeRole.SERVER).version("dev").build(), Duration.ofSeconds(15));
		network.attach(hub.transport(name), null);
		StaffNotices notices = mock(StaffNotices.class);

		return new Side(new NetworkNotices(network, notices), notices);
	}

	private record Side(NetworkNotices network, StaffNotices notices) {
	}
}
