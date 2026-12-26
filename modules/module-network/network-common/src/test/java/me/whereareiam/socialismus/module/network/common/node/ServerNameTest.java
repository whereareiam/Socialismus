package me.whereareiam.socialismus.module.network.common.node;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.TestNetwork;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static me.whereareiam.socialismus.module.network.common.TestPlayers.player;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

class ServerNameTest {
	private final TestNetwork network = new TestNetwork();
	private final DefaultNetworkService proxy = network.node("proxy", NodeRole.PROXY, null).service();
	private final Server lobby = new Server("lobby");
	private final Server survival = new Server("survival");

	@Test
	void aServerLearnsItsNameFromAPlayerTheProxyAnnouncesAfterTheyJoined() {
		SocialismusPlayer alice = lobby.joins("Alice");

		announce("Alice", "lobby");

		assertEquals("lobby", lobby.name());
		verify(alice, atLeastOnce()).setServer("lobby");
	}

	@Test
	void aServerLearnsItsNameFromAPlayerTheProxyAnnouncedBeforeTheyJoined() {
		announce("Alice", "lobby");

		SocialismusPlayer alice = lobby.joins("Alice");

		assertEquals("lobby", lobby.name());
		verify(alice, atLeastOnce()).setServer("lobby");
	}

	@Test
	void aServerKeepsItsNameWhenAPlayerIsAnnouncedOnTheNextOneBeforeTheyLeft() {
		lobby.joins("Bob");
		announce("Bob", "lobby");

		announce("Bob", "survival");
		survival.joins("Bob");
		lobby.leaves("Bob");

		assertEquals("lobby", lobby.name());
		assertEquals("survival", survival.name());
	}

	@Test
	void theNextAnnouncementCorrectsANameGuessedFromWhereAPlayerCameFrom() {
		announce("Bob", "minigames");
		survival.joins("Bob");

		announce("Bob", "survival");

		assertEquals("survival", survival.name());
	}

	@Test
	void aNameGuessedFromAPlayerWhoLeavesIsForgotten() {
		announce("Bob", "lobby");
		lobby.joins("Bob");
		announce("Bob", "survival");

		lobby.leaves("Bob");

		assertNull(lobby.name());
	}

	@Test
	void aNameAnnouncedAgainStaysWhenThePlayerLeaves() {
		announce("Bob", "lobby");
		lobby.joins("Bob");
		announce("Bob", "lobby");

		lobby.leaves("Bob");

		assertEquals("lobby", lobby.name());
	}

	@Test
	void aServerFollowsTheProxyThatRenamedItAtTheSecondReview() {
		lobby.joins("Alice");
		announce("Alice", "lobby");
		announce("Alice", "hub");

		lobby.serverName.review();
		assertEquals("lobby", lobby.name());
		lobby.serverName.review();

		assertEquals("hub", lobby.name());
	}

	private void announce(String player, String server) {
		proxy.players().host(player(player, server));
	}

	/**
	 * A server of the network that learns its name, and the players on it.
	 */
	private final class Server {
		private final Map<UUID, SocialismusPlayer> hosted = new LinkedHashMap<>();
		private final DefaultNetworkService service;
		private final ServerName serverName;

		private Server(String id) {
			service = network.node(id).service();
			serverName = new ServerName(service.directory(), service.players(), hosted::values);
		}

		private SocialismusPlayer joins(String name) {
			SocialismusPlayer player = player(name, null);
			hosted.put(player.getUniqueId(), player);
			service.players().host(player);
			serverName.joined(player);

			return player;
		}

		private void leaves(String name) {
			UUID uniqueId = player(name, null).getUniqueId();
			hosted.remove(uniqueId);
			service.players().unhost(uniqueId);
			serverName.left(uniqueId);
		}

		private String name() {
			return service.self().getServer();
		}
	}
}
