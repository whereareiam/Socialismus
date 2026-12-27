package me.whereareiam.socialismus.common.spy;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What one member of staff watches, as it is stored.
 *
 * @param subjects the parts they watch by the subject's id, none for all of it
 */
public record Watched(@NotNull Map<String, List<String>> subjects) {
	static final Watched NOTHING = new Watched(Map.of());

	boolean watches(String subject) {
		return subjects.containsKey(subject);
	}

	boolean watches(String subject, @Nullable String detail) {
		List<String> watched = subjects.get(subject);
		if (watched == null) return false;

		return detail == null ? watched.isEmpty() : contains(watched, detail);
	}

	boolean sees(String subject, Collection<String> details) {
		List<String> watched = subjects.get(subject);
		if (watched == null) return false;

		return watched.isEmpty() || details.stream().anyMatch(detail -> contains(watched, detail));
	}

	Watched with(String subject, List<String> details) {
		Map<String, List<String>> changed = new TreeMap<>(subjects);
		changed.put(subject, List.copyOf(details));

		return new Watched(changed);
	}

	Watched without(String subject) {
		Map<String, List<String>> changed = new TreeMap<>(subjects);
		changed.remove(subject);

		return new Watched(changed);
	}

	private static boolean contains(List<String> watched, String detail) {
		return watched.stream().anyMatch(detail::equalsIgnoreCase);
	}
}
