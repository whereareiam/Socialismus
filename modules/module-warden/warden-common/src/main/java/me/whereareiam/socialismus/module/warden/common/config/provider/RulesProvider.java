package me.whereareiam.socialismus.module.warden.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.common.config.RulesConfig;
import me.whereareiam.socialismus.module.warden.common.config.defaults.RulesDefaults;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * The rules of every file in {@code rules/}; an empty folder gets {@code language}, {@code links} and {@code spam}.
 */
@Singleton
public class RulesProvider extends ConfigProvider<List<WardenRule>> {
	@Inject
	public RulesProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath, "rules", listType(), registry);
	}

	@Override
	protected List<WardenRule> load() {
		return ConfigFolder.read(configura(), getPath(), RulesConfig.class, RulesDefaults::files)
				.stream()
				.flatMap(file -> file.getRules() == null ? Stream.empty() : file.getRules().stream())
				.toList();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<WardenRule>> listType() {
		return (Class<? extends List<WardenRule>>) (Class<?>) List.class;
	}
}
