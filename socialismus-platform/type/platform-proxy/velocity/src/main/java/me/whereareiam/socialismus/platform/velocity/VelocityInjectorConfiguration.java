package me.whereareiam.socialismus.platform.velocity;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import me.whereareiam.chassis.platform.Platform;
import me.whereareiam.chassis.platform.velocity.VelocityPlatform;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.integration.statistics.StatisticsPlatform;
import me.whereareiam.socialismus.integration.papiproxybridge.PAPIProxyBridgeIntegration;
import me.whereareiam.socialismus.listener.ListenerRegistrar;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.velocity.listener.VelocityListenerRegistrar;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;
import org.incendo.cloud.CommandManager;
import org.slf4j.Logger;

public class VelocityInjectorConfiguration extends AbstractModule {
	private final VelocitySocialismus socialismus;
	private final PluginContainer plugin;
	private final ProxyServer proxyServer;

	public VelocityInjectorConfiguration(VelocitySocialismus socialismus, PluginContainer plugin, ProxyServer proxyServer) {
		this.socialismus = socialismus;
		this.plugin = plugin;
		this.proxyServer = proxyServer;
	}

	@Override
	protected void configure() {
		bind(VelocitySocialismus.class).toInstance(socialismus);
		bind(PluginContainer.class).toInstance(plugin);
		bind(ProxyServer.class).toInstance(proxyServer);
		bind(EventManager.class).toInstance(proxyServer.getEventManager());
		bind(Logger.class).toInstance(socialismus.getLogger());

		bind(LoggingHelper.class).to(VelocityLoggingHelper.class);
		bind(MessengerFactory.class).to(VelocityMessengerFactory.class);
		bind(Scheduler.class).to(VelocityScheduler.class);
		bind(ListenerRegistrar.class).to(VelocityListenerRegistrar.class);
		bind(PlatformInteractor.class).to(VelocityPlatformInteractor.class);
		bind(Platform.class).toInstance(new VelocityPlatform(proxyServer));
		bind(new TypeLiteral<CommandManager<SocialismusSender>>() {}).toProvider(VelocityCommandManagerProvider.class);

		bind(StatisticsPlatform.class).to(VelocityStatisticsPlatform.class);

		Multibinder<Integration> integrations = Multibinder.newSetBinder(binder(), Integration.class, Names.named("integrationCandidates"));
		integrations.addBinding().to(PAPIProxyBridgeIntegration.class);
	}
}
