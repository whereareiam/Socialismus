package me.whereareiam.socialismus.module.essentials.common.playtime;

import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeCondition.Scope;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeCondition.Settings;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeStores.ServerKind;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.store.Stores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Playtime as the servers of one network add it up; they share the stores, as SocialismusNetwork has them.
 */
class NetworkPlaytimeTest {
	private final UUID id = UUID.randomUUID();
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private final Stores stores = new DefaultStores(new SerializationServiceAdapter());
	private Instant now = Instant.parse("2026-01-01T00:00:00Z");
	private final Clock clock = new Clock() {
		public ZoneOffset getZone() {
			return ZoneOffset.UTC;
		}

		public Clock withZone(java.time.ZoneId zone) {
			return this;
		}

		public Instant instant() {
			return now;
		}
	};

	@BeforeEach
	void setUp() {
		when(alice.getUniqueId()).thenReturn(id);
	}

	@Test
	void countsOnFromTheServersStatistic() {
		NetworkPlaytime lobby = game("lobby", Duration.ofMinutes(10));

		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(5));

		assertEquals(Duration.ofMinutes(15), lobby.here(id));
	}

	@Test
	void addsUpTheGameServers_OnceThePlayerLeftOrTheShareWasSaved() {
		NetworkPlaytime lobby = game("lobby", Duration.ofMinutes(10));
		NetworkPlaytime survival = game("survival", Duration.ofMinutes(20));

		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(1));
		lobby.onLeft(new SocialismusPlayerRemovedEvent(alice));
		survival.onJoined(new SocialismusPlayerAddedEvent(alice));

		assertEquals(Duration.ofMinutes(31), survival.everywhere(id));
		assertEquals(Duration.ofMinutes(20), survival.here(id));

		now = now.plus(Duration.ofMinutes(2));
		assertEquals(Duration.ofMinutes(11), lobby.everywhere(id));
		survival.save();
		assertEquals(Duration.ofMinutes(33), lobby.everywhere(id));
	}

	@Test
	void neverCountsAnHourOnTheProxyAndOnTheServerBehindItTwice() {
		NetworkPlaytime lobby = game("lobby", Duration.ZERO);
		NetworkPlaytime proxy = new NetworkPlaytime(stores, players, new CountedPlaytime(stores, "proxy"), "proxy", ServerKind.PROXY, clock);

		proxy.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(10));
		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(30));
		lobby.save();

		assertEquals(Duration.ofMinutes(40), proxy.everywhere(id));
	}

	@Test
	void aProxyCountsOnFromWhatItCountedBefore() {
		NetworkPlaytime proxy = new NetworkPlaytime(stores, players, new CountedPlaytime(stores, "proxy"), "proxy", ServerKind.PROXY, clock);

		proxy.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(10));
		proxy.onLeft(new SocialismusPlayerRemovedEvent(alice));
		now = now.plus(Duration.ofHours(1));
		proxy.onJoined(new SocialismusPlayerAddedEvent(alice));
		now = now.plus(Duration.ofMinutes(5));

		assertEquals(Duration.ofMinutes(15), proxy.everywhere(id));
	}

	@Test
	void tellsTheOthersOnLeaving_AlsoWhenTheServerDidNotKnowThePlayerWhileTheyJoined() {
		Map<UUID, Duration> statistic = new HashMap<>();
		NetworkPlaytime lobby = new NetworkPlaytime(stores, players, player -> Optional.ofNullable(statistic.get(player)), "lobby", ServerKind.GAME, clock);
		NetworkPlaytime survival = game("survival", Duration.ZERO);

		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		statistic.put(id, Duration.ofMinutes(20));
		lobby.onLeft(new SocialismusPlayerRemovedEvent(alice));

		assertEquals(Duration.ofMinutes(20), survival.everywhere(id));
	}

	@Test
	void readsTheStatisticLater_WhenTheServerDidNotKnowThePlayerWhileTheyJoined() {
		Map<UUID, Duration> statistic = new HashMap<>();
		NetworkPlaytime lobby = new NetworkPlaytime(stores, players, player -> Optional.ofNullable(statistic.get(player)), "lobby", ServerKind.GAME, clock);

		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		statistic.put(id, Duration.ofHours(2));
		when(players.hasPlayerData(id)).thenReturn(true);

		assertEquals(Duration.ofHours(2), lobby.here(id));
	}

	@Test
	void theConditionTellsHowLongIsLeft_HereOrEverywhere() {
		NetworkPlaytime lobby = game("lobby", Duration.ofMinutes(18));
		NetworkPlaytime survival = game("survival", Duration.ofMinutes(20));
		survival.onJoined(new SocialismusPlayerAddedEvent(alice));
		survival.save();
		lobby.onJoined(new SocialismusPlayerAddedEvent(alice));
		PlaytimeCondition condition = new PlaytimeCondition(lobby);

		Outcome here = condition.holds(alice, new Settings(Duration.ofMinutes(30), Scope.SERVER));

		assertEquals(Map.of("remaining", "12m", "required", "30m"), here.reason().orElseThrow().values());
		assertTrue(condition.holds(alice, new Settings(Duration.ofMinutes(30), null)).passed());
	}

	private NetworkPlaytime game(String name, Duration played) {
		return new NetworkPlaytime(stores, players, player -> Optional.of(played), name, ServerKind.GAME, clock);
	}
}
