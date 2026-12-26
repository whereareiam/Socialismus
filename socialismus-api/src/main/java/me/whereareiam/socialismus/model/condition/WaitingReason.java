package me.whereareiam.socialismus.model.condition;

import me.whereareiam.conditia.result.Reason;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * A reason that passes by itself: the player may do it, only not yet, such as while a {@code cooldown} runs. A chat
 * that refuses a message for such a reason keeps it, instead of leaving it to another chat or the fallback chat,
 * where everyone would read what the chat held back:
 *
 * <pre>{@code
 * public record Waiting(Duration remaining) implements WaitingReason {
 * }
 * }</pre>
 */
public interface WaitingReason extends Reason {
	/**
	 * Returns how long the player still waits.
	 *
	 * @return the time left
	 */
	@NotNull Duration remaining();
}
