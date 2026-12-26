package me.whereareiam.socialismus.module.network;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import lombok.RequiredArgsConstructor;
import me.whereareiam.configura.Config;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerServerChangedEvent;
import me.whereareiam.socialismus.event.resource.ResourceRegisteredEvent;
import me.whereareiam.socialismus.event.resource.ResourceUnregisteredEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.network.api.NetworkResources;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.transport.ReplicationTransport;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.CommonConfiguration;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.chat.ChatRelay;
import me.whereareiam.socialismus.module.network.common.config.NetworkSettings;
import me.whereareiam.socialismus.module.network.common.config.defaults.NetworkSettingsDefaults;
import me.whereareiam.socialismus.module.network.common.config.migration.CoreSyncImport;
import me.whereareiam.socialismus.module.network.common.config.migration.NetworkConfigMigrations;
import me.whereareiam.socialismus.module.network.common.node.ServerName;
import me.whereareiam.socialismus.module.network.common.ownership.NetworkChatOwnership;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.common.store.NetworkStoreReplication;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.SerializationService;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.strata.Strata;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Connects this Socialismus to the others of the network: it shares this node's players and their chat ownership,
 * relays chat and chat history, and registers the network for the modules that replicate. It replicates through the
 * transport a transport module registers, such as SocialismusRedis; without one this node is alone on the network.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SocialismusNetwork implements SocialisticModule, ResourceProvider, EventListener {
	private final Registry<Reloadable> reloadableRegistry;
	private final SerializationService serializationService;
	private final ResourceRegistry resourceRegistry;
	private final EventManager eventManager;
	private final PlayerRegistry playerRegistry;
	private final ChatOwnershipService chatOwnershipService;
	private final ChatCoordinationService chatCoordinationService;
	private final ChatContainerService chatContainerService;
	private final ChatHistoryService chatHistoryService;
	private final Stores stores;

	private ScheduledExecutorService executor;
	private DefaultNetworkService network;
	private NetworkChatOwnership ownership;
	private ServerName serverName;
	private NetworkStoreReplication storeReplication;
	private Duration lifetime;

	@Override
	public void enable(@NotNull ModuleContext context) {
		Path dataFolder = context.dataFolder();
		new Strata(List.of(NetworkConfigMigrations.on(Config.configured(), dataFolder))).migrate();
		new CoreSyncImport(Config.configured(), dataFolder.getParent().getParent(), dataFolder)
				.importInto(new NetworkSettingsDefaults().supply(new NetworkSettings()));

		Injector injector = Guice.createInjector(
				new SocialismusNetworkInjectorConfiguration(reloadableRegistry),
				new CommonConfiguration(dataFolder)
		);
		Provider<NetworkSettings> settings = injector.getProvider(NetworkSettings.class);
		lifetime = settings.get().getLease();

		executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
			Thread thread = new Thread(runnable, "SocialismusNetwork");
			thread.setDaemon(true);

			return thread;
		});

		NodeId self = NodeId.of(settings.get().getNode());
		NetworkNode node = NetworkNode.builder()
				.id(self)
				.role(PlatformType.isProxy() ? NodeRole.PROXY : NodeRole.SERVER)
				.version(Constants.VERSION)
				.handlesChat(PlatformType.isProxy() || settings.get().getChat().getOwner() != NetworkSettings.ChatOwner.PROXY)
				.build();
		DefaultReplicationSystem replication = new DefaultReplicationSystem(
				self,
				Clock.systemUTC(),
				serializationService,
				executor
		);
		network = new DefaultNetworkService(replication, node, lifetime);
		ownership = new NetworkChatOwnership(network.leases(NetworkChatOwnership.LEASES), network::self, network::nodes,
				playerRegistry::getPlayerData);
		serverName = new ServerName(network.directory(), network.players(), playerRegistry::getPlayers);
		eventManager.register(new ChatRelay(
				replication,
				() -> settings.get().getChat(),
				chatCoordinationService,
				chatContainerService,
				chatHistoryService,
				network.players(),
				network.attributes(),
				serializationService
		));
		Logger.info("Joining the network as %s", self);

		eventManager.register(this);
		playerRegistry.addSource(network.players());
		chatOwnershipService.register(ownership);
		storeReplication = new NetworkStoreReplication(replication);
		stores.addReplication(storeReplication);
		playerRegistry.getPlayers().forEach(this::host);
		resourceRegistry.get(NetworkResources.TRANSPORT).ifPresent(this::attach);

		long period = Math.max(1, lifetime.toMillis() / 3);
		executor.scheduleAtFixedRate(this::maintain, period, period, TimeUnit.MILLISECONDS);
	}

	@Override
	public void disable() {
		stores.removeReplication(storeReplication);
		chatOwnershipService.unregister(ownership);
		playerRegistry.removeSource(network.players());
		network.leave();
		executor.shutdown();
	}

	@Override
	public List<ProvidedResource<?>> provideResources() {
		return List.of(ProvidedResource.of(NetworkResources.NETWORK, network));
	}

	@SocialisticEvent
	public void onPlayerAdded(SocialismusPlayerAddedEvent event) {
		host(event.getPlayer());
	}

	// The server behind the proxy learns its name from this announcement, so it goes out as the player arrives.
	@SocialisticEvent
	public void onServerChanged(SocialismusPlayerServerChangedEvent event) {
		host(event.getPlayer());
	}

	@SocialisticEvent
	public void onPlayerRemoved(SocialismusPlayerRemovedEvent event) {
		network.players().unhost(event.getPlayer().getUniqueId());
		ownership.release(event.getPlayer());
		serverName.left(event.getPlayer().getUniqueId());
	}

	@SocialisticEvent
	public void onResourceRegistered(ResourceRegisteredEvent event) {
		event.resource(NetworkResources.TRANSPORT).ifPresent(this::attach);
	}

	@SocialisticEvent
	public void onResourceUnregistered(ResourceUnregisteredEvent event) {
		event.resource(NetworkResources.TRANSPORT).ifPresent(network::detach);
	}

	private void host(SocialismusPlayer player) {
		serverName.give(player);
		network.players().host(player);
		ownership.join(player);
		serverName.joined(player);
	}

	private void attach(ReplicationTransport transport) {
		network.attach(transport, resourceRegistry.get(NetworkResources.STORE).orElse(null));
	}

	private void maintain() {
		try {
			serverName.review();
			network.players().renew(playerRegistry.getPlayers());
			ownership.review(playerRegistry.getPlayers());
			network.maintain();
		} catch (RuntimeException failure) {
			Logger.warn("Could not renew this node on the network: %s", failure);
		}
	}
}
