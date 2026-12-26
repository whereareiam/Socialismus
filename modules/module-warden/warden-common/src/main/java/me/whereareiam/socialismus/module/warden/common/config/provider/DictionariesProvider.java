package me.whereareiam.socialismus.module.warden.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.common.config.defaults.DictionariesDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;

/**
 * The dictionaries of {@code dictionaries/}, one a file; an empty folder gets {@code insults}, {@code slurs},
 * {@code harmless} and {@code websites}.
 */
@Singleton
public class DictionariesProvider extends ConfigProvider<List<WrittenDictionary>> {
	@Inject
	public DictionariesProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath, "dictionaries", listType(), registry);
	}

	@Override
	protected List<WrittenDictionary> load() {
		return ConfigFolder.read(configura(), getPath(), WrittenDictionary.class, DictionariesDefaults::files);
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<WrittenDictionary>> listType() {
		return (Class<? extends List<WrittenDictionary>>) (Class<?>) List.class;
	}
}
