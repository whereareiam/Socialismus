package me.whereareiam.socialismus.module.warden.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.module.warden.api.OffenceService;
import me.whereareiam.socialismus.module.warden.api.RuleFiles;
import me.whereareiam.socialismus.module.warden.api.check.Checks;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.api.text.GeneratedWardenMessages;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import me.whereareiam.socialismus.module.warden.common.check.DefaultChecks;
import me.whereareiam.socialismus.module.warden.common.config.provider.DictionariesProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.RulesProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.WardenCommandsProvider;
import me.whereareiam.socialismus.module.warden.common.config.provider.WardenSettingsProvider;
import me.whereareiam.socialismus.module.warden.common.offence.DefaultOffenceService;
import me.whereareiam.socialismus.module.warden.common.rule.DefaultRuleFiles;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

/**
 * Binds Warden's documents and services.
 */
@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		bind(Path.class).annotatedWith(Names.named("workingPath")).toInstance(workingPath);
		bind(Clock.class).toInstance(Clock.systemUTC());
		bind(Configura.class).toProvider((Provider<Configura>) Config::configured);

		bind(WardenMessages.class).toInstance(new GeneratedWardenMessages());

		bind(WardenSettingsProvider.class).asEagerSingleton();
		bind(WardenSettings.class).toProvider(WardenSettingsProvider.class);

		bind(WardenCommandsProvider.class).asEagerSingleton();
		bind(WardenCommands.class).toProvider(WardenCommandsProvider.class);

		bind(DictionariesProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<WrittenDictionary>>() {}).toProvider(DictionariesProvider.class);

		bind(RulesProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<WardenRule>>() {}).toProvider(RulesProvider.class);

		bind(Checks.class).to(DefaultChecks.class);
		bind(RuleFiles.class).to(DefaultRuleFiles.class);
		bind(OffenceService.class).to(DefaultOffenceService.class);
	}
}
