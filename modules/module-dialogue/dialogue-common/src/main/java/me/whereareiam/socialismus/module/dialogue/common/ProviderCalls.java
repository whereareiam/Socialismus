package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Asks the message system something for a player and tells them when it fails, since a provider may depend on something
 * that is down, such as a backend.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ProviderCalls {
	private final DialogueNotices notices;

	/**
	 * Asks a question and uses its answer.
	 *
	 * @param player   the player it is asked for, who is told when it fails
	 * @param question asks it
	 * @param answer   uses the answer, on whichever thread it arrives
	 * @param <T>      type of the answer
	 */
	public <T> void ask(@NotNull SocialismusPlayer player, @NotNull Supplier<CompletableFuture<T>> question, @NotNull Consumer<T> answer) {
		CompletableFuture<T> asked;
		try {
			asked = question.get();
		} catch (RuntimeException failure) {
			asked = CompletableFuture.failedFuture(failure);
		}

		asked.thenAccept(answer).exceptionally(failure -> {
			Logger.severe(failure, "Could not handle the private messages of %s", player.getUsername());
			notices.failed(player);
			return null;
		});
	}
}
