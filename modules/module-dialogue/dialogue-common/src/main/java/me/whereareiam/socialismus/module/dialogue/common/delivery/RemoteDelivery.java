package me.whereareiam.socialismus.module.dialogue.common.delivery;

import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Delivers private messages to players this server does not host, such as through SocialismusNetwork to the node a
 * player is on.
 */
public interface RemoteDelivery {
	/**
	 * Sends a message to wherever its recipient is.
	 *
	 * @param message the message
	 * @return whether the recipient was shown it; {@code false} when they are nowhere, did not take it, or nobody
	 * answered in time
	 */
	@NotNull CompletableFuture<Boolean> deliver(@NotNull Message message);
}
