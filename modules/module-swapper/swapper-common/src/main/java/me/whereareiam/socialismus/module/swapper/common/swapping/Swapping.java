package me.whereareiam.socialismus.module.swapper.common.swapping;

import lombok.Getter;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperSet;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * What is swapped in one text: from its start on, the longest match whose swapper the writer may use. What was
 * swapped is not looked at again. Where the writer may use none, the longest match stays as typed.
 */
public final class Swapping {
	private final SwapperSet swappers;
	private final SocialismusPlayer writer;
	private final String text;
	private final Changeable changeable;
	private final Map<Swapper, Verdict> verdicts = new IdentityHashMap<>();
	private final Map<Swapper, String> refused = new IdentityHashMap<>();

	/**
	 * The parts to swap, in the order of the text.
	 */
	@Getter
	private final List<SwapMatcher.Match> matches = new ArrayList<>();

	private Swapping(SwapperSet swappers, SocialismusPlayer writer, String text, Changeable changeable) {
		this.swappers = swappers;
		this.writer = writer;
		this.text = text;
		this.changeable = changeable;
	}

	/**
	 * Finds what to swap in a text.
	 *
	 * @param swappers   the swappers
	 * @param writer     the player who wrote the text
	 * @param text       the text
	 * @param changeable tells which parts may be swapped
	 * @return what to swap
	 */
	public static @NotNull Swapping of(@NotNull SwapperSet swappers, @NotNull SocialismusPlayer writer, @NotNull String text, @NotNull Changeable changeable) {
		Swapping swapping = new Swapping(swappers, writer, text, changeable);
		int at = 0;
		while (at < text.length()) at = swapping.take(at);

		return swapping;
	}

	/**
	 * Returns the swappers used, each once.
	 *
	 * @return the swappers
	 */
	public @NotNull List<Swapper> used() {
		return matches.stream().map(SwapMatcher.Match::swapper).distinct().toList();
	}

	/**
	 * Returns why the writer may use a swapper, with what its conditions record once the text was sent.
	 *
	 * @param swapper a {@linkplain #used() used} swapper
	 * @return the verdict
	 */
	public @NotNull Verdict verdict(@NotNull Swapper swapper) {
		return verdicts.get(swapper);
	}

	/**
	 * Returns what the writer may not use, each swapper once.
	 *
	 * @return the refusals
	 */
	public @NotNull List<Refusal> refusals() {
		List<Refusal> refusals = new ArrayList<>();
		refused.forEach((swapper, typed) -> {
			if (verdicts.get(swapper) instanceof Verdict.Failed failed) refusals.add(new Refusal(typed, failed));
		});

		return refusals;
	}

	// Takes the match that starts here, if any, and returns where the text goes on.
	private int take(int at) {
		List<SwapMatcher.Match> found = swappers.matcher().at(text, at).stream()
				.filter(match -> changeable.test(match.start(), match.end()))
				.toList();
		if (found.isEmpty()) return at + Character.charCount(text.codePointAt(at));

		for (SwapMatcher.Match match : found) {
			if (!verdicts.computeIfAbsent(match.swapper(), swapper -> swappers.uses(swapper, writer)).passed()) continue;

			matches.add(match);
			return match.end();
		}
		SwapMatcher.Match longest = found.getFirst();
		refused.putIfAbsent(longest.swapper(), text.substring(longest.start(), longest.end()));

		return longest.end();
	}

	/**
	 * Tells which parts of a text may be swapped.
	 */
	@FunctionalInterface
	public interface Changeable {
		/**
		 * Returns whether a part may be swapped.
		 *
		 * @param start where it starts
		 * @param end   where it ends, exclusive
		 * @return whether it may
		 */
		boolean test(int start, int end);
	}

	/**
	 * Something the writer may not use.
	 *
	 * @param typed   what they typed
	 * @param verdict why
	 */
	public record Refusal(@NotNull String typed, @NotNull Verdict.Failed verdict) {
	}
}
