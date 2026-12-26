package me.whereareiam.socialismus.module.colorizer;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.module.colorizer.command.CommandRegistrar;
import me.whereareiam.socialismus.module.colorizer.common.CommonConfiguration;
import me.whereareiam.socialismus.module.colorizer.common.colouring.ColourHandler;
import me.whereareiam.socialismus.module.colorizer.common.colouring.ColouredPlaces;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.ColorizerCommandsProvider;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.ColorizerSettingsProvider;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.PalettesProvider;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Colorizer implements SocialisticModule {
	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private Injector injector;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Colorizer.class, context.dataFolder()));

		injector = Guice.createInjector(
				new ColorizerInjectorConfiguration(
						reloadableRegistry,
						parentInjector.getInstance(CommandService.class),
						parentInjector.getInstance(PlayerRegistry.class),
						parentInjector.getInstance(Conditions.class),
						parentInjector.getInstance(ConditionTexts.class),
						texts,
						parentInjector.getInstance(Stores.class),
						parentInjector.getInstance(Writings.class),
						parentInjector.getProvider(Commands.class)
				),
				new CommonConfiguration(context.dataFolder())
		);

		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(ColorizerSettings.class, ColorizerCommands.class).forEach(injector::getInstance);

		// A list that cannot be bound stops the module, naming the list.
		injector.getInstance(DefaultColorizerService.class).bind();
		injector.getInstance(ColouredPlaces.class).check();

		injector.getInstance(CommandRegistrar.class).registerCommands();
		listeners().forEach(parentInjector.getInstance(EventManager.class)::register);
		injector.getInstance(Writings.class).add(injector.getInstance(ColourHandler.class));
	}

	@Override
	public void disable() {
		injector.getInstance(Writings.class).remove(injector.getInstance(ColourHandler.class));
		listeners().forEach(parentInjector.getInstance(EventManager.class)::unregister);
		injector.getInstance(DefaultColorizerService.class).close();
		Stream.of(ColorizerSettingsProvider.class, ColorizerCommandsProvider.class, PalettesProvider.class)
				.map(injector::getInstance)
				.forEach(reloadableRegistry::unregister);
	}

	private List<EventListener> listeners() {
		return List.of(injector.getInstance(DefaultColorizerService.class), injector.getInstance(ColouredPlaces.class));
	}
}
