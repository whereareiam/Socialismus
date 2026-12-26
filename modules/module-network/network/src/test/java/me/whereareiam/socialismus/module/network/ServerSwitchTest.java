package me.whereareiam.socialismus.module.network;

import me.whereareiam.configura.Config;
import me.whereareiam.configura.type.Format;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.event.resource.ResourceRegisteredEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.network.api.NetworkResources;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedCache;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.ownership.NetworkChatOwnership;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.testing.InMemoryHub;
import me.whereareiam.socialismus.module.network.testing.JsonSerialization;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.chat.ChatOwnership;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.strata.adapter.configura.StrataFeature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * What a proxy and two servers decide while a player switches between the servers, each running the module as a server
 * does, on a thread of its own.
 */
class ServerSwitchTest {
	@TempDir
	Path files;
	private final InMemoryHub hub = new InMemoryHub();
	private final Map<UUID, SocialismusPlayer> atProxy = new ConcurrentHashMap<>();
	private DefaultNetworkService proxy;
	private NetworkChatOwnership proxyOwnership;
	private Server lobby;
	private Server survival;

	@BeforeEach
	void start() {
		Logger.init(mock(LoggingHelper.class));
		Config.setConfigured(Config.builder().format(Format.YAML).feature(new StrataFeature()).build());
		proxy = new DefaultNetworkService(
				new DefaultReplicationSystem(NodeId.of("proxy"), Clock.systemUTC(), new JsonSerialization(), Runnable::run),
				NetworkNode.builder().id(NodeId.of("proxy")).role(NodeRole.PROXY).version("dev").build(),
				Duration.ofSeconds(15));
		proxy.attach(hub.transport("proxy"), null);
		proxyOwnership = new NetworkChatOwnership(proxy.leases(NetworkChatOwnership.LEASES), proxy::self, proxy::nodes,
				uniqueId -> Optional.ofNullable(atProxy.get(uniqueId)));
		lobby = new Server("lobby");
		survival = new Server("survival");
	}

	@AfterEach
	void stop() {
		lobby.module.disable();
		survival.module.disable();
	}

	/**
	 * A client before Minecraft 1.20.2 joins the new server before it leaves the old one, and here the proxy announces it
	 * on the new one first of all, while only the old one hosts it.
	 */
	@Test
	void onlyOneNodeHandlesAPlayerWhoSwitchedToAServerNobodyWasOnBefore() {
		SocialismusPlayer aliceAtProxy = player("Alice", "lobby");
		lobby.joins(player("Alice", null));
		announce(aliceAtProxy);
		lobby.joins(player("Bob", null));
		announce(player("Bob", "lobby"));
		settle();
		assertEquals("lobby", lobby.network().self().getServer());

		SocialismusPlayer bobAtProxy = player("Bob", "survival");
		announce(bobAtProxy);
		settle();
		SocialismusPlayer bobAtSurvival = player("Bob", null);
		survival.joins(bobAtSurvival);
		settle();
		lobby.leaves("Bob");
		settle();
		// The proxy's renewal, which survival works through before the lobby does.
		CountDownLatch lobbyIsBusy = lobby.keepBusy();
		announce(aliceAtProxy);
		announce(bobAtProxy);
		settle(survival);
		lobbyIsBusy.countDown();
		settle();

		assertTrue(survival.ownership.handles(bobAtSurvival));
		assertFalse(proxyOwnership.handles(bobAtProxy));
		assertEquals("lobby", lobby.network().self().getServer());
		assertEquals("survival", survival.network().self().getServer());
	}

	private void announce(SocialismusPlayer player) {
		atProxy.put(player.getUniqueId(), player);
		proxy.players().host(player);
		proxyOwnership.join(player);
	}

	/**
	 * Two round trips: what arrived queued its work before the second one.
	 */
	private void settle() {
		settle(lobby, survival);
	}

	private void settle(Server... servers) {
		for (int trip = 0; trip < 2; trip++) {
			String mark = UUID.randomUUID().toString();
			proxy.replication().cache("mark", String.class).put(mark, mark);
			for (Server server : servers) server.awaits(mark);
		}
	}

	/**
	 * The unique id a server in offline mode gives a player.
	 */
	private static UUID id(String name) {
		return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes());
	}

	private static SocialismusPlayer player(String name, String server) {
		String[] current = {server};
		SocialismusPlayer player = mock(SocialismusPlayer.class);
		when(player.getUniqueId()).thenReturn(id(name));
		when(player.getUsername()).thenReturn(name);
		when(player.getServer()).thenAnswer(call -> current[0]);
		doAnswer(call -> current[0] = call.getArgument(0)).when(player).setServer(any());

		return player;
	}

	private final class Server {
		private final Map<UUID, SocialismusPlayer> players = new ConcurrentHashMap<>();
		private final SocialismusNetwork module;
		private final ChatOwnership ownership;
		private final ReplicatedCache<String> marks;

		@SuppressWarnings("unchecked")
		private Server(String name) {
			PlayerRegistry registry = mock(PlayerRegistry.class);
			when(registry.getPlayers()).thenAnswer(call -> List.copyOf(players.values()));
			when(registry.getPlayerData(any(UUID.class))).thenAnswer(call -> Optional.ofNullable(players.get(call.<UUID>getArgument(0))));
			ResourceRegistry resources = mock(ResourceRegistry.class);
			when(resources.get(any())).thenReturn(Optional.empty());
			ChatOwnershipService ownerships = mock(ChatOwnershipService.class);
			ModuleContext context = mock(ModuleContext.class);
			when(context.dataFolder()).thenReturn(files.resolve(name).resolve("modules").resolve("socialismus-network"));

			module = new SocialismusNetwork(mock(Registry.class), new JsonSerialization(), resources, mock(EventManager.class),
					registry, ownerships, mock(ChatCoordinationService.class), mock(ChatContainerService.class),
					mock(ChatHistoryService.class), mock(Stores.class));
			module.enable(context);
			ArgumentCaptor<ChatOwnership> registered = ArgumentCaptor.forClass(ChatOwnership.class);
			verify(ownerships).register(registered.capture());
			ownership = registered.getValue();
			marks = network().replication().cache("mark", String.class);
			module.onResourceRegistered(new ResourceRegisteredEvent(NetworkResources.TRANSPORT, hub.transport(name)));
		}

		private NetworkService network() {
			return (NetworkService) module.provideResources().getFirst().getResource();
		}

		private void joins(SocialismusPlayer player) {
			module.onPlayerAdded(new SocialismusPlayerAddedEvent(player));
			players.put(player.getUniqueId(), player);
		}

		private void leaves(String name) {
			module.onPlayerRemoved(new SocialismusPlayerRemovedEvent(players.remove(id(name))));
		}

		/**
		 * Keeps the node's network thread busy, so it handles what arrives only once the latch opens.
		 */
		private CountDownLatch keepBusy() {
			CountDownLatch latch = new CountDownLatch(1);
			ReplicatedCache<String> pauses = network().replication().cache("pause", String.class);
			pauses.onChange((key, previous, current, origin) -> {
				try {
					latch.await();
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
				}
			});
			proxy.replication().cache("pause", String.class).put("now", "now");

			return latch;
		}

		private void awaits(String mark) {
			long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
			while (marks.get(mark).isEmpty()) {
				if (System.nanoTime() > deadline) fail("The node never caught up");
				Thread.onSpinWait();
			}
		}
	}
}
