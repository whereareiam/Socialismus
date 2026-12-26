package me.whereareiam.socialismus.module.swapper.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.common.config.defaults.CatalogsDefaults;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.CatalogsConfig;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * The catalogs of every file in {@code catalogs/}; an empty folder gets the default files.
 */
@Singleton
public class CatalogsProvider extends ConfigProvider<List<Catalog>> {
	@Inject
	public CatalogsProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath.resolve("catalogs"), "", listType(), registry);
	}

	@Override
	protected List<Catalog> load() {
		return ConfigFolder.read(configura(), getPath(), CatalogsConfig.class, CatalogsDefaults::files).stream()
				.flatMap(file -> file.getCatalogs() == null ? Stream.empty() : file.getCatalogs().stream())
				.toList();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<Catalog>> listType() {
		return (Class<? extends List<Catalog>>) (Class<?>) List.class;
	}
}
