package me.whereareiam.socialismus.module.network.common.store;

import me.whereareiam.socialismus.module.network.common.TestNetwork;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreReplication;
import me.whereareiam.socialismus.store.StoreVersion;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NetworkStoreReplicationTest {
	private static final String STORE = "mentionator:modes";

	private final TestNetwork network = new TestNetwork();
	private final List<StoreChange> heard = new ArrayList<>();

	@Test
	void aChangeReachesTheOtherNodesAsItWasMade_ARemovalToo() {
		StoreReplication.Shared lobby = share(network.node("lobby"), change -> {
		});
		share(network.node("survival"), heard::add);
		StoreChange put = new StoreChange("alice", "\"DIRECT\"", new StoreVersion(1, "one"), null, null);
		StoreChange removal = new StoreChange("alice", null, new StoreVersion(2, "one"), null, network.clock.instant().plusSeconds(60));

		lobby.send(put);
		lobby.send(removal);

		assertEquals(List.of(put, removal), heard);
	}

	@Test
	void anOlderChangeBroughtLaterLosesAgainstARemoval_WhichANodeThatStartsHearsOf() {
		StoreReplication.Shared lobby = share(network.node("lobby"), change -> {
		});
		StoreChange removal = new StoreChange("alice", null, new StoreVersion(2, "one"), null, network.clock.instant().plus(Duration.ofDays(30)));
		lobby.send(removal);
		network.clock.advance(Duration.ofDays(29));

		StoreReplication.Shared survival = share(network.node("survival"), heard::add);
		survival.send(new StoreChange("alice", "\"DIRECT\"", new StoreVersion(1, "two"), null, null));

		assertEquals(List.of(removal), heard);
	}

	@Test
	void aStoreKeepsItsOwnCache_SoAModulesCacheOfTheSameNameStaysApart() {
		TestNetwork.Node lobby = network.node("lobby");
		share(lobby, heard::add).send(new StoreChange("alice", "\"NONE\"", new StoreVersion(1, "one"), null, null));

		assertEquals(Optional.empty(), lobby.service().replication().cache(STORE, String.class).get("alice"));
	}

	private static StoreReplication.Shared share(TestNetwork.Node node, Consumer<StoreChange> receiver) {
		return new NetworkStoreReplication(node.replication()).share(STORE, receiver);
	}
}
