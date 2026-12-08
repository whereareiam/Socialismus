package me.whereareiam.socialismus.platform.bukkit;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.ExtensionTransformer;
import me.whereareiam.socialismus.common.text.MessengerFactory;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.integration.placeholderapi.PlaceholderAPIIntegration;
import me.whereareiam.socialismus.listener.ListenerRegistrar;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.bukkit.listener.BukkitListenerRegistrar;
import me.whereareiam.socialismus.platform.bukkit.module.ModuleAdventureRelocation;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.incendo.cloud.CommandManager;

@RequiredArgsConstructor
public class BukkitInjectorConfiguration extends AbstractModule {
	private final Plugin plugin;

	@Override
	protected void configure() {
		bind(Plugin.class).toInstance(plugin);
		bind(PluginManager.class).toInstance(plugin.getServer().getPluginManager());
		bind(BukkitAudiences.class).toProvider(BukkitAudiencesProvider.class);

		bind(MessengerFactory.class).to(BukkitMessengerFactory.class);
		bind(Scheduler.class).to(BukkitScheduler.class);
		bind(ListenerRegistrar.class).to(BukkitListenerRegistrar.class);
		bind(PlatformInteractor.class).to(BukkitPlatformInteractor.class);
		bind(new TypeLiteral<CommandManager<SocialismusSender>>() {}).toProvider(BukkitCommandManagerProvider.class);

		Multibinder<Integration> integrations = Multibinder.newSetBinder(binder(), Integration.class, Names.named("integrationCandidates"));
		integrations.addBinding().to(PlaceholderAPIIntegration.class);

		Multibinder.newSetBinder(binder(), ExtensionTransformer.class).addBinding().to(ModuleAdventureRelocation.class);
	}
}
