package me.whereareiam.socialismus.integration.statistics;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.model.ExtensionDescriptor;
import me.whereareiam.chassis.model.InstalledExtension;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.socialismus.module.ModuleClasses;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Tells Socialismus's own modules from third-party ones.
 * <p>
 * Statistics name only Socialismus's modules and count every other one as {@code custom}: what a server runs beside
 * them is its own business. Errors are only reported from Socialismus's modules, whose code Socialismus owns.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class OfficialModules {
	/** Sent in place of a third-party name. */
	public static final String CUSTOM = "custom";

	static final Set<String> IDS = Set.of(
			"bubbler",
			"chatter",
			"chirper",
			"colorizer",
			"dialogue",
			"essentials",
			"mentionator",
			"roomster",
			"socialismus-channelizer",
			"socialismus-database",
			"socialismus-link",
			"socialismus-network",
			"socialismus-redis",
			"swapper",
			"warden"
	);
	private static final String PACKAGE = "me.whereareiam.socialismus.module.";

	private final @NotNull Provider<Extensions> modules;
	private final @NotNull ModuleClasses classes;

	/**
	 * Returns the names of the modules that run.
	 *
	 * @return the names of Socialismus's own, and {@link #CUSTOM} once when any other runs
	 */
	public @NotNull List<String> names() {
		return running()
				.map(module -> isOfficial(module) ? module.getName() : CUSTOM)
				.distinct()
				.toList();
	}

	/**
	 * Returns the class loaders of Socialismus's own modules that run.
	 *
	 * @return their class loaders
	 */
	public @NotNull List<ClassLoader> classLoaders() {
		return running()
				.filter(OfficialModules::isOfficial)
				.map(module -> classes.main(module.getId()))
				.flatMap(Optional::stream)
				.<ClassLoader>map(Class::getClassLoader)
				.toList();
	}

	private @NotNull Stream<ExtensionDescriptor> running() {
		return modules.get().list().stream()
				.filter(module -> module.getState() == ExtensionState.ENABLED && module.getDescriptor() != null)
				.map(InstalledExtension::getDescriptor);
	}

	private static boolean isOfficial(@NotNull ExtensionDescriptor module) {
		return IDS.contains(module.getId()) && module.getMain().startsWith(PACKAGE);
	}
}
