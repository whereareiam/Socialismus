package me.whereareiam.socialismus.module.warden.common.check.spam;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Clock;
import java.time.Duration;

/**
 * {@code flood: { messages: 5, within: 5s }}: finds a player's fifth text within five seconds and those after it. Texts
 * that were refused count too, so a player who goes on writes nothing until they slow down.
 */
@RequiredArgsConstructor
public final class FloodCheck implements Check<FloodCheck.Settings> {
	private final Clock clock;

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Detector prepare(@NotNull Settings settings, @NotNull Dictionaries dictionaries) {
		if (settings.messages() < 2 || settings.within() == null || !settings.within().isPositive())
			throw new IllegalArgumentException("flood needs messages, at least 2, and within, such as 5s");

		Window window = new Window(clock, settings.within());

		return writing -> window.count(writing.sender().getUniqueId(), 0) >= settings.messages() ? Detection.found() : Detection.none();
	}

	/**
	 * The check's settings.
	 *
	 * @param messages which text breaks the rule, counted within the time
	 * @param within   the time
	 */
	public record Settings(int messages, @Nullable Duration within) {
	}
}
