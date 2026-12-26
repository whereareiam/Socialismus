package me.whereareiam.socialismus.module.warden.api.check;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletionStage;

/**
 * What a {@link Detector} found in a text.
 */
public sealed interface Detection {
	/**
	 * The text keeps the rule.
	 *
	 * @return nothing found
	 */
	static @NotNull Detection none() {
		return new None();
	}

	/**
	 * The text as a whole breaks the rule.
	 *
	 * @return something found
	 */
	static @NotNull Detection found() {
		return new Found(List.of());
	}

	/**
	 * Parts of the text break the rule.
	 *
	 * @param parts the parts; none for a text that keeps the rule
	 * @return the parts found, or nothing
	 */
	static @NotNull Detection of(@NotNull List<Part> parts) {
		return parts.isEmpty() ? none() : new Found(parts);
	}

	/**
	 * The answer takes a while, such as one of a service elsewhere, and the text is sent meanwhile. When it broke the
	 * rule after all, a chat message is taken out of the chat, and the rest of the reaction follows as for any other.
	 *
	 * @param answer what was found, once it is known; when it fails, the text counts as keeping the
	 *               rule and the failure is logged and reported, so it may not hold what was written
	 * @return the later answer
	 */
	static @NotNull Detection later(@NotNull CompletionStage<Detection> answer) {
		return new Later(answer);
	}

	/**
	 * Nothing was found.
	 */
	record None() implements Detection {
	}

	/**
	 * The text breaks the rule.
	 *
	 * @param parts the parts that do, empty when it is the text as a whole
	 */
	record Found(@NotNull List<Part> parts) implements Detection {
	}

	/**
	 * It is not known yet.
	 *
	 * @param answer what was found, once it is known
	 */
	record Later(@NotNull CompletionStage<Detection> answer) implements Detection {
	}

	/**
	 * A part of the text.
	 *
	 * @param start   where it starts
	 * @param end     where it ends, exclusive
	 * @param instead what {@code outcome: censor} puts in its place, {@code null} for the {@code censor} of
	 *                Warden's settings
	 */
	record Part(int start, int end, @Nullable String instead) {
		/**
		 * Names a part that is censored as Warden's settings say.
		 *
		 * @param start where it starts
		 * @param end   where it ends, exclusive
		 */
		public Part(int start, int end) {
			this(start, end, null);
		}
	}
}
