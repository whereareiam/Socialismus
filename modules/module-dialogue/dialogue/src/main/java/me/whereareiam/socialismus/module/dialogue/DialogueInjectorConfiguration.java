package me.whereareiam.socialismus.module.dialogue;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.style.Styles;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;

import java.util.stream.Stream;

/**
 * Gives Dialogue the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class DialogueInjectorConfiguration extends AbstractModule {
	private final Injector parent;

	@Override
	protected void configure() {
		Stream.of(
				Scheduler.class,
				CommandService.class,
				PlayerRegistry.class,
				ResourceRegistry.class,
				Conditions.class,
				ConditionTexts.class,
				TextService.class,
				EventManager.class,
				Stores.class,
				Styles.class,
				Writings.class,
				ChatFocus.class,
				ChatOwnershipService.class,
				Spying.class
		).forEach(this::share);
		bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(parent.getInstance(Key.get(new TypeLiteral<Registry<Reloadable>>() {})));
	}

	private <T> void share(Class<T> service) {
		bind(service).toInstance(parent.getInstance(service));
	}
}
