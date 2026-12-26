package me.whereareiam.socialismus.module.network.common.ownership;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.TestNetwork;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static me.whereareiam.socialismus.module.network.common.TestPlayers.player;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkChatOwnershipTest {
	private final TestNetwork network = new TestNetwork();

	@Test
	void aPlayerNobodyClaimedIsHandled() {
		assertTrue(ownership(network.node("lobby").service()).handles(player("Alice", null)));
	}

	@Test
	void theServerHandlesItsPlayerInsteadOfTheProxy() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		DefaultNetworkService lobbyService = network.node("lobby").service();
		NetworkChatOwnership proxy = ownership(proxyService);
		NetworkChatOwnership lobby = ownership(lobbyService);
		SocialismusPlayer atProxy = player("Alice", "lobby");
		SocialismusPlayer atLobby = player("Alice", null);

		proxy.review(atProxy);
		lobby.review(atLobby);

		assertTrue(lobby.handles(atLobby));
		assertFalse(proxy.handles(atProxy));
	}

	@Test
	void theProxyLeavesThePlayersOfAServerThatRunsSocialismus() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		DefaultNetworkService lobbyService = network.node("lobby").service();
		lobbyService.directory().update(lobbyService.self().toBuilder().server("lobby").build());
		NetworkChatOwnership proxy = ownership(proxyService);
		SocialismusPlayer alice = player("Alice", "lobby");

		proxy.review(alice);

		assertTrue(proxyService.leases(NetworkChatOwnership.LEASES).holder(alice.getUniqueId().toString()).isEmpty());
	}

	@Test
	void aServerThatLeavesChatToTheProxyClaimsNothingAndTheProxyHandlesItsPlayers() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		DefaultNetworkService lobbyService = network.node("lobby").service();
		lobbyService.directory().update(lobbyService.self().toBuilder().server("lobby").handlesChat(false).build());
		NetworkChatOwnership proxy = ownership(proxyService);
		NetworkChatOwnership lobby = ownership(lobbyService);
		SocialismusPlayer atProxy = player("Alice", "lobby");
		SocialismusPlayer atLobby = player("Alice", null);

		lobby.review(atLobby);
		proxy.review(atProxy);

		assertTrue(proxy.handles(atProxy));
		assertFalse(lobby.handles(atLobby));
	}

	@Test
	void theProxyHandlesThePlayersOfAServerWithoutSocialismus() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		NetworkChatOwnership proxy = ownership(proxyService);
		SocialismusPlayer bob = player("Bob", "minigames");

		proxy.review(bob);

		assertTrue(proxy.handles(bob));
	}

	/**
	 * Before Minecraft 1.20.2 a player who switches servers joins the new one before they leave the old one, so the new
	 * one takes them over from the old one.
	 */
	@Test
	void onlyTheNewServerHandlesAPlayerWhoJoinsItBeforeLeavingTheOldOne() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		DefaultNetworkService lobbyService = network.node("lobby").service();
		DefaultNetworkService survivalService = network.node("survival").service();
		lobbyService.directory().update(lobbyService.self().toBuilder().server("lobby").build());
		survivalService.directory().update(survivalService.self().toBuilder().server("survival").build());
		NetworkChatOwnership proxy = ownership(proxyService);
		NetworkChatOwnership lobby = ownership(lobbyService);
		NetworkChatOwnership survival = ownership(survivalService);
		SocialismusPlayer bob = player("Bob", "survival");
		lobby.join(bob);

		survival.join(bob);
		proxy.join(bob);
		lobby.release(bob);

		assertTrue(survival.handles(bob));
		assertFalse(proxy.handles(bob));
	}

	/**
	 * A server learns its name from the first player the proxy announces on it, so the proxy cannot tell by the name yet
	 * that this server handles their chat.
	 */
	@Test
	void onlyTheNewServerHandlesAPlayerWhoJoinsItBeforeItKnowsItsName() {
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		DefaultNetworkService lobbyService = network.node("lobby").service();
		DefaultNetworkService survivalService = network.node("survival").service();
		lobbyService.directory().update(lobbyService.self().toBuilder().server("lobby").build());
		NetworkChatOwnership proxy = ownership(proxyService);
		NetworkChatOwnership lobby = ownership(lobbyService);
		NetworkChatOwnership survival = ownership(survivalService);
		SocialismusPlayer atProxy = player("Bob", "survival");
		SocialismusPlayer atSurvival = player("Bob", null);
		lobby.join(player("Bob", "lobby"));

		survival.join(atSurvival);
		proxy.join(atProxy);
		assertFalse(proxy.handles(atProxy));
		lobby.release(atSurvival);

		assertTrue(survival.handles(atSurvival));
		assertFalse(proxy.handles(atProxy));
	}

	@Test
	void anotherNodeClaimsAPlayerItHostsAsSoonAsTheirHolderGivesThemUp() {
		SocialismusPlayer bob = player("Bob", "survival");
		DefaultNetworkService lobbyService = network.node("lobby").service();
		DefaultNetworkService survivalService = network.node("survival").service();
		NetworkChatOwnership lobby = ownership(lobbyService);
		ownership(survivalService, bob);
		lobby.join(bob);

		lobby.release(bob);

		assertTrue(survivalService.leases(NetworkChatOwnership.LEASES).holds(bob.getUniqueId().toString()));
	}

	@Test
	void aNodeThatStopsDoesNotClaimItsPlayersAgain() {
		SocialismusPlayer bob = player("Bob", null);
		DefaultNetworkService lobbyService = network.node("lobby").service();
		ownership(lobbyService, bob).join(bob);

		lobbyService.leave();

		assertTrue(lobbyService.leases(NetworkChatOwnership.LEASES).holder(bob.getUniqueId().toString()).isEmpty());
	}

	@Test
	void theProxyHandlesAPlayerWhoSwitchedToAServerWithoutSocialismus() {
		SocialismusPlayer atProxy = player("Bob", "minigames");
		SocialismusPlayer atLobby = player("Bob", "lobby");
		DefaultNetworkService proxyService = network.node("proxy", NodeRole.PROXY, null).service();
		NetworkChatOwnership proxy = ownership(proxyService, atProxy);
		NetworkChatOwnership lobby = ownership(network.node("lobby").service());
		lobby.join(atLobby);

		proxy.join(atProxy);
		lobby.release(atLobby);

		assertTrue(proxy.handles(atProxy));
		assertTrue(proxyService.leases(NetworkChatOwnership.LEASES).holds(atProxy.getUniqueId().toString()));
	}

	@Test
	void theProxyTakesOverThePlayersOfAServerThatCrashed() {
		TestNetwork.Node proxyNode = network.node("proxy", NodeRole.PROXY, null);
		TestNetwork.Node lobbyNode = network.node("lobby");
		NetworkChatOwnership proxy = ownership(proxyNode.service());
		NetworkChatOwnership lobby = ownership(lobbyNode.service());
		SocialismusPlayer atProxy = player("Alice", "lobby");
		lobby.review(player("Alice", null));
		proxy.review(atProxy);
		assertFalse(proxy.handles(atProxy));

		lobbyNode.transport().disconnect();
		network.clock.advance(TestNetwork.LIFETIME.plusSeconds(1));
		proxyNode.service().maintain();
		proxy.review(atProxy);

		assertTrue(proxy.handles(atProxy));
	}

	private static NetworkChatOwnership ownership(DefaultNetworkService service, SocialismusPlayer... hosted) {
		return new NetworkChatOwnership(service.leases(NetworkChatOwnership.LEASES), service::self, service::nodes,
				uniqueId -> Arrays.stream(hosted).filter(player -> player.getUniqueId().equals(uniqueId)).findFirst());
	}
}
