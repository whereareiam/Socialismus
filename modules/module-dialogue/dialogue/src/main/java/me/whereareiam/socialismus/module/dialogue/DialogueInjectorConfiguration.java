package me.whereareiam.socialismus.module.dialogue;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.SerializationService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.style.Styles;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.writing.Writings;

@RequiredArgsConstructor
public class DialogueInjectorConfiguration extends AbstractModule {
	private final Registry<Reloadable> reloadableRegistry;
	private final Scheduler scheduler;
	private final CommandService commandService;
	private final PlayerRegistry playerRegistry;
	private final Conditions conditions;
	private final ConditionTexts conditionTexts;
	private final TextService texts;
	private final SerializationService serializationService;
	private final EventManager eventManager;
	private final Styles styles;
	private final Writings writings;
	private final ChatFocus chatFocus;
	private final Spying spying;

	@Override
	protected void configure() {
		bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(reloadableRegistry);

		// Bind services from parent injector
		bind(Scheduler.class).toInstance(scheduler);
		bind(CommandService.class).toInstance(commandService);
		bind(PlayerRegistry.class).toInstance(playerRegistry);
		bind(Conditions.class).toInstance(conditions);
		bind(ConditionTexts.class).toInstance(conditionTexts);
		bind(TextService.class).toInstance(texts);
		bind(SerializationService.class).toInstance(serializationService);
		bind(EventManager.class).toInstance(eventManager);
		bind(Styles.class).toInstance(styles);
		bind(Writings.class).toInstance(writings);
		bind(ChatFocus.class).toInstance(chatFocus);
		bind(Spying.class).toInstance(spying);
	}
}
