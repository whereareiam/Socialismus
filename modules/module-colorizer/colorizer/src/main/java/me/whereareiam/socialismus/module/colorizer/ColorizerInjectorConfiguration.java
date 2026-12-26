package me.whereareiam.socialismus.module.colorizer;

import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;

/**
 * Hands Colorizer's injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class ColorizerInjectorConfiguration extends AbstractModule {
	private final Registry<Reloadable> reloadableRegistry;
	private final CommandService commandService;
	private final PlayerRegistry playerRegistry;
	private final Conditions conditions;
	private final ConditionTexts conditionTexts;
	private final TextService texts;
	private final Stores stores;
	private final Writings writings;
	private final Provider<Commands> commands;

	@Override
	protected void configure() {
		bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(reloadableRegistry);

		bind(CommandService.class).toInstance(commandService);
		bind(PlayerRegistry.class).toInstance(playerRegistry);
		bind(Conditions.class).toInstance(conditions);
		bind(ConditionTexts.class).toInstance(conditionTexts);
		bind(TextService.class).toInstance(texts);
		bind(Stores.class).toInstance(stores);
		bind(Writings.class).toInstance(writings);
		bind(Commands.class).toProvider(commands);
	}
}
