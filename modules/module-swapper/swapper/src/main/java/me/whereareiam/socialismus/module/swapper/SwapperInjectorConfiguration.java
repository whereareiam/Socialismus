package me.whereareiam.socialismus.module.swapper;

import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;

/**
 * Hands Swapper's injector the services of Socialismus it uses.
 */
@RequiredArgsConstructor
public class SwapperInjectorConfiguration extends AbstractModule {
	private final Registry<Reloadable> reloadableRegistry;
	private final CommandService commandService;
	private final Conditions conditions;
	private final ConditionTexts conditionTexts;
	private final TextService texts;
	private final Provider<Commands> commands;

	@Override
	protected void configure() {
		bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(reloadableRegistry);
		bind(CommandService.class).toInstance(commandService);
		bind(Conditions.class).toInstance(conditions);
		bind(ConditionTexts.class).toInstance(conditionTexts);
		bind(TextService.class).toInstance(texts);
		bind(Commands.class).toProvider(commands);
	}
}
