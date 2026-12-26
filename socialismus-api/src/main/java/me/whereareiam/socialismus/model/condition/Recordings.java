package me.whereareiam.socialismus.model.condition;

import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.attribute.AttributeKey;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * What an action collects on its way to do once it happened, such as recording the passed verdicts of a chat
 * message's chat and format, so a condition such as {@code cooldown} counts only messages that went out. A chat message
 * carries them as its {@link #ATTRIBUTE}:
 * <pre>{@code
 * Recordings.of(message).add(verdict);          // where a list let the message through
 * message.getAttribute(Recordings.ATTRIBUTE).ifPresent(Recordings::record);   // once it was sent
 * }</pre>
 */
public final class Recordings {
	/**
	 * The recordings a chat message carries.
	 */
	public static final AttributeKey<Recordings> ATTRIBUTE = AttributeKey.create("socialismus", "recordings", Recordings.class);

	private final List<Runnable> actions = new CopyOnWriteArrayList<>();

	/**
	 * Returns the recordings a message carries, giving it some when it has none.
	 *
	 * @param message the message
	 * @return its recordings
	 */
	public static @NotNull Recordings of(@NotNull ChatMessage message) {
		Recordings recordings = message.getAttribute(ATTRIBUTE).orElse(null);
		if (recordings != null) return recordings;

		Recordings created = new Recordings();
		message.setAttribute(ATTRIBUTE, created);

		return created;
	}

	/**
	 * Keeps a verdict to record later; a verdict that did not pass is not kept.
	 *
	 * @param verdict the verdict
	 */
	public void add(@NotNull Verdict verdict) {
		if (verdict instanceof Verdict.Passed held && !held.recordings().isEmpty()) add(held::record);
	}

	/**
	 * Keeps something to do later.
	 *
	 * @param action what to do
	 */
	public void add(@NotNull Runnable action) {
		actions.add(action);
	}

	/**
	 * Does everything that was kept, once; what fails is logged and the rest is still done.
	 */
	public void record() {
		List<Runnable> kept = List.copyOf(actions);
		actions.clear();
		for (Runnable action : kept) {
			try {
				action.run();
			} catch (RuntimeException failure) {
				Logger.severe(failure, "Could not record what happened");
			}
		}
	}
}
