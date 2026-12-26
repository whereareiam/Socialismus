package me.whereareiam.socialismus.module.colorizer.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.common.config.defaults.PalettesDefaults;
import me.whereareiam.socialismus.module.colorizer.common.config.dynamic.PalettesConfig;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * The palettes of every file in {@code palettes/}; an empty folder gets {@code colors} and {@code gradients}.
 */
@Singleton
public class PalettesProvider extends ConfigProvider<List<Palette>> {
	@Inject
	public PalettesProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath.resolve("palettes"), "", listType(), registry);
	}

	@Override
	protected List<Palette> load() {
		return ConfigFolder.read(configura(), getPath(), PalettesConfig.class, PalettesDefaults::files).stream()
				.flatMap(file -> file.getPalettes() == null ? Stream.empty() : file.getPalettes().stream())
				.toList();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<Palette>> listType() {
		return (Class<? extends List<Palette>>) (Class<?>) List.class;
	}
}
