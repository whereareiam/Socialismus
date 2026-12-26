package me.whereareiam.socialismus.module.warden.api.check;

import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

/**
 * Looks for what one rule forbids, in every text the rule covers. It may remember what it needs between texts, such as
 * when each player wrote; several texts may be looked at at once.
 */
@FunctionalInterface
public interface Detector {
	/**
	 * Looks at a text. It runs on the thread the text arrives on, such as a server's chat thread, so slow work
	 * belongs elsewhere, with its result handed in through {@link Detection#later}.
	 *
	 * @param writing the text, which only Warden changes
	 * @return what was found; when this throws, the text is refused, since nobody knows what it would have found
	 */
	@NotNull Detection detect(@NotNull Writing writing);
}
