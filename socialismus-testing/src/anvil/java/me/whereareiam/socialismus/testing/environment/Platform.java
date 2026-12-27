package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.api.process.model.Distribution;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * The server software the journeys run on. A run takes one, Paper unless
 * {@code -Psocialismus.journeys.platform=neoforge} names another, and every journey runs on it that applies to it.
 */
public enum Platform {
	/** Paper, with the PAPER jar; versions older than that jar install the BUKKIT jar, as admins of those servers do. */
	PAPER("plugins", "plugins/Socialismus", "world", "world_nether"),
	/** Spigot, with the BUKKIT jar. */
	SPIGOT("plugins", "plugins/Socialismus", "world", "world_nether"),
	/** NeoForge, with the NEOFORGE jar of its Minecraft version and Attache's locator. */
	NEOFORGE("mods", "config/socialismus", "minecraft:overworld", "minecraft:the_nether");

	/** The platform of this run. */
	public static final Platform CURRENT =
			valueOf(System.getProperty("socialismus.journeys.platform", "paper").toUpperCase(Locale.ROOT));

	private final String plugins;
	private final String data;
	private final String overworld;
	private final String nether;

	Platform(String plugins, String data, String overworld, String nether) {
		this.plugins = plugins;
		this.data = data;
		this.overworld = overworld;
		this.nether = nether;
	}

	/**
	 * Returns the name of the jar this run installs, as Socialismus calls it, such as {@code BUKKIT}.
	 */
	@NotNull
	public String jar() {
		return switch (this) {
			case PAPER -> Versions.paperJar() ? "PAPER" : "BUKKIT";
			case SPIGOT -> "BUKKIT";
			case NEOFORGE -> "NEOFORGE";
		};
	}

	/**
	 * Returns the overworld's name in Socialismus's files: Bukkit names it after its folder, NeoForge by its id.
	 */
	@NotNull
	public String overworld() {
		return overworld;
	}

	/**
	 * Returns the nether's name in Socialismus's files, as {@link #overworld()} does.
	 */
	@NotNull
	public String nether() {
		return nether;
	}

	/**
	 * Returns the Anvil artifact of {@link #jar()}; NeoForge has one for each Minecraft version.
	 */
	@NotNull
	String artifact() {
		String jar = jar().toLowerCase(Locale.ROOT);
		return this == NEOFORGE ? jar + "-" + Versions.neoforgeJar() : jar;
	}

	/**
	 * Returns whether a proxy can have servers of this platform as its backends, at the Minecraft version of this run.
	 * NeoForge takes players from Velocity through Proxy Compatible Forge, which does not start on 26.3 yet; see
	 * {@link SocialismusScenarios}.
	 */
	boolean behindProxies() {
		return switch (this) {
			case PAPER -> true;
			case SPIGOT -> false;
			case NEOFORGE -> !Versions.atLeast("26.3");
		};
	}

	/**
	 * Returns the folder a server loads plugins from, relative to its workspace.
	 */
	@NotNull
	String plugins() {
		return plugins;
	}

	/**
	 * Returns Socialismus's data directory, relative to the server's workspace.
	 */
	@NotNull
	String data() {
		return data;
	}

	/**
	 * Describes a server of this platform.
	 *
	 * @param name    the server's process name
	 * @param version a Minecraft version {@link Servers} pins a build of
	 */
	@NotNull
	MinecraftServer.MinecraftServerBuilder server(@NotNull String name, @NotNull String version) {
		String build = Versions.build(this, version);
		MinecraftServer.MinecraftServerBuilder server = MinecraftServer.builder()
				.name(name)
				.platform(name().toLowerCase(Locale.ROOT))
				// Spigot's builds are pinned by the checksum of their jar.
				.distribution(this == SPIGOT ? Distribution.pinned(version, build) : Distribution.remote(version, build))
				.memoryMegabytes(1024)
				.setting("view-distance", "4")
				.setting("simulation-distance", "4")
				// Made at once: a server still busy making its world keeps players waiting while they log in.
				.setting("level-type", "flat")
				// A flat world is full of slimes otherwise.
				.setting("difficulty", "peaceful")
				// Waiting for the disk after each chunk makes a server on a slow disk miss its shutdown timeout.
				.setting("sync-chunk-writes", "false")
				// Simulated players do not fall, so one teleported into the air would be kicked for flying.
				.setting("allow-flight", "true");

		return this == NEOFORGE ? server.memoryMegabytes(1536) : server;
	}
}
