package me.whereareiam.socialismus.module.warden.common.reaction;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.check.Detection;
import me.whereareiam.socialismus.writing.ContentEdits;
import me.whereareiam.socialismus.writing.Writing;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Replaces the parts of a text that break rules.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Censor {
	/**
	 * Replaces parts of a text.
	 *
	 * @param writing the text
	 * @param parts   the parts, in any order; those that overlap become one
	 * @param mask    what takes the place of a part that names nothing itself
	 * @return whether it could; a part a client words itself, such as an item's name, cannot be replaced, and then
	 * nothing is
	 */
	static boolean apply(@NotNull Writing writing, @NotNull List<Detection.Part> parts, @NotNull String mask) {
		List<Detection.Part> merged = merged(parts, mask);
		if (!merged.stream().allMatch(part -> writing.isChangeable(part.start(), part.end()))) return false;

		writing.replace(merged.stream()
				.map(part -> new ContentEdits.Edit(part.start(), part.end(), Component.text(part.instead() == null ? mask : part.instead())))
				.toList());

		return true;
	}

	private static List<Detection.Part> merged(List<Detection.Part> parts, String mask) {
		List<Detection.Part> merged = new ArrayList<>();
		for (Detection.Part part : parts.stream().sorted(Comparator.comparingInt(Detection.Part::start)).toList()) {
			Detection.Part last = merged.isEmpty() ? null : merged.getLast();
			if (last == null || last.end() <= part.start()) {
				merged.add(part);
				continue;
			}

			merged.set(merged.size() - 1, new Detection.Part(last.start(), Math.max(last.end(), part.end()), mask));
		}

		return merged;
	}
}
