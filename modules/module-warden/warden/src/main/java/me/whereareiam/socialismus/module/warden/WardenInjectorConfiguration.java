package me.whereareiam.socialismus.module.warden;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.PlayerCommands;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;

/**
 * Hands Warden's injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class WardenInjectorConfiguration extends AbstractModule {
	private final Injector socialismus;

	@Override
	protected void configure() {
		provide(new TypeLiteral<Registry<Reloadable>>() {});

		provide(TypeLiteral.get(ChatHistoryService.class));
		provide(TypeLiteral.get(CommandService.class));
		provide(TypeLiteral.get(Conditions.class));
		provide(TypeLiteral.get(ConditionTexts.class));
		provide(TypeLiteral.get(PlayerCommands.class));
		provide(TypeLiteral.get(PlayerRegistry.class));
		provide(TypeLiteral.get(Stores.class));
		provide(TypeLiteral.get(TextService.class));
		provide(TypeLiteral.get(Writings.class));
	}

	private <T> void provide(TypeLiteral<T> service) {
		bind(service).toInstance(socialismus.getInstance(Key.get(service)));
	}
}
