package me.whereareiam.socialismus.module.chatter.common;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.chatter.api.AnswerFiles;
import me.whereareiam.socialismus.module.chatter.api.ChatterService;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import me.whereareiam.socialismus.module.chatter.api.text.ChatterMessages;
import me.whereareiam.socialismus.module.chatter.api.text.GeneratedChatterMessages;
import me.whereareiam.socialismus.module.chatter.common.answer.DefaultAnswerSources;
import me.whereareiam.socialismus.module.chatter.common.config.provider.AnswersProvider;
import me.whereareiam.socialismus.module.chatter.common.config.provider.ChatterCommandsProvider;
import me.whereareiam.socialismus.module.chatter.common.config.provider.ChatterSettingsProvider;
import me.whereareiam.socialismus.module.chatter.common.rule.DefaultAnswerFiles;

import java.nio.file.Path;
import java.util.List;

/**
 * Binds Chatter's documents and services.
 */
@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		bind(Path.class).annotatedWith(Names.named("workingPath")).toInstance(workingPath);

		bind(ChatterMessages.class).toInstance(new GeneratedChatterMessages());

		bind(ChatterSettingsProvider.class).asEagerSingleton();
		bind(ChatterSettings.class).toProvider(ChatterSettingsProvider.class);

		bind(ChatterCommandsProvider.class).asEagerSingleton();
		bind(ChatterCommands.class).toProvider(ChatterCommandsProvider.class);

		bind(AnswersProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<AnswerRule>>() {}).toProvider(AnswersProvider.class);

		bind(AnswerSources.class).to(DefaultAnswerSources.class);
		bind(AnswerFiles.class).to(DefaultAnswerFiles.class);
		bind(ChatterService.class).to(DefaultChatterService.class);
	}
}
