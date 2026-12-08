package me.whereareiam.socialismus.platform.bukkit;

import com.google.inject.Injector;
import me.whereareiam.attache.platform.bukkit.BukkitLibraryManager;
import me.whereareiam.attache.platform.bukkit.nested.BukkitEntry;
import me.whereareiam.attache.type.VerbosityMode;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.common.Socialismus;
import me.whereareiam.socialismus.platform.bukkit.common.BukkitCommonConfiguration;
import me.whereareiam.socialismus.platform.bukkit.common.BukkitIntegrityChecker;
import me.whereareiam.socialismus.platform.bukkit.common.BukkitLoggingHelper;
import me.whereareiam.socialismus.platform.bukkit.common.BukkitModuleDependencyListener;
import me.whereareiam.socialismus.platform.common.PlatformInjector;
import me.whereareiam.socialismus.type.PluginType;
import me.whereareiam.socialismus.type.Version;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * Starts Socialismus on Bukkit, from Attache's launcher, which Bukkit loads as the plugin. The launcher downgrades
 * these classes and their libraries together where the server's Java is older than they are built for.
 */
@SuppressWarnings("unused")
public final class BukkitSocialismus implements BukkitEntry {
	private JavaPlugin plugin;
	private Injector injector;

	@Override
	public void load(@NotNull JavaPlugin plugin, @NotNull BukkitLibraryManager libraryManager) {
		this.plugin = plugin;
		PluginType.setPluginType(PluginType.BUKKIT);
		BukkitLoggingHelper.setLogger(plugin.getLogger());
		Constants.SERVER_VERSION = Version.of(Bukkit.getBukkitVersion());
		// The game version leads Bukkit's version, such as 1.21.4-R0.1-SNAPSHOT or 26.1.2.build.74.
		Constants.PLATFORM_VERSION = Bukkit.getBukkitVersion().replaceFirst("^([0-9]+(?:\\.[0-9]+)*).*$", "$1");

		if (BukkitIntegrityChecker.checkIntegrity(plugin.getLogger())) {
			plugin.getPluginLoader().disablePlugin(plugin);
			return;
		}

		libraryManager.setVerbosityMode(VerbosityMode.SUMMARY);
		libraryManager.addMavenCentral();
		libraryManager.addRepository("https://registry.whereareiam.me/maven/packages");
		libraryManager.loadDescriptors();

		injector = PlatformInjector.create(plugin.getDataFolder().toPath(), libraryManager,
				new BukkitInjectorConfiguration(plugin), new BukkitCommonConfiguration(plugin));
	}

	@Override
	public void enable() {
		if (injector == null) return;

		injector.getInstance(Socialismus.class).start();
		Bukkit.getPluginManager().registerEvents(injector.getInstance(BukkitModuleDependencyListener.class), plugin);
	}

	@Override
	public void disable() {
		if (injector == null) return;

		injector.getInstance(Socialismus.class).stop();
	}
}
