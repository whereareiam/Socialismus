package me.whereareiam.socialismus.module.colorizer.common;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.colorizer.api.ColorizerService;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.api.text.GeneratedColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.ColorizerCommandsProvider;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.ColorizerSettingsProvider;
import me.whereareiam.socialismus.module.colorizer.common.config.provider.PalettesProvider;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;

import java.nio.file.Path;
import java.util.List;

/**
 * Binds Colorizer's documents and services.
 */
@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		bind(Path.class).annotatedWith(Names.named("workingPath")).toInstance(workingPath);
		bind(ColorizerMessages.class).toInstance(new GeneratedColorizerMessages());

		bind(ColorizerSettingsProvider.class).asEagerSingleton();
		bind(ColorizerSettings.class).toProvider(ColorizerSettingsProvider.class);
		bind(ColorizerCommandsProvider.class).asEagerSingleton();
		bind(ColorizerCommands.class).toProvider(ColorizerCommandsProvider.class);
		bind(PalettesProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<Palette>>() {}).toProvider(PalettesProvider.class);

		bind(ColorizerService.class).to(DefaultColorizerService.class);
	}
}
