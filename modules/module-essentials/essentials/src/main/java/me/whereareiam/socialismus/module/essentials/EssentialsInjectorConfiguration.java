package me.whereareiam.socialismus.module.essentials;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;

/**
 * Hands Essentials' injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class EssentialsInjectorConfiguration extends AbstractModule {
	private final Injector parentInjector;

	@Override
	protected void configure() {
		provide(Key.get(new TypeLiteral<Registry<Reloadable>>() {}));
		provide(Key.get(ChatContainerService.class));
		provide(Key.get(CommandService.class));
		provide(Key.get(Conditions.class));
		provide(Key.get(ConditionTexts.class));
		provide(Key.get(Stores.class));
		provide(Key.get(Writings.class));
	}

	private <T> void provide(Key<T> service) {
		bind(service).toProvider(parentInjector.getProvider(service));
	}
}
