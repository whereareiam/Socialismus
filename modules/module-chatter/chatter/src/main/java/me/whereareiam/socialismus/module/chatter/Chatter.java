package me.whereareiam.socialismus.module.chatter;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.chatter.api.AnswerFiles;
import me.whereareiam.socialismus.module.chatter.api.ChatterResources;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import me.whereareiam.socialismus.module.chatter.command.CommandRegistrar;
import me.whereareiam.socialismus.module.chatter.common.CommonConfiguration;
import me.whereareiam.socialismus.module.chatter.common.chat.ChatAnswers;
import me.whereareiam.socialismus.module.chatter.common.chat.QuestionReader;
import me.whereareiam.socialismus.module.chatter.common.config.provider.AnswersProvider;
import me.whereareiam.socialismus.module.chatter.common.config.provider.ChatterCommandsProvider;
import me.whereareiam.socialismus.module.chatter.common.config.provider.ChatterSettingsProvider;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.chatter.network.ChatterNetwork;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Chatter implements SocialisticModule, ResourceProvider {
	private static final String NETWORK = "socialismus-network";

	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private final EventManager eventManager;
	private Injector injector;
	// Set only while SocialismusNetwork is enabled, so its classes load only then.
	private ChatterNetwork network;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Chatter.class, context.dataFolder()));

		injector = Guice.createInjector(
				new ChatterInjectorConfiguration(parentInjector),
				new CommonConfiguration(context.dataFolder())
		);

		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(ChatterSettings.class, ChatterCommands.class).forEach(injector::getInstance);
		// A rule that cannot work stops the module, naming the rule.
		injector.getInstance(ChatterRules.class).bind();

		injector.getInstance(CommandRegistrar.class).registerCommands();
		if (isEnabled(NETWORK))
			network = ChatterNetwork.attach(parentInjector.getInstance(ResourceRegistry.class), injector).orElse(null);

		listeners().forEach(eventManager::register);
		injector.getInstance(QuestionReader.class).start();
	}

	@Override
	public void disable() {
		injector.getInstance(QuestionReader.class).stop();
		listeners().forEach(eventManager::unregister);
		injector.getInstance(Scheduler.class).cancelByModule(ChatAnswers.TASKS);
		if (network != null) {
			network.detach();
			network = null;
		}

		injector.getInstance(ChatterRules.class).close();
		Stream.of(
				ChatterSettingsProvider.class,
				ChatterCommandsProvider.class,
				AnswersProvider.class
		).map(injector::getInstance).forEach(reloadableRegistry::unregister);
	}

	@Override
	public @NotNull List<ProvidedResource<?>> provideResources() {
		return List.of(
				ProvidedResource.of(ChatterResources.SOURCES, injector.getInstance(AnswerSources.class)),
				ProvidedResource.of(ChatterResources.ANSWERS, injector.getInstance(AnswerFiles.class))
		);
	}

	private List<EventListener> listeners() {
		return List.of(injector.getInstance(ChatterRules.class), injector.getInstance(ChatAnswers.class));
	}

	private boolean isEnabled(String id) {
		return parentInjector.getInstance(Extensions.class).find(id)
				.filter(module -> module.getState() == ExtensionState.ENABLED)
				.isPresent();
	}
}
