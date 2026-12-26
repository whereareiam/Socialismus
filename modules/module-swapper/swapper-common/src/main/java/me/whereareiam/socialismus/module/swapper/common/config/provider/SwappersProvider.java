package me.whereareiam.socialismus.module.swapper.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.config.defaults.SwappersDefaults;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.SwappersConfig;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * The swappers of every file in {@code swappers/}; an empty folder gets the default files.
 */
@Singleton
public class SwappersProvider extends ConfigProvider<List<Swapper>> {
	@Inject
	public SwappersProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath.resolve("swappers"), "", listType(), registry);
	}

	@Override
	protected List<Swapper> load() {
		return ConfigFolder.read(configura(), getPath(), SwappersConfig.class, SwappersDefaults::files).stream()
				.flatMap(file -> file.getSwappers() == null ? Stream.empty() : file.getSwappers().stream())
				.toList();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<Swapper>> listType() {
		return (Class<? extends List<Swapper>>) (Class<?>) List.class;
	}
}
