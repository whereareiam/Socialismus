package me.whereareiam.socialismus.common.store;

import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.StorePersistence;
import me.whereareiam.socialismus.store.StoreReplication;
import me.whereareiam.socialismus.store.StoreVersion;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class DefaultStoresTest {
	private static final UUID ALICE = UUID.fromString("00000000-0000-0000-0000-00000000a11c");
	private static final StoreKey<UUID, Mode> MODES = StoreKey.of("mentionator:modes", UUID.class, Mode.class).replicated().persistent();
	private static final StoreKey<String, Integer> COUNTS = StoreKey.of("mentionator:counts", String.class, Integer.class);

	private final SteppedClock clock = new SteppedClock();
	private final DefaultStores stores = new DefaultStores(new SerializationServiceAdapter(), clock);

	@BeforeEach
	void silenceTheLog() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void keepsValuesInMemoryWhileNothingIsOffered_ForgettingThemWhenTheyExpire() {
		Store<String, Integer> counts = stores.of(COUNTS);

		counts.put("alice", 1);
		counts.put("bob", 2, Duration.ofSeconds(10));
		clock.advance(Duration.ofSeconds(10));

		assertEquals(Optional.of(1), counts.get("alice"));
		assertEquals(Optional.empty(), counts.get("bob"));
		assertEquals(Map.of("alice", 1), counts.entries());
	}

	@Test
	void oneNameIsOneStore_AndAnotherKeyForItIsRefused() {
		assertEquals(stores.of(COUNTS), stores.of(COUNTS));
		assertThrows(IllegalArgumentException.class, () -> stores.of(COUNTS.replicated()));
		assertThrows(IllegalArgumentException.class, () -> StoreKey.of("Modes", String.class, String.class));
	}

	@Test
	void aReplicatedStoreExchangesItsValuesWithTheOthers_AndKeepsThemOnceTheReplicationIsWithdrawn() {
		DefaultStores others = new DefaultStores(new SerializationServiceAdapter(), clock);
		Store<UUID, Mode> modes = stores.of(MODES);
		Store<UUID, Mode> elsewhere = others.of(MODES);
		UUID bob = UUID.randomUUID();
		modes.put(ALICE, Mode.DIRECT);
		elsewhere.put(bob, Mode.DIRECT);
		List<String> heard = new ArrayList<>();
		modes.onChange((key, previous, current) -> heard.add(previous + "->" + current));
		SharedReplication replication = new SharedReplication();
		others.addReplication(replication);

		stores.addReplication(replication);

		assertEquals(Map.of(ALICE, Mode.DIRECT, bob, Mode.DIRECT), modes.entries());
		assertEquals(modes.entries(), elsewhere.entries());
		elsewhere.put(ALICE, Mode.NONE);
		elsewhere.remove(bob);
		assertEquals(Map.of(ALICE, Mode.NONE), modes.entries());

		stores.removeReplication(replication);
		elsewhere.put(ALICE, Mode.ALL);

		assertEquals(Optional.of(Mode.NONE), modes.get(ALICE));
		assertEquals(List.of("null->DIRECT", "DIRECT->NONE", "DIRECT->null"), heard);
	}

	@Test
	void aPersistentStoreTakesWhatIsNewerInTheDatabase_AndSavesWhatIsNewerHere() {
		Store<UUID, Mode> modes = stores.of(MODES);
		UUID bob = UUID.randomUUID();
		UUID carol = UUID.randomUUID();
		modes.put(ALICE, Mode.DIRECT);
		modes.put(carol, Mode.DIRECT);
		SavedPersistence persistence = new SavedPersistence();
		persistence.rows.put(ALICE.toString(), saved(ALICE, "\"NONE\"", 1));
		persistence.rows.put(bob.toString(), saved(bob, "\"NONE\"", 1));
		persistence.rows.put(carol.toString(), saved(carol, null, Long.MAX_VALUE / 2));

		stores.addPersistence(persistence);

		assertEquals(Map.of(ALICE, Mode.DIRECT, bob, Mode.NONE), modes.entries());
		assertEquals("\"DIRECT\"", persistence.rows.get(ALICE.toString()).value());

		modes.put(carol, Mode.ALL);
		modes.remove(bob);

		assertEquals("\"ALL\"", persistence.rows.get(carol.toString()).value());
		assertNull(persistence.rows.get(bob.toString()).value());
	}

	@Test
	void anExpiredValueStillWinsAgainstAnOlderOneThatNeverExpires() {
		Store<UUID, Mode> modes = stores.of(MODES);
		modes.put(ALICE, Mode.NONE, Duration.ofMinutes(1));
		clock.advance(Duration.ofMinutes(1));
		SavedPersistence persistence = new SavedPersistence();
		persistence.rows.put(ALICE.toString(), saved(ALICE, "\"DIRECT\"", 1));

		stores.addPersistence(persistence);

		assertEquals(Optional.empty(), modes.get(ALICE));
	}

	@Test
	void tidyingTellsListenersOfExpiredValuesOnce_AndForgetsARemovalOnlyAfterItsTime() {
		Store<UUID, Mode> modes = stores.of(MODES);
		List<String> heard = new ArrayList<>();
		modes.put(ALICE, Mode.NONE, Duration.ofMinutes(1));
		modes.onChange((key, previous, current) -> heard.add(previous + "->" + current));

		clock.advance(Duration.ofMinutes(1));
		stores.tidy();
		stores.tidy();
		assertEquals(List.of("NONE->null"), heard);

		clock.advance(StoreKey.REMOVAL_MEMORY.minus(Duration.ofMinutes(2)));
		assertEquals(1, savedNow().size());
		clock.advance(Duration.ofMinutes(1));
		assertEquals(0, savedNow().size());
	}

	@Test
	void aChangeMadeAfterSeeingAnotherWins_EvenWhenTheOtherServersClockIsAhead() {
		DefaultStores ahead = new DefaultStores(new SerializationServiceAdapter(), Clock.offset(clock, Duration.ofHours(1)));
		SharedReplication replication = new SharedReplication();
		stores.addReplication(replication);
		ahead.addReplication(replication);
		Store<UUID, Mode> modes = stores.of(MODES);
		Store<UUID, Mode> elsewhere = ahead.of(MODES);

		elsewhere.put(ALICE, Mode.DIRECT);
		modes.remove(ALICE);

		assertEquals(Optional.empty(), elsewhere.get(ALICE));
	}

	@Test
	void aStoreThatIsNotPersistentIgnoresPersistence() {
		Store<String, Integer> counts = stores.of(COUNTS);
		SavedPersistence persistence = new SavedPersistence();
		stores.addPersistence(persistence);

		counts.put("alice", 1);

		assertEquals(Map.of(), persistence.rows);
	}

	private enum Mode {
		ALL,
		DIRECT,
		NONE
	}

	private Map<String, StoreChange> savedNow() {
		SavedPersistence persistence = new SavedPersistence();
		stores.addPersistence(persistence);
		stores.removePersistence(persistence);

		return persistence.rows;
	}

	private static StoreChange saved(UUID key, String json, long time) {
		return new StoreChange(key.toString(), json, new StoreVersion(time, "database"), null, null);
	}

	// Servers whose changes reach each other at once, and one that starts gets every change made before.
	private static final class SharedReplication implements StoreReplication {
		private final List<Consumer<StoreChange>> receivers = new ArrayList<>();
		private final List<StoreChange> sent = new ArrayList<>();

		@Override
		public @NotNull Shared share(@NotNull String store, @NotNull Consumer<StoreChange> receiver) {
			List.copyOf(sent).forEach(receiver);
			receivers.add(receiver);

			return change -> {
				sent.add(change);
				receivers.stream().filter(other -> other != receiver).forEach(other -> other.accept(change));
			};
		}
	}

	// The rows of one store, saved at once.
	private static final class SavedPersistence implements StorePersistence {
		private final Map<String, StoreChange> rows = new ConcurrentHashMap<>();

		@Override
		public @NotNull CompletableFuture<List<StoreChange>> load(@NotNull String store) {
			return CompletableFuture.completedFuture(List.copyOf(rows.values()));
		}

		@Override
		public @NotNull CompletableFuture<Void> save(@NotNull String store, @NotNull StoreChange change) {
			rows.merge(change.key(), change, (before, after) -> after.isNewerThan(before) ? after : before);
			return CompletableFuture.completedFuture(null);
		}
	}

	private static final class SteppedClock extends Clock {
		private Instant now = Instant.parse("2026-11-13T12:00:00Z");

		void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}
}
