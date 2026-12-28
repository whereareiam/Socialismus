package me.whereareiam.socialismus.module.database.common.store;

import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.module.database.common.DefaultDatabaseService;
import me.whereareiam.socialismus.module.database.common.config.SqliteSettings;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.transport.ReplicationStore;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.common.store.NetworkStoreReplication;
import me.whereareiam.socialismus.module.network.testing.InMemoryHub;
import me.whereareiam.socialismus.module.network.testing.InMemoryStore;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

/**
 * Replicated and persistent stores on nodes that keep a database each.
 */
class ReplicatedPersistentStoresTest {
	private static final StoreKey<String, String> MODES = StoreKey.of("test:modes", String.class, String.class).replicated().persistent();

	private final InMemoryHub hub = new InMemoryHub();

	@TempDir
	Path databases;

	@BeforeEach
	void silenceTheLog() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void aValueRemovedWhileItsNodeWasOfflineStaysRemoved() throws Exception {
		removedWhileOffline(null);
	}

	@Test
	void aValueRemovedWhileItsNodeWasOfflineStaysRemoved_WhereTheTransportStores() throws Exception {
		removedWhileOffline(new InMemoryStore(Clock.systemUTC()));
	}

	@Test
	void aRunningNodeSavesAndDeletesWhatAnotherNodeChanges() throws Exception {
		try (Node lobby = new Node("lobby", null); Node survival = new Node("survival", null)) {
			lobby.modes.put("alice", "DIRECT");
			assertEquals(Set.of("alice"), lobby.saved());
			assertEquals(Set.of("alice"), survival.saved());

			survival.modes.remove("alice");
			assertEquals(Set.of(), survival.saved());
			assertEquals(Set.of(), lobby.saved());
		}
	}

	@Test
	void aRemovalOutlivesARestartOfEveryNode() throws Exception {
		try (Node lobby = new Node("lobby", null)) {
			lobby.modes.put("alice", "DIRECT");
		}
		try (Node lobby = new Node("lobby", null); Node survival = new Node("survival", null)) {
			lobby.transport.disconnect();
			survival.modes.remove("alice");
		}

		try (Node survival = new Node("survival", null); Node lobby = new Node("lobby", null)) {
			assertEquals(Map.of(), lobby.modes.entries());
			assertEquals(Map.of(), survival.modes.entries());
			assertEquals(Set.of(), lobby.saved());
		}
	}

	private void removedWhileOffline(ReplicationStore store) throws Exception {
		try (Node survival = new Node("survival", store)) {
			try (Node lobby = new Node("lobby", store)) {
				lobby.modes.put("alice", "DIRECT");
				assertEquals(Set.of("alice"), lobby.saved());
			}
			assertEquals(Optional.of("DIRECT"), survival.modes.get("alice"));

			survival.modes.remove("alice");

			try (Node lobby = new Node("lobby", store)) {
				assertEquals(Map.of(), survival.modes.entries());
				assertEquals(Map.of(), lobby.modes.entries());
				assertEquals(Set.of(), lobby.saved());
			}
		}
	}

	/**
	 * A server with SocialismusNetwork and SocialismusDatabase, whose SQLite file outlives it.
	 */
	private final class Node implements AutoCloseable {
		private final Store<String, String> modes;
		private final InMemoryHub.HubTransport transport;
		private final DefaultDatabaseService database;
		private final DatabaseStorePersistence persistence;

		private Node(String name, ReplicationStore store) throws Exception {
			SerializationServiceAdapter serialization = new SerializationServiceAdapter();
			DefaultStores stores = new DefaultStores(serialization);
			modes = stores.of(MODES);

			DefaultReplicationSystem replication = new DefaultReplicationSystem(NodeId.of(name), Clock.systemUTC(), serialization, Runnable::run);
			stores.addReplication(new NetworkStoreReplication(replication));
			transport = hub.transport(name);
			replication.attach(transport, store);

			database = DefaultDatabaseService.open(new SqliteSettings(), Files.createDirectories(databases.resolve(name)));
			persistence = database.storePersistence();
			stores.addPersistence(persistence);
			saved();
		}

		// The keys whose row holds a value. Runs after everything the store asked of the database before.
		private Set<String> saved() {
			return persistence.load(MODES.getName()).join().stream()
					.filter(change -> change.value() != null)
					.map(StoreChange::key)
					.collect(Collectors.toSet());
		}

		@Override
		public void close() throws Exception {
			transport.disconnect();
			persistence.close();
			database.close();
		}
	}
}
