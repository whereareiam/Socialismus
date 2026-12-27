package me.whereareiam.socialismus.module.roomster;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;

import java.util.stream.Stream;

/**
 * Hands Roomster's injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class RoomsterInjectorConfiguration extends AbstractModule {
	private final Injector parent;

	@Override
	protected void configure() {
		Stream.of(
				CommandService.class,
				PlayerRegistry.class,
				Conditions.class,
				ConditionTexts.class,
				TextService.class,
				EventManager.class,
				Stores.class,
				ChatContainerService.class,
				ChatCoordinationService.class,
				ChatOwnershipService.class,
				ChatFocus.class,
				Spying.class,
				Writings.class
		).forEach(this::share);
		bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(parent.getInstance(Key.get(new TypeLiteral<Registry<Reloadable>>() {})));
	}

	private <T> void share(Class<T> service) {
		bind(service).toInstance(parent.getInstance(service));
	}
}
