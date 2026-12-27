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
import org.jetbrains.annotations.NotNull;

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

	/**
	 * Adds a file of rules, unless there is one of that name, and reads the folder again.
	 *
	 * @param name  the file's name without its ending
	 * @param rules its rules
	 * @return whether it was written
	 */
	public boolean add(@NotNull String name, @NotNull List<WardenRule> rules) {
		if (!ConfigFolder.add(configura(), getPath(), name, new RulesConfig(rules))) return false;

		reload();
		return true;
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
