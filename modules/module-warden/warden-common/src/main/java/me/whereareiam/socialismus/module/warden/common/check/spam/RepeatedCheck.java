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
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * {@code repeated: { times: 3, within: 1m }}: finds a text a player writes the third time within a minute, and every
 * time after. Case, spaces and punctuation make no difference.
 */
@RequiredArgsConstructor
public final class RepeatedCheck implements Check<RepeatedCheck.Settings> {
	private static final Pattern SIGNS = Pattern.compile("[^\\p{L}\\p{N}]+");

	private final Clock clock;

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Detector prepare(@NotNull Settings settings, @NotNull Dictionaries dictionaries) {
		if (settings.times() < 2 || settings.within() == null || !settings.within().isPositive())
			throw new IllegalArgumentException("repeated needs times, at least 2, and within, such as 1m");

		Window window = new Window(clock, settings.within());

		return writing -> window.count(writing.sender().getUniqueId(), essence(writing.text())) >= settings.times()
				? Detection.found()
				: Detection.none();
	}

	private static int essence(String text) {
		String letters = SIGNS.matcher(text.toLowerCase(Locale.ROOT)).replaceAll("");

		// A text of signs alone, such as :), is compared as it is.
		return letters.isEmpty() ? text.strip().hashCode() : letters.hashCode();
	}

	/**
	 * The check's settings.
	 *
	 * @param times  which writing of the same text breaks the rule, counted within the time
	 * @param within the time
	 */
	public record Settings(int times, @Nullable Duration within) {
	}
}
