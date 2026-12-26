package me.whereareiam.socialismus.module.warden.api.check;

import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionaries;
import org.jetbrains.annotations.NotNull;

/**
 * What a rule can look for in a text, such as {@code words} or {@code caps}. A rule names it under {@code check:} with
 * its settings:
 *
 * <pre>{@code
 * public final class Toxicity implements Check<Toxicity.Settings> {
 *     public Class<Settings> settings() {
 *         return Settings.class;
 *     }
 *
 *     public Detector prepare(Settings settings, Dictionaries dictionaries) {
 *         return writing -> Detection.later(service.rate(writing.text())
 *                 .thenApply(rate -> rate >= settings.above() ? Detection.found() : Detection.none()));
 *     }
 *
 *     public record Settings(double above) {
 *     }
 * }
 * }</pre>
 *
 * @param <S> its settings, read as Configura reads any model
 */
public interface Check<S> {
	/**
	 * Returns the model of its settings.
	 *
	 * @return the class
	 */
	@NotNull Class<S> settings();

	/**
	 * Returns whether it says at once which parts of a text it found, so a rule may use it with
	 * {@code outcome: censor}.
	 *
	 * @return whether it does
	 */
	default boolean isCensoring() {
		return false;
	}

	/**
	 * Makes what looks for it on behalf of one rule. It is called when the rules are read and again after every
	 * reload.
	 *
	 * @param settings     the settings the rule gives
	 * @param dictionaries the dictionaries the settings may name
	 * @return the detector of the rule
	 * @throws IllegalArgumentException when the settings cannot work, saying why; the admin reads it with the rule
	 */
	@NotNull Detector prepare(@NotNull S settings, @NotNull Dictionaries dictionaries);
}
