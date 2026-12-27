package me.whereareiam.socialismus.module.warden;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.warden.api.RuleFiles;
import me.whereareiam.socialismus.module.warden.api.WardenResources;
import me.whereareiam.socialismus.module.warden.api.check.Checks;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.command.CommandRegistrar;
import me.whereareiam.socialismus.module.warden.common.CommonConfiguration;
import me.whereareiam.socialismus.module.warden.common.Moderator;
import me.whereareiam.socialismus.module.warden.common.config.provider.DictionariesProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.RulesProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.WardenCommandsProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.WardenSettingsProvider;
import me.whereareiam.socialismus.module.warden.common.rule.WardenRules;
import me.whereareiam.socialismus.module.warden.network.WardenNetwork;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Warden implements SocialisticModule, ResourceProvider {
	private static final String NETWORK = "socialismus-network";

	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private final EventManager eventManager;
	private Injector injector;
	// Set only while SocialismusNetwork is enabled, so its classes load only then.
	private WardenNetwork network;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Warden.class, context.dataFolder()));

		injector = Guice.createInjector(
				new WardenInjectorConfiguration(parentInjector),
				new CommonConfiguration(context.dataFolder())
		);

		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(WardenSettings.class, WardenCommands.class).forEach(injector::getInstance);
		// A rule or dictionary that cannot work stops the module, naming it.
		injector.getInstance(WardenRules.class).bind();
		injector.getInstance(CommandRegistrar.class).registerCommands();
		if (isEnabled(NETWORK))
			network = WardenNetwork.attach(parentInjector.getInstance(ResourceRegistry.class), injector).orElse(null);

		eventManager.register(injector.getInstance(WardenRules.class));
		injector.getInstance(Writings.class).add(injector.getInstance(Moderator.class));
	}

	@Override
	public void disable() {
		injector.getInstance(Writings.class).remove(injector.getInstance(Moderator.class));
		eventManager.unregister(injector.getInstance(WardenRules.class));
		if (network != null) {
			network.detach();
			network = null;
		}
		injector.getInstance(WardenRules.class).close();
		Stream.of(
				WardenSettingsProvider.class,
				WardenCommandsProvider.class,
				DictionariesProvider.class,
				RulesProvider.class
		).map(injector::getInstance).forEach(reloadableRegistry::unregister);
	}

	@Override
	public @NotNull List<ProvidedResource<?>> provideResources() {
		return List.of(
				ProvidedResource.of(WardenResources.CHECKS, injector.getInstance(Checks.class)),
				ProvidedResource.of(WardenResources.RULES, injector.getInstance(RuleFiles.class))
		);
	}

	private boolean isEnabled(String id) {
		return parentInjector.getInstance(Extensions.class).find(id)
				.filter(module -> module.getState() == ExtensionState.ENABLED)
				.isPresent();
	}
}
