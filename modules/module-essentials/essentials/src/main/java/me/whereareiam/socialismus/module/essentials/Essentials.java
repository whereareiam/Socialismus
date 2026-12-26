package me.whereareiam.socialismus.module.essentials;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.configura.Config;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.essentials.api.playtime.Playtime;
import me.whereareiam.socialismus.module.essentials.api.playtime.PlaytimeSource;
import me.whereareiam.socialismus.module.essentials.command.CommandRegistrar;
import me.whereareiam.socialismus.module.essentials.common.CommonConfiguration;
import me.whereareiam.socialismus.module.essentials.common.config.migration.EssentialsConfigMigrations;
import me.whereareiam.socialismus.module.essentials.common.config.provider.EssentialsCommandsProvider;
import me.whereareiam.socialismus.module.essentials.common.config.provider.EssentialsSettingsProvider;
import me.whereareiam.socialismus.module.essentials.common.feature.DefaultFeatures;
import me.whereareiam.socialismus.module.essentials.common.playtime.CountedPlaytime;
import me.whereareiam.socialismus.module.essentials.common.playtime.NetworkPlaytime;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeCondition;
import me.whereareiam.socialismus.module.essentials.common.playtime.PlaytimeStores.ServerKind;
import me.whereareiam.socialismus.module.essentials.common.playtime.ServerId;
import me.whereareiam.socialismus.module.essentials.feature.lock.LockConfiguration;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettingsProvider;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.RestrictionsConfiguration;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettingsProvider;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.SlowModeConfiguration;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettingsProvider;
import me.whereareiam.socialismus.module.essentials.platform.bukkit.BukkitPlaytime;
import me.whereareiam.socialismus.module.essentials.platform.neoforge.NeoForgePlaytime;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.strata.Strata;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Essentials implements SocialisticModule {
	private static final String ID = "essentials";
	/**
	 * How often the other servers learn how long the online players have played here.
	 */
	private static final long SAVE_MILLIS = 60_000;

	private final Injector parentInjector;

	/**
	 * Hands over everything it starts to be closed, so nothing of it stays behind when a later step fails either.
	 */
	@Override
	public void enable(@NotNull ModuleContext context) {
		Path dataFolder = context.dataFolder();
		context.onClose(parentInjector.getInstance(TextService.class).add(context.descriptor().getId(), Essentials.class, dataFolder));
		new Strata(List.of(EssentialsConfigMigrations.on(Config.configured(), dataFolder))).migrate();

		// Known before any feature binds its lists, which may name it.
		context.conditions().register(new PlaytimeCondition(startPlaytime(context)));

		Injector injector = Guice.createInjector(
				new EssentialsInjectorConfiguration(parentInjector),
				new CommonConfiguration(dataFolder),
				new LockConfiguration(),
				new RestrictionsConfiguration(),
				new SlowModeConfiguration()
		);
		readFiles(injector, context);
		injector.getInstance(CommandRegistrar.class).registerCommands();
		startFeatures(injector.getInstance(DefaultFeatures.class), context);
	}

	private Playtime startPlaytime(ModuleContext context) {
		Stores stores = parentInjector.getInstance(Stores.class);
		EventManager events = parentInjector.getInstance(EventManager.class);
		Scheduler scheduler = parentInjector.getInstance(Scheduler.class);
		String server = ServerId.of(context.dataFolder());
		NetworkPlaytime playtime = new NetworkPlaytime(
				stores,
				parentInjector.getInstance(PlayerRegistry.class),
				playtimeSource(stores, server),
				server,
				PlatformType.isProxy() ? ServerKind.PROXY : ServerKind.GAME,
				Clock.systemUTC()
		);

		context.onClose(playtime::save);
		events.register(playtime);
		context.onClose(() -> events.unregister(playtime));
		scheduler.schedule(PeriodicalRunnableTask.builder()
				.module(ID)
				.delay(SAVE_MILLIS)
				.period(SAVE_MILLIS)
				.runnable(playtime::save)
				.build());
		context.onClose(() -> scheduler.cancelByModule(ID));

		return playtime;
	}

	// Writes every document, so an administrator finds them all after the first start.
	private void readFiles(Injector injector, ModuleContext context) {
		Registry<Reloadable> reloadables = parentInjector.getInstance(Key.get(new TypeLiteral<Registry<Reloadable>>() {}));
		Stream.of(
				EssentialsSettingsProvider.class,
				EssentialsCommandsProvider.class,
				LockSettingsProvider.class,
				RestrictionsSettingsProvider.class,
				SlowModeSettingsProvider.class
		).map(injector::getInstance).forEach(provider -> {
			context.onClose(() -> reloadables.unregister(provider));
			provider.get();
		});
	}

	private void startFeatures(DefaultFeatures features, ModuleContext context) {
		EventManager events = parentInjector.getInstance(EventManager.class);

		features.start();
		context.onClose(features::stop);
		events.register(features);
		context.onClose(() -> events.unregister(features));
	}

	// Each part names classes only its platform has, so only the one in use is made.
	private static PlaytimeSource playtimeSource(Stores stores, String server) {
		if (PlatformType.isProxy()) return new CountedPlaytime(stores, server);
		if (PlatformType.getType() == PlatformType.NEOFORGE) return new NeoForgePlaytime();

		return new BukkitPlaytime();
	}
}
