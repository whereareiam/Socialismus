package me.whereareiam.socialismus.testing.environment;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.anvil.api.process.model.Distribution;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * The Minecraft and Velocity versions a run of the journeys starts its networks at. The newest are the default;
 * the compatibility workflow runs suites at older ones with {@code -Psocialismus.journeys.minecraft=1.16.5} and
 * {@code -Psocialismus.journeys.velocity=4.0.0}. {@link Servers} pins their builds, and Anvil picks the Java each
 * version needs.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Versions {
	/** The Minecraft version of every server. */
	public static final String MINECRAFT = System.getProperty("socialismus.journeys.minecraft", Servers.PINNED.getMinecraft());
	/** The version of every Velocity proxy. */
	public static final String VELOCITY = System.getProperty("socialismus.journeys.velocity", Servers.PINNED.getVelocity().getNewest());
	/**
	 * The first Minecraft version the PAPER jar and the bundle run on, the first whose Paper ships the Adventure 4.25
	 * that Semantica's Adventure format needs. Anvil's players speak no 1.21.10, so 1.21.11 is the oldest the journeys
	 * run them at.
	 */
	public static final String PAPER_JAR = "1.21.10";

	/**
	 * Returns whether Paper servers of this run install the PAPER jar; older ones install the BUKKIT jar, as admins of
	 * those servers do.
	 */
	public static boolean paperJar() {
		return atLeast(PAPER_JAR);
	}

	/**
	 * Returns whether the servers of this run are at least the given Minecraft version.
	 *
	 * @param version a Minecraft version, such as {@code 1.19.4}
	 */
	public static boolean atLeast(@NotNull String version) {
		return compare(MINECRAFT, version) >= 0;
	}

	/**
	 * Returns the pinned build of a platform's server at a Minecraft version.
	 */
	@NotNull
	static String build(@NotNull Platform platform, @NotNull String version) {
		return known(Servers.PINNED.of(platform).getBuilds(), platform.name(), version);
	}

	/**
	 * Returns the version the NEOFORGE jar of this run's servers is named after: a jar built for 26.1 runs on 26.1.2 as
	 * well, while each 1.21 version has a jar of its own.
	 */
	@NotNull
	static String neoforgeJar() {
		if (MINECRAFT.startsWith("1.")) return MINECRAFT;

		String[] numbers = MINECRAFT.split("\\.");
		return numbers[0] + "." + numbers[1];
	}

	@NotNull
	static Distribution velocity(@NotNull String version) {
		return Distribution.remote(version, known(Servers.PINNED.getVelocity().getBuilds(), "Velocity", version));
	}

	private static String known(Map<String, String> builds, String platform, String version) {
		String build = builds.get(version);
		if (build == null)
			throw new IllegalArgumentException("The journeys pin no " + platform + " build of " + version + "; known: " + builds.keySet());

		return build;
	}

	/**
	 * Compares two versions number by number, so 1.21.11 is newer than 1.21.4 and 26.1 newer than both.
	 */
	static int compare(@NotNull String left, @NotNull String right) {
		String[] a = left.split("\\.");
		String[] b = right.split("\\.");
		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			int difference = Integer.compare(i < a.length ? Integer.parseInt(a[i]) : 0, i < b.length ? Integer.parseInt(b[i]) : 0);
			if (difference != 0) return difference;
		}

		return 0;
	}
}
