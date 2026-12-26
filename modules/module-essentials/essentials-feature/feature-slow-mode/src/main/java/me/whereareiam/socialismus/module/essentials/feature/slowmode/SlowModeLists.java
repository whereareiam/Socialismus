package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.configura.Config;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.common.feature.SenderList;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettings;
import me.whereareiam.socialismus.service.condition.ConditionTexts;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The bound lists of the slow mode's file, of one reading of it. Each time players wait in a slow chat has a list of
 * one {@code cooldown}, Socialismus's own condition, bound when it is first needed; the lists of a chat share one key.
 */
final class SlowModeLists implements AutoCloseable {
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final List<Other> durations = new ArrayList<>();
	private final Map<String, Slowed> chats = new HashMap<>();
	private final SenderList bypass;

	/**
	 * Binds the lists of the file.
	 *
	 * @throws me.whereareiam.conditia.exception.ConditionException when one cannot be bound
	 */
	SlowModeLists(Conditions conditions, ConditionTexts texts, SlowModeSettings settings) {
		this.conditions = conditions;
		this.texts = texts;
		try {
			// Finds a time that is not positive now, not when the first chat is slowed down.
			cooldown("slow-mode.duration", "slow-mode", settings.getDuration()).close();
			for (SlowModeSettings.Other other : settings.getDurations()) bind("slow-mode.durations[" + durations.size() + "]", other);
			this.bypass = SenderList.bind(conditions, texts, "slow-mode.bypass", settings.getBypass());
		} catch (RuntimeException exception) {
			durations.forEach(other -> other.when().close());
			throw exception;
		}
	}

	private void bind(String path, SlowModeSettings.Other other) {
		cooldown(path + ".duration", "slow-mode", other.getDuration()).close();
		durations.add(new Other(SenderList.bind(conditions, texts, path + ".when", other.getWhen()), other.getDuration()));
	}

	boolean spares(SocialismusPlayer player) {
		return bypass.spares(player);
	}

	/**
	 * Checks whether a player may write in a slow chat; a passed verdict starts their wait once it is recorded.
	 */
	synchronized Verdict check(String chat, Duration duration, SocialismusPlayer player) {
		Slowed slowed = chats.get(chat);
		if (slowed == null || !slowed.duration().equals(duration)) {
			if (slowed != null) slowed.close();
			slowed = new Slowed(duration, new HashMap<>());
			chats.put(chat, slowed);
		}

		return slowed.lists()
				.computeIfAbsent(durationOf(player, duration), wait -> cooldown("slow-mode." + chat, "slow-mode." + chat, wait))
				.check(player);
	}

	// The last time whose list the player meets, or else the chat's.
	private Duration durationOf(SocialismusPlayer player, Duration duration) {
		for (int index = durations.size() - 1; index >= 0; index--) {
			Other other = durations.get(index);
			if (other.when().check(player).passed()) return other.duration();
		}

		return duration;
	}

	@Override
	public synchronized void close() {
		chats.values().forEach(Slowed::close);
		chats.clear();
		durations.forEach(other -> other.when().close());
		bypass.close();
	}

	// Written as a file would, then read by Configura: building the lines would name map types Java 11 lacks.
	private SenderList cooldown(String path, String key, Duration duration) {
		Map<String, Object> cooldown = new LinkedHashMap<>();
		cooldown.put("duration", duration);
		cooldown.put("key", "essentials-" + key);
		Requirements list = Config.configured().mapper().convertValue(List.of(Map.of("cooldown", cooldown)), Requirements.class);

		return SenderList.bind(conditions, texts, path, list);
	}

	private record Other(SenderList when, Duration duration) {
	}

	private record Slowed(Duration duration, Map<Duration, SenderList> lists) {
		void close() {
			lists.values().forEach(SenderList::close);
		}
	}
}
