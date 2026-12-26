package me.whereareiam.socialismus.writing;

import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;

/**
 * Takes part in one step of every text players write, wherever they write it:
 *
 * <pre>{@code
 * public final class Quiet implements WritingHandler {
 *     public WritingStep step() {
 *         return WritingStep.ADMIT;
 *     }
 *
 *     public void handle(Writing writing) {
 *         if (night) writing.refuse(messages.quietAtNight());
 *     }
 * }
 * }</pre>
 *
 * <p>It runs on the thread the text arrives on, such as a server's chat thread, so it answers from what it holds in
 * memory.
 */
public interface WritingHandler {
	/**
	 * Returns the step the handler takes part in.
	 *
	 * @return the step
	 */
	@NotNull WritingStep step();

	/**
	 * Returns where the handler stands among those of its step: the lower order runs first, and of two alike the one
	 * added first.
	 *
	 * @return the order
	 */
	default int order() {
		return 0;
	}

	/**
	 * Looks at a text, and changes or refuses it. After a refusal no other handler sees it.
	 *
	 * @param writing the text
	 */
	void handle(@NotNull Writing writing);
}
