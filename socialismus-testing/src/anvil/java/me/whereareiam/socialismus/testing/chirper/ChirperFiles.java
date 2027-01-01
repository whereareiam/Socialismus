package me.whereareiam.socialismus.testing.chirper;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Chirper's announcers and announcements, written as plain maps: their displays are Keystone's, whose parts hold
 * Adventure's types, which the journeys' classpath leaves out.
 *
 * <pre>{@code
 * ChirperFiles.announcers(files, ChirperFiles.announcer(2, "news"));
 * ChirperFiles.announcements(files, ChirperFiles.announcement("news", ChirperFiles.everyone(),
 *         ChirperFiles.chat("Server news")));
 * }</pre>
 */
final class ChirperFiles {
	/** Chirper reads every file of these directories; naming the file {@code default} keeps its examples out. */
	private static final String ANNOUNCERS = "modules/chirper/announcers/default.yml";
	private static final String ANNOUNCEMENTS = "modules/chirper/announcements/default.yml";

	private ChirperFiles() {
	}

	/**
	 * Replaces Chirper's announcers with the given ones.
	 */
	@SafeVarargs
	static void announcers(@NotNull ServerFiles files, @NotNull Map<String, Object>... announcers) {
		files.put(ANNOUNCERS, Map.of("announcers", List.of(announcers)));
	}

	/**
	 * Replaces Chirper's announcements with the given ones.
	 */
	@SafeVarargs
	static void announcements(@NotNull ServerFiles files, @NotNull Map<String, Object>... announcements) {
		files.put(ANNOUNCEMENTS, Map.of("announcements", List.of(announcements)));
	}

	/**
	 * Describes an announcer that broadcasts the given announcements one after another, in the order of their
	 * identifiers, from the moment Chirper starts.
	 *
	 * @param interval      seconds between two announcements
	 * @param announcements the identifiers of its announcements
	 */
	@NotNull
	static Map<String, Object> announcer(int interval, @NotNull String... announcements) {
		return Map.of(
				"enabled", true,
				"announcements", List.of(announcements),
				"settings", Map.of("order", "ASCENDING", "minPlayers", 0, "interval", interval, "delay", 0)
		);
	}

	/**
	 * Describes an announcer that looks every second for players who read enough chat since their last announcement.
	 *
	 * @param messages      how many messages they must have read
	 * @param announcements the identifiers of its announcements
	 */
	@NotNull
	static Map<String, Object> patientAnnouncer(int messages, @NotNull String... announcements) {
		Map<String, Object> announcer = new LinkedHashMap<>(announcer(1, announcements));
		announcer.put("requires", List.of(Map.of("chirper:messages", messages)));

		return announcer;
	}

	/**
	 * Describes an announcer that never runs, for journeys that only send announcements by command; Chirper falls
	 * back to its examples when it has no announcer at all.
	 */
	@NotNull
	static Map<String, Object> disabledAnnouncer(@NotNull String... announcements) {
		Map<String, Object> announcer = new LinkedHashMap<>(announcer(3600, announcements));
		announcer.put("enabled", false);

		return announcer;
	}

	/**
	 * Describes an announcement sent at once to every player who meets its conditions.
	 *
	 * @param id       the announcement's identifier
	 * @param requires what a recipient meets
	 * @param parts    the parts of its display, at most one of each kind
	 */
	@SafeVarargs
	@NotNull
	static Map<String, Object> announcement(
			@NotNull String id,
			@NotNull Requirements requires,
			@NotNull Map.Entry<String, Object>... parts
	) {
		Map<String, Object> display = new LinkedHashMap<>();
		for (Map.Entry<String, Object> part : parts)
			display.put(part.getKey(), part.getValue());

		return Map.of(
				"enabled", true,
				"id", id,
				"settings", Map.of("delay", 0, "repeat", true),
				"display", display,
				"requires", requires
		);
	}

	/**
	 * Returns a list every player meets.
	 */
	@NotNull
	static Requirements everyone() {
		return Requirements.none();
	}

	/**
	 * Returns a chat part of the given lines.
	 */
	@NotNull
	static Map.Entry<String, Object> chat(@NotNull String... lines) {
		return Map.entry("chat", String.join("\n", lines));
	}

	/**
	 * Returns a title with a subtitle, its times in ticks.
	 */
	@NotNull
	static Map.Entry<String, Object> title(@NotNull String title, @NotNull String subtitle, int in, int stay, int out) {
		return Map.entry("title", Map.of(
				"title", title,
				"subtitle", subtitle,
				"times", Map.of("in", in, "stay", stay, "out", out)
		));
	}

	/**
	 * Returns an action bar.
	 */
	@NotNull
	static Map.Entry<String, Object> actionBar(@NotNull String text) {
		return Map.entry("actionbar", text);
	}

	/**
	 * Returns a boss bar that empties over the given seconds and then leaves the screen.
	 *
	 * @param color   Adventure's name of its color, such as {@code red}
	 * @param overlay Adventure's name of its overlay, such as {@code progress}
	 */
	@NotNull
	static Map.Entry<String, Object> bossBar(@NotNull String text, @NotNull String color, @NotNull String overlay, int seconds) {
		return Map.entry("bossbar", Map.of(
				"text", text,
				"color", color,
				"overlay", overlay,
				"progress", Map.of("from", 1, "to", 0),
				"seconds", seconds
		));
	}

	/**
	 * Returns a sound.
	 *
	 * @param name the sound's key, such as {@code entity.player.levelup}
	 */
	@NotNull
	static Map.Entry<String, Object> sound(@NotNull String name, float volume, float pitch) {
		return Map.entry("sound", Map.of("name", name, "volume", volume, "pitch", pitch));
	}

	/**
	 * Keeps a part to the players who meet a list, such as {@code only(ServerFiles.permission("vip"), chat("Hi"))}.
	 */
	@NotNull
	static Map.Entry<String, Object> only(@NotNull Requirements requires, @NotNull Map.Entry<String, Object> part) {
		Map<String, Object> written = new LinkedHashMap<>();
		if (part.getValue() instanceof Map<?, ?> fields)
			fields.forEach((field, value) -> written.put((String) field, value));
		else
			written.put("text", part.getValue());
		written.put("requires", requires);

		return Map.entry(part.getKey(), written);
	}
}
