package me.whereareiam.socialismus.module.swapper;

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
import me.whereareiam.socialismus.module.swapper.command.CommandRegistrar;
import me.whereareiam.socialismus.module.swapper.common.CommonConfiguration;
import me.whereareiam.socialismus.module.swapper.common.WrittenCompletions;
import me.whereareiam.socialismus.module.swapper.common.catalog.DefaultCatalogService;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperConditions;
import me.whereareiam.socialismus.module.swapper.common.config.provider.CatalogsProvider;
import me.whereareiam.socialismus.module.swapper.common.config.provider.SwappersProvider;
import me.whereareiam.socialismus.module.swapper.common.swapping.SwapHandler;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.completion.ChatCompletions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Swapper implements SocialisticModule {
	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private Injector injector;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Swapper.class, context.dataFolder()));

		injector = Guice.createInjector(
				new SwapperInjectorConfiguration(
						reloadableRegistry,
						parentInjector.getInstance(CommandService.class),
						parentInjector.getInstance(Conditions.class),
						parentInjector.getInstance(ConditionTexts.class),
						texts,
						parentInjector.getProvider(Commands.class)
				),
				new CommonConfiguration(context.dataFolder())
		);

		// A list that cannot be bound stops the module, naming the list.
		injector.getInstance(SwapperConditions.class).bind();
		injector.getInstance(DefaultCatalogService.class).check();

		injector.getInstance(CommandRegistrar.class).registerCommands();
		listeners().forEach(parentInjector.getInstance(EventManager.class)::register);
		parentInjector.getInstance(ChatCompletions.class).add(injector.getInstance(WrittenCompletions.class));
		parentInjector.getInstance(Writings.class).add(injector.getInstance(SwapHandler.class));
	}

	@Override
	public void disable() {
		parentInjector.getInstance(Writings.class).remove(injector.getInstance(SwapHandler.class));
		parentInjector.getInstance(ChatCompletions.class).remove(injector.getInstance(WrittenCompletions.class));
		listeners().forEach(parentInjector.getInstance(EventManager.class)::unregister);
		injector.getInstance(SwapperConditions.class).close();
		Stream.of(SwappersProvider.class, CatalogsProvider.class).map(injector::getInstance).forEach(reloadableRegistry::unregister);
	}

	private List<EventListener> listeners() {
		return List.of(injector.getInstance(SwapperConditions.class), injector.getInstance(DefaultCatalogService.class));
	}
}
