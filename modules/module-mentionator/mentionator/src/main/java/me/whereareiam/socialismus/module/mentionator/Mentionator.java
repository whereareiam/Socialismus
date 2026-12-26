package me.whereareiam.socialismus.module.mentionator;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.mentionator.api.model.config.MentionatorCommands;
import me.whereareiam.socialismus.module.mentionator.api.model.config.MentionatorSettings;
import me.whereareiam.socialismus.module.mentionator.command.CommandRegistrar;
import me.whereareiam.socialismus.module.mentionator.common.CommonConfiguration;
import me.whereareiam.socialismus.module.mentionator.common.completion.TagCompletions;
import me.whereareiam.socialismus.module.mentionator.common.condition.MentionatorConditions;
import me.whereareiam.socialismus.module.mentionator.common.condition.ReachedCondition;
import me.whereareiam.socialismus.module.mentionator.common.condition.TargetedCondition;
import me.whereareiam.socialismus.module.mentionator.common.config.provider.MentionatorCommandsProvider;
import me.whereareiam.socialismus.module.mentionator.common.config.provider.MentionatorSettingsProvider;
import me.whereareiam.socialismus.module.mentionator.common.config.provider.NotificationsProvider;
import me.whereareiam.socialismus.module.mentionator.common.config.provider.TagsProvider;
import me.whereareiam.socialismus.module.mentionator.common.notify.TagDispatch;
import me.whereareiam.socialismus.module.mentionator.common.tagging.TagHighlighter;
import me.whereareiam.socialismus.module.mentionator.common.tagging.Tagger;
import me.whereareiam.socialismus.module.mentionator.common.value.PlaceholderValues;
import me.whereareiam.socialismus.module.mentionator.network.MentionatorNetwork;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.render.ChatMessageTransformer;
import me.whereareiam.socialismus.service.completion.ChatCompletions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Mentionator implements SocialisticModule {
	private static final String ID = "mentionator";
	private static final String NETWORK = "socialismus-network";
	private static final String DIALOGUE = "dialogue";
	/**
	 * How often placeholder values are looked at again; each tag's {@code refresh} decides whether its values are read.
	 */
	private static final long REFRESH_MILLIS = 5_000;

	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private Injector injector;
	// Set only while SocialismusNetwork is enabled, so its classes load only then.
	private MentionatorNetwork network;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Mentionator.class, context.dataFolder()));

		injector = Guice.createInjector(
				new MentionatorInjectorConfiguration(
						reloadableRegistry,
						parentInjector.getInstance(Scheduler.class),
						parentInjector.getInstance(CommandService.class),
						parentInjector.getInstance(PlayerRegistry.class),
						parentInjector.getInstance(Conditions.class),
						parentInjector.getInstance(ConditionTexts.class),
						texts,
						parentInjector.getInstance(EventManager.class),
						parentInjector.getInstance(Stores.class),
						parentInjector.getInstance(Writings.class),
						parentInjector.getInstance(ChatConditions.class),
						parentInjector.getProvider(Key.get(new TypeLiteral<Set<Integration>>() {}))
				),
				new CommonConfiguration(context.dataFolder(), isEnabled(DIALOGUE))
		);

		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(MentionatorSettings.class, MentionatorCommands.class).forEach(injector::getInstance);

		context.conditions().register(new TargetedCondition());
		context.conditions().register(injector.getInstance(ReachedCondition.class));
		// A list that cannot be bound stops the module, naming the list.
		injector.getInstance(MentionatorConditions.class).bind();

		injector.getInstance(CommandRegistrar.class).registerCommands();
		if (isEnabled(NETWORK))
			network = MentionatorNetwork.attach(parentInjector.getInstance(ResourceRegistry.class), injector).orElse(null);

		listeners().forEach(eventManager()::register);
		transformers().register(injector.getInstance(TagHighlighter.class));
		injector.getInstance(Writings.class).add(injector.getInstance(Tagger.class));
		completions().add(injector.getInstance(TagCompletions.class));
		injector.getInstance(Scheduler.class).schedule(PeriodicalRunnableTask.builder()
				.module(ID)
				.delay(REFRESH_MILLIS)
				.period(REFRESH_MILLIS)
				.runnable(injector.getInstance(PlaceholderValues.class)::refresh)
				.build());
		injector.getInstance(PlayerRegistry.class).getPlayers().forEach(player -> injector.getInstance(PlaceholderValues.class).read(player));
	}

	@Override
	public void disable() {
		injector.getInstance(Scheduler.class).cancelByModule(ID);
		injector.getInstance(Writings.class).remove(injector.getInstance(Tagger.class));
		transformers().unregister(injector.getInstance(TagHighlighter.class));
		listeners().forEach(eventManager()::unregister);
		if (network != null) {
			network.detach();
			network = null;
		}
		completions().remove(injector.getInstance(TagCompletions.class));
		injector.getInstance(MentionatorConditions.class).close();
		Stream.of(
				MentionatorSettingsProvider.class,
				MentionatorCommandsProvider.class,
				TagsProvider.class,
				NotificationsProvider.class
		).map(injector::getInstance).forEach(reloadableRegistry::unregister);
	}

	private List<EventListener> listeners() {
		return List.of(
				injector.getInstance(MentionatorConditions.class),
				injector.getInstance(TagDispatch.class),
				injector.getInstance(PlaceholderValues.class)
		);
	}

	private Registry<ChatMessageTransformer> transformers() {
		return parentInjector.getInstance(Key.get(new TypeLiteral<Registry<ChatMessageTransformer>>() {}));
	}

	private ChatCompletions completions() {
		return parentInjector.getInstance(ChatCompletions.class);
	}

	/**
	 * Returns whether a module Mentionator optionally depends on is enabled, whose API or conditions it reaches only
	 * then.
	 */
	private boolean isEnabled(String id) {
		return parentInjector.getInstance(Extensions.class).find(id)
				.filter(module -> module.getState() == ExtensionState.ENABLED)
				.isPresent();
	}

	private EventManager eventManager() {
		return injector.getInstance(EventManager.class);
	}
}
