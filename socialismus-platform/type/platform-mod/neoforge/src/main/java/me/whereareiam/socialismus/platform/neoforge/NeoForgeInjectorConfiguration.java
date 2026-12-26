package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.Multibinder;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.ExtensionTransformer;
import me.whereareiam.chassis.platform.Platform;
import me.whereareiam.chassis.platform.neoforge.NeoForgePlatform;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.integration.statistics.StatisticsPlatform;
import me.whereareiam.socialismus.listener.ListenerRegistrar;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.common.module.ModuleRelocation;
import me.whereareiam.socialismus.platform.neoforge.listener.NeoForgeListenerRegistrar;
import me.whereareiam.socialismus.platform.neoforge.logging.NeoForgeLoggingHelper;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.PlatformInteractor;
import org.incendo.cloud.CommandManager;
import org.slf4j.Logger;

import java.util.Map;

@RequiredArgsConstructor
public class NeoForgeInjectorConfiguration extends AbstractModule {
	// A module's jar names these libraries as the plugin jars relocate them; here they have their own names. The other way
	// round, Chassis's Attache adapter comes in the mod's jar and is relocated there with the Attache it loads libraries
	// by; "{}" keeps the build from relocating the name here too.
	private static final Map<String, String> LIBRARIES = Map.of(
			"me.whereareiam.socialismus.library.guice", "com.google.inject",
			"me.whereareiam.socialismus.library.guava", "com.google.common",
			"me.whereareiam.socialismus.library.jackson", "com.fasterxml.jackson",
			"me.whereareiam.socialismus.library.snakeyaml", "org.yaml.snakeyaml",
			"me{}whereareiam{}chassis{}adapter{}attache".replace("{}", "."), "me.whereareiam.socialismus.library.chassis.attache"
	);

	private final Logger logger;
	private final StatisticsPlatform statistics;

	@Override
	protected void configure() {
		bind(Logger.class).toInstance(logger);
		bind(LoggingHelper.class).to(NeoForgeLoggingHelper.class);
		bind(Platform.class).toInstance(new NeoForgePlatform());
		bind(StatisticsPlatform.class).toInstance(statistics);

		bind(MessengerFactory.class).to(NeoForgeMessengerFactory.class);
		bind(Scheduler.class).to(NeoForgeScheduler.class);
		bind(ListenerRegistrar.class).to(NeoForgeListenerRegistrar.class);
		bind(PlatformInteractor.class).to(NeoForgePlatformInteractor.class);
		bind(new TypeLiteral<CommandManager<SocialismusSender>>() {}).toProvider(NeoForgeCommandManagerProvider.class);

		Multibinder.newSetBinder(binder(), ExtensionTransformer.class).addBinding()
				.toInstance(new ModuleRelocation("library-names", LIBRARIES));
	}
}
