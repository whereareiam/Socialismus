package me.whereareiam.socialismus.testing.environment;

import lombok.Data;
import me.whereareiam.configura.Config;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The servers the journeys can run on: {@code servers.json} pins a build of each version and names the suites each
 * platform has journeys in. The build reads it to refuse a server nobody pinned, and the workflows to split the
 * journeys into jobs.
 */
@Data
final class Servers {
	/** The servers {@code servers.json} names. */
	static final Servers PINNED = read();

	/** The newest Minecraft version, which a run takes when it names none. */
	private String minecraft;
	/** The platforms by their name in lower case. */
	private Map<String, Runs> platforms = new HashMap<>();
	private Proxies velocity;

	/**
	 * Returns the pinned servers of a platform.
	 */
	@NotNull
	Runs of(@NotNull Platform platform) {
		return platforms.get(platform.name().toLowerCase(Locale.ROOT));
	}

	private static Servers read() {
		try (InputStream file = Servers.class.getResourceAsStream("/servers.json")) {
			if (file == null) throw new IllegalStateException("The journeys' resources have no servers.json");

			return Config.json().read(file, Servers.class);
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not read servers.json", failure);
		}
	}

	/**
	 * What runs on one platform.
	 */
	@Data
	static final class Runs {
		/** The suites that have a journey for the platform. */
		private List<String> suites = new ArrayList<>();
		/** The suites every pull request runs, when those are not all of them. */
		private List<String> checks = new ArrayList<>();
		/** The Minecraft version before which the servers are so slow that two jobs share the compatibility journeys. */
		private String splitBefore = "";
		/** The pinned build of each Minecraft version. */
		private Map<String, String> builds = new HashMap<>();
	}

	/**
	 * The proxies in front of the servers.
	 */
	@Data
	static final class Proxies {
		private String newest;
		/** The pinned build of each Velocity version. */
		private Map<String, String> builds = new HashMap<>();
		/** The newest Minecraft version an older Velocity speaks. */
		private Map<String, String> minecraft = new HashMap<>();
	}
}
