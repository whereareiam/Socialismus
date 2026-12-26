package me.whereareiam.socialismus.module.chatter;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.service.text.TextService;

/**
 * Hands Chatter's injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class ChatterInjectorConfiguration extends AbstractModule {
	private final Injector socialismus;

	@Override
	protected void configure() {
		provide(new TypeLiteral<Registry<Reloadable>>() {});
		provide(new TypeLiteral<WorkerProcessor<ChatMessage>>() {});

		provide(TypeLiteral.get(ChatHistoryContainerService.class));
		provide(TypeLiteral.get(CommandService.class));
		provide(TypeLiteral.get(Conditions.class));
		provide(TypeLiteral.get(ConditionTexts.class));
		provide(TypeLiteral.get(PlatformInteractor.class));
		provide(TypeLiteral.get(PlayerRegistry.class));
		provide(TypeLiteral.get(Scheduler.class));
		provide(TypeLiteral.get(TextService.class));
	}

	private <T> void provide(TypeLiteral<T> service) {
		bind(service).toInstance(socialismus.getInstance(Key.get(service)));
	}
}
