package me.whereareiam.socialismus.module.swapper.common.swapping;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Finds what swappers swap in a text: written texts as they stand, as words of their own where they start or end with
 * a letter or digit, and patterns. Made once for the swappers of a server and used for every text.
 */
public final class SwapMatcher {
	private static final Comparator<Match> LONGEST_FIRST = Comparator.comparingInt(Match::end).reversed();

	private final Map<Integer, List<Written>> written = new HashMap<>();
	private final List<Regex> patterns = new ArrayList<>();

	/**
	 * Makes a matcher; a swap without a content and a pattern that is no regular expression are logged and left out.
	 *
	 * @param swappers the swappers, those standing first winning over later ones that match as much
	 */
	public SwapMatcher(@NotNull List<Swapper> swappers) {
		for (Swapper swapper : swappers) {
			if (swapper.getSwaps() == null) continue;

			for (Swap swap : swapper.getSwaps()) add(swapper, swap);
		}
	}

	/**
	 * Finds what is swapped where a text goes on.
	 *
	 * @param text the text
	 * @param from where the match starts
	 * @return the matches, the longest first
	 */
	public @NotNull List<Match> at(@NotNull String text, int from) {
		List<Match> matches = new ArrayList<>();
		for (Written each : written.getOrDefault(text.codePointAt(from), List.of()))
			if (stands(text, from, each.form())) matches.add(new Match(each.swapper(), each.swap(), from, from + each.form().length()));

		for (Regex each : patterns) {
			// The expression may look at what stands before, such as with a word boundary, although it starts here.
			Matcher matcher = each.pattern().matcher(text)
					.useAnchoringBounds(false)
					.useTransparentBounds(true)
					.region(from, text.length());
			if (matcher.lookingAt() && matcher.end() > from) matches.add(new Match(each.swapper(), each.swap(), from, matcher.end()));
		}
		matches.sort(LONGEST_FIRST);

		return matches;
	}

	private void add(Swapper swapper, Swap swap) {
		if (swap.getContent() == null || swap.getContent().isEmpty()) {
			Logger.warn("A swap of the swapper %s has no content and is left out: %s", swapper.getId(), swap.shownForms());
			return;
		}
		if (swap.getWritten() != null) swap.getWritten().stream()
				.filter(form -> form != null && !form.isBlank())
				.forEach(form -> written.computeIfAbsent(form.codePointAt(0), start -> new ArrayList<>()).add(new Written(swapper, swap, form)));
		if (swap.getPattern() == null || swap.getPattern().isEmpty()) return;

		try {
			patterns.add(new Regex(swapper, swap, Pattern.compile(swap.getPattern())));
		} catch (PatternSyntaxException invalid) {
			Logger.warn("The pattern %s of the swapper %s is left out, as it is no regular expression: %s", swap.getPattern(), swapper.getId(), invalid.getDescription());
		}
	}

	private static boolean stands(String text, int from, String form) {
		int end = from + form.length();
		if (!text.startsWith(form, from)) return false;
		if (from > 0 && Character.isLetterOrDigit(form.codePointAt(0)) && Character.isLetterOrDigit(text.codePointBefore(from))) return false;

		return end == text.length()
				|| !Character.isLetterOrDigit(form.codePointBefore(form.length()))
				|| !Character.isLetterOrDigit(text.codePointAt(end));
	}

	/**
	 * A part of a text that a swap matches.
	 *
	 * @param swapper the swapper of the swap
	 * @param swap    the swap
	 * @param start   where the part starts
	 * @param end     where it ends, exclusive
	 */
	public record Match(@NotNull Swapper swapper, @NotNull Swap swap, int start, int end) {
	}

	private record Written(Swapper swapper, Swap swap, String form) {
	}

	private record Regex(Swapper swapper, Swap swap, Pattern pattern) {
	}
}
