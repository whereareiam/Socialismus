package me.whereareiam.socialismus.module.warden.common.check;

import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionary;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * {@code links: { except: [websites] }}: finds web and server addresses, except those a dictionary lists.
 */
public final class LinksCheck implements Check<LinksCheck.Settings> {
	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public boolean isCensoring() {
		return true;
	}

	@Override
	public @NotNull Detector prepare(@NotNull Settings settings, @NotNull Dictionaries dictionaries) {
		List<Dictionary> allowed = settings.except() == null ? List.of() : settings.except().stream().map(dictionaries::get).toList();

		return writing -> {
			String text = writing.text();

			return Detection.of(Addresses.find(text).stream()
					.filter(part -> allowed.stream().noneMatch(dictionary -> dictionary.lists(text.substring(part.start(), part.end()))))
					.map(part -> new Detection.Part(part.start(), part.end()))
					.toList());
		};
	}

	/**
	 * The check's settings.
	 *
	 * @param except the ids of dictionaries of allowed websites; none when left out
	 */
	public record Settings(@Nullable List<String> except) {
	}
}
